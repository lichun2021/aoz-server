package com.camelgames.royalwarserver.world;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.RoyalWarStageConf;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class WorldRoyalMapRegionManager {
    private static final Map<Long, WorldRoyalMapRegionManager> regionMap = Maps.newConcurrentMap();

    public static WorldRoyalMapRegionManager getInstance(long warId, int battleField) {
        if (regionMap.containsKey(warId * 10 + battleField))
            return regionMap.get(warId * 10 + battleField);
        else {
            WorldRoyalMapRegionManager region = new WorldRoyalMapRegionManager(warId, battleField);
            regionMap.put(warId * 10 + battleField, region);
            return region;
        }
    }

    private long warId;
    private int battleField;
    private WorldRoyalMapRegion region;

    public WorldRoyalMapRegionManager(long warId, int battleField) {
        this.warId = warId;
        this.battleField = battleField;
    }

    public void loadRegions() {
        RoyalWar royalWar = RoyalService.instance.findRoyalWar(this.warId);
        Assertion.notNull(royalWar, RPCErrorType.ErrorDataError, "WorldRoyalMapRegionManager LoadRegions error war {} null", warId);
        List<RoyalWarStageConf> stageConfs = ConfigManager.getInstance().getRoyalWarStageConfs();
        int stage = RoyalWar.getStage(battleField);
        if (stage == 0) {
            LoggerService.error("WorldRoyalMapRegionManager loadRegions error battlefield {} to stage error", battleField);
            return;
        }
        RoyalWarStageConf stageConf = stageConfs.get(stage - 1);
        region = new WorldRoyalMapRegion(warId, battleField, stageConf.getRefreshInterval());
        region.addPool(stageConf.getNpcActCount(), stageConf.getNpcPool());
    }

    public long getRandomCityNodeId() {
        for (int c = 0; c < 100; c++) {
            long retNodeId = -1;
            for (int i = 0; i < 1000; i++) {
                long nodeId = region.getRandomNodeId();
                Rect rect = WorldRoyalMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
                if (WorldRoyalMapManager.instance.isClearRect(rect, this.warId, this.battleField)) {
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

    public void refreshRandomNode(RoyalWarStatus status) {
        region.refreshRandomNode(status);
    }

    public void clearRegion() {
        region.clearRegion();
    }

//    public void refreshMapBuilding() {
//        region.refreshMapBuilding();
//    }

    public WorldRoyalMapRegion getWorldMapRegionsByNodeId(long nodeId) {
        if (region.isNodeContained(nodeId)) {
            return region;
        }
        return null;
    }

    public boolean isNodeContained(long nodeId) {
        return region.isNodeContained(nodeId);
    }

    public void addNpcActNode(RoyalWarStatus status, long nodeId) {
        region.addNpcActNode(RoyalWar.getStage(status), nodeId);
    }

    public void removeActNode(RoyalWarStatus status, long nodeId) {
        region.removeNpcActNode(RoyalWar.getStage(status), nodeId);
    }
}
