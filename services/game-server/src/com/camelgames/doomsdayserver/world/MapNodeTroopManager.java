package com.camelgames.doomsdayserver.world;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.MarchingTroopChangeEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;

public class MapNodeTroopManager<T extends MapNodeTroop> extends WorldEntityProcessor<MapNodeTroop> {
    private ConcurrentHashMap<Long, MapNodeTroop> troops = new ConcurrentHashMap<Long, MapNodeTroop>();
    private Class<? extends MapNodeTroop> clazz;

    public MapNodeTroopManager(Class<? extends MapNodeTroop> clazz) {
        this.clazz = clazz;
    }

    public static MapNodeTroopManager<MapNodeDefendingTroop> getDefendingTroopManager() {
        return WorldEntityManager.instance.getProcessor(MapNodeDefendingTroop.class);
    }

    public static MapNodeTroopManager<MapNodeMarchingTroop> getMarchingTroopManager() {
        return WorldEntityManager.instance.getProcessor(MapNodeMarchingTroop.class);
    }

    public static MapNodeTroopManager<MapNodeWaitingAttackTroop> getWaitingAttackTroopManager() {
        return WorldEntityManager.instance.getProcessor(MapNodeWaitingAttackTroop.class);
    }

    public static MapNodeTroopManager<MapNodeRallyingTroop> getRallyingTroopManager() {
        return WorldEntityManager.instance.getProcessor(MapNodeRallyingTroop.class);
    }

    @Override
    protected T get(long id) {
        return (T) troops.get(id);
    }

    @Override
    protected void add(MapNodeTroop t) {
        if (!t.get().isEmpty()) {
            troops.put(t.getId(), t);
            if (Bootstrap.isStarted() && t.isNeedSync()) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(t.getId());
                MapNodeManager.getInstance().sendMapNodeMessage(node);
            }
        }
    }

    @Override
    protected void update(MapNodeTroop t) {
        t.getSource().copyFrom(t);
        if (Bootstrap.isStarted() && t.isNeedSync()) {
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(t.getId());
            MapNodeManager.getInstance().sendMapNodeMessage(node);
        }
    }

    @Override
    protected void delete(MapNodeTroop t) {
        troops.remove(t.getId());
        RequestContext.removeCacheWorldEntity(t);
    }

    T getMapNodeTroop(long nodeId) {
        MapNodeTroop mapNodeTroop = WorldEntityManager.instance.getEntity(clazz, nodeId);
        if (mapNodeTroop != null) {
            return mapNodeTroop.begin(false);
        } else {
            return null;
        }
    }

    public static Map<Long, Long> getDefendingTroops(long nodeId) {
        MapNodeDefendingTroop troops = getDefendingTroopManager().getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    // needSync();
    public static void addDefendingTroop(long nodeId, long troopId, long userId) {
        MapNodeDefendingTroop troops = getDefendingTroopManager().getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new MapNodeDefendingTroop(nodeId);
            troops.create();
        }
        LoggerService.debug("add defencing troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        troops.needSync();
    }

    // needSync();
    public static void removeDefendingTroop(long nodeId, long troopId) {
        MapNodeDefendingTroop troops = getDefendingTroopManager().getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove defencing troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            troops.needSync();
        }
    }

    public static Map<Long, Long> getMarchingTroops(long nodeId) {
        MapNodeMarchingTroop troops = getMarchingTroopManager().getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    public static String getMarchingTroopsDebugInfo(long nodeId) {
        MapNodeMarchingTroop troops = getMarchingTroopManager().getMapNodeTroop(nodeId);
        return troops == null ? "null" : troops.toString() + " source:" + (troops.getSource() != null ? troops.getSource().toString() : "null");
    }

    public static void addMarchingTroop(long nodeId, long troopId, long userId, MarchType marchType) {
        MapNodeMarchingTroop troops = getMarchingTroopManager().getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new MapNodeMarchingTroop(nodeId);
            troops.create();
        }
        LoggerService.debug("add marching troop {} marchtype {} user {} to node {} total {}", troopId, marchType, userId, nodeId,
                JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        if (node.needTroopCount()) {
            ScheduleEventManager.instance.submit(new MarchingTroopChangeEvent(nodeId));
        }
    }

    public static void removeMarchingTroop(long nodeId, long troopId) {
        MapNodeMarchingTroop troops = getMarchingTroopManager().getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove marching troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            if (node.needTroopCount()) {
                ScheduleEventManager.instance.submit(new MarchingTroopChangeEvent(nodeId));
            }
        }
    }

    public static Map<Long, Long> getWaitingAttackTroops(long nodeId) {
        MapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager().getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    public static void addWaitingAttackTroop(long nodeId, long troopId, long userId) {
        MapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager().getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new MapNodeWaitingAttackTroop(nodeId);
            troops.create();
        }
        LoggerService.debug("add waiting attack troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
    }

    public static void removeWaitingAttackTroop(long nodeId, long troopId,List<Long> watingAttackRemovedTroopIds) {
        MapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager().getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove waiting attack troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            
            if (watingAttackRemovedTroopIds != null) {
                watingAttackRemovedTroopIds.add(troopId);
            }
        }
    }

    public static Map<Long, Long> getRallyingTroops(long nodeId) {
        MapNodeRallyingTroop troops = getRallyingTroopManager().getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    // needSync();
    public static void addRallyingTroop(long nodeId, long troopId, long userId) {
        MapNodeRallyingTroop troops = getRallyingTroopManager().getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new MapNodeRallyingTroop(nodeId);
            troops.create();
        }
        LoggerService.debug("add rally troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        troops.needSync();
    }

    // needSync();
    public static void removeRallyingTroop(long nodeId, long troopId) {
        MapNodeRallyingTroop troops = getRallyingTroopManager().getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove rally troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            troops.needSync();
        }
    }

    // needSync
    public static void setFirstDefendTroop(long nodeId, long troopId) {
        MapNodeDefendingTroop troops = getDefendingTroopManager().getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> oldMap = new LinkedHashMap<Long, Long>(troops.get());
            for (Entry<Long, Long> entry : oldMap.entrySet()) { // 重排序
                if (entry.getKey() != troopId) {
                    troops.remove(entry.getKey());
                    troops.add(entry.getKey(), entry.getValue());
                }
            }
            troops.update();
            troops.needSync();
        }
    }

    public static Map<Long, Long> getAllTroops(long nodeId) {
        Map<Long, Long> ret = new HashMap<Long, Long>();
        ret.putAll(getDefendingTroops(nodeId));
        ret.putAll(getMarchingTroops(nodeId));
        ret.putAll(getWaitingAttackTroops(nodeId));
        ret.putAll(getRallyingTroops(nodeId));
        return ret;
    }

    public static void removeAllTroops(long nodeId) {
        MapNodeTroop troop = getMarchingTroopManager().getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        troop = getDefendingTroopManager().getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        troop = getWaitingAttackTroopManager().getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        troop = getRallyingTroopManager().getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        LoggerService.debug("remove all mapnode troop {} ", nodeId);

    }
}
