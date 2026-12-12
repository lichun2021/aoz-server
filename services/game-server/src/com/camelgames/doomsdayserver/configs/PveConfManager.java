package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.configs.PveConf.PveLevelConf;

public class PveConfManager {

    public static PveLevelConf getLevelConf(int chapterGid) {
        for (PveConf pveConf : ConfigManager.getInstance().getPveConfMap().values()) {
            for (PveLevelConf lvlConf : pveConf.getLevelConfs()) {
                if (lvlConf.getGid() == chapterGid) {
                    return lvlConf;
                }
            }
        }
        return null;
    }

}
