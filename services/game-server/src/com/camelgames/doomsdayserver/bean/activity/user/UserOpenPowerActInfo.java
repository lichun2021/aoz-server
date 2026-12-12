package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "user_open_power_act_info_")
public class UserOpenPowerActInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "user_open_power_act_info";

    public static final long DefaultOwnerId = 1;

    private transient Object[] oldColumnValue;

    private long activityId;
    private long ownerId = DefaultOwnerId;
    private long startTime;
    private long endTime;
    private long rewardTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.ownerId = rs.getLong("owner_id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.rewardTime = rs.getLong("reward_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "owner_id", "start_time", "end_time", "reward_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.activityId, this.ownerId, this.startTime, this.endTime, this.rewardTime };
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
        return new String[] { "owner_id" };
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
        return new long[] { this.ownerId };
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

    public long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(long ownerId) {
        this.ownerId = ownerId;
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

    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    public boolean isTimeValid() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }

    public boolean isReward() {
        return this.rewardTime > 0;
    }

}
