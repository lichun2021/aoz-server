package com.camelgames.crosskingdomwarserver.world;

import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

public class WorldEntityManager {

    public static WorldEntityManager instance;
    JdbcDBTool dbTool;

    ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();
    HashMap<Class<? extends WorldEntity>, WorldEntityProcessor<? extends WorldEntity>> processors = new HashMap<Class<? extends WorldEntity>, WorldEntityProcessor<? extends WorldEntity>>();

    public WorldEntityManager() {
        instance = this;
    }

    public void onBootstrap() {
        processors.put(WorldServer.class, WorldServerManager.instance);
        processors.put(WorldGroupPurchasingLottery.class, WorldGroupPurchasingLotteryManager.instance);
        processors.put(WorldCatchFish.class, WorldCatchFishManager.instance);
        processors.put(WorldBuildActivityFloor.class, WorldBuildActivityFloorManager.instance);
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
