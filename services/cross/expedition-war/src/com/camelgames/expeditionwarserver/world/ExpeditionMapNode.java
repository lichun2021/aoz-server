package com.camelgames.expeditionwarserver.world;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWBuff;

public class ExpeditionMapNode extends WorldExpeditionEntity {
    final public static int EMPTY_MAPNODE_GID = 0;
    final public static int BLOCK_MAPNODE_GID = -1;
    int gid = EMPTY_MAPNODE_GID;
    boolean inBattle;

    MapBuildingConf mapBuildingConf;
    int battleIndex;

    public ExpeditionMapNode(long id, long warId, int gid) {
        this.id = id;
        this.warId = warId;
        this.gid = gid;
        this.battleIndex = 0;
        ExpeditionMapNode mapNode = (ExpeditionMapNode) RequestContext.getCachedWorldEntity(getEntityName());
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

    public boolean isCity() {
        return gid == GlobalType.mapCity.id();
    }

    public boolean isBlock() {
        return gid == BLOCK_MAPNODE_GID;
    }

    public boolean isEmpty() {
        return gid == EMPTY_MAPNODE_GID;
    }

    public boolean isExpeditionBaseTower() {
        return gid == GlobalType.mapExpeditionBaseTower.id();
    }

    public boolean isExpeditionBuffTower() {
        return gid == GlobalType.mapExpeditionBuffTower.id();
    }

    public boolean isExpeditionWatchTower() {
        return gid == GlobalType.mapExpeditionWatchTower.id();
    }

    public boolean isExpeditionMine() {
        return gid == GlobalType.mapExpeditionMine.id();
    }

    public boolean hasDefencing() {
        return ExpeditionMapNodeTroopManager.getDefendingTroops(id, this.warId).size() > 0;
    }

    public Map<Long, Long> getDefendTroops() {
        return ExpeditionMapNodeTroopManager.getDefendingTroops(id, this.warId);
    }

    public Map<Long, Long> getRallyingTroops() {
        return ExpeditionMapNodeTroopManager.getRallyingTroops(id, this.warId);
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
        return ExpeditionMapNodeTroopManager.getMarchingTroops(id, this.warId);
    }

    public Map<Long, Long> getWaitingAttackTroops() {
        return ExpeditionMapNodeTroopManager.getWaitingAttackTroops(id, this.warId);
    }

    public Map<Long, Long> getAllTroops() {
        return ExpeditionMapNodeTroopManager.getAllTroops(id, this.warId);
    }

    public int x() {
        return idToX(id);
    }

    public int y() {
        return idToY(id);
    }

    public static double distance(ExpeditionMapNode from, ExpeditionMapNode to) {
        return getSegment(from, to).distance();
    }

    public static double distance(long fromNodeId, long toNodeId) {
        int fromx = idToX(fromNodeId);
        int fromy = idToY(fromNodeId);
        int tox = idToX(toNodeId);
        int toy = idToY(toNodeId);
        return Segment.distance(fromx, fromy, tox, toy);
    }

    public static Segment getSegment(ExpeditionMapNode from, ExpeditionMapNode to) {
        double fromX = from.x() + from.getWidth() / 2.0;
        double fromY = from.y() + from.getHeight() / 2.0;
        double toX = to.x() + to.getWidth() / 2.0;
        double toY = to.y() + to.getHeight() / 2.0;
        return new Segment(fromX, fromY, toX, toY);
    }

    public static int idToY(long id) {
        return (int) (id / WorldExpeditionMapManager.instance.getMapWidth());
    }

    public static int idToX(long id) {
        return (int) (id % WorldExpeditionMapManager.instance.getMapWidth());
    }

    public static int idToZoneIndex(long id) {
        return xyToZoneIndex(idToX(id), idToY(id));
    }

    public static int xyToZoneIndex(int x, int y) {
        int zoneX = x / ExpeditionMapZone.width;
        int zoneY = y / ExpeditionMapZone.height;
        return zoneY * WorldExpeditionMapManager.instance.getZoneWidth() + zoneX;
    }

    public static long toId(int x, int y) {
        return y * WorldExpeditionMapManager.instance.getMapWidth() + x;
    }

    @Override
    protected WorldExpeditionEntity copyTo() {
        ExpeditionMapNode obj = new ExpeditionMapNode(id, this.warId, this.gid);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldExpeditionEntity entity) {
        ExpeditionMapNode node = (ExpeditionMapNode) entity;
        copy(this, node);
    }

    protected void copy(ExpeditionMapNode a, ExpeditionMapNode b) {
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
        return ExpeditionMapNodeManager.getInstance(this.warId).getMapNodeLock(id);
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
            mapBuildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, this.getLevel());
        }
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
        int x = ExpeditionMapNode.idToX(id);
        int y = ExpeditionMapNode.idToY(id);
        int left = Math.max(0, x - getViewWidth());
        int top = Math.max(0, y - getViewHeight());
        int right = Math.min(WorldExpeditionMapManager.instance.getMapWidth(), x + getViewWidth() + getWidth());
        int bottom = Math.min(WorldExpeditionMapManager.instance.getMapHeight(), y + getViewHeight() + getHeight());
        return new Rect(left, top, right, bottom);
    }

    public Rect getRect() {
        return getRect(id);
    }

    public Rect getRect(long id) {
        int x = ExpeditionMapNode.idToX(id);
        int y = ExpeditionMapNode.idToY(id);
        return new Rect(x, y, x + getWidth(), y + getHeight());
    }

    protected void onAdd() {
    }

    protected void onUpdate() {
    }

    protected void onDelete() {
    }

    public void create() {
        boolean ignoreBlock = false;
        if (!Bootstrap.isStarted() && ConstantConfig.relocate_overlap && !ignoreBlock) {
            WorldExpeditionLoader.trySetUnoverlapId(this);
        }
        if (!WorldExpeditionMapManager.instance.isClearRect(getRect(), ignoreBlock, this.warId, null)) {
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
        ExpeditionAllianceBattleManager.getInstance(this.warId).updateAllianceBattleOnMapNodeDelete(this);
        Map<Long, Long> troops = new LinkedHashMap<Long, Long>(getDefendTroops());
        troops.putAll(getWaitingAttackTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(entry.getKey());
            if (troopInfo != null) {
                ExpeditionTroopService.instance.withdraw(troopInfo);
            }
        }

        troops = new LinkedHashMap<Long, Long>(getMarchingTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            ExpeditionMapNodeTroopManager.removeMarchingTroop(id, this.warId, entry.getKey());
        }
        troops = new LinkedHashMap<Long, Long>(getRallyingTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            ExpeditionMapNodeTroopManager.removeRallyingTroop(id, this.warId, entry.getKey());
        }
        ExpeditionMapNodeTroopManager.removeAllTroops(id, this.warId);
        super.delete();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    @Override
    public String getEntityName() {
        return ExpeditionMapNode.class.getSimpleName() + "_" + this.warId + "_" + id;
    }

    public boolean hasProtect() {
        return false;
    }

    public boolean hasFog() {
        return false;
    }

    public void removeProtect() {

    }

    public ExpeditionBattle createBattle() {
        battleIndex++;
        ExpeditionBattle battle = new ExpeditionBattle(this.getBattleId(), this.warId);
        battle.setNodeId(id);
        return battle;
    }

    public int getLevel() {
        return 0;
    }

    public <T extends ExpeditionMapNode> T copyWithId(long id) {
        T newNode = (T) this.copyTo();
        newNode.id = id;
        return newNode;
    }

    public ViewEWBuff getNodeBuffs(ExpeditionWarStatus warStatus) {
        return null;
    }

    public int getExpireLeftTime() {
        return 0;
    }

}
