package com.camelgames.doomsdayserver.configs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.BuildingConf.BuildingEffect;
import com.camelgames.doomsdayserver.configs.BuildingConf.BuildingLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;

public class BuildingConfManager {
    public static int invalid_number = Integer.MAX_VALUE;
    private static BuildingConfManager instance;
    public static int MAX_CITY_LEVEL = 12;
    public static final int INI_CITY_SIZE = 24;
    public static final int MAX_CITY_SIZE = 48;
    public static int CITY_ENLARGE_GRID_WIDTH = 12;
    public static final int CROSS_MINE_MIN_CITY_LEVEL = ConfUtil.getDataLevel(30);

    public static BuildingConfManager getInstance() {
        if (instance == null) {
            instance = new BuildingConfManager();
        }
        return instance;
    }

    private BuildingConfManager() {
    }

    public int getCrossMineMinCityLevel() {
        return CROSS_MINE_MIN_CITY_LEVEL;
    }

    public BuildingConf getBuildingConfByGid(int gid) {
        if (ConfigManager.getInstance().getBuildingConfMap().containsKey(gid))
            return ConfigManager.getInstance().getBuildingConfMap().get(gid);
        else
            return null;
    }

    public BuildingLevelConf getBuildingLvConfByGid(int gid, int lv) {
        BuildingConf bc = getBuildingConfByGid(gid);
        if (bc != null) {
            for (BuildingLevelConf lvConf : bc.getLevelConfs()) {
                if (lvConf.buildLv == lv) {
                    return lvConf;
                }
            }
        }
        return null;
    }

    public BuildingOpenCheckConf getBuildingOpenCheckConfByLv(int lv) {
        if (ConfigManager.getInstance().getBuildingOpenCheckConfMap().containsKey(lv))
            return ConfigManager.getInstance().getBuildingOpenCheckConfMap().get(lv);
        return null;
    }

    public BuildingLevelConf getBuildingLevelConf(BuildingConf conf, int lv) {
        for (BuildingLevelConf lvConf : conf.getLevelConfs()) {
            if (lvConf.buildLv == lv) {
                return lvConf;
            }
        }
        return null;
    }

    public int canBuildNum(int gid) {
        return 0;
    }

    public int buildingTotalCount(int gid, int majorCityLv) {
        BuildingOpenCheckConf conf = getBuildingOpenCheckConfByLv(majorCityLv);
        if (conf != null) {
            for (TypeCount tc : conf.checkList) {
                if (tc.type == gid) {
                    return tc.count;
                }
            }
        }
        return 0;
    }

    public boolean isLevelValid(int gid, int nextLv) {
        BuildingConf conf = getBuildingConfByGid(gid);
        if (conf != null) {
            for (BuildingLevelConf lc : conf.getLevelConfs()) {
                if (lc.buildLv == nextLv)
                    return true;
            }
            return false;
        }
        return false;
    }

    public boolean canSell(int gid) {
        return true;
    }

    public int getSellGold(int gid, int lv) {
        return 0;
    }

    public boolean buildingCanProduce(int buildingGid, int buildingLevel, int productionId) {
        return true;
    }

    public int getBuildingEffect(BuildingLevelConf conf, int effectGid) {
        int result = 0;
        for (BuildingEffect effect : conf.getEffects()) {
            if (effect.effectGid == effectGid) {
                result = effect.value;
            }
        }
        return result;
    }

    public Map<Integer, Integer> getProtectResource(int storeLevel) {
        BuildingLevelConf conf = this.getBuildingLvConfByGid(GlobalType.cityStore.getId(), storeLevel);
        Map<Integer, Integer> protect = new HashMap<Integer, Integer>();
        protect.put(GlobalType.oil.getId(), getBuildingEffect(conf, TechEffectType.oilProtection.getId()));
        protect.put(GlobalType.food.getId(), getBuildingEffect(conf, TechEffectType.foodProtection.getId()));
        protect.put(GlobalType.iron.getId(), getBuildingEffect(conf, TechEffectType.ironProtection.getId()));
        protect.put(GlobalType.rareEarth.getId(), getBuildingEffect(conf, TechEffectType.rareEarthProtection.getId()));
        return protect;
    }

    public int getBuildingFightPower(int gid, int lv) {
        int result = 0;
        BuildingLevelConf lvConf = getBuildingLvConfByGid(gid, lv);
        Assertion.isTrue(lvConf != null, "lvConf not exsit gid: %d,lv :%d", gid,lv);
        result = lvConf.getPower();
        return result;
    }

    public List<Reward> getBuildingPreCondition(int gid, int lv) {
        BuildingLevelConf lvConf = getBuildingLvConfByGid(gid, lv);
        if (lvConf != null) {
            return lvConf.getPreBuilding();
        }
        return null;
    }
    
    public List<Reward> getBuildingPreTech(int gid, int lv) {
        BuildingLevelConf lvConf = getBuildingLvConfByGid(gid, lv);
        if (lvConf != null) {
            return lvConf.getPreTech();
        }
        return null;
    }

    public int getBuildingEffect(List<Building> list, TechEffectType type) {
        int result = 0;
        if (TechEffectType.BuildingSperateTech.contains(type))
            return result;
        if (list.size() > 0) {
            for (Building b : list) {
                BuildingLevelConf blc = getBuildingLvConfByGid(b.getGid(), b.getLevel());
                if (blc != null)
                    result += getBuildingEffect(blc, type.getId());
            }
        }
        return result;
    }

    public Map<Integer, Integer> getBuildingEffectMap(List<Building> list) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (Building b : list) {
            BuildingLevelConf blc = getBuildingLvConfByGid(b.getGid(), b.getLevel());
            if (blc != null) {
                for (BuildingEffect effect : blc.getEffects()) {
                    GameUtility.addAnyValue(map, effect.effectGid, effect.value);
                }
            }
        }
        for (TechEffectType type : TechEffectType.BuildingSperateTech) {
            map.remove(type.id());
        }
        return map;
    }

    public int getBuildingEffect(Building building, TechEffectType type) {
        BuildingLevelConf blc = getBuildingLvConfByGid(building.getGid(), building.getLevel());
        return getBuildingEffect(blc, type.getId());
    }

    public int getWallHpByLv(int lv) {
        BuildingLevelConf blc = getBuildingLvConfByGid(GlobalType.cityWall.getId(), lv);
        if (blc != null)
            return getBuildingEffect(blc, TechEffectType.wallHpLimit.getId());
        return 0;
    }
}