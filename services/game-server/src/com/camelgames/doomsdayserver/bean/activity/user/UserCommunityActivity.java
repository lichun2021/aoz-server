package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "UserCommunityActivity_")
public class UserCommunityActivity extends UserActivityBasic {

    private long lastPopTime;
    private long rewardTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.lastPopTime = rs.getLong("last_pop_time");
        this.rewardTime = rs.getLong("reward_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "last_pop_time", "reward_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.lastPopTime, rewardTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return "user_community_activity";
    }

    public long getLastPopTime() {
        return lastPopTime;
    }

    public void setLastPopTime(long lastPopTime) {
        this.lastPopTime = lastPopTime;
    }

    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }
}
