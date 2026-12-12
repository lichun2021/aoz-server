package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "u_bp_t_")
public class UserBattlePassTask extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -2163802074196219090L;

    public static final String EntryTableName = "user_battle_pass_task";

    public static final int DefaultTimes = 1;

    private long id;
    private long userId;
    private long activityId;
    private int taskIndex;
    private int targetCount;
    private boolean finish;
    private long refreshTime = Time.nowLong();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.taskIndex = rs.getInt("task_index");
        this.targetCount = rs.getInt("target_count");
        this.finish = rs.getBoolean("finish");
        this.refreshTime = rs.getLong("refresh_time");
    }

    public void init(long userId, long activityId, int taskIndex) {
        this.userId = userId;
        this.activityId = activityId;
        this.taskIndex = taskIndex;
        this.reset();
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "task_index", "target_count", "finish", "refresh_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.activityId, this.taskIndex, this.targetCount, this.finish, this.refreshTime };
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
        return new String[] { "user_id" };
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
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getTargetCount() {
        return targetCount;
    }

    public void setTargetCount(int targetCount) {
        this.targetCount = targetCount;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }


    public boolean needClear() {
        return !Time.isSameDay(this.refreshTime, Time.nowLong());
    }

    public void reset() {
        this.refreshTime = Time.nowLong();
        this.targetCount = 0;
        this.finish = false;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getTaskIndex() {
        return taskIndex;
    }

    public void setTaskIndex(int taskIndex) {
        this.taskIndex = taskIndex;
    }

    public boolean isFinish() {
        return finish;
    }

    public void setFinish(boolean finish) {
        this.finish = finish;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}