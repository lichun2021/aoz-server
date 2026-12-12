package com.camelgames.doomsdayserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "u_a_boss")
public class UserAllianceBoss extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = -8102529832633069388L;

    public static final transient String EntryTableName = "user_alliance_boss";

    private long id;
    private long userId;
    private long globalStateId;
    private int killCount;
    private int score;
    private int fightCount;
    private long allianceId;
    private long lastRefreshTime;

    transient private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.globalStateId = rs.getLong("global_state_id");
        this.killCount = rs.getInt("kill_count");
        this.score = rs.getInt("score");
        this.fightCount = rs.getInt("fight_count");
        this.allianceId = rs.getLong("alliance_id");
        this.lastRefreshTime = rs.getLong("last_refresh_time");

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "global_state_id", "kill_count", "score", "fight_count", "alliance_id", "last_refresh_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, globalStateId, killCount, score, fightCount, allianceId, lastRefreshTime };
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
        return new String[] { "score", "kill_count", "fight_count" };
    }

    @Override
    public boolean isArrayElement() {
        return false;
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
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void addScore(int personScore) {
        this.score = this.score + personScore;
    }

    public void addFightCount() {
        this.fightCount++;
    }

    public void addKillCount() {
        this.killCount++;
    }

    public long getGlobalStateId() {
        return globalStateId;
    }

    public void setUserId(long userId2) {
        this.userId = userId2;

    }

    public void setGlobalStateId(long globalStateId2) {
        this.globalStateId = globalStateId2;

    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getFightCount() {
        return fightCount;
    }

    public void setFightCount(int fightCount) {
        this.fightCount = fightCount;
    }

    public long getUserId() {
        return userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getLastRefreshTime() {
        return lastRefreshTime;
    }

    public void setLastRefreshTime(long lastRefreshTime) {
        this.lastRefreshTime = lastRefreshTime;
    }
}
