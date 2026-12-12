package com.camelgames.slg.gmtools.bean.Activity;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ActivityEffect {
private int id;
private int serverId;
private int activityId;
private int enable;

public int getEnable() {
    return enable;
}
public void setEnable(int enable) {
    this.enable = enable;
}
public int getId() {
    return id;
}
public void setId(int id) {
    this.id = id;
}


public int getServerId() {
    return serverId;
}
public void setServerId(int serverId) {
    this.serverId = serverId;
}
public int getActivityId() {
    return activityId;
}
public void setActivityId(int activityId) {
    this.activityId = activityId;
}

public void processRow(ResultSet rs) throws SQLException {  
    this.id=rs.getInt("id");
    this.serverId = rs.getInt("server_id");
    this.activityId = rs.getInt("activity_id");
    this.enable = rs.getInt("enable");
}

}
