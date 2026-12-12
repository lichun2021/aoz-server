package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;

public class ExpeditionWarRewardConfManager {

    public static List<Reward> getRealmLoopEndReward(int rank, boolean join) {
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionRealmLoopRewardConfList()) {
            if (conf.getMin() <= rank && rank <= conf.getMax())
                return join ? conf.getReward() : conf.getBaseReward();
        }
        return new ArrayList<Reward>();
    }

    public static List<Reward> getAlliLoopEndReward(int rank, boolean join) {
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionAlliLoopRewardConfList()) {
            if (conf.getMin() <= rank && rank <= conf.getMax())
                return join ? conf.getReward() : conf.getBaseReward();
        }
        return new ArrayList<Reward>();
    }
    
    public static int getAlliLoopEndAlliPopularityReward(int rank,int warType) {
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionAlliLoopRewardConfList()) {
            if (conf.getMin() <= rank && rank <= conf.getMax()) {
            	if(warType == 0) {
            		return conf.getAlliancePopularity();
            	}else if(warType == 1){
            		return conf.getAlliancePopularity1();
				}else {
					return conf.getAlliancePopularity2();
				}
            }
                
        }
        return 0;
    }

    public static List<Reward> getUserBattleEndReward(long score) {
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionUserBattleRewardConfList()) {
            if (conf.getMin() <= score && score <= conf.getMax())
                return conf.getReward();
        }
        return new ArrayList<Reward>();
    }

    public static long getExpeditionUserSeasonRewardLimitNum() {
        long max = 1;
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionUserSeasonRewardConfList()) {
            max = Math.max(max, conf.getMax());
        }
        return max;
    }

    public static List<Reward> getUserSeasonEndReward(int rank) {
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionUserSeasonRewardConfList()) {
            if (conf.getMin() <= rank && rank <= conf.getMax())
                return conf.getReward();
        }
        return new ArrayList<Reward>();
    }

    public static long getExpeditionRealmSeasonRewardLimitNum() {
        long max = 1;
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionRealmSeasonRewardConfList()) {
            max = Math.max(max, conf.getMax());
        }
        return max;
    }

    public static List<Reward> getRealmSeasonEndReward(int rank) {
        for (ExpeditionWarRewardConf conf : ConfigManager.getInstance().getExpeditionRealmSeasonRewardConfList()) {
            if (conf.getMin() <= rank && rank <= conf.getMax())
                return conf.getReward();
        }
        return new ArrayList<Reward>();
    }

}
