package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "UserRealmTaskIdx_")
public class UserRealmTaskIdx extends UserActivityBasic {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_realm_task_idx";

    private long startTime;
    private long endTime;
    private int taskId;
    private int curVal;
    private int tarVal;
    private int rewardTime;
    private long uid;
    private int dateId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.taskId = rs.getInt("task_id");
        this.curVal = rs.getInt("cur_val");
        this.tarVal = rs.getInt("tar_val");
        this.rewardTime = rs.getInt("reward_time");
        this.uid = rs.getLong("uid");
        this.dateId = rs.getInt("date_id");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "start_time", "end_time", "task_id", "cur_val", "tar_val", "reward_time", "uid", "date_id" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.startTime, this.endTime, this.taskId, this.curVal, this.tarVal, this.rewardTime, this.uid, this.dateId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getCurVal() {
        return curVal;
    }

    public void setCurVal(int curVal) {
        this.curVal = curVal;
    }

    public int getTarVal() {
        return tarVal;
    }

    public void setTarVal(int tarVal) {
        this.tarVal = tarVal;
    }

    public int getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(int rewardTime) {
        this.rewardTime = rewardTime;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public boolean isReward() {
        return this.rewardTime > 0;
    }

    public boolean isComplete() {
        return this.curVal >= this.tarVal;
    }

    public void addCur(int count) {
        this.curVal = Math.min(this.curVal + count, this.tarVal);
    }

    public long getUid() {
        return uid;
    }

    public void setUid(long uid) {
        this.uid = uid;
    }

    public int getDateId() {
        return dateId;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

}
