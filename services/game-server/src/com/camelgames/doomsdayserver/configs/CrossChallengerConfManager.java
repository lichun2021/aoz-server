package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;

public class CrossChallengerConfManager {

    public static long getChallenge6Score() {
        long max = Long.MIN_VALUE;
        for (CrossChallengerConf conf : ConfigManager.getInstance().getCrossChallengerConfMap().values()) {
            max = Math.max(Long.MIN_VALUE, conf.getMin());
        }
        return max;
    }

    public static int getChallenge1Rank() {
        return GameUtility.min(ConfigManager.getInstance().getCrossChallengerConfMap().keySet());
    }

    public static int getChallenge5Rank() {
        return GameUtility.max(ConfigManager.getInstance().getCrossChallengerConfMap().keySet());
    }

    public static int getChallenge6Rank() {
        return getChallenge5Rank() + 1;
    }

    public static int getChallengeRank(long score) {
        for (CrossChallengerConf conf : ConfigManager.getInstance().getCrossChallengerConfMap().values()) {
            if (conf.getMin() <= score && score <= conf.getMax()) {
                return conf.getId();
            }
        }
        return getChallenge1Rank();
    }

}
