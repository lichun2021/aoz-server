package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "rank_board_daily_reward")
public class RankBoardDailyReward extends EntryObject implements SqlObject{

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "rank_board_daily_reward";

    private long userId;
    private long lastStarRewardTime; // 最近一次领取星球榜奖励的时间
    private long lastWorldRewardTime; // 最近一次领取本服榜奖励的时间
    private boolean starRewardStatus; // 是否能领取星球奖励
    private boolean worldRewardStatus; // 是否能领取本服奖励

    private transient Object[] oldColumnValue;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.lastStarRewardTime = rs.getLong("last_star_reward_time");
        this.lastWorldRewardTime = rs.getLong("last_world_reward_time");
        this.starRewardStatus = rs.getBoolean("star_reward_status");
        this.worldRewardStatus = rs.getBoolean("world_reward_status");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "last_star_reward_time", "last_world_reward_time", "star_reward_status", "world_reward_status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.lastStarRewardTime, this.lastWorldRewardTime, this.starRewardStatus, this.worldRewardStatus };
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
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
    
    public long getLastStarRewardTime() {
        return lastStarRewardTime;
    }
    
    public void setLastStarRewardTime(long time) {
        lastStarRewardTime = time;
    }
    
    public long getLastWorldRewardTime() {
        return lastWorldRewardTime;
    }
    
    public void setLastWorldRewardTime(long time) {
        lastWorldRewardTime = time;
    }
    
    public boolean getStarRewardStatus() {
        return !Time.isSameDay(lastStarRewardTime, Time.nowLong());
    }
    
    public void setStarRewardStatus(boolean status) {
        this.starRewardStatus = status;
    }
    
    public boolean getWorldRewardStatus() {
        return !Time.isSameDay(lastWorldRewardTime, Time.nowLong());
    }
    
    public void setWorldRewardStatus(boolean status) {
        this.worldRewardStatus = status;
    }
}
