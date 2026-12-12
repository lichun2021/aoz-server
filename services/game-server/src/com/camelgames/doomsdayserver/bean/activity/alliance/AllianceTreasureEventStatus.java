package com.camelgames.doomsdayserver.bean.activity.alliance;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alliance_treasure_event_status")
public class AllianceTreasureEventStatus extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1210943320439175323L;
    public static final String EntryTableName = "alliance_treasure_event_status";
    private transient Object[] oldColumnValue;
    
    private long activityId;
    private int beginTime;
    private int endTime;
    private boolean previewMailStatus;
    private boolean dayOneRewardStatus;
    private boolean dayTwoRewardStatus;
    private boolean finalRewardStatus;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        activityId = rs.getLong("activity_id");
        beginTime = rs.getInt("begin_time");
        endTime = rs.getInt("end_time");
        previewMailStatus = rs.getBoolean("preview_mail_status");
        dayOneRewardStatus = rs.getBoolean("day_1_reward_status");
        dayTwoRewardStatus = rs.getBoolean("day_2_reward_status");
        finalRewardStatus = rs.getBoolean("final_reward_status");
    }
    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }
    @Override
    public String[] getEntryColunms() {
        return new String[] {"activity_id", "begin_time", "end_time", 
                "preview_mail_status", "day_1_reward_status", "day_2_reward_status", "final_reward_status"};
    }
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {activityId, beginTime, endTime, 
                previewMailStatus, dayOneRewardStatus, dayTwoRewardStatus, finalRewardStatus};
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
        return new String[] {"activity_id"};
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
        return new long[] {activityId};
    }
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
    @Override
    public void setEntryObjectId(long id) {
        this.activityId = id;
    }
    @Override
    public long getEntryObjectId() {
        return activityId;
    }
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public void setActivityId(long id) {
        this.activityId = id;
    }
    
    public int getBeginTime() {
        return beginTime;
    }
    
    public void setBeginTime(int time) {
        this.beginTime = time;
    }
    
    public int getEndTime() {
        return endTime;
    }
    
    public void setEndTime(int time) {
        this.endTime = time;
    }
    
    public boolean getPreviewMailStatus() {
        return previewMailStatus;
    }
    
    public void setPreviewMailStatus(boolean status) {
        this.previewMailStatus = status;
    }
    
    public boolean getDayOneRewardStatus() {
        return dayOneRewardStatus;
    }
    
    public void setDayOneRewardStatus(boolean status) {
        this.dayOneRewardStatus = status;
    }
    
    public boolean getDayTwoRewardStatus() {
        return dayTwoRewardStatus;
    }
    
    public void setDayTwoRewardStatus(boolean status) {
        this.dayTwoRewardStatus = status;
    }
    
    public boolean getFinalRewardStatus() {
        return finalRewardStatus;
    }
    
    public void setFinalRewardStatus(boolean status) {
        this.finalRewardStatus = status;
    }
}
