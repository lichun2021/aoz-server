package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.GameEnums.MapBlockType;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.schedule.RoyalSyncCityNodeEvent;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalCityNodeService;
import com.camelgames.royalwarserver.service.RoyalOptimizeManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class RoyalMapNodeManager extends WorldRoyalEntityProcessor<RoyalMapNode> {
    private ConcurrentHashMap<Long, ReentrantLock> mapNodeLocks = new ConcurrentHashMap<Long, ReentrantLock>();
    private ConcurrentHashMap<Long, RoyalMapNode> mapNodes = new ConcurrentHashMap<Long, RoyalMapNode>();

    RoyalMapZone[] zones;
    HashSet<Integer> blockMap = new HashSet<Integer>();

    private long warId;
    private int battleField;

    public RoyalMapNodeManager(long warId, int battleField) {
        this.warId = warId;
        this.battleField = battleField;
    }

    public void load() {
        buildZones();
        loadBlockNodes();
        WorldRoyalMapRegionManager.getInstance(warId, battleField).loadRegions();
        WorldRoyalMapManager.instance.init();
    }

    private void buildZones() {
        zones = new RoyalMapZone[WorldRoyalMapManager.instance.getZoneWidth() * WorldRoyalMapManager.instance.getZoneHeight()];
        for (int i = 0; i < zones.length; i++) {
            zones[i] = new RoyalMapZone(i);
        }
    }

    public RoyalMapZone getMapZone(long nodeId) {
        int index = RoyalMapNode.idToZoneIndex(nodeId);
        if (index < zones.length) {
            RoyalMapZone zone = zones[index];
            return zone;
        } else {
            return null;
        }
    }

    ReentrantLock getMapNodeLock(long nodeId) {
        RoyalMapZone mapZone = getMapZone(nodeId);
        synchronized (mapZone) {
            ReentrantLock lock = mapNodeLocks.get(nodeId);
            if (lock == null) {
                lock = new ReentrantLock(true);
                mapNodeLocks.put(nodeId, lock);
            }
            return lock;
        }
    }

    public boolean isLocked(long nodeId) {
        ReentrantLock lock = mapNodeLocks.get(nodeId);
        return lock != null && !lock.isLocked();
    }

    void addBlockNode(Rect rect) {
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldRoyalMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldRoyalMapManager.instance.getMapHeight() - 1);
                int id = (int) RoyalMapNode.toId(x1, y1);
                if (!blockMap.contains(id)) {
                    blockMap.add(id);
                }
            }
        }
    }

    void loadBlockNodes() {
        byte[][] mapData = ConfigManager.getInstance().getRoyalBigMapParamsConf().getMapData();
        for (int y = 0; y < mapData.length; ++y) {
            for (int x = 0; x < mapData[y].length; ++x) {
                if (mapData[y][x] != MapBlockType.eDeco.id() && mapData[y][x] != MapBlockType.eEmpty.id()) {
                    Rect rect = new Rect(x, y, x + 1, y + 1);
                    addBlockNode(rect);
                }
            }
        }
//        BigMapConf conf = ConfigManager.getInstance().getRoyalBigMapParamsConf().getSourceConf();
//        int count = conf.getObstacles().size() / 4;
//        for (int i = 0; i < count; i++) {
//            int obstacleX = conf.getObstacles().get(i * 4);
//            int obstacleY = conf.getObstacles().get(i * 4 + 1);
//            int type = conf.getObstacles().get(i * 4 + 2);
//            int level = conf.getObstacles().get(i * 4 + 3);
//            MapBuildingConf buildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(BigMapParamsConf.typeToGid.get(type), level);
//            if (buildingConf != null) {
//                Rect rect = new Rect(obstacleX, obstacleY, obstacleX +
//                        buildingConf.getWidth(), obstacleY + buildingConf.getHeight());
//                addBlockNode(rect);
//            }
//        }
//        count = conf.getInvalidGrids().size() / 2;
//        for (int i = 0; i < count; i++) {
//            int x = conf.getInvalidGrids().get(i * 2);
//            int y = conf.getInvalidGrids().get(i * 2 + 1);
//            Rect rect = new Rect(x, y, x + 1, y + 1);
//            addBlockNode(rect);
//        }
    }

    boolean isBlocked(long id) {
        return blockMap.contains((int) id);
    }

    public boolean isBlocked(Rect rect) {
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldRoyalMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldRoyalMapManager.instance.getMapHeight() - 1);
                if (isBlocked(RoyalMapNode.toId(x1, y1))) {
                    return true;
                }
            }
        }
        return false;
    }

    RoyalMapNode getMapNode(long id, boolean readOnly) {
        RoyalMapNode mapNode = WorldRoyalEntityManager.instance.getEntity(RoyalMapNode.class, id, this.warId, this.battleField);
        if (mapNode == null) {
            if (isBlocked(id)) {
                mapNode = new RoyalMapNode(id, warId, battleField, RoyalMapNode.BLOCK_MAPNODE_GID);
            } else {
                mapNode = new RoyalMapNode(id, warId, battleField, RoyalMapNode.EMPTY_MAPNODE_GID);
            }
            mapNode.create();
            return mapNode;
        } else {
            return mapNode.begin(readOnly);
        }
    }

    public RoyalMapNode getMapNodeRead(long id) {
        return getMapNode(id, true);
    }

    public boolean isCityNode(long userId, long nodeId) {
        RoyalMapNode mapNode = this.get(nodeId);
        if (mapNode == null) {
            mapNode = this.getMapNodeRead(nodeId);
        }
        return mapNode != null && mapNode.isCity() && mapNode.getUserId() == userId;
    }

    public RoyalMapNode getMapNodeWrite(long id) {
        return getMapNode(id, false);
    }

    public void lockNode(long nodeId) {
        getMapNodeWrite(nodeId);
    }

    public void lockNodes(Long... nodeIds) {
        Arrays.sort(nodeIds);
        for (long id : nodeIds) {
            lockNode(id);
        }
    }

    public RoyalMapNode createMapBuildingNode(long nodeId, long warId, int battleField, int gid) {
        RoyalMapNode mapNode = new RoyalMapNode(nodeId, warId, battleField, gid);
        mapNode.create();
        return mapNode;
    }

    public RoyalMapNode createCityNode(long nodeId, long warId, int battleField, long userId, int level, int maxHp, int curHp, boolean relocate) {
        RoyalCityNode mapNode = new RoyalCityNode(nodeId, warId, battleField, userId, level, maxHp, curHp);
        if (relocate) {
            WorldRoyalLoader.trySetUnoverlapId(mapNode);
            mapNode.create();
            if (mapNode.getId() != nodeId) {
                RoyalWarNodeCity army = RoyalCityNodeService.instance.getCity(userId);
                army.setNodeId(mapNode.getId());
                RoyalCityNodeService.instance.updateCity(army);
            }
        } else {
            mapNode.create();
        }
        
        return mapNode;
    }

    public RoyalActNode createNpcActNode(long nodeId, long warId, int battleField, int gid, int level, long infoId, double hp, int expireTime, RoyalWarStatus status) {
        RoyalActNode node = new RoyalActNode(nodeId, warId, battleField, gid, level, infoId, hp, expireTime, status);
        node.create();
        return node;
    }

    public RoyalMapZone[] getZones() {
        return zones;
    }

    public ConcurrentHashMap<Long, RoyalMapNode> getMapNodes() {
        return mapNodes;
    }

    private void addMapZoneNode(RoyalMapNode node) {
        int x = RoyalMapNode.idToX(node.getId());
        int y = RoyalMapNode.idToY(node.getId());

        int startX = Math.max(0, x - node.getViewWidth());
        int endX = Math.min(WorldRoyalMapManager.instance.getMapWidth(), x + node.getWidth() + node.getViewWidth());
        int startY = Math.max(0, y - node.getViewHeight());
        int endY = Math.min(WorldRoyalMapManager.instance.getMapHeight(), y + node.getHeight() + node.getViewHeight());
        for (int i = startX; i < endX; i++) {
            for (int j = startY; j < endY; j++) {
                int index = RoyalMapNode.xyToZoneIndex(i, j);
                RoyalMapZone mapZone = zones[index];
                mapZone.addNode(node.getId());
            }
        }
    }

    public void removeMapZoneNode(RoyalMapNode node) {
        int x = RoyalMapNode.idToX(node.getId());
        int y = RoyalMapNode.idToY(node.getId());

        int startX = Math.max(0, x - node.getViewWidth());
        int endX = Math.min(WorldRoyalMapManager.instance.getMapWidth(), x + node.getWidth() + node.getViewWidth());
        int startY = Math.max(0, y - node.getViewHeight());
        int endY = Math.min(WorldRoyalMapManager.instance.getMapHeight(), y + node.getHeight() + node.getViewHeight());
        for (int i = startX; i < endX; i++) {
            for (int j = startY; j < endY; j++) {
                int index = RoyalMapNode.xyToZoneIndex(i, j);
                RoyalMapZone mapZone = zones[index];
                mapZone.removeNode(node.getId());
                if (node.isCity() && node.isDeleted()) {
                    mapZone.removeWatcher(node.getUserId());
                }
            }
        }
    }

    @Override
    protected void add(RoyalMapNode node) {
        if (!node.isEmpty() && !node.isBlock()) {
            int x = RoyalMapNode.idToX(node.getId());
            int y = RoyalMapNode.idToY(node.getId());

            for (int i = 0; i < node.getWidth(); i++) {
                for (int j = 0; j < node.getHeight(); j++) {
                    mapNodes.put(RoyalMapNode.toId(x + i, y + j), node);
                }
            }
            addMapZoneNode(node);
            node.onAdd();
        } else {
            removeMapZoneNode(node);
            node.onDelete();
            RequestContext.removeCacheWorldEntity(node);
        }
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            sendMapNodeMessage(node);
        }
    }

    @Override
    protected void update(RoyalMapNode node) {
        node.getSource().copyFrom(node);
        removeMapZoneNode(node);
        addMapZoneNode(node);
        node.onUpdate();
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            sendMapNodeMessage(node);
        }
    }

    public void sendMapNodeMessage(RoyalMapNode node) {
        List<Long> watcherIds = WorldRoyalMapManager.instance.findWatchersWithNode(node);
        RoyalOptimizeManager.sendSyncMapDataMapNodeMessage(watcherIds, node, true);
    }

    @Override
    protected void delete(RoyalMapNode node) {
        int x = RoyalMapNode.idToX(node.getId());
        int y = RoyalMapNode.idToY(node.getId());

        for (int i = 0; i < node.getWidth(); i++) {
            for (int j = 0; j < node.getHeight(); j++) {
                long nodeId = RoyalMapNode.toId(x + i, y + j);
                RoyalMapNode node2 = mapNodes.get(nodeId);
                if (node2 == node || node2 == node.getSource()) {
                    mapNodes.remove(nodeId);
                }
            }
        }
        removeMapZoneNode(node);
        node.onDelete();
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            List<Long> watcherIds = WorldRoyalMapManager.instance.findWatchersWithNode(node);
            RoyalOptimizeManager.sendSyncMapDataMapNodeMessage(watcherIds, node, false);
        }
    }

    public void syncCityNodeView(long warId, int battleField, long userId) {
        if (Bootstrap.isStarted()) {
            RoyalSyncCityNodeEvent.submitEvent(warId, battleField, userId);
        }
    }

    @Override
    protected RoyalMapNode get(long id) {
        return mapNodes.get(id);
    }

    public long getNodeAllianceId(RoyalMapNode node) {
        long userId = node.getUserId();
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER) {
            return AllianceInfo.NO_ALLIANCE;
        } else {
            WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
            return user.getAllianceId();
        }
    }

    public boolean isReinfored(RoyalMapNode node) {
        for (long troopUserId : node.getDefendTroops().values()) {
            if (troopUserId != node.getUserId()) {
                return true;
            }
        }
        return false;
    }

    public void lockUser(long userId) {
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        this.lockNode(RoyalCityNodeService.instance.getCityNode(user.getId()));
    }

    public void lockAllRelatedNodes(long nodeId) {
        RoyalMapNode mapNode = this.getMapNodeRead(nodeId);
        List<Long> nodes = new ArrayList<Long>();
        nodes.add(nodeId);
        for (long userId : mapNode.getDefendTroops().values()) {
            if (WorldRoyalUserManager.getInstance().hasUser(userId)) {
                WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
                nodes.add(RoyalCityNodeService.instance.getCityNode(user.getId()));
            }
        }
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            RoyalMarchingTroop troop = RoyalMarchingTroopManager.getInstance(this.warId, this.battleField).getTroopRead(troopId);
            if (troop != null) {
                if (!nodes.contains(troop.getFrom())) {
                    nodes.add(troop.getFrom());
                }
                if (!nodes.contains(troop.getTo())) {
                    nodes.add(troop.getTo());
                }
            }
        }
        this.lockNodes(nodes.toArray(new Long[0]));
    }

    public static RoyalMapNodeManager getInstance(long warId, int battleField) {
        return WorldRoyalEntityManager.instance.getProcessor(RoyalMapNode.class, warId, battleField);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

    @Override
    protected int getBattleField() {
        return this.battleField;
    }

    public void clearCity() {
        LoggerService.debug("RoyalMapNodeManager clearCity warId {} battleField {}", warId, battleField);
        int delete = 0;
        for (Entry<Long, RoyalMapNode> entry : mapNodes.entrySet()) {
            RoyalMapNode node = entry.getValue();
            if (node.isCity()) {
                RoyalCityNodeService.instance.deleteCity((RoyalCityNode) node);
                delete++;
                LoggerService.debug("RoyalMapNodeManager clearUserCity warId {} battleField {},user:{},node:{}",warId, battleField,node.getUserId(),node.getId());
            }
        }
        LoggerService.debug("RoyalMapNodeManager clearCity warId {} battleField {} delete {}", warId, battleField, delete/4);
    }
}
