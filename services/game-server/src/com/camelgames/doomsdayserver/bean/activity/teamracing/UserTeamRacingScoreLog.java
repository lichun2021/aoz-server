package com.camelgames.doomsdayserver.bean.activity.teamracing;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * @Title: UserTeamRacingScoreLog
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingScoreLog.java
 * @Description: 比赛获取分值对象
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-08-06
 */
@CacheAnnotation(prefix = "user_team_racing_score_log", merge = true, transfer = true)
public class UserTeamRacingScoreLog extends EntryObject implements SqlObject {


    public static final String EntryTableName = "user_team_racing_score_log";
    private static final long serialVersionUID = 3863800505541406177L;

    long id;
    long activityId;
    long userId;
    int runIdx;
    int runScore;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        activityId = rs.getLong("activity_id");
        userId = rs.getLong("user_id");
        this.runIdx = rs.getInt("run_idx");
        this.runScore = rs.getInt("run_score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "activity_id", "user_id", "run_idx", "run_score"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, activityId, userId, this.runIdx, this.runScore};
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
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    public int getRunIdx() {
        return runIdx;
    }

    public void setRunIdx(int runIdx) {
        this.runIdx = runIdx;
    }

    public int getRunScore() {
        return runScore;
    }

    public void setRunScore(int runScore) {
        this.runScore = runScore;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }
}