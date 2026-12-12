package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.bean.activity.common.ActivityMonsterConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "act_boss_st")
public class ActivityMonsterState extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1763258668560281561L;
    public static final String entryTableName = "activity_monster_state";
    private long id;
    private long startTime;
    private long endTime;
    private long activityId;

    // 0:未初始化,1:开启 但没有完成怪物初始化,2:开启,并且已经完成怪物初始化
    private int state;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.activityId = rs.getLong("activity_id");
        this.state = rs.getInt("state");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "start_time", "end_time", "activity_id", "state" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, startTime, endTime, activityId, state };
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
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
        return entryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void reset() {
        this.state = 0;
        this.activityId = 0;
        this.startTime = 0;
        this.endTime = 0;

    }

    public boolean isValid() {
        return state != 0;
    }

    public boolean isNotInitail() {
        return state == 0;
    }

    public boolean isCompleteInitialMonster() {
        return state == 2;
    }

    public void markCompleteInitialMonster() {
        this.state = 2;
    }

    public void markActive() {
        this.state = 1;
    }

    public void copyState(ActivityMonsterState state2) {
        this.activityId = state2.activityId;
        this.startTime = state2.startTime;
        this.endTime = state2.endTime;
        this.state = state2.state;
    }

    public void initByConf(ActivityMonsterConf currentConf) {
        this.activityId = currentConf.getBase().getId();
        this.startTime = currentConf.getBase().getBeginTime() * 1000L;
        this.endTime = currentConf.getBase().getEndTime() * 1000L;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
