package com.camelgames.doomsdayserver.bean.activity.common;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alliance_bounty_event_status")
public class AllianceBountyEventStatus extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1210943320439175323L;
    public static final String EntryTableName = "alliance_bounty_event_status";
    private transient Object[] oldColumnValue;

    private long activityId;
    private int beginTime;
    private int endTime;
    private boolean previewMailStatus;
    private boolean personalRewardStatus;
    private boolean allianceRewardStatus;
    private boolean starRankRewardStatus;
    private boolean startStatus;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        activityId = rs.getLong("activity_id");
        beginTime = rs.getInt("begin_time");
        endTime = rs.getInt("end_time");
        previewMailStatus = rs.getBoolean("preview_mail_status");
        personalRewardStatus = rs.getBoolean("personal_reward_status");
        allianceRewardStatus = rs.getBoolean("alliance_reward_status");
        starRankRewardStatus = rs.getBoolean("star_rank_reward_status");
        startStatus = rs.getBoolean("start_status");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "begin_time", "end_time", "preview_mail_status", "personal_reward_status", "alliance_reward_status", "star_rank_reward_status", "start_status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { activityId, beginTime, endTime, previewMailStatus, personalRewardStatus, allianceRewardStatus, starRankRewardStatus, startStatus };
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
        return new long[] { activityId };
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
    
    public boolean getPersonalRewardStatus() {
        return personalRewardStatus;
    }
    
    public void setPersonalRewardStatus(boolean status) {
        this.personalRewardStatus = status;
    }
    
    public boolean getAllianceRewardStatus() {
        return allianceRewardStatus;
    }
    
    public void setAllianceRewardStatus(boolean status) {
        this.allianceRewardStatus = status;
    }
    
    public boolean getStarRankRewardStatus() {
        return starRankRewardStatus;
    }
    
    public void setStarRankRewardStatus(boolean status) {
        this.starRankRewardStatus = status;
    }
    
    public void setStartStatus(boolean status) {
        this.startStatus = status;
    }
    
    public boolean getStartStatus() {
        return startStatus;
    }
}
