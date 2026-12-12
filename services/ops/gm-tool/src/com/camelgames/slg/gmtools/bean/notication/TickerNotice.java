package com.camelgames.slg.gmtools.bean.notication;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TickerNotice {

    private long id;
    private int type;
    private long startTime;
    private int interval;
    private int count;
    private String serverList;
    private String content;
    private long targetTime;
    private String channels;

    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.type = rs.getInt("type");
        this.interval = rs.getInt("interval");
        this.count = rs.getInt("count");
        this.startTime = rs.getLong("start_time");
        this.targetTime = rs.getLong("target_time");
        this.serverList = rs.getString("server_id");
        this.content = rs.getString("content");
        this.channels = rs.getString("channel");
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public String getServerList() {
        return serverList;
    }

    public void setServerList(String serverList) {
        this.serverList = serverList;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getTargetTime() {
        return targetTime;
    }

    public void setTargetTime(long targetTime) {
        this.targetTime = targetTime;
    }

    public String getChannels() {
        return channels;
    }

    public void setChannels(String channels) {
        this.channels = channels;
    }

}
