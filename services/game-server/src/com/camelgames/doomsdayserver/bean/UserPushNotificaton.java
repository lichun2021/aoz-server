package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "cb_pn")
public class UserPushNotificaton extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = 3121276080689725056L;
    public static final transient String EntryTableName = "user_push_noti";
    private long userId;
    private int oneDayLossPushTime;
    private int threeDayLossPushTime;
    private int otherDayLossPushTime;
    private int clientZeroTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.oneDayLossPushTime = rs.getInt("one_d_push");
        this.threeDayLossPushTime = rs.getInt("three_d_push");
        this.otherDayLossPushTime = rs.getInt("other_push");
        this.clientZeroTime = rs.getInt("client_zero_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "one_d_push", "three_d_push", "other_push", "client_zero_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, oneDayLossPushTime, threeDayLossPushTime, otherDayLossPushTime, clientZeroTime };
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
        return new String[] {};
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getOneDayLossPushTime() {
        return oneDayLossPushTime;
    }

    public void setOneDayLossPushTime(int oneDayLossPushTime) {
        this.oneDayLossPushTime = oneDayLossPushTime;
    }

    public int getThreeDayLossPushTime() {
        return threeDayLossPushTime;
    }

    public void setThreeDayLossPushTime(int threeDayLossPushTime) {
        this.threeDayLossPushTime = threeDayLossPushTime;
    }

    public int getOtherDayLossPushTime() {
        return otherDayLossPushTime;
    }

    public void setOtherDayLossPushTime(int otherDayLossPushTime) {
        this.otherDayLossPushTime = otherDayLossPushTime;
    }

    public int getClientZeroTime() {
        return clientZeroTime;
    }

    public void setClientZeroTime(int clientZeroTime) {
        this.clientZeroTime = clientZeroTime;
    }

    public int getClientTimeHour() {
        int diffValue = this.clientZeroTime % (3600 * 24);
        return Time.dayOfHour((long) (Time.nowInt() - diffValue) * 1000);

    }
}
