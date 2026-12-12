package com.camelgames.legendwarserver.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.legendwarserver.Bootstrap;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.service.LegendBuffService;
import com.camelgames.legendwarserver.service.LegendCityNodeService;
import com.camelgames.legendwarserver.service.LegendOptimizeManager;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.BigMapConf;
import com.camelgames.doomsdayserver.configs.BigMapParamsConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;

public class LegendMapNodeManager extends WorldLegendEntityProcessor<LegendMapNode> {

    private ConcurrentHashMap<Long, ReentrantLock> mapNodeLocks = new ConcurrentHashMap<Long, ReentrantLock>();
    private ConcurrentHashMap<Long, LegendMapNode> mapNodes = new ConcurrentHashMap<Long, LegendMapNode>();

    LegendMapZone[] zones;
    HashSet<Integer> blockMap = new HashSet<Integer>();

    private long warId;

    public LegendMapNodeManager(long warId) {
        this.warId = warId;
    }

    public void load() {
        buildZones();
        loadBlockNodes();
        WorldLegendMapRegionManager.getInstance(warId).loadRegions();
    }

    private void buildZones() {
        zones = new LegendMapZone[WorldLegendMapManager.instance.getZoneWidth() * WorldLegendMapManager.instance.getZoneHeight()];
        for (int i = 0; i < zones.length; i++) {
            zones[i] = new LegendMapZone(i);
        }
    }

    public LegendMapZone getMapZone(long nodeId) {
        int index = LegendMapNode.idToZoneIndex(nodeId);
        if (index < zones.length) {
            LegendMapZone zone = zones[index];
            return zone;
        } else {
            return null;
        }
    }

    ReentrantLock getMapNodeLock(long nodeId) {
        LegendMapZone mapZone = getMapZone(nodeId);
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
                int x1 = Math.min(x, WorldLegendMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldLegendMapManager.instance.getMapHeight() - 1);
                int id = (int) LegendMapNode.toId(x1, y1);
                if (!blockMap.contains(id)) {
                    blockMap.add(id);
                }
            }
        }
    }

    void loadBlockNodes() {
        BigMapConf conf = ConfigManager.getInstance().getLegendBigMapParamsConf().getSourceConf();
        int count = conf.getObstacles().size() / 4;
        for (int i = 0; i < count; i++) {
            int obstacleX = conf.getObstacles().get(i * 4);
            int obstacleY = conf.getObstacles().get(i * 4 + 1);
            int type = conf.getObstacles().get(i * 4 + 2);
            int level = conf.getObstacles().get(i * 4 + 3);
            MapBuildingConf buildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(BigMapParamsConf.typeToGid.get(type), level);
            if (buildingConf != null) {
                Rect rect = new Rect(obstacleX, obstacleY, obstacleX + buildingConf.getWidth(), obstacleY + buildingConf.getHeight());
                addBlockNode(rect);
            }
        }
        count = conf.getInvalidGrids().size() / 2;
        for (int i = 0; i < count; i++) {
            int x = conf.getInvalidGrids().get(i * 2);
            int y = conf.getInvalidGrids().get(i * 2 + 1);
            Rect rect = new Rect(x, y, x + 1, y + 1);
            addBlockNode(rect);
        }
    }

    boolean isBlocked(long id) {
//        return blockMap.contains((int) id);
    	return false;
    }

    public boolean isBlocked(Rect rect) {
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldLegendMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldLegendMapManager.instance.getMapHeight() - 1);
                if (isBlocked(LegendMapNode.toId(x1, y1))) {
                    return true;
                }
            }
        }
        return false;
    }

    LegendMapNode getMapNode(long id, boolean readOnly) {
        LegendMapNode mapNode = WorldLegendEntityManager.instance.getEntity(LegendMapNode.class, id, this.warId);
        if (mapNode == null) {
            if (isBlocked(id)) {
                mapNode = new LegendMapNode(id, warId, LegendMapNode.BLOCK_MAPNODE_GID);
            } else {
                mapNode = new LegendMapNode(id, warId, LegendMapNode.EMPTY_MAPNODE_GID);
            }
            mapNode.create();
            return mapNode;
        } else {
            return mapNode.begin(readOnly);
        }
    }

    public LegendMapNode getMapNodeRead(long id) {
        return getMapNode(id, true);
    }

    public boolean isCityNode(long userId, long nodeId) {
        LegendMapNode mapNode = this.get(nodeId);
        if (mapNode == null) {
            mapNode = this.getMapNodeRead(nodeId);
        }
        return mapNode != null && mapNode.isCity() && mapNode.getUserId() == userId;
    }

    public LegendMapNode getMapNodeWrite(long id) {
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

    public LegendMapNode createCityNode(long nodeId, long warId, long userId, int level, int maxHp, int curHp, long fog, long shield, boolean relocate) {
        LegendCityNode mapNode = new LegendCityNode(nodeId, warId, userId, level, maxHp, curHp, fog, shield);
        if (relocate) {
            WorldLegendLoader.trySetUnoverlapId(mapNode);
            mapNode.create();
            if (mapNode.getId() != nodeId) {
                LegendWarNodeCity army = LegendCityNodeService.instance.getCity(userId);
                army.setNodeId(mapNode.getId());
                LegendCityNodeService.instance.updateCity(army);
                LoggerService.debug("relocate city node {}, from {} to {}", userId, nodeId, mapNode.getId());
            }
        } else {
            mapNode.create();
        }
        return mapNode;
    }

    public LegendMapNode testCreateCityNode(long nodeId, long warId, long userId, int level, int maxHp, int curHp, long fog, long shield, boolean relocate) {
        LegendCityNode mapNode = new LegendCityNode(nodeId, warId, userId, level, maxHp, curHp, fog, shield);
        if (relocate) {
            WorldLegendLoader.trySetUnoverlapId(mapNode);
            mapNode.testCreate();
            if (mapNode.getId() != nodeId) {
                LegendWarNodeCity army = LegendCityNodeService.instance.getCity(userId);
                army.setNodeId(mapNode.getId());
                LegendCityNodeService.instance.updateCity(army);
                LoggerService.debug("relocate city node {}, from {} to {}", userId, nodeId, mapNode.getId());
            }
        } else {
            mapNode.testCreate();
        }
        return mapNode;
    }

    public LegendNpc9Node createNpc9Node(long nodeId, long warId, int gid, int level, long infoId, long shield) {
        LegendNpc9Node node = new LegendNpc9Node(nodeId, warId, gid, level, infoId, shield);
        node.create();
        return node;
    }

    public LegendNpc1Node createNpc1Node(long nodeId, long warId, int gid, int level, long infoId) {
        LegendNpc1Node node = new LegendNpc1Node(nodeId, warId, gid, level, infoId);
        node.create();
        return node;
    }

    public LegendActNode createNpcActNode(long nodeId, long warId, int gid, int level, long infoId, double hp) {
        LegendActNode node = new LegendActNode(nodeId, warId, gid, level, infoId, hp);
        node.create();
        return node;
    }

    public LegendMapZone[] getZones() {
        return zones;
    }

    public ConcurrentHashMap<Long, LegendMapNode> getMapNodes() {
        return mapNodes;
    }

    private void addMapZoneNode(LegendMapNode node) {
        int x = LegendMapNode.idToX(node.getId());
        int y = LegendMapNode.idToY(node.getId());

        int startX = Math.max(0, x - node.getViewWidth());
        int endX = Math.min(WorldLegendMapManager.instance.getMapWidth(), x + node.getWidth() + node.getViewWidth());
        int startY = Math.max(0, y - node.getViewHeight());
        int endY = Math.min(WorldLegendMapManager.instance.getMapHeight(), y + node.getHeight() + node.getViewHeight());
        for (int i = startX; i < endX; i++) {
            for (int j = startY; j < endY; j++) {
                int index = LegendMapNode.xyToZoneIndex(i, j);
                LegendMapZone mapZone = zones[index];
                mapZone.addNode(node.getId());
            }
        }
    }

    public void removeMapZoneNode(LegendMapNode node) {
        int x = LegendMapNode.idToX(node.getId());
        int y = LegendMapNode.idToY(node.getId());

        int startX = Math.max(0, x - node.getViewWidth());
        int endX = Math.min(WorldLegendMapManager.instance.getMapWidth(), x + node.getWidth() + node.getViewWidth());
        int startY = Math.max(0, y - node.getViewHeight());
        int endY = Math.min(WorldLegendMapManager.instance.getMapHeight(), y + node.getHeight() + node.getViewHeight());
        for (int i = startX; i < endX; i++) {
            for (int j = startY; j < endY; j++) {
                int index = LegendMapNode.xyToZoneIndex(i, j);
                LegendMapZone mapZone = zones[index];
                mapZone.removeNode(node.getId());
                if (node.isCity() && node.isDeleted()) {
                    mapZone.removeWatcher(node.getUserId());
                }
            }
        }
    }

    @Override
    protected void add(LegendMapNode node) {
        if (!node.isEmpty() && !node.isBlock()) {
            int x = LegendMapNode.idToX(node.getId());
            int y = LegendMapNode.idToY(node.getId());

            for (int i = 0; i < node.getWidth(); i++) {
                for (int j = 0; j < node.getHeight(); j++) {
                    mapNodes.put(LegendMapNode.toId(x + i, y + j), node);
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
    protected void update(LegendMapNode node) {
        node.getSource().copyFrom(node);
        removeMapZoneNode(node);
        addMapZoneNode(node);
        node.onUpdate();
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            sendMapNodeMessage(node);
        }
    }

    public void sendMapNodeMessage(LegendMapNode node) {
        List<Long> watcherIds = WorldLegendMapManager.instance.findWatchersWithNode(node);
        LegendOptimizeManager.sendSyncMapDataMapNodeMessage(watcherIds, node, true);
    }

    @Override
    public void delete(LegendMapNode node) {
        int x = LegendMapNode.idToX(node.getId());
        int y = LegendMapNode.idToY(node.getId());

        for (int i = 0; i < node.getWidth(); i++) {
            for (int j = 0; j < node.getHeight(); j++) {
                long nodeId = LegendMapNode.toId(x + i, y + j);
                LegendMapNode node2 = mapNodes.get(nodeId);
                if (node2 == node || node2 == node.getSource()) {
                    mapNodes.remove(nodeId);
                }
            }
        }
        removeMapZoneNode(node);
        node.onDelete();
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            List<Long> watcherIds = WorldLegendMapManager.instance.findWatchersWithNode(node);
            LegendOptimizeManager.sendSyncMapDataMapNodeMessage(watcherIds, node, false);
        }
    }

    public void syncCityNodeView(long userId) {
        // TODO
        if (Bootstrap.isStarted()) {
            LegendWarNodeCity city = LegendCityNodeService.instance.getCity(userId);
            if (city != null && isCityNode(userId, city.getNodeId())) {
                LegendCityNode cityNode = (LegendCityNode) this.getMapNodeWrite(city.getNodeId());
                cityNode.setFog(LegendBuffService.instance.getFog(city.getWarId(), city.getUserId()));
                cityNode.setProtect(LegendBuffService.instance.getShield(city.getWarId(), city.getUserId()));
                cityNode.needSync();
                cityNode.update();
            }
        }
    }

    @Override
    protected LegendMapNode get(long id) {
        return mapNodes.get(id);
    }

    public long getNodeAllianceId(LegendMapNode node) {
        long userId = node.getUserId();
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER) {
            return AllianceInfo.NO_ALLIANCE;
        } else {
            WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
            return user.getAllianceId();
        }
    }

    public boolean isReinfored(LegendMapNode node) {
        for (long troopUserId : node.getDefendTroops().values()) {
            if (troopUserId != node.getUserId()) {
                return true;
            }
        }
        return false;
    }

    public void lockUser(long userId) {
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        this.lockNode(LegendCityNodeService.instance.getCityNode(user.getId()));
    }

    public void lockAllRelatedNodes(long nodeId) {
        LegendMapNode mapNode = this.getMapNodeRead(nodeId);
        List<Long> nodes = new ArrayList<Long>();
        nodes.add(nodeId);
        for (long userId : mapNode.getDefendTroops().values()) {
            if (WorldLegendUserManager.getInstance().hasUser(userId)) {
                WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
                nodes.add(LegendCityNodeService.instance.getCityNode(user.getId()));
            }
        }
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            LegendMarchingTroop troop = LegendMarchingTroopManager.getInstance(this.warId).getTroopRead(troopId);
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

    public static LegendMapNodeManager getInstance(long warId) {
        return WorldLegendEntityManager.instance.getProcessor(LegendMapNode.class, warId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

}
