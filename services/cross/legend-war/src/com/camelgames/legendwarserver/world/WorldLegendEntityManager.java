package com.camelgames.legendwarserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.legendwarserver.Bootstrap;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.service.LoggerService;
import com.google.common.collect.Maps;

public class WorldLegendEntityManager {

    public static WorldLegendEntityManager instance = new WorldLegendEntityManager();

    private ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();
    private Map<Class<? extends WorldLegendEntity>, Map<Long, WorldLegendEntityProcessor>> processorMap = Maps.newConcurrentMap();

    public void buildProcessor(long warId) {
        Map<Long, WorldLegendEntityProcessor> p = processorMap.get(WorldLegendUser.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            p.put(WorldLegendEntity.NoWar, new WorldLegendUserManager());
            processorMap.put(WorldLegendUser.class, p);
        }
        p = processorMap.get(WorldServer.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            p.put(WorldLegendEntity.NoWar, new WorldServerManager());
            processorMap.put(WorldServer.class, p);
        }
        p = processorMap.get(WorldLegendWar.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            p.put(WorldLegendEntity.NoWar, new WorldLegendWarManager());
            processorMap.put(WorldLegendWar.class, p);
        }
        p = processorMap.get(WorldLegendAlliance.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            p.put(WorldLegendEntity.NoWar, new WorldLegendAllianceManager());
            processorMap.put(WorldLegendAlliance.class, p);
        }

        if (warId == WorldLegendEntity.NoWar)
            return;
        p = processorMap.get(LegendBattle.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            processorMap.put(LegendBattle.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new WorldLegendBattleManager(warId));
        }

        p = processorMap.get(LegendMarchingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            processorMap.put(LegendMarchingTroop.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new LegendMarchingTroopManager(warId));
        }

        p = processorMap.get(LegendAllianceBattle.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            processorMap.put(LegendAllianceBattle.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new LegendAllianceBattleManager(warId));
        }
        p = processorMap.get(LegendMapNodeDefendingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            processorMap.put(LegendMapNodeDefendingTroop.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new LegendMapNodeTroopManager<LegendMapNodeDefendingTroop>(LegendMapNodeDefendingTroop.class, warId));
        }
        p = processorMap.get(LegendMapNodeMarchingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            processorMap.put(LegendMapNodeMarchingTroop.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new LegendMapNodeTroopManager<LegendMapNodeMarchingTroop>(LegendMapNodeMarchingTroop.class, warId));
        }

        p = processorMap.get(LegendMapNodeWaitingAttackTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            processorMap.put(LegendMapNodeWaitingAttackTroop.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new LegendMapNodeTroopManager<LegendMapNodeWaitingAttackTroop>(LegendMapNodeWaitingAttackTroop.class, warId));
        }

        p = processorMap.get(LegendMapNodeRallyingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            processorMap.put(LegendMapNodeRallyingTroop.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new LegendMapNodeTroopManager<LegendMapNodeRallyingTroop>(LegendMapNodeRallyingTroop.class, warId));
        }
        p = processorMap.get(LegendMapNode.class);
        if (p == null) {
            p = new HashMap<Long, WorldLegendEntityProcessor>();
            processorMap.put(LegendMapNode.class, p);
        }
        if (!p.containsKey(warId)) {
            LoggerService.debug("load LegendMapNodeManager_log:" + warId);
            p.put(warId, new LegendMapNodeManager(warId));
        }
    }

    public void commit() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldLegendEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldLegendEntity entity = cache.get(key);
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
        LinkedHashMap<String, WorldLegendEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldLegendEntity entity = cache.remove(key);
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

    public <T extends WorldLegendEntityProcessor> T getProcessor(Class<? extends WorldLegendEntity> clazz, long warId) {
        Map<Long, WorldLegendEntityProcessor> map = processorMap.get(clazz);
        while (map == null && clazz.getSuperclass() != Object.class) {
            clazz = (Class<? extends WorldLegendEntity>) clazz.getSuperclass();
            map = processorMap.get(clazz);
        }
        T processor = null;
        if (map != null) {
            processor = (T) map.get(warId);
        }
        return processor;
    }

    protected void addEntity(WorldLegendEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).add(entity);
    }

    protected void removeEntity(WorldLegendEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).delete(entity);
        removeContextEntity(entity);
    }

    protected void removeContextEntity(WorldLegendEntity entity) {
        RequestContext.removeCacheWorldEntity(entity);
    }

    protected void updateEntity(WorldLegendEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).update(entity);
    }

    public <T extends WorldLegendEntity> T getEntity(Class<? extends WorldLegendEntity> clazz, long id, long warId) {
        WorldLegendEntity shadowEntity = getRequestContextShadowEntity(clazz, id, warId);
        if (shadowEntity != null && shadowEntity.isCreated()) {
            return (T) shadowEntity;
        } else {
            return (T) getProcessor(clazz, warId).get(id);
        }
    }

    protected WorldLegendEntity getRequestContextShadowEntity(Class<? extends WorldLegendEntity> clazz, long id, long warId) {
        WorldLegendEntity shadowEntity = RequestContext.getCachedWorldEntity(clazz.getSimpleName() + "_" + warId + "_" + id);
        return shadowEntity;
    }

    public String getCurrentContextName() {
        return RequestContext.getCurrentContextName();
    }

    public void removeCacheWorldEntity(WorldLegendEntity shadowEntity) {
        RequestContext.removeCacheWorldEntity(shadowEntity);

    }

    public WorldLegendEntity getCachedWorldEntity(String entityName) {
        return RequestContext.getCachedWorldEntity(entityName);
    }

    public void addCachedWorldEntity(WorldLegendEntity val) {
        RequestContext.addCachedWorldEntity(val);

    }

    public boolean isStarted() {
        return Bootstrap.isStarted();
    }

}
