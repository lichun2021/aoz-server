package com.camelgames.doomsdayserver;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.rpc.RPCTokenManager;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.storage.Context;
import com.camelgames.storage.DBSelector;
import com.camelgames.storage.Entry;
import com.camelgames.storage.EntryArray;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.EntryStatus;
import com.camelgames.storage.MemcachedClientFactory;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.mysql.JdbcDBTool;

/**
 * 
 * @author yilv
 * 
 */
public class GameStorageManager {
    protected MemcachedClientFactory memcachedClientFactory;
    protected GameMysqlProvider mysqlStorageProvider;
    protected WorldEntityManager worldEntityManager;
    ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();
    static GameStorageManager instance;
    protected JdbcDBTool activityDBTool;
    protected JdbcDBTool crossAlliBattleDbTool;
    protected JdbcDBTool feedbackDBTool;
    protected RPCTokenManager tokenManager;
    protected JdbcDBTool crossKingdomWarDbTool;
    protected JdbcDBTool allivsDbTool;
    protected JdbcDBTool readCrossAlliBattleDbTool;
    protected JdbcDBTool readCrossKingdomWarDbTool;
    protected JdbcDBTool readCrossMineDbTool;
    protected JdbcDBTool writeCrossMineDbTool;
    
    protected JdbcDBTool writeSurvivalWarDbTool; //地格争霸
    protected JdbcDBTool readSurvivalWarDbTool;

    public GameStorageManager() {
        instance = this;
    }

    public void init() {
        initLocalOwners();
        mysqlStorageProvider.init();
    }

    public void initLocalOwners() {
        List<Long> userIdList = this.getDbTool().getJdbcTemplate().queryForList("select id from user_info", Long.class);
        for (Long userId : userIdList) {
            setOwnerDBId(UserInfo.class, userId, ConstantConfig.server_id);
        }
        List<Long> allianceIdList = this.getDbTool().getJdbcTemplate().queryForList("select id from alliance", Long.class);
        for (Long allianceId : allianceIdList) {
            setOwnerDBId(AllianceInfo.class, allianceId, ConstantConfig.server_id);
        }
    }

    public void setOwnerDBId(Class clazz, long ownerId, int dbId) {
        mysqlStorageProvider.setOwnerDBId(clazz, ownerId, dbId);
    }

    public <T extends EntryObject> T get(Class<? extends EntryObject> clazz, long entryObjectId) {
        if (mysqlStorageProvider.isCrossEntry(clazz)) {
            throw new RuntimeException();
        }
        return get(clazz, entryObjectId, null);
    }

    public <T extends EntryObject> T getCross(Class<? extends EntryObject> clazz, long ownerId) {
        return get(clazz, ownerId, new DBSelector(clazz, ownerId));

    }

    public <T extends EntryObject> T get(Class<? extends EntryObject> clazz, long ownerId, long entryObjectId) {
        return get(clazz, entryObjectId, new DBSelector(clazz, ownerId));
    }

    public <T extends EntryObject> T get(Class<? extends EntryObject> clazz, long entryObjectId, DBSelector dbSelector) {
        if (entryObjectId == -1) {
            return null;
        }
        if (dbSelector == null) {
            dbSelector = DBSelector.Local;
        }
        String key = Entry.getEntryCachePrefix(clazz) + "_" + dbSelector.id + "_" + entryObjectId;
        Context context = contextLocal.get();
        EntryObject entry = context == null ? null : (EntryObject) context.getCache().get(key);
        if (entry == null) {
            entry = mysqlStorageProvider.get(dbSelector, clazz, entryObjectId);
        } else if (entry.getPersistentStatus() == EntryStatus.deleted) {
            return null;
        }
        if (context != null && entry != null) {
            context.getCache().put(key, entry);
        }

        return (T) entry;
    }

    public boolean create(EntryObject entry, DBSelector dbSelector) {
        Map<String, Entry> localCache = contextLocal.get() == null ? null : contextLocal.get().getCache();
        for (long ownerId : entry.getOwners()) {
            if (ownerId == -1) {
                continue;
            }
            if (entry.isArrayElement()) {
                String prefix = Entry.getEntryArrayCachePrefix(entry.getClass());
                String key = prefix + ownerId;
                EntryArray entryArray = localCache == null ? null : (EntryArray) localCache.get(key);
                if (!this.mysqlStorageProvider.isDisableMemcache()) {
                    entryArray = this.queryEntryArray(entry.getClass(), ownerId, dbSelector);
                }
                if (entryArray != null) {
                    entryArray.getArray().add(entry);
                    entryArray.setPersistentStatus(EntryStatus.updated);
                }
            }
        }
        mysqlStorageProvider.create(entry, dbSelector);
        saveEntryCache(entry);
        entry.setPersistentStatus(EntryStatus.fresh);
        return true;
    }

    public boolean create(EntryObject entry) {
        return create(entry, null);
    }

    private void saveEntryCache(EntryObject entry) {
        Map<String, Entry> localCache = contextLocal.get() == null ? null : contextLocal.get().getCache();
        if (localCache != null) {
            String prefix = Entry.getEntryCachePrefix(entry.getClass());
            if (entry.getOwnerType() == OwnerType.None) {
                String key = prefix + "_" + -1 + "_" + entry.getEntryObjectId();
                localCache.put(key, entry);
            } else {
                for (long ownerId : entry.getOwners()) {
                    String key = prefix + "_" + ownerId + "_" + entry.getEntryObjectId();
                    localCache.put(key, entry);
                }
            }
        }
    }

    private EntryArray queryEntryArray(Class<? extends EntryObject> clazz, long ownerId, DBSelector dbSelector) {
        if (ownerId == -1) {
            return null;
        }
        Context context = contextLocal.get();
        Map<String, Entry> localCache = context == null ? null : context.getCache();
        String prefix = Entry.getEntryArrayCachePrefix(clazz);
        String key = prefix + ownerId;
        EntryArray entryArray = localCache == null ? null : (EntryArray) localCache.get(key);
        if (entryArray != null) {
            return entryArray;
        }
        boolean serialized = clazz == com.camelgames.doomsdayserver.bean.items.ItemInfo.class
                || clazz == com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClTaskAct.class
                || clazz == com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClLineData.class;
        entryArray = context != null && serialized
                ? mysqlStorageProvider.lockedUserRows(clazz, ownerId)
                : mysqlStorageProvider.queryEntryArray(clazz, ownerId, dbSelector);

        if (entryArray != null && localCache != null) {
            localCache.put(key, entryArray);
            entryArray.setOwnerId(ownerId);
            entryArray.setCachePrefix(prefix);
        }
        return entryArray;
    }

    public boolean delete(EntryObject entry, DBSelector dbSelector) {
        if (entry == null) {
            return false;
        }
        Context context = contextLocal.get();
        Map<String, Entry> localCache = context == null ? null : context.getCache();
        for (long ownerId : entry.getOwners()) {
            if (ownerId == -1) {
                continue;
            }
            if (entry.isArrayElement()) {
                String prefix = Entry.getEntryArrayCachePrefix(entry.getClass());
                String key = prefix + ownerId;
                EntryArray entryArray = localCache == null ? null : (EntryArray) localCache.get(key);
                if (!this.mysqlStorageProvider.isDisableMemcache()) {
                    entryArray = this.queryEntryArray(entry.getClass(), ownerId, dbSelector);
                }
                if (entryArray == null) {
                    continue;
                }
                for (int i = 0; i < entryArray.getArray().size(); i++) {
                    EntryObject item = entryArray.getArray().get(i);
                    if (item.getEntryObjectId() == entry.getEntryObjectId()) {
                        entryArray.getArray().remove(item);
                        break;
                    }
                }
                entryArray.setPersistentStatus(EntryStatus.updated);
            }

        }
        saveEntryCache(entry);
        entry.setPersistentStatus(EntryStatus.deleted);
        mysqlStorageProvider.delete(entry);
        return true;
    }

    public boolean delete(EntryObject entry) {
        return delete(entry, null);
    }

    public boolean update(EntryObject entry) {
        return update(entry, null);
    }

    public boolean update(EntryObject entry, DBSelector dbSelector) {
        for (long ownerId : entry.getOwners()) {
            if (ownerId == -1) {
                continue;
            }
            if (entry.isArrayElement()) {
                EntryArray entryArray = this.queryEntryArray(entry.getClass(), ownerId, dbSelector);
                if (entryArray == null) {
                    continue;
                }
                for (int i = 0; i < entryArray.getArray().size(); i++) {
                    EntryObject item = entryArray.getArray().get(i);
                    if (item.getEntryObjectId() == entry.getEntryObjectId()) {
                        entryArray.getArray().set(i, entry);
                        break;
                    }
                }
                entryArray.setPersistentStatus(EntryStatus.updated);
            }
        }
        saveEntryCache(entry);
        mysqlStorageProvider.update(entry, dbSelector);
        entry.setPersistentStatus(EntryStatus.updated);
        return true;
    }

    public <T extends EntryObject> List<T> query(Class<? extends EntryObject> clazz, long ownerId) {
        return query(clazz, ownerId, null);
    }

    public <T extends EntryObject> List<T> query(Class<? extends EntryObject> clazz, long ownerId, DBSelector dbSelector) {
        List<T> list = new ArrayList<T>();
        if (ownerId != -1) {
            EntryArray entryArray = queryEntryArray(clazz, ownerId, dbSelector);
            if (entryArray != null) {
                for (EntryObject obj : entryArray.getArray()) {
                    list.add((T) obj);
                }
            }
        }
        return list;
    }

    public void removeCache(Class<? extends EntryObject> clazz, long ownerId) {
        Map<String, Entry> localCache = contextLocal.get() == null ? null : contextLocal.get().getCache();
        String key = Entry.getEntryArrayCachePrefix(clazz) + ownerId;
        if (localCache != null) {
            localCache.remove(key);
        }
        memcachedClientFactory.getClient().delete(key);
        key = Entry.getEntryCachePrefix(clazz) + ownerId;
        if (localCache != null) {
            localCache.remove(key);
        }
    }

    public Serializable getCache(String key) {
        return (Serializable) memcachedClientFactory.getClient().get(key);
    }

    public void putCache(String key, Serializable obj) {
        putCache(key, obj, ConstantConfig.cache_timeout);
    }

    public void putCache(String key, Serializable obj, int timeout) {
        memcachedClientFactory.getClient().set(key, timeout, obj);
    }

    public MemcachedClientFactory getMemcachedClientFactory() {
        return memcachedClientFactory;
    }

    public void setMemcachedClientFactory(MemcachedClientFactory memcachedClientFactory) {
        this.memcachedClientFactory = memcachedClientFactory;
    }

    public void removeCache(String key) {
        memcachedClientFactory.getClient().delete(key);
    }

    public void beginTransaction(RequestContext context) {
        contextLocal.set(context);
        mysqlStorageProvider.beginTransaction(context);
        worldEntityManager.begin(context);
    }

    public void commitTransaction() throws Exception {
        mysqlStorageProvider.commitTransaction();
        worldEntityManager.commit();
        contextLocal.remove();
    }

    public void rollTransaction() {
        try {
            mysqlStorageProvider.rollTransaction();
        } catch (Throwable e) {
            LoggerService.error(Thread.currentThread().getName() + " rollback db failed", e);
        } finally {
            try { worldEntityManager.rollback(); }
            finally { contextLocal.remove(); }
        }
    }

    public GameMysqlProvider getMysqlStorageProvider() {
        return mysqlStorageProvider;
    }

    public void setMysqlStorageProvider(GameMysqlProvider mysqlStorageProvider) {
        this.mysqlStorageProvider = mysqlStorageProvider;
    }

    public WorldEntityManager getWorldEntityManager() {
        return worldEntityManager;
    }

    public void setWorldEntityManager(WorldEntityManager worldEntityManager) {
        this.worldEntityManager = worldEntityManager;
    }

    public static GameStorageManager getInstance() {
        return instance;
    }

    public JdbcDBTool getDbTool() {
        return mysqlStorageProvider.getDbTool();
    }

    public JdbcDBTool getDbToolByUserId(long userId) {
        return mysqlStorageProvider.getDBToolByOwnerId(UserInfo.class, userId);
    }

    public int getUserServerId(long userId) {
        Integer serverId = mysqlStorageProvider.getOwnerDBId(UserInfo.class, userId);
        if (serverId == null) {
            return ConstantConfig.server_id;
        } else {
            return serverId;
        }
    }

    public int getAllianceServerId(long allianceId) {
        Integer serverId = mysqlStorageProvider.getOwnerDBId(AllianceInfo.class, allianceId);
        if (serverId == null) {
            return ConstantConfig.server_id;
        } else {
            return serverId;
        }
    }

    public JdbcDBTool getDbToolByAllianceId(long allianceId) {
        return mysqlStorageProvider.getDBToolByOwnerId(AllianceInfo.class, allianceId);
    }

    public JdbcDBTool getDbToolByServerId(int serverId) {
        return mysqlStorageProvider.getDbToolByServerId(serverId);
    }

    public JdbcDBTool getActivityDBTool() {
        return activityDBTool;
    }

    public void setActivityDBTool(JdbcDBTool activityDBTool) {
        this.activityDBTool = activityDBTool;
    }

    public JdbcDBTool getCrossAlliBattleDbTool() {
        return crossAlliBattleDbTool;
    }

    public void setCrossDbTool(JdbcDBTool crossDbTool) {
        this.crossAlliBattleDbTool = crossDbTool;
    }

    public JdbcDBTool getCrossKingdomWarDbTool() {
        if (crossKingdomWarDbTool != null) {
            this.mysqlStorageProvider.addActiveDBTool(crossKingdomWarDbTool);
        }
        return crossKingdomWarDbTool;
    }

    public JdbcDBTool getStandaloneCrossKingdomWarDbTool() {
        return crossKingdomWarDbTool;
    }

    public void setCrossKingdomWarDbTool(JdbcDBTool crossKingdomWarDbTool) {
        this.crossKingdomWarDbTool = crossKingdomWarDbTool;
    }

    public RPCTokenManager getTokenManager() {
        return tokenManager;
    }

    public void setTokenManager(RPCTokenManager tokenManager) {
        this.tokenManager = tokenManager;
    }

    public JdbcDBTool getFeedbackDBTool() {
        return feedbackDBTool;
    }

    public void setFeedbackDBTool(JdbcDBTool feedbackDBTool) {
        this.feedbackDBTool = feedbackDBTool;
    }

    public JdbcDBTool getAllivsDbTool() {
        return allivsDbTool;
    }

    public void setAllivsDbTool(JdbcDBTool allivsDbTool) {
        this.allivsDbTool = allivsDbTool;
    }
    
    public JdbcDBTool getReadCrossAlliBattleDbTool() {
        return readCrossAlliBattleDbTool;
    }

    public void setReadCrossAlliBattleDbTool(JdbcDBTool readCrossAlliBattleDbTool) {
        this.readCrossAlliBattleDbTool = readCrossAlliBattleDbTool;
    }
    
    public JdbcDBTool getReadCrossKingdomWarDbTool() {
        return readCrossKingdomWarDbTool;
    }

    public void setReadCrossKingdomWarDbTool(JdbcDBTool readCrossKingdomWarDbTool) {
        this.readCrossKingdomWarDbTool = readCrossKingdomWarDbTool;
    }

    public JdbcDBTool getReadCrossMineDbTool() {
        return readCrossMineDbTool;
    }

    public void setReadCrossMineDbTool(JdbcDBTool readCrossMineDbTool) {
        this.readCrossMineDbTool = readCrossMineDbTool;
    }

    public JdbcDBTool getWriteCrossMineDbTool() {
        return writeCrossMineDbTool;
    }

    public void setWriteCrossMineDbTool(JdbcDBTool writeCrossMineDbTool) {
        this.writeCrossMineDbTool = writeCrossMineDbTool;
    }

//    public JdbcDBTool getWriteSurvivalWarDbTool() {
//        return writeSurvivalWarDbTool;
//    }
//
//    public JdbcDBTool getReadSurvivalWarDbTool() {
//        return readSurvivalWarDbTool;
//    }
//
//    public void setWriteSurvivalWarDbTool(JdbcDBTool writeSurvivalWarDbTool) {
//        this.writeSurvivalWarDbTool = writeSurvivalWarDbTool;
//    }
//
//    public void setReadSurvivalWarDbTool(JdbcDBTool readSurvivalWarDbTool) {
//        this.readSurvivalWarDbTool = readSurvivalWarDbTool;
//    }
}
