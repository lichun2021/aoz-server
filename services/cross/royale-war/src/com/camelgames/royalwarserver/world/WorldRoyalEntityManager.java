package com.camelgames.royalwarserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.service.LoggerService;
import com.google.common.collect.Maps;

public class WorldRoyalEntityManager {

    public static WorldRoyalEntityManager instance = new WorldRoyalEntityManager();

    private ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();
    private Map<Class<? extends WorldRoyalEntity>, Map<Long, WorldRoyalEntityProcessor>> processorMap = Maps.newConcurrentMap();


    private void buildProcessor() {

    }

    public void buildProcessor(long warId) {
        Map<Long, WorldRoyalEntityProcessor> p = processorMap.get(WorldRoyalUser.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            p.put(WorldRoyalEntity.NoWar * 10 + WorldRoyalEntity.NoBattleField, new WorldRoyalUserManager());
            processorMap.put(WorldRoyalUser.class, p);
        }
        p = processorMap.get(WorldServer.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            p.put(WorldRoyalEntity.NoWar * 10 + WorldRoyalEntity.NoBattleField, new WorldServerManager());
            processorMap.put(WorldServer.class, p);
        }
        p = processorMap.get(WorldRoyalWar.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            p.put(WorldRoyalEntity.NoWar * 10 + WorldRoyalEntity.NoBattleField, new WorldRoyalWarManager());
            processorMap.put(WorldRoyalWar.class, p);
        }
        p = processorMap.get(WorldRoyalAlliance.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            p.put(WorldRoyalEntity.NoWar* 10 + WorldRoyalEntity.NoBattleField, new WorldRoyalAllianceManager());
            processorMap.put(WorldRoyalAlliance.class, p);
        }

        if (warId == WorldRoyalEntity.NoWar)
            return;
        
        p = processorMap.get(RoyalBattle.class);
        if (p == null) {
        	p = new HashMap<Long, WorldRoyalEntityProcessor>();
        	processorMap.put(RoyalBattle.class, p);
        }
        for (int i = 1; i <= 7; i++) {
            long id = warId * 10 + i;
            if (!p.containsKey(id)) {
                p.put(id, new WorldRoyalBattleManager(warId, i));
            }
        }
        p = processorMap.get(RoyalMarchingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            processorMap.put(RoyalMarchingTroop.class, p);
        }
        for (int i = 1; i <= 7; i++) {
            long id = warId * 10 + i;
            if (!p.containsKey(id)) {
                p.put(id, new RoyalMarchingTroopManager(warId, i));
            }
        }

        p = processorMap.get(RoyalAllianceBattle.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            processorMap.put(RoyalAllianceBattle.class, p);
        }
        long royalAllianceBattleManagerId = warId * 10 + WorldRoyalEntity.NoBattleField;
        if (!p.containsKey(royalAllianceBattleManagerId)) {
            p.put(royalAllianceBattleManagerId, new RoyalAllianceBattleManager(warId));
        }
        
        
        p = processorMap.get(RoyalMapNodeDefendingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            processorMap.put(RoyalMapNodeDefendingTroop.class, p);
        }
        for (int i = 1; i <= 7; i++) {
            long id = warId * 10 + i;
            if (!p.containsKey(id)) {
                p.put(id, new RoyalMapNodeTroopManager<RoyalMapNodeDefendingTroop>(RoyalMapNodeDefendingTroop.class, warId, i));
            }
        }
        p = processorMap.get(RoyalMapNodeMarchingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            processorMap.put(RoyalMapNodeMarchingTroop.class, p);
        }
        for (int i = 1; i <= 7; i++) {
            long id = warId * 10 + i;
            if (!p.containsKey(id)) {
                p.put(id, new RoyalMapNodeTroopManager<RoyalMapNodeMarchingTroop>(RoyalMapNodeMarchingTroop.class, warId, i));
            }
        }

        p = processorMap.get(RoyalMapNodeWaitingAttackTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            processorMap.put(RoyalMapNodeWaitingAttackTroop.class, p);
        }
        for (int i = 1; i <= 7; i++) {
            long id = warId * 10 + i;
            if (!p.containsKey(id)) {
                p.put(id, new RoyalMapNodeTroopManager<RoyalMapNodeWaitingAttackTroop>(RoyalMapNodeWaitingAttackTroop.class, warId, i));
            }
        }

        p = processorMap.get(RoyalMapNodeRallyingTroop.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            processorMap.put(RoyalMapNodeRallyingTroop.class, p);
        }
        for (int i = 1; i <= 7; i++) {
            long id = warId * 10 + i;
            if (!p.containsKey(id)) {
                p.put(id, new RoyalMapNodeTroopManager<RoyalMapNodeRallyingTroop>(RoyalMapNodeRallyingTroop.class, warId, i));
            }
        }
        p = processorMap.get(RoyalMapNode.class);
        if (p == null) {
            p = new HashMap<Long, WorldRoyalEntityProcessor>();
            processorMap.put(RoyalMapNode.class, p);
        }
        for (int i = 1; i <= 7; i++) {
            long id = warId * 10 + i;
            if (!p.containsKey(id)) {
                LoggerService.debug("load RoyalMapNodeManager_log:" + warId + "," + i);
                p.put(id, new RoyalMapNodeManager(warId, i));
            }
        }
    }

    public void commit() {
        RequestContext context = contextLocal.get();
        LinkedHashMap<String, WorldRoyalEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldRoyalEntity entity = cache.get(key);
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
        LinkedHashMap<String, WorldRoyalEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldRoyalEntity entity = cache.remove(key);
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

    public <T extends WorldRoyalEntityProcessor> T getProcessor(Class<? extends WorldRoyalEntity> clazz, long warId, int battleField) {
        Map<Long, WorldRoyalEntityProcessor> map = processorMap.get(clazz);
        while (map == null && clazz.getSuperclass() != Object.class) {
            clazz = (Class<? extends WorldRoyalEntity>) clazz.getSuperclass();
            map = processorMap.get(clazz);
        }
        T processor = null;
        if (map != null) {
            processor = (T) map.get(warId * 10 + battleField);
        }
        return processor;
    }

    protected void addEntity(WorldRoyalEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId(), entity.getBattleField()).add(entity);
    }

    protected void removeEntity(WorldRoyalEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId(), entity.getBattleField()).delete(entity);
        removeContextEntity(entity);
    }

    protected void removeContextEntity(WorldRoyalEntity entity) {
        RequestContext.removeCacheWorldEntity(entity);
    }

    protected void updateEntity(WorldRoyalEntity entity) {
        getProcessor(entity.getClass(), entity.getWarId(), entity.getBattleField()).update(entity);
    }

    public <T extends WorldRoyalEntity> T getEntity(Class<? extends WorldRoyalEntity> clazz, long id, long warId, int battleField) {
        WorldRoyalEntity shadowEntity = getRequestContextShadowEntity(clazz, id, warId, battleField);
        if (shadowEntity != null && shadowEntity.isCreated()) {
            return (T) shadowEntity;
        } else {
            return (T) getProcessor(clazz, warId, battleField).get(id);
        }
    }

    protected WorldRoyalEntity getRequestContextShadowEntity(Class<? extends WorldRoyalEntity> clazz, long id, long warId, int battleField) {
        WorldRoyalEntity shadowEntity = RequestContext.getCachedWorldEntity(clazz.getSimpleName() + "_" + warId + "_" + battleField + "_" + id);
        return shadowEntity;
    }

    public String getCurrentContextName() {
        return RequestContext.getCurrentContextName();
    }

    public void removeCacheWorldEntity(WorldRoyalEntity shadowEntity) {
        RequestContext.removeCacheWorldEntity(shadowEntity);

    }

    public WorldRoyalEntity getCachedWorldEntity(String entityName) {
        return RequestContext.getCachedWorldEntity(entityName);
    }

    public void addCachedWorldEntity(WorldRoyalEntity val) {
        RequestContext.addCachedWorldEntity(val);

    }

    public boolean isStarted() {
        return Bootstrap.isStarted();
    }

}
