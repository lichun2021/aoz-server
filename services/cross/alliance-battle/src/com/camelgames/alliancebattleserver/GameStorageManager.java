package com.camelgames.alliancebattleserver;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;

import com.camelgames.alliancebattleserver.bean.AllianceWarBattleLog;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplay;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplayRecord;
import com.camelgames.alliancebattleserver.bean.AllianceWarReplaySnap;
import com.camelgames.alliancebattleserver.bean.GlobalBattleFieldWar;
import com.camelgames.alliancebattleserver.bean.ItemUseRecord;
import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.configs.AllianceWarConstantConfig;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleBestWar;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleCostItemSuccess;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleFighter;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleMatchFlag;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleRecommentWar;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleReport;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleReportResult;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleRequestOrder;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.cross.bean.CrossServerConfig;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.cross.bean.CrossUserWar;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.Context;
import com.camelgames.storage.Entry;
import com.camelgames.storage.EntryArray;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.EntryStatus;
import com.camelgames.storage.MemcachedClientFactory;
import com.camelgames.storage.mysql.MysqlStorageProvider;

public class GameStorageManager {
    protected MemcachedClientFactory memcachedClientFactory;
    protected MysqlStorageProvider mysqlStorageProvider;
    protected WorldEntityManager worldEntityManager;
    protected ConcurrentHashMap<Class<? extends EntryObject>, MysqlStorageProvider> entryClassProviderMap = new ConcurrentHashMap<Class<? extends EntryObject>, MysqlStorageProvider>();
    ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();

    public void init() {
        entryClassProviderMap.clear();
        addSupportedClassToProvider(mysqlStorageProvider, TroopInfo.class);
        addSupportedClassToProvider(mysqlStorageProvider, CrossUserArmy.class);
        addSupportedClassToProvider(mysqlStorageProvider, AlliBattle.class);
        addSupportedClassToProvider(mysqlStorageProvider, CrossUser.class);
        addSupportedClassToProvider(mysqlStorageProvider, AlliBattleReport.class);
        addSupportedClassToProvider(mysqlStorageProvider, CrossAllianceExt.class);
        addSupportedClassToProvider(mysqlStorageProvider, CrossAlliance.class);
        addSupportedClassToProvider(mysqlStorageProvider, CrossUserWar.class);
        addSupportedClassToProvider(mysqlStorageProvider, AllianceWarReplayRecord.class);
        addSupportedClassToProvider(mysqlStorageProvider, AlliBattleRequestOrder.class);
        addSupportedClassToProvider(mysqlStorageProvider, ItemUseRecord.class);
        addSupportedClassToProvider(mysqlStorageProvider, AllianceWarReplay.class);
        addSupportedClassToProvider(mysqlStorageProvider, CrossServerConfig.class);
        addSupportedClassToProvider(mysqlStorageProvider, AlliBattleReportResult.class);
        addSupportedClassToProvider(mysqlStorageProvider, AlliBattleCostItemSuccess.class);
        addSupportedClassToProvider(mysqlStorageProvider, GlobalBattleFieldWar.class);
        addSupportedClassToProvider(mysqlStorageProvider, AllianceWarReplaySnap.class);
        addSupportedClassToProvider(mysqlStorageProvider, AlliBattleRecommentWar.class);
        addSupportedClassToProvider(mysqlStorageProvider, AlliBattleBestWar.class);
        addSupportedClassToProvider(mysqlStorageProvider, AlliBattleMatchFlag.class);
        addSupportedClassToProvider(mysqlStorageProvider, AlliBattleFighter.class);
        addSupportedClassToProvider(mysqlStorageProvider, AllianceWarBattleLog.class);
    }

    protected void addSupportedClassToProvider(MysqlStorageProvider storageProvider, Class<? extends EntryObject> clazz) {
        for (Class clazz2 : entryClassProviderMap.keySet()) {
            CacheAnnotation anno1 = clazz.getAnnotation(CacheAnnotation.class);
            CacheAnnotation anno2 = (CacheAnnotation) clazz2.getAnnotation(CacheAnnotation.class);
            if (StringUtils.equals(anno1.prefix(), anno2.prefix())) {
                LoggerService.error("anno1Class:{},anno2Class:{}", clazz.getSimpleName(), clazz2.getSimpleName());
                throw RPCExceptions.unknow();
            }

        }
        entryClassProviderMap.put(clazz, storageProvider);
    }

    @SuppressWarnings("unchecked")
    public <T extends EntryObject> T get(Class<? extends EntryObject> clazz, long entryObjectId) {
        if (entryObjectId == -1) {
            return null;
        }
        String key = Entry.getEntryCachePrefix(clazz) + entryObjectId;
        Context context = contextLocal.get();
        EntryObject entry = context == null ? null : (EntryObject) context.getCache().get(key);
        if (entry == null) {
            entry = entryClassProviderMap.get(clazz).get(null, clazz, entryObjectId);
        } else if (entry.getPersistentStatus() == EntryStatus.deleted) {
            return null;
        }
        if (context != null && entry != null) {
            context.getCache().put(key, entry);
        }

        return (T) entry;
    }

    public boolean create(EntryObject entry) {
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
                    entryArray = this.queryEntryArray(entry.getClass(), ownerId);
                }
                if (entryArray != null) {
                    entryArray.getArray().add(entry);
                    entryArray.setPersistentStatus(EntryStatus.updated);
                }
            }
        }
        entryClassProviderMap.get(entry.getClass()).create(entry);
        if (localCache != null) {
            String prefix = Entry.getEntryCachePrefix(entry.getClass());
            String key = prefix + entry.getEntryObjectId();
            localCache.put(key, entry);
        }
        entry.setPersistentStatus(EntryStatus.fresh);
        return true;
    }

    private EntryArray queryEntryArray(Class<? extends EntryObject> clazz, long ownerId) {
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
        entryArray = entryClassProviderMap.get(clazz).queryEntryArray(clazz, ownerId, null);

        if (entryArray != null && localCache != null) {
            localCache.put(key, entryArray);
            entryArray.setOwnerId(ownerId);
            entryArray.setCachePrefix(prefix);
        }
        return entryArray;
    }

    public boolean delete(EntryObject entry) {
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
                    entryArray = this.queryEntryArray(entry.getClass(), ownerId);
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
        if (localCache != null) {
            String prefix = Entry.getEntryCachePrefix(entry.getClass());
            String key = prefix + entry.getEntryObjectId();
            entry.setPersistentStatus(EntryStatus.deleted);
            localCache.put(key, entry);
        }
        entryClassProviderMap.get(entry.getClass()).delete(entry);
        return true;
    }

    public boolean update(EntryObject entry) {
        Map<String, Entry> localCache = contextLocal.get() == null ? null : contextLocal.get().getCache();
        for (long ownerId : entry.getOwners()) {
            if (ownerId == -1) {
                continue;
            }
            if (entry.isArrayElement()) {
                // String prefix =
                // Entry.getEntryArrayCachePrefix(entry.getClass());
                // String key = prefix + ownerId;
                // EntryArray entryArray = localCache == null ? null :
                // (EntryArray) localCache.get(key);
                // if (!this.mysqlStorageProvider.isDisableMemcache()) {
                EntryArray entryArray = this.queryEntryArray(entry.getClass(), ownerId);
                // }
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
        if (localCache != null) {
            String prefix = Entry.getEntryCachePrefix(entry.getClass());
            String key = prefix + entry.getEntryObjectId();
            localCache.put(key, entry);
        }
        entryClassProviderMap.get(entry.getClass()).update(entry);
        entry.setPersistentStatus(EntryStatus.updated);
        return true;
    }

    @SuppressWarnings("unchecked")
    public <T extends EntryObject> List<T> query(Class<? extends EntryObject> clazz, long ownerId) {
        List<T> list = new ArrayList<T>();
        if (ownerId != -1) {
            EntryArray entryArray = queryEntryArray(clazz, ownerId);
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
        memcachedClientFactory.getClient().delete(key);
    }

    public Serializable getCache(String key) {
        return (Serializable) memcachedClientFactory.getClient().get(key);
    }

    public void putCache(String key, Serializable obj) {
        putCache(key, obj, AllianceWarConstantConfig.cache_timeout);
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
        mysqlStorageProvider.rollTransaction();
        worldEntityManager.rollback();
        contextLocal.remove();
    }

    public MysqlStorageProvider getMysqlStorageProvider() {
        return mysqlStorageProvider;
    }

    public void setMysqlStorageProvider(MysqlStorageProvider mysqlStorageProvider) {
        this.mysqlStorageProvider = mysqlStorageProvider;
    }

    public WorldEntityManager getWorldEntityManager() {
        return worldEntityManager;
    }

    public void setWorldEntityManager(WorldEntityManager worldEntityManager) {
        this.worldEntityManager = worldEntityManager;
    }

}
