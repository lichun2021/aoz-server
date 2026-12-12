package com.camelgames.doomsdayserver.configs.threekingdom;

import com.camelgames.doomsdayserver.configs.Row;

public class TKGVGInspireCostConf {
    private int times;
    private int cost;
    private int honor;
    
    public TKGVGInspireCostConf(Row row) {
        times = row.getCellByName("times").getInt();
        cost = row.getCellByName("cost").getInt();
        honor = row.getCellByName("honor").getInt();
    }

    public int getTimes() {
        return times;
    }

    public int getCost() {
        return cost;
    }

    public int getHonor() {
        return honor;
    }
}
