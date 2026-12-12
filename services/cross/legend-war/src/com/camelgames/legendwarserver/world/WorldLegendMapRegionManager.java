package com.camelgames.legendwarserver.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.rpc.RPCExceptions;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.Sheet;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Maps;

public class WorldLegendMapRegionManager {

    private static final Map<Long, WorldLegendMapRegionManager> regionMap = Maps.newConcurrentMap();

    public static WorldLegendMapRegionManager getInstance(long warId) {
        if (regionMap.containsKey(warId))
            return regionMap.get(warId);
        else {
            WorldLegendMapRegionManager region = new WorldLegendMapRegionManager(warId);
            regionMap.put(warId, region);
            return region;
        }
    }

    private long warId;
    private List<WorldLegendMapRegion> regions = new ArrayList<WorldLegendMapRegion>();

    public WorldLegendMapRegionManager(long warId) {
        this.warId = warId;
    }

    public void loadRegions() {
        Sheet sheet = XMLConfigLoader.getLegendMapRegionConfData();

        for (Row row : sheet.getRows()) {
            WorldLegendMapRegion region = new WorldLegendMapRegion(row, warId);
            regions.add(region);
        }

        sheet = XMLConfigLoader.getLegendMapRandomNodeConfData();
        for (Row row : sheet.getRows()) {
            int zoneId = row.getCellByName("zoneId").getInt();
            // int npc1Count = row.getCellByName("npc1Count").getInt();
            // String npc1Pool = row.getCellByName("npc1Pool").getString();
            int npcActCount = row.getCellByName("npcActCount").getInt();
            String npcActPool = row.getCellByName("npcActPool").getString();

            WorldLegendMapRegion region = null;
            for (WorldLegendMapRegion item : regions) {
                if (item.getZoneId() == zoneId) {
                    region = item;
                    break;
                }
            }
            // region.setNpc1Count(npc1Count);
            // region.setNpc1Pool(npc1Pool);
            region.setNpcActCount(npcActCount);
            region.setNpcActPool(npcActPool);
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
            RandomElementFactory<WorldLegendMapRegion> randomElements = new RandomElementFactory<WorldLegendMapRegion>();
            for (WorldLegendMapRegion region : regions) {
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
            WorldLegendMapRegion region = randomElements.get();
            long retNodeId = -1;
            for (int i = 0; i < 1000; i++) {
                long nodeId = region.getRandomNodeId();
                Rect rect = WorldLegendMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
                if (WorldLegendMapManager.instance.isClearRect(rect, this.warId) && !rect.isIntersect(WorldLegendMapManager.instance.getBlacklandRect())) {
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

    public void refreshRandomNode() {
        for (WorldLegendMapRegion region : regions) {
            region.refreshRandomNode();
        }
    }

    public List<WorldLegendMapRegion> getWorldMapRegionsByNodeId(long nodeId) {
        List<WorldLegendMapRegion> ret = new ArrayList<WorldLegendMapRegion>();
        for (WorldLegendMapRegion region : regions) {
            if (region.isNodeContained(nodeId)) {
                ret.add(region);
            }
        }
        return ret;
    }

    public WorldLegendMapRegion getRegion(int zoneId) {
        for (WorldLegendMapRegion region : regions) {
            if (region.getZoneId() == zoneId) {
                return region;
            }
        }
        return null;
    }

    public boolean isNodeContained(int zoneId, long nodeId) {
        for (WorldLegendMapRegion region : regions) {
            if (region.getZoneId() == zoneId && region.isNodeContained(nodeId)) {
                return true;
            }
        }
        return false;
    }

    public void addNpc9Node(long nodeId) {
        List<WorldLegendMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldLegendMapRegion region : regions) {
            region.addNpc9Node(nodeId);
        }
    }

    public void removeNpc9Node(long nodeId) {
        List<WorldLegendMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldLegendMapRegion region : regions) {
            region.removeNpc9Node(nodeId);
        }
    }

    public List<WorldLegendMapRegion> getAllRegions() {
        return this.regions;
    }

    public void addNpc1Node(long nodeId) {
        List<WorldLegendMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldLegendMapRegion region : regions) {
            region.addNpc1Node(nodeId);
        }
    }

    public void removeNpc1Node(long nodeId) {
        List<WorldLegendMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldLegendMapRegion region : regions) {
            region.removeNpc1Node(nodeId);
        }
    }

    public void addNpcActNode(long nodeId) {
        List<WorldLegendMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldLegendMapRegion region : regions) {
            region.addNpcActNode(nodeId);
        }
    }

    public void removeActNode(long nodeId) {
        List<WorldLegendMapRegion> regions = this.getWorldMapRegionsByNodeId(nodeId);
        for (WorldLegendMapRegion region : regions) {
            region.removeNpcActNode(nodeId);
        }
    }

}
