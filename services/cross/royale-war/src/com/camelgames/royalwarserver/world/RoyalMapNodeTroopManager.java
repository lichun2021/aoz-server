package com.camelgames.royalwarserver.world;

import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public class RoyalMapNodeTroopManager<T extends RoyalMapNodeTroop> extends WorldRoyalEntityProcessor<RoyalMapNodeTroop> {

    private ConcurrentHashMap<Long, RoyalMapNodeTroop> troops = new ConcurrentHashMap<Long, RoyalMapNodeTroop>();
    private Class<? extends RoyalMapNodeTroop> clazz;
    private long warId;
    private int battleField;

    public RoyalMapNodeTroopManager(Class<? extends RoyalMapNodeTroop> clazz, long warId, int battleField) {
        this.clazz = clazz;
        this.warId = warId;
        this.battleField = battleField;
    }

    public static RoyalMapNodeTroopManager<RoyalMapNodeDefendingTroop> getDefendingTroopManager(long warId, int battleField) {
        return WorldRoyalEntityManager.instance.getProcessor(RoyalMapNodeDefendingTroop.class, warId, battleField);
    }

    public static RoyalMapNodeTroopManager<RoyalMapNodeMarchingTroop> getMarchingTroopManager(long warId, int battleField) {
        return WorldRoyalEntityManager.instance.getProcessor(RoyalMapNodeMarchingTroop.class, warId, battleField);
    }

    public static RoyalMapNodeTroopManager<RoyalMapNodeWaitingAttackTroop> getWaitingAttackTroopManager(long warId, int battleField) {
        return WorldRoyalEntityManager.instance.getProcessor(RoyalMapNodeWaitingAttackTroop.class, warId, battleField);
    }

    public static RoyalMapNodeTroopManager<RoyalMapNodeRallyingTroop> getRallyingTroopManager(long warId, int battleField) {
        return WorldRoyalEntityManager.instance.getProcessor(RoyalMapNodeRallyingTroop.class, warId, battleField);
    }

    @Override
    protected T get(long id) {
        return (T) troops.get(id);
    }

    @Override
    protected void add(RoyalMapNodeTroop t) {
        if (!t.get().isEmpty()) {
        	if (t instanceof RoyalMapNodeWaitingAttackTroop) {
                // 战斗等待攻击队列卡顿问题修复
                RoyalMapNodeTroop troop = t.newInstance(t.getId(), t.getWarId(),t.getBattleField());
                troop.copyFrom(t);
                troops.put(troop.getId(), troop);
            } else {
                troops.put(t.getId(), t);
            }
            if (Bootstrap.isStarted() && t.isNeedSync()) {
                RoyalMapNode node = RoyalMapNodeManager.getInstance(this.warId, this.battleField).getMapNodeRead(t.getId());
                RoyalMapNodeManager.getInstance(this.warId, this.battleField).sendMapNodeMessage(node);
            }
        }
    }

    @Override
    protected void update(RoyalMapNodeTroop t) {
        t.getSource().copyFrom(t);
        if (Bootstrap.isStarted() && t.isNeedSync()) {
            RoyalMapNode node = RoyalMapNodeManager.getInstance(this.warId, this.battleField).getMapNodeRead(t.getId());
            RoyalMapNodeManager.getInstance(this.warId, this.battleField).sendMapNodeMessage(node);
        }
    }

    @Override
    protected void delete(RoyalMapNodeTroop t) {
        troops.remove(t.getId());
        RequestContext.removeCacheWorldEntity(t);
    }

    T getMapNodeTroop(long nodeId) {
        RoyalMapNodeTroop mapNodeTroop = WorldRoyalEntityManager.instance.getEntity(clazz, nodeId, warId, battleField);
        if (mapNodeTroop != null) {
            return mapNodeTroop.begin(false);
        } else {
            return null;
        }
    }

    public static Map<Long, Long> getDefendingTroops(long nodeId, long warId, int battleField) {
        RoyalMapNodeDefendingTroop troops = getDefendingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    // needSync();
    public static void addDefendingTroop(long nodeId, long warId, int battleField, long troopId, long userId) {
        RoyalMapNodeDefendingTroop troops = getDefendingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new RoyalMapNodeDefendingTroop(nodeId, warId, battleField);
            troops.create();
        }
        LoggerService.debug("add defencing troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        troops.needSync();
    }

    // needSync();
    public static void removeDefendingTroop(long nodeId, long warId, int battleField, long troopId) {
        RoyalMapNodeDefendingTroop troops = getDefendingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove defencing troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            troops.needSync();
        }
    }

    public static Map<Long, Long> getMarchingTroops(long nodeId, long warId, int battleField) {
        RoyalMapNodeMarchingTroop troops = getMarchingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    public static void addMarchingTroop(long nodeId, long warId, int battleField, long troopId, long userId) {
        RoyalMapNodeMarchingTroop troops = getMarchingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new RoyalMapNodeMarchingTroop(nodeId, warId, battleField);
            troops.create();
        }
        LoggerService.debug("add marching troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
    }

    public static void removeMarchingTroop(long nodeId, long warId, int battleField, long troopId) {
        RoyalMapNodeMarchingTroop troops = getMarchingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove marching troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
        }
    }

    public static Map<Long, Long> getWaitingAttackTroops(long nodeId, long warId, int battleField) {
        RoyalMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    public static void addWaitingAttackTroop(long nodeId, long warId, int battleField, long troopId, long userId, long battleId, String invokeName) {
        RoyalMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new RoyalMapNodeWaitingAttackTroop(nodeId, warId, battleField);
            troops.create();
        }
        LoggerService.debug("add waiting attack troop {} user {} to node {} total {} battle {} invoke={}", troopId, userId, nodeId, JsonUtils.toString(troops.get()), battleId, invokeName);
        troops.add(troopId, userId);
        troops.update();
    }

    public static void removeWaitingAttackTroop(long nodeId, long warId, int battleField, long troopId, List<Long> watingAttackRemovedTroopIds) {
        RoyalMapNodeWaitingAttackTroop troops = getWaitingAttackTroopManager(warId, battleField).getMapNodeTroop(nodeId);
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

    public static Map<Long, Long> getRallyingTroops(long nodeId, long warId, int battleField) {
        RoyalMapNodeRallyingTroop troops = getRallyingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        return troops == null ? Collections.unmodifiableMap(new LinkedHashMap<Long, Long>()) : troops.get();
    }

    // needSync();
    public static void addRallyingTroop(long nodeId, long warId, int battleField, long troopId, long userId) {
        RoyalMapNodeRallyingTroop troops = getRallyingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troops == null) {
            troops = new RoyalMapNodeRallyingTroop(nodeId, warId, battleField);
            troops.create();
        }
        LoggerService.debug("add rally troop {} user {} to node {} total {}", troopId, userId, nodeId, JsonUtils.toString(troops.get()));
        troops.add(troopId, userId);
        troops.update();
        troops.needSync();
    }

    // needSync();
    public static void removeRallyingTroop(long nodeId, long warId, int battleField, long troopId) {
        RoyalMapNodeRallyingTroop troops = getRallyingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troops != null && troops.contain(troopId)) {
            Map<Long, Long> troopMap = troops.get();
            LoggerService.debug("remove rally troop {} user {} from node {} total {}", troopId, troopMap.get(troopId), nodeId, JsonUtils.toString(troopMap));
            troops.remove(troopId);
            troops.update();
            troops.needSync();
        }
    }

    // needSync
    public static void setFirstDefendTroop(long nodeId, long warId, int battleField, long troopId) {
        RoyalMapNodeDefendingTroop troops = getDefendingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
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

    public static Map<Long, Long> getAllTroops(long nodeId, long warId, int battleField) {
        Map<Long, Long> ret = new HashMap<Long, Long>();
        ret.putAll(getDefendingTroops(nodeId, warId, battleField));
        ret.putAll(getMarchingTroops(nodeId, warId, battleField));
        ret.putAll(getWaitingAttackTroops(nodeId, warId, battleField));
        ret.putAll(getRallyingTroops(nodeId, warId, battleField));
        return ret;
    }

    public static void removeAllTroops(long nodeId, long warId, int battleField) {
        RoyalMapNodeTroop troop = getMarchingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        troop = getDefendingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        troop = getWaitingAttackTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        troop = getRallyingTroopManager(warId, battleField).getMapNodeTroop(nodeId);
        if (troop != null) {
            troop.delete();
        }
        LoggerService.debug("remove all mapnode troop {} ", nodeId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

    @Override
    protected int getBattleField() {
        return this.battleField;
    }
}
