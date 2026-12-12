package com.camelgames.doomsdayserver.configs;

public class ProsperConfManager {
    public static ProsperConfManager instance = new ProsperConfManager();

    public ProsperConf getConfByCount(int count) {
        ProsperConf result = null;
        for (ProsperConf conf : ConfigManager.getInstance().getProsperConfs()) {
            if (count >= conf.getRefugeeCount()) {
                result = conf;
            } else {
                break;
            }
        }
        return result;
    }
    
    public ProsperConf getConfByLevel(int level) {
        ProsperConf result = null;
        for (ProsperConf conf : ConfigManager.getInstance().getProsperConfs()) {
            if (conf.getLevel() == level) {
                result = conf;
                break;
            }
        }
        return result;
    }


    public int getProsperLevel(int count) {
        ProsperConf conf = getConfByCount(count);
        return (conf != null ? conf.getLevel() : -1);
    }

}
