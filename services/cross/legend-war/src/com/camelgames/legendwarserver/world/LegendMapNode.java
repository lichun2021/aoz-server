package com.camelgames.legendwarserver.world;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.legendwarserver.Bootstrap;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

public class LegendMapNode extends WorldLegendEntity {
    final public static int EMPTY_MAPNODE_GID = 0;
    final public static int BLOCK_MAPNODE_GID = -1;
    int gid = EMPTY_MAPNODE_GID;
    boolean inBattle;

    MapBuildingConf mapBuildingConf;
    int battleIndex;

    public LegendMapNode(long id, long warId, int gid) {
        this.id = id;
        this.warId = warId;
        this.gid = gid;
        this.battleIndex = 0;
        LegendMapNode mapNode = (LegendMapNode) RequestContext.getCachedWorldEntity(getEntityName());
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

    public boolean isNpc() {
        return gid == GlobalType.mapNpc1.id() || gid == GlobalType.mapNpc4.id();
    }

    public boolean isNpc5() {
        return GlobalType.isNpc5(gid);
    }

    public boolean isLegendMonster() {
        return gid == GlobalType.mapLegendNpc.id();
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

    public boolean isEmpty() {
        return gid == EMPTY_MAPNODE_GID;
    }

    public boolean isNpc9() {
        return gid == GlobalType.mapNpc9.id();
    }

    public boolean isFarming() {
        return isResourceNode() && !getDefendTroops().isEmpty();
    }

    public boolean hasDefencing() {
        return LegendMapNodeTroopManager.getDefendingTroops(id, this.warId).size() > 0;
    }

    public Map<Long, Long> getDefendTroops() {
        return LegendMapNodeTroopManager.getDefendingTroops(id, this.warId);
    }

    public Map<Long, Long> getRallyingTroops() {
        return LegendMapNodeTroopManager.getRallyingTroops(id, this.warId);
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
        return LegendMapNodeTroopManager.getMarchingTroops(id, this.warId);
    }

    public Map<Long, Long> getWaitingAttackTroops() {
        return LegendMapNodeTroopManager.getWaitingAttackTroops(id, this.warId);
    }

    public Map<Long, Long> getAllTroops() {
        return LegendMapNodeTroopManager.getAllTroops(id, this.warId);
    }

    public int x() {
        return idToX(id);
    }

    public int y() {
        return idToY(id);
    }

    public static double distance(LegendMapNode from, LegendMapNode to) {
        return getSegment(from, to).distance();
    }

    public static double distance(long fromNodeId, long toNodeId) {
        int fromx = idToX(fromNodeId);
        int fromy = idToY(fromNodeId);
        int tox = idToX(toNodeId);
        int toy = idToY(toNodeId);
        return Segment.distance(fromx, fromy, tox, toy);
    }

    public static Segment getSegment(LegendMapNode from, LegendMapNode to) {
        double fromX = from.x() + from.getWidth() / 2.0;
        double fromY = from.y() + from.getHeight() / 2.0;
        double toX = to.x() + to.getWidth() / 2.0;
        double toY = to.y() + to.getHeight() / 2.0;
        return new Segment(fromX, fromY, toX, toY);
    }

    public static int idToY(long id) {
        return (int) (id / WorldLegendMapManager.instance.getMapWidth());
    }

    public static int idToX(long id) {
        return (int) (id % WorldLegendMapManager.instance.getMapWidth());
    }

    public static int idToZoneIndex(long id) {
        return xyToZoneIndex(idToX(id), idToY(id));
    }

    public static int xyToZoneIndex(int x, int y) {
        int zoneX = x / LegendMapZone.width;
        int zoneY = y / LegendMapZone.height;
        return zoneY * WorldLegendMapManager.instance.getZoneWidth() + zoneX;
    }

    public static long toId(int x, int y) {
        return y * WorldLegendMapManager.instance.getMapWidth() + x;
    }

    @Override
    protected WorldLegendEntity copyTo() {
        LegendMapNode obj = new LegendMapNode(id, this.warId, this.gid);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldLegendEntity entity) {
        LegendMapNode node = (LegendMapNode) entity;
        copy(this, node);
    }

    protected void copy(LegendMapNode a, LegendMapNode b) {
        a.inBattle = b.inBattle;
        a.gid = b.gid;
        a.id = b.id;
        a.battleIndex = b.battleIndex;
        a.warId = b.warId;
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
        return LegendMapNodeManager.getInstance(this.warId).getMapNodeLock(id);
    }

    @Override
    protected void rollback() {
        super.rollback();
    }

    public long getBattleId() {
        return warId * 100000000l + id * 1000 + battleIndex;
    }

    public static long getMapNodeByBattleId(long battleId) {
        return (battleId - battleId / 100000000l * 100000000l) / 1000;
    }

    public static long getWarIdByBattleId(long battleId) {
        return battleId / 100000000l;
    }

    public long getViewId() { // TODO 非常非常重要
        return id;
    }

    public long getUserId() {
        return getFirstDefenceUser();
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
        int x = LegendMapNode.idToX(id);
        int y = LegendMapNode.idToY(id);
        int left = Math.max(0, x - getViewWidth());
        int top = Math.max(0, y - getViewHeight());
        int right = Math.min(WorldLegendMapManager.instance.getMapWidth(), x + getViewWidth() + getWidth());
        int bottom = Math.min(WorldLegendMapManager.instance.getMapHeight(), y + getViewHeight() + getHeight());
        return new Rect(left, top, right, bottom);
    }

    public Rect getRect() {
        return getRect(id);
    }

    public Rect getRect(long id) {
        int x = LegendMapNode.idToX(id);
        int y = LegendMapNode.idToY(id);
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
        if (!Bootstrap.isStarted() && ConstantConfig.relocate_overlap && !ignoreBlock) {
            WorldLegendLoader.trySetUnoverlapId(this);
        }
        if (!WorldLegendMapManager.instance.isClearRect(getRect(), ignoreBlock, this.warId, null)) {
            throw RPCExceptions.error(RPCErrorType.ErrorMapNodeOverlap, "mapnode area is not clear %s, %s ", idToX(id), idToY(id));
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
        LegendAllianceBattleManager.getInstance(this.warId).updateAllianceBattleOnMapNodeDelete(this);
        Map<Long, Long> troops = new LinkedHashMap<Long, Long>(getDefendTroops());
        troops.putAll(getWaitingAttackTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(entry.getKey());
            if (troopInfo != null) {
                LegendTroopService.instance.withdraw(troopInfo);
            }
        }

        troops = new LinkedHashMap<Long, Long>(getMarchingTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            LegendMapNodeTroopManager.removeMarchingTroop(id, this.warId, entry.getKey());
        }
        troops = new LinkedHashMap<Long, Long>(getRallyingTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            LegendMapNodeTroopManager.removeRallyingTroop(id, this.warId, entry.getKey());
        }
        LegendMapNodeTroopManager.removeAllTroops(id, this.warId);
        super.delete();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    @Override
    public String getEntityName() {
        return LegendMapNode.class.getSimpleName() + "_" + this.warId + "_" + id;
    }

    public boolean hasProtect() {
        return false;
    }

    public boolean hasFog() {
        return false;
    }

    public void removeProtect() {

    }

    public LegendBattle createBattle() {
        battleIndex++;
        LegendBattle battle = new LegendBattle(this.getBattleId(), this.warId);
        battle.setNodeId(id);
        return battle;
    }

    public int getLevel() {
        return 0;
    }

    public <T extends LegendMapNode> T copyWithId(long id) {
        T newNode = (T) this.copyTo();
        newNode.id = id;
        return newNode;
    }

    public boolean isNpc4() {
        return gid == GlobalType.mapNpc4.id();
    }

}
