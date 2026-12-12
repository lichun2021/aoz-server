package com.camelgames.doomsdayserver.bean.activity.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

/**
 * @Title: TeamRacingJoinRequest
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingJoinRequest.java
 * @Description: 组队请求
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-08-06
 */
@CacheAnnotation(prefix = "team_racing_req_")
public class TeamRacingJoinRequest extends EntryObject implements SqlObject {


    public static final String EntryTableName = "team_racing_join_request";
    private static final long serialVersionUID = 536343985838384814L;

    private long id;
    private long teamId;
    private long activityId;

    private long userId;
    private long reqTime = Time.nowLong();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.teamId = rs.getLong("team_id");
        this.userId = rs.getLong("user_id");
        this.reqTime = rs.getLong("req_time");
        this.activityId = rs.getLong("activity_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "team_id", "user_id", "req_time", "activity_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.teamId, this.userId, this.reqTime, this.activityId};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{this.userId};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public long getTeamId() {
        return teamId;
    }

    public long getUserId() {
        return userId;
    }

    public long getReqTime() {
        return reqTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setTeamId(long teamId) {
        this.teamId = teamId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setReqTime(long reqTime) {
        this.reqTime = reqTime;
    }


    public int getReqTimeInt() {
        return (int) (this.reqTime / Time.Second);
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }
}