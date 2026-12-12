package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "sys_cf")
public class SystemConfig extends EntryObject implements SqlObject {
    public int getIntValue1() {
        return intValue1;
    }

    public void setIntValue1(int intValue1) {
        this.intValue1 = intValue1;
    }

    /**
     * 
     */
    private static final long serialVersionUID = -2813684921588363007L;
    private long id;
    private static final transient String EntryTableName = "system_conf";
    private String name;
    private long longValue1;
    private String stringValue1;
    private int intValue1;
    private String textValue1;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getLongValue1() {
        return longValue1;
    }

    public void setLongValue1(long longValue1) {
        this.longValue1 = longValue1;
    }

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.name = rs.getString("name");
        this.longValue1 = rs.getLong("long_value1");
        this.stringValue1 = rs.getString("string_value1");
        this.intValue1 = rs.getInt("int_value1");
        this.textValue1 = rs.getString("text_value1");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "name", "long_value1", "string_value1", "int_value1", "text_value1" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, name, longValue1, stringValue1, intValue1, textValue1 };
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
        return new String[] {};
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
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public String getStringValue1() {
        return stringValue1;
    }

    public void setStringValue1(String stringValue1) {
        this.stringValue1 = stringValue1;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public String getTextValue1() {
        return textValue1;
    }

    public void setTextValue1(String textValue1) {
        this.textValue1 = textValue1;
    }

}
