package com.camelgames.doomsdayserver.crosslaba.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "cross_laba_act_user")
public class CrossLabaActUser extends EntryObject implements SqlObject, Comparable {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "cross_laba_act_user";

    long id;
    long userId;
    long activityId;
    int rewardId;
    int rewrdCount; // 单奖数量
    int rate; // 翻倍数量
    int rewardTime;
    int lastTime;
    int dayCount;
    int totalCount;
    List<Integer> lastReward = Lists.newArrayList();
    long groupId;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.rewardId = rs.getInt("reward_id");
        this.rewrdCount = rs.getInt("reward_count");
        this.rate = rs.getInt("rate");
        this.rewardTime = rs.getInt("reward_time");
        this.lastTime = rs.getInt("last_time");
        this.totalCount = rs.getInt("total_count");
        this.dayCount = rs.getInt("day_count");
        this.lastReward = GameUtility.convertStringToList(rs.getString("last_reward"), Integer.class);
        this.groupId = rs.getLong("group_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "reward_id", "reward_time", "reward_count", "rate", "last_time", "day_count", "total_count", "last_reward", "group_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, rewardId, rewardTime, rewrdCount, rate, lastTime, dayCount, totalCount, GameUtility.convertListToString(lastReward), this.groupId };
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getRewardId() {
        return rewardId;
    }

    public void setRewardId(int rewardId) {
        this.rewardId = rewardId;
    }

    public int getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(int rewardTime) {
        this.rewardTime = rewardTime;
    }

    public int getRewrdCount() {
        return rewrdCount;
    }

    public void setRewrdCount(int rewrdCount) {
        this.rewrdCount = rewrdCount;
    }

    public int getRate() {
        return rate;
    }

    public void setRate(int rate) {
        this.rate = rate;
    }

    public int getLastTime() {
        return lastTime;
    }

    public void setLastTime(int lastTime) {
        this.lastTime = lastTime;
    }

    public int getDayCount() {
        return dayCount;
    }

    public void setDayCount(int dayCount) {
        this.dayCount = dayCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public List<Integer> getLastReward() {
        return lastReward;
    }

    public void setLastReward(List<Integer> lastReward) {
        this.lastReward = lastReward;
    }

    public long getGroupId() {
        return groupId;
    }

    public void setGroupId(long groupId) {
        this.groupId = groupId;
    }

    @Override
    public int compareTo(Object arg0) {
        CrossLabaActUser u = (CrossLabaActUser) arg0;
        if (u.rewardTime != this.rewardTime) {
            return Integer.compare(u.rewardTime, this.rewardTime);
        }
        return Long.compare(u.id, this.id);
    }

}