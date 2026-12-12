package com.camelgames.crossmineserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.crossmineserver.Bootstrap;
import com.camelgames.crossmineserver.rpc.RequestContext;
import com.camelgames.crossmineserver.service.CrossMineLoggerService;
import com.google.common.collect.Maps;

@SuppressWarnings("rawtypes")
public class WorldCrossMineEntityManager {

    public static WorldCrossMineEntityManager instance = new WorldCrossMineEntityManager();

    private ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();

    private Map<Class<? extends WorldCrossMineEntity>, WorldCrossMineEntityProcessor> processors = Maps.newConcurrentMap();

    public void buildProcessor() {
        processors.put(CrossMineNode.class, new CrossMineNodeManager());
        processors.put(WorldCrossMineUserBattle.class, new WorldCrossMineUserBattleManager());
        //        Map<Long, WorldLabaEntityProcessor> p = processorMap.get(WorldLabaUser.class);
        //        if (p == null) {
        //            p = new HashMap<Long, WorldLabaEntityProcessor>();
        //            p.put(WorldCrossMineEntity.NoWar, new WorldLabaUserManager());
        //            processorMap.put(WorldLabaUser.class, p);
        //        }
        //        p = processorMap.get(WorldLabaServer.class);
        //        if (p == null) {
        //            p = new HashMap<Long, WorldLabaEntityProcessor>();
        //            p.put(WorldCrossMineEntity.NoWar, new WorldLabaServerManager());
        //            processorMap.put(WorldLabaServer.class, p);
        //        }
        //        p = processorMap.get(WorldLabaAlli.class);
        //        if (p == null) {
        //            p = new HashMap<Long, WorldLabaEntityProcessor>();
        //            p.put(WorldCrossMineEntity.NoWar, new WorldLabaAlliManager());
        //            processorMap.put(WorldLabaAlli.class, p);
        //        }
        //        p = processorMap.get(WorldLabaAct.class);
        //        if (p == null) {
        //            p = new HashMap<Long, WorldLabaEntityProcessor>();
        //            p.put(WorldCrossMineEntity.NoWar, new WorldLabaActManager());
        //            processorMap.put(WorldLabaAct.class, p);
        //        }
        //        if (warId == WorldCrossMineEntity.NoWar)
        //            return;
    }

    public void commit() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldCrossMineEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldCrossMineEntity entity = cache.get(key);
            if (entity != null) {
                entity.commit();
            } else {
                CrossMineLoggerService.error("{} commit {} error, context {}", Thread.currentThread().getName(), key, RequestContext.getCurrentLogItem().toString());
            }
        }
        contextLocal.set(null);
    }

    public void rollback() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldCrossMineEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldCrossMineEntity entity = cache.remove(key);
            if (entity != null) {
                entity.rollback();
            } else {
                CrossMineLoggerService.error("{} commit {} error, context {}", Thread.currentThread().getName(), key, RequestContext.getCurrentLogItem().toString());
            }
        }
        contextLocal.set(null);
    }

    public void begin(RequestContext context) {
        contextLocal.set(context);
    }

    public <T extends WorldCrossMineEntityProcessor> T getProcessor(Class<? extends WorldCrossMineEntity> clazz) {
        T processor = (T) processors.get(clazz);
        while (processor == null && clazz.getSuperclass() != Object.class) {
            clazz = (Class<? extends WorldCrossMineEntity>) clazz.getSuperclass();
            processor = (T) processors.get(clazz);
        }
        return processor;
    }


    protected void addEntity(WorldCrossMineEntity entity) {
        getProcessor(entity.getClass()).add(entity);
    }

    protected void removeEntity(WorldCrossMineEntity entity) {
        getProcessor(entity.getClass()).delete(entity);
        removeContextEntity(entity);
    }

    protected void removeContextEntity(WorldCrossMineEntity entity) {
        RequestContext.removeCacheWorldEntity(entity);
    }

    protected void updateEntity(WorldCrossMineEntity entity) {
        getProcessor(entity.getClass()).update(entity);
    }

    public <T extends WorldCrossMineEntity> T getEntity(Class<? extends WorldCrossMineEntity> clazz, long id) {
        WorldCrossMineEntity shadowEntity = getRequestContextShadowEntity(clazz, id);
        if (shadowEntity != null && shadowEntity.isCreated()) {
            return (T) shadowEntity;
        } else {
            return (T) getProcessor(clazz).get(id);
        }
    }

    protected WorldCrossMineEntity getRequestContextShadowEntity(Class<? extends WorldCrossMineEntity> clazz, long id) {
        WorldCrossMineEntity shadowEntity = RequestContext.getCachedWorldEntity(clazz.getSimpleName() + "_" + id);
        return shadowEntity;
    }

    public String getCurrentContextName() {
        return RequestContext.getCurrentContextName();
    }

    public void removeCacheWorldEntity(WorldCrossMineEntity shadowEntity) {
        RequestContext.removeCacheWorldEntity(shadowEntity);

    }

    public WorldCrossMineEntity getCachedWorldEntity(String entityName) {
        return RequestContext.getCachedWorldEntity(entityName);
    }

    public void addCachedWorldEntity(WorldCrossMineEntity val) {
        RequestContext.addCachedWorldEntity(val);

    }

    public boolean isStarted() {
        return Bootstrap.isStarted();
    }

}
