package com.camelgames.expeditionwarserver.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.BigMapConf;
import com.camelgames.doomsdayserver.configs.BigMapParamsConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.service.ExpeditionBuffService;
import com.camelgames.expeditionwarserver.service.ExpeditionCityNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionOptimizeManager;
import com.camelgames.expeditionwarserver.service.LoggerService;

public class ExpeditionMapNodeManager extends WorldExpeditionEntityProcessor<ExpeditionMapNode> {

    private ConcurrentHashMap<Long, ReentrantLock> mapNodeLocks = new ConcurrentHashMap<Long, ReentrantLock>();
    private ConcurrentHashMap<Long, ExpeditionMapNode> mapNodes = new ConcurrentHashMap<Long, ExpeditionMapNode>();

    ExpeditionMapZone[] zones;
    HashSet<Integer> blockMap = new HashSet<Integer>();

    private long warId;

    public ExpeditionMapNodeManager(long warId) {
        this.warId = warId;
    }

    public void load() {
        buildZones();
        loadBlockNodes();
        WorldExpeditionMapRegionManager.getInstance(warId).loadRegions();
    }

    private void buildZones() {
        zones = new ExpeditionMapZone[WorldExpeditionMapManager.instance.getZoneWidth() * WorldExpeditionMapManager.instance.getZoneHeight()];
        for (int i = 0; i < zones.length; i++) {
            zones[i] = new ExpeditionMapZone(i);
        }
    }

    public ExpeditionMapZone getMapZone(long nodeId) {
        int index = ExpeditionMapNode.idToZoneIndex(nodeId);
        if (index < zones.length) {
            ExpeditionMapZone zone = zones[index];
            return zone;
        } else {
            return null;
        }
    }

    ReentrantLock getMapNodeLock(long nodeId) {
        ExpeditionMapZone mapZone = getMapZone(nodeId);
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
                int x1 = Math.min(x, WorldExpeditionMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldExpeditionMapManager.instance.getMapHeight() - 1);
                int id = (int) ExpeditionMapNode.toId(x1, y1);
                if (!blockMap.contains(id)) {
                    blockMap.add(id);
                }
            }
        }
    }

    void loadBlockNodes() {
        BigMapConf conf = ConfigManager.getInstance().getExpeditionBigMapParamsConf().getSourceConf();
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
//        count = conf.getInvalidGrids().size() / 2;
//        for (int i = 0; i < count; i++) {
//            int x = conf.getInvalidGrids().get(i * 2);
//            int y = conf.getInvalidGrids().get(i * 2 + 1);
//            Rect rect = new Rect(x, y, x + 1, y + 1);
//            addBlockNode(rect);
//        }
    }

    boolean isBlocked(long id) {
//        return blockMap.contains((int) id);
    	return false;
    }

    public boolean isBlocked(Rect rect) {
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldExpeditionMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldExpeditionMapManager.instance.getMapHeight() - 1);
                if (isBlocked(ExpeditionMapNode.toId(x1, y1))) {
                    return true;
                }
            }
        }
        return false;
    }

    ExpeditionMapNode getMapNode(long id, boolean readOnly) {
        ExpeditionMapNode mapNode = WorldExpeditionEntityManager.instance.getEntity(ExpeditionMapNode.class, id, this.warId);
        if (mapNode == null) {
            if (isBlocked(id)) {
                mapNode = new ExpeditionMapNode(id, warId, ExpeditionMapNode.BLOCK_MAPNODE_GID);
            } else {
                mapNode = new ExpeditionMapNode(id, warId, ExpeditionMapNode.EMPTY_MAPNODE_GID);
            }
            mapNode.create();
            return mapNode;
        } else {
            return mapNode.begin(readOnly);
        }
    }

    public ExpeditionMapNode getMapNodeRead(long id) {
        return getMapNode(id, true);
    }

    public boolean isCityNode(long userId, long nodeId) {
        ExpeditionMapNode mapNode = this.get(nodeId);
        if (mapNode == null) {
            mapNode = this.getMapNodeRead(nodeId);
        }
        return mapNode != null && mapNode.isCity() && mapNode.getUserId() == userId;
    }

    public ExpeditionMapNode getMapNodeWrite(long id) {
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

    public ExpeditionMapNode createCityNode(long nodeId, long warId, long userId, int level, int maxHp, int curHp, long fog, long shield, boolean relocate) {
        ExpeditionCityNode mapNode = new ExpeditionCityNode(nodeId, warId, userId, level, maxHp, curHp, fog, shield);
        if (relocate) {
            WorldExpeditionLoader.trySetUnoverlapId(mapNode);
            mapNode.create();
            if (mapNode.getId() != nodeId) {
                ExpeditionWarNodeCity army = ExpeditionCityNodeService.instance.getCity(userId);
                army.setNodeId(mapNode.getId());
                ExpeditionCityNodeService.instance.updateCity(army);
                LoggerService.debug("relocate city node {}, from {} to {}", userId, nodeId, mapNode.getId());
            }
        } else {
            mapNode.create();
        }
        return mapNode;
    }

    public ExpeditionMapNode testCreateCityNode(long nodeId, long warId, long userId, int level, int maxHp, int curHp, long fog, long shield, boolean relocate) {
        ExpeditionCityNode mapNode = new ExpeditionCityNode(nodeId, warId, userId, level, maxHp, curHp, fog, shield);
        if (relocate) {
            WorldExpeditionLoader.trySetUnoverlapId(mapNode);
            mapNode.testCreate();
            if (mapNode.getId() != nodeId) {
                ExpeditionWarNodeCity army = ExpeditionCityNodeService.instance.getCity(userId);
                army.setNodeId(mapNode.getId());
                ExpeditionCityNodeService.instance.updateCity(army);
                LoggerService.debug("relocate city node {}, from {} to {}", userId, nodeId, mapNode.getId());
            }
        } else {
            mapNode.testCreate();
        }
        return mapNode;
    }

    public ExpeditionBaseNode createBaseTowerNode(long nodeId, long warId, int gid, int level, long infoId, int buff1, int buff2, int buff3) {
        ExpeditionBaseNode node = new ExpeditionBaseNode(nodeId, warId, gid, level, infoId, buff1, buff2, buff3);
        node.create();
        return node;
    }

    public ExpeditionMineNode createMineNode(long nodeId, long warId, int gid, int level, long infoId, long createTime,long expireTime) {
        ExpeditionMineNode node = new ExpeditionMineNode(nodeId, warId, gid, level, infoId, createTime, expireTime);
        node.create();
        return node;
    }

    public ExpeditionMapZone[] getZones() {
        return zones;
    }

    public ConcurrentHashMap<Long, ExpeditionMapNode> getMapNodes() {
        return mapNodes;
    }

    private void addMapZoneNode(ExpeditionMapNode node) {
        int x = ExpeditionMapNode.idToX(node.getId());
        int y = ExpeditionMapNode.idToY(node.getId());

        int startX = Math.max(0, x - node.getViewWidth());
        int endX = Math.min(WorldExpeditionMapManager.instance.getMapWidth(), x + node.getWidth() + node.getViewWidth());
        int startY = Math.max(0, y - node.getViewHeight());
        int endY = Math.min(WorldExpeditionMapManager.instance.getMapHeight(), y + node.getHeight() + node.getViewHeight());
        for (int i = startX; i < endX; i++) {
            for (int j = startY; j < endY; j++) {
                int index = ExpeditionMapNode.xyToZoneIndex(i, j);
                ExpeditionMapZone mapZone = zones[index];
                mapZone.addNode(node.getId());
            }
        }
    }

    public void removeMapZoneNode(ExpeditionMapNode node) {
        int x = ExpeditionMapNode.idToX(node.getId());
        int y = ExpeditionMapNode.idToY(node.getId());

        int startX = Math.max(0, x - node.getViewWidth());
        int endX = Math.min(WorldExpeditionMapManager.instance.getMapWidth(), x + node.getWidth() + node.getViewWidth());
        int startY = Math.max(0, y - node.getViewHeight());
        int endY = Math.min(WorldExpeditionMapManager.instance.getMapHeight(), y + node.getHeight() + node.getViewHeight());
        for (int i = startX; i < endX; i++) {
            for (int j = startY; j < endY; j++) {
                int index = ExpeditionMapNode.xyToZoneIndex(i, j);
                ExpeditionMapZone mapZone = zones[index];
                mapZone.removeNode(node.getId());
                if (node.isCity() && node.isDeleted()) {
                    mapZone.removeWatcher(node.getUserId());
                }
            }
        }
    }

    @Override
    protected void add(ExpeditionMapNode node) {
        if (!node.isEmpty() && !node.isBlock()) {
            int x = ExpeditionMapNode.idToX(node.getId());
            int y = ExpeditionMapNode.idToY(node.getId());

            for (int i = 0; i < node.getWidth(); i++) {
                for (int j = 0; j < node.getHeight(); j++) {
                    mapNodes.put(ExpeditionMapNode.toId(x + i, y + j), node);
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
    protected void update(ExpeditionMapNode node) {
        node.getSource().copyFrom(node);
        removeMapZoneNode(node);
        addMapZoneNode(node);
        node.onUpdate();
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            sendMapNodeMessage(node);
        }
    }

    public void sendMapNodeMessage(ExpeditionMapNode node) {
        List<Long> watcherIds = WorldExpeditionMapManager.instance.findWatchersWithNode(node);
        ExpeditionOptimizeManager.sendSyncMapDataMapNodeMessage(watcherIds, node, true);
    }

    @Override
    protected void delete(ExpeditionMapNode node) {
        int x = ExpeditionMapNode.idToX(node.getId());
        int y = ExpeditionMapNode.idToY(node.getId());

        for (int i = 0; i < node.getWidth(); i++) {
            for (int j = 0; j < node.getHeight(); j++) {
                long nodeId = ExpeditionMapNode.toId(x + i, y + j);
                ExpeditionMapNode node2 = mapNodes.get(nodeId);
                if (node2 == node || node2 == node.getSource()) {
                    mapNodes.remove(nodeId);
                }
            }
        }
        removeMapZoneNode(node);
        node.onDelete();
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            List<Long> watcherIds = WorldExpeditionMapManager.instance.findWatchersWithNode(node);
            ExpeditionOptimizeManager.sendSyncMapDataMapNodeMessage(watcherIds, node, false);
        }
    }

    public void syncCityNodeView(long userId) {
        // TODO
        if (Bootstrap.isStarted()) {
            ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(userId);
            if (city != null && isCityNode(userId, city.getNodeId())) {
                ExpeditionCityNode cityNode = (ExpeditionCityNode) this.getMapNodeWrite(city.getNodeId());
                cityNode.setFog(ExpeditionBuffService.instance.getFog(city.getWarId(), city.getUserId()));
                cityNode.setProtect(ExpeditionBuffService.instance.getShield(city.getWarId(), city.getUserId()));
                cityNode.needSync();
                cityNode.update();
            }
        }
    }

    @Override
    protected ExpeditionMapNode get(long id) {
        return mapNodes.get(id);
    }

    public long getNodeAllianceId(ExpeditionMapNode node) {
        long userId = node.getUserId();
        if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER) {
            return AllianceInfo.NO_ALLIANCE;
        } else {
            WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
            return user.getAllianceId();
        }
    }

    public boolean isReinfored(ExpeditionMapNode node) {
        for (long troopUserId : node.getDefendTroops().values()) {
            if (troopUserId != node.getUserId()) {
                return true;
            }
        }
        return false;
    }

    public void lockUser(long userId) {
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        this.lockNode(ExpeditionCityNodeService.instance.getCityNode(user.getId()));
    }

    public void lockAllRelatedNodes(long nodeId) {
        ExpeditionMapNode mapNode = this.getMapNodeRead(nodeId);
        List<Long> nodes = new ArrayList<Long>();
        nodes.add(nodeId);
        for (long userId : mapNode.getDefendTroops().values()) {
            if (WorldExpeditionUserManager.getInstance().hasUser(userId)) {
                WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
                nodes.add(ExpeditionCityNodeService.instance.getCityNode(user.getId()));
            }
        }
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            ExpeditionMarchingTroop troop = ExpeditionMarchingTroopManager.getInstance(this.warId).getTroopRead(troopId);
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

    public static ExpeditionMapNodeManager getInstance(long warId) {
        return WorldExpeditionEntityManager.instance.getProcessor(ExpeditionMapNode.class, warId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

}
