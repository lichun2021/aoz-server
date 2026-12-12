package com.camelgames.doomsdayserver.bean.activity.alliance;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alliance_treasure_thumb")
public class AllianceTreasureThumb extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 2210943320439175323L;
    public static final String EntryTableName = "alliance_treasure_thumb";
    private transient Object[] oldColumnValue;
    
    private long id;
    private long userId;
    private long activityId;
    private long thumbUserId;
    private long lastThumbTime;
    private int thumbNumber;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.thumbUserId = rs.getLong("thumb_user_id");
        this.lastThumbTime = rs.getLong("last_thumb_time");
        this.thumbNumber = rs.getInt("thumb_number");
    }
    
    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }
    
    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "user_id", "activity_id", "thumb_user_id", "last_thumb_time", "thumb_number"};
    }
    
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {id, userId, activityId, thumbUserId, lastThumbTime,thumbNumber};
    }
    
    
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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
    
    public long getId() {
        return id;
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
    
    public long getThumbUserId() {
        return thumbUserId;
    }
    
    public void setThumbUserId(long userId) {
        this.thumbUserId = userId;
    }
    
    public long getLastThumbTime() {
        return lastThumbTime;
    }
    
    public void setLastThumbTime(long time) {
        this.lastThumbTime = time;
    }
    
    public int getThumbNumber() {
        return thumbNumber;
    }
    
    public void setThumbNumber(int number) {
        this.thumbNumber = number;
    }
}

