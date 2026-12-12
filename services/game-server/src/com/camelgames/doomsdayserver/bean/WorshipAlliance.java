package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "worship_a")
public class WorshipAlliance extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "worship_alliance";

    private long allianceId;
    private int totalVisit;
    private int todayVisit;
    private long refreshTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.allianceId = rs.getLong("alliance_id");
        this.totalVisit = rs.getInt("total_visit");
        this.todayVisit = rs.getInt("today_visit");
        this.refreshTime = rs.getLong("refresh_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "alliance_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "alliance_id", "total_visit", "today_visit", "refresh_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.allianceId, this.totalVisit, this.todayVisit, this.refreshTime };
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
        return new String[] { "alliance_id" };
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
        return new long[] { this.allianceId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.allianceId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.allianceId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getTotalVisit() {
        return totalVisit;
    }

    public void setTotalVisit(int totalVisit) {
        this.totalVisit = totalVisit;
    }

    public int getTodayVisit() {
        return todayVisit;
    }

    public void setTodayVisit(int todayVisit) {
        this.todayVisit = todayVisit;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public boolean needClear() {
        return !Time.isSameDay(Time.nowLong(), this.refreshTime);
    }

    public void clear() {
        this.refreshTime = Time.nowLong();
        this.todayVisit = 0;
    }

    public synchronized void worship() {
        this.todayVisit += 1;
        this.totalVisit += 1;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public int todayVisitNum() {
        return Time.isSameDay(Time.nowLong(), this.refreshTime) ? todayVisit : 0;
    }

}