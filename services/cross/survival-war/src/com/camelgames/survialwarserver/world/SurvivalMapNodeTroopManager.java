package com.camelgames.survialwarserver.world;

import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.schedule.SurvivalMarchingTroopChangeEvent;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEventManager;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class SurvivalMapNodeTroopManager<T extends SurvivalMapNodeTroop> extends WorldSurvivalEntityProcessor<SurvivalMapNodeTroop> {

    private ConcurrentHashMap<Long, SurvivalMapNodeTroop> troops = new ConcurrentHashMap<Long, SurvivalMapNodeTroop>();
    private Class<? extends SurvivalMapNodeTroop> clazz;
    private long warId;

    public SurvivalMapNodeTroopManager(Class<? extends SurvivalMapNodeTroop> clazz, long warId) {
        this.clazz = clazz;
        this.warId = warId;
    }

    public static SurvivalMapNodeTroopManager<SurvivalMapNodeDefendingTroop> getDefendingTroopManager(long warId) {
        return WorldSurvivalEntityManager.instance.getProcessor(SurvivalMapNodeDefendingTroop.class, warId);
    }

    public static SurvivalMapNodeTroopManager<SurvivalMapNodeMarchingTroop> getMarchingTroopManager(long warId) {
        return WorldSurvivalEntityManager.instance.getProcessor(SurvivalMapNodeMarchingTroop.class, warId);
    }

    public static SurvivalMapNodeTroopManager<SurvivalMapNodeWaitingAttackTroop> getWaitingAttackTroopManager(long warId) {
        return WorldSurvivalEntityManager.instance.getProcessor(SurvivalMapNodeWaitingAttackTroop.class, warId);
    }

    @Override
    protected T get(long id) {
        return (T) troops.get(id);
    }

    @Override
    protected void add(SurvivalMapNodeTroop t) {
        if (!t.get().isEmpty()) {
            troops.put(t.getId(), t);
            if (Bootstrap.isStarted() && t.isNeedSync()) {
                SurvivalMapNode node = SurvivalMapNodeManager.getInstance(this.warId).getMapNodeRead(t.getId());
                SurvivalMapNodeManager.getInstance(this.warId).sendMapNodeMessage(node);
            }
        }
    }

    @Override
    protected void update(SurvivalMapNodeTroop t) {
        t.getSource().copyFrom(t);
        if (Bootstrap.isStarted() && t.isNeedSync()) {
            SurvivalMapNode node = SurvivalMapNodeManager.getInstance(this.warId).getMapNodeRead(t.getId());
            SurvivalMapNodeManager.getInstance(this.warId).sendMapNodeMessage(node);
        }
    }

    @Override
    protected void delete(SurvivalMapNodeTroop t) {
        troops.remove(t.getId());
        RequestContext.removeCacheWorldEntity(t);
    }

    T getMapNodeTroop(long nodeId) {
        SurvivalMapNodeTroop mapNodeTroop = WorldSurvivalEntityManager.instance.getEntity(clazz, nodeId, warId);
        if (mapNodeTroop != null) {
            return mapNodeTroop.begin(false);
        } else {
            return null;
        }
    }

    public static Map<Long, Long> getDefendingTroops(long nodeId, long warId) {
        SurvivalMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    // needSync();
    public static void addDefendingTroop(long nodeId, long warId, long troopId, long userId) {
        SurvivalMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new SurvivalMapNodeDefendingTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add defencing troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        troops.needSync();
    }

    // needSync();
    public static void removeDefendingTroop(long nodeId, long warId, long troopId) {
        SurvivalMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove defencing troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            troops.needSync();
        }
    }

    public static Map<Long, Long> getMarchingTroops(long nodeId, long warId) {
        SurvivalMapNodeMarchingTroop troops = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    public static void addMarchingTroop(long nodeId, long warId, long troopId, long userId) {
        SurvivalMapNodeMarchingTroop troops = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new SurvivalMapNodeMarchingTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add marching troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        SurvivalScheduleEventManager.instance.submit(new SurvivalMarchingTroopChangeEvent(nodeId, warId));
    }

    public static void removeMarchingTroop(long nodeId, long warId, long troopId) {
        SurvivalMapNodeMarchingTroop troops = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove marching troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            SurvivalScheduleEventManager.instance.submit(new SurvivalMarchingTroopChangeEvent(nodeId, warId));
        }
    }

    public static Map<Long, Long> getWaitingAttackTroops(long nodeId, long warId) {
        SurvivalMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    public static void addWaitingAttackTroop(long nodeId, long warId, long troopId, long userId) {
        SurvivalMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new SurvivalMapNodeWaitingAttackTroop(nodeId, warId);
            troops.create();
        }
        LoggerService.debug("add waiting attack troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
    }

    public static void removeWaitingAttackTroop(long nodeId, long warId, long troopId, List<Long> watingAttackRemovedTroopIds) {
        SurvivalMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId).getMapNodeTroop(nodeId);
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

    // needSync
    public static void setFirstDefendTroop(long nodeId, long warId, long troopId) {
        SurvivalMapNodeDefendingTroop troops = getDefendingTroopManager(warId).getMapNodeTroop(nodeId);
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
        return ret;
    }

    public static void removeAllTroops(long nodeId, long warId) {
        SurvivalMapNodeTroop troop = getMarchingTroopManager(warId).getMapNodeTroop(nodeId);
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
        LoggerService.debug("remove all mapnode troop {} ", nodeId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

}
