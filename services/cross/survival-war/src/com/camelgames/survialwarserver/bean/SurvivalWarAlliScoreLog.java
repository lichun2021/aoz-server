package com.camelgames.survialwarserver.bean;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

public class SurvivalWarAlliScoreLog extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;
    public static final String EntryTableName = "survival_alli_score_log";

    private long id;
    private long activityId;
    private int roundId;
    private long warId;
    private long userId;
    private long score;
    private int scoreType;

    transient Object[] oldColumnValue;

    public SurvivalWarAlliScoreLog() {
    }

    public SurvivalWarAlliScoreLog(long activityId, int roundId, long warId, long userId) {
        this.activityId = activityId;
        this.roundId = roundId;
        this.warId = warId;
        this.userId = userId;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.roundId = rs.getInt("round_id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.score = rs.getLong("score");
        this.scoreType = rs.getInt("score_type");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "activity_id", "round_id", "war_id", "user_id", "score", "score_type"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.activityId, this.roundId, this.warId, this.userId, this.score, this.scoreType
        };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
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
    public String getEntryObjectIdColunm() {
        return "id";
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

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void setRoundId(int roundId) {
        this.roundId = roundId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public void setScoreType(int scoreType) {
        this.scoreType = scoreType;
    }
}
