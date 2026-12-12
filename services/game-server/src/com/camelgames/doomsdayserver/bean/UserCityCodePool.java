package com.camelgames.doomsdayserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "user_city_code_pool_")
public class UserCityCodePool extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "user_city_code_pool";

    private long id;
    private long userId;
    private String trustCityCode = "";
    private int trustType; // 0:gmtool 1:xp转换

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.trustCityCode = rs.getString("trust_city_code");
        this.trustType = rs.getInt("trust_type");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "trust_city_code", "trust_type" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, trustCityCode, trustType };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public String getTrustCityCode() {
        return trustCityCode;
    }

    public void setTrustCityCode(String trustCityCode) {
        this.trustCityCode = trustCityCode;
    }

    public int getTrustType() {
        return trustType;
    }

    public void setTrustType(int trustType) {
        this.trustType = trustType;
    }
}
