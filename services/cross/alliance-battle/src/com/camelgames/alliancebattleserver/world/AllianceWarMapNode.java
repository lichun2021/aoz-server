package com.camelgames.alliancebattleserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.ViewService;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode.BattleFieldNodeType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;

public class AllianceWarMapNode extends WorldEntity {

    ReentrantLock nodeLock = new ReentrantLock();
    LinkedHashMap<Long, Long> defendingTroops;
    LinkedHashMap<Long, Long> marchingTroops;
    // 在当前战斗结束前,有行军先抢占了节点锁,进入节点
    // 此时troop只能等待本场战斗结束后再开一场
    // 分为友方军队和敌方军队,如果至少有一只敌方部队,则触发战斗
    // 如果全是友方则执行arriveNode
    // 如果在此队列的军队执行回城,撤军操作,加速,如何处理
    // 增加一种新的状态,用于特殊处理,提交一个新的计时器
    LinkedHashMap<Long, Long> waitingAttackTroops;
    // 进攻方到达节点,进入战斗队列
    List<Long> attackingTroops;
    boolean inBattle;
    BattleFieldNodeType battleFieldNodeType;

    // nodeId*100+index
    int battleIndex;
    // 主键 或者 唯一索引: allianceBattleId*100 + index
    private long battleNodeId;
    MapBuildingConf mapBuildingConf;
    private int mapIndex;

    public static long toId(long battleId, int nodeIndex) {
        return battleId * 100 + nodeIndex;
    }

    public static long toWarId(long nodeId) {
        return nodeId / 100;
    }

    public static int toNodeIndex(long id) {
        return (int) (id % 100);
    }

    public long getAllianceWarId() {
        return battleNodeId / 100;
    }

    public AllianceWarMapNode(long battleId, int nodeIndex, BattleFieldNodeType type, int mapIndex) {
        this.battleIndex = 0;
        this.inBattle = false;
        this.battleFieldNodeType = type;
        this.battleNodeId = toId(battleId, nodeIndex);
        this.id = battleNodeId;
        this.mapIndex = mapIndex;
    }

    public long getBattleId() {
        return id * 100 + battleIndex;
    }

    public NodeBattle createBattle() {
        this.battleIndex++;

        NodeBattle battle = new NodeBattle();
        battle.setId(getBattleId());
        battle.setNodeId(id);
        return battle;
    }

    private AllianceWarMapNode() {
    }

    public long getNodeId() {
        return battleNodeId;
    }

    public int getBattleIndex() {
        return battleIndex;
    }

    public int getConfIndex() {
        return toNodeIndex(battleNodeId);
    }

    @Override
    protected WorldEntity copyTo() {
        AllianceWarMapNode newMapNode = new AllianceWarMapNode();
        newMapNode.copyFrom(this);
        return newMapNode;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        AllianceWarMapNode oldNode = (AllianceWarMapNode) entity;
        this.battleNodeId = oldNode.battleNodeId;
        this.inBattle = oldNode.inBattle;
        if (oldNode.getDefendTroops().isEmpty()) {
            this.defendingTroops = null;
        } else {
            this.defendingTroops = new LinkedHashMap<Long, Long>(oldNode.getDefendTroops());
        }

        if (oldNode.getMarchingTroops().isEmpty()) {
            this.marchingTroops = null;
        } else {
            this.marchingTroops = new LinkedHashMap<Long, Long>(oldNode.getMarchingTroops());
        }

        if (oldNode.getAttackTroops().isEmpty()) {
            this.attackingTroops = null;
        } else {
            this.attackingTroops = new ArrayList<Long>(oldNode.attackingTroops);
        }

        if (oldNode.getWaitingAttackMap().isEmpty()) {
            this.waitingAttackTroops = null;
        } else {
            this.waitingAttackTroops = new LinkedHashMap<Long, Long>(oldNode.waitingAttackTroops);
        }

        this.battleFieldNodeType = oldNode.battleFieldNodeType;
        this.id = oldNode.id;
        this.battleIndex = oldNode.battleIndex;
        this.mapIndex = oldNode.mapIndex;
    }

    public List<Long> getAttackTroops() {
        if (attackingTroops == null) {
            return new ArrayList<Long>();
        } else {
            return Collections.unmodifiableList(attackingTroops);
        }
    }

    public Map<Long, Long> getWaitingAttackMap() {
        if (waitingAttackTroops != null) {
            return Collections.unmodifiableMap(waitingAttackTroops);
        } else {
            return new LinkedHashMap<Long, Long>();
        }
    }

    public boolean inWaitingAttackTroop(long troopId) {
        if (waitingAttackTroops == null) {
            return false;
        } else {
            return waitingAttackTroops.containsKey(troopId);
        }
    }

    public void addWaitingAttackTroop(TroopInfo troopInfo) {
        LoggerService.debug("addWaitingAttackTroop nodeId:{},troopId:{}", this.id, troopInfo.getUserId());
        if (waitingAttackTroops == null) {
            waitingAttackTroops = new LinkedHashMap<Long, Long>();
        }
        waitingAttackTroops.put(troopInfo.getUserId(), troopInfo.getUserId());
    }

    public void removeWaitingAttack(Long troopId) {
        if (waitingAttackTroops != null) {
            LoggerService.debug("removeWaitingAttack nodeId:{},troopId:{}", this.id, troopId);
            waitingAttackTroops.remove(troopId);
        }

    }

    public Map<Long, Long> getMarchingTroops() {
        return Collections.unmodifiableMap(marchingTroops == null ? (new LinkedHashMap<Long, Long>()) : marchingTroops);
    }

    public Map<Long, Long> getDefendTroops() {
        return Collections.unmodifiableMap(defendingTroops == null ? (new LinkedHashMap<Long, Long>()) : defendingTroops);
    }

    public List<Long> getAllTroops() {
        List<Long> retList = new ArrayList<Long>();
        retList.addAll(Lists.newArrayList(getMarchingTroops().keySet()));
        retList.addAll(Lists.newArrayList(getDefendTroops().keySet()));
        retList.addAll(getAttackTroops());
        retList.addAll(Lists.newArrayList(getWaitingAttackMap().keySet()));
        return retList;
    }

    public Map<String, List<Long>> getAllTroopsForLog() {
        Map<String, List<Long>> allTroops = new HashMap<String, List<Long>>();
        allTroops.put("marching", Lists.newArrayList(getMarchingTroops().values()));
        allTroops.put("defencing", Lists.newArrayList(getDefendTroops().values()));
        allTroops.put("attacking", getAttackTroops());
        allTroops.put("waitingAttacks", Lists.newArrayList(getWaitingAttackMap().values()));
        return allTroops;
    }

    @Override
    protected ReentrantLock getLock() {
        synchronized (this) {
            return nodeLock;
        }
    }

    public void onAdd() {
        LoggerService.debug("addAllianceWarNode battleNodeId:{},type:{}", battleNodeId, battleFieldNodeType);
    }

    public void onUpdate(AllianceWarMapNode node, AllianceWarMapNode source) {

        // 比较改变内容
        List<Long> oldDefencers = source.getDefendTroopUserIds();
        List<Long> newDefencers = node.getDefendTroopUserIds();
        LoggerService.debug("updateAllianceWarNode battleNodeId:{},type:{},oldDefence:{},newDefence:{}", battleNodeId, battleFieldNodeType, JsonUtils.toString(oldDefencers), JsonUtils
                .toString(newDefencers));
        List<Long> removeUsers = new ArrayList<Long>();
        List<Long> addUsers = new ArrayList<Long>();
        for (Long uid : oldDefencers) {
            if (newDefencers.contains(uid)) {
                continue;
            } else {
                removeUsers.add(uid);
            }
        }

        for (Long uid : newDefencers) {
            if (oldDefencers.contains(uid)) {
                continue;
            } else {
                addUsers.add(uid);
            }
        }

        for (Long uid : removeUsers) {
            LoggerService.debug("updateAllianceWarNode-remove uid:{},nid:{}", uid, getNodeId());
            ViewAlliBattleUpdataData updateData = ViewService.instance.createRemoveTroopMessage(getConfIndex(), uid);
            WorldMessageManager.instance.sendUpdateData(updateData, getAllianceWarId());
        }

        for (Long uid : addUsers) {
            LoggerService.debug("updateAllianceWarNode-addNew uid:{},nid:{}", uid, getNodeId());
            ViewAlliBattleUpdataData updateData = ViewService.instance.createAddTroopUpdateData(getConfIndex(), uid);
            WorldMessageManager.instance.sendUpdateData(updateData, getAllianceWarId());
        }

    }

    private List<Long> getDefendTroopUserIds() {
        if (defendingTroops != null) {
            return new ArrayList<Long>(defendingTroops.values());
        } else {
            return new ArrayList<Long>();
        }
    }

    public void onDelete() {
        LoggerService.debug("deleteAllianceWarNode battleNodeId:{},type:{}", battleNodeId, battleFieldNodeType);
    }

    public BattleFieldNodeType getBattleFieldNodeType() {
        return battleFieldNodeType;
    }

    public boolean isInBattle() {
        return inBattle;
    }

    public void setInBattle(boolean inBattle) {
        this.inBattle = inBattle;
    }

    public long getFirstDefencer() {
        if (defendingTroops != null && defendingTroops.size() > 0) {
            return defendingTroops.values().iterator().next();
        } else {
            return UserInfo.NO_USER;
        }

    }

    public boolean addDefendTroop(long troopId, long userId) {
        if (defendingTroops == null) {
            defendingTroops = new LinkedHashMap<Long, Long>();
        }
        boolean addNew = false;
        if (!defendingTroops.containsKey(troopId)) {
            LoggerService.debug("add defend troop node:{},userId:{}", getId(), userId);
            defendingTroops.put(troopId, userId);
            addNew = true;
        }
        return addNew;
    }

    public void removeMarching(long id) {
        if (marchingTroops != null) {
            if (marchingTroops.containsKey(id)) {
                LoggerService.debug("node:{} remove marching:{}", getId(), id);
                marchingTroops.remove(id);
            }
        }
    }

    public void addMarchTroop(long id, long userId) {
        if (marchingTroops == null) {
            marchingTroops = new LinkedHashMap<Long, Long>();
        }

        if (!marchingTroops.containsKey(id)) {
            LoggerService.debug("add marching node:{},troop:{}", getId(), id);
            marchingTroops.put(id, userId);
        }

    }

    public void clearDefenceTroops() {
        if (defendingTroops != null) {
            defendingTroops.clear();
        }

    }

    public boolean removeDefencer(long userId) {
        if (defendingTroops != null) {
            boolean remove = false;
            if (defendingTroops.containsKey(userId)) {
                remove = true;
                defendingTroops.remove(userId);
                LoggerService.debug("remove defencer node:{},userId:{}", getId(), userId);
            }
            return remove;
        }
        return false;
    }

    public int getMapIndex() {
        return mapIndex;
    }

    public boolean inMarchingTroop(long userId) {
        boolean ret = false;
        if (marchingTroops != null) {
            ret = marchingTroops.containsKey(userId);
        }
        return ret;
    }

    public boolean inDefencingTroop(long userId) {
        boolean ret = false;
        if (defendingTroops != null) {
            ret = defendingTroops.containsKey(userId);
        }
        return ret;
    }

    public boolean inAttackingTroop(long userId) {
        boolean ret = false;
        if (attackingTroops != null) {
            ret = attackingTroops.contains(userId);
        }
        return ret;
    }

    public boolean hasTroopUser(long userId) {
        boolean ret = false;
        if (defendingTroops != null) {
            ret = defendingTroops.containsKey(userId);
        }
        if (!ret) {
            if (marchingTroops != null) {
                ret = marchingTroops.containsKey(userId);
            }
        }
        if (!ret) {
            if (attackingTroops != null) {
                ret = attackingTroops.contains(userId);
            }
        }
        return ret;
    }

    public void addAttackingTroop(long userId) {
        if (attackingTroops == null) {
            attackingTroops = new ArrayList<Long>();
        }

        if (!attackingTroops.contains(userId)) {
            LoggerService.debug("add attacking node:{},userId:{}", getId(), userId);
            attackingTroops.add(userId);
        }

    }

    public void clearAttackingTroops() {
        if (attackingTroops != null) {
            attackingTroops.clear();
        }
    }

    public void removeAttacker(long userId) {
        if (attackingTroops != null) {
            if (attackingTroops.contains(userId)) {
                LoggerService.debug("remove attacking node:{},userId:{}", getId(), userId);
                attackingTroops.remove(userId);
            }
        }
    }

}
