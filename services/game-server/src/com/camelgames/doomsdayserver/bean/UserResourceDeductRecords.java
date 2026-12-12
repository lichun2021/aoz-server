package com.camelgames.doomsdayserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "user_resource_deduct_records_")
public class UserResourceDeductRecords extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;
    public static final String EntryTableName = "user_resource_deduct_records";

    private long id;
    private int timestamp;
    private long userId;
    private int flame;
    private int mojo;
    private int food;
    private int food2;
    private int oil;
    private int oil2;
    private int iron;
    private int iron2;
    private int rareEarth;
    private int rareEarth2;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.timestamp = rs.getInt("timestamp");
        this.userId = rs.getLong("user_id");
        this.flame = rs.getInt("flame");
        this.mojo = rs.getInt("mojo");
        this.food = rs.getInt("food");
        this.food2 = rs.getInt("food2");
        this.oil = rs.getInt("oil");
        this.oil2 = rs.getInt("oil2");
        this.iron = rs.getInt("iron");
        this.iron2 = rs.getInt("iron2");
        this.rareEarth = rs.getInt("rareEarth");
        this.rareEarth2 = rs.getInt("rareEarth2");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "timestamp", "user_id", "flame", "mojo", "food", "food2", "oil", "oil2", "iron", "iron2", "rareEarth", "rareEarth2" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.timestamp, this.userId, flame, mojo, food, food2, oil, oil2, iron, iron2, rareEarth, rareEarth2 };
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
    public String getEntryTableName() {
        return EntryTableName;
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
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public UserResourceDeductRecords() {
    }

    public UserResourceDeductRecords(int timestamp, long userId, int flame, int mojo, int food, int food2, int oil, int oil2, int iron, int iron2, int rareEarth, int rareEarth2) {
        this.timestamp = timestamp;
        this.userId = userId;
        this.flame = flame;
        this.mojo = mojo;
        this.food = food;
        this.food2 = food2;
        this.oil = oil;
        this.oil2 = oil2;
        this.iron = iron;
        this.iron2 = iron2;
        this.rareEarth = rareEarth;
        this.rareEarth2 = rareEarth2;
    }
}
