package com.camelgames.doomsdayserver.configs;

import java.util.Map;

import com.google.common.collect.Maps;

public class LegendWarGoalRangeConf {
    
    private int min;
    private int max;
    private Map<Long, LegendWarGoalConf> goals = Maps.newHashMap();
    
    public LegendWarGoalRangeConf(int min, int max) {
        this.min = min;
        this.max = max;
    }
    
    public Map<Long, LegendWarGoalConf> getGoals() {
        return goals;
    }
    
    public boolean inRange(int level) {
        return min <= level && level <= max;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }
    
    public void addGoalConf(LegendWarGoalConf conf) {
        this.goals.put(conf.getGoal(), conf);
    }
    
}
