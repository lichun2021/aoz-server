package com.camelgames.doomsdayserver.sso.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

public class UserBindIdCard extends EntryObject implements SqlObject {
    /**
     * 
     */
    private static final long serialVersionUID = 1774632675092437822L;
    public static final int status_none = 0;
    public static final int status_yang = 1;
    public static final int status_old = 2;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String cardNumber) {
        this.number = cardNumber;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    long userId;
    String name;
    String number;
    String deviceId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        name = rs.getString("name");
        number = rs.getString("num");
        deviceId = rs.getString("device_id");

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "name", "num", "device_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, name, number, deviceId };
    }

    @Override
    public Object[] getOldColumnValue() {
        return null;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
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
        return "user_bind_idcard";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @SuppressWarnings("deprecation")
    public int getPassStatus() {

        String birthday = this.number.substring(6, 14);
        Date birthdate = null;
        try {
            birthdate = new SimpleDateFormat("yyyyMMdd").parse(birthday);
            int currentYear = new Date().getYear();
            if (currentYear - birthdate.getYear() >= 18) {
                return status_old;
            } else {
                return status_yang;
            }
        } catch (Exception e) {
            return status_yang;
        }
    }
}
