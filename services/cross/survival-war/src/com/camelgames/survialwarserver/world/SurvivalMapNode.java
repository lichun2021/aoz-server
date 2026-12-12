package com.camelgames.survialwarserver.world;

import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeConfig;
import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class SurvivalMapNode extends WorldSurvivalEntity {
    boolean inBattle;
    int battleIndex;
    long allianceId; // 占领联盟id
    int x;
    int y;
    int z;
    int level;
    Map<Long, Long> spyAlliances = Maps.newHashMap();//allianceId:endTime
    Map<Long, Integer> troopCountMap;

	public SurvivalMapNode(long id, long warId) {
        this.id = id;
        this.warId = warId;
        this.battleIndex = 0;
        SurvivalWarNodeConfig conf = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(id);
        if (conf != null) {
            x = conf.getX();
            y = conf.getY();
            z = conf.getZ();
            level = conf.getLevel();
        }
    }

    /**
     * 两个地格是否相邻 => x,y,z三个差值最大为1
     * @param node1
     * @param node2
     * @return
     */
    public static boolean isAdjacent(SurvivalMapNode node1, SurvivalMapNode node2) {
        return Math.max(Math.abs(node2.x - node1.x), Math.max(Math.abs(node2.y - node1.y), Math.abs(node2.z - node1.z))) == 1;
    }

    /**
     * 计算两个地格之间的距离
     * @param node1
     * @param node2
     * @return
     */
    public static double distance(SurvivalMapNode node1, SurvivalMapNode node2) {
        double[] from = WorldSurvivalMapManager.coordinateToCenter(node1.x, node1.y, node1.z);
        double[] to = WorldSurvivalMapManager.coordinateToCenter(node2.x, node2.y, node2.z);
        Segment segment = new Segment(from[0], from[1], to[0], to[1]);
        return segment.distance();
    }


    @Override
    protected SurvivalMapNode copyTo() {
        SurvivalMapNode obj = new SurvivalMapNode(id, this.warId);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldSurvivalEntity entity) {
        SurvivalMapNode node = (SurvivalMapNode) entity;
        copy(this, node);
    }

    protected void copy(SurvivalMapNode a, SurvivalMapNode b) {
        a.inBattle = b.inBattle;
        a.id = b.id;
        a.battleIndex = b.battleIndex;
        a.warId = b.warId;
        a.allianceId = b.allianceId;
        a.spyAlliances = new HashMap<>(b.spyAlliances);
        if (b.troopCountMap == null) {
            a.troopCountMap = null;
        } else {
            a.troopCountMap = new HashMap<Long, Integer>(b.troopCountMap);
        }
    }

    public Map<Long, Integer> getTroopCountMap() {
        return troopCountMap;
    }

    public void setTroopCountMap(Map<Long, Integer> troopCountMap) {
        this.troopCountMap = troopCountMap;
    }

    public boolean isInBattle() {
        return inBattle;
    }

    public void setInBattle(boolean inBattle) {
        needSync();
        this.inBattle = inBattle;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        needSync();
        this.allianceId = allianceId;
    }

    @Override
    protected ReentrantLock getLock() {
        return SurvivalMapNodeManager.getInstance(this.warId).getMapNodeLock(id);
    }

    @Override
    protected void rollback() {
        super.rollback();
    }

    public long getBattleId() {
        return warId * 100000000l + id * 10000 + battleIndex;
    }

    public static long getMapNodeByBattleId(long battleId) {
        return (battleId - battleId / 100000000l * 100000000l) / 10000;
    }

    public static long getWarIdByBattleId(long battleId) {
        return battleId / 100000000l;
    }

    public long getViewId() { // TODO 非常非常重要
        return id;
    }

    protected void onAdd() {
    }

    protected void onUpdate() {
    }

    protected void onDelete() {
    }

    public void create() {
        super.create();
        if (! Bootstrap.isStarted()) {
            commit();
        }
    }

    public void update() {
        super.update();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    public void delete() {
//        LegendAllianceBattleManager.getInstance(this.warId).updateAllianceBattleOnMapNodeDelete(this);
//        Map<Long, Long> troops = new LinkedHashMap<Long, Long>(getDefendTroops());
//        troops.putAll(getWaitingAttackTroops());
//        for (Entry<Long, Long> entry : troops.entrySet()) {
//            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(entry.getKey());
//            if (troopInfo != null) {
//                LegendTroopService.instance.withdraw(troopInfo);
//            }
//        }
//
//        troops = new LinkedHashMap<Long, Long>(getMarchingTroops());
//        for (Entry<Long, Long> entry : troops.entrySet()) {
//            LegendMapNodeTroopManager.removeMarchingTroop(id, this.warId, entry.getKey());
//        }
//        troops = new LinkedHashMap<Long, Long>(getRallyingTroops());
//        for (Entry<Long, Long> entry : troops.entrySet()) {
//            LegendMapNodeTroopManager.removeRallyingTroop(id, this.warId, entry.getKey());
//        }
//        LegendMapNodeTroopManager.removeAllTroops(id, this.warId);
        super.delete();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    @Override
    public String getEntityName() {
        return SurvivalMapNode.class.getSimpleName() + "_" + this.warId + "_" + id;
    }

    public boolean hasProtect() {
        return false;
    }

    public boolean hasFog() {
        return false;
    }

    public void removeProtect() {

    }

    public SurvivalBattle createBattle() {
        battleIndex++;
        SurvivalBattle battle = new SurvivalBattle(this.getBattleId(), this.warId);
        battle.setNodeId(id);
        return battle;
    }

    public int getLevel() {
        return level;
    }

    public <T extends SurvivalMapNode> T copyWithId(long id) {
        T newNode = (T) this.copyTo();
        newNode.id = id;
        return newNode;
    }
    
    public Map<Long, Long> getDefendTroops() {
        return SurvivalMapNodeTroopManager.getDefendingTroops(id, this.warId);
    }
    
    public Map<Long, Long> getMarchingTroops() {
        return SurvivalMapNodeTroopManager.getMarchingTroops(id, this.warId);
    }

    public Map<Long, Long> getWaitingAttackTroops() {
        return SurvivalMapNodeTroopManager.getWaitingAttackTroops(id, this.warId);
    }

    public Map<Long, Long> getAllTroops() {
        return SurvivalMapNodeTroopManager.getAllTroops(id, this.warId);
    }
    
    public boolean hasDefencing() {
        return SurvivalMapNodeTroopManager.getDefendingTroops(id, this.warId).size() > 0;
    }


    public boolean hasDefencing(long userId) {
        return getDefendTroops().size() > 0 && getDefendTroops().values().contains(userId);
    }


    public long getFirstDefenceTroop() {
        Map<Long, Long> troops = getDefendTroops();
        if (troops.isEmpty()) {
            return -1;
        }
        return troops.keySet().iterator().next();
    }

    public long getFirstDefenceUser() {
    	if(isSurvivalMonster()) {
    		return UserInfo.SW_MONSTER;
    	}
        Map<Long, Long> troops = getDefendTroops();
        if (troops.isEmpty()) {
            return UserInfo.NO_USER;
        }
        return troops.get(getFirstDefenceTroop());
    }

    public long getFirstMarchingTroop() {
        Map<Long, Long> troops = getMarchingTroops();
        if (troops.isEmpty()) {
            return -1;
        }
        return troops.keySet().iterator().next();
    }

    public long getFirstMarchingUser() {
        Map<Long, Long> troops = getMarchingTroops();
        if (troops.isEmpty()) {
            return -1;
        }
        return troops.get(getFirstMarchingTroop());
    }
    
    public long getUserId() {
        return getFirstDefenceUser();
    }


    public boolean isSurvivalBase() {
        return level == 0;
    }
    
    public boolean isSurvivalMonster() {
    	return allianceId == -1;
    }
    
    public Map<Long, Long> getSpyAlliances() {
		return spyAlliances;
	}

	public void setSpyAlliances(Map<Long, Long> spyAlliances) {
		this.spyAlliances = spyAlliances;
	}
	
	public boolean isSpyActive(long allianceId) {
		return spyAlliances.containsKey(allianceId) && spyAlliances.get(allianceId) > Time.nowLong();
	}

    public Long getSpyTime(long allianceId) {
        return spyAlliances.getOrDefault(allianceId, null);
    }
    
//    public Integer getTypeId() {
//        if (gid == EMPTY_MAPNODE_GID || gid == BLOCK_MAPNODE_GID) {
//            return null;
//        } else {
//            return gid;
//        }
//    }


    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public int z() {
        return z;
    }
}
