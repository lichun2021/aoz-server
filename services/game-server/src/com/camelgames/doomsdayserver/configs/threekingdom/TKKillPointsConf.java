package com.camelgames.doomsdayserver.configs.threekingdom;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageField;

public class TKKillPointsConf {
    private int level;
    private double points1;
    private double points2;
    
    public void init(Row row) {
    	level = row.getCellByName("lv").getInt();
    	points1 = row.getCellByName("points1").getDouble();
    	points2 = row.getCellByName("points2").getDouble();
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }
    
    @MessageField(name = "p1")
    public double getPoints1() {
    	return points1;
    }
    
    
    @MessageField(name = "p2")
    public double getPoints2() {
    	return points2;
    }
}
