package com.camelgames.doomsdayserver.service.antiindulged;

import java.util.Map;

import com.camelgames.doomsdayserver.configs.Row;

public class AntiIndulgedConstantConf {

    private int weekendPlayTime;
    private int weekdayPlayTime;
    private int sleepTimeStart;
    private int sleepTimeEnd;
    private int maxPlayTime;

    public void init(Map<String, Row> rowMap) {
        this.weekendPlayTime = (int) (rowMap.get("weekendPlayTime").getCellByName("value").getFloat() * 3600);
        this.weekdayPlayTime = (int) (rowMap.get("weekdayPlayTime").getCellByName("value").getFloat() * 3600);
        this.sleepTimeStart = rowMap.get("sleepTimeStart").getCellByName("value").getInt() * 3600;
        this.sleepTimeEnd = rowMap.get("sleepTimeEnd").getCellByName("value").getInt() * 3600;
        this.maxPlayTime = rowMap.get("maxPlayTime").getCellByName("value").getInt(1) * 3600;
    }

    public int getWeekendPlayTime() {
        return weekendPlayTime;
    }

    public int getWeekdayPlayTime() {
        return weekdayPlayTime;
    }

    public int getSleepTimeStart() {
        return sleepTimeStart;
    }

    public int getSleepTimeEnd() {
        return sleepTimeEnd;
    }

    public int getMaxPlayTime() {
        return maxPlayTime;
    }

}
