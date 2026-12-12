package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.configs.AcademyTechConf.AcademyTechLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;

public class AcademyTechConfManager {
    private static AcademyTechConfManager instance;

    public static AcademyTechConfManager getInstance() {
        if (instance == null) {
            instance = new AcademyTechConfManager();
        }
        return instance;
    }

    public AcademyTechConf getAcademyTechConf(int gid) {
        if (ConfigManager.getInstance().getAcademyTechConfMap().containsKey(gid))
            return ConfigManager.getInstance().getAcademyTechConfMap().get(gid);
        return null;
    }

    public AcademyTechLevelConf getAcademyTechLevelConf(int gid, int level) {
        AcademyTechConf conf = getAcademyTechConf(gid);
        if (conf != null && conf.getLevelConfs().size() > level)
            return conf.getLevelConfs().get(level);
        return null;
    }

    public TypeCount getTypeCountByTech(int gid, int level) {
        AcademyTechLevelConf conf = getAcademyTechLevelConf(gid, level);
        return conf == null ? null : conf.getEffect();
    }

    public int getAcademyTechPower(int gid, int level) {
        int fp = 0;
        AcademyTechLevelConf lvConf = getAcademyTechLevelConf(gid, level);
        if (lvConf != null)
            fp = lvConf.power;
        return fp;
    }
}
