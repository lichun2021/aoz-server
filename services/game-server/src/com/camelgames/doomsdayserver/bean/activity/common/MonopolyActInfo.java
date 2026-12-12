package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "monopoly_act_info")
public class MonopolyActInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 1210943320439175323L;
    public static final String EntryTableName = "monopoly_act_info";
    private transient Object[] oldColumnValue;

    private long actId;
    private int settleTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        actId = rs.getLong("act_id");
        settleTime = rs.getInt("settle_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "act_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "act_id", "settle_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { actId, settleTime };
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
        return new String[] { "act_id" };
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
        return new long[] { actId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.actId = id;
    }

    @Override
    public long getEntryObjectId() {
        return actId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getSettleTime() {
        return settleTime;
    }

    public void setSettleTime(int settleTime) {
        this.settleTime = settleTime;
    }
}
