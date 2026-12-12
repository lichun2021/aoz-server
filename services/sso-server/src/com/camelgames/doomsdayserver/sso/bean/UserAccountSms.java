package com.camelgames.doomsdayserver.sso.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

public class UserAccountSms extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_account_sms";

    private long userId;
    private String phone = "";
    private String vertifyCode = "";
    private int expireTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        phone = rs.getString("phone");
        vertifyCode = rs.getString("vertify_code");
        expireTime = rs.getInt("expire_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"user_id", "phone", "vertify_code", "expire_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{userId, phone, vertifyCode, expireTime};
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
        return null;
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
        return new long[]{userId};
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getUserId() {
        return userId;
    }

    public String getPhone() {
        return phone;
    }

    public String getVertifyCode() {
        return vertifyCode;
    }

    public int getExpireTime() {
        return expireTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setVertifyCode(String vertifyCode) {
        this.vertifyCode = vertifyCode;
    }

    public void setExpireTime(int expireTime) {
        this.expireTime = expireTime;
    }

}
