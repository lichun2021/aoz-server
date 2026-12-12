package com.camelgames.doomsdayserver.bean.goldfarmer;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

public abstract class GoldFarmer extends EntryObject implements SqlObject {

    protected static final long serialVersionUID = 1L;

    protected long id;
    protected long userId;
    protected int dateId;
    protected String name;
    protected long allianceId;
    protected String alliFull = "";
    protected String alliShort = "";
    protected String deviceId = "";
    protected String ip = "";
    protected int userLvl;
    protected int cityLvl;
    protected long createTime = Time.nowLong();
    protected int serverId;

    transient Object[] oldColumnValue;

    abstract protected String[] getExtraColumns();

    abstract protected Object[] getExtraValues();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.dateId = rs.getInt("date_id");
        this.name = rs.getString("name");
        this.allianceId = rs.getLong("alliance_id");
        this.alliFull = rs.getString("alli_full");
        this.alliShort = rs.getString("alli_short");
        this.deviceId = rs.getString("device_id");
        this.ip = rs.getString("ip");
        this.userLvl = rs.getInt("user_lvl");
        this.cityLvl = rs.getInt("city_lvl");
        this.createTime = rs.getLong("create_time");
        this.serverId = rs.getInt("server_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        String[] defaultArr = new String[] { "id", "user_id", "date_id", "name", "alliance_id", "alli_full", "alli_short", "device_id", "ip", "user_lvl", "city_lvl", "create_time", "server_id" };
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
        Object[] defaultArr = new Object[] { id, userId, dateId, name, allianceId, alliFull, alliShort, deviceId, ip, userLvl, cityLvl, createTime, serverId };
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
        return this.id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public int getDateId() {
        return dateId;
    }

    public String getName() {
        return name;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getIp() {
        return ip;
    }

    public int getUserLvl() {
        return userLvl;
    }

    public int getCityLvl() {
        return cityLvl;
    }

    public long getCreateTime() {
        return createTime;
    }

    public int getServerId() {
        return serverId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public void setUserLvl(int userLvl) {
        this.userLvl = userLvl;
    }

    public void setCityLvl(int cityLvl) {
        this.cityLvl = cityLvl;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public String getAlliFull() {
        return alliFull;
    }

    public String getAlliShort() {
        return alliShort;
    }

    public void setAlliFull(String alliFull) {
        this.alliFull = alliFull;
    }

    public void setAlliShort(String alliShort) {
        this.alliShort = alliShort;
    }

}