package com.camelgames.crosslabaserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.crosslabaserver.Bootstrap;
import com.camelgames.crosslabaserver.rpc.RequestContext;
import com.camelgames.crosslabaserver.service.LoggerService;
import com.google.common.collect.Maps;

public class WorldLabaEntityManager {

    public static WorldLabaEntityManager instance = new WorldLabaEntityManager();

    private ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();
    private Map<Class<? extends WorldLabaEntity>, Map<Long, WorldLabaEntityProcessor>> processorMap = Maps.newConcurrentMap();

    public void buildProcessor(long warId) {
        Map<Long, WorldLabaEntityProcessor> p = processorMap.get(WorldLabaUser.class);
        if (p == null) {
            p = new HashMap<Long, WorldLabaEntityProcessor>();
            p.put(WorldLabaEntity.NoWar, new WorldLabaUserManager());
            processorMap.put(WorldLabaUser.class, p);
        }
        p = processorMap.get(WorldLabaServer.class);
        if (p == null) {
            p = new HashMap<Long, WorldLabaEntityProcessor>();
            p.put(WorldLabaEntity.NoWar, new WorldLabaServerManager());
            processorMap.put(WorldLabaServer.class, p);
        }
        p = processorMap.get(WorldLabaAlli.class);
        if (p == null) {
            p = new HashMap<Long, WorldLabaEntityProcessor>();
            p.put(WorldLabaEntity.NoWar, new WorldLabaAlliManager());
            processorMap.put(WorldLabaAlli.class, p);
        }
        p = processorMap.get(WorldLabaAct.class);
        if (p == null) {
            p = new HashMap<Long, WorldLabaEntityProcessor>();
            p.put(WorldLabaEntity.NoWar, new WorldLabaActManager());
            processorMap.put(WorldLabaAct.class, p);
        }
        if (warId == WorldLabaEntity.NoWar)
            return;
    }

    public void commit() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldLabaEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldLabaEntity entity = cache.get(key);
            if (entity != null) {
                entity.commit();
            } else {
                LoggerService.error("{} commit {} error, context {}", Thread.currentThread().getName(), key, RequestContext.getCurrentLogItem().toString());
            }
        }
        contextLocal.set(null);
    }

    public void rollback() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldLabaEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldLabaEntity entity = cache.remove(key);
            if (entity != null) {
                entity.rollback();
            } else {
                LoggerService.error("{} commit {} error, context {}", Thread.currentThread().getName(), key, RequestContext.getCurrentLogItem().toString());
            }
        }
        contextLocal.set(null);
    }

    public void begin(RequestContext context) {
        contextLocal.set(context);
    }

    public <T extends WorldLabaEntityProcessor> T getProcessor(Class<? extends WorldLabaEntity> clazz, long warId) {
        Map<Long, WorldLabaEntityProcessor> map = processorMap.get(clazz);
        while (map == null && clazz.getSuperclass() != Object.class) {
            clazz = (Class<? extends WorldLabaEntity>) clazz.getSuperclass();
            map = processorMap.get(clazz);
        }
        T processor = null;
        if (map != null) {
            processor = (T) map.get(warId);
        }
        return processor;
    }

    protected void addEntity(WorldLabaEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).add(entity);
    }

    protected void removeEntity(WorldLabaEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).delete(entity);
        removeContextEntity(entity);
    }

    protected void removeContextEntity(WorldLabaEntity entity) {
        RequestContext.removeCacheWorldEntity(entity);
    }

    protected void updateEntity(WorldLabaEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).update(entity);
    }

    public <T extends WorldLabaEntity> T getEntity(Class<? extends WorldLabaEntity> clazz, long id, long warId) {
        WorldLabaEntity shadowEntity = getRequestContextShadowEntity(clazz, id, warId);
        if (shadowEntity != null && shadowEntity.isCreated()) {
            return (T) shadowEntity;
        } else {
            return (T) getProcessor(clazz, warId).get(id);
        }
    }

    protected WorldLabaEntity getRequestContextShadowEntity(Class<? extends WorldLabaEntity> clazz, long id, long warId) {
        WorldLabaEntity shadowEntity = RequestContext.getCachedWorldEntity(clazz.getSimpleName() + "_" + warId + "_" + id);
        return shadowEntity;
    }

    public String getCurrentContextName() {
        return RequestContext.getCurrentContextName();
    }

    public void removeCacheWorldEntity(WorldLabaEntity shadowEntity) {
        RequestContext.removeCacheWorldEntity(shadowEntity);

    }

    public WorldLabaEntity getCachedWorldEntity(String entityName) {
        return RequestContext.getCachedWorldEntity(entityName);
    }

    public void addCachedWorldEntity(WorldLabaEntity val) {
        RequestContext.addCachedWorldEntity(val);

    }

    public boolean isStarted() {
        return Bootstrap.isStarted();
    }

}
