package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums.MapBlockType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapBuildingPos;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class MapNodeManager extends WorldEntityProcessor<MapNode> {
    ConcurrentHashMap<Long, ReentrantLock> mapNodeLocks = new ConcurrentHashMap<Long, ReentrantLock>();
    ConcurrentHashMap<Long, MapNode> mapNodes = new ConcurrentHashMap<Long, MapNode>();

    MapZone[] zones;
    HashSet<Integer> blockMap = new HashSet<Integer>();

    public void load() {
        buildZones();
        loadBlockNodes();
        WorldMapRegionManager.instance.loadRegions();
        WorldMapManager.instance.init();
    }

    private void buildZones() {
        zones = new MapZone[WorldMapManager.instance.getZoneWidth() * WorldMapManager.instance.getZoneHeight()];
        for (int i = 0; i < zones.length; i++) {
            zones[i] = new MapZone(i);
        }
    }

    public MapZone getMapZone(long nodeId) {
        int index = MapNode.idToZoneIndex(nodeId);
        if (index < zones.length) {
            MapZone zone = zones[index];
            return zone;
        } else {
            return null;
        }
    }

    ReentrantLock getMapNodeLock(long nodeId) {
        MapZone mapZone = getMapZone(nodeId);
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
                int x1 = Math.min(x, WorldMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldMapManager.instance.getMapHeight() - 1);
                int id = (int) MapNode.toId(x1, y1);
                if (!blockMap.contains(id)) {
                    blockMap.add(id);
                }
            }
        }
    }

    void loadBlockNodes() {
        byte[][] mapData = ConfigManager.getInstance().getBigMapParamsConf().getMapData();
        for (int y = 0; y < mapData.length; ++y) {
            for (int x = 0; x < mapData[y].length; ++x) {
                if (mapData[y][x] != MapBlockType.eDeco.id() && mapData[y][x] != MapBlockType.eEmpty.id()) {
                    Rect rect = new Rect(x, y, x + 1, y + 1);
                    addBlockNode(rect);
                }
            }
        }
        //        BigMapConf conf = ConfigManager.getInstance().getBigMapParamsConf().getSourceConf();
        //        int count = conf.getObstacles().size() / 4;
        //        for (int i = 0; i < count; i++) {
        //            int obstacleX = conf.getObstacles().get(i * 4);
        //            int obstacleY = conf.getObstacles().get(i * 4 + 1);
        //            int type = conf.getObstacles().get(i * 4 + 2);
        //            int level = conf.getObstacles().get(i * 4 + 3);
        //            MapBuildingConf buildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(BigMapParamsConf.typeToGid.get(type), level);
        //            if (buildingConf != null) {
        //                Rect rect = new Rect(obstacleX, obstacleY, obstacleX + buildingConf.getWidth(), obstacleY + buildingConf.getHeight());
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
        //        ConfigManager.getInstance().getBigMapParamsConf().setSourceConf(null);
    }

    public boolean isBlocked(long id) {
        return blockMap.contains((int) id);
    }

    public boolean isBlocked(Rect rect) {
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldMapManager.instance.getMapHeight() - 1);
                if (isBlocked(MapNode.toId(x1, y1))) {
                    return true;
                }
            }
        }
        return false;
    }

    MapNode getMapNode(long id, boolean readOnly) {
        MapNode mapNode = WorldEntityManager.instance.getEntity(MapNode.class, id);
        if (mapNode == null) {
            if (isBlocked(id)) {
                mapNode = new MapNode(id, MapNode.BLOCK_MAPNODE_GID);
            } else {
                mapNode = new MapNode(id, MapNode.EMPTY_MAPNODE_GID);
            }
            //LoggerService.debug("mapNode 为null 创建===================id 为：" + id);
//            StackTraceElement st[]= Thread.currentThread().getStackTrace();
//            for(int i=0;i<st.length;i++)
//                LoggerService.debug(i+":"+st[i]);
            mapNode.create();
            if (!readOnly) {
                mapNode.lock();
            }
            return mapNode;
        } else {
            return mapNode.begin(readOnly);
        }
    }

    public MapNode getMapNodeRead(long id) {
        return getMapNode(id, true);
    }

    public boolean isCityNode(long userId, long nodeId) {
        MapNode mapNode = this.get(nodeId);
        if (mapNode == null) {
            mapNode = this.getMapNodeRead(nodeId);
        }
        return mapNode != null && mapNode.isCity() && mapNode.getUserId() == userId;
    }

    public MapNode getMapNodeWrite(long id) {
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
    
    public MapNode createCityNode(long nodeId, long userId, int level, boolean fog, boolean inPeace, boolean relocate) {
        return createCityNode(nodeId, userId, level, fog, inPeace, relocate, false);
    }

    /**
     * 
     * @param jumpServerCheck 检查一下可能跳服的情况
     */
    public MapNode createCityNode(long nodeId, long userId, int level, boolean fog, boolean inPeace, boolean relocate, boolean jumpServerCheck) {
        CityNode mapNode = new CityNode(nodeId, userId, level, fog, inPeace);
        if (relocate) {
            Rect oldRect = mapNode.getRect();
            WorldLoader.trySetUnoverlapId(mapNode, jumpServerCheck);
            mapNode.create();
            if (mapNode.getId() != nodeId) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                user.setCityNodeId(mapNode.getId());
                AccountService.instance.update(user);
                LoggerService.debug("relocate city node {}, from {} to {}", userId, nodeId, mapNode.getId());
                if (!Bootstrap.isStarted()) {
                    if (MapNodeManager.getInstance().isBlocked(oldRect)) {
                        LoggerService.error("worldloader relocate city node!oldRect is blocked! user={}, rect={}", userId, oldRect.toString());
                        WorldMapManager.instance.addMoveCityLog(userId, nodeId, mapNode.getId(), CityMoveType.Bootstrap, "blocked");
                    } else {
                        List<MapNode> overlapNodes = WorldMapManager.instance.getRectOverlapNodes(oldRect);
                        for (int i = 0; i < overlapNodes.size();) {
                            if (overlapNodes.get(i).getId() == mapNode.getId()) {
                                overlapNodes.remove(i);
                            } else {
                                ++i;
                            }
                        }
                        for (MapNode overlapNode : overlapNodes) {
                            long overlapUserId = 0;
                            if (overlapNode instanceof CityNode) {
                                overlapUserId = ((CityNode) overlapNode).getUserId();
                            }
                            LoggerService.error(
                                    "worldloader relocate city node!overlap with others! user={}, oldRect={}, newRect={}, overlap nodetype={}, overlap node rect={}, overlap node id={}, overlap node user={}",
                                    userId, oldRect.toString(), mapNode.getRect().toString(), overlapNode.getType().toString(),
                                    overlapNode.getRect().toString(), overlapNode.getId(), overlapUserId);
                            WorldMapManager.instance.addMoveCityLog(userId, nodeId, mapNode.getId(), CityMoveType.Bootstrap,
                                    "type:" + overlapNode.getType().toString() + ",user:" + overlapUserId);
                        }
                    }
                } else if (Time.nowInt() - user.getCreateTime() > 10 * 60) { //非新建用户
                    LoggerService.debug(
                            "login relocate city node!Login overlap! user={}, oldNode={}, newNode={}", userId, nodeId, mapNode.getId());
                    List<MapNode> overlapNodes = WorldMapManager.instance.getRectOverlapNodes(oldRect);
                    for (int i = 0; i < overlapNodes.size();) {
                        if (overlapNodes.get(i).getId() == mapNode.getId()) {
                            overlapNodes.remove(i);
                        } else {
                            ++i;
                        }
                    }
                    for (MapNode overlapNode : overlapNodes) {
                        long overlapUserId = 0;
                        if (overlapNode instanceof CityNode) {
                            overlapUserId = ((CityNode) overlapNode).getUserId();
                        }
                        LoggerService.debug(
                                "login relocate city node!overlap with others! user={}, oldRect={}, newRect={}, overlap nodetype={}, overlap node rect={}, overlap node id={}, overlap node user={}",
                                userId, oldRect.toString(), mapNode.getRect().toString(), overlapNode.getType().toString(), overlapNode.getRect().toString(),
                                overlapNode.getId(), overlapUserId);
                    }

                    WorldMapManager.instance.addMoveCityLog(userId, nodeId, mapNode.getId(), CityMoveType.Login);
                }
            }
        } else {
            mapNode.create();
        }
        return mapNode;
    }

    public WorldBossNode createWorldBossNode(long nodeId, int gid, int level) {
        WorldBossNode mapNode = new WorldBossNode(nodeId, gid, level);
        //需要找一个更好的处理冲突的算法，现在可能会要移很远
        WorldLoader.trySetUnoverlapId(mapNode);
        mapNode.create();
        return mapNode;
    }

    public ArtifactBossNode createArtifactBossNode(long nodeId, int gid, int level, long infoId, long activityId) {
        ArtifactBossNode node = new ArtifactBossNode(nodeId, gid, level, infoId, activityId);
        node.create();
        return node;
    }

    public MapNode testCreateCityNode(long nodeId, long userId, int level, boolean fog, boolean inPeace, boolean relocate) {
        CityNode mapNode = new CityNode(nodeId, userId, level, fog, inPeace);
        if (relocate) {
            WorldLoader.trySetUnoverlapId(mapNode);
            mapNode.testCreate();
            if (mapNode.getId() != nodeId) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                user.setCityNodeId(mapNode.getId());
                AccountService.instance.update(user);
                LoggerService.debug("relocate city node {}, from {} to {}", userId, nodeId, mapNode.getId());
            }
        } else {
            mapNode.testCreate();
        }
        return mapNode;
    }

    public ResourceNode createResourceNode(long nodeId, int gid, int level, long infoId) {
        ResourceNode node = new ResourceNode(nodeId, level, gid, infoId);
        node.create();
        return node;
    }

    public HighEnergeOreNode createHighEnergeOreNode(long nodeId, int gid, long infoId) {
        HighEnergeOreNode node = new HighEnergeOreNode(nodeId, gid, infoId);
        node.create();
        return node;
    }

    public NpcNode createNpcNode(long nodeId, int gid, int level, long infoId) {
        NpcNode node = new NpcNode(nodeId, gid, level, infoId);
        node.create();
        return node;
    }
    
    public BuffBuildingNode createBuffBuildingNode(long nodeId, int gid, int level, long infoId){
    	BuffBuildingNode node = new BuffBuildingNode(nodeId, gid, level, infoId);
    	node.create();
    	return node;
    }

    public ActivityNPCNode createActivityNpcNode(long nodeId, int gid, int level, long infoId, double hp) {
        ActivityNPCNode node = new ActivityNPCNode(nodeId, gid, level, infoId, hp);
        node.create();
        return node;
    }

    public HalloweenNode createHalloweenNode(long nodeId, int gid, int level, long infoId, long activityId) {
        HalloweenNode node = new HalloweenNode(nodeId, gid, level, infoId, activityId);
        node.create();
        return node;
    }

    public WaterMonsterNode createWaterMonsterNode(long nodeId, int gid, int level, long infoId, double hp, long activityId) {
        WaterMonsterNode node = new WaterMonsterNode(nodeId, gid, level, infoId, hp, activityId);
        node.create();
        return node;
    }

    public SummonMonsterNode createSummonMonsterNode(long nodeId, int gid, int level, long infoId, double hp, long summonUser, long summonAlli, int summonTime) {
        SummonMonsterNode node = new SummonMonsterNode(nodeId, gid, level, infoId, hp, summonUser, summonAlli, summonTime);
        node.create();
        return node;
    }

    public TreasureNode createTreasureNode(long nodeId, int gid, int level, long infoId, long summonUser, long summonAlli, int summonTime) {
        TreasureNode node = new TreasureNode(nodeId, gid, level, infoId, summonUser, summonAlli, summonTime);
        node.create();
        return node;
    }

    public PveChapterNode createPveChapterNode(long nodeId, int gid, int level, long infoId) {
        PveChapterNode node = new PveChapterNode(nodeId, gid, level, infoId);
        node.create();
        return node;
    }

    public Npc6Node createNpc6Node(long nodeId, int gid, int level, long infoId, long activityId) {
        Npc6Node node = new Npc6Node(nodeId, gid, level, infoId, activityId);
        node.create();
        return node;
    }

    public AllianceMapNode createAllianceMapNode(long nodeId, long allianceId, long buildingId, int gid, int finishBurnTime, int startBurnTime, int startRecoverTime, int hp, int rebuildCD,
            long globalStateId, int level) {
        AllianceMapNode buildingNode = null;
        GlobalType type = GlobalType.get(gid);

        switch (type) {
        case mapAllianceCity:
            buildingNode = new AllianceCityNode(nodeId, allianceId, buildingId);
            break;
        case mapAllianceFlag:
            buildingNode = new AllianceFlagNode(nodeId, allianceId, buildingId);
            buildingNode.setAllianceBossGlobalId(globalStateId);
            break;
        case mapAllianceStronghold:
            buildingNode = new StrongholdNode(nodeId, allianceId, buildingId);
            break;
        default:
            buildingNode = new AllianceMapNode(nodeId, allianceId, buildingId, gid);
            break;
        }
        buildingNode.setFinishBurnTime(finishBurnTime);
        buildingNode.setStartBurnTime(startBurnTime);
        buildingNode.setStartRecoverTime(startRecoverTime);
        buildingNode.setHp(hp);
        buildingNode.setRebuildCdFinishTime(rebuildCD);
        buildingNode.setLevel(level);

        buildingNode.create();
        return buildingNode;
    }

    public MapZone[] getZones() {
        return zones;
    }

    public ConcurrentHashMap<Long, MapNode> getMapNodes() {
        return mapNodes;
    }

    private void addMapZoneNode(MapNode node) {
        int x = MapNode.idToX(node.getId());
        int y = MapNode.idToY(node.getId());

        int startX = Math.max(0, x - node.getViewWidth());
        int endX = Math.min(WorldMapManager.instance.getMapWidth(), x + node.getWidth() + node.getViewWidth());
        int startY = Math.max(0, y - node.getViewHeight());
        int endY = Math.min(WorldMapManager.instance.getMapHeight(), y + node.getHeight() + node.getViewHeight());
        for (int i = startX; i < endX; i++) {
            for (int j = startY; j < endY; j++) {
                int index = MapNode.xyToZoneIndex(i, j);
                MapZone mapZone = zones[index];
                mapZone.addNode(node.getId());
            }
        }
    }

    public void removeMapZoneNode(MapNode node) {
        int x = MapNode.idToX(node.getId());
        int y = MapNode.idToY(node.getId());

        int startX = Math.max(0, x - node.getViewWidth());
        int endX = Math.min(WorldMapManager.instance.getMapWidth(), x + node.getWidth() + node.getViewWidth());
        int startY = Math.max(0, y - node.getViewHeight());
        int endY = Math.min(WorldMapManager.instance.getMapHeight(), y + node.getHeight() + node.getViewHeight());
        for (int i = startX; i < endX; i++) {
            for (int j = startY; j < endY; j++) {
                int index = MapNode.xyToZoneIndex(i, j);
                MapZone mapZone = zones[index];
                mapZone.removeNode(node.getId());
                if (node.isCity() && node.isDeleted()) {
                    mapZone.removeWatcher(node.getUserId());
                }
            }
        }
    }

    @Override
    protected void add(MapNode node) {
        if (!node.isEmpty() && !node.isBlock()) {
            int x = MapNode.idToX(node.getId());
            int y = MapNode.idToY(node.getId());

            for (int i = 0; i < node.getWidth(); i++) {
                for (int j = 0; j < node.getHeight(); j++) {
                    mapNodes.put(MapNode.toId(x + i, y + j), node);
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
    protected void update(MapNode node) {
        node.getSource().copyFrom(node);
        removeMapZoneNode(node);
        addMapZoneNode(node);
        node.onUpdate();
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            sendMapNodeMessage(node);
        }
    }

    public void sendMapNodeMessage(MapNode node) {
        List<Long> watcherIds = WorldMapManager.instance.findWatchersWithNode(node);
        CrossOptimizeManager.sendSyncMapDataMapNodeMessage(watcherIds, node, true);
    }

    @Override
    protected void delete(MapNode node) {
        int x = MapNode.idToX(node.getId());
        int y = MapNode.idToY(node.getId());

        for (int i = 0; i < node.getWidth(); i++) {
            for (int j = 0; j < node.getHeight(); j++) {
                long nodeId = MapNode.toId(x + i, y + j);
                MapNode node2 = mapNodes.get(nodeId);
                if (node2 == node || node2 == node.getSource()) {
                    mapNodes.remove(nodeId);
                }
            }
        }
        removeMapZoneNode(node);
        node.onDelete();

        if (Bootstrap.isStarted() && node.isNeedSync()) {
            List<Long> watcherIds = WorldMapManager.instance.findWatchersWithNode(node);
            CrossOptimizeManager.sendSyncMapDataMapNodeMessage(watcherIds, node, false);
        }
    }

    public void syncCityNodeView(UserInfo user) {
        if (Bootstrap.isStarted() && user != null) {
            if (isCityNode(user.getId(), user.getCityNodeId())) {
                CityNode cityNode = (CityNode) this.getMapNodeWrite(user.getCityNodeId());
                cityNode.setFog(CityBuffService.instance.hasFog(user.getId()));
                cityNode.setProtect(CityBuffService.instance.hasProtect(user.getId()));
                cityNode.needSync();
                cityNode.update();
            }
        }
    }

    @Override
    protected MapNode get(long id) {
        return mapNodes.get(id);
    }

    public long getNodeAllianceId(MapNode node) {
        if (node.isAllianceNode()) {
            return ((AllianceMapNode) node).getAllianceId();
        } else {
            long userId = node.getUserId();
            if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER) {
                return AllianceInfo.NO_ALLIANCE;
            } else {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                return user.getAllianceId();
            }
        }

    }

    public boolean isReinfored(MapNode node) {
        for (long troopUserId : node.getDefendTroops().values()) {
            if (troopUserId != node.getUserId()) {
                return true;
            }
        }
        return false;
    }

    public KingdomNode createKingdomNode(long nodeId) {
        KingdomNode kingdomNode = new KingdomNode(nodeId);
        kingdomNode.create();
        return kingdomNode;
    }

    public AlliAltarNode createAlliAltarNode(Long nodeId, int rankIndex) {
        AlliAltarNode alliAltarNode = new AlliAltarNode(nodeId, rankIndex);
        alliAltarNode.create();
        return alliAltarNode;
    }

    public KingdomTowerNode createKingdomTowerNode(long nodeId) {
        KingdomTowerNode kingdomTowerNode = new KingdomTowerNode(nodeId);
        kingdomTowerNode.create();
        return kingdomTowerNode;
    }
    
    public ViceCityNode createViceCityNode(long nodeId,int gid) {
        ViceCityNode viceCityNode = new ViceCityNode(nodeId,gid);
        viceCityNode.create();
        return viceCityNode;
    }

    public boolean lockUser(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            LoggerService.error("can not find lock user!user={}", userId);
        } else {
            this.lockNode(user.getCityNodeId());
        }
        return user != null;
    }

    public void lockAllRelatedNodes(long nodeId) {
        MapNode mapNode = this.getMapNodeRead(nodeId);
        List<Long> nodes = new ArrayList<Long>();
        nodes.add(nodeId);
        for (long userId : mapNode.getDefendTroops().values()) {
            if (WorldUserManager.getInstance().isLocalUser(userId)) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                nodes.add(user.getCityNodeId());
            }
        }
        for (long troopId : mapNode.getMarchingTroops().keySet()) {
            MarchingTroop troop = MarchingTroopManager.getInstance().getTroopRead(troopId);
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
        RequestContext.removeCacheWorldEntity(MapNodeTroopManager.getDefendingTroopManager().getMapNodeTroop(nodeId));
        RequestContext.removeCacheWorldEntity(MapNodeTroopManager.getMarchingTroopManager().getMapNodeTroop(nodeId));

    }

    public static MapNodeManager getInstance() {
        return WorldEntityManager.instance.getProcessor(MapNode.class);
    }

    public List<Integer> getSuperMineNodes() {
        List<Integer> list = Lists.newArrayList();
        for (MapNode node : this.mapNodes.values()) {
            if (node.isSuperResourceNode()) {
                list.add((int) node.getId());
            }
        }
        return list;
    }

    public List<Integer> getBuffBuildingNodes() {
        List<Integer> list = Lists.newArrayList();
        for (MapNode node : this.mapNodes.values()) {
            if (node.isBuffBuildingNode()) {
                list.add((int) node.getId());
            }
        }
        return list;
    }

    public void updateTroopCount(MapNode node) {
        long nodeId = node.getId();
        if (node.needTroopCount()) {
            Map<Long, Long> troopMap = MapNodeTroopManager.getMarchingTroops(nodeId);
            Map<Long, Integer> oldCountMap = node.getTroopCountMap();
            Map<Long, Integer> newCountMap = null;
            if (troopMap.size() > 0) {
                long forbiddenUserId = 0;
                if (node.isCity()) {
                    forbiddenUserId = ((CityNode) node).getUserId();
                }
                newCountMap = new HashMap<Long, Integer>();
                long now = System.currentTimeMillis();
                for (Entry<Long, Long> entry : troopMap.entrySet()) {
                    long userId = entry.getValue();
                    if (userId == forbiddenUserId) {
                        continue;
                    }
                    MarchingTroop marchingTroop = MarchingTroopManager.getInstance().getTroopRead(entry.getKey());
                    if (marchingTroop == null || marchingTroop.getMarchType() == MarchType.spy || marchingTroop.getMarchType() == MarchType.transport
                            ) {
                        continue;
                    }
                    //当addValue=0的时候表示 marchingTroop正处于战斗状态
                    int addValue = marchingTroop.getEndMarchTime() < now ? 0 : 1;
                    long id;
                    if (userId == UserInfo.NPC_USER) {
                        id = userId;
                    } else {
                        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                        id = user.hasAlliance() ? user.getAllianceId() : -userId;
                    }
                    Integer countValue = newCountMap.get(id);
                    if (countValue != null) {
                        newCountMap.put(id, countValue.intValue() + addValue);
                    } else {
                        newCountMap.put(id, new Integer(addValue));
                    }
                }
            }
            if (!isSame(oldCountMap, newCountMap)) {
                node.setTroopCountMap(newCountMap);
                node.needSync();
                node.update();
            }
        }
    }

    private boolean isSame(Map<Long, Integer> oldCountMap, Map<Long, Integer> newCountMap) {
        if (oldCountMap == null && newCountMap == null) {
            return true;
        } else if (oldCountMap == null || newCountMap == null) {
            return false;
        } else if (oldCountMap.size() != newCountMap.size()) {
            return false;
        } else {
            for (Entry<Long, Integer> oldEntry : oldCountMap.entrySet()) {
                Long id = oldEntry.getKey();
                Integer oldValue = oldEntry.getValue();
                Integer newValue = newCountMap.get(id);
                if (!oldValue.equals(newValue)) {
                    return false;
                }
            }
            return true;
        }
    }

    public void fillNodePos(List<ViewMapBuildingPos> superMinePos, List<ViewMapBuildingPos> buffBuildingPos, List<ViewMapBuildingPos> honorBuildingPos,
                            List<ViewMapBuildingPos> highEnergeOreMinePos, List<ViewMapBuildingPos> mapNpc4Pos) {
        Set<Long> existNodes = new HashSet<>();
        for (MapNode node : this.mapNodes.values()) {
            if (existNodes.contains(node.getId())) { //同一个Node会出现多次，系统会按照覆盖的所有格子的id都存依次
                continue;
            }
            if (node.isSuperResourceNode()) {
                addNodePos(superMinePos, node.getGid(), node.getLevel(), node.getId());
                existNodes.add(node.getId());
            } else if (node.isBuffBuildingNode()) {
                addNodePos(buffBuildingPos, node.getGid(), node.getLevel(), node.getId());
                existNodes.add(node.getId());
            } else if (AllianceBuildingConfManager.getInstance().isHonourBuilding(node.getGid())) {
                addNodePos(honorBuildingPos, node.getGid(), node.getLevel(), node.getId());
                existNodes.add(node.getId());
            } else if (node.isHighEnergeOreNode()) {
                addNodePos(highEnergeOreMinePos, node.getGid(), node.getLevel(), node.getId());
                existNodes.add(node.getId());
            } else if (node.isNpc4()) {
                addNodePos(mapNpc4Pos, node.getGid(), node.getLevel(), node.getId());
                existNodes.add(node.getId());
            }
        }
    }
    
    public void addNodePos(List<ViewMapBuildingPos> nodePosList, int gid, int level, long nodeId) {
        ViewMapBuildingPos view = null;
        for (ViewMapBuildingPos pos : nodePosList) {
            if (pos.gid == gid && pos.level == level) {
                view = pos;
                break;
            }
        }
        if (view == null) {
            view = new ViewMapBuildingPos();
            view.gid = gid;
            view.level = level;
            view.posList = new ArrayList<>();
            nodePosList.add(view);
        }
        view.posList.add((int) nodeId);
    }

    /**
     * 锁点:行军召回道具,三秒回城技能
     * 
     * troopId == null :三秒回城技能,锁所有部队的点
     * 
     * troopId != null :行军召回道具,锁单只部队的点
     */
    public void lockAllRelatedNodesForRecallTroop(long userId, Long troopId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        Set<Long> nodeIds = Sets.newHashSet();
        List<TroopInfo> troops = getNocacheTroops(userId, troopId);
        for (TroopInfo troop : troops) {
            nodeIds.add(troop.getFromNodeId());
            nodeIds.add(troop.getToNodeId());
            if (troop.getRallyNodeId() > 0) {
                nodeIds.add(troop.getRallyNodeId());
            }
        }
        nodeIds.add(user.getCityNodeId());
        this.lockNodes(nodeIds.toArray(new Long[0]));
    }

    private List<TroopInfo> getNocacheTroops(long userId, Long troopId) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByUserId(userId);
        String sql = "select * from " + TroopInfo.EntryName + " where user_id=" + userId;
        if (troopId != null) {
            sql += " and id=" + TroopInfo.getTroopDBId(troopId);
        }
        return dbTool.queryList(sql, TroopInfo.class, new Object[] {});
    }

    public void lockAllRelatedNodesForFinishMarch(long userId, long troopId, long nodeId, boolean isNpc) {
        Set<Long> nodeIds = Sets.newHashSet();
        nodeIds.add(nodeId);
        if (isNpc) {
            List<Long> userIds = Lists.newArrayList();
            userIds.add(userId);

            List<TroopInfo> troops = getNocacheTroops(userId, troopId);
            for (TroopInfo troop : troops) {
                if (troop.getRallyPartners() != null) {
                    userIds.addAll(troop.getRallyPartners().values());
                }
            }

            for (long uid : userIds) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(uid);
                if (user != null) {
                    nodeIds.add(user.getCityNodeId());
                }
            }
        }
        MapNodeManager.getInstance().lockNodes(nodeIds.toArray(new Long[0]));
    }
    
    public UraniumMonsterNode createUraniumMonsterNode(long nodeId, int gid) {
    	UraniumMonsterNode mapNode = new UraniumMonsterNode(nodeId, gid);
        //需要找一个更好的处理冲突的算法，现在可能会要移很远
        WorldLoader.trySetUnoverlapId(mapNode);
        mapNode.create();
        return mapNode;
    }
    
    public AllianceCarnivalCityNode createAllianceCarnivalCityNode(long nodeId, long allianceId, int level, long infoId, int score) {
    	AllianceCarnivalCityNode node = new AllianceCarnivalCityNode(nodeId, allianceId, level, infoId, score);
        node.create();
        return node;
    }

}
