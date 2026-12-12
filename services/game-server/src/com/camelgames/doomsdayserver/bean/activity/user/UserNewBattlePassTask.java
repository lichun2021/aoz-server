package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_nbp_t_")
public class UserNewBattlePassTask extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 716680031197508101L;

    public static final String EntryTableName = "user_new_battle_pass_task";

    public static final int DefaultTimes = 1;

    private long id;
    private long userId;
    private long activityId;
    private int taskId;
    private int curVal;
    private boolean finish;
    private boolean commonReward;
    private long commonRewardTime;
    private boolean seniorReward;
    private long seniorRewardTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.taskId = rs.getInt("task_id");
        this.curVal = rs.getInt("cur_val");
        this.finish = rs.getBoolean("finish");
        this.commonReward = rs.getBoolean("common_reward");
        this.commonRewardTime = rs.getLong("common_reward_time");
        this.seniorReward = rs.getBoolean("senior_reward");
        this.seniorRewardTime = rs.getLong("senior_reward_time");
    }

    public void init(long userId, long activityId, int taskId) {
        this.userId = userId;
        this.activityId = activityId;
        this.taskId = taskId;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "task_id", "cur_val", "finish", "common_reward", "senior_reward", "common_reward_time",
                "senior_reward_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.activityId, this.taskId, this.curVal, this.finish, this.commonReward, this.seniorReward,
                commonRewardTime, seniorRewardTime };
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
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

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public boolean isCommonReward() {
        return commonReward;
    }

    public void setCommonReward(boolean commonReward) {
        this.commonReward = commonReward;
    }

    public boolean isSeniorReward() {
        return seniorReward;
    }

    public void setSeniorReward(boolean seniorReward) {
        this.seniorReward = seniorReward;
    }

    public int getCurVal() {
        return curVal;
    }

    public void setCurVal(int curVal) {
        this.curVal = curVal;
    }

    public long getCommonRewardTime() {
        return commonRewardTime;
    }

    public void setCommonRewardTime(long commonRewardTime) {
        this.commonRewardTime = commonRewardTime;
    }

    public long getSeniorRewardTime() {
        return seniorRewardTime;
    }

    public void setSeniorRewardTime(long seniorRewardTime) {
        this.seniorRewardTime = seniorRewardTime;
    }

}