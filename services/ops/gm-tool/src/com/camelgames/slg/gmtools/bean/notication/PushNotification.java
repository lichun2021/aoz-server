package com.camelgames.slg.gmtools.bean.notication;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class PushNotification {

    private long id;
    private String name;
    private long beginTime;
    private long endTime;
    private String content;
    private int sendCount;
    private int lossDay;
    private int interval;
    private boolean isSend;

    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.interval = rs.getInt("interval");
        this.sendCount = rs.getInt("send_count");
        this.beginTime = rs.getLong("begin_time");
        this.endTime = rs.getLong("end_time");
        this.name = rs.getString("name");
        this.lossDay = rs.getInt("loss_day");
        this.isSend = rs.getBoolean("is_send");
        this.content = rs.getString("content");
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(long beginTime) {
        this.beginTime = beginTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public int getSendCount() {
        return sendCount;
    }

    public void setSendCount(int sendCount) {
        this.sendCount = sendCount;
    }

    public int getLossDay() {
        return lossDay;
    }

    public void setLossDay(int lossDay) {
        this.lossDay = lossDay;
    }

    public boolean isSend() {
        return isSend;
    }

    public void setSend(boolean isSend) {
        this.isSend = isSend;
    }

    public Map toMap() {
        Map map = new HashMap();
        map.put("id", id);
        map.put("name", name);
        map.put("begin_time", beginTime);
        map.put("begin_time", endTime);
        map.put("interval", interval);
        map.put("send_count", sendCount);
        map.put("loss_day", lossDay);
        map.put("isSend", isSend);
        map.put("content", content);

        return map;
    }
}
