package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.locks.ReentrantLock;

public class RoyalMapNode extends WorldRoyalEntity {
    public static final int EMPTY_MAPNODE_GID = 0;
    public static final int BLOCK_MAPNODE_GID = -1;
    int gid = EMPTY_MAPNODE_GID;
    boolean inBattle;

    MapBuildingConf mapBuildingConf;
    int battleIndex;

    public RoyalMapNode(long id, long warId, int battleField, int gid) {
        this.id = id;
        this.warId = warId;
        this.battleField = battleField;
        this.gid = gid;
        this.battleIndex = 0;
        RoyalMapNode mapNode = (RoyalMapNode) RequestContext.getCachedWorldEntity(getEntityName());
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

    public boolean isRoyalMonster() {
        return gid == GlobalType.mapRoyalWarNpc.id();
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

    public boolean hasDefencing() {
        return RoyalMapNodeTroopManager.getDefendingTroops(id, this.warId, this.battleField).size() > 0;
    }

    public Map<Long, Long> getDefendTroops() {
        return RoyalMapNodeTroopManager.getDefendingTroops(id, this.warId, this.battleField);
    }

    public Map<Long, Long> getRallyingTroops() {
        return RoyalMapNodeTroopManager.getRallyingTroops(id, this.warId, this.battleField);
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
        return RoyalMapNodeTroopManager.getMarchingTroops(id, this.warId, this.battleField);
    }

    public Map<Long, Long> getWaitingAttackTroops() {
        return RoyalMapNodeTroopManager.getWaitingAttackTroops(id, this.warId, this.battleField);
    }

    public Map<Long, Long> getAllTroops() {
        return RoyalMapNodeTroopManager.getAllTroops(id, this.warId, this.battleField);
    }

    public int x() {
        return idToX(id);
    }

    public int y() {
        return idToY(id);
    }

    public static double distance(RoyalMapNode from, RoyalMapNode to) {
        return getSegment(from, to).distance();
    }

    public static double distance(long fromNodeId, long toNodeId) {
        int fromx = idToX(fromNodeId);
        int fromy = idToY(fromNodeId);
        int tox = idToX(toNodeId);
        int toy = idToY(toNodeId);
        return Segment.distance(fromx, fromy, tox, toy);
    }

    public static Segment getSegment(RoyalMapNode from, RoyalMapNode to) {
        double fromX = from.x() + from.getWidth() / 2.0;
        double fromY = from.y() + from.getHeight() / 2.0;
        double toX = to.x() + to.getWidth() / 2.0;
        double toY = to.y() + to.getHeight() / 2.0;
        return new Segment(fromX, fromY, toX, toY);
    }

    public static int idToY(long id) {
        return (int) (id / WorldRoyalMapManager.instance.getMapWidth());
    }

    public static int idToX(long id) {
        return (int) (id % WorldRoyalMapManager.instance.getMapWidth());
    }

    public static int idToZoneIndex(long id) {
        return xyToZoneIndex(idToX(id), idToY(id));
    }

    public static int xyToZoneIndex(int x, int y) {
        int zoneX = x / RoyalMapZone.width;
        int zoneY = y / RoyalMapZone.height;
        return zoneY * WorldRoyalMapManager.instance.getZoneWidth() + zoneX;
    }

    public static long toId(int x, int y) {
        return y * WorldRoyalMapManager.instance.getMapWidth() + x;
    }

    @Override
    protected WorldRoyalEntity copyTo() {
        RoyalMapNode obj = new RoyalMapNode(id, this.warId, this.battleField, this.gid);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldRoyalEntity entity) {
        RoyalMapNode node = (RoyalMapNode) entity;
        copy(this, node);
    }

    protected void copy(RoyalMapNode a, RoyalMapNode b) {
        a.inBattle = b.inBattle;
        a.gid = b.gid;
        a.id = b.id;
        a.battleIndex = b.battleIndex;
        a.warId = b.warId;
        a.battleField = b.battleField;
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
        return RoyalMapNodeManager.getInstance(this.warId, this.battleField).getMapNodeLock(id);
    }

    @Override
    protected void rollback() {
        super.rollback();
    }

    public long getBattleId() {
        return (warId * 10 + battleField) * 100000000l + id * 1000 + battleIndex;
    }

    public static long getMapNodeByBattleId(long battleId) {
        return (battleId - battleId / 100000000l * 100000000l) / 1000;
    }

    public static long getWarIdByBattleId(long battleId) {
        return battleId / 100000000l / 10;
    }

    public static int getBattleFieldByBattleId(long battleId) {
        return (int) ((battleId / 100000000l) % 10);
    }

    public long getViewId() {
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
        int x = RoyalMapNode.idToX(id);
        int y = RoyalMapNode.idToY(id);
        int left = Math.max(0, x - getViewWidth());
        int top = Math.max(0, y - getViewHeight());
        int right = Math.min(WorldRoyalMapManager.instance.getMapWidth(), x + getViewWidth() + getWidth());
        int bottom = Math.min(WorldRoyalMapManager.instance.getMapHeight(), y + getViewHeight() + getHeight());
        return new Rect(left, top, right, bottom);
    }

    public Rect getRect() {
        return getRect(id);
    }

    public Rect getRect(long id) {
        int x = RoyalMapNode.idToX(id);
        int y = RoyalMapNode.idToY(id);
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
            WorldRoyalLoader.trySetUnoverlapId(this);
        }
        if (!WorldRoyalMapManager.instance.isClearRect(getRect(), ignoreBlock, this.warId, this.battleField, null)) {
        	if (id == -1) {
                StackTraceElement[] traceElements = new RuntimeException().getStackTrace();
                int threadStep = 6;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < threadStep && i < traceElements.length; ++i) {
                    sb.append(traceElements[i].toString());
                    sb.append(" ");
                }
                LoggerService.debug("mapNode create error gid:{},contextName {}, thread {}, when {}",gid,RequestContext.getCurrentContextName(), Thread.currentThread().getId(),
                        sb.toString());
            }
            throw RPCExceptions.error(RPCErrorType.ErrorMapNodeOverlap, "mapnode area is not clear %d, %d %s, %s ", warId, battleField, idToX(id), idToY(id));
        }

        super.create();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    public void testCreate() {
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
        LoggerService.debug("RoyaleCityNode delete userId {} warId {} nodeId {} x {} y {} gid {}", getUserId(), warId, id, x(), y(), gid);
//        RoyalAllianceBattleManager.getInstance(this.warId).updateAllianceBattleOnMapNodeDelete(this);
        Map<Long, Long> troops = new LinkedHashMap<Long, Long>(getDefendTroops());
        troops.putAll(getWaitingAttackTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(entry.getKey());
            if (troopInfo != null) {
                RoyalTroopService.instance.withdraw(troopInfo);
            }
        }

        troops = new LinkedHashMap<Long, Long>(getMarchingTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            RoyalMapNodeTroopManager.removeMarchingTroop(id, this.warId, this.battleField, entry.getKey());
        }
        troops = new LinkedHashMap<Long, Long>(getRallyingTroops());
        for (Entry<Long, Long> entry : troops.entrySet()) {
            RoyalMapNodeTroopManager.removeRallyingTroop(id, this.warId, this.battleField, entry.getKey());
        }
        RoyalMapNodeTroopManager.removeAllTroops(id, this.warId, this.battleField);
        super.delete();
        if (!Bootstrap.isStarted()) {
            commit();
        }
    }

    @Override
    public String getEntityName() {
        return RoyalMapNode.class.getSimpleName() + "_" + this.warId + "_" + battleField + "_" + id;
    }

    public boolean hasProtect() {
        return false;
    }

    public boolean hasFog() {
        return false;
    }

    public void removeProtect() {

    }

    public RoyalBattle createBattle() {
        battleIndex++;
        RoyalBattle battle = new RoyalBattle(this.getBattleId(), this.warId, this.battleField);
        battle.setNodeId(id);
        return battle;
    }

    public int getLevel() {
        return 0;
    }

}
