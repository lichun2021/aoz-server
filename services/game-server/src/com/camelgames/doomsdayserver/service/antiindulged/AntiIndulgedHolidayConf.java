package com.camelgames.doomsdayserver.service.antiindulged;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.Time;

public class AntiIndulgedHolidayConf {

    private int dateId;
    private int maxPlayTime;

    public void init(Row row) {
        this.dateId = (int) ((Time.getYYYYMMDDTime(row.getCellByName("date_id").getString().trim()) + Time.Hour * 8) / Time.Second);
        this.maxPlayTime = (int) (row.getCellByName("max_play_time").getFloat() * 3600);
    }

    public int getDateId() {
        return dateId;
    }

    public int getMaxPlayTime() {
        return maxPlayTime;
    }

}
