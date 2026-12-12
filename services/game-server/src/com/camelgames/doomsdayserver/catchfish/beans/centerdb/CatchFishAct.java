package com.camelgames.doomsdayserver.catchfish.beans.centerdb;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "c_fish_act_")
public class CatchFishAct extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 3389573347801558858L;

    public static final String EntryTableName = "catch_fish_act";

    private long actId;
    private int startTime;
    private int endTime;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.actId = rs.getLong("act_id");
        this.startTime = rs.getInt("start_time");
        this.endTime = rs.getInt("end_time");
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
    public String getEntryObjectIdColunm() {
        return "act_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "act_id", "start_time", "end_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { actId, startTime, endTime };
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public boolean isValid(int now) {
        return this.startTime <= now && now <= this.endTime;
    }
}
