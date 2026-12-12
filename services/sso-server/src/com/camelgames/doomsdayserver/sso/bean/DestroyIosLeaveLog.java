package com.camelgames.doomsdayserver.sso.bean;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

public class DestroyIosLeaveLog extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "destroy_ios_leave_log";

    private long destroyUserId; // 注销账号的UID
    private long destroyTime; // 注销账号的时间

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.destroyUserId = rs.getLong("destroy_user_id");
        this.destroyTime = rs.getLong("destroy_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "destroy_user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "destroy_user_id", "destroy_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.destroyUserId, this.destroyTime };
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
        return new String[] { "destroy_user_id" };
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
        return new long[] { destroyUserId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.destroyUserId = id;
    }

    @Override
    public long getEntryObjectId() {
        return destroyUserId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getDestroyUserId() {
        return destroyUserId;
    }

    public void setDestroyUserId(long destroyUserId) {
        this.destroyUserId = destroyUserId;
    }

    public long getDestroyTime() {
        return destroyTime;
    }

    public void setDestroyTime(long destroyTime) {
        this.destroyTime = destroyTime;
    }
}
