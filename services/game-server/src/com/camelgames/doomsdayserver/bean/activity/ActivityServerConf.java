package com.camelgames.doomsdayserver.bean.activity;

import java.sql.ResultSet;

public class ActivityServerConf {

    private int id;
    private int activityId;
    private int serverId;
    private int enable;

    public void processRow(ResultSet rs) throws Exception {
        this.id = rs.getInt("id");
        this.activityId = rs.getInt("activity_id");
        this.serverId = rs.getInt("server_id");
        this.enable = rs.getInt("enable");
    }

    public int getId() {
        return id;
    }

    public int getActivityId() {
        return activityId;
    }

    public int getServerId() {
        return serverId;
    }

    public int getEnable() {
        return enable;
    }

}
