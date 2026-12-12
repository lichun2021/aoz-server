package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.configs.PaymentConf;
import com.camelgames.doomsdayserver.configs.Row;

public class CatchFishFoodPayConf extends PaymentConf {

    private int fishFoodNum;
    private String icon;
    private int visible;
    private int dailyCount;
    
    public CatchFishFoodPayConf(Row row, int idx) {
        super(row, idx);
        this.fishFoodNum = row.getCellByName("fishFood").getInt();
        this.icon = row.getCellByName("icon").getString();
        this.visible = row.getCellByName("visible").getInt();
        this.dailyCount = row.getCellByName("daily_cout").getInt();
    }

    public int getFishFoodNum() {
        return fishFoodNum;
    }

    public String getIcon() {
        return icon;
    }

    public int getVisible() {
        return visible;
    }

    public int getDailyCount() {
        return dailyCount;
    }

}
