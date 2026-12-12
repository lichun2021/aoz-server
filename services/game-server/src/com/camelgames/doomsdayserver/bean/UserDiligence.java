package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "user_di_")
public class UserDiligence extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365214393629896471L;

    public static final String EntryTableName = "user_diligence";
    
    private long id;
    private int gid;
    private long userId;
    private int currentValue;
    private long refreshTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.gid = rs.getInt("gid");
        this.userId = rs.getLong("user_id");
        this.currentValue = rs.getInt("current_value");
        this.refreshTime = rs.getLong("refresh_time");
        
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "gid", "user_id",  "current_value", "refresh_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {this.id,this.gid, this.userId,this.currentValue, this.refreshTime };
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
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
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

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
    

    public int getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(int currentValue) {
        this.currentValue = currentValue;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }


    public boolean needClear() {
        return !Time.isSameDay(this.refreshTime, Time.nowLong());
    }
    
    public void clear(){
        this.refreshTime = Time.nowLong();
        this.currentValue = 0;
    }
    


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
