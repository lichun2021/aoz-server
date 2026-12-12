package com.camelgames.slg.gmtools.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

public class AllianceInfo {
    long id;
    String shortName;
    int serverId;
    final public static long NO_ALLIANCE = 0;

    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        shortName = rs.getString("short_name");
        serverId = rs.getInt("server_id");
    }

    public long getId() {
        return id;
    }

    public void setId(long userId) {
        this.id = userId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }
}
