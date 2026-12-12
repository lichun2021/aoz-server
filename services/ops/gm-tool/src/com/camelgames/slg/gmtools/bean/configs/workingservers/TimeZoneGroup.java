package com.camelgames.slg.gmtools.bean.configs.workingservers;

import java.util.Map;

public class TimeZoneGroup {
    int id;
    String name;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static TimeZoneGroup fromMap(Map data) {
        TimeZoneGroup timeZone = new TimeZoneGroup();
        timeZone.id = (Integer) data.get(WorkingGroupConfigKeyConstants.zoneId);
        timeZone.name=(String)data.get(WorkingGroupConfigKeyConstants.offset);
        return timeZone;
    }
}
