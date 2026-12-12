package com.camelgames.doomsdayserver.sso.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

public class InheritBindIdCard extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "inherit_bind_idcard";

    private long userId;
    private long inheritUserId;
    private int inheritStatus;
    private String inheritPi = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.inheritUserId = rs.getLong("inherit_user_id");
        this.inheritStatus = rs.getInt("inherit_status");
        this.inheritPi = rs.getString("inherit_pi");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "inherit_user_id", "inherit_status", "inherit_pi" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.inheritUserId, this.inheritStatus, this.inheritPi };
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
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getInheritUserId() {
        return inheritUserId;
    }

    public void setInheritUserId(long inheritUserId) {
        this.inheritUserId = inheritUserId;
    }

    public int getInheritStatus() {
        return inheritStatus;
    }

    public void setInheritStatus(int inheritStatus) {
        this.inheritStatus = inheritStatus;
    }

    public String getInheritPi() {
        return inheritPi;
    }

    public void setInheritPi(String inheritPi) {
        this.inheritPi = inheritPi;
    }


}
