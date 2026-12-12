package com.camelgames.doomsdayserver.bean.safecode;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "UserLoginCodeErr_")
public class UserLoginCodeErr extends EntryObject implements SqlObject {


    public static final String EntryTableName = "user_login_code_err";
    private static final long serialVersionUID = -7964685799114865910L;

    private long id;
    private long userId;
    private String deviceId;
    private int dateId;
    private int errNum;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        deviceId = rs.getString("device_id");
        dateId = rs.getInt("date_id");
        errNum = rs.getInt("err_num");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "device_id", "date_id", "err_num"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.deviceId, this.dateId, this.errNum};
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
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

    public String getDeviceId() {
        return deviceId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public int getDateId() {
        return dateId;
    }

    public int getErrNum() {
        return errNum;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

    public void setErrNum(int errNum) {
        this.errNum = errNum;
    }

    public void logErr() {
        this.errNum += 1;
    }

    public void clearErr() {
        this.errNum = 0;
    }

}