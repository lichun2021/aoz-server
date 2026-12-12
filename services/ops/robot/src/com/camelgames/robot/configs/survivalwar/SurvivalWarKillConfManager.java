package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.configs.ConfigManager;

public class SurvivalWarKillConfManager {

    public static float getKillScore(int level) {
    	SurvivalWarKillConf conf = ConfigManager.getInstance().getSurvivalWarKillConfMap().get(level);
		return conf.getScore();
    }

    public static long getTowerFirstScore(int level) {
    	SurvivalWarNodeLevelConfig levelConfig = ConfigManager.getInstance().getSurvivalWarNodeLevelConfigMap().get(level);
    	return levelConfig.getFirstPoint();
    }

    public static long getTowerOccupyScore(int level) {
    	SurvivalWarNodeLevelConfig levelConfig = ConfigManager.getInstance().getSurvivalWarNodeLevelConfigMap().get(level);
    	return levelConfig.getTimePoint();
    }

//    public static long getTowerProtectTime(int gid, int level) {
//        for (SurvivalNodeScoreConf conf : ConfigManager.getInstance().getSurvivalNodeScoreConfList()) {
//            if (conf.getGid() == gid && conf.getLevel() == level) {
//                return conf.getProtectTime();
//            }
//        }
//        return 0;
//    }
//
//    public static long getTowerCoupon(int gid, int level) {
//        for (SurvivalNodeScoreConf conf : ConfigManager.getInstance().getSurvivalNodeScoreConfList()) {
//            if (conf.getGid() == gid && conf.getLevel() == level) {
//                return conf.getCoupon();
//            }
//        }
//        return 0;
//    }
//    
//    public static int getTowerReinforceLimit(int gid, int level) {
//        for (SurvivalNodeScoreConf conf : ConfigManager.getInstance().getSurvivalNodeScoreConfList()) {
//            if (conf.getGid() == gid && conf.getLevel() == level) {
//                return conf.getGarrisonAccount();
//            }
//        }
//        return 0;
//    }

}