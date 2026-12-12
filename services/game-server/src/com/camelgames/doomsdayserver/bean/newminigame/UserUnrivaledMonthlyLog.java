package com.camelgames.doomsdayserver.bean.newminigame;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.UnrivaledMonthlyLogType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "user_unrivaled_monthly_log")
public class UserUnrivaledMonthlyLog extends EntryObject implements SqlObject {

    public static final String EntryTableName = "user_unrivaled_monthly_log";
    private transient Object[] oldColumnValue;

    private long id;
    private long activityId;
    private long userId;
    private UnrivaledMonthlyLogType type;
    private long enterTime;
    private long params1;
    private long params2;
    private long params3;
    private long params4;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.userId = rs.getLong("user_id");
        this.type = IdEnum.get(UnrivaledMonthlyLogType.class, rs.getInt("type"));
        this.enterTime = rs.getLong("enter_time");
        this.params1 = rs.getLong("params1");
        this.params2 = rs.getLong("params2");
        this.params3 = rs.getLong("params3");
        this.params4 = rs.getLong("params4");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "activity_id", "user_id", "type", "enter_time", "params1", "params2", "params3", "params4" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.activityId, this.userId, this.type.id(), this.enterTime, this.params1, this.params2, this.params3, this.params4 };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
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
        return this.id;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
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

    public void setType(UnrivaledMonthlyLogType type) {
        this.type = type;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getEnterTime() {
        return enterTime;
    }

    public void setEnterTime(long enterTime) {
        this.enterTime = enterTime;
    }

    public long getParams1() {
        return params1;
    }

    public void setParams1(long params1) {
        this.params1 = params1;
    }

    public long getParams2() {
        return params2;
    }

    public void setParams2(long params2) {
        this.params2 = params2;
    }

    public long getParams3() {
        return params3;
    }

    public void setParams3(long params3) {
        this.params3 = params3;
    }

    public long getParams4() {
        return params4;
    }

    public void setParams4(long params4) {
        this.params4 = params4;
    }
}
