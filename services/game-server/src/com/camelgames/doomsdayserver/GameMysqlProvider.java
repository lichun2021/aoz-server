package com.camelgames.doomsdayserver;

import java.beans.PropertyVetoException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.storage.Context;
import com.camelgames.storage.DBSelector;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.EntryArray;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.RamCache;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.storage.mysql.MysqlStorageProvider;
import com.camelgames.storage.mysql.MysqlTransaction;
import com.camelgames.storage.mysql.ServerDBNode;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.LoggerService;
import com.mchange.v2.c3p0.ComboPooledDataSource;

import net.spy.memcached.MemcachedClient;

public class GameMysqlProvider extends MysqlStorageProvider {
    ConcurrentHashMap<Class<? extends EntryObject>, OwnerType> classOwnerTypeMap = new ConcurrentHashMap<Class<? extends EntryObject>, OwnerType>();
    Map<Integer, JdbcDBTool> jdbcDBToolMap = new ConcurrentHashMap<Integer, JdbcDBTool>();

    protected String deployServerUrl;
    RamCache ownerDbIdMap = new RamCache();
    Map<Integer, ServerDBNode> dbNodeMap = new ConcurrentHashMap<Integer, ServerDBNode>();
    JdbcTemplate ssoJdbcTemplate;
    protected ThreadLocal<MysqlTransaction> currentTrans = new ThreadLocal<MysqlTransaction>();
    private String lastUpdateServerDBConf = null;

    public JdbcDBTool getDBToolByOwnerId(Class clazz, long ownerId) {
        JdbcDBTool jdbcDBTool = null;
        if (ownerId < 1) {
            jdbcDBTool = getDbTool();
        } else {
            OwnerType ownerType = getDBOwnerType(clazz);
            if (ownerType == OwnerType.None) {
                jdbcDBTool = getDbTool();
            } else {
                Integer dbNodeId = getOwnerDBId(clazz, ownerId);

                if (dbNodeId == null || dbNodeId == ConstantConfig.server_id) {
                    if (dbNodeId == null) {
                        LoggerService.error("db node id not found {} {}", clazz.getSimpleName(), ownerId);
                    }
                    jdbcDBTool = getDbTool();
                } else {
                    ServerDBNode node = dbNodeMap.get(dbNodeId);
                    if (node == null) {
                        LoggerService.error("db node not found {} {} {}", clazz.getSimpleName(), ownerId, dbNodeId);
                        jdbcDBTool = getDbTool();
                    } else {
                        LoggerService.error("get outer jdbc {} {} {}", clazz.getSimpleName(), ownerId, dbNodeId);
                        if (SystemConfigService.instance.isDebugCrossServerBean(clazz.getSimpleName())) { //调试确认跨服数据库调用的来源
                            LoggerService.error("get outer jdbc " + clazz.getSimpleName(), new RuntimeException());
                        }
                        jdbcDBTool = getDBNodeJdbcDBTool(node);
                    }
                }
            }
            if (jdbcDBTool == null) {
                throw new RuntimeException("class " + clazz.getSimpleName() + " owner " + ownerId);
            }
        }
        addActiveDBTool(jdbcDBTool);
        return jdbcDBTool;
    }

    // Lock the owner even for an empty bag. The first transactional read must bypass
    // shared cache; subsequent operations use the same request's pending item changes.
    public EntryArray lockedUserRows(Class<? extends EntryObject> type, long userId) {
        JdbcDBTool tool = getDBToolByOwnerId(UserInfo.class, userId);
        if (!org.springframework.transaction.support.TransactionSynchronizationManager.hasResource(
                tool.getJdbcTemplate().getDataSource())) {
            throw new IllegalStateException("User state requires a transaction");
        }
        tool.getJdbcTemplate().queryForLong("SELECT id FROM user_info WHERE id=? FOR UPDATE", new Object[]{userId});
        return loadFromDB(tool, type, userId);
    }

    public void addActiveDBTool(JdbcDBTool jdbcDBTool) {
        Transaction trans = (Transaction) currentTrans.get();
        if (trans == null) {
            return;
        }
        Set<JdbcDBTool> activingJdbcToolMap = trans.activingJdbcToolMap;

        if (activingJdbcToolMap != null && !activingJdbcToolMap.contains(jdbcDBTool)) {
            activingJdbcToolMap.add(jdbcDBTool);
            startDBToolConnection(jdbcDBTool);
        }
    }

    public MysqlTransaction getCurrentTransaction() {
        return currentTrans.get();
    }

    public void setCurrentTransaction(MysqlTransaction transaction) {
        currentTrans.set(transaction);
    }

    protected class Transaction implements MysqlTransaction {
        Map<EntryObject, DBSelector> updateDBObjects = new LinkedHashMap<EntryObject, DBSelector>();
        Set<JdbcDBTool> activingJdbcToolMap = new LinkedHashSet<JdbcDBTool>();
        Map<Long, MemcachedClient> activingMemcachedClientMap = new HashMap<Long, MemcachedClient>();
        Context context;

        public Transaction(Context context) {
            this.context = context;
        }

        @Override
        public void addUpdateDBObjects(EntryObject obj, DBSelector dbSelector) {
            if (!updateDBObjects.containsKey(obj)) {
                updateDBObjects.put(obj, dbSelector);
            }
        }

        @Override
        public void clear() {
            if (updateDBObjects != null) {
                updateDBObjects.clear();
                updateDBObjects = null;
            }
            if (activingJdbcToolMap != null) {
                activingJdbcToolMap.clear();
                activingJdbcToolMap = null;
            }
            if (activingMemcachedClientMap != null) {
                activingMemcachedClientMap.clear();
                activingMemcachedClientMap = null;
            }
        }

        @Override
        public void begin() {

        }

        @Override
        public void commit() {
            Map<JdbcDBTool, List<EntryObject>> updateDBObjectMap = new HashMap<JdbcDBTool, List<EntryObject>>();

            for (EntryObject entryObject : updateDBObjects.keySet()) {
                DBSelector dbSelector = updateDBObjects.get(entryObject);
                if (entryObject.getOwners().length > 1 && dbSelector != null) {
                    throw new RuntimeException(entryObject.getClass().getSimpleName());
                }
                for (Long ownerId : entryObject.getOwners()) {
                    JdbcDBTool jdbcDbTool = dbSelector == null ? getDBToolByOwnerId(entryObject.getClass(), ownerId) : getDBToolByOwnerId(dbSelector.clazz, dbSelector.id);
                    List<EntryObject> objects = updateDBObjectMap.get(jdbcDbTool);
                    if (objects == null) {
                        objects = new ArrayList<EntryObject>();
                        updateDBObjectMap.put(jdbcDbTool, objects);
                    }
                    objects.add(entryObject);
                }
            }
            for (Entry<JdbcDBTool, List<EntryObject>> entryItem : updateDBObjectMap.entrySet()) {
                for (EntryObject entryObject : entryItem.getValue()) {
                    if (entryObject instanceof TroopInfo) {
                        LoggerService.debug("ud tp {} {} {}", entryObject.getEntryObjectId(), Thread.currentThread().getName(), RequestContext.getCurrentContextName());
                    }
                }
                entryItem.getKey().batchUpdate(entryItem.getValue());
                entryItem.getValue().clear();
            }
            updateDBObjectMap.clear();
            updateDBObjectMap = null;
            if (!disableMemcache) {
                flush();
            }
            for (JdbcDBTool dbTool : activingJdbcToolMap) {
                commitDBToolConnection(dbTool);
            }
            clear();
        }

        @Override
        public void rollBack() {
            Throwable firstFailure = null;
            try {
                if (activingJdbcToolMap != null) {
                    for (JdbcDBTool dbTool : new ArrayList<JdbcDBTool>(activingJdbcToolMap)) {
                        if (dbTool == null) {
                            continue;
                        }
                        try {
                            rollbackDBToolConnection(dbTool);
                        } catch (Throwable t) {
                            LoggerService.error("rollback dbTool failed", t);
                            if (firstFailure == null) {
                                firstFailure = t;
                            } else {
                                firstFailure.addSuppressed(t);
                            }
                        }
                    }
                }
            } finally {
                clear();
            }
            if (firstFailure != null) {
                if (firstFailure instanceof RuntimeException) {
                    throw (RuntimeException) firstFailure;
                }
                if (firstFailure instanceof Error) {
                    throw (Error) firstFailure;
                }
                throw new RuntimeException(firstFailure);
            }
        }

        @Override
        public Context getContext() {
            return context;
        }
    }

    public void init() {
        Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                try {
                    loadDBNode();
                } catch (Throwable e) {
                    LoggerService.error("loadDBNode failed", new RuntimeException(e));
                }
            }
        }, 0, 60000, TimeUnit.MILLISECONDS);

    }

    public void loadDBNode() {
        String dbConfString = getServerDbConfFromActivityDB();
        if (StringUtils.isNotEmpty(dbConfString)) {
            dbConfString = new String(Base64.decodeBase64(dbConfString.getBytes()));
        }
        if (dbConfString != null && !StringUtils.equals(lastUpdateServerDBConf, dbConfString)) {
            List<ServerDBNode> nodes = new ArrayList<ServerDBNode>();
            Map resultMap = JsonUtils.fromStringToMap(dbConfString);
            List<Map> data = (List<Map>) resultMap.get("result");
            List<Map> gameServerData = (List<Map>) data.get(0).get("game_servers");
            for (Map serverDataItem : gameServerData) {
                int id = (Integer) serverDataItem.get("server_id");
                String dbUrl = (String) serverDataItem.get("data_db_url");
                String dbUser = (String) serverDataItem.get("data_db_user");
                String dbPassword = (String) serverDataItem.get("data_db_password");
                ServerDBNode node = new ServerDBNode();
                node.setServerId(id);
                node.setJdbcUrl(dbUrl);
                node.setUser(dbUser);
                node.setPassword(dbPassword);
                nodes.add(node);
            }
            for (ServerDBNode node : nodes) {
                if (dbNodeMap.containsKey(node.getServerId())) {
                    ServerDBNode existedNode = dbNodeMap.get(node.getServerId());
                    if (!existedNode.equalConfig(node)) {
                        releaseDBNodeJdbcDBTool(existedNode);
                        dbNodeMap.put(node.getServerId(), node);
                    }
                } else {
                    dbNodeMap.put(node.getServerId(), node);
                }
            }
            lastUpdateServerDBConf = dbConfString;
        }
    }

    private String getServerDbConfFromActivityDB() {
        JdbcDBTool actDBTool = GameStorageManager.getInstance().getActivityDBTool();
        String dbConfString = (String) actDBTool.getJdbcTemplate().query("select  *  from gs_db_confs order by id desc limit 1", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                String dbconfigData = null;
                if (rs.next()) {
                    dbconfigData = rs.getString("data");
                }
                return dbconfigData;
            }
        });
        LoggerService.debug("load dbConfString {}", dbConfString);
        return dbConfString;
    }

    public boolean isCrossEntry(Class clazz) {
        return getDBOwnerType(clazz) != OwnerType.None;
    }

    private OwnerType getDBOwnerType(Class clazz) {
        OwnerType ownerType = classOwnerTypeMap.get(clazz);
        if (ownerType == null) {
            try {
                ownerType = ((EntryObject) clazz.newInstance()).getOwnerType();
                classOwnerTypeMap.put(clazz, ownerType);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return ownerType;
    }

    public void setOwnerDBId(Class clazz, long ownerId, int dbId) {
        OwnerType ownerType = getDBOwnerType(clazz);
        String cacheKey = ownerType.toString() + ownerId;
        ownerDbIdMap.set(cacheKey, dbId, dbId == ConstantConfig.server_id ? -1 : 900000L);
    }

    public Integer getOwnerDBId(Class clazz, long ownerId) {
        OwnerType ownerType = getDBOwnerType(clazz);
        String cacheKey = ownerType.toString() + ownerId;
        Integer dbNodeId = (Integer) ownerDbIdMap.get(cacheKey, false);

        if (dbNodeId == null) {
            String sql = null;
            switch (ownerType) {
            case User:
                sql = "select server_id from user_account where id = ?";
                break;
            case Alliance:
                sql = "select server_id from alliance_info where id = ?";
                break;
            case None:
                throw new RuntimeException();
            }
            if (ssoJdbcTemplate != null) {
                dbNodeId = (Integer) ssoJdbcTemplate.query(sql, new Object[] { ownerId }, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return rs.getInt("server_id");
                        } else {
                            return null;
                        }
                    }

                });
            }
            if (dbNodeId != null) {
                setOwnerDBId(clazz, ownerId, dbNodeId);
            }
        }
        return dbNodeId;
    }

    public JdbcDBTool getDbToolByServerId(int serverId) {
        if (serverId == ConstantConfig.server_id) {
            return this.getDbTool();
        }
        ServerDBNode node = dbNodeMap.get(serverId);
        if (node == null) {
            return null;
        } else {
            JdbcDBTool dbTool = getDBNodeJdbcDBTool(node);
            addActiveDBTool(dbTool);
            return dbTool;
        }
    }

    @Override
    public void beginTransaction(Context context) {
        if (currentTrans.get() != null) {
            return;
        }
        currentTrans.set(new Transaction(context));
        currentTrans.get().begin();
        addActiveDBTool(getDbTool());
    }

    public void releaseDBNodeJdbcDBTool(ServerDBNode dbNode) {
        if (jdbcDBToolMap.containsKey(dbNode.getServerId())) {
            JdbcDBTool dbTool = getDBNodeJdbcDBTool(dbNode);
            if (dbTool != null) {
                ((ComboPooledDataSource) dbTool.getJdbcTemplate().getDataSource()).close();
            }
        }
    }

    private JdbcDBTool getDBNodeJdbcDBTool(ServerDBNode dbNode) {
        JdbcDBTool jdbcDBTool = jdbcDBToolMap.get(dbNode.getServerId());
        if (jdbcDBTool == null) {
            try {
                LoggerService.error("create jdbc id " + dbNode.getServerId() + ", url " + dbNode.getJdbcUrl(), new RuntimeException());
                ComboPooledDataSource dataSource = new ComboPooledDataSource();
                dataSource.setPassword(dbNode.getPassword());
                dataSource.setJdbcUrl(dbNode.getJdbcUrl());
                dataSource.setUser(dbNode.getUser());
                dataSource.setMaxIdleTime(60);
                int minPoolSize = System.getProperties().containsKey("dist_mysql_min_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_min_pool_size"))
                        : Constants.default_dist_mysql_min_pool_size;
                dataSource.setMinPoolSize(minPoolSize);
                int maxPoolSize = System.getProperties().containsKey("dist_mysql_max_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_max_pool_size"))
                        : Constants.default_dist_mysql_max_pool_size;
                dataSource.setMaxPoolSize(maxPoolSize);
                int initPoolSize = System.getProperties().containsKey("dist_mysql_init_pool_size") ? Integer.parseInt(System.getProperty("dist_mysql_init_pool_size"))
                        : Constants.default_dist_mysql_init_pool_size;
                dataSource.setInitialPoolSize(initPoolSize);
                dataSource.setTestConnectionOnCheckin(true);
                dataSource.setDriverClass(Constants.mysql_driver_class);
                dataSource.setIdleConnectionTestPeriod(60);
                dataSource.setAcquireIncrement(2);
                dataSource.setAcquireRetryAttempts(30);
                jdbcDBTool = new JdbcDBTool();
                JdbcTemplate jdbcTemplate = new JdbcTemplate();
                jdbcTemplate.setDataSource(dataSource);
                jdbcDBTool.setJdbcTemplate(new JdbcTemplate(dataSource));
                jdbcDBToolMap.put(dbNode.getServerId(), jdbcDBTool);
            } catch (PropertyVetoException e) {
                return null;
            }
        }
        return jdbcDBTool;
    }

    public void setSsoJdbcTemplate(JdbcTemplate ssoJdbcTemplate) {
        this.ssoJdbcTemplate = ssoJdbcTemplate;
    }

    public void clearUser(long userId) {
        ownerDbIdMap.remove(getDBOwnerType(UserInfo.class).toString() + userId);
    }

    public JdbcTemplate getSsoJdbcTemplate() {
        return ssoJdbcTemplate;
    }

}
