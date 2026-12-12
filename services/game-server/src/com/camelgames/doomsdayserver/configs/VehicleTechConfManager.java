package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.configs.VehicleTechConf.VehicleTechLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;

public class VehicleTechConfManager {
    private static VehicleTechConfManager instance;

    public static VehicleTechConfManager getInstance() {
        if (instance == null) {
            instance = new VehicleTechConfManager();
        }
        return instance;
    }

    public VehicleTechConf getTechConf(int gid) {
        return ConfigManager.getInstance().getVehicleTechConfMap().get(gid);
    }

    public VehicleTechLevelConf getTechLevelConf(int gid, int level) {
        VehicleTechConf conf = getTechConf(gid);
        return conf != null ? conf.getLevelConf(level) : null;
    }

    public TypeCount getTypeCountByTech(int gid, int level) {
        VehicleTechLevelConf conf = getTechLevelConf(gid, level);
        return conf == null ? null : conf.getEffect();
    }

    public int getTechPower(int gid, int level) {
        VehicleTechLevelConf conf = getTechLevelConf(gid, level);
        return conf != null ? conf.power : 0;
    }
}
