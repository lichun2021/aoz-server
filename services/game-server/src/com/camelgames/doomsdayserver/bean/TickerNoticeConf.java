package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class TickerNoticeConf {

    private long id;
    private TickerNoticeType type;
    private int startTime;
    private int interval;
    private int count;
    private List<Integer> serverList;
    private Map<String, String> contentMap;
    private int targetTime;
    private String channel;

    public void processRow(ResultSet rs) throws Exception {
        this.id = rs.getLong("id");
        this.type = IdEnum.get(TickerNoticeType.class, rs.getInt("type"));
        this.interval = rs.getInt("interval") * 60;
        this.count = rs.getInt("count");
        this.startTime = (int) (rs.getLong("start_time") / 1000);
        this.targetTime = (int) (rs.getLong("target_time") / 1000);
        String contentStr = rs.getString("content");
        if (StringUtils.isEmpty(contentStr)) {
            throw new Exception("The notification content is null, id=" + id);
        }
        contentMap = JsonUtils.fromStringToMap(contentStr);
        if (contentMap == null) {
            throw new Exception("The notification content to map error, content=" + contentStr);
        }
        String serverIdStr = rs.getString("server_id");
        if (serverIdStr != null && serverIdStr.length() > 0) {
            serverList = GameUtility.convertStringArrayToIntegerList(serverIdStr.split(","));
        } else {
            serverList = new ArrayList<Integer>();
        }
        this.channel = rs.getString("channel");
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public TickerNoticeType getType() {
        return type;
    }

    public void setType(TickerNoticeType type) {
        this.type = type;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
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

    public Map<String, String> getContentMap() {
        return contentMap;
    }

    public void setContentMap(Map<String, String> contentMap) {
        this.contentMap = contentMap;
    }

    public List<Integer> getServerList() {
        return serverList;
    }

    public void setServerList(List<Integer> serverList) {
        this.serverList = serverList;
    }

    public int getEndTime() {
        return getStartTime() + (getCount() + 1) * getInterval();

    }

    public int getTargetTime() {
        return targetTime;
    }

    public void setTargetTime(int targetTime) {
        this.targetTime = targetTime;
    }

    public boolean isTimeout() {
        return Time.nowInt() > this.getEndTime();
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }
    
}
