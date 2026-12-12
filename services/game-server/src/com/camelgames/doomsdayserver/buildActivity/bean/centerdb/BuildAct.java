package com.camelgames.doomsdayserver.buildActivity.bean.centerdb;

import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.BuildActivityManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "build_act_")
public class BuildAct extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "build_act";

    private long actId;
    private long startTime;
    private long endTime;
    private transient Object[] oldColumnValue;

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

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        actId = rs.getLong("act_id");
        startTime = rs.getLong("start_time");
        endTime = rs.getLong("end_time");
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public boolean isActValid() {
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime;
    }

    public boolean isActViewValid() {
        BuildActivityConf conf = getActConf();
        if (conf == null) {
            return isActValid();
        }
        return this.startTime <= Time.nowLong() && Time.nowLong() <= this.endTime + conf.getBase().getEndviewTime() * Time.Second;
    }

    public BuildActivityConf getActConf() {
        return BuildActivityManager.instance.getActById(this.actId);
    }
}
