package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;

public abstract class UserActivityBasic extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -6838396994520963918L;
    
    protected long id;
    protected long userId;
    protected long activityId;
    protected long enterTime;
    
    abstract protected String[] getExtraColumns();

    abstract protected Object[] getExtraValues();
    
    protected transient Object[] oldColumnsValues;
    
    @Override
    public Object[] getOldColumnValue() {
        return oldColumnsValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnsValues = oldColumnValue;
    }
    

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.activityId = rs.getLong("activity_id");
        this.enterTime = rs.getLong("enter_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        String[] defaultArr = new String[] { "id", "user_id", "activity_id","enter_time" };
        String[] extraArr = getExtraColumns();
        if (extraArr != null && extraArr.length > 0) {
            String[] newArr = new String[defaultArr.length + extraArr.length];
            System.arraycopy(defaultArr, 0, newArr, 0, defaultArr.length);
            System.arraycopy(extraArr, 0, newArr, defaultArr.length, extraArr.length);
            return newArr;
        } else {
            return defaultArr;
        }
    }

    @Override
    public Object[] getEntryColunmValues() {
        Object[] defaultArr = new Object[] { id, userId, activityId,enterTime};
        Object[] extraArr = getExtraValues();
        if (extraArr != null && extraArr.length > 0) {
            Object[] newArr = new Object[defaultArr.length + extraArr.length];
            System.arraycopy(defaultArr, 0, newArr, 0, defaultArr.length);
            System.arraycopy(extraArr, 0, newArr, defaultArr.length, extraArr.length);
            return newArr;
        } else {
            return defaultArr;
        }
    }
   

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] {"user_id"};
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
        return new long[] {userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id= id;

    }

    @Override
    public long getEntryObjectId() {
        return id;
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

    public long getEnterTime() {
        return enterTime;
    }

    public void setEnterTime(long enterTime) {
        this.enterTime = enterTime;
    }
    
    
}
