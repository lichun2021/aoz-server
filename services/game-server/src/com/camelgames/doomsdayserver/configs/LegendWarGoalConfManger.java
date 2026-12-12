package com.camelgames.doomsdayserver.configs;

import java.util.List;

public class LegendWarGoalConfManger {

    public static final LegendWarGoalConfManger instance = new LegendWarGoalConfManger();
    
    public LegendWarGoalConfManger() {
        
    }
    
    public LegendWarGoalRangeConf getGoalConf(int min, int max) {
        List<LegendWarGoalRangeConf> list = ConfigManager.getInstance().getLegendWarGoalRangeConfigs();
        for (LegendWarGoalRangeConf conf : list) {
            if (conf.getMin() == min && conf.getMax() == max) {
                return conf;
            }
        }
        return null;
    }
    
    public LegendWarGoalRangeConf getGoalConf(int level) {
        List<LegendWarGoalRangeConf> list = ConfigManager.getInstance().getLegendWarGoalRangeConfigs();
        for (LegendWarGoalRangeConf conf : list) {
            if (conf.inRange(level)) {
                return conf;
            }
        }
        return null;
    }
}
