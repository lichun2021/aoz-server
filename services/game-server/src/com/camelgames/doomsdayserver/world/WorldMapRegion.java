package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.ActivityMonsterState;
import com.camelgames.doomsdayserver.bean.ActivityNpcNodeInfo;
import com.camelgames.doomsdayserver.bean.ArtifactBossNodeInfo;
import com.camelgames.doomsdayserver.bean.BuffBuildingNodeInfo;
import com.camelgames.doomsdayserver.bean.HighEnergeOreNodeInfo;
import com.camelgames.doomsdayserver.bean.Npc6NodeInfo;
import com.camelgames.doomsdayserver.bean.NpcNodeInfo;
import com.camelgames.doomsdayserver.bean.PveChapterNodeInfo;
import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.SummonMonsterNodeInfo;
import com.camelgames.doomsdayserver.bean.TreasureNodeInfo;
import com.camelgames.doomsdayserver.bean.VisitNpcNodeInfo;
import com.camelgames.doomsdayserver.bean.WaterMonsterNodeInfo;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossAct;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf.ArtifactBossPoolConf;
import com.camelgames.doomsdayserver.bean.activity.common.Npc6ActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.Npc6ActivityConf.Npc6ZoneConf;
import com.camelgames.doomsdayserver.bean.activity.common.VisitNpcActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.VisitNpcActivityConf.VisitNpcZoneConf;
import com.camelgames.doomsdayserver.bean.activity.common.WaterMonsterActivityConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ArtifactBossService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Npc6ActivityService;
import com.camelgames.doomsdayserver.service.TreasureService;
import com.camelgames.doomsdayserver.service.UserPveChapterService;
import com.camelgames.doomsdayserver.service.VisitNpcService;
import com.camelgames.doomsdayserver.service.activity.ActivityMonsterManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.Npc6ActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.VisitNpcActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WaterMonsterActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.alliance.AllianceSummonService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class WorldMapRegion {

    public static Map<Integer, List<Integer>> waterMonsterLevelMap = Maps.newConcurrentMap();

    ConcurrentHashMap<Integer, NodeTypeStat> nodeTypeStatMap = new ConcurrentHashMap<>();

    public static class NodeTypeStat {
        Map<Integer, Integer> levelCountMap = new TreeMap<>();
        Map<Long, Integer> nodeIdLevelMap = new HashMap<>();

        public synchronized void addNode(long nodeId, int level) {
            Integer oldLevel = nodeIdLevelMap.get(nodeId);
            if (oldLevel != null) {
                if (oldLevel.intValue() == level) {
                    return;
                } else {
                    levelCountMap.put(oldLevel, levelCountMap.getOrDefault(oldLevel, 1) - 1);
                }
            }
            nodeIdLevelMap.put(nodeId, level);
            levelCountMap.put(level, levelCountMap.getOrDefault(level, 0) + 1);
        }

        public synchronized  void removeNode(long nodeId) {
            Integer oldLevel = nodeIdLevelMap.remove(nodeId);
            if (oldLevel != null) {
                levelCountMap.put(oldLevel, levelCountMap.getOrDefault(oldLevel, 1) - 1);
            }
        }

        public synchronized List<Long> getNodeIdList() {
            return new ArrayList<>(nodeIdLevelMap.keySet());
        }

        public synchronized List<Long> getNodeIdList(int level) {
            return nodeIdLevelMap.entrySet().stream().filter(e -> e.getValue() == level).map(Entry::getKey).collect(Collectors.toList());
        }

        public synchronized  Map<Integer, Integer> getLevelCountMapClone() {
            return new HashMap<>(levelCountMap);
        }
    }

    static {
        /**
         * 1 ->1
         * 
         * 2 -> 2
         * 
         * 3 -> 3, 4
         * 
         * 4 -> 5, 6
         */
        waterMonsterLevelMap.put(0, Lists.newArrayList(0));
        waterMonsterLevelMap.put(1, Lists.newArrayList(1));
        waterMonsterLevelMap.put(2, Lists.newArrayList(2, 3));
        waterMonsterLevelMap.put(3, Lists.newArrayList(4, 5));
    }

    int zoneId;
    long centerPos;
    int minRange;
    int maxRange;
    int newCityWeight;
    int destroyMoveWeight;
    int randomMoveWeight;
    int resourceMaxCount;
    int resourceMaxCount2;
    int monsterMaxCount;
    int superResourceMaxCount;
    int relicMaxCount;
    int actNpcMaxCount;
    int waterMonsterMaxCount;
    int highEnergeOreMaxCount;

    int worldStage;
    int buffBuildingMaxCount;
    String resourcePoolString;
    String resourcePoolString2;
    String monsterPoolString;
    String superResourcePoolString;
    String[] actMonsterPoolStrings;
    String watchMonsterPoolString;
    String buffBuildingPoolString;
    List<Long> monsterNodeIds;
    List<Long> resourceNodeIds;
    List<Long> superResourceNodeIds;
    List<Long> relicNodeIds;
    List<Long> actNpcNodeIds;
    List<Long> halloweenNodeIds;
    List<Long> waterMonsterNodeIds;
    List<Long> npc6NodeIds;
    List<Long> summonMonsterNodeIds;
    List<Long> treasureNodeIds;
    List<Long> pveChapterNodeIds;
    List<Long> buffBuildingNodeIds;
    List<Long> highEnergeOreNodeIds;
    List<Long> artifactBossNodeIds;
    List<Integer> childRegionList;
    int blackLand;
    
    MonsterKillStats artifactBossKillStats;

    public WorldMapRegion(Row row) {
        zoneId = row.getCellByName("zoneId").getInt();
        String[] posStr = row.getCellByName("centerPos").getString().split(",");
        centerPos = MapNode.toId(Integer.parseInt(posStr[0]), Integer.parseInt(posStr[1]));
        minRange = row.getCellByName("minRange").getInt();
        maxRange = row.getCellByName("maxRange").getInt();
        newCityWeight = row.getCellByName("newCityRate").getInt();
        destroyMoveWeight = row.getCellByName("destroyMoveRate").getInt();
        randomMoveWeight = row.getCellByName("randomMoveRate").getInt();
        worldStage = ConfUtil.getDataLevel(row.getCellByName("worldStage").getInt());
        monsterNodeIds = new ArrayList<Long>();
        resourceNodeIds = new ArrayList<Long>();
        superResourceNodeIds = new ArrayList<Long>();
        relicNodeIds = new ArrayList<Long>();
        actNpcNodeIds = new ArrayList<Long>();
        halloweenNodeIds = Lists.newArrayList();
        waterMonsterNodeIds = Lists.newArrayList();
        npc6NodeIds = Lists.newArrayList();
        summonMonsterNodeIds = Lists.newArrayList();
        treasureNodeIds = Lists.newArrayList();
        pveChapterNodeIds = Lists.newArrayList();
        childRegionList = Lists.newArrayList();
        buffBuildingNodeIds = Lists.newArrayList();
        highEnergeOreNodeIds = Lists.newArrayList();
        artifactBossNodeIds = Lists.newArrayList();
        
        if(row.getCellByName("childRegion").getString() != null && !"".equals(row.getCellByName("childRegion").getString())){
        	String[] childRegionArray = row.getCellByName("childRegion").getString().split(",");
        	if(childRegionArray.length > 0){
        		for(int i=0;i<childRegionArray.length;i++){
        			childRegionList.add(Integer.valueOf(childRegionArray[i]));
        		}
        	}
        }
        blackLand = row.getCellByName("BlackPlane").getInt(0);
        this.artifactBossKillStats = new MonsterKillStats(this.zoneId, "artifactBoss");
    }

    public int getZoneId() {
        return zoneId;
    }

    private long getEmptyNodeId(int gid, int level) {
        long nodeId = 0;
        for (int j = 0; j < 1000; j++) {
            nodeId = getRandomNodeId();
            if(!isNodeContained(nodeId)){
                nodeId = 0;
            	continue;
            }
            Rect rect = WorldMapManager.instance.getRectInt(gid, level, nodeId);
            if (WorldMapManager.instance.isClearRect(rect)) {
                break;
            } else {
                nodeId = 0;
            }
        }
        return nodeId;
    }

    /**
     * 特殊的获取空节点的方法，保证节点随机的均匀分布
     * 
     * @param gid
     * @param level
     * @param posList
     * @return
     */
    private long getEmptyNodeId(int gid, int level, int[][] posList) {
        int count = 0;
        for (int j = 0; j < 1000; j++) {
            long nodeId = getRandomNodeId();
            if (!isNodeContained(nodeId)) {
                continue;
            }
            Rect rect = WorldMapManager.instance.getRectInt(gid, level, nodeId);
            if (WorldMapManager.instance.isClearRect(rect)) {
                if (count >= 10) {
                    LoggerService.error("try {} times and can not find distance pos! gid={}, level={}", count, gid, level);
                    return nodeId;
                } else {
                    int x = MapNode.idToX(nodeId);
                    int y = MapNode.idToY(nodeId);
                    if (hasNeighborNode(x, y, posList, (int)Math.round(rect.right - rect.left), 2, true)) {
                        count ++;
                    } else {
                        return nodeId;
                    }
                }
            }
        }
        return 0;
    }

    private boolean isNodeInChildRegion(long nodeId) {
    	if(hasChildRegion()){
    		for(int regionId : childRegionList){
    			WorldMapRegion childRegion = WorldMapRegionManager.instance.getRegion(regionId);
    			if(childRegion != null){
    				if(childRegion.isNodeInRegionRect(nodeId)){
    					return true;
    				}
    			}
    		}
    	}
		return false;
	}

	private boolean hasChildRegion(){
    	return childRegionList.size() > 0;
    }

    public void refreshRandomNode() {
        long t = System.currentTimeMillis();
        refreshNpc4Node();
        LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "refreshNpc4Node", System.currentTimeMillis() - t);

        t = System.currentTimeMillis();
        addResourceNode(true);
        LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "addResourceNode(true)", System.currentTimeMillis() - t);
        
        t = System.currentTimeMillis();
        refreshBuffBuildingNode();
        LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "refreshBuffBuildingNode", System.currentTimeMillis() - t);

        t = System.currentTimeMillis();
        refreshHighEnergeOreNode();
        LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "refreshHighEnergeOreNode", System.currentTimeMillis() - t);

        boolean isBlackLandInCrossWar = this.zoneId == 2 && CrossKingdomWarService.instance.frozenBlacklandRegion();

        if (!isBlackLandInCrossWar) {
            t = System.currentTimeMillis();
            refreshNpc1Node();
            LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "refreshNpc1Node", System.currentTimeMillis() - t);

            t = System.currentTimeMillis();
            refreshNpc5Node();
            LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "refreshNpc5Node", System.currentTimeMillis() - t);

            t = System.currentTimeMillis();
            addResourceNode(false);
            LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "addResourceNode(false)", System.currentTimeMillis() - t);

            t = System.currentTimeMillis();
            refreshArtifactBossNode();
            LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "refreshArtifactBossNode", System.currentTimeMillis() - t);
        }

        t = System.currentTimeMillis();
        refreshActNpcNode();
        LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "refreshActNpcNode", System.currentTimeMillis() - t);

        t = System.currentTimeMillis();
        refreshHalloweenNode();
        LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "refreshHalloweenNode", System.currentTimeMillis() - t);

        t = System.currentTimeMillis();
        refreshNpc6Node();
        LoggerService.debug("refreshRandomNode region={}, type={}, cost={}", this.zoneId, "refreshNpc6Node", System.currentTimeMillis() - t);
    }

    private void refreshNpc4Node() {
        int addedCount = 0;
        int addCount = relicMaxCount - relicNodeIds.size();

        if (addCount > 0) {
            for (int i = 0; i < addCount; i++) {
                List<Long> idList = new ArrayList<Long>(relicNodeIds);
                int gid = GlobalType.mapNpc4.id();

                int[][] postList = copyNodeIdListToPosList(idList);
                long nodeId = getEmptyNodeId(gid, 0, postList);

                if (nodeId == 0) {
                    continue;
                }

                NpcNodeInfo nodeInfo = null;
                try {
                    nodeInfo = NpcService.instance.createNpcNodeInfo(nodeId, gid, 0);
                } catch (Exception e) {
                    LoggerService.error("create random npc4 node failed, message {}, nodeId {}, gid {}", e.getMessage(), nodeId, gid);
                    continue;
                }
                NpcNode node = MapNodeManager.getInstance().createNpcNode(nodeId, gid, 0, nodeInfo.getId());
                node.unSync();
                node.commit();
                RequestContext.removeCacheWorldEntity(node);
                addedCount++;
                idList.add(node.getId());
            }
            if (addedCount > 0) {
                LoggerService.debug("created random npc node, zone {} count {}", new Object[] { zoneId, addedCount });
            }
        }
    }

    private void refreshActNpcNode() {
        boolean isActValid = ActivityMonsterManager.instance.hasValidAct();
        ActivityMonsterState bossState = ActivityService.instance.getCurrentActivityBossState();
        if (bossState == null) {
            return;
        }
        boolean completeMonsterInitial = bossState.isCompleteInitialMonster();
        if (!isActValid) {
            // 从地图上清空活动野怪
            List<Long> deleteList = new ArrayList<Long>();
            for (Long nid : actNpcNodeIds) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(nid);
                if (node.isActivityNpc() && !(node.isInBattle() || node.getAllTroops().size() > 0)) {
                    deleteList.add(nid);
                }
            }

            for (Long deleteId : deleteList) {
                MapNode node = MapNodeManager.getInstance().getMapNodeWrite(deleteId);
                if (node.isActivityNpc()) {
                    NpcService.instance.deleteActivityNpcNode((ActivityNPCNode) node);
                }
            }

        } else {
            int addedCount = 0;
            if (!bossState.isValid()) { //可能是ActivityMonsterManager.instance.hasValidAct() 和bossState的数据有时间差
                LoggerService.debug("refresh act npc node error! bossState is invalid!");
                return;
            }
            int index = ActivityService.instance.getMonsterPoolIndex(bossState.getStartTime());
            String actMonsterPoolString = this.actMonsterPoolStrings[index];
            if (StringUtils.isEmpty(actMonsterPoolString)) {
                LoggerService.debug("zoneId:{} pool is null", zoneId);
                return;
            }
            String[] rewardStrings = actMonsterPoolString.split(";");
            RandomElementFactory<Reward> monsterPool = new RandomElementFactory<Reward>();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            Map<Long, Map> dirtyNodeMap = new HashMap<Long, Map>();
            if (!completeMonsterInitial) {
                // 找到潜在未被初始化怪物
                List<Map> list = dbTool.getList("select id, node_id, level, gid,hp,fight_count from " + ActivityNpcNodeInfo.EntryTableName, null);
                Map<Long, Map> fullHpMap = new HashMap<Long, Map>();
                for (Map m : list) {
                    double hp = ((Number) m.get("hp")).doubleValue();
                    long nodeId = ((Number) m.get("id")).longValue();
                    if (hp < 1) {
                        dirtyNodeMap.put(nodeId, m);
                    } else {
                        fullHpMap.put(nodeId, m);
                    }
                }
                List<Long> woundMonsterOnMap = new ArrayList<Long>();
                for (Long nId : actNpcNodeIds) {
                    if (dirtyNodeMap.containsKey(nId)) {
                        woundMonsterOnMap.add(nId);
                    }
                }
                for (Long nId : woundMonsterOnMap) {
                    dirtyNodeMap.remove(nId);
                }

                for (Long nId : dirtyNodeMap.keySet()) {
                    LoggerService.debug("refreshActNpcNode node:{},value:{} invalid", nId, JsonUtils.toString(dirtyNodeMap.get(nId)));
                    dbTool.getJdbcTemplate().execute("delete from " + ActivityNpcNodeInfo.EntryTableName + " where id = " + nId);
                }
                bossState.markCompleteInitialMonster();
                ActivityService.instance.update(bossState);

                for (Long nodeId : actNpcNodeIds) {
                    fullHpMap.remove(nodeId);
                }

                for (Map m : fullHpMap.values()) {
                    WorldLoader.instance.loadActivityNpcNode(m);
                }
            }

            int addCount = actNpcMaxCount - actNpcNodeIds.size();

            if (addCount > 0) {
                for (String rewardString : rewardStrings) {
                    String[] strs = rewardString.split(",");
                    if (strs.length != 3) {
                        continue;
                    }
                    int gid = Integer.parseInt(strs[0]);
                    int level = ConfUtil.getDataLevel(Integer.parseInt(strs[1]));
                    int prob = Integer.parseInt(strs[2]);
                    Reward reward = new Reward(gid, level, 1);
                    monsterPool.add(reward, prob);
                }
                if (monsterPool.isEmpty()) {
                    return;
                }

                List<Long> idList = new ArrayList<Long>(this.actNpcNodeIds);
                for (int i = 0; i < addCount; i++) {
                    Reward reward = monsterPool.get();
                    int gid = reward.getId();
                    int level = reward.getLevel();
                    int[][] postList = copyNodeIdListToPosList(idList);
                    long nodeId = getEmptyNodeId(gid, level, postList);
                    if (nodeId == 0) {
                        continue;
                    }
                    ActivityNpcNodeInfo nodeInfo = null;
                    try {
                        nodeInfo = NpcService.instance.createActivityNpcInfo(nodeId, gid, level, 1f);
                    } catch (Exception e) {
                        LoggerService.error("create random actNpc node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                        continue;
                    }
                    ActivityNPCNode node = MapNodeManager.getInstance().createActivityNpcNode(nodeId, gid, level, nodeInfo.getId(), nodeInfo.getLeftHp());
                    node.unSync();
                    node.commit();
                    RequestContext.removeCacheWorldEntity(node);
                    addedCount++;
                    idList.add(node.getId());
                }
                if (addedCount > 0) {
                    LoggerService.debug("created random activityNpc node, zone {} count {}", new Object[] { zoneId, addedCount });
                }
            }
        }

    }

    public void refreshNpc5Node() {
        WaterMonsterActivityConf activity = WaterMonsterActivityManager.instance.getCurrentActivity();
        if (activity == null) {
            List<Long> deleteList = new ArrayList<Long>();
            for (Long nid : this.waterMonsterNodeIds) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(nid);
                if (node.isNpc5() && !(node.isInBattle() || node.getAllTroops().size() > 0)) {
                    deleteList.add(nid);
                }
            }

            for (Long deleteId : deleteList) {
                WaterMonsterNode node = (WaterMonsterNode) MapNodeManager.getInstance().getMapNodeWrite(deleteId);
                NpcService.instance.deleteWaterMonster(node);
            }
            return;
        }
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Long> existWaterMonster = dbTool.getJdbcTemplate().queryForList("select node_id from " + WaterMonsterNodeInfo.EntryTableName, Long.class);

        List<Integer> data = ConfigManager.getInstance().getBigMapParamsConf().getWaterMonsters();
        int addedCount = 0;

        Map<Long, Integer> blockMap = Maps.newHashMap();
        Map<Long, Integer> gidMap = Maps.newHashMap();
        for (int i = 0; i < data.size() / 3; i++) {
            int left = data.get(i * 3);
            int top = data.get(i * 3 + 1);
            int type = data.get(i * 3 + 2) / 100;
            int levelConf = ConfUtil.getDataLevel(data.get(i * 3 + 2) % 100);
            int gid = GlobalType.mapNpc5.id();
            if (type == 1) {
                gid = GlobalType.mapNpc5_1.id();
            } else if (type == 2) {
                gid = GlobalType.mapNpc5_2.id();
            }

            List<Integer> levelList = waterMonsterLevelMap.get(levelConf);
            RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
            for (int l : levelList) {
                factory.add(l, 100);
            }
            int level = factory.get();

            long nodeId = MapNode.toId(left, top);
            if (existWaterMonster.contains(nodeId)) {
                continue;
            }
            if (isNodeContained(nodeId)) {
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                if (mapNode.isBlock()) {
                    blockMap.put(nodeId, level);
                    gidMap.put(nodeId, gid);
                }
            }
        }

        int leftSize = this.waterMonsterMaxCount - this.waterMonsterNodeIds.size();
        for (int i = 0; i < leftSize; i++) {
            if (blockMap.size() > 0) {
                RandomElementFactory<Long> facotry = new RandomElementFactory<Long>();
                for (long nodeId : blockMap.keySet()) {
                    facotry.add(nodeId, 1000);
                }
                long nodeId = facotry.get();
                int level = blockMap.get(nodeId);
                int gid = gidMap.get(nodeId);
                WaterMonsterNodeInfo nodeInfo = null;
                try {
                    nodeInfo = NpcService.instance.createWaterMonster(nodeId, gid, level, 1f, activity.getId());
                } catch (Exception e) {
                    LoggerService.error("create random npc5 node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, GlobalType.mapNpc5.id(), level);
                    continue;
                }
                WaterMonsterNode node = MapNodeManager.getInstance().createWaterMonsterNode(nodeId, gid, level, nodeInfo.getId(), 1f, activity.getId());
                node.unSync();
                node.commit();
                RequestContext.removeCacheWorldEntity(node);
                addedCount++;

                blockMap.remove(nodeId);
            }
        }

        if (addedCount > 0) {
            LoggerService.debug("created random npc5 node, zone {} count {}", new Object[] { zoneId, addedCount });
        }
    }

    private Map<Integer, Map<Integer, Integer>> probToCount(int total, String poolStr, Integer openLevel) {
        String[] arr = poolStr.split(";");
        Map<Integer, Map<Integer, Integer>> probMap = new HashMap<>();
        int totalProb = 0;
        for (String probStr : arr) {
            String[] strs = probStr.split(",");
            if (strs.length != 3) {
                continue;
            }
            int gid = Integer.parseInt(strs[0]);
            int level = ConfUtil.getDataLevel(Integer.parseInt(strs[1]));
            if (openLevel != null && openLevel.intValue() < level) {
                continue;
            }
            int prob = Integer.parseInt(strs[2]);
            totalProb += prob;
            probMap.computeIfAbsent(gid, k -> new HashMap<>()).put(level, prob);
        }
        Map<Integer, Map<Integer, Integer>> countMap = new HashMap<>();
        for (String weightStr : arr) {
            String[] strs = weightStr.split(",");
            if (strs.length != 3) {
                continue;
            }
            int gid = Integer.parseInt(strs[0]);
            int level = ConfUtil.getDataLevel(Integer.parseInt(strs[1]));
            if (openLevel != null && openLevel.intValue() < level) {
                continue;
            }
            int prob = Integer.parseInt(strs[2]);
            int count = (int) Math.round(((double) prob / totalProb) * total);
            countMap.computeIfAbsent(gid, k -> new HashMap<>()).put(level, count);
        }
        return countMap;
    }

    /**
     * 检查是否有超量的节点
     */
    public void checkNpc1Node() {
        int openMonsterLevel = NpcService.instance.getMaxOpenMonsterLevel();
        Map<Integer, Map<Integer, Integer>> countMap = probToCount(monsterMaxCount, monsterPoolString, openMonsterLevel);
        List<Long> nodeIds = new ArrayList<>();
        for (Entry<Integer, Map<Integer, Integer>> entry : countMap.entrySet()) {
            int gid = entry.getKey();
            Map<Integer, Integer> levelCountConf = entry.getValue();
            NodeTypeStat stat = this.nodeTypeStatMap.computeIfAbsent(gid, k -> new NodeTypeStat());
            Map<Integer, Integer> levelCountMap = stat.getLevelCountMapClone();
            levelCountConf.forEach((level, count) -> {
                if (levelCountMap.getOrDefault(level, 0) > count) {
                   nodeIds.addAll(stat.getNodeIdList(level));
                }
            });
        }
        List<Long> deleteList = new ArrayList<Long>();
        for (Long nid : nodeIds) {
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(nid);
            if (node.isNpc1() && !(node.isInBattle() || node.getAllTroops().size() > 0)) {
                deleteList.add(nid);
            }
        }
        for (Long deleteId : deleteList) {
            MapNode node = MapNodeManager.getInstance().getMapNodeWrite(deleteId);
            if (node.isNpc1()) {
                NpcService.instance.deleteNpcNode((NpcNode) node);
            }
        }
        if (deleteList.size() > 0) {
            LoggerService.debug("check over limit npc node! delete npc {}", deleteList.size());
        }
    }

    public void refreshNpc1Node() {
        int openMonsterLevel = NpcService.instance.getMaxOpenMonsterLevel();
        Map<Integer, Map<Integer, Integer>> countMap = probToCount(monsterMaxCount, monsterPoolString, openMonsterLevel);
        for (Entry<Integer, Map<Integer, Integer>> entry : countMap.entrySet()) {
            int gid = entry.getKey();
            Map<Integer, Integer> levelCountConf = entry.getValue();
            NodeTypeStat stat = this.nodeTypeStatMap.computeIfAbsent(gid, k->new NodeTypeStat());
            Map<Integer, Integer> levelCountMap = stat.getLevelCountMapClone();
            Map<Integer, Integer> addCountMap = new HashMap<>();
            levelCountConf.forEach((level, count) -> {
                int remain = levelCountMap.getOrDefault(level, 0);
                int needAdd = Math.max(count - remain, 0);
                for (int i = 0; i < needAdd; i++) {
                    long nodeId = getEmptyNodeId(gid, level);
                    if (nodeId == 0) {
                        continue;
                    }
                    NpcNodeInfo nodeInfo = null;
                    try {
                        nodeInfo = NpcService.instance.createNpcNodeInfo(nodeId, gid, level);
                    } catch (Exception e) {
                        LoggerService.error("create random npc1 node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                        continue;
                    }
                    NpcNode node = MapNodeManager.getInstance().createNpcNode(nodeId, gid, level, nodeInfo.getId());
                    node.unSync();
                    node.commit();
                    RequestContext.removeCacheWorldEntity(node);
                    addCountMap.put(level, addCountMap.getOrDefault(level, 0) + 1);
                }
            });
            LoggerService.debug("create random npc1 node zoneId {} gid {} add {} current {}", zoneId, gid, addCountMap.toString(), stat.getLevelCountMapClone().toString());
        }
    }

    public void refreshHalloweenNode() {
        VisitNpcActivityConf activity = VisitNpcActivityManager.instance.getCurrentActivity();
        if (activity == null || !activity.getBase().isValid()) {
            if (this.halloweenNodeIds != null) {
                List<Long> deleteList = Lists.newArrayList();
                for (Long nid : this.halloweenNodeIds) {
                    MapNode node = MapNodeManager.getInstance().getMapNodeRead(nid);
                    if (node.isHalloweenNpc()) {
                        deleteList.add(nid);
                    }
                }
                for (long nid : deleteList) {
                    MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nid);
                    node.delete();
                    node.unSync();
                    node.commit();
                }
            }
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<VisitNpcNodeInfo> infos = dbTool.findAll(VisitNpcNodeInfo.class);
            for (VisitNpcNodeInfo info : infos) {
                dbTool.delete(info);
            }
            return;
        }
        VisitNpcZoneConf conf = activity.getZones().get(this.zoneId);
        if (conf == null)
            return;
        String[] rewardStrings = conf.getEventNpcPool().split(";");
        RandomElementFactory<Reward> monsterPool = new RandomElementFactory<Reward>();
        for (String rewardString : rewardStrings) {
            String[] strs = rewardString.split(",");
            if (strs.length != 3) {
                continue;
            }
            int gid = Integer.parseInt(strs[0]);
            int level = ConfUtil.getDataLevel(Integer.parseInt(strs[1]));
            int prob = Integer.parseInt(strs[2]);
            Reward reward = new Reward(gid, level, 1);
            monsterPool.add(reward, prob);
        }
        if (monsterPool.isEmpty()) {
            return;
        }
        int addedCount = 0;
        int addCount = conf.getEventNpcCount() - halloweenNodeIds.size();
        for (int i = 0; i < addCount; i++) {
            Reward reward = monsterPool.get();
            int gid = reward.getId();
            int level = reward.getLevel();
            long nodeId = getEmptyNodeId(gid, level);
            if (nodeId == 0) {
                continue;
            }
            VisitNpcNodeInfo nodeInfo = null;
            try {
                nodeInfo = VisitNpcService.instance.createHalloweenNPCInfo(nodeId, gid, level, activity.getId());
            } catch (Exception e) {
                LoggerService.error("create halloween npc node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                continue;
            }
            HalloweenNode node = VisitNpcService.instance.createHalloweenNPCNode(nodeId, gid, level, nodeInfo.getId(), activity.getId());
            node.unSync();
            node.commit();
            RequestContext.removeCacheWorldEntity(node);
            addedCount++;
        }
        if (addedCount > 0) {
            LoggerService.debug("created halloween npc node, zone {} count {}", new Object[] { zoneId, addedCount });
        }
    }

    public void refreshNpc6Node() {
        Npc6ActivityConf activity = Npc6ActivityManager.instance.getCurrentActivity();
        if (activity == null || !activity.getBase().isValid()) {
            if (this.npc6NodeIds != null) {
                List<Long> deleteList = Lists.newArrayList();
                for (Long nid : this.npc6NodeIds) {
                    MapNode node = MapNodeManager.getInstance().getMapNodeRead(nid);
                    if (node.isNpc6()) {
                        deleteList.add(nid);
                    }
                }
                for (long nid : deleteList) {
                    MapNode node = MapNodeManager.getInstance().getMapNodeWrite(nid);
                    node.delete();
                    node.unSync();
                    node.commit();
                }
            }
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            List<Npc6NodeInfo> infos = dbTool.findAll(Npc6NodeInfo.class);
            for (Npc6NodeInfo info : infos) {
                dbTool.delete(info);
            }
            return;
        }
        Npc6ZoneConf conf = activity.getZones().get(this.zoneId);
        if (conf == null)
            return;
        String[] rewardStrings = conf.getEventNpcPool().split(";");
        RandomElementFactory<Reward> monsterPool = new RandomElementFactory<Reward>();
        for (String rewardString : rewardStrings) {
            String[] strs = rewardString.split(",");
            if (strs.length != 3) {
                continue;
            }
            int gid = Integer.parseInt(strs[0]);
            int level = ConfUtil.getDataLevel(Integer.parseInt(strs[1]));
            int prob = Integer.parseInt(strs[2]);
            Reward reward = new Reward(gid, level, 1);
            monsterPool.add(reward, prob);
        }
        if (monsterPool.isEmpty()) {
            return;
        }
        int addedCount = 0;
        int addCount = conf.getEventNpcCount() - this.npc6NodeIds.size();
        for (int i = 0; i < addCount; i++) {
            Reward reward = monsterPool.get();
            int gid = reward.getId();
            int level = reward.getLevel();
            long nodeId = getEmptyNodeId(gid, level);
            if (nodeId == 0) {
                continue;
            }
            Npc6NodeInfo nodeInfo = null;
            try {
                nodeInfo = Npc6ActivityService.instance.createNPC6NodeInfo(nodeId, gid, level, activity.getId());
            } catch (Exception e) {
                LoggerService.error("create npc6 node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                continue;
            }
            Npc6Node node = Npc6ActivityService.instance.createNPC6Node(nodeId, gid, level, nodeInfo.getId(), activity.getId());
            node.unSync();
            node.commit();
            RequestContext.removeCacheWorldEntity(node);
            addedCount++;
        }
        if (addedCount > 0) {
            LoggerService.debug("created npc6 node, zone {} count {}", new Object[] { zoneId, addedCount });
        }
    }

    boolean isOpenStoneNode() {
        return CityService.instance.getCityLevelCount(14) >= 5;
    }

    boolean isOpenIronNode() {
        return CityService.instance.getCityLevelCount(19) >= 5;
    }

    public Reward getRandomSuperResourceNode(long nodeId) {
        if (getResourceRandomPool(true,nodeId).isEmpty()) {
            return null;
        } else {
            return getResourceRandomPool(true,nodeId).get();
        }
    }
    
    
    /**
     * nodeId 为了刷新的时候根据联盟人数增加权重变化
     * @param superResource
     * @param nodeId
     * @return
     */
    RandomElementFactory<Reward> getResourceRandomPool(boolean superResource,long nodeId) {
        WorldStage stage = WorldStageManager.getInstance().getStageRead();
        
        boolean openStoneNode = isOpenStoneNode();
        boolean openIronNode = isOpenIronNode();
        boolean openSuperRareEarth = stage.getStageLevel() >= GlobalConf.instance.getOreCountToOreCount2Stage();

        String rewardConfigStr;
        if (superResource) {
            rewardConfigStr = superResourcePoolString;
        } else {
            
            if (stage.getStageLevel() >= GlobalConf.instance.getOreCountToOreCount2Stage()) {
                rewardConfigStr = resourcePoolString2;
            } else {
                rewardConfigStr = resourcePoolString;
            }            
        }
        String[] rewardStrings = rewardConfigStr.split(";");;
        RandomElementFactory<Reward> resourcePool = new RandomElementFactory<Reward>();
        for (String rewardString : rewardStrings) {
            if (StringUtils.isEmpty(rewardString)) {
                continue;
            }
            String[] strs = rewardString.split(",");
            if (strs.length != 3) {
                continue;
            }
            int gid = Integer.parseInt(strs[0]);
            int level = Integer.parseInt(strs[1]);
            if (superResource) {
                if (!openStoneNode && GlobalType.mapAdvanceIronMine.getId() == gid) {
                    continue;
                }
                if ((!openIronNode || !openSuperRareEarth) && GlobalType.mapAdvanceRareEarthMine.getId() == gid) {
                    continue;
                }
            } else {
                if (!openStoneNode && GlobalType.mapIronMine.getId() == gid) {
                    continue;
                }
                if (!openIronNode && GlobalType.mapRareEarthMine.getId() == gid) {
                    continue;
                }
            }
            int prob = (int) (Integer.parseInt(strs[2]) * KingdomService.instance.getKingdomResourceBuff(gid));
            if(gid == GlobalType.mapAdvanceIronMine.getId() || gid == GlobalType.mapAdvanceRareEarthMine.getId() && nodeId > 0){
                List<Long> allianceIds = TerritoryManager.instance.getAllianceIdsOfMapNode(nodeId, false);
                int limitLevel = 0;
                List<Integer> limitLevelList = Lists.newArrayList();
                List<Float> weightRatioList = Lists.newArrayList();
                if(gid == GlobalType.mapAdvanceIronMine.getId()){
                    limitLevel = GlobalConf.instance.getBigIronMineRefRefreshReductionLevel();
                    limitLevelList = GlobalConf.instance.getBigIronMineRefRefreshReductionPeople();
                    weightRatioList = GlobalConf.instance.getBigIronMineRefRefreshReductionratio();
                }else {
                    limitLevel = GlobalConf.instance.getBigStoneMineRefRefreshReductionLevel();
                    limitLevelList = GlobalConf.instance.getBigStoneMineRefRefreshReductionPeople();
                    weightRatioList = GlobalConf.instance.getBigStoneMineRefRefreshReductionratio();
                }
                if(allianceIds.size() > 0){
                    long nodeOwner = allianceIds.get(0);
                    int memberCount = AllianceService.instance.getAllianceMembers(allianceIds.get(0)).size();
                    for(long allianceId : allianceIds){
                        int count = AllianceService.instance.getAllianceMembers(allianceId).size();
                        if(count > memberCount){
                            nodeOwner = allianceId;
                            memberCount = count;
                        }
                    }
                    int allianceMemberCount = AllianceService.instance.getAllianceMemberLevelCount(nodeOwner, limitLevel);
                    float ratio = 1;
                    int j = -1;
                    for(int i = 0; i<limitLevelList.size();i++){
                        if(allianceMemberCount > limitLevelList.get(i)){
                            j = i;
                        }
                    }
                    if(j + 1 >= limitLevelList.size()){
                        ratio = 1;
                    }else {
                        ratio = weightRatioList.get(j+1);
                    }
                    prob = (int)(prob * ratio);
                    LoggerService.debug("refresh superResource gid {},allianceId {} allianceMemberCount {}, nodeId {} ,ratio {}", new Object[] { gid,nodeOwner, allianceMemberCount, nodeId ,ratio});
                }
            }
            Reward reward = new Reward(gid, ConfUtil.getDataLevel(level), 1);
            resourcePool.add(reward, prob);
        }
        return resourcePool;
    }

    public void addResourceNode(boolean superResource) {
        if (StringUtils.isEmpty(superResourcePoolString) && superResource) {
            return;
        }
        RandomElementFactory<Reward> resourcePool = getResourceRandomPool(superResource,0);
        if (resourcePool.isEmpty()) {
            return;
        }
        int addedCount = 0;
        int addCount = 0;
        if (superResource) {
            addCount = superResourceMaxCount - superResourceNodeIds.size();
        } else {
            WorldStage stage = WorldStageManager.getInstance().getStageRead();
            if (stage.getStageLevel() >= GlobalConf.instance.getOreCountToOreCount2Stage()) {
                addCount = resourceMaxCount2 - resourceNodeIds.size();
            } else {
                addCount = resourceMaxCount - resourceNodeIds.size();
            }
        }

        if (addCount > 0) {
            List<Long> idList = null;
            if (superResource) {
                idList = new ArrayList<Long>(this.superResourceNodeIds);
            }

            for (int i = 0; i < addCount; i++) {
                Reward reward = resourcePool.get();
                int gid = reward.getId();
                int level = reward.getLevel();
                long nodeId = 0;
                if (superResource) {
                    int[][] postList = copyNodeIdListToPosList(idList);
                    nodeId = getEmptyNodeId(gid, level, postList);
                } else {
                    nodeId = getEmptyNodeId(gid, level);
                }
                if (nodeId == 0) {
                    continue;
                }
                ResourceNodeInfo nodeInfo = null;
                try {
                    nodeInfo = FarmService.instance.createResourceNodeInfo(nodeId, gid, level);
                } catch (Exception e) {
                    LoggerService.error("create random resource node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                    continue;
                }
                ResourceNode node = MapNodeManager.getInstance().createResourceNode(nodeId, gid, level, nodeInfo.getId());
                node.unSync();
                node.commit();
                RequestContext.removeCacheWorldEntity(node);
                addedCount++;
                if (superResource) {
                    idList.add(node.getId());
                }
            }
            if (addedCount > 0) {
                LoggerService.debug("created random {} resource node, zone {} count {}", new Object[] { superResource ? "super" : "", zoneId, addedCount });
            }
        }
    }
    
    public void refreshBuffBuildingNode() {
        if (StringUtils.isEmpty(buffBuildingPoolString)) {
            return;
        }
        String[] rewardStrings = buffBuildingPoolString.split(";");
        RandomElementFactory<Reward> buffBuildingPool = new RandomElementFactory<Reward>();
        for (String rewardString : rewardStrings) {
            String[] strs = rewardString.split(",");
            if (strs.length != 3) {
                continue;
            }
            int gid = Integer.parseInt(strs[0]);
            int level = ConfUtil.getDataLevel(Integer.parseInt(strs[1]));
            int prob = Integer.parseInt(strs[2]);
            Reward reward = new Reward(gid, level, 1);
            buffBuildingPool.add(reward, prob);
        }
        if (buffBuildingPool.isEmpty()) {
            return;
        }
        int addCount = buffBuildingMaxCount - buffBuildingNodeIds.size();
        if (addCount > 0) {
            int addedCount = 0;
            List<Long> idList = new ArrayList<Long>(buffBuildingNodeIds);
            for (int i = 0; i < addCount; i++) {
                Reward reward = buffBuildingPool.get();
                int gid = reward.getId();
                int level = reward.getLevel();
                int[][] postList = copyNodeIdListToPosList(idList);
                long nodeId = getEmptyNodeId(gid, level, postList);
                if (nodeId == 0) {
                    continue;
                }
                BuffBuildingNodeInfo nodeInfo = null;
                try {
                    nodeInfo = NpcService.instance.createBuffBuildingNodeInfo(nodeId, gid, level);
                } catch (Exception e) {
                    LoggerService.error("create random buffBuilding node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                    continue;
                }
                BuffBuildingNode node = MapNodeManager.getInstance().createBuffBuildingNode(nodeId, gid, level, nodeInfo.getId());
                node.unSync();
                node.commit();
                RequestContext.removeCacheWorldEntity(node);
                addedCount++;
                idList.add(node.getId());
            }

            LoggerService.debug("created random buffBuilding node, zone {} count {}", new Object[] { zoneId, addedCount });
        }
    }

    public void refreshHighEnergeOreNode() {
        int addCount = highEnergeOreMaxCount - highEnergeOreNodeIds.size();
        if (addCount > 0) {
            int addedCount = 0;
            List<Long> idList = new ArrayList<Long>(highEnergeOreNodeIds);
            for (int i = 0; i < addCount; i++) {
                int gid = GlobalType.mapHighEnergeOreMine.id();
                int level = 0;
                int[][] postList = copyNodeIdListToPosList(idList);
                long nodeId = getEmptyNodeId(gid, level, postList);
                if (nodeId == 0) {
                    continue;
                }

                HighEnergeOreNodeInfo nodeInfo = null;
                try {
                    nodeInfo = FarmService.instance.createHighEnergeOreInfo(nodeId);
                } catch (Exception e) {
                    LoggerService.error("create high energe ore node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                    continue;
                }
                
                HighEnergeOreNode node = MapNodeManager.getInstance().createHighEnergeOreNode(nodeId, gid, nodeInfo.getId());
                node.unSync();
                node.commit();
                RequestContext.removeCacheWorldEntity(node);
                addedCount++;
                idList.add(node.getId());
            }
            LoggerService.debug("created high energe ore node, zone {} count {}", new Object[] { zoneId, addedCount });
        }
    }

    public long getRandomNodeId() {
        int x = MapNode.idToX(centerPos);
        int y = MapNode.idToY(centerPos);
        int left1 = Math.max(x - maxRange, 0);
        int left2 = Math.max(x - minRange, left1);
        int top1 = Math.max(y - maxRange, 0);
        int top2 = Math.max(y - minRange, top1);
        Rect rect1 = new Rect(left1, top1, left2, y);
        Rect rect2 = new Rect(left2, top1, x, top2);
        RandomElementFactory<Rect> randomElements = new RandomElementFactory<Rect>();
        randomElements.add(rect1, (int) rect1.getArea());
        randomElements.add(rect2, (int) rect2.getArea());
        Rect rect = randomElements.get();

        int retX = (int) (rect.left + (int) (Math.random() * (rect.right - rect.left)));
        int retY = (int) (rect.top + (int) (Math.random() * (rect.bottom - rect.top)));

        if (Math.random() > 0.5f) {
            retX = Math.min(Math.max(0, 2 * x - retX), WorldMapManager.instance.getMapWidth() - 1);
        }
        if (Math.random() > 0.5f) {
            retY = Math.min(Math.max(0, 2 * y - retY), WorldMapManager.instance.getMapHeight() - 1);
        }

        return MapNode.toId(retX, retY);
    }

    public boolean isNodeContained(long nodeId) {
        if(isNodeInChildRegion(nodeId)){
            return false;
        }
        return isNodeInRegionRect(nodeId);
    }
    
    /**
     * 是否在区域范围内 也有可能在子区域内
     * 
     * @param nodeId
     * @return
     */
    public boolean isNodeInRegionRect(long nodeId){
        int x = MapNode.idToX(nodeId);
        int y = MapNode.idToY(nodeId);

        int centerX = MapNode.idToX(centerPos);
        int centerY = MapNode.idToY(centerPos);
        if (x > centerX) {
            x = 2 * centerX - x;
        }
        if (y > centerY) {
            y = 2 * centerY - y;
        }

        int left1 = Math.max(centerX - maxRange, 0);
        int left2 = Math.max(centerX - minRange, left1);
        int top1 = Math.max(centerY - maxRange, 0);
        int top2 = Math.max(centerY - minRange, top1);

        Rect rect1 = new Rect(left1, top1, left2, centerY);
        Rect rect2 = new Rect(left2, top1, centerX, top2);
        return (rect1.isIntersect(x, y) || rect2.isIntersect(x, y));
    }

    public void addResourceNode(long nodeId) {
        resourceNodeIds.add(nodeId);
    }

    public void removeResourceNode(long nodeId) {
        resourceNodeIds.remove(nodeId);
    }

    public void addMonsterNode(long nodeId) {
        monsterNodeIds.add(nodeId);
    }
    
    public void addBuffBuildingNode(long nodeId){
    	buffBuildingNodeIds.add(nodeId);
    }
    
    public void removeBuffBuildingNode(long nodeId){
        buffBuildingNodeIds.remove(nodeId);
    }

    public void removeMonsterNode(long nodeId) {
        monsterNodeIds.remove(nodeId);
    }

    public void addRelicNode(long nodeId) {
        relicNodeIds.add(nodeId);
    }

    public void removeRelicNode(long nodeId) {
        relicNodeIds.remove(nodeId);
    }

    public void setResourcePoolString(String resourcePoolString) {
        this.resourcePoolString = resourcePoolString;
    }

    public void setMonsterPoolString(String monsterPoolString) {
        this.monsterPoolString = monsterPoolString;
    }

    public void setResourceMaxCount(int resourceMaxCount) {
        this.resourceMaxCount = resourceMaxCount;
    }

    public void setMonsterMaxCount(int monsterMaxCount) {
        this.monsterMaxCount = monsterMaxCount;
    }

    public void setRelicMaxCount(int relicMaxCount) {
        this.relicMaxCount = relicMaxCount;
    }

    public void setSuperResourceMaxCount(int superResourceMaxCount) {
        this.superResourceMaxCount = superResourceMaxCount;
    }

    public void setSuperResourcePoolString(String superResourcePoolString) {
        this.superResourcePoolString = superResourcePoolString;
    }

    public void setMaxActivityMonsterCount(int maxCount) {
        this.actNpcMaxCount = maxCount;
    }

    public void setActivityMonsterPool(String[] monsterPool) {
        this.actMonsterPoolStrings = monsterPool;
    }

    public void setResourceMaxCount2(int resourceMaxCount2) {
        this.resourceMaxCount2 = resourceMaxCount2;
    }

    public void setResourcePoolString2(String resourcePoolString2) {
        this.resourcePoolString2 = resourcePoolString2;
    }
    
    public void setBuffBuildingMaxCount(int buffBuildingMaxCount) {
        this.buffBuildingMaxCount = buffBuildingMaxCount;
    }

    public void setBuffBuildingPoolString(String buffBuildingPoolString) {
        this.buffBuildingPoolString = buffBuildingPoolString;
    }

    public void removeSuperResourceNode(long nodeId) {
        superResourceNodeIds.remove(nodeId);
    }

    public void addSuperResourceNode(long nodeId) {
        superResourceNodeIds.add(nodeId);
    }

    public void addActMonsterNode(long nodeId) {
        actNpcNodeIds.add(nodeId);
    }

    public void removeActMonsterNode(long nodeId) {
        actNpcNodeIds.remove(nodeId);
    }

    public void addHalloweenNode(long nodeId) {
        this.halloweenNodeIds.add(nodeId);
    }

    public void removeHalloweenNode(long nodeId) {
        this.halloweenNodeIds.remove(nodeId);
    }

    public void addWaterMonsterNode(long nodeId) {
        this.waterMonsterNodeIds.add(nodeId);
    }

    public void removeWaterMonsterNode(long nodeId) {
        this.waterMonsterNodeIds.remove(nodeId);
    }

    public WorldMapRegion setWaterMonsterMaxCount(int waterMonsterMaxCount) {
        this.waterMonsterMaxCount = waterMonsterMaxCount;
        return this;
    }

    public void addHighEnergeOreNode(long nodeId) {
        this.highEnergeOreNodeIds.add(nodeId);
    }

    public void removeHighEnergeOreNode(long nodeId) {
        this.highEnergeOreNodeIds.remove(nodeId);
    }

    public int getHighEnergeOreMaxCount() {
        return highEnergeOreMaxCount;
    }

    public void setHighEnergeOreMaxCount(int highEnergeOreMaxCount) {
        this.highEnergeOreMaxCount = highEnergeOreMaxCount;
    }

    public void addNpc6Node(long nodeId) {
        this.npc6NodeIds.add(nodeId);
    }

    public void removeNpc6Node(long nodeId) {
        this.npc6NodeIds.remove(nodeId);
    }

    public void addSummonMonsterNode(long nodeId) {
        this.summonMonsterNodeIds.add(nodeId);
    }

    public void removeSummonMonsterNode(long nodeId) {
        this.summonMonsterNodeIds.remove(nodeId);
    }

    public static SummonMonsterNodeInfo createSummonMonsterNode(long nodeId, int gid, int level, long summonUser, long summonAlliance) {
        SummonMonsterNodeInfo nodeInfo = null;
        try {
            nodeInfo = AllianceSummonService.instance.createSummonNode(nodeId, gid, level, 1f, summonUser, summonAlliance);
        } catch (Exception e) {
            LoggerService.error("create random npc7 node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
            return nodeInfo;
        }
        SummonMonsterNode node = MapNodeManager.getInstance().createSummonMonsterNode(nodeId, gid, level, nodeInfo.getId(), 1f, summonUser, summonAlliance, nodeInfo.getSummonTime());
        node.unSync();
        node.commit();
        RequestContext.removeCacheWorldEntity(node);
        return nodeInfo;
    }

    public void addTreasureNode(long nodeId) {
        this.treasureNodeIds.add(nodeId);
    }

    public void removeTreasureNode(long nodeId) {
        this.treasureNodeIds.remove(nodeId);
    }

    public static TreasureNodeInfo createTreasureNode(long nodeId, int gid, int level, long summonUser, long summonAlliance) {
        TreasureNodeInfo nodeInfo = null;
        try {
            nodeInfo = TreasureService.instance.createTreasuerNode(nodeId, gid, level, summonUser, summonAlliance, 0);
        } catch (Exception e) {
            LoggerService.error("create treasure node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
            return nodeInfo;
        }
        TreasureNode node = MapNodeManager.getInstance().createTreasureNode(nodeId, gid, level, nodeInfo.getId(), summonUser, nodeInfo.getAllianceId(), nodeInfo.getSummonTime());
        node.unSync();
        node.commit();
        RequestContext.removeCacheWorldEntity(node);
        return nodeInfo;
    }

    public void addPveChapterNode(long nodeId) {
        this.pveChapterNodeIds.add(nodeId);
    }

    public void removePveChapterNode(long nodeId) {
        this.pveChapterNodeIds.remove(nodeId);
    }
    
    public static NpcNodeInfo createNpc1Node(long nodeId, int gid, int level, boolean needLog) {
        NpcNodeInfo nodeInfo = null;
        try {
            nodeInfo = NpcService.instance.createNpcNodeInfo(nodeId, gid, level);
        } catch (Exception e) {
            if (needLog) {
                LoggerService.error("create random npc1 node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
            }
            return null;
        }
        NpcNode node = MapNodeManager.getInstance().createNpcNode(nodeId, gid, level, nodeInfo.getId());
        node.unSync();
        node.commit();
        RequestContext.removeCacheWorldEntity(node);
        return nodeInfo;
    }
    
    public static PveChapterNodeInfo createPveChapterNode(long nodeId, int gid, int level, long userId) {
        PveChapterNodeInfo nodeInfo = null;
        try {
            nodeInfo = UserPveChapterService.instance.createPveNode(nodeId, gid, level, userId);
        } catch (Exception e) {
            LoggerService.error("create pve chapter node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
            return nodeInfo;
        }
        PveChapterNode node = MapNodeManager.getInstance().createPveChapterNode(nodeId, gid, level, nodeInfo.getId());
        node.unSync();
        node.commit();
        RequestContext.removeCacheWorldEntity(node);
        return nodeInfo;
    }

    public int getWorldStage() {
        return worldStage;
    }

    public List<String> testViewRegionNodeInfo() {
        List<String> r = new ArrayList<String>();
        r.add("区域" + this.zoneId + " 中有" + monsterNodeIds.size() + " 个怪物节点!");
        r.add("区域" + this.zoneId + " 中有" + resourceNodeIds.size() + " 个普通矿节点!");
        r.add("区域" + this.zoneId + " 中有" + superResourceNodeIds.size() + " 个超级矿节点! 其中有 " + testStatNeighborCount(superResourceNodeIds) + "个相邻节点");
        r.add("区域" + this.zoneId + " 中有" + relicNodeIds.size() + " 个遗迹节点! 其中有 " + testStatNeighborCount(relicNodeIds) + "个相邻节点");
        r.add("区域" + this.zoneId + " 中有" + actNpcNodeIds.size() + " 个活动怪物节点! 其中有 " + testStatNeighborCount(actNpcNodeIds) + "个相邻节点");
        r.add("区域" + this.zoneId + " 中有" + buffBuildingNodeIds.size() + " 个buff建筑节点! 其中有 " + testStatNeighborCount(buffBuildingNodeIds) + "个相邻节点");
        return r;
    }

    public List<String> testViewRegionArtifactBossProbInfo() {
        boolean valid = true;
        ArtifactBossActivityConf actConf = ArtifactBossActivityManager.instance.getCurrentActivity();
        if (actConf == null) {
            valid = false;
        }
        ArtifactBossAct act = null;
        ArtifactBossPoolConf poolConf = null;
        if (valid) {
            long bossWeek = ArtifactBossService.instance.getCurBossWeek();
            act = ArtifactBossService.instance.findArtifactBossAct(actConf.getId(), bossWeek);
            valid = (act != null) && act.isValid() && (act.getTodayGid() > 0);
        }
        if (valid) {
            poolConf = actConf.getArtifactBossPoolConf(act.getDiff(), this.zoneId);
            valid = poolConf != null;
        }

        List<String> r = new ArrayList<String>();
        r.add("区域 " + this.zoneId);
        if (valid) {
            int gid = act.getTodayGid();
            int addCount = poolConf.getMonsterCount() - this.artifactBossNodeIds.size();
            RandomElementFactory<Integer> randomFactory = poolConf.createBossLevelRandomFactory(artifactBossKillStats.getValidKillMap());
            r.add("当前神器怪物的gid是:" + gid);
            r.add("区域配置怪物数:" + poolConf.getMonsterCount() + "    区域当前怪物数:" + this.artifactBossNodeIds.size() + " 是否需要新增加怪物:" + addCount);
            r.add("最新一次概率刷新时间  " + new Date(this.artifactBossKillStats.getLastRefreshTime()));
            r.add("实时击杀数" + JsonUtils.toString(this.artifactBossKillStats.getCurrentkillMap()));
            r.add("当前概率计算的击杀数" + JsonUtils.toString(this.artifactBossKillStats.getValidKillMap()));
            r.add("怪物随机概率数据:" + randomFactory.toString());

        } else {
            r.add("本区域找不到刷新数据!");
        }
        r.add("");
        return r;
    }

    private int[][] copyNodeIdListToPosList(List<Long> ids) {
        Long[] idList = ids.toArray(new Long[0]);
        int[][] posList = new int[idList.length][2];
        for (int i = 0; i < idList.length; ++i) {
            posList[i][0] = MapNode.idToX(idList[i]);
            posList[i][1] = MapNode.idToY(idList[i]);
        }
        return posList;

    }
    private int testStatNeighborCount(List<Long> ids) {
        int[][] posList = copyNodeIdListToPosList(ids);

        int count = 0;
        for (int i = 0; i < posList.length; ++i) {
            if (hasNeighborNode(posList[i][0], posList[i][1], posList, 2, 2, false)) {
                count++;
            }
        }
        return count;
    }

    private boolean hasNeighborNode(int x, int y, int[][] posList, int nodeSize, int distance, boolean checkSameNode) {
        int left = Math.max(0, x - distance);
        int top = Math.max(0, y - distance);
        int right = Math.min(WorldMapManager.instance.getMapWidth(), x + nodeSize + distance);
        
        int x1 = left;
        int y1 = top;
        int newSize = right - left;

        for (int[] pos : posList) {
            int x2 = pos[0];
            int y2 = pos[1];
            if (checkSameNode || x2 != x || y2 != y) {
                //两个正方形区域重叠的简单算法
                //正方形1： (x1,y1)为左上角坐标，长度为newSize
                //正方形2： (x2,y2)为左上角坐标，长度为nodeSize
                boolean intersectX = ((x1 <= x2) && (x1 + newSize > x2)) || ((x1 > x2) && (x2 + nodeSize > x1));
                boolean intersectY = ((y1 <= y2) && (y1 + newSize > y2)) || ((y1 > y2) && (y2 + nodeSize > y1));
                if (intersectX && intersectY) {
                    return true;
                }
            }
        }
        return false;
    }

    public void addArtifactBossNode(long nodeId) {
        this.artifactBossNodeIds.add(nodeId);
    }

    public void removeArtifactBossNode(long nodeId) {
        this.artifactBossNodeIds.remove(nodeId);
    }

    public void refreshArtifactBossNode() {
        boolean valid = true;
        ArtifactBossActivityConf actConf = ArtifactBossActivityManager.instance.getCurrentActivity();
        if (actConf == null) {
            valid = false;
        }
        ArtifactBossAct act = null;
        ArtifactBossPoolConf poolConf = null;
        if (valid) {
            long bossWeek = ArtifactBossService.instance.getCurBossWeek();
            act = ArtifactBossService.instance.findArtifactBossAct(actConf.getId(), bossWeek);
            valid = (act != null) && act.isValid() && (act.getTodayGid() > 0);
        }
        if (valid) {
            poolConf = actConf.getArtifactBossPoolConf(act.getDiff(), this.zoneId);
            valid = poolConf != null;
        }

        if (valid) {
            int addCount = poolConf.getMonsterCount() - this.artifactBossNodeIds.size();
            int gid = act.getTodayGid();
            artifactBossKillStats.checkActivity(actConf.getId() + "_" + act.getId() + "_" + gid, false);
            if (addCount > 0) {
                RandomElementFactory<Integer> randomFactory = poolConf.createBossLevelRandomFactory(artifactBossKillStats.getValidKillMap());
                int addedCount = 0;
                for (int i = 0; i < addCount; i++) {
                    int level = randomFactory.get();
                    long nodeId = getEmptyNodeId(gid, level);
                    if (nodeId == 0) {
                        continue;
                    }
                    ArtifactBossNodeInfo nodeInfo = null;
                    try {
                        nodeInfo = ArtifactBossService.instance.createArtifactBossNode(nodeId, gid, level, actConf.getId());
                    } catch (Exception e) {
                        LoggerService.error("create artifact boss node failed, message {}, nodeId {}, gid {}, level {}", e.getMessage(), nodeId, gid, level);
                        continue;
                    }
                    ArtifactBossNode node = MapNodeManager.getInstance().createArtifactBossNode(nodeId, gid, level, nodeInfo.getId(), nodeInfo.getActivityId());
                    node.unSync();
                    node.commit();
                    RequestContext.removeCacheWorldEntity(node);
                    addedCount++;
                }
                if (addedCount > 0) {
                    LoggerService.debug("created artifact boss node, zone {} count {}", new Object[] { zoneId, addedCount });
                }
            }
        } else if (artifactBossNodeIds.size() > 0) {
            LoggerService.debug("prepare clear ArtifactBossNode in region! count={}", artifactBossNodeIds.size());
            // 从地图上清空活动野怪
            List<Long> deleteList = new ArrayList<Long>();
            for (Long nid : artifactBossNodeIds) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(nid);
                if (node.isArtifactBoss() && !(node.isInBattle() || node.getAllTroops().size() > 0)) {
                    deleteList.add(nid);
                }
            }

            for (Long deleteId : deleteList) {
                MapNode node = MapNodeManager.getInstance().getMapNodeWrite(deleteId);
                if (node.isArtifactBoss()) {
                    ArtifactBossService.instance.deleteArtifactBossNode((ArtifactBossNode) node);
                }
            }
        }
    }

    public void addArtifactBossKill(int level, int count) {
        artifactBossKillStats.addKillCount(level, count);
    }

    public void testSetArtifactBossRefreshTime(long t) {
        artifactBossKillStats.setLastRefreshTime(t);
    }
    
    public List<Long> getMonsterNodeIds() {
        return Lists.newArrayList(monsterNodeIds);
    }

    public void addNodeInfo(int gid, long nodeId, int level) {
        this.nodeTypeStatMap.computeIfAbsent(gid, k->new NodeTypeStat()).addNode(nodeId, level);
    }

    public void removeNodeInfo(int gid, long nodeId) {
        this.nodeTypeStatMap.computeIfAbsent(gid, k->new NodeTypeStat()).removeNode(nodeId);
    }
    
}
