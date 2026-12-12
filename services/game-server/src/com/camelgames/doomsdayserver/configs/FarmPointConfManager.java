package com.camelgames.doomsdayserver.configs;

import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.configs.FarmPointConf.FarmPointLevelConf;

public class FarmPointConfManager {
    private static FarmPointConfManager instance;

    public int getResourceLoad(Map<Integer, Integer> resource) {
        int load = 0;
        for (Entry<Integer, Integer> entry : resource.entrySet()) {
            load += getResourceLoad(entry.getKey(), entry.getValue());
        }
        return load;
    }

    public int getResourceLoad(int gid, int count) {
        return getResourceLoadRate(gid) * count;
    }

    public int getResourceLoadRate(int gid) {
        switch (GlobalType.get(gid)) {
        case food:
            return GlobalConf.instance.getResLoadMap().get(GlobalType.food.id());
        case oil:
            return GlobalConf.instance.getResLoadMap().get(GlobalType.oil.id());
        case iron:
            return GlobalConf.instance.getResLoadMap().get(GlobalType.iron.id());
        case rareEarth:
            return GlobalConf.instance.getResLoadMap().get(GlobalType.rareEarth.id());
        case freeMojo:
        case mojo:
            return GlobalConf.instance.getResLoadMap().get(GlobalType.mojo.id());
        case itemTreasureMapBox:
            return GlobalConf.instance.getResLoadMap().get(GlobalType.itemTreasureMapBox.id());
        case highEnergeOre:
            return GlobalConf.instance.getResLoadMap().get(GlobalType.highEnergeOre.id());
        default:
            break;
        }
        return 0;
    }

    public static FarmPointConfManager getInstance() {
        if (instance == null) {
            instance = new FarmPointConfManager();
        }
        return instance;
    }

    private FarmPointConfManager() {
    }

    public void init() {
    }

    public FarmPointConf getFarmPointConfByGid(int gid) {
        if (ConfigManager.getInstance().getFarmPointConfMap().containsKey(gid))
            return ConfigManager.getInstance().getFarmPointConfMap().get(gid);
        else
            return null;
    }

    public FarmPointLevelConf getFarmPointLvConfByGid(int gid, int lv) {
        FarmPointConf bc = getFarmPointConfByGid(gid);
        if (bc != null) {
            for (FarmPointLevelConf lvConf : bc.getLevelConfs()) {
                if (lvConf.level == lv) {
                    return lvConf;
                }
            }
        }
        return null;
    }

    public FarmPointLevelConf getFarmPointLvConf(FarmPointConf conf, int lv) {
        for (FarmPointLevelConf lvConf : conf.getLevelConfs()) {
            if (lvConf.level == lv) {
                return lvConf;
            }
        }
        return null;
    }

    public int getResourceNodeFarmSpeed(int gid, int lv) {
        FarmPointLevelConf lvConf = getFarmPointLvConfByGid(gid, lv);
        return lvConf.speed;
    }
}