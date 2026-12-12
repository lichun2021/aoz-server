package com.camelgames.nppaserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.nppaserver.Bootstrap;
import com.camelgames.nppaserver.rpc.RequestContext;
import com.camelgames.nppaserver.service.LoggerService;
import com.google.common.collect.Maps;

public class WorldNppaEntityManager {

    public static WorldNppaEntityManager instance = new WorldNppaEntityManager();

    private ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();
    private Map<Class<? extends WorldNppaEntity>, Map<Long, WorldNppaEntityProcessor>> processorMap = Maps.newConcurrentMap();

    public void buildProcessor(long warId) {
        Map<Long, WorldNppaEntityProcessor> p = processorMap.get(WorldNppaUser.class);
        if (p == null) {
            p = new HashMap<Long, WorldNppaEntityProcessor>();
            p.put(WorldNppaEntity.NoWar, new WorldNppaUserManager());
            processorMap.put(WorldNppaUser.class, p);
        }
        p = processorMap.get(WorldServer.class);
        if (p == null) {
            p = new HashMap<Long, WorldNppaEntityProcessor>();
            p.put(WorldNppaEntity.NoWar, new WorldServerManager());
            processorMap.put(WorldServer.class, p);
        }
    }

    public void commit() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldNppaEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldNppaEntity entity = cache.get(key);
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
        LinkedHashMap<String, WorldNppaEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldNppaEntity entity = cache.remove(key);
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

    public <T extends WorldNppaEntityProcessor> T getProcessor(Class<? extends WorldNppaEntity> clazz, long warId) {
        Map<Long, WorldNppaEntityProcessor> map = processorMap.get(clazz);
        while (map == null && clazz.getSuperclass() != Object.class) {
            clazz = (Class<? extends WorldNppaEntity>) clazz.getSuperclass();
            map = processorMap.get(clazz);
        }
        T processor = null;
        if (map != null) {
            processor = (T) map.get(warId);
        }
        return processor;
    }

    protected void addEntity(WorldNppaEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).add(entity);
    }

    protected void removeEntity(WorldNppaEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).delete(entity);
        removeContextEntity(entity);
    }

    protected void removeContextEntity(WorldNppaEntity entity) {
        RequestContext.removeCacheWorldEntity(entity);
    }

    protected void updateEntity(WorldNppaEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).update(entity);
    }

    public <T extends WorldNppaEntity> T getEntity(Class<? extends WorldNppaEntity> clazz, long id, long warId) {
        WorldNppaEntity shadowEntity = getRequestContextShadowEntity(clazz, id, warId);
        if (shadowEntity != null && shadowEntity.isCreated()) {
            return (T) shadowEntity;
        } else {
            return (T) getProcessor(clazz, warId).get(id);
        }
    }

    protected WorldNppaEntity getRequestContextShadowEntity(Class<? extends WorldNppaEntity> clazz, long id, long warId) {
        WorldNppaEntity shadowEntity = RequestContext.getCachedWorldEntity(clazz.getSimpleName() + "_" + warId + "_" + id);
        return shadowEntity;
    }

    public String getCurrentContextName() {
        return RequestContext.getCurrentContextName();
    }

    public void removeCacheWorldEntity(WorldNppaEntity shadowEntity) {
        RequestContext.removeCacheWorldEntity(shadowEntity);

    }

    public WorldNppaEntity getCachedWorldEntity(String entityName) {
        return RequestContext.getCachedWorldEntity(entityName);
    }

    public void addCachedWorldEntity(WorldNppaEntity val) {
        RequestContext.addCachedWorldEntity(val);

    }

    public boolean isStarted() {
        return Bootstrap.isStarted();
    }

}
