package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.google.common.collect.Lists;

public class RoyalWarKillConfManager {
    public static float getKillMonsterScore(int level, int battleStage) {
        for (RoyalWarKillConf conf : ConfigManager.getInstance().getRoyalWarKillConfList()) {
            if (conf.getType() == 2 && conf.getLevel() == level) {
            	 if(battleStage == 1)
                  	return conf.getPoints1();
                  if(battleStage == 2)
                  	return conf.getPoints2();
                  if(battleStage == 3)
                  	return conf.getPoints3();
            }
        }
        return 0;
    }

    public static float getKillSoliderScore(int level, int battleStage) {
        for (RoyalWarKillConf conf : ConfigManager.getInstance().getRoyalWarKillConfList()) {
        	if(level == conf.getLevel() && conf.getType() == 1) {
        		 if(battleStage == 1)
                 	return conf.getPoints1();
                 if(battleStage == 2)
                 	return conf.getPoints2();
                 if(battleStage == 3)
                 	return conf.getPoints3();
        	}
           
        }
        return 0;
    }

    public static List<String> getLevelScoreList(int battleStage) {
        List<String> list = Lists.newArrayList();
        for (RoyalWarKillConf conf : ConfigManager.getInstance().getRoyalWarKillConfList()) {
                list.add(String.valueOf(conf.getLevel() + 1));
                if(battleStage == 1)
                	list.add(String.valueOf(conf.getPoints1()));
                if(battleStage == 2)
                	list.add(String.valueOf(conf.getPoints2()));
                if(battleStage == 3)
                	list.add(String.valueOf(conf.getPoints3()));
        }
        return list;
    }

}
