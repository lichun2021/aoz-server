package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "hero_recruit")
public class HeroRecruit extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 6668142763786914158L;

    private static final String EntryTableName = "hero_recruit";

    private long userId;
    private long refreshTime;
    private int dailyFreeCommonCount;
    private int totalCommonCount;
    private int totalSeniorCount;
    private int paramC;
    private int paramD;
    private int paramE;
    private int lastFreeCommonTime;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.refreshTime = rs.getLong("refresh_time");
        this.dailyFreeCommonCount = rs.getInt("daily_free_common_count");
        this.totalCommonCount = rs.getInt("total_common_count");
        this.totalSeniorCount = rs.getInt("total_senior_count");
        this.paramC = rs.getInt("param_c");
        this.paramD = rs.getInt("param_d");
        this.paramE = rs.getInt("param_e");
        this.lastFreeCommonTime = rs.getInt("last_free_common_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "refresh_time", "daily_free_common_count", "total_common_count", "total_senior_count", "param_c", "param_d",
                "param_e", "last_free_common_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, refreshTime, dailyFreeCommonCount, totalCommonCount, totalSeniorCount, paramC, paramD, paramE,
                this.lastFreeCommonTime };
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public int getDailyFreeCommonCount() {
        return dailyFreeCommonCount;
    }

    public void setDailyFreeCommonCount(int dailyCommonCount) {
        this.dailyFreeCommonCount = dailyCommonCount;
    }

    public int getTotalCommonCount() {
        return totalCommonCount;
    }

    public void setTotalCommonCount(int totalCommonCount) {
        this.totalCommonCount = totalCommonCount;
    }

    public int getTotalSeniorCount() {
        return totalSeniorCount;
    }

    public void setTotalSeniorCount(int totalSeniorCount) {
        this.totalSeniorCount = totalSeniorCount;
    }

    public int getParamC() {
        return paramC;
    }

    public void setParamC(int paramC) {
        this.paramC = paramC;
    }

    public int getParamD() {
        return paramD;
    }

    public void setParamD(int paramD) {
        this.paramD = paramD;
    }

    public int getParamE() {
        return paramE;
    }

    public void setParamE(int paramE) {
        this.paramE = paramE;
    }

    public int getLastFreeCommonTime() {
        return lastFreeCommonTime;
    }

    public void setLastFreeCommonTime(int lastFreeCommonTime) {
        this.lastFreeCommonTime = lastFreeCommonTime;
    }

}
