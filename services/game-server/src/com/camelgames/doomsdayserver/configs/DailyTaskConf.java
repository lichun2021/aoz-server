package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class DailyTaskConf extends MessageBase {

    private int id;
    private int type;
    private int name;
    private String iconName;
    private Float iconScale;
    private int value1;
    private int value2;
    private int totalTimes;
    private int onceScore;
    private int buildingId;
    private int order;

    public DailyTaskConf() {

    }

    public void init(Row row) {
        this.id = row.getCellByName("id").getInt(0);
        this.type = row.getCellByName("type").getInt(0);
        this.name = row.getCellByName("name").getInt(0);
        this.iconName = row.getCellByName("iconname").getString();
        this.iconScale = row.getCellByName("iconscale").getFloat(1.0f);
        this.value1 = row.getCellByName("value1").getInt(0);
        this.value2 = row.getCellByName("value2").getInt(0);
        this.totalTimes = row.getCellByName("totaltimes").getInt(0);
        this.onceScore = row.getCellByName("oncescore").getInt(0);
        this.buildingId = row.getCellByName("buildinggid").getInt(0);
        this.order = row.getCellByName("sequencing").getInt(0);
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "n")
    public int getName() {
        return name;
    }

    @MessageField(name = "v1")
    public int getValue1() {
        return value1;
    }

    @MessageField(name = "v2")
    public int getValue2() {
        return value2;
    }

    @MessageField(name = "tt")
    public int getTotalTimes() {
        return totalTimes;
    }

    @MessageField(name = "s")
    public int getOnceScore() {
        return onceScore;
    }

    @MessageField(name = "bid")
    public int getBuildingId() {
        return buildingId;
    }

    @MessageField(name = "i")
    public String getIconName() {
        return iconName;
    }

    @MessageField(name = "i_s")
    public Float getIconScale() {
        return iconScale;
    }
    
    @MessageField(name = "order")
    public int getOrder() {
        return order;
    }


    public int maxScore() {
        return this.totalTimes * this.onceScore;
    }

}
