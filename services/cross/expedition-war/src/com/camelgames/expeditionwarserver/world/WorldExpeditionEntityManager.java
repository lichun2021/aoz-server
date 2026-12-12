package com.camelgames.expeditionwarserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.google.common.collect.Maps;

public class WorldExpeditionEntityManager {

    public static WorldExpeditionEntityManager instance = new WorldExpeditionEntityManager();

    private ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();
    private Map<Class<? extends WorldExpeditionEntity>, Map<Long, WorldExpeditionEntityProcessor>> processorMap = Maps.newConcurrentMap();

    public void buildProcessor(long warId) {
        Map<Long, WorldExpeditionEntityProcessor> p = processorMap.get(WorldExpeditionUser.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            p.put(WorldExpeditionEntity.NoWar, new WorldExpeditionUserManager());
            processorMap.put(WorldExpeditionUser.class, p);
        }
        p = processorMap.get(WorldServer.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            p.put(WorldExpeditionEntity.NoWar, new WorldServerManager());
            processorMap.put(WorldServer.class, p);
        }
        p = processorMap.get(WorldExpeditionWar.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            p.put(WorldExpeditionEntity.NoWar, new WorldExpeditionWarManager());
            processorMap.put(WorldExpeditionWar.class, p);
        }
        p = processorMap.get(WorldExpeditionAlliance.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            p.put(WorldExpeditionEntity.NoWar, new WorldExpeditionAllianceManager());
            processorMap.put(WorldExpeditionAlliance.class, p);
        }

        if (warId == WorldExpeditionEntity.NoWar)
            return;
        p = processorMap.get(ExpeditionBattle.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            processorMap.put(ExpeditionBattle.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new WorldExpeditionBattleManager(warId));
        }

        p = processorMap.get(ExpeditionMarchingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            processorMap.put(ExpeditionMarchingTroop.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new ExpeditionMarchingTroopManager(warId));
        }

        p = processorMap.get(ExpeditionAllianceBattle.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            processorMap.put(ExpeditionAllianceBattle.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new ExpeditionAllianceBattleManager(warId));
        }
        p = processorMap.get(ExpeditionMapNodeDefendingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            processorMap.put(ExpeditionMapNodeDefendingTroop.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new ExpeditionMapNodeTroopManager<ExpeditionMapNodeDefendingTroop>(ExpeditionMapNodeDefendingTroop.class, warId));
        }
        p = processorMap.get(ExpeditionMapNodeMarchingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            processorMap.put(ExpeditionMapNodeMarchingTroop.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new ExpeditionMapNodeTroopManager<ExpeditionMapNodeMarchingTroop>(ExpeditionMapNodeMarchingTroop.class, warId));
        }

        p = processorMap.get(ExpeditionMapNodeWaitingAttackTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            processorMap.put(ExpeditionMapNodeWaitingAttackTroop.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new ExpeditionMapNodeTroopManager<ExpeditionMapNodeWaitingAttackTroop>(ExpeditionMapNodeWaitingAttackTroop.class, warId));
        }

        p = processorMap.get(ExpeditionMapNodeRallyingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            processorMap.put(ExpeditionMapNodeRallyingTroop.class, p);
        }
        if (!p.containsKey(warId)) {
            p.put(warId, new ExpeditionMapNodeTroopManager<ExpeditionMapNodeRallyingTroop>(ExpeditionMapNodeRallyingTroop.class, warId));
        }
        p = processorMap.get(ExpeditionMapNode.class);
        if (p == null) {
            p = new HashMap<Long, WorldExpeditionEntityProcessor>();
            processorMap.put(ExpeditionMapNode.class, p);
        }
        if (!p.containsKey(warId)) {
            LoggerService.debug("load ExpeditionMapNodeManager_log:" + warId);
            p.put(warId, new ExpeditionMapNodeManager(warId));
        }
    }

    public void commit() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldExpeditionEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldExpeditionEntity entity = cache.get(key);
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
        LinkedHashMap<String, WorldExpeditionEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldExpeditionEntity entity = cache.remove(key);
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

    public <T extends WorldExpeditionEntityProcessor> T getProcessor(Class<? extends WorldExpeditionEntity> clazz, long warId) {
        Map<Long, WorldExpeditionEntityProcessor> map = processorMap.get(clazz);
        while (map == null && clazz.getSuperclass() != Object.class) {
            clazz = (Class<? extends WorldExpeditionEntity>) clazz.getSuperclass();
            map = processorMap.get(clazz);
        }
        T processor = null;
        if (map != null) {
            processor = (T) map.get(warId);
        }
        return processor;
    }

    protected void addEntity(WorldExpeditionEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).add(entity);
    }

    protected void removeEntity(WorldExpeditionEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).delete(entity);
        removeContextEntity(entity);
    }

    protected void removeContextEntity(WorldExpeditionEntity entity) {
        RequestContext.removeCacheWorldEntity(entity);
    }

    protected void updateEntity(WorldExpeditionEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId()).update(entity);
    }

    public <T extends WorldExpeditionEntity> T getEntity(Class<? extends WorldExpeditionEntity> clazz, long id, long warId) {
        WorldExpeditionEntity shadowEntity = getRequestContextShadowEntity(clazz, id, warId);
        if (shadowEntity != null && shadowEntity.isCreated()) {
            return (T) shadowEntity;
        } else {
            return (T) getProcessor(clazz, warId).get(id);
        }
    }

    protected WorldExpeditionEntity getRequestContextShadowEntity(Class<? extends WorldExpeditionEntity> clazz, long id, long warId) {
        WorldExpeditionEntity shadowEntity = RequestContext.getCachedWorldEntity(clazz.getSimpleName() + "_" + warId + "_" + id);
        return shadowEntity;
    }

    public String getCurrentContextName() {
        return RequestContext.getCurrentContextName();
    }

    public void removeCacheWorldEntity(WorldExpeditionEntity shadowEntity) {
        RequestContext.removeCacheWorldEntity(shadowEntity);

    }

    public WorldExpeditionEntity getCachedWorldEntity(String entityName) {
        return RequestContext.getCachedWorldEntity(entityName);
    }

    public void addCachedWorldEntity(WorldExpeditionEntity val) {
        RequestContext.addCachedWorldEntity(val);

    }

    public boolean isStarted() {
        return Bootstrap.isStarted();
    }

}
