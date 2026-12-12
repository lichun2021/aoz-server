package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_high_energe_ore")
public class UserHighEnergeOre extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -1248629809493689075L;
    public static final String EntryTableName = "user_high_energe_ore";
    long userId;
    int openLevel;
    long refreshTime;
    int farmTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        openLevel = rs.getInt("open_level");
        refreshTime = rs.getLong("refresh_time");
        farmTime = rs.getInt("farm_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "open_level", "refresh_time", "farm_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.openLevel, this.refreshTime, this.farmTime };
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

    public int getOpenLevel() {
        return openLevel;
    }

    public void setOpenLevel(int openLevel) {
        this.openLevel = openLevel;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public int getFarmTime() {
        return farmTime;
    }

    public void setFarmTime(int farmTime) {
        this.farmTime = farmTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}
