package com.camelgames.expeditionwarserver.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.Sheet;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Maps;

public class WorldExpeditionMapRegionManager {

    private static final Map<Long, WorldExpeditionMapRegionManager> regionMap = Maps.newConcurrentMap();

    public static WorldExpeditionMapRegionManager getInstance(long warId) {
        if (regionMap.containsKey(warId))
            return regionMap.get(warId);
        else {
            WorldExpeditionMapRegionManager region = new WorldExpeditionMapRegionManager(warId);
            regionMap.put(warId, region);
            return region;
        }
    }

    private long warId;
    private List<WorldExpeditionMapRegion> regions = new ArrayList<WorldExpeditionMapRegion>();

    public WorldExpeditionMapRegionManager(long warId) {
        this.warId = warId;
    }

    public void loadRegions() {
        Sheet sheet = XMLConfigLoader.getExpedtionMapRegionConfData();

        for (Row row : sheet.getRows()) {
            WorldExpeditionMapRegion region = new WorldExpeditionMapRegion(row, warId);
            regions.add(region);
        }

        sheet = XMLConfigLoader.getExpedtionMapRandomNodeConfData();
        for (Row row : sheet.getRows()) {
            int zoneId = row.getCellByName("zoneId").getInt();
            int mineCount = row.getCellByName("mineCount").getInt();
            String minePool = row.getCellByName("minePool").getString();
            WorldExpeditionMapRegion region = null;
            for (WorldExpeditionMapRegion item : regions) {
                if (item.getZoneId() == zoneId) {
                    region = item;
                    break;
                }
            }
            region.setMineCount(mineCount);
            region.setMinePool(minePool);
        }
        
        if(regions.size() == 0) {
        	LoggerService.error("WorldExpeditionMapRegion loadRegions null warId:{}",warId);
        }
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
        for (int c = 0; c < 100; c++) {
            RandomElementFactory<WorldExpeditionMapRegion> randomElements = new RandomElementFactory<WorldExpeditionMapRegion>();
            for (WorldExpeditionMapRegion region : regions) {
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
            WorldExpeditionMapRegion region = randomElements.get();
            long retNodeId = -1;
            for (int i = 0; i < 1000; i++) {
                long nodeId = region.getRandomNodeId();
                Rect rect = WorldExpeditionMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
                if (WorldExpeditionMapManager.instance.getKingdomLandRect().isIntersect(rect)) {
                    continue;
                }
                if (WorldExpeditionMapManager.instance.isClearRect(rect, this.warId)) {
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

    public int refreshRandomNode() {
    	int addCount = 0;
        for (WorldExpeditionMapRegion region : regions) {
        	addCount += region.refreshRandomNode();
        }
        return addCount;
    }

    public List<WorldExpeditionMapRegion> getWorldMapRegionsByNodeId(long nodeId) {
        List<WorldExpeditionMapRegion> ret = new ArrayList<WorldExpeditionMapRegion>();
        for (WorldExpeditionMapRegion region : regions) {
            if (region.isNodeContained(nodeId)) {
                ret.add(region);
            }
        }
        return ret;
    }

    public WorldExpeditionMapRegion getRegion(int zoneId) {
        for (WorldExpeditionMapRegion region : regions) {
            if (region.getZoneId() == zoneId) {
                return region;
            }
        }
        return null;
    }

    public boolean isNodeContained(int zoneId, long nodeId) {
        for (WorldExpeditionMapRegion region : regions) {
            if (region.getZoneId() == zoneId && region.isNodeContained(nodeId)) {
                return true;
            }
        }
        return false;
    }

    public List<WorldExpeditionMapRegion> getAllRegions() {
        return this.regions;
    }

    public void addBaseTowerNode(long nodeId) {
        List<WorldExpeditionMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldExpeditionMapRegion region : regions) {
            region.addBaseNode(nodeId);
        }
    }

    public void removeBaseTowerNode(long nodeId) {
        List<WorldExpeditionMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldExpeditionMapRegion region : regions) {
            region.removeBaseNode(nodeId);
        }
    }

    public void addMineNode(long nodeId) {
        List<WorldExpeditionMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldExpeditionMapRegion region : regions) {
            region.addMineNode(nodeId);
        }
    }

    public void removeMineNode(long nodeId) {
        List<WorldExpeditionMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldExpeditionMapRegion region : regions) {
            region.removeMineNode(nodeId);
        }
    }

}
