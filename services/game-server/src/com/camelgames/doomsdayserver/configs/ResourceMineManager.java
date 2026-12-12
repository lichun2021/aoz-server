package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.BuildingConf.BuildingLevelConf;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class ResourceMineManager {

    public static ResourceMineManager instance = new ResourceMineManager();

    private ResourceMineManager() {

    }

    private Map<GlobalType, Integer> resourceMineUnlockMap = Maps.newHashMap();

    public synchronized void load() {
        Map<GlobalType, Integer> unlockMap = Maps.newHashMap();
        List<GlobalType> resourceBuildingGid = Lists.newArrayList(GlobalType.cityOilMine, GlobalType.cityFoodMine, GlobalType.cityRareEarthMine, GlobalType.cityIronMine, GlobalType.cityMagicCrystalOre);
        for (GlobalType gt : resourceBuildingGid) {
            int unlockLvl = Integer.MAX_VALUE;
            BuildingConf temp = ConfigManager.getInstance().getBuildingConfMap().get(gt.id());
            for (BuildingLevelConf lvlConf : temp.getLevelConfs()) {
                for (Reward condition : lvlConf.preBuilding) {
                    if (condition.getId() == GlobalType.cityMajorCity.id()) {
                        unlockLvl = Math.min(unlockLvl, condition.getLevel());
                    }
                }
            }
            unlockMap.put(GlobalType.getResourceTypeByBuildingType(gt), unlockLvl);
        }

        resourceMineUnlockMap = unlockMap;
    }

    public int getIronMineUnlockLvl() {
        return resourceMineUnlockMap.get(GlobalType.iron);
    }

    public int getRareEarthMineUnlockLvl() {
        return resourceMineUnlockMap.get(GlobalType.rareEarth);
    }

}
