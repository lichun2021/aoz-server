package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMarch;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldNodeBattleWatcher;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldNodeBattleWatcherManager;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveMapNodeManager;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveMarchManager;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveNodeBattleManager;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

public class WorldEntityManager {
    static WorldEntityManager instance;
    private static WorldEntityManager currentManager;
    private static Object lock = new Object();

    private ThreadLocal<RequestContext> contextLocal = new ThreadLocal<RequestContext>();
    private HashMap<Class<? extends WorldEntity>, WorldEntityProcessor> processors = new HashMap<Class<? extends WorldEntity>, WorldEntityProcessor>();

    public WorldEntityManager() {
        instance = this;
    }

    static public WorldEntityManager getInstance() {
        StackTraceElement stack[] = Thread.currentThread().getStackTrace();
        String callName = stack[2].getClassName();
        if (callName.contains("Bootstrap")) {
            return instance;
        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "class can not call this method");
        }
    }

    public static WorldEntityManager getCurrentWorldEntityManager() {
        if (currentManager != null) {
            return currentManager;
        } else {
            synchronized (lock) {
                currentManager = GameStorageManager.getInstance().getWorldEntityManager();
            }
            return currentManager;
        }
    }

    public void buildProcessor() {
        processors.put(MapNode.class, new MapNodeManager());
        processors.put(WorldUser.class, new WorldUserManager());
        processors.put(Battle.class, new WorldBattleManager());
        processors.put(MarchingTroop.class, new MarchingTroopManager());
        processors.put(WorldAlliance.class, new WorldAllianceManager());
        processors.put(AllianceBattle.class, new AllianceBattleManager());
        processors.put(PortalLine.class, new AlliancePortalManager());
        processors.put(WorldAllianceBossNpc.class, new WorldAllianceBossNpcManager());
        processors.put(MapNodeDefendingTroop.class, new MapNodeTroopManager<MapNodeDefendingTroop>(MapNodeDefendingTroop.class));
        processors.put(MapNodeMarchingTroop.class, new MapNodeTroopManager<MapNodeMarchingTroop>(MapNodeMarchingTroop.class));
        processors.put(MapNodeWaitingAttackTroop.class, new MapNodeTroopManager<MapNodeWaitingAttackTroop>(MapNodeWaitingAttackTroop.class));
        processors.put(MapNodeRallyingTroop.class, new MapNodeTroopManager<MapNodeRallyingTroop>(MapNodeRallyingTroop.class));
        processors.put(BattleFieldMapNode.class, new AlliPveMapNodeManager(this));
        processors.put(BattleFieldMarch.class, new AlliPveMarchManager(this));
        processors.put(BattlefieldNodeBattle.class, new AlliPveNodeBattleManager(this));
        processors.put(WorldAlliPveWatcher.class, new WorldAlliPveWatcherManager());
        processors.put(WorldAllianceRaid.class, new WorldAllianceRaidManager());
        processors.put(BattleFieldNodeBattleWatcher.class, new BattleFieldNodeBattleWatcherManager(this));
        processors.put(WorldStage.class, new WorldStageManager());
        processors.put(WorldMission.class, new WorldMissionManager());
        processors.put(WorldAllianceLock.class, new WorldAllianceLockManager());
        processors.put(WorldTeamLock.class, new WorldTeamLockManager());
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
                LoggerService.error("{} commit {} error, context {}", Thread.currentThread().getName(), key, RequestContext.getCurrentLogItem().toString());
            }
        }
        contextLocal.set(null);
    }

    public void rollback() {
        RequestContext context = contextLocal.get();
        if (context == null || context.getWorldEntityCache() == null) {
            contextLocal.remove(); // JDBC begin can fail before world.begin
            return;
        }
        LinkedHashMap<String, WorldEntity> cache = context.getWorldEntityCache();
        List<String> keys = new ArrayList<String>(cache.keySet());
        Collections.reverse(keys);
        for (String key : keys) {
            WorldEntity entity = cache.remove(key);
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

    public <T extends WorldEntityProcessor> T getProcessor(Class<? extends WorldEntity> clazz) {
        T processor = (T) processors.get(clazz);
        while (processor == null && clazz.getSuperclass() != Object.class) {
            clazz = (Class<? extends WorldEntity>) clazz.getSuperclass();
            processor = (T) processors.get(clazz);
        }
        return processor;
    }

    protected void addEntity(WorldEntity entity) {
        getProcessor(entity.getClass()).add(entity);
    }

    protected void removeEntity(WorldEntity entity) {
        getProcessor(entity.getClass()).delete(entity);
        removeContextEntity(entity);
    }

    protected void removeContextEntity(WorldEntity entity) {
        RequestContext.removeCacheWorldEntity(entity);
    }

    protected void updateEntity(WorldEntity entity) {
        getProcessor(entity.getClass()).update(entity);
    }

    public <T extends WorldEntity> T getEntity(Class<? extends WorldEntity> clazz, long id) {
        WorldEntity shadowEntity = getRequestContextShadowEntity(clazz, id);
        if (shadowEntity != null && shadowEntity.isCreated()) {
            return (T) shadowEntity;
        } else {
            return (T) getProcessor(clazz).get(id);
        }
    }

    protected WorldEntity getRequestContextShadowEntity(Class<? extends WorldEntity> clazz, long id) {
        WorldEntity shadowEntity = RequestContext.getCachedWorldEntity(clazz.getSimpleName() + id);
        return shadowEntity;
    }

    public String getCurrentContextName() {
        return RequestContext.getCurrentContextName();
    }

    public void removeCacheWorldEntity(WorldEntity shadowEntity) {
        RequestContext.removeCacheWorldEntity(shadowEntity);

    }

    public WorldEntity getCachedWorldEntity(String entityName) {
        return RequestContext.getCachedWorldEntity(entityName);
    }

    public void addCachedWorldEntity(WorldEntity val) {
        RequestContext.addCachedWorldEntity(val);

    }

    public boolean isStarted() {
        return Bootstrap.isStarted();
    }

}
