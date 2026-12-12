package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "u_pop_panel_act")
public class UserPopPanelActivity extends UserActivityBasic {

    private static final long serialVersionUID = 860367674551888866L;

    public static final String EntryTableName = "user_activity_pop_panel";

    private int type;
    private long relatedId;
    // 固定一天弹一次, 这个字段记录弹出的天数
    private int popDayTimes;
    private long popLastTime;

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(long relatedId) {
        this.relatedId = relatedId;
    }

    public int getPopDayTimes() {
        return popDayTimes;
    }

    public void setPopDayTimes(int popDayTimes) {
        this.popDayTimes = popDayTimes;
    }

    public long getPopLastTime() {
        return popLastTime;
    }

    public void setPopLastTime(long popLastTime) {
        this.popLastTime = popLastTime;
    }

    public static String getEntrytablename() {
        return EntryTableName;
    }

    @Override
    public String toString() {
        return id + "," + userId + "," + activityId + "," + relatedId + "," + popDayTimes + "," + popLastTime;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        type = rs.getInt("type");
        relatedId = rs.getLong("related_id");
        popDayTimes = rs.getInt("pop_day_times");
        popLastTime = rs.getLong("pop_last_time");
    }
    
    @Override
    protected String[] getExtraColumns() {
        return new String[] { "type", "related_id", "pop_day_times", "pop_last_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { type, relatedId, popDayTimes, popLastTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
