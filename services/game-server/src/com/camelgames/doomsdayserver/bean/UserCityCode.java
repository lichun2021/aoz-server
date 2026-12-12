package com.camelgames.doomsdayserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "user_city_code_")
public class UserCityCode extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "user_city_code";

    private long userId;
    private String registerCityCode;
    private String registerCity;
    private String currentCityCode;
    private String currentCity;
    private String currentIp;
    private long lastTime = 0;
    private String trustCityCode;
    private String trustCity;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.registerCityCode = rs.getString("register_city_code");
        this.registerCity = rs.getString("register_city");
        this.currentCityCode = rs.getString("current_city_code");
        this.currentCity = rs.getString("current_city");
        this.currentIp = rs.getString("current_ip");
        this.lastTime = rs.getLong("last_time");
        this.trustCityCode = rs.getString("trust_city_code");
        this.trustCity = rs.getString("trust_city");

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "register_city_code", "register_city", "current_city_code", "current_city", "current_ip", "last_time", "trust_city_code", "trust_city" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.registerCityCode, this.registerCity, this.currentCityCode, this.currentCity, this.currentIp, this.lastTime, this.trustCityCode, this.trustCity };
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

    public String getRegisterCityCode() {
        return registerCityCode;
    }

    public void setRegisterCityCode(String registerCityCode) {
        this.registerCityCode = registerCityCode;
    }

    public String getRegisterCity() {
        return registerCity;
    }

    public void setRegisterCity(String registerCity) {
        this.registerCity = registerCity;
    }

    public String getCurrentCityCode() {
        return currentCityCode;
    }

    public void setCurrentCityCode(String currentCityCode) {
        this.currentCityCode = currentCityCode;
    }

    public String getCurrentCity() {
        return currentCity;
    }

    public void setCurrentCity(String currentCity) {
        this.currentCity = currentCity;
    }

    public String getCurrentIp() {
        return currentIp;
    }

    public void setCurrentIp(String currentIp) {
        this.currentIp = currentIp;
    }

    public long getLastTime() {
        return lastTime;
    }

    public void setLastTime(long lastTime) {
        this.lastTime = lastTime;
    }

    public String getTrustCityCode() {
        return trustCityCode;
    }

    public void setTrustCityCode(String trustCityCode) {
        this.trustCityCode = trustCityCode;
    }

    public String getTrustCity() {
        return trustCity;
    }

    public void setTrustCity(String trustCity) {
        this.trustCity = trustCity;
    }
}
