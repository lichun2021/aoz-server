package com.camelgames.expeditionwarserver.world;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;

public class ExpeditionMapNodeTroopManager<T extends ExpeditionMapNodeTroop> extends WorldExpeditionEntityProcessor<ExpeditionMapNodeTroop> {

    private ConcurrentHashMap<Long, ExpeditionMapNodeTroop> troops = new ConcurrentHashMap<Long, ExpeditionMapNodeTroop>();
    private Class<? extends ExpeditionMapNodeTroop> clazz;
    private long warId;

    public ExpeditionMapNodeTroopManager(Class<? extends ExpeditionMapNodeTroop> clazz, long warId) {
        this.clazz = clazz;
        this.warId = warId;
    }

    public static ExpeditionMapNodeTroopManager<ExpeditionMapNodeDefendingTroop> getDefendingTroopManager(long warId) {
        return WorldExpeditionEntityManager.instance.getProcessor(ExpeditionMapNodeDefendingTroop.class, warId);
    }

    public static ExpeditionMapNodeTroopManager<ExpeditionMapNodeMarchingTroop> getMarchingTroopManager(long warId) {
        return WorldExpeditionEntityManager.instance.getProcessor(ExpeditionMapNodeMarchingTroop.class, warId);
    }

    public static ExpeditionMapNodeTroopManager<ExpeditionMapNodeWaitingAttackTroop> getWaitingAttackTroopManager(long warId) {
        return WorldExpeditionEntityManager.instance.getProcessor(ExpeditionMapNodeWaitingAttackTroop.class, warId);
    }

    public static ExpeditionMapNodeTroopManager<ExpeditionMapNodeRallyingTroop> getRallyingTroopManager(long warId) {
        return WorldExpeditionEntityManager.instance.getProcessor(ExpeditionMapNodeRallyingTroop.class, warId);
    }

    @Override
    protected T get(long id) {
        return (T) troops.get(id);
    }

    @Override
    protected void add(ExpeditionMapNodeTroop t) {
        if (!t.get().isEmpty()) {
            troops.put(t.getId(), t);
            if (Bootstrap.isStarted() && t.isNeedSync()) {
                ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(this.warId).getMapNodeRead(t.getId());
                ExpeditionMapNodeManager.getInstance(this.warId).sendMapNodeMessage(node);
            }
        }
    }

    @Override
    protected void update(ExpeditionMapNodeTroop t) {
        t.getSource().copyFrom(t);
        if (Bootstrap.isStarted() && t.isNeedSync()) {
            ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(this.warId).getMapNodeRead(t.getId());
            ExpeditionMapNodeManager.getInstance(this.warId).sendMapNodeMessage(node);
        }
    }

    @Override
    protected void delete(ExpeditionMapNodeTroop t) {
        troops.remove(t.getId());
        RequestContext.removeCacheWorldEntity(t);
    }

    T getMapNodeTroop(long nodeId) {
        ExpeditionMapNodeTroop mapNodeTroop = WorldExpeditionEntityManager.instance.getEntity(clazz, nodeId, warId);
        if (mapNodeTroop != null) {
            return mapNodeTroop.begin(false);
        } else {
            return null;
        }
    }

    public static Map<Long, Long> getDefendingTroops(long nodeId, long warId) {
        ExpeditionMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    // needSync();
    public static void addDefendingTroop(long nodeId, long warId, long troopId, long userId) {
        ExpeditionMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new ExpeditionMapNodeDefendingTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add defencing troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        troops.needSync();
    }

    // needSync();
    public static void removeDefendingTroop(long nodeId, long warId, long troopId) {
        ExpeditionMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove defencing troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            troops.needSync();
        }
    }

    public static Map<Long, Long> getMarchingTroops(long nodeId, long warId) {
        ExpeditionMapNodeMarchingTroop troops = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    public static void addMarchingTroop(long nodeId, long warId, long troopId, long userId) {
        ExpeditionMapNodeMarchingTroop troops = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new ExpeditionMapNodeMarchingTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add marching troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
    }

    public static void removeMarchingTroop(long nodeId, long warId, long troopId) {
        ExpeditionMapNodeMarchingTroop troops = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove marching troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
        }
    }

    public static Map<Long, Long> getWaitingAttackTroops(long nodeId, long warId) {
        ExpeditionMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    public static void addWaitingAttackTroop(long nodeId, long warId, long troopId, long userId) {
        ExpeditionMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new ExpeditionMapNodeWaitingAttackTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add waiting attack troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
    }

    public static void removeWaitingAttackTroop(long nodeId, long warId, long troopId, List<Long> watingAttackRemovedTroopIds) {
        ExpeditionMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId).getMapNodeTroop(nodeId);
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
        ExpeditionMapNodeRallyingTroop troops = getRallyingTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    // needSync();
    public static void addRallyingTroop(long nodeId, long warId, long troopId, long userId) {
        ExpeditionMapNodeRallyingTroop troops = getRallyingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new ExpeditionMapNodeRallyingTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add rally troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        troops.needSync();
    }

    // needSync();
    public static void removeRallyingTroop(long nodeId, long warId, long troopId) {
        ExpeditionMapNodeRallyingTroop troops = getRallyingTroopManager(warId).getMapNodeTroop(nodeId);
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
        ExpeditionMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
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
        ExpeditionMapNodeTroop troop = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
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
