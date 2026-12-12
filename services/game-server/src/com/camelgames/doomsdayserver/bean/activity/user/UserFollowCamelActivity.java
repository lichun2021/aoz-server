package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "UserFollowCamelActivity_")
public class UserFollowCamelActivity extends UserActivityBasic {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "user_follow_camel_activity";

    private int followTime;
    private int rewardTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.followTime = rs.getInt("follow_time");
        this.rewardTime = rs.getInt("reward_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "follow_time", "reward_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.followTime, this.rewardTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getFollowTime() {
        return followTime;
    }

    public void setFollowTime(int followTime) {
        this.followTime = followTime;
    }

    public int getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(int rewardTime) {
        this.rewardTime = rewardTime;
    }

    public boolean isFollow() {
        return this.followTime > 0;
    }

    public boolean isReward() {
        return this.rewardTime > 0;
    }

}
