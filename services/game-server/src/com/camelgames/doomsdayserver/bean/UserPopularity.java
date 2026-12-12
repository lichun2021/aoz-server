package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
@Deprecated
@CacheAnnotation(prefix = "user_popularity")
public class UserPopularity extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -1120254335691776998L;
    public static final String EntryTableName = "user_popularity";

    long userId;
    int curPopularity;
    int maxPopularity;

    long lastMonthClearTime;
    long lastYearClearTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        curPopularity = rs.getInt("cur_popularity");
        maxPopularity = rs.getInt("max_popularity");
        lastYearClearTime = rs.getLong("last_year_clear_time");
        lastMonthClearTime = rs.getLong("last_month_clear_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"user_id", "cur_popularity", "max_popularity","last_month_clear_time","last_year_clear_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.userId, this.curPopularity, this.maxPopularity, this.lastMonthClearTime,this.lastYearClearTime};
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

    public int getCurPopularity() {
        return curPopularity;
    }

    public void setCurPopularity(int curPopularity) {
        this.curPopularity = curPopularity;
    }

    public int getMaxPopularity() {
        return maxPopularity;
    }

    public void setMaxPopularity(int maxPopularity) {
        this.maxPopularity = maxPopularity;
    }

    public long getLastMonthClearTime() {
        return lastMonthClearTime;
    }

    public void setLastMonthClearTime(long lastMonthClearTime) {
        this.lastMonthClearTime = lastMonthClearTime;
    }

    public long getLastYearClearTime() {
        return lastYearClearTime;
    }

    public void setLastYearClearTime(long lastYearClearTime) {
        this.lastYearClearTime = lastYearClearTime;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}