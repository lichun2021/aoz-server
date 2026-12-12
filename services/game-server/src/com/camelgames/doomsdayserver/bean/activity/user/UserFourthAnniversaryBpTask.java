package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "u_f_a_bp_t_")
public class UserFourthAnniversaryBpTask extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -827814283298643049L;

    public static final String EntryTableName = "user_fourth_anniversary_bp_task";

    private long id;
    private long userId;
    private long activityId;
    private int taskId;
    // 任务进度
    private int count;
    // 任务进度变化的时间
    private int updateCountTime;
    // 完成次数
    private int finishCount;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.taskId = rs.getInt("task_id");
        this.count = rs.getInt("count");
        this.updateCountTime = rs.getInt("update_count_time");
        this.finishCount = rs.getInt("finish_count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "activity_id", "task_id", "count", "update_count_time", "finish_count"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.activityId, this.taskId, this.count, this.updateCountTime, this.finishCount};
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
        setUpdateCountTime(Time.nowInt());
    }

    public void addCount(int count) {
        this.count += count;
        setUpdateCountTime(Time.nowInt());
    }

    public int getUpdateCountTime() {
        return updateCountTime;
    }

    public void setUpdateCountTime(int updateCountTime) {
        this.updateCountTime = updateCountTime;
    }

    public boolean isSameDay(int now) {
        return Time.isSameDay(this.updateCountTime * 1000L, now * 1000L);
    }

    public int getFinishCount() {
        return finishCount;
    }

    public void setFinishCount(int finishCount) {
        this.finishCount = finishCount;
    }

    public void addFinishCount(int count) {
        this.finishCount += count;
    }


}