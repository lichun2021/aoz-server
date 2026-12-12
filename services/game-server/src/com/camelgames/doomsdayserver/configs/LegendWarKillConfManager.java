package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.google.common.collect.Lists;

public class LegendWarKillConfManager {

    public static int getKillMonsterScore(int level) {
        for (LegendWarKillConf conf : ConfigManager.getInstance().getLegendWarKillConfMap().values()) {
            if (conf.getType() == 2 && conf.getLevel() == level) {
                return conf.getScore();
            }
        }
        return 0;
    }

    public static int getKillSoliderScore(int level) {
        for (LegendWarKillConf conf : ConfigManager.getInstance().getLegendWarKillConfMap().values()) {
            if (conf.getType() == 1 && conf.getLevel() == level) {
                return conf.getScore();
            }
        }
        return 0;
    }

    public static List<Integer> getLevelScoreList(int type) {
        List<Integer> list = Lists.newArrayList();
        for (LegendWarKillConf conf : ConfigManager.getInstance().getLegendWarKillConfMap().values()) {
            if (conf.getType() == type) {
                list.add(conf.getLevel() + 1);
                list.add(conf.getScore());
            }
        }
        return list;
    }

}