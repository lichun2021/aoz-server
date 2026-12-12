package com.camelgames.doomsdayserver.bean.safecode;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;


@CacheAnnotation(prefix = "UserSafeCode_")
public class UserSafeCode extends EntryObject implements SqlObject {


    public static final String EntryTableName = "user_safe_code";
    private static final long serialVersionUID = -6023255941439811821L;

    private long userId;
    private boolean useSafeCode;
    private int safeCodeId;
    private String safeCode = "";
    private String loginCode = "";
    private String safeDevice = "";

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        useSafeCode = rs.getBoolean("use_safe_code");
        safeCodeId = rs.getInt("safe_code_id");
        safeCode = rs.getString("safe_code");
        loginCode = rs.getString("login_code");
        safeDevice = rs.getString("safe_device");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"user_id", "use_safe_code", "safe_code_id", "safe_code", "login_code", "safe_device"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.userId, this.useSafeCode, this.safeCodeId, this.safeCode, this.loginCode, this.safeDevice};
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
        return new String[]{"user_id"};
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

    public int getSafeCodeId() {
        return safeCodeId;
    }

    public void setSafeCodeId(int safeCodeId) {
        this.safeCodeId = safeCodeId;
    }

    public String getSafeCode() {
        return safeCode;
    }

    public void setSafeCode(String safeCode) {
        this.safeCode = safeCode;
    }

    public String getLoginCode() {
        return loginCode;
    }

    public void setLoginCode(String loginCode) {
        this.loginCode = loginCode;
    }

    public String getSafeDevice() {
        return safeDevice;
    }

    public void setSafeDevice(String safeDevice) {
        this.safeDevice = safeDevice;
    }

    public boolean isUseSafeCode() {
        return useSafeCode;
    }

    public void setUseSafeCode(boolean useSafeCode) {
        this.useSafeCode = useSafeCode;
    }

}