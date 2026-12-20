package com.camelgames.storage.mysql;

import com.camelgames.Constants;
import com.camelgames.storage.Context;
import com.camelgames.storage.DBSelector;
import com.camelgames.storage.Entry;
import com.camelgames.storage.EntryArray;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.EntryStatus;
import com.camelgames.storage.MemcachedClientFactory;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.LoggerService;
import com.mchange.v2.c3p0.AbstractComboPooledDataSource;
import net.spy.memcached.CASResponse;
import net.spy.memcached.CASValue;
import net.spy.memcached.MemcachedClient;
import net.spy.memcached.OperationTimeoutException;
import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.io.Serializable;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MysqlStorageProvider {
    ThreadLocal<MysqlTransaction> currentTrans = new ThreadLocal<MysqlTransaction>();

    final static ConcurrentHashMap<Class<? extends EntryObject>, String[]> ownerFieldsCache = new ConcurrentHashMap<Class<? extends EntryObject>, String[]>();
    final static ConcurrentHashMap<Class<? extends EntryObject>, String> preparedSqlMapGet = new ConcurrentHashMap<Class<? extends EntryObject>, String>();
    final static ConcurrentHashMap<Class<? extends EntryObject>, String> preparedSqlMapDelete = new ConcurrentHashMap<Class<? extends EntryObject>, String>();
    final static ConcurrentHashMap<Class<? extends EntryObject>, String> preparedSqlMapUpdate = new ConcurrentHashMap<Class<? extends EntryObject>, String>();
    final static ConcurrentHashMap<Class<? extends EntryObject>, String> preparedSqlMapInsert = new ConcurrentHashMap<Class<? extends EntryObject>, String>();
    List<Class<? extends EntryObject>> supportedEntryClassList = new ArrayList<Class<? extends EntryObject>>();

    protected JdbcDBTool dbTool;
    protected MemcachedClientFactory memcachedClientFactory;
    protected boolean disableMemcache = false;

    protected class Transaction implements MysqlTransaction {
        List<EntryObject> updateDBObjects = new ArrayList<EntryObject>();

        Context context;

        public Transaction(Context context) {
            this.context = context;
        }

        public void addUpdateDBObjects(EntryObject obj, DBSelector dbSelector) {
            if (!updateDBObjects.contains(obj)) {
                updateDBObjects.add(obj);
            }
        }

        public void clear() {
            updateDBObjects.clear();
        }

        public void begin() {
            startDBToolConnection(dbTool);
        }

        public void commit() throws Exception {
            try {
                dbTool.batchUpdate(this.updateDBObjects);
                if (!disableMemcache) {
                    flush();
                }
                commitDBToolConnection(dbTool);
            } catch (Exception e) {
                rollBack();
                throw new Exception(e.getCause());
            }
        }

        public void rollBack() {
            try {
                rollbackDBToolConnection(dbTool);
            } finally {
                clear();
            }
        }

        @Override
        public Context getContext() {
            return context;
        }

    }

    public static void startDBToolConnection(JdbcDBTool jdbcDbTool) {
        jdbcDbTool.beginTransaction();
    }

    private static String getDataSourceDebugInfo(DataSource dataSource) {
        try {
            if (dataSource instanceof AbstractComboPooledDataSource) {
                AbstractComboPooledDataSource comboDataSource = (AbstractComboPooledDataSource) dataSource;
                return comboDataSource.getJdbcUrl();
            }
            return dataSource.getClass().toString();
        } catch (Exception e) {
            return "data source exception!" + e.toString();
        }
    }

    public static void commitDBToolConnection(JdbcDBTool jdbcDbTool) {
        long time = System.currentTimeMillis();
        ConnectionHolder connectionHolder = (ConnectionHolder) TransactionSynchronizationManager.getResource(jdbcDbTool.getJdbcTemplate().getDataSource());
        try {
            connectionHolder.getConnection().commit();
        } catch (Exception e1) {
            String dataSourceInfo = getDataSourceDebugInfo(jdbcDbTool.getJdbcTemplate().getDataSource());
            LoggerService.error("commit failed,source=" + dataSourceInfo, e1);
            throw new RuntimeException("dataSource=" + dataSourceInfo, e1);
        } finally {
            try {
                connectionHolder.getConnection().close();
                connectionHolder.released();
            } catch (Exception e) {
                LoggerService.error("close conn failed", e);
            }
            TransactionSynchronizationManager.unbindResource(jdbcDbTool.getJdbcTemplate().getDataSource());
        }
        LoggerService.performanceLog("commit conn time {}", System.currentTimeMillis() - time);
    }

    private static Throwable recordCleanupFailure(Throwable firstFailure, Throwable failure) {
        if (firstFailure == null) {
            if (failure instanceof RuntimeException || failure instanceof Error) {
                return failure;
            }
            return new RuntimeException(failure);
        }
        firstFailure.addSuppressed(failure);
        return firstFailure;
    }

    public static void rollbackDBToolConnection(JdbcDBTool jdbcDbTool) {
        DataSource dataSource = jdbcDbTool.getJdbcTemplate().getDataSource();
        ConnectionHolder connectionHolder = (ConnectionHolder) TransactionSynchronizationManager.getResource(dataSource);
        if (connectionHolder == null) {
            return;
        }
        Throwable firstFailure = null;
        Connection connection = null;
        try {
            connection = connectionHolder.getConnection();
            if (connection != null) {
                connection.rollback();
            }
        } catch (Throwable t) {
            LoggerService.error("rollback failed after commit failed", t);
            firstFailure = recordCleanupFailure(firstFailure, t);
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (Throwable t) {
                    LoggerService.error("close conn failed", t);
                    firstFailure = recordCleanupFailure(firstFailure, t);
                }
            }
            try {
                connectionHolder.released();
            } catch (Throwable t) {
                LoggerService.error("release conn holder failed", t);
                firstFailure = recordCleanupFailure(firstFailure, t);
            }
            try {
                if (TransactionSynchronizationManager.hasResource(dataSource)) {
                    TransactionSynchronizationManager.unbindResource(dataSource);
                }
            } catch (Throwable t) {
                LoggerService.error("unbind resource failed", t);
                firstFailure = recordCleanupFailure(firstFailure, t);
            }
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

    public static String getPreparedSqlDelete(Class<? extends EntryObject> clazz) {
        String sql = preparedSqlMapDelete.get(clazz);
        if (sql == null) {
            EntryObject obj = null;
            try {
                obj = clazz.getConstructor(new Class[0]).newInstance(new Object[0]);
            } catch (Exception e) {
                // impossible
            }
            sql = "delete from " + obj.getEntryTableName() + " where " + ((SqlObject) obj).getEntryObjectIdColunm() + "= ?";
            preparedSqlMapDelete.put(clazz, sql);
        }
        return sql;
    }

    public static String getPreparedSqlGet(Class<? extends EntryObject> clazz) {
        String sql = preparedSqlMapGet.get(clazz);
        if (sql == null) {
            EntryObject obj = null;
            try {
                obj = clazz.getConstructor(new Class[0]).newInstance(new Object[0]);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            StringBuilder sb = new StringBuilder("select ");
            String[] columns = ((SqlObject) obj).getEntryColunms();
            sb.append(StringUtils.join(columns, ","));
            sb.append(" from ");
            sb.append(obj.getEntryTableName());
            sb.append(" where ");
            sb.append(((SqlObject) obj).getEntryObjectIdColunm());
            sb.append("= ?");
            sql = sb.toString();
            preparedSqlMapGet.put(clazz, sql);
        }
        return sql;
    }

    public static String getPreparedSqlInsert(Class<? extends EntryObject> clazz) {
        String sql = preparedSqlMapInsert.get(clazz);
        if (sql == null) {
            EntryObject obj = null;
            try {
                obj = clazz.getConstructor(new Class[0]).newInstance(new Object[0]);
            } catch (Exception e) {
                // impossible
            }
            String[] columns = ((SqlObject) obj).getEntryColunms();

            sql = "insert into " + obj.getEntryTableName() + " (" + StringUtils.join(columns, ",") + ") values(" + StringUtils.join(new String[columns.length], "?,") + "?)";
            preparedSqlMapInsert.put(clazz, sql);
        }
        return sql;
    }

    public static String getPreparedSqlUpdate(Class<? extends EntryObject> clazz) {
        String sql = preparedSqlMapUpdate.get(clazz);
        if (sql == null) {
            EntryObject obj = null;
            try {
                obj = clazz.getConstructor(new Class[0]).newInstance(new Object[0]);
            } catch (Exception e) {
                // impossible
            }
            String[] columns = ((SqlObject) obj).getEntryColunms();
            sql = "update " + obj.getEntryTableName() + " set " + StringUtils.join(columns, "= ?, ") + "= ? where " + ((SqlObject) obj).getEntryObjectIdColunm() + " = ?";
            preparedSqlMapUpdate.put(clazz, sql);
        }
        return sql;
    }

    public static String getSqlUpdate(EntryObject obj) {
        String[] columns = ((SqlObject) obj).getEntryColunms();
        Object[] oldColumnValues = ((SqlObject) obj).getOldColumnValue();
        Object[] columnValues = ((SqlObject) obj).getEntryColunmValues();
        String[] icolumns = ((SqlObject) obj).getIncrementColunmNames();
        StringBuilder sb = new StringBuilder();
        sb.append("update ").append(obj.getEntryTableName()).append(" set ");
        boolean noChange = true;
        boolean first = true;
        for (int i = 0; i < columns.length; i++) {
            String column = columns[i];
            Object value = columnValues[i];
            Object oldValue = null;
            if (oldColumnValues != null) {
                oldValue = oldColumnValues[i];
                if (oldValue == null && value == null) {
                    continue;
                }
                if (oldValue != null && value != null && oldValue.equals(value)) {
                    continue;
                } else {
                    noChange = false;
                }
            } else {
                noChange = false;
            }
            if (!first) {
                sb.append(',');
            }
            first = false;

            sb.append(column).append("=");
            if (value == null) {
                sb.append("null");
            } else if (value instanceof Number) {
                boolean isContain = false;
                for (int index = 0; icolumns != null && index < icolumns.length; index++) {
                    if (StringUtils.equalsIgnoreCase(icolumns[index], column)) {
                        isContain = true;
                        break;
                    }
                }
                if (isContain) {
                    String addedValue = null;

                    if (value instanceof Integer) {
                        addedValue = String.valueOf((Integer) value - (Integer) oldValue);
                    } else if (value instanceof Long) {
                        addedValue = String.valueOf((Long) value - (Long) oldValue);
                    } else if (value instanceof Float) {
                        addedValue = String.valueOf((Float) value - (Float) oldValue);
                    } else if (value instanceof Double) {
                        addedValue = String.valueOf((Double) value - (Double) oldValue);
                    } else {
                        throw new RuntimeException();
                    }
                    sb.append("if(").append(column).append('>').append(addedValue).append("* -1,").append(column).append('+').append(addedValue).append(",0)");
                } else {
                    sb.append(value);
                }

            } else if (value instanceof Boolean) {
                sb.append((Boolean) value ? 1 : 0);
            } else {
                String str = value.toString();
                str = str.replaceAll("\"", "\\\\\"");
                sb.append("\"").append(str).append("\"");
            }

        }
        if (noChange) {
            return null;
        }
        sb.append(" where ");
        sb.append(((SqlObject) obj).getEntryObjectIdColunm());
        sb.append("=");
        sb.append(obj.getEntryObjectId());
        String sql = sb.toString();
        return sql;
    }

    static public String[] getOwnerFields(Class<? extends EntryObject> clazz) {
        String[] ownerFields = ownerFieldsCache.get(clazz);
        if (ownerFields == null) {
            EntryObject obj = null;
            try {
                obj = clazz.getConstructor(new Class[0]).newInstance(new Object[0]);
            } catch (Exception e) {
                LoggerService.error(clazz.getName() + "必须要实现一个无参数的构造方法", e);
                // impossible
            }
            ownerFields = ((SqlObject) obj).getSqlOwnerFields();
            ownerFieldsCache.put(clazz, ownerFields);
        }
        return ownerFields;
    }

    public JdbcDBTool getDBToolByOwnerId(Class clazz, long ownerId) {
        return dbTool;
    }

    public <T extends EntryObject> T get(DBSelector dbSelector, Class<? extends EntryObject> clazz, long entryId) {
        long time = System.currentTimeMillis();
        String key = Entry.getEntryCachePrefix(clazz) + entryId;
        EntryObject entry = null;
        CASValue<Object> casValue = null;
        if (memcachedClientFactory != null && !disableMemcache) {
            try {
                casValue = memcachedClientFactory.getClient().gets(key);
            } catch (OperationTimeoutException e) {
                memcachedClientFactory.reconnect();
                throw e;
            }
        }
        LoggerService.performanceLog("get cache key {} time {}", key, System.currentTimeMillis() - time);
        time = System.currentTimeMillis();
        if (casValue != null) {
            entry = (EntryObject) casValue.getValue();
            if (entry != null) {
                entry.setCas(casValue.getCas());
                entry.setPersistentStatus(EntryStatus.cache);
            }
        }

        if (entry == null) {
            if (dbSelector == null) {
                entry = getDbTool().get((Class<EntryObject>) clazz, entryId);
            } else {
                entry = getDBToolByOwnerId(dbSelector.clazz, dbSelector.id).get((Class<EntryObject>) clazz, entryId);
            }
            if (entry != null) {
                entry.setPersistentStatus(EntryStatus.db);
            }
            LoggerService.performanceLog("get db key {} time {}", key, System.currentTimeMillis() - time);
        }
        if (entry != null) {
            ((SqlObject) entry).setOldColumnValue(((SqlObject) entry).getEntryColunmValues());
        }

        return (T) entry;
    }

    public boolean create(EntryObject entry, DBSelector dbSelector) {
        if (entry.getOwners().length > 1 && dbSelector != null) {
            throw new RuntimeException();
        }
        ((SqlObject) entry).setOldColumnValue(((SqlObject) entry).getEntryColunmValues());
        List<JdbcDBTool> list = new ArrayList<JdbcDBTool>();
        long entryId = entry.getEntryObjectId();
        for (long ownerId : entry.getOwners()) {
            JdbcDBTool dbTool = (dbSelector == null ? getDBToolByOwnerId(entry.getClass(), ownerId) : getDBToolByOwnerId(dbSelector.clazz, dbSelector.id));
            if (!list.contains(dbTool)) {
                entry.setEntryObjectId(entryId);
                dbTool.save(entry);
                list.add(dbTool);
            }
        }
        list.clear();
        return true;
    }

    public boolean create(EntryObject entry) {
        if (entry.getOwners().length > 1) {
            return create(entry, null);
        } else {
            return create(entry, new DBSelector(entry.getClass(), entry.getOwners()[0]));
        }
    }

    public boolean delete(EntryObject entry, DBSelector dbSelector) {
        if (entry.getOwners().length > 1 && dbSelector != null) {
            throw new RuntimeException();
        }
        List<JdbcDBTool> list = new ArrayList<JdbcDBTool>();
        for (long ownerId : entry.getOwners()) {
            JdbcDBTool dbTool = (dbSelector == null ? getDBToolByOwnerId(entry.getClass(), ownerId) : getDBToolByOwnerId(dbSelector.clazz, dbSelector.id));
            if (!list.contains(dbTool)) {
                dbTool.delete(entry);
                list.add(dbTool);
            }
        }
        list.clear();
        return true;
    }

    public boolean delete(EntryObject entry) {
        if (entry.getOwners().length > 1) {
            return delete(entry, null);
        } else {
            return delete(entry, new DBSelector(entry.getClass(), entry.getOwners()[0]));
        }
    }

    public boolean update(EntryObject entry, DBSelector dbSelector) {
        if (entry.getOwners().length > 1 && dbSelector != null) {
            throw new RuntimeException();
        }
        addUpdateDBObject((EntryObject) entry, dbSelector);
        return true;
    }

    public boolean update(EntryObject entry) {
        return update(entry, null);
    }

    public void beginTransaction(Context context) {
        MysqlTransaction transaction = new Transaction(context);
        setCurrentTransaction(transaction);
        transaction.begin();
    }

    public MysqlTransaction getCurrentTransaction() {
        return currentTrans.get();
    }

    public void setCurrentTransaction(MysqlTransaction transaction) {
        currentTrans.set(transaction);
    }

    public void commitTransaction() throws Exception {
        MysqlTransaction transaction = getCurrentTransaction();
        if (transaction == null) {
            return;
        }
        if (transaction != null) {
            transaction.commit();
            setCurrentTransaction(null);
        }
    }

    public void rollTransaction() {
        MysqlTransaction transaction = getCurrentTransaction();
        if (transaction == null) {
            return;
        }
        try {
            if (transaction != null) {
                transaction.rollBack();
            }
        } finally {
            setCurrentTransaction(null);
        }
    }

    protected void addUpdateDBObject(EntryObject entry, DBSelector dbSelector) {
        MysqlTransaction transaction = getCurrentTransaction();
        if (transaction == null) {
            return;
        }
        if (transaction != null) {
            transaction.addUpdateDBObjects(entry, dbSelector);
        }
    }

    public EntryArray queryEntryArray(Class<? extends EntryObject> clazz, long ownerId, DBSelector dbSelector) {
        long time = System.currentTimeMillis();
        String key = Entry.getEntryArrayCachePrefix(clazz) + ownerId;
        EntryArray entryArray = loadFromMemcached(key);
        LoggerService.performanceLog("query cache key {} time {}", key, System.currentTimeMillis() - time);
        time = System.currentTimeMillis();
        if (entryArray == null) {
            entryArray = loadFromDB(clazz, ownerId, dbSelector);
            LoggerService.performanceLog("query db key {} time {}", key, System.currentTimeMillis() - time);
        }
        return entryArray;
    }

    protected EntryArray loadFromMemcached(String key) {
        if (memcachedClientFactory == null || disableMemcache) {
            return null;
        }
        CASValue<Object> casValue = null;
        try {
            casValue = memcachedClientFactory.getClient().gets(key);
        } catch (OperationTimeoutException e) {
            memcachedClientFactory.reconnect();
            throw e;
        }
        if (casValue == null) {
            return null;
        }
        EntryArray entryArray = (EntryArray) casValue.getValue();
        if (entryArray != null) {
            entryArray.setCas(casValue.getCas());
            entryArray.setPersistentStatus(EntryStatus.cache);
            for (EntryObject entryObj : entryArray.getArray()) {
                if (entryObj instanceof EntryObject) {
                    ((SqlObject) entryObj).setOldColumnValue(((SqlObject) entryObj).getEntryColunmValues());
                }
            }
        }
        return entryArray;
    }

    private EntryArray loadFromDB(Class clazz, long ownerId, DBSelector dbSelector) {
        if (dbSelector != null) {
            return loadFromDB(getDBToolByOwnerId(dbSelector.clazz, dbSelector.id), clazz, ownerId);
        } else {
            return loadFromDB(getDBToolByOwnerId(clazz, ownerId), clazz, ownerId);
        }
    }

    protected EntryArray loadFromDB(JdbcDBTool dbTool, Class clazz, long ownerId) {
        String[] fields = getOwnerFields(clazz);
        StringBuilder sb = new StringBuilder();
        sb.append("select * from ").append(EntryObject.getEntryObjectTableName(clazz)).append(" where ");
        int i = 0;
        for (String field : fields) {
            if (i++ == 1) {
                sb.append("or ");
            }
            sb.append(field).append("=").append(ownerId).append(" ");
        }
        List list = dbTool.getList(sb.toString(), new Object[] {}, clazz);

        EntryArray entryArray = new EntryArray(clazz);
        entryArray.setPersistentStatus(EntryStatus.db);
        entryArray.setArray(list);
        for (EntryObject entryObj : entryArray.getArray()) {
            if (entryObj instanceof EntryObject) {
                ((SqlObject) entryObj).setOldColumnValue(((SqlObject) entryObj).getEntryColunmValues());
            }
        }
        return entryArray;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        dbTool = new JdbcDBTool();
        dbTool.setJdbcTemplate(jdbcTemplate);
    }

    public MemcachedClientFactory getMemcachedClientFactory() {
        return memcachedClientFactory;
    }

    public void setMemcachedClientFactory(MemcachedClientFactory memcachedClientFactory) {
        this.memcachedClientFactory = memcachedClientFactory;
    }

    public <T extends Serializable> T getCachedDBData(String key, String sql, ResultSetExtractor rse) {
        return getCachedDBData(key, sql, rse, Constants.default_memcached_timeout);
    }

    public <T extends Serializable> T getCachedDBData(String key, String sql, ResultSetExtractor rse, int expireTime) {
        if (memcachedClientFactory == null) {
            return null;
        }
        T ret = (T) memcachedClientFactory.getClient().get(key);
        if (ret == null) {
            ret = (T) dbTool.getJdbcTemplate().query(sql, rse);
            if (ret != null) {
                memcachedClientFactory.getClient().set(key, expireTime, ret);
            }
        }
        return ret;
    }

    private void checkAndSet(String key, Entry entry) {
        if (memcachedClientFactory == null) {
            return;
        }
        long time = System.currentTimeMillis();
        MemcachedClient client = memcachedClientFactory.getClient();
        int timeout = entry.getCacheTimeout() == 0 ? Constants.default_memcached_timeout : entry.getCacheTimeout();
        switch (entry.getPersistentStatus()) {
        case db:
        case fresh:
            client.set(key, timeout, entry);
            LoggerService.performanceLog("set cache {}, time {}", key, System.currentTimeMillis() - time);
            break;
        case updated:
            CASResponse cas = client.cas(key, entry.getCas(), timeout, entry, client.getTranscoder());
            if (cas == CASResponse.EXISTS) {
                client.delete(key);
                LoggerService.debug("{} missed", key);
            }
            LoggerService.performanceLog("updated cache {}, time {}", key, System.currentTimeMillis() - time);
            break;
        case cache:
            break;
        case deleted:
            client.delete(key);
            LoggerService.performanceLog("delete cache {}, time {}", key, System.currentTimeMillis() - time);
            break;
        }
    }

    public void flush() {
        MysqlTransaction transaction = getCurrentTransaction();
        if (transaction != null) {
            Map<String, Entry> localCache = new HashMap(transaction.getContext().getCache());
            Iterator<Map.Entry<String, Entry>> iterator = localCache.entrySet().iterator();
            while (iterator.hasNext()) {
                Entry entry = iterator.next().getValue();
                String key = null;
                if (entry instanceof EntryObject) {
                    EntryObject entryObject = (EntryObject) entry;
                    key = Entry.getEntryCachePrefix(entryObject.getClass()) + entryObject.getEntryObjectId();
                } else {
                    EntryArray entryArray = (EntryArray) entry;
                    key = entryArray.getCachePrefix() + entryArray.getOwnerId();
                }
                checkAndSet(key, entry);
            }
        }
    }

    public boolean isDisableMemcache() {
        return disableMemcache;
    }

    public void setDisableMemcache(boolean disableMemcache) {
        this.disableMemcache = disableMemcache;
    }
}
