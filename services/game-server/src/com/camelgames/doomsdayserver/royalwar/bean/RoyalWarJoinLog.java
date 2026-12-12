package com.camelgames.doomsdayserver.royalwar.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "rw_jl_")
public class RoyalWarJoinLog extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "royal_war_join_log";

    private long id;
    private long warId;
    private int status;
    private int field1;
    private int field2;
    private int field3;
    private int field4;
    private int field5;
    private int field6;
    private int field7;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.status = rs.getInt("status");
        this.field1 = rs.getInt("field1");
        this.field2 = rs.getInt("field2");
        this.field3 = rs.getInt("field3");
        this.field4 = rs.getInt("field4");
        this.field5 = rs.getInt("field5");
        this.field6 = rs.getInt("field6");
        this.field7 = rs.getInt("field7");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "status", "field1", "field2", "field3", "field4", "field5", "field6", "field7" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, status, field1, field2, field3, field4, field5, field6, field7 };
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
        return new String[] { "id" };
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
        return new long[] { id };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public void setField(int count, int field) {
        switch (field) {
            case 1:
                this.field1 = count;
                break;
            case 2:
                this.field2 = count;
                break;
            case 3:
                this.field3 = count;
                break;
            case 4:
                this.field4 = count;
                break;
            case 5:
                this.field5 = count;
                break;
            case 6:
                this.field6 = count;
                break;
            case 7:
                this.field7 = count;
                break;
            default:
                break;
        }
    }
}
