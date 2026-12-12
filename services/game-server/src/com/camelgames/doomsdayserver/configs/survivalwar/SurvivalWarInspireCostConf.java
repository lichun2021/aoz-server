package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class SurvivalWarInspireCostConf extends MessageBase{
    private int times;
    private int cost;
    private int honor;
    
    public void init(Row row) {
        times = row.getCellByName("times").getInt();
        cost = row.getCellByName("cost").getInt();
        honor = row.getCellByName("points").getInt();
    }

    @MessageField(name = "times")
    public int getTimes() {
        return times;
    }

    @MessageField(name = "cost")
    public int getCost() {
        return cost;
    }

    @MessageField(name = "honor")
    public int getHonor() {
        return honor;
    }
    
}
