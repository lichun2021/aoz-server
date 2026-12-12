package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.user.UserActivityBasic;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "upi_act_rank")
public class UserPowerImproveActRank extends UserActivityBasic {

    private static final long serialVersionUID = -7049359555773785985L;
    private long score;
    private long power;
    private List<Long> taskScore;
    private List<Long> taskTarget;
    private List<Integer> taskStatus;
    private long refreshTime;
    private List<Long> powerRecord;
    private boolean rankRewarded;

    public static final String EntryTableName = "user_power_improve_act_rank";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        score = rs.getLong("score");
        power = rs.getLong("power");
        taskScore = GameUtility.convertStringToList(rs.getString("task_score"), Long.class);
        taskTarget = GameUtility.convertStringToList(rs.getString("task_target"), Long.class);
        taskStatus = GameUtility.convertStringToList(rs.getString("task_status"), Integer.class);
        refreshTime = rs.getLong("refresh_time");
        powerRecord = GameUtility.convertStringToList(rs.getString("power_record"), Long.class);
        rankRewarded = rs.getBoolean("rank_rewarded");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }
    
    @Override
    protected String[] getExtraColumns() {
        return new String[] { "score", "power", "task_score", "task_target", "task_status", "refresh_time", "power_record", "rank_rewarded" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { score, power, GameUtility.convertListToString(taskScore), GameUtility.convertListToString(taskTarget),
                GameUtility.convertListToString(taskStatus), refreshTime, GameUtility.convertListToString(powerRecord), rankRewarded};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getScore() {
        return score;
    }
    
    public void setScore(long score) {
        this.score = score;
    }
    
    public long getPower() {
        return power;
    }
    
    public void setPower(long power) {
        this.power = power;
    }
    
    public List<Long> getTaskScore() {
        return taskScore;
    }
    
    public void setTaskScore(List<Long> taskScore) {
        this.taskScore = taskScore;
    }
    
    public List<Long> getTaskTarget() {
        return taskTarget;
    }
    
    public void setTaskTarget(List<Long> taskTarget) {
        this.taskTarget = taskTarget;
    }
    
    public List<Integer> getTaskStatus() {
        return taskStatus;
    }
    
    public void setTaskStatus(List<Integer> taskStatus) {
        this.taskStatus = taskStatus;
    }

    public long getRefreshTime() {
        return refreshTime;
    }
    
    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }
    
    public void addScore(long score) {
        this.score = Math.max(0, this.score + score);
    }
    
    public List<Long> getPowerRecord() {
        return powerRecord;
    }
    
    public void setPowerRecord(List<Long> powerRecord) {
        this.powerRecord = powerRecord;
    }
    
    public boolean isRankRewarded() {
        return rankRewarded;
    }
    
    public void setRankRewarded(boolean rewarded) {
        this.rankRewarded = rewarded;
    }

}