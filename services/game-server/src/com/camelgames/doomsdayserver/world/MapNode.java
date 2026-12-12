package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.locks.ReentrantLock;

public class MapNode extends WorldEntity {
    final public static int EMPTY_MAPNODE_GID = 0;
    final public static int BLOCK_MAPNODE_GID = -1;
    int gid = EMPTY_MAPNODE_GID;
    boolean inBattle;

    AllianceBuildingConf allianceBuildingConf;
    MapBuildingConf mapBuildingConf;
    int battleIndex;
    Map<Long, Integer> troopCountMap;

    public MapNode(long id, int gid) {
        this.id = id;
        this.gid = gid;
        this.battleIndex = 0;
        MapNode mapNode = (MapNode) RequestContext.getCachedWorldEntity(getEntityName());
        if (mapNode != null && mapNode.isEmpty()) {
            this.copyFrom(mapNode);
            this.gid = gid;
        }
    }

    public int getGid() {
        return gid;
    }

    public GlobalType getType() {
        if (gid == EMPTY_MAPNODE_GID || gid == BLOCK_MAPNODE_GID) {
            return null;
        } else {
            return GlobalType.get(gid);
        }
    }

    public Integer getTypeId() {
        if (gid == EMPTY_MAPNODE_GID || gid == BLOCK_MAPNODE_GID) {
            return null;
        } else {
            return gid;
        }
    }

    public boolean isResourceNode() {
        return gid == GlobalType.mapOilMine.id() || gid == GlobalType.mapIronMine.id() || gid == GlobalType.mapRareEarthMine.id() || gid == GlobalType.mapFoodMine.id() || gid == GlobalType.mapMojoMine
                .id() || gid == GlobalType.mapAdvanceOilMine.id() || gid == GlobalType.mapAdvanceIronMine.id() || gid == GlobalType.mapAdvanceRareEarthMine.id() || gid == GlobalType.mapAdvanceFoodMine
                        .id() || gid == GlobalType.mapAdvanceMojoMine.id();
    }

    public boolean isSuperResourceNode() {
        return gid == GlobalType.mapAdvanceOilMine.id() || gid == GlobalType.mapAdvanceIronMine.id() || gid == GlobalType.mapAdvanceRareEarthMine.id() || gid == GlobalType.mapAdvanceFoodMine.id()
                || gid == GlobalType.mapAdvanceMojoMine.id();
    }
    
    public boolean isBuffBuildingNode() {
        return gid == GlobalType.mapBuffBuildingJGC.id() || gid == GlobalType.mapBuffBuildingJQ.id() || gid == GlobalType.mapBuffBuildingSCCJ.id() || gid == GlobalType.mapBuffBuildingSWSYS.id();
    }

    public boolean isNpc() {
        return gid == GlobalType.mapNpc1.id() || gid == GlobalType.mapNpc4.id() || gid == GlobalType.mapNpc6_1.id() || gid == GlobalType.mapNpc6_2.id()
                || gid == GlobalType.mapHighEnergeOreMine.id() || gid == GlobalType.mapWorldBoss.id() || GlobalType.isArtifactBoss(gid)
                || GlobalType.isSummonMonster(gid) || gid == GlobalType.mapWorldBossNew.id() || gid == GlobalType.mapUraniumMonster.id();
    }

    public boolean isNpc5() {
        return GlobalType.isNpc5(gid);
    }

    public boolean isActivityNpc() {
        return GlobalType.isActivityNpc(gid);
    }

    public boolean isHalloweenNpc() {
        return gid == GlobalType.mapVisitNPC.id();
    }

    public boolean isNpc6() {
        return gid == GlobalType.mapNpc6_1.id() || gid == GlobalType.mapNpc6_2.id();
    }

    public boolean isNpc4() {
        return gid == GlobalType.mapNpc4.id();
    }

    public boolean isNpc1() {
        return gid == GlobalType.mapNpc1.id();
    }

    public boolean isCity() {
        return gid == GlobalType.mapCity.id();
    }

    public boolean isBlock() {
        return gid == BLOCK_MAPNODE_GID;
    }

    public boolean isKingdomNode() {
        return gid == GlobalType.mapKingdom.id();
    }

    public boolean isKingdomTower() {
        return gid == GlobalType.mapKingdomTower.id();
    }

    public boolean isPortalTower() {
        return gid == GlobalType.mapAlliancePortalTower.id();
    }
    
    public boolean isViceCityNode(){
        return gid == GlobalType.mapViceCityYD.id() || gid == GlobalType.mapViceCityHJ.id() || gid == GlobalType.mapViceCityWS.id();
    }
    public boolean isPortalGate() {
        return gid == GlobalType.mapAlliancePortalGate.id();
    }
    
    public boolean isAllianceNode() {
        return this instanceof AllianceMapNode;
    }

    public static boolean isAllianceNode(int gid) {
        return gid == GlobalType.mapAllianceCity.id() || gid == GlobalType.mapAlliancePortalGate.id() || gid == GlobalType.mapAllianceHonourGVGBronze.id()
                || gid == GlobalType.mapAllianceHonourGVGSilver.id() || gid == GlobalType.mapAllianceHonourGVGGolden.id() || gid == GlobalType.mapAllianceHonourTkBronze.id()
                || gid == GlobalType.mapAllianceHonourTkSilver.id() || gid == GlobalType.mapAllianceHonourTkGolden.id() || gid == GlobalType.mapAllianceHonourSW1.id()
                || gid == GlobalType.mapAllianceHonourSW2.id() || gid == GlobalType.mapAllianceHonourSW3.id() || gid == GlobalType.mapAllianceHonourSW4.id()
                || gid == GlobalType.mapAllianceHonourSW5.id() || gid == GlobalType.mapAllianceFlag.id() || gid == GlobalType.mapAllianceTechBuilding1.id()
                || gid == GlobalType.mapAllianceTechBuilding2.id() || gid == GlobalType.mapAllianceTechBuilding3.id() || gid == GlobalType.mapAllianceHieron.id();
    }

    public boolean isHighEnergeOreNode() {
        return gid == GlobalType.mapHighEnergeOreMine.id();
    }
    
    public boolean isUraniumMonster() {
    	return gid == GlobalType.mapUraniumMonster.id();
    }

    public boolean isSuperCarnivalCity() { return gid == GlobalType.mapAllianceCarnivalCity.id(); }

    public boolean isAllianceFlagInBossWar() {
        if (isAllianceNode()) {
            AllianceMapNode allianceNode = (AllianceMapNode) this;
            return allianceNode.isAllianceFlagAndBossOpen();
        } else {
            return false;
        }

    }

    public boolean isStrongholdNode() {
        return this instanceof StrongholdNode;
    }

    public boolean isEmpty() {
        return gid == EMPTY_MAPNODE_GID;
    }

    public boolean isFarming() {
        return isResourceNode() && !getDefendTroops().isEmpty();
    }

    public boolean hasDefencing() {
        return MapNodeTroopManager.getDefendingTroops(id).size() > 0;
    }

    public Map<Long, Long> getDefendTroops() {
        return MapNodeTroopManager.getDefendingTroops(id);
    }

    public Map<Long, Long> getRallyingTroops() {
        return MapNodeTroopManager.getRallyingTroops(id);
    }

    public long getFirstDefenceTroop() {
        Map<Long, Long> troops = getDefendTroops();
        if (troops.isEmpty()) {
            return -1;
        }
        return troops.keySet().iterator().next();
    }

    public long getFirstDefenceUser() {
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

    public Map<Long, Long> getMarchingTroops() {
        return MapNodeTroopManager.getMarchingTroops(id);
    }

    public Map<Long, Long> getWaitingAttackTroops() {
        return MapNodeTroopManager.getWaitingAttackTroops(id);
    }

    public Map<Long, Long> getAllTroops() {
        return MapNodeTroopManager.getAllTroops(id);
    }

    public int x() {
        return idToX(id);
    }

    public int y() {
        return idToY(id);
    }

    public static double distance(MapNode from, MapNode to) {
        return getSegment(from, to).distance();
    }

    public static double distance(long fromNodeId, long toNodeId) {
        int fromx = idToX(fromNodeId);
        int fromy = idToY(fromNodeId);
        int tox = idToX(toNodeId);
        int toy = idToY(toNodeId);
        return Segment.distance(fromx, fromy, tox, toy);
    }

    public static Segment getSegment(MapNode from, MapNode to) {
        double fromX = from.x() + from.getWidth() / 2.0;
        double fromY = from.y() + from.getHeight() / 2.0;
        double toX = to.x() + to.getWidth() / 2.0;
        double toY = to.y() + to.getHeight() / 2.0;
        return new Segment(fromX, fromY, toX, toY);
    }

    public static int idToY(long id) {
        return (int) (id / WorldMapManager.instance.getMapWidth());
    }

    public static int idToX(long id) {
        return (int) (id % WorldMapManager.instance.getMapWidth());
    }

    public static int idToZoneIndex(long id) {
        return xyToZoneIndex(idToX(id), idToY(id));
    }

    public static int xyToZoneIndex(int x, int y) {
        int zoneX = x / MapZone.width;
        int zoneY = y / MapZone.height;
        return zoneY * WorldMapManager.instance.getZoneWidth() + zoneX;
    }

    public static long toId(int x, int y) {
        return y * WorldMapManager.instance.getMapWidth() + x;
    }

    @Override
    protected WorldEntity copyTo() {
        MapNode obj = new MapNode(id, this.gid);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        MapNode node = (MapNode) entity;
        copy(this, node);
    }

    protected void copy(MapNode a, MapNode b) {
        a.inBattle = b.inBattle;
        a.gid = b.gid;
        a.id = b.id;
        a.battleIndex = b.battleIndex;
        if (b.troopCountMap == null) {
            a.troopCountMap = null;
        } else {
            a.troopCountMap = new HashMap<Long, Integer>(b.troopCountMap);
        }
    }

    public boolean isInBattle() {
        return inBattle;
    }

    public void setInBattle(boolean inBattle) {
        needSync();
        this.inBattle = inBattle;
    }

    @Override
    protected ReentrantLock getLock() {
        return MapNodeManager.getInstance().getMapNodeLock(id);
    }

    @Override
    protected void rollback() {
        super.rollback();
    }

    public long getBattleId() {
        return id * 100000 + battleIndex;
    }

    public static long getMapNodeByBattleId(long battleId) {
        return battleId / 100000;
    }

    public long getViewId() {
        return id;
    }

    public long getUserId() {
        return getFirstDefenceUser();
    }

    public Map<Long, Integer> getTroopCountMap() {
        return troopCountMap;
    }

    public boolean needTroopCount() {
        return this.isCity() || this.isAllianceNode() || this.isKingdomNode() || this.isKingdomTower() || this.isViceCityNode();
    }

    public void setTroopCountMap(Map<Long, Integer> troopCountMap) {
        this.troopCountMap = troopCountMap;
    }

    public int getWidth() {
        if (getMapBuildingConf() == null) {
            return 0;
        } else {
            return getMapBuildingConf().getWidth();
        }
    }

    private MapBuildingConf getMapBuildingConf() {
        if (mapBuildingConf == null) {
            mapBuildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, 0);
        }
        return mapBuildingConf;
    }

    public int getHeight() {
        if (getMapBuildingConf() == null) {
            return 0;
        } else {
            return getMapBuildingConf().getHeight();
        }
    }

    public int getViewWidth() {
        return 0;
    }

    public int getViewHeight() {
        return 0;
    }

    public Rect getViewRect() {
        int x = MapNode.idToX(id);
        int y = MapNode.idToY(id);
        int left = Math.max(0, x - getViewWidth());
        int top = Math.max(0, y - getViewHeight());
        int right = Math.min(WorldMapManager.instance.getMapWidth(), x + getViewWidth() + getWidth());
        int bottom = Math.min(WorldMapManager.instance.getMapHeight(), y + getViewHeight() + getHeight());
        return new Rect(left, top, right, bottom);
    }

    public Rect getRect() {
        return getRect(id);
    }

    public Rect getRect(long id) {
        int x = MapNode.idToX(id);
        int y = MapNode.idToY(id);
        return new Rect(x, y, x + getWidth(), y + getHeight());
    }

    protected void onAdd() {
    }

    protected void onUpdate() {
    }

    protected void onDelete() {
    }

    public void create() {
        boolean ignoreBlock = GlobalType.isNpc5(gid);
        if (!Bootstrap.isStarted() && ConstantConfig.relocate_overlap && !ignoreBlock && !GlobalType.isArtifactBoss(gid)) {
            WorldLoader.trySetUnoverlapId(this);
        }
        if (!WorldMapManager.instance.isClearRect(getRect(), ignoreBlock)) {
            throw RPCExceptions.error(RPCErrorType.ErrorMapNodeOverlap, "mapnode area is not clear %s, %s ,%s", idToX(id), idToY(id),this.getClass().getName());
        }
        super.create();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    public void testCreate() {
        // if (!Bootstrap.isStarted() && ConstantConfig.relocate_overlap) {
        // WorldLoader.trySetUnoverlapId(this);
        // }

        super.create();
        if (!Bootstrap.isStarted()) {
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
    	if(this.isCity()) {
    		if (LoggerService.isDebugEnabled()) {
                StackTraceElement[] traceElements = new RuntimeException().getStackTrace();
                int threadStep = 6;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < threadStep && i < traceElements.length; ++i) {
                    sb.append(traceElements[i].toString());
                    sb.append(" ");
                }
                LoggerService.debug("remove mapNode city {}, user {}, contextName {}, thread {}, when {}",
                        this.getId(), this.getUserId(), RequestContext.getCurrentContextName(), Thread.currentThread().getId(),
                        sb.toString());
            }
    	}
        Map<Long, Long> troops = new LinkedHashMap<Long, Long>(getDefendTroops());
        troops.putAll(getWaitingAttackTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(entry.getValue(), entry.getKey());
            if (troopInfo != null) {
                TroopService.instance.withdraw(troopInfo);
            }
        }

        AllianceBattleManager.getInstance().updateAllianceBattleOnMapNodeDelete(this);

        troops = new LinkedHashMap<Long, Long>(getMarchingTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            MapNodeTroopManager.removeMarchingTroop(id, entry.getKey());
        }
        troops = new LinkedHashMap<Long, Long>(getRallyingTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            MapNodeTroopManager.removeRallyingTroop(id, entry.getKey());
        }
        MapNodeTroopManager.removeAllTroops(id);
        super.delete();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    @Override
    public String getEntityName() {
        return MapNode.class.getSimpleName() + id;
    }

    public boolean isNeutral() {
        return getUserId() == UserInfo.NO_USER && !isAllianceNode();
    }

    public boolean hasProtect() {
        return false;
    }

    public boolean hasFog() {
        return false;
    }

    public void removeProtect() {

    }

    public Battle createBattle() {
        Battle battle = new Battle();
        battleIndex++;
        battle.setId(getBattleId());
        battle.setNodeId(id);
        return battle;
    }

    public int getLevel() {
        return 0;
    }

    public <T extends MapNode> T copyWithId(long id) {
        T newNode = (T) this.copyTo();
        newNode.id = id;
        return newNode;
    }

    public boolean isAllianceCity() {
        return gid == GlobalType.mapAllianceCity.id();
    }

    public boolean isSummonMonster() {
        return GlobalType.isSummonMonster(gid);
    }

    public boolean isTreasureNode() {
        return GlobalType.isTreasureMine(gid);
    }

    public boolean isPveChapterNode() {
        return GlobalType.isPveChapterNode(gid);
    }

    public boolean isWorldBoss() {
        return gid == GlobalType.mapWorldBoss.id() || gid == GlobalType.mapWorldBossNew.id();
    }

    public boolean isArtifactBoss() {
        return GlobalType.isArtifactBoss(gid);
    }
    public boolean isAllianceBuildingNeedChk(){
        return GlobalType.isAttackLimitSoldierPower(gid);
    }
    
    
    public boolean canTakeZombie() {
        return gid == GlobalType.mapCity.id() || gid == GlobalType.mapKingdom.id() || gid == GlobalType.mapKingdomTower.id()
                || gid == GlobalType.mapViceCityHJ.id() || gid == GlobalType.mapViceCityWS.id() || gid == GlobalType.mapViceCityYD.id();
    }


    /**
     * 用作节点行军部队数显示的方法，记录节点的所有者信息 如果所有者有联盟，那么返回联盟ID 否则返回-userId
     * 
     * @return
     */
    public long getNodeOwnerId() {
        if (!this.needTroopCount()) {
            return 0;
        }
        if (this.isCity()) {
            CityNode cityNode = (CityNode) this;
            WorldUser user = WorldUserManager.getInstance().getUserRead(cityNode.getUserId());
            return user != null && user.getAllianceId() > 0 ? user.getAllianceId(): -cityNode.getUserId();
        } else if (this.isAllianceNode()) {
        	if(this.isSuperCarnivalCity()) {
        		long userId = getUserId();
        		if(userId == UserInfo.NO_USER) {
        			AllianceCarnivalCityNode allianceCarnivalCityNode = (AllianceCarnivalCityNode) this;
        			return allianceCarnivalCityNode.allianceId;
        		}else {
        			WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        			if(user != null && user.hasAlliance()) {
        				return user.getAllianceId();
        			}else {
						return -userId;
					}
        			
				}
        	}else {
        		AllianceMapNode allianceNode = (AllianceMapNode) this;
                return allianceNode.getAllianceId();
			}
            
        } else {
            long userId = this.getFirstDefenceUser();
            if (userId == UserInfo.NO_USER) {
                return 0;
            } else {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                return user != null && user.getAllianceId() > 0 ? user.getAllianceId() : -userId;
            }
        }
        
    }
}
