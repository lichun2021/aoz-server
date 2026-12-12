package com.camelgames.doomsdayserver.bean.activity.common;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ThirdAnniversarySubActConf extends MessageBase {
    long id;
    String title;
    String icon;
    String startTimeStr;
    String endTimeStr;
    long startTime;
    long endTime;
    long jumpId;
    int type;
    
    public ThirdAnniversarySubActConf() {}
    public ThirdAnniversarySubActConf(Row row) {
        id = row.getCellByName("id").getLong();
        icon = row.getCellByName("icon").getString();
        jumpId = row.getCellByName("jump").getLong();
        type = row.getCellByName("type").getInt();
        startTimeStr = row.getCellByName("startTime").getString();
        endTimeStr = row.getCellByName("endTime").getString();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            Date startDate = format.parse(startTimeStr);
            startTime = startDate.getTime() / 1000;
        } catch (Exception e) {
            startTime = -1;
        }
        try {
            Date endDate = format.parse(endTimeStr);
            endTime = endDate.getTime() / 1000;
        } catch (Exception e) {
            endTime = -1;
        }
    }
    
    @MessageField(name = "aid", comments = "活动id")
    public long getId() {
        return id;
    }
    
    @MessageField(name = "t", comments = "活动标题")
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String t) {
        title = t;
    }
    
    @MessageField(name = "icon", comments = "活动icon")
    public String getIcon() {
        return icon;
    }
    
    @MessageField(name = "st", comments = "活动开始时间戳， 单位秒")
    public long getStartTime() {
        return startTime;
    }
    
    @MessageField(name = "et", comments = "活动结束时间戳, 单位秒")
    public long getEndTime() {
        return endTime;
    }
    
    @MessageField(name = "sts", comments = "活动开始时间戳字符串")
    public String getStartTimeStr() {
        return startTimeStr;
    }
    
    @MessageField(name = "ets", comments = "活动结束时间戳字符串")
    public String getEndTimeStr() {
        return endTimeStr;
    }
    
    @MessageField(name = "jid", comments = "活动跳转id")
    public long getJumpId() {
        return jumpId;
    }
    
    @MessageField(name = "ty", comments = "跳转类型")
    public int getType() {
        return type;
    }
}
