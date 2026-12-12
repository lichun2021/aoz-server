package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "u_trans_limit")
public class UserTransportLimit extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -920623358241701978L;

    public static final String EntryTableName = "user_transport_limit";

    private transient Object[] oldValues;

    private long userId;
    private int assistCount;
    private int assistMeCount;
    private long updateTime;
    
    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getAssistCount() {
        return assistCount;
    }

    public void setAssistCount(int assistCount) {
        this.assistCount = assistCount;
    }

    public int getAssistMeCount() {
        return assistMeCount;
    }

    public void setAssistMeCount(int assistMeCount) {
        this.assistMeCount = assistMeCount;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }
    
    public void reset() {
        this.updateTime = Time.nowLong();
        this.assistCount = 0;
        this.assistMeCount = 0;
    }
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.assistCount = rs.getInt("assist_count");
        this.assistMeCount = rs.getInt("assist_me_count");
        this.updateTime = rs.getLong("update_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "assist_count", "assist_me_count", "update_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {userId, assistCount, assistMeCount, updateTime};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldValues = oldColumnValue;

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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
