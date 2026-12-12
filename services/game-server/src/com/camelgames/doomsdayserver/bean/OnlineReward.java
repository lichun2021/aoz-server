package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "online_r")
public class OnlineReward extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "online_reward";

    private long userId;
    private int signInDays; // 领取登录奖励的天数
    private long signInRewardTime; // 登录奖励领取的时间
    private long lastRefreshTime; // 最后一次刷新登录天数的时间

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.signInDays = rs.getInt("sign_in_days");
        this.signInRewardTime = rs.getLong("sign_in_reward_time");
        this.lastRefreshTime = rs.getLong("last_refresh_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "sign_in_days", "sign_in_reward_time", "last_refresh_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.signInDays, this.signInRewardTime, this.lastRefreshTime };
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getSignInDays() {
        return signInDays;
    }

    public void setSignInDays(int signInDays) {
        this.signInDays = signInDays;
    }

    public long getSignInRewardTime() {
        return signInRewardTime;
    }

    public void setSignInRewardTime(long signInRewardTime) {
        this.signInRewardTime = signInRewardTime;
    }

    public int getSignInRewardTimeInt() {
        return (int) (this.signInRewardTime / Time.Second);
    }

    public Integer showPanel() {
        if (this.signInRewardTime == 0)
            return 1;
        return Time.isSameDay(Time.nowLong(), this.signInRewardTime) ? 0 : 1;
    }

    public long getLastRefreshTime() {
        return lastRefreshTime;
    }

    public void setLastRefreshTime(long lastRefreshTime) {
        this.lastRefreshTime = lastRefreshTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
