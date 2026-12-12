package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "cross_new_lottery_rank")
public class CrossNewLotteryRank extends EntryObject implements SqlObject {
    
    private static final long serialVersionUID = 324155739253103586L;
    public transient final static String EntryTableName = "cross_new_lottery_rank";
    private transient Object[] oldColumnValue;
    
    private long id;
    private long userId;
    private int serverId;
    private int groupId;
    private long activityId;
    private String name;
    private String allianceShortName;
    private int totalTimes;
    private long lastBigRewardTime;
    private long lastUpdateRankTime;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.groupId = rs.getInt("group_id");
        this.activityId = rs.getLong("activity_id");
        this.name = rs.getString("name");
        this.allianceShortName = rs.getString("alliance_short_name");
        this.totalTimes = rs.getInt("total_times");
        this.lastBigRewardTime = rs.getLong("last_big_reward_time");
        this.lastUpdateRankTime = rs.getLong("last_update_rank_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "server_id", "group_id", "activity_id", "name", "alliance_short_name", "total_times", "last_big_reward_time", "last_update_rank_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, serverId, groupId, activityId, name, allianceShortName, totalTimes, lastBigRewardTime, lastUpdateRankTime };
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
        return new String[] {"user_id"};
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
        return new long[] {userId};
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
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public long getUserId() {
        return userId;
    }
    public void setUserId(long id) {
        this.userId = id;
    }
    
    public int getServerId() {
        return serverId;
    }
    
    public void setServerId(int id) {
        serverId = id;
    }
    
    public int getGroupId() {
        return groupId;
    }
    
    public void setGroupId(int id) {
        this.groupId = id;
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public void setActivityId(long id) {
        activityId = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String s) {
        name = s;
    }
    
    public String getAllianceShortName() {
        return allianceShortName;
    }
    
    public void setAllianceShortName(String s) {
        allianceShortName = s;
    }
    
    public int getTotalTimes() {
        return totalTimes;
    }
    
    public void setTotalTimes(int times) {
        totalTimes = times;
    }
    
    public long getLastBigRewardTime() {
        return lastBigRewardTime;
    }
    
    public void setLastBigRewardTime(long time) {
        lastBigRewardTime = time;
    }
    
    public long getLastUpdateRankTime() {
        return lastUpdateRankTime;
    }
    
    public void setLastUpdateRankTime(long time) {
        lastUpdateRankTime = time;
    }
}
