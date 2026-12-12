package com.camelgames.alliancebattleserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;

public class WorldEntityManager {
    public static WorldEntityManager instance;
    JdbcDBTool dbTool;

    ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();
    HashMap<Class<? extends WorldEntity>, WorldEntityProcessor> processors = new HashMap<Class<? extends WorldEntity>, WorldEntityProcessor>();

    public WorldEntityManager() {
        instance = this;
    }

    public void onBootstrap() {
        processors.put(WorldServer.class, WorldServerManager.instance);
        processors.put(AllianceWarMapNode.class, AllianceWarMapNodeManager.instance);
        processors.put(AllianceWarMarch.class, AllianceWarMarchManager.instance);
        processors.put(NodeBattle.class, WorldNodeBattleManager.instance);
        processors.put(WorldAllianceWar.class, WorldAllianceWarManager.instance);
        processors.put(AlliBattleUserLock.class, AlliBattleUserLockManager.instance);
        processors.put(AllianceWarBattleWatcher.class, AllianceWarBattleWatcherManager.instance);
        processors.put(WorldWatchingBattle.class, WorldWatchingBattleManager.instance);
        processors.put(WorldAlliBattleReplayRecordList.class, WorldAlliBattleReplayManager.instance);
    }

    public void commit() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldEntity entity = cache.get(key);
            if (entity != null) {
                entity.commit();
            } else {
                LoggerService.error("commit {} error, context {}", key, RequestContext.getCurrentLogItem().toString());
            }
        }
        contextLocal.set(null);
    }

    public void rollback() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldEntity entity = cache.remove(key);
            if (entity != null) {
                entity.rollback();
            } else {
                LoggerService.error("commit {} error, context {}", key, RequestContext.getCurrentLogItem().toString());
            }
        }
        contextLocal.set(null);
    }

    public void begin(RequestContext context) {
        contextLocal.set(context);
    }

    <T extends WorldEntityProcessor> T getProcessor(Class<? extends WorldEntity> clazz) {
        T processor = (T) processors.get(clazz);
        while (processor == null && clazz.getSuperclass() != Object.class) {
            clazz = (Class<? extends WorldEntity>) clazz.getSuperclass();
            processor = (T) processors.get(clazz);
        }
        return processor;
    }

    void addEntity(WorldEntity entity) {
        getProcessor(entity.getClass()).add(entity);
    }

    void removeEntity(WorldEntity entity) {
        getProcessor(entity.getClass()).delete(entity);
        RequestContext.removeCacheWorldEntity(entity);
    }

    void updateEntity(WorldEntity entity) {
        getProcessor(entity.getClass()).update(entity);
    }

    <T extends WorldEntity> T getEntity(Class<? extends WorldEntity> clazz, long id) {
        WorldEntity shadowEntity = RequestContext.getCachedWorldEntity(clazz.getSimpleName() + id);
        if (shadowEntity != null && shadowEntity.isCreated()) {
            return (T) shadowEntity;
        } else {
            return (T) getProcessor(clazz).get(id);
        }
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

}
