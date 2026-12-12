package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Comparator;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "amr")
public class AllianceMemberRequest extends EntryObject implements SqlObject, Comparator<AllianceMemberRequest> {
    private static final long serialVersionUID = 4937015806644476782L;
    long id;
    long userId;
    long allianceId;
    int time;

    transient Object[] oldValues;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        allianceId = rs.getLong("alliance_id");
        time = rs.getInt("request_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "alliance_id", "request_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, allianceId, time };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldValues = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "alliance_id" };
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
        return new long[] { allianceId };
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
        return "alliance_member_request";
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    // 从大到小排序
    @Override
    public int compare(AllianceMemberRequest o1, AllianceMemberRequest o2) {
        if (o1.getTime() == o2.getTime()) {
            return 0;
        } else {
            return o2.time - o1.time;
        }
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

}
