package com.camelgames.doomsdayserver.service.antiindulged;

import com.camelgames.doomsdayserver.configs.Row;

public class AntiIndulgedChargeConf {

    private int minAge;
    private int maxAge;
    private int singleLimit;
    private int monthLimit;

    public void init(Row row) {
        this.minAge = row.getCellByName("minAge").getInt();
        this.maxAge = row.getCellByName("maxAge").getInt();
        this.singleLimit = row.getCellByName("singleLimit").getInt();
        this.monthLimit = row.getCellByName("monthLimit").getInt();
    }

    public int getMinAge() {
        return minAge;
    }

    public int getMaxAge() {
        return maxAge;
    }

    public int getSingleLimit() {
        return singleLimit;
    }

    public int getMonthLimit() {
        return monthLimit;
    }

}
