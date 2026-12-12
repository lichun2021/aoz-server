package com.camelgames.legendwarserver.world;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.legendwarserver.Bootstrap;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;

public class LegendMapNodeTroopManager<T extends LegendMapNodeTroop> extends WorldLegendEntityProcessor<LegendMapNodeTroop> {

    private ConcurrentHashMap<Long, LegendMapNodeTroop> troops = new ConcurrentHashMap<Long, LegendMapNodeTroop>();
    private Class<? extends LegendMapNodeTroop> clazz;
    private long warId;

    public LegendMapNodeTroopManager(Class<? extends LegendMapNodeTroop> clazz, long warId) {
        this.clazz = clazz;
        this.warId = warId;
    }

    public static LegendMapNodeTroopManager<LegendMapNodeDefendingTroop> getDefendingTroopManager(long warId) {
        return WorldLegendEntityManager.instance.getProcessor(LegendMapNodeDefendingTroop.class, warId);
    }

    public static LegendMapNodeTroopManager<LegendMapNodeMarchingTroop> getMarchingTroopManager(long warId) {
        return WorldLegendEntityManager.instance.getProcessor(LegendMapNodeMarchingTroop.class, warId);
    }

    public static LegendMapNodeTroopManager<LegendMapNodeWaitingAttackTroop> getWaitingAttackTroopManager(long warId) {
        return WorldLegendEntityManager.instance.getProcessor(LegendMapNodeWaitingAttackTroop.class, warId);
    }

    public static LegendMapNodeTroopManager<LegendMapNodeRallyingTroop> getRallyingTroopManager(long warId) {
        return WorldLegendEntityManager.instance.getProcessor(LegendMapNodeRallyingTroop.class, warId);
    }

    @Override
    protected T get(long id) {
        return (T) troops.get(id);
    }

    @Override
    protected void add(LegendMapNodeTroop t) {
        if (!t.get().isEmpty()) {
            troops.put(t.getId(), t);
            if (Bootstrap.isStarted() && t.isNeedSync()) {
                LegendMapNode node = LegendMapNodeManager.getInstance(this.warId).getMapNodeRead(t.getId());
                LegendMapNodeManager.getInstance(this.warId).sendMapNodeMessage(node);
            }
        }
    }

    @Override
    protected void update(LegendMapNodeTroop t) {
        t.getSource().copyFrom(t);
        if (Bootstrap.isStarted() && t.isNeedSync()) {
            LegendMapNode node = LegendMapNodeManager.getInstance(this.warId).getMapNodeRead(t.getId());
            LegendMapNodeManager.getInstance(this.warId).sendMapNodeMessage(node);
        }
    }

    @Override
    protected void delete(LegendMapNodeTroop t) {
        troops.remove(t.getId());
        RequestContext.removeCacheWorldEntity(t);
    }

    T getMapNodeTroop(long nodeId) {
        LegendMapNodeTroop mapNodeTroop = WorldLegendEntityManager.instance.getEntity(clazz, nodeId, warId);
        if (mapNodeTroop != null) {
            return mapNodeTroop.begin(false);
        } else {
            return null;
        }
    }

    public static Map<Long, Long> getDefendingTroops(long nodeId, long warId) {
        LegendMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    // needSync();
    public static void addDefendingTroop(long nodeId, long warId, long troopId, long userId) {
        LegendMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new LegendMapNodeDefendingTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add defencing troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        troops.needSync();
    }

    // needSync();
    public static void removeDefendingTroop(long nodeId, long warId, long troopId) {
        LegendMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove defencing troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            troops.needSync();
        }
    }

    public static Map<Long, Long> getMarchingTroops(long nodeId, long warId) {
        LegendMapNodeMarchingTroop troops = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    public static void addMarchingTroop(long nodeId, long warId, long troopId, long userId) {
        LegendMapNodeMarchingTroop troops = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new LegendMapNodeMarchingTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add marching troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
    }

    public static void removeMarchingTroop(long nodeId, long warId, long troopId) {
        LegendMapNodeMarchingTroop troops = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove marching troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
        }
    }

    public static Map<Long, Long> getWaitingAttackTroops(long nodeId, long warId) {
        LegendMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    public static void addWaitingAttackTroop(long nodeId, long warId, long troopId, long userId) {
        LegendMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new LegendMapNodeWaitingAttackTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add waiting attack troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
    }

    public static void removeWaitingAttackTroop(long nodeId, long warId, long troopId, List<Long> watingAttackRemovedTroopIds) {
        LegendMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId).getMapNodeTroop(nodeId);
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

    public static Map<Long, Long> getRallyingTroops(long nodeId, long warId) {
        LegendMapNodeRallyingTroop troops = getRallyingTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    // needSync();
    public static void addRallyingTroop(long nodeId, long warId, long troopId, long userId) {
        LegendMapNodeRallyingTroop troops = getRallyingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new LegendMapNodeRallyingTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add rally troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        troops.needSync();
    }

    // needSync();
    public static void removeRallyingTroop(long nodeId, long warId, long troopId) {
        LegendMapNodeRallyingTroop troops = getRallyingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove rally troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            troops.needSync();
        }
    }

    // needSync
    public static void setFirstDefendTroop(long nodeId, long warId, long troopId) {
        LegendMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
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

    public static Map<Long, Long> getAllTroops(long nodeId, long warId) {
        Map<Long, Long> ret = new HashMap<Long, Long>();
        ret.putAll(getDefendingTroops(nodeId, warId));
        ret.putAll(getMarchingTroops(nodeId, warId));
        ret.putAll(getWaitingAttackTroops(nodeId, warId));
        ret.putAll(getRallyingTroops(nodeId, warId));
        return ret;
    }

    public static void removeAllTroops(long nodeId, long warId) {
        LegendMapNodeTroop troop = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        troop = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        troop = getWaitingAttackTroopManager(warId).getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        troop = getRallyingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        LoggerService.debug("remove all mapnode troop {} ", nodeId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

}
