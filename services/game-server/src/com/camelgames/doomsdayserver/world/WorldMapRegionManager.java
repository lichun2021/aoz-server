package com.camelgames.doomsdayserver.world;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.ActivityMonsterState;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.Sheet;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class WorldMapRegionManager {

    List<WorldMapRegion> regions = new ArrayList<WorldMapRegion>();
    public static WorldMapRegionManager instance;
    private int allRegionOpenStage = 0; //所有区域都已经开放的世界阶段

    /**
     * 活动怪的gid列表 下标是相关活动的阶段，和开服天数有关系
     */
    private List<Integer> activityMonsterGids;

    public WorldMapRegionManager() {
        instance = this;
    }

    public int getCurrentActivityMonsterGid() {
        ActivityMonsterState bossState = ActivityService.instance.getCurrentActivityBossState();
        if (bossState == null) {
            return 0;
        }
        int index = ActivityService.instance.getMonsterPoolIndex(bossState.getStartTime());
        return index < activityMonsterGids.size() ? activityMonsterGids.get(index) : 0;
    }

    public void loadRegions() {
        Sheet sheet = XMLConfigLoader.getMapRegionConfData();

        for (Row row : sheet.getRows()) {
            WorldMapRegion region = new WorldMapRegion(row);
            regions.add(region);
            if(region.blackLand == 1){
            	WorldMapManager.instance.specialBlackLandMap.put(region.getZoneId(), region);
            }
            if (region.getWorldStage() > allRegionOpenStage) {
                allRegionOpenStage = region.getWorldStage();
            }
        }

        sheet = XMLConfigLoader.getMapRandomNodeConfData();
        activityMonsterGids = null;
        for (Row row : sheet.getRows()) {
            int zoneId = row.getCellByName("zoneId").getInt();
            int resourceCount = row.getCellByName("oreCount").getInt();
            String resourcePool = row.getCellByName("orePool").getString();
            int resourceCount2 = row.getCellByName("oreCount2").getInt();
            String resourcePool2 = row.getCellByName("orePool2").getString();
            int monsterCount = row.getCellByName("monsterCount").getInt();
            String monsterPool = row.getCellByName("monsterPool").getString();
            int superResourceCount = row.getCellByName("bigoreCount").getInt();
            String superResourcePool = row.getCellByName("bigorePool").getString();
            int relicsMaxCount = row.getCellByName("relicsCount").getInt(0);
            int activityMonsterMaxCount = row.getInt("eventmonsterCount");
            List<String> monsterPoolList = Lists.newArrayList();
            monsterPoolList.add(row.getString("eventmonsterPool"));
            for (int index = 1;; index++) {
                String poolStr = row.getString("eventmonsterPool" + index, null);
                if (StringUtils.isEmpty(poolStr)) {
                    break;
                }
                monsterPoolList.add(poolStr);
            }

            List<Integer> monsterGidList = computeMonsterGidList(monsterPoolList);
            if (activityMonsterGids == null) {
                activityMonsterGids = monsterGidList;
            } else {
                Assertion.isTrue(combineMonsterGids(monsterGidList), "activity monster config error! old gids=%s, new gids=%s, new zoneid=%d",
                        JsonUtils.toString(activityMonsterGids), JsonUtils.toString(monsterGidList), zoneId);
            }
            int waterMonsterMaxCount = row.getInt("waterMonsterCount");
            int buffBuildingMaxCount = row.getInt("buffCount");
            String buffBuildingPoolString = row.getString("buffPool");

            WorldMapRegion region = null;
            for (WorldMapRegion item : regions) {
                if (item.getZoneId() == zoneId) {
                    region = item;
                    break;
                }
            }
            region.setMonsterMaxCount(monsterCount);
            region.setResourceMaxCount(resourceCount);
            region.setResourceMaxCount2(resourceCount2);
            region.setMonsterPoolString(monsterPool);
            region.setResourcePoolString(resourcePool);
            region.setResourcePoolString2(resourcePool2);
            region.setSuperResourceMaxCount(superResourceCount);
            region.setSuperResourcePoolString(superResourcePool);
            region.setRelicMaxCount(relicsMaxCount);
            region.setMaxActivityMonsterCount(activityMonsterMaxCount);
            region.setActivityMonsterPool(monsterPoolList.toArray(new String[0]));
            region.setWaterMonsterMaxCount(waterMonsterMaxCount);
            region.setBuffBuildingMaxCount(buffBuildingMaxCount);
            region.setBuffBuildingPoolString(buffBuildingPoolString);
            region.setHighEnergeOreMaxCount(row.getInt("highEnergeOreCount"));
        }

    }

    private boolean combineMonsterGids(List<Integer> newMonsterGidList) {
        for (int i = 0; i < Math.min(newMonsterGidList.size(), this.activityMonsterGids.size()); ++i) {
            int oldGid = activityMonsterGids.get(i);
            int newGid = newMonsterGidList.get(i);
            if (oldGid > 0 && newGid > 0 && oldGid != newGid) {
                return false;
            }
            if (oldGid == 0 && newGid > 0) {
                this.activityMonsterGids.set(i, newGid);
            }
        }
        if (newMonsterGidList.size() > activityMonsterGids.size()) {
            activityMonsterGids.addAll(newMonsterGidList.subList(activityMonsterGids.size(), newMonsterGidList.size()));
        }
        return true;
    }

    private List<Integer> computeMonsterGidList(List<String> monsterPoolList) {
        List<Integer> list = new ArrayList<>();
        for (String s : monsterPoolList) {
            if (StringUtils.isEmpty(s) || "0".equals(s)) {
                list.add(0);
            } else {
                int gid = 0;
                //格式是 gid, level, ratio; gid, level, ratio; ....
                for (String ss : s.split(";")) {
                    int newGid = Integer.parseInt(ss.split(",")[0]);
                    if (gid == 0) {
                        gid = newGid;
                    } else {
                        Assertion.isTrue(gid == newGid, "activity monster config error! multi gid found! poolstr=%s", JsonUtils.toString(monsterPoolList));
                    }
                }
                list.add(gid);
            }
        }
        return list;
    }

    public long getNewCityNodeId() {
        return getRandomCityNodeId(0);
    }

    public long getRandomScrollCityNodeId() {
        return getRandomCityNodeId(1);
    }

    public long getAttackToMoveCityNodeId() {
        return getRandomCityNodeId(2);
    }

    private long getRandomCityNodeId(int type) {
        WorldStage stage = WorldStageManager.getInstance().getStageRead();
        for (int c = 0; c < 100; c++) {
            RandomElementFactory<WorldMapRegion> randomElements = new RandomElementFactory<WorldMapRegion>();
            for (WorldMapRegion region : regions) {
            	if(region.blackLand == 1){
            		continue;
            	}
                if (region.getWorldStage() <= stage.getStageLevel()) {
                    switch (type) {
                    case 0:
                        randomElements.add(region, region.newCityWeight);
                        break;
                    case 1:
                        randomElements.add(region, region.randomMoveWeight);
                        break;
                    case 2:
                        randomElements.add(region, region.destroyMoveWeight);
                        break;
                    }
                }

            }
            WorldMapRegion region = randomElements.get();
            long retNodeId = -1;
            for (int i = 0; i < 1000; i++) {
                long nodeId = region.getRandomNodeId();
                Rect rect = WorldMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
                if (WorldMapManager.instance.isClearRect(rect) && !WorldMapManager.instance.isRectIntersectBlackLand(rect)) {
                    retNodeId = nodeId;
                    break;
                }
            }
            if (retNodeId == -1) {
                continue;
            }
            return retNodeId;
        }
        throw RPCExceptions.unknow();
    }

    public void clearTimeoutNode() {
        WorldMapManager.instance.clearTimeoutNormalResourceNodes();
        WorldMapManager.instance.clearTimeoutNpcNodes();
    }

    public synchronized void refreshRandomNode() {
        for (WorldMapRegion region : regions) {
            if (region.getZoneId() > 1) { // 跳过王城区域
                region.refreshRandomNode();
            }
        }
        long t = System.currentTimeMillis();
        WorldMapManager.instance.refreshSuperResourceNode();
        LoggerService.debug("refreshRandomNode type={}, cost={}", "refreshSuperResourceNode", System.currentTimeMillis() - t);

    }

    public List<WorldMapRegion> getWorldMapRegionsByNodeId(long nodeId) {
        List<WorldMapRegion> ret = new ArrayList<WorldMapRegion>();
        for (WorldMapRegion region : regions) {
            if (region.isNodeContained(nodeId)) {
                ret.add(region);
            }
        }
        return ret;
    }

    public boolean isNodeRegionOpen(long nodeId) {
        WorldStage stage = WorldStageManager.getInstance().getStageRead();
        if (stage.getStageLevel() >= this.allRegionOpenStage) {
            return true;
        }
        for (WorldMapRegion region : regions) {
            if (region.isNodeContained(nodeId)) {
                return stage.getStageLevel() >= region.getWorldStage();
            }
        }
        return false;
    }

    public boolean isNodeRegionOpen(Rect rect) {
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldMapManager.instance.getMapHeight() - 1);
                long id = MapNode.toId(x1, y1);
                if (!isNodeRegionOpen(id)) {
                    return false;
                }
            }
        }
        return true;
    }

    public WorldMapRegion getRegion(int zoneId) {
        for (WorldMapRegion region : regions) {
            if (region.getZoneId() == zoneId) {
                return region;
            }
        }
        return null;
    }

    public boolean isNodeContained(int zoneId, long nodeId) {
        for (WorldMapRegion region : regions) {
            if (region.getZoneId() == zoneId && region.isNodeContained(nodeId)) {
                return true;
            }
        }
        return false;
    }

    public void addResourceNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addResourceNode(nodeId);
        }
    }

    public void removeResourceNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeResourceNode(nodeId);
        }
    }

    public void addRelicNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addRelicNode(nodeId);
        }
    }

    public void addActMonsterNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addActMonsterNode(nodeId);
        }

    }

    public void addHalloweenNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addHalloweenNode(nodeId);
        }
    }

    public void removeRelicNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeRelicNode(nodeId);
        }
    }

    public void addMonsterNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addMonsterNode(nodeId);
        }
    }
    
    public void addBuffBuildingNode(long nodeId){
    	List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
    	for(WorldMapRegion region : regions){
    		region.addBuffBuildingNode(nodeId);
    	}
    }
    
    public void removeBuffBuildingNode(long nodeId){
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for(WorldMapRegion region : regions){
            region.removeBuffBuildingNode(nodeId);
        }
    }

    public void addHighEnergeOreNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addHighEnergeOreNode(nodeId);
        }
    }

    public void removeHighEnergeOreNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeHighEnergeOreNode(nodeId);
        }
    }

    public void removeMonsterNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeMonsterNode(nodeId);
        }
    }

    public void removeHalloweenNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeHalloweenNode(nodeId);
        }
    }

    public void removeSuperResourceNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeSuperResourceNode(nodeId);
        }
    }

    public void addSuperResourceNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addSuperResourceNode(nodeId);
        }
    }

    public void removeActMonsterNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeActMonsterNode(nodeId);
        }

    }

    public void addWaterMonsterNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addWaterMonsterNode(nodeId);
        }
    }

    public void removeWaterMonsterNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeWaterMonsterNode(nodeId);
        }
    }

    public void addNpc6Node(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addNpc6Node(nodeId);
        }
    }

    public void removeNpc6Node(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeNpc6Node(nodeId);
        }
    }

    public void addSummonMonsterNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addSummonMonsterNode(nodeId);
        }
    }

    public void removeSummonMonsterNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeWaterMonsterNode(nodeId);
        }
    }

    public void addTreasureNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addTreasureNode(nodeId);
        }
    }

    public void removeTreasureNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeTreasureNode(nodeId);
        }
    }

    public void addPveChapterNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addPveChapterNode(nodeId);
        }
    }

    public void removePveChapterNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removePveChapterNode(nodeId);
        }
    }

    public int getAllRegionOpenStage() {
        return allRegionOpenStage;
    }

    public List<String> testViewRegionNodeInfo() {
        List<String> list = new ArrayList<String>();
        for (WorldMapRegion r : this.regions) {
            list.addAll(r.testViewRegionNodeInfo());
        }
        return list;
    }

    public List<String> testViewRegionArtifactBossProbInfo() {
        List<String> list = new ArrayList<String>();
        for (WorldMapRegion r : this.regions) {
            list.addAll(r.testViewRegionArtifactBossProbInfo());
        }
        return list;
    }

    public void addArtifactBossNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addArtifactBossNode(nodeId);
        }
    }

    public void removeArtifactBossNode(long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeArtifactBossNode(nodeId);
        }
    }

    public void addArtifactBossKill(long nodeId, int level) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addArtifactBossKill(level, 1);
        }
    }
    
    public List<WorldMapRegion> getRegions() {
        return regions;
    }

    public void addNodeInfo(int gid, long nodeId, int level) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.addNodeInfo(gid, nodeId, level);
        }
    }

    public void removeNodeInfo(int gid, long nodeId) {
        List<WorldMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldMapRegion region : regions) {
            region.removeNodeInfo(gid, nodeId);
        }
    }

}
