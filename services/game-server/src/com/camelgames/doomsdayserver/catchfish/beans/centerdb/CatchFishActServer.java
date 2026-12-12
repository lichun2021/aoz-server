package com.camelgames.doomsdayserver.catchfish.beans.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "catch_fish_server_")
public class CatchFishActServer extends EntryObject implements SqlObject  {

    private static final long serialVersionUID = 8797411206713859707L;

    public static final String EntryTableName = "catch_fish_server";

    private long id;
    private long activityId;
    private int serverId;
    private boolean rankReward;
    private boolean levelReward;
    private boolean achieveReward;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.serverId = rs.getInt("server_id");
        this.rankReward = rs.getBoolean("rank_reward");
        this.levelReward = rs.getBoolean("level_reward");
        this.achieveReward = rs.getBoolean("achieve_reward");
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.activityId };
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
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "server_id", "rank_reward", "level_reward", "achieve_reward"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id, activityId, serverId, rankReward, levelReward, achieveReward};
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
        return new String[] { "activity_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public boolean isRankReward() {
        return rankReward;
    }

    public void setRankReward(boolean rankReward) {
        this.rankReward = rankReward;
    }

    public boolean isLevelReward() {
        return levelReward;
    }

    public void setLevelReward(boolean levelReward) {
        this.levelReward = levelReward;
    }

    public boolean isAchieveReward() {
        return achieveReward;
    }

    public void setAchieveReward(boolean achieveReward) {
        this.achieveReward = achieveReward;
    }
}
