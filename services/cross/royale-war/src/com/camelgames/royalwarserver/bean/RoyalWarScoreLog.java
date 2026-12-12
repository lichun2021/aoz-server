package com.camelgames.royalwarserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "royal_war_score_log")
public class RoyalWarScoreLog extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1922910646463249651L;
    public static final String EntryTableName = "royal_war_score_log";

    private long id;
    private long userId;
    private long warId;
    private long battleId;
    private long battleField;
    private int warStatus;
    private int score;
    private int scoreType;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.battleId = rs.getLong("battle_id");
        this.battleField = rs.getLong("battle_field");
        this.warStatus = rs.getInt("war_status");
        this.score = rs.getInt("score");
        this.scoreType = rs.getInt("score_type");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "battle_id", "battle_field", "war_status", "score", "score_type" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, this.battleId, this.battleField, this.warStatus, this.score, this.scoreType };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setWarStatus(int warStatus) {
        this.warStatus = warStatus;
    }

    public void setBattleId(long battleId) {
        this.battleId = battleId;
    }

    public void setBattleField(long battleField) {
        this.battleField = battleField;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setScoreType(int scoreType) {
        this.scoreType = scoreType;
    }
}
