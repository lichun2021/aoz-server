package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "laba_act")
public class LabaActivityData extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -6797995389346886649L;
    private static final transient String EntryTableName = "laba_activity";
    private long activityId;
    private int mojo;
    private int histroyReward;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.activityId = rs.getLong("activity_id");
        this.mojo = rs.getInt("mojo");
        this.histroyReward = rs.getInt("history_reward");

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "activity_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "activity_id", "mojo", "history_reward" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { activityId, mojo, histroyReward };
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
        return new String[] { "activity_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "mojo" };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.activityId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.activityId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.activityId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActivityId() {
        return this.activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getMojo() {
        return mojo;
    }

    public void setMojo(int mojo) {
        this.mojo = mojo;
    }

    

    public int getHistroyReward() {
        return histroyReward;
    }

    public void setHistroyReward(int histroyReward) {
        this.histroyReward = histroyReward;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
