package com.camelgames.doomsdayserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "alli_i_ext")
public class AllianceInfoExt extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 7097326889988283435L;
    public static final String EntryTableName = "alliance_ext";

    private long id;
    private boolean sendPopularityFirstReward;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        sendPopularityFirstReward = rs.getBoolean("send_popu_first_reward");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "send_popu_first_reward"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                id, sendPopularityFirstReward
        };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public boolean isSendPopularityFirstReward() {
        return sendPopularityFirstReward;
    }

    public void setSendPopularityFirstReward(boolean sendPopularityFirstReward) {
        this.sendPopularityFirstReward = sendPopularityFirstReward;
    }
}
