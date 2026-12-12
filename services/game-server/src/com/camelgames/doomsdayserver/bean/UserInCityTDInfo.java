package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_city_td")
public class UserInCityTDInfo extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = -3942588173510130226L;


    public static final String EntryTableName = "user_incity_td_info";


    private long userId;
    private int count;
    private int nextStartTime;
    private String key;
    private int curLevel;
    private transient Object[] oldColumnValue;


    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.count = rs.getInt("count");
        this.nextStartTime = rs.getInt("next_start_time");
        this.key = rs.getString("secret_key");
        this.curLevel = rs.getInt("cur_level");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "count", "next_start_time", "secret_key", "cur_level"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.count, this.nextStartTime, this.key,this.curLevel};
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
    public String getEntryTableName() {
        return EntryTableName;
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
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public int getNextStartTime() {
        return nextStartTime;
    }

    public void setNextStartTime(int nextStartTime) {
        this.nextStartTime = nextStartTime;
    }

    public int getCurLevel() {
        return curLevel;
    }

    public void setCurLevel(int curLevel) {
        this.curLevel = curLevel;
    }

}
