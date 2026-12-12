package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "survival_war_user_record_")
public class SurvivalWarUserRecord extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_war_user_record";

    private long id;
    private long userId;
    private long allianceId;
    private int seasonId;
    private int roundId;
    private long warId;
    private int rank;
    private int ladderXP;
    private long score;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.seasonId = rs.getInt("season_id");
        this.roundId = rs.getInt("round_id");
        this.warId = rs.getInt("war_id");
        this.rank = rs.getInt("rank");
        this.ladderXP = rs.getInt("ladder_xp");
        this.score = rs.getLong("score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "alliance_id", "season_id", "round_id", "war_id", "`rank`", "ladder_xp", "score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {this.id, this.userId, this.allianceId, this.seasonId, this.roundId, this.warId, this.rank, this.ladderXP, this.score };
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
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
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
    public String getEntryTableName() {
        return EntryTableName;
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

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getSeasonId() {
        return seasonId;
    }

    public void setSeasonId(int seasonId) {
        this.seasonId = seasonId;
    }

    public int getRoundId() {
        return roundId;
    }

    public void setRoundId(int roundId) {
        this.roundId = roundId;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public int getLadderXP() {
        return ladderXP;
    }

    public void setLadderXP(int ladderXP) {
        this.ladderXP = ladderXP;
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }
}
