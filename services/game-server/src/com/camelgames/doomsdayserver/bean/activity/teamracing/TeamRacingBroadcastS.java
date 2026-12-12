package com.camelgames.doomsdayserver.bean.activity.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * @Title: TeamRacingBroadcastS
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingBroadcastS.java
 * @Description: 跨服广播数据
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-09-28
 */
@CacheAnnotation(prefix = "team_racing_broadcast_s", merge = true, transfer = true)
public class TeamRacingBroadcastS extends EntryObject implements SqlObject {


    public static final String EntryTableName = "team_racing_broadcast_s";
    private static final long serialVersionUID = 2557510883793000576L;


    long id;
    long activityId;
    int sid;
    String value;
    int addTime;
    int groupId;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        activityId = rs.getLong("activity_id");
        sid = rs.getInt("server_id");
        value = rs.getString("value");
        addTime = rs.getInt("add_time");
        groupId = rs.getInt("group_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "activity_id", "server_id", "value", "add_time", "group_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, activityId, sid, value, addTime, groupId};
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
        return new String[]{"activity_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{id};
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
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public int getSid() {
        return sid;
    }

    public void setSid(int sid) {
        this.sid = sid;
    }

    public int getAddTime() {
        return addTime;
    }

    public void setAddTime(int addTime) {
        this.addTime = addTime;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }
}