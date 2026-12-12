package com.camelgames.survialwarserver.world;


import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.service.LoggerService;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WorldSurvivalEntityManager {
    public static WorldSurvivalEntityManager instance = new WorldSurvivalEntityManager();

    private ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();
    private Map<Class<? extends WorldSurvivalEntity>, Map<Long, WorldSurvivalEntityProcessor>> processorMap = Maps.newConcurrentMap();

    public void buildProcessor(long warId) {
        // TODO
        Map<Long, WorldSurvivalEntityProcessor> p = processorMap.computeIfAbsent(WorldServer.class, K -> new HashMap<>());
        p.computeIfAbsent(WorldSurvivalEntity.NoWar, k -> new WorldServerManager());
        
        p = processorMap.computeIfAbsent(WorldSurvivalUser.class, K -> new HashMap<>());
        p.computeIfAbsent(WorldSurvivalEntity.NoWar, k -> new WorldSurvivalUserManager());
        
        p = processorMap.computeIfAbsent(WorldSurvivalWar.class, K -> new HashMap<>());
        p.computeIfAbsent(WorldSurvivalEntity.NoWar, k -> new WorldSurvivalWarManager());
        
        p = processorMap.computeIfAbsent(WorldSurvivalAlliance.class, K -> new HashMap<>());
        p.computeIfAbsent(WorldSurvivalEntity.NoWar, k -> new WorldSurvivalAllianceManager());
        
        p = processorMap.computeIfAbsent(SurvivalMapNode.class, k -> new HashMap<>());
        p.computeIfAbsent(warId, k -> new SurvivalMapNodeManager(warId));
        
        p = processorMap.computeIfAbsent(SurvivalBattle.class, k -> new HashMap<>());
        p.computeIfAbsent(warId, k -> new WorldSurvivalBattleManager(warId));
        
        p = processorMap.computeIfAbsent(SurvivalMarchingTroop.class, k -> new HashMap<>());
        p.computeIfAbsent(warId, k -> new SurvivalMarchingTroopManager(warId));
        
        p = processorMap.computeIfAbsent(SurvivalAllianceBattle.class, k -> new HashMap<>());
        p.computeIfAbsent(warId, k -> new SurvivalAllianceBattleManager(warId));
        
        p = processorMap.computeIfAbsent(SurvivalMapNodeDefendingTroop.class, k -> new HashMap<>());
        p.computeIfAbsent(warId, k -> new SurvivalMapNodeTroopManager<SurvivalMapNodeDefendingTroop>(SurvivalMapNodeDefendingTroop.class,warId));
        
        p = processorMap.computeIfAbsent(SurvivalMapNodeMarchingTroop.class, k -> new HashMap<>());
        p.computeIfAbsent(warId, k -> new SurvivalMapNodeTroopManager<SurvivalMapNodeMarchingTroop>(SurvivalMapNodeMarchingTroop.class,warId));
        
        p = processorMap.computeIfAbsent(SurvivalMapNodeWaitingAttackTroop.class, k -> new HashMap<>());
        p.computeIfAbsent(warId, k -> new SurvivalMapNodeTroopManager<SurvivalMapNodeWaitingAttackTroop>(SurvivalMapNodeWaitingAttackTroop.class,warId));

        p = processorMap.computeIfAbsent(SurvivalAllianceBattleNode.class, k-> new HashMap<>());
        p.computeIfAbsent(warId, k -> new SurvivalAllianceBattleNodeManager());

    }
    public void commit() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldSurvivalEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldSurvivalEntity entity = cache.get(key);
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
        LinkedHashMap<String, WorldSurvivalEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldSurvivalEntity entity = cache.remove(key);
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

    public <T extends WorldSurvivalEntityProcessor> T getProcessor(Class<? extends WorldSurvivalEntity> clazz, long warId) {
        Map<Long, WorldSurvivalEntityProcessor> map = processorMap.get(clazz);
        while (map == null && clazz.getSuperclass() != Object.class) {
            clazz = (Class<? extends WorldSurvivalEntity>) clazz.getSuperclass();
            map = processorMap.get(clazz);
        }
        T processor = null;
        if (map != null) {
            processor = (T) map.get(warId);
        }
        return processor;
    }

    protected void addEntity(WorldSurvivalEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).add(entity);
    }

    protected void removeEntity(WorldSurvivalEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).delete(entity);
        removeContextEntity(entity);
    }

    protected void removeContextEntity(WorldSurvivalEntity entity) {
        RequestContext.removeCacheWorldEntity(entity);
    }

    protected void updateEntity(WorldSurvivalEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).update(entity);
    }

    public <T extends WorldSurvivalEntity> T getEntity(Class<? extends WorldSurvivalEntity> clazz, long id, long warId) {
        WorldSurvivalEntity shadowEntity = getRequestContextShadowEntity(clazz, id, warId);
        if (shadowEntity != null && shadowEntity.isCreated()) {
            return (T) shadowEntity;
        } else {
            return (T) getProcessor(clazz, warId).get(id);
        }
    }

    protected WorldSurvivalEntity getRequestContextShadowEntity(Class<? extends WorldSurvivalEntity> clazz, long id, long warId) {
        WorldSurvivalEntity shadowEntity = RequestContext.getCachedWorldEntity(clazz.getSimpleName() + "_" + warId + "_" + id);
        return shadowEntity;
    }

    public String getCurrentContextName() {
        return RequestContext.getCurrentContextName();
    }

    public void removeCacheWorldEntity(WorldSurvivalEntity shadowEntity) {
        RequestContext.removeCacheWorldEntity(shadowEntity);

    }

    public WorldSurvivalEntity getCachedWorldEntity(String entityName) {
        return RequestContext.getCachedWorldEntity(entityName);
    }

    public void addCachedWorldEntity(WorldSurvivalEntity val) {
        RequestContext.addCachedWorldEntity(val);

    }

    public boolean isStarted() {
        return Bootstrap.isStarted();
    }
}
