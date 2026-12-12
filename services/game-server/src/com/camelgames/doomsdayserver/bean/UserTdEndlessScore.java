package com.camelgames.doomsdayserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 
 * @author ocean 玩家每周的无尽成绩记录
 */
@CacheAnnotation(prefix = "u_td_endless_score")
public class UserTdEndlessScore extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -312371986458638409L;

    private final transient String EntryTableName = "user_td_endless_score";

    protected transient Object[] oldColumnValue;

    protected long id;
    protected long userId;
    protected int weekStartTime;
    protected int maxScore;
    protected int maxScoreTime;
    protected int rank;
    protected boolean getReward;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.maxScore = rs.getInt("max_score");
        this.weekStartTime = rs.getInt("week_start_time");
        this.maxScoreTime = rs.getInt("max_score_time");
        this.rank = rs.getInt("rank");
        this.getReward = rs.getBoolean("get_reward");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "week_start_time", "max_score", "max_score_time", "`rank`", "get_reward" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, weekStartTime, maxScore, maxScoreTime, rank, getReward };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    public int getWeekStartTime() {
        return weekStartTime;
    }

    public void setWeekStartTime(int weekStartTime) {
        this.weekStartTime = weekStartTime;
    }

    public int getMaxScoreTime() {
        return maxScoreTime;
    }

    public void setMaxScoreTime(int maxScoreTime) {
        this.maxScoreTime = maxScoreTime;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public boolean isGetReward() {
        return getReward;
    }

    public void setGetReward(boolean getReward) {
        this.getReward = getReward;
    }

}

