package com.camelgames.doomsdayserver.configs;

public class AllianceWarScoreConfManager {

    public static int getInitScore(long power) {
        for (CrossIntervalConf conf : ConfigManager.getInstance().getCrossIntervalConfMap().values()) {
            if (conf.getMin() <= power && conf.getMax() >= power)
                return conf.getScore();
        }
        return 0;
    }

}
