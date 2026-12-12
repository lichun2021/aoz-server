package com.camelgames.slg.gmtools.bean.configs.workingservers;

import java.util.Map;

public class Zone {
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

    public static Zone fromMap(Map data) {
        Zone zone = new Zone();
        zone.id = (Integer) data.get(WorkingGroupConfigKeyConstants.zoneId);
        zone.name=(String)data.get(WorkingGroupConfigKeyConstants.name);
        return zone;
    }
}
