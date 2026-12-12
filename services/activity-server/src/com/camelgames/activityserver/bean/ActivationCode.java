package com.camelgames.activityserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;

public class ActivationCode extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 2791092792386020330L;
    private long id;
    private String code;
    private int codeType;
    private int status;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.code = rs.getString("code");
        this.status = rs.getInt("status");
        this.codeType = rs.getInt("code_type");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "code", "code_type", "status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.code, this.codeType, this.status };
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "status" };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public boolean isPersistent() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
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
    public String getEntryTableName() {
        return "activation_code";
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public int getCodeType() {
        return codeType;
    }

    public boolean isValid() {
        return status > 0;
    }

    public void useCode() {
        this.status--;
    }
}
