package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "UserRealmExciteAct_")
public class UserRealmExciteAct extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "user_realm_excite_act";

    private transient Object[] oldColumnValue;

    private long activityId;
    private long startTime;
    private long endTime;
    private boolean startTip;
    private boolean rewardTip;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.startTip = rs.getBoolean("start_tip");
        this.rewardTip = rs.getBoolean("reward_tip");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "start_time", "end_time", "start_tip", "reward_tip" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.activityId, this.startTime, this.endTime, this.startTip, this.rewardTip };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public boolean isStartTip() {
        return startTip;
    }

    public void setStartTip(boolean startTip) {
        this.startTip = startTip;
    }

    public boolean isRewardTip() {
        return rewardTip;
    }

    public void setRewardTip(boolean rewardTip) {
        this.rewardTip = rewardTip;
    }

    public boolean isTakeEffect() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }

}