package com.camelgames.doomsdayserver.battlefield.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.GameEnum;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldBuffType;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeBuffConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldEntity;
import com.google.common.collect.Lists;

public class BattleFieldMapNode extends BattleFieldWorldEntity {
    public enum BattleFieldNodeType implements GameEnum {
        AlliWarHeadquarters(1), //
        AlliWarTower(2),

        ;

        private int id;

        private BattleFieldNodeType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

    }

    ReentrantLock nodeLock = null;
    LinkedHashMap<Long, Long> defendingTroops;
    LinkedHashMap<Long, Long> marchingTroops;
    // 进攻方到达节点,进入战斗队列
    LinkedHashMap<Long, Long> attackingTroops;

    LinkedHashMap<Long, Long> waitingAttackTroops;
    boolean inBattle;

    // nodeId*100+index
    int battleIndex;
    // 末尾3位为配置数据
    // 主键 或者 唯一索引: (warId * 10 + mapIndex % 4096) * 100 + nodeIndex;
    private long battleNodeId;
    MapBuildingConf mapBuildingConf;
    private int mapIndex;

    BattleFieldNodeType battleFieldNodeType;

    // buff
    NodeBuffValue buff;

    public static long toId(long battleId, int nodeIndex, int mapIndex) {
        return (battleId * 10 + mapIndex % 4096) * 100 + nodeIndex;
    }

    public static long toWarId(long nodeId) {
        return nodeId / 1000;
    }

    public static int toNodeIndex(long id) {
        return (int) (id % 100);
    }

    public long getAllianceWarId() {
        return battleNodeId / 1000;
    }

    public BattleFieldMapNode(long battleId, int nodeIndex, BattleFieldNodeType type, int mapIndex) {
        this.battleIndex = 0;
        this.inBattle = false;
        this.battleFieldNodeType = type;
        this.battleNodeId = toId(battleId, nodeIndex, mapIndex);
        this.id = battleNodeId;
        this.mapIndex = mapIndex;

    }

    public long getBattleId() {
        return id * 100 + battleIndex;
    }

    public BattlefieldNodeBattle createBattle() {
        this.battleIndex++;

        BattlefieldNodeBattle battle = new BattlefieldNodeBattle();
        battle.setId(getBattleId());
        battle.setNodeId(id);
        return battle;
    }

    private BattleFieldMapNode() {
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
    protected BattleFieldWorldEntity copyTo() {
        BattleFieldMapNode newMapNode = new BattleFieldMapNode();
        newMapNode.copyFrom(this);
        return newMapNode;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        BattleFieldMapNode oldNode = (BattleFieldMapNode) entity;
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
            this.attackingTroops = new LinkedHashMap<Long, Long>(oldNode.attackingTroops);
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
        if (oldNode.buff != null) {
            this.buff = oldNode.buff.copyOf();
        } else {
            this.buff = null;
        }
    }

    public List<Long> getAttackUsers() {
        if (attackingTroops == null) {
            return new ArrayList<Long>();
        } else {
            return Lists.newArrayList(attackingTroops.values());
        }
    }

    public List<Long> getAttackTroops() {
        if (attackingTroops == null) {
            return new ArrayList<Long>();
        } else {
            return Lists.newArrayList(attackingTroops.keySet());
        }
    }

    public Map<Long, Long> getMarchingTroops() {
        return Collections.unmodifiableMap(marchingTroops == null ? (new LinkedHashMap<Long, Long>()) : marchingTroops);
    }

    public Map<Long, Long> getDefendTroops() {
        return Collections.unmodifiableMap(defendingTroops == null ? (new LinkedHashMap<Long, Long>()) : defendingTroops);
    }

    // marching状态的troop 不在节点
    public List<Long> getTroopsInNode() {
        List<Long> ret = new ArrayList<Long>();
        ret.addAll(getAttackTroops());
        ret.addAll(getDefendTroopsId());
        ret.addAll(getWaitingAttackMap().keySet());
        return ret;
    }

    @Override
    protected ReentrantLock getLock() {
        synchronized (this) {
            if (nodeLock == null) {
                nodeLock = new ReentrantLock(true);
            }
            return nodeLock;
        }
    }

    public List<Long> getDefendTroopUserIds() {
        if (defendingTroops != null) {
            return new ArrayList<Long>(defendingTroops.values());
        } else {
            return new ArrayList<Long>();
        }
    }

    public List<Long> getDefendTroopsId() {
        if (defendingTroops != null) {
            return new ArrayList<Long>(defendingTroops.keySet());
        } else {
            return new ArrayList<Long>();
        }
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
        Long preValue = defendingTroops.put(troopId, userId);
        return preValue == null;
    }

    public void removeMarching(long id) {
        if (marchingTroops != null) {
            marchingTroops.remove(id);
        }
    }

    public void addMarchTroop(long id, long userId) {
        if (marchingTroops == null) {
            marchingTroops = new LinkedHashMap<Long, Long>();
        }

        if (!marchingTroops.containsKey(id)) {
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
            Long preVal = defendingTroops.remove(userId);
            return preVal != null;
        }
        return false;
    }

    public int getMapIndex() {
        return mapIndex;
    }

    public boolean inDefencingTroop(long userId) {
        boolean ret = false;
        if (defendingTroops != null) {
            ret = defendingTroops.containsKey(userId);
        }
        return ret;
    }

    public boolean inAttackingTroop(long troopId) {
        boolean ret = false;
        if (attackingTroops != null) {
            ret = attackingTroops.containsKey(troopId);
        }
        return ret;
    }

    public boolean hasTroopId(long troopId) {
        boolean ret = false;
        if (defendingTroops != null) {
            ret = defendingTroops.containsKey(troopId);
        }
        if (!ret) {
            if (marchingTroops != null) {
                ret = marchingTroops.containsKey(troopId);
            }
        }
        if (!ret) {
            if (attackingTroops != null) {
                ret = attackingTroops.containsKey(troopId);
            }
        }
        return ret;
    }

    public List<Long> getAllTroops() {
        List<Long> retList = new ArrayList<Long>();
        retList.addAll(Lists.newArrayList(getMarchingTroops().keySet()));
        retList.addAll(Lists.newArrayList(getDefendTroops().keySet()));
        retList.addAll(getAttackTroops());
        retList.addAll(Lists.newArrayList(getWaitingAttackMap().keySet()));
        return retList;
    }

    public void addAttackingTroop(long troopId, long userId) {
        if (attackingTroops == null) {
            attackingTroops = new LinkedHashMap<Long, Long>();
            attackingTroops.put(troopId, userId);
        } else {
            if (!attackingTroops.containsKey(troopId)) {
                attackingTroops.put(troopId, userId);
            }
        }

    }

    public void clearAttackingTroops() {
        if (attackingTroops != null) {
            attackingTroops.clear();
        }
    }

    public void removeAttacker(long troopId) {
        if (attackingTroops != null) {
            attackingTroops.remove(troopId);
        }
    }

    @Override
    public void create() {
        LoggerService.debug("add battleFieldMapNode{} context:{}", id, getCurrentContextName());
        super.create();
        if (!isServerStarted()) {
            commit();
        }
    }

    public void setNodeBuff(AllianceWarNodeBuffConf buffConf) {
        if (buffConf != null) {
            this.buff = new NodeBuffValue();
            this.buff.type = buffConf.getType().id();
            this.buff.value = buffConf.getEffect();
            // 如果传送门value是0 ,那么当作1
            if (this.buff.type == BattleFieldBuffType.Tranfer.id() && this.buff.value < 1) {
                this.buff.value = 1.0;
            }

            this.buff.valid = true;
            if (buffConf.getCount() > 0) {
                this.buff.count = buffConf.getCount();
            } else if (buffConf.getCount() == 0) {
                this.buff.count = Integer.MAX_VALUE;
            } else {
                this.buff = null;
            }
        }

    }

    public List<Double> getBuffs() {
        if (hasValidBuffs()) {
            List<Double> retList = new ArrayList<Double>();
            retList.add(new Double(buff.type));
            retList.add(new Double(buff.value));
            return retList;
        } else {
            return null;
        }
    }

    public boolean hasValidBuffs() {
        return buff != null && buff.valid && buff.count > 0;
    }

    public boolean hasValidBuffByType(BattleFieldBuffType buffType) {
        return hasValidBuffs() && buff.type == buffType.id();
    }

    public boolean hasWaitingBuffType(BattleFieldBuffType buffType) {
        // randomBuffId不为0代表是随机出来的炸弹
        return buff != null && buff.type == buffType.id();
    }

    public int getBuffType() {
        if (!hasValidBuffs()) {
            return -1;
        }
        return buff.type;
    }

    public double getBuffValue() {
        if (!hasValidBuffs()) {
            return 0;
        }
        return buff.value;
    }

    public void useBuff() {
        buff.count = buff.count - 1;
        if (buff.count <= 0) {
            buff = null;
        } else {
            buff.valid = false;
        }
    }

    private static class NodeBuffValue {
        int type;
        double value;
        int count;
        boolean valid;

        NodeBuffValue copyOf() {
            NodeBuffValue newValue = new NodeBuffValue();
            newValue.type = type;
            newValue.value = value;
            newValue.count = count;
            newValue.valid = valid;
            return newValue;
        }
    }

    public boolean tryToRefreshBuff() {
        boolean retVal = false;
        if (!hasValidBuffs() && buff != null) {
            // if (randomBuffId > 0) {
            // AllianceWarNodeBuffConf newBuff = AllianceWarMapNodeConfManager.instance.getRandomBuff(randomBuffId, buff.count);
            // setNodeBuff(newBuff);
            // retVal = true;
            // } else {
            if (buff.count > 0) {
                buff.valid = true;
                retVal = true;
                // }
            }
        }
        return retVal;
    }

    public boolean hasRefreshCount() {
        if (buff != null) {
            return buff.count > 1;
        } else {
            return false;
        }
    }

    public BattleFieldNodeType getBattleFieldNodeType() {
        return battleFieldNodeType;
    }

    public Map<Long, Long> getWaitingAttackMap() {
        if (waitingAttackTroops != null) {
            return Collections.unmodifiableMap(waitingAttackTroops);
        } else {
            return new LinkedHashMap<Long, Long>();
        }
    }

    public boolean inWaitingAttack(long troopId) {
        boolean ret = false;
        if (waitingAttackTroops != null) {
            ret = waitingAttackTroops.containsKey(troopId);
        }
        return ret;
    }

    public void addWaitingAttackTroop(BattleUnit battleUnit) {
        LoggerService.debug("addWaitingAttackTroop nodeId:{},troopId:{},userId:{}", this.id, battleUnit.getBattleUnitId(), battleUnit.getUserId());
        if (waitingAttackTroops == null) {
            waitingAttackTroops = new LinkedHashMap<Long, Long>();
        }
        waitingAttackTroops.put(battleUnit.getBattleUnitId(), battleUnit.getUserId());
    }

    public void removeWaitingAttack(Long troopId) {
        if (waitingAttackTroops != null) {
            LoggerService.debug("removeWaitingAttack nodeId:{},troopId:{}", this.id, troopId);
            waitingAttackTroops.remove(troopId);
        }
    }

    public void clearWaitingAttackTroops() {
        if (waitingAttackTroops != null) {
            waitingAttackTroops.clear();
        }
    }

    public boolean hasMarchingTroop(long battleUnitId) {
        if (marchingTroops != null) {
            return marchingTroops.containsKey(battleUnitId);
        } else {
            return false;
        }
    }

}
