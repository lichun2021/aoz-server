package com.camelgames.doomsdayserver.bean.activity;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "act_incity_war_state")
public class ActivityInCitywarState extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1682792768975713320L;
    public static final transient String EntryTableName = "activity_incity_war_state";
    private long activityId;
    private long dailyScoreRewardTime;
    private long finalRankTime;
    private long levelRewardTime;
    private long top10MailTime;
    private int groupId;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.dailyScoreRewardTime = rs.getLong("daily_score_reward_time");
        this.finalRankTime = rs.getLong("final_rank_time");
        this.levelRewardTime = rs.getLong("level_reward_time");
        this.top10MailTime = rs.getLong("top10_mail_time");
        this.groupId = rs.getInt("group_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "daily_score_reward_time", "final_rank_time", "level_reward_time", "top10_mail_time", "group_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { activityId, dailyScoreRewardTime, finalRankTime, levelRewardTime, top10MailTime, groupId };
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
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.activityId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.activityId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.activityId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActivityId() {
        return this.activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public long getDailyScoreRewardTime() {
        return dailyScoreRewardTime;
    }

    public void setDailyScoreRewardTime(long dailyScoreRewardTime) {
        this.dailyScoreRewardTime = dailyScoreRewardTime;
    }

    public long getFinalRankTime() {
        return finalRankTime;
    }

    public void setFinalRankTime(long finalRankTime) {
        this.finalRankTime = finalRankTime;
    }

    public long getLevelRewardTime() {
        return levelRewardTime;
    }

    public void setLevelRewardTime(long levelRewardTime) {
        this.levelRewardTime = levelRewardTime;
    }

    public long getTop10MailTime() {
        return top10MailTime;
    }

    public void setTop10MailTime(long top10MailTime) {
        this.top10MailTime = top10MailTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }
}
