package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf.OpenPowerImproveTask;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "upi_act_info")
public class UserPowerImproveActInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7049359555773785985L;
    public static final String EntryTableName = "user_power_improve_act_info";
    private transient Object[] oldColumnValue;
    public static final long DefaultOwnerId = 1;

    private long activityId;
    private long ownerId = DefaultOwnerId;
    private OpenPowerImproveTask type;
    private int startTime;
    private int endTime;
    private int endViewTime;
    private boolean personalRewardStatus;
    private boolean rankRewardStatus;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.ownerId = rs.getLong("owner_id");
        this.type = OpenPowerImproveTask.get(rs.getInt("type"));
        this.startTime = rs.getInt("start_time");
        this.endTime = rs.getInt("end_time");
        this.endViewTime = rs.getInt("end_view_time");
        this.personalRewardStatus = rs.getBoolean("personal_reward_status");
        this.rankRewardStatus = rs.getBoolean("rank_reward_status");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "owner_id", "type", "start_time", "end_time", "end_view_time", "personal_reward_status", "rank_reward_status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.activityId, this.ownerId, this.type.id(), this.startTime, this.endTime, this.endViewTime,
                this.personalRewardStatus, this.rankRewardStatus };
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
    
    public OpenPowerImproveTask getType() {
        return type;
    }
    
    public void setType(OpenPowerImproveTask type) {
        this.type = type;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public int getEndViewTime() {
        return endViewTime;
    }

    public void setEndViewTime(int endViewTime) {
        this.endViewTime = endViewTime;
    }

    public void setPersonalRewardStatus(boolean status) {
        this.personalRewardStatus = status;
    }
    
    public void setRankRewardStatus(boolean status) {
        this.rankRewardStatus = status;
    }

    public boolean isTimeValid() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }

    public boolean isPersonalRewarded() {
        return personalRewardStatus;
    }
    
    public boolean isRankRewarded() {
        return rankRewardStatus;
    }

}
