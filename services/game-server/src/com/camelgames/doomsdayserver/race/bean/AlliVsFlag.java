package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;

public abstract class AlliVsFlag extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060528L;

    protected long id;
    protected long warId;

    protected abstract void processExtraColumns(ResultSet rs) throws SQLException;

    protected abstract String[] getExtraColumns();

    protected abstract Object[] getExtraValues();

    @JSONField(serialize = false, deserialize = false)
    protected transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        processExtraColumns(rs);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return concat(new String[] { "id", "war_id" }, getExtraColumns());
    }

    @Override
    public Object[] getEntryColunmValues() {
        return concat(new Object[] { this.id, this.warId }, getExtraValues());
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "war_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.warId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public static <T> T[] concat(T[] first, T[] second) {
        T[] result = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    public long getId() {
        return id;
    }

    public long getWarId() {
        return warId;
    }

    public AlliVsFlag setId(long id) {
        this.id = id;
        return this;
    }

    public AlliVsFlag setWarId(long warId) {
        this.warId = warId;
        return this;
    }

}
