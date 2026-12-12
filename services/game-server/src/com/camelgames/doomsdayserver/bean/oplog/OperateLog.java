package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

public abstract class OperateLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    private transient Object[] oldColumnValue;

    protected long id;
    protected long userId;
    protected long uid;
    protected int dateId;
    protected int lastTime = Time.nowInt();
    protected int cityLevel;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        uid = rs.getLong("uid");
        dateId = rs.getInt("date_id");
        lastTime = rs.getInt("last_time");
        cityLevel = rs.getInt("city_level");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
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
        return new String[] { "user_id" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getUid() {
        return uid;
    }

    public int getDateId() {
        return dateId;
    }

    public int getLastTime() {
        return lastTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setUid(long uid) {
        this.uid = uid;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

    public void setLastTime(int lastTime) {
        this.lastTime = lastTime;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    public void create(long userId, int dateId, int cityLevel) {
        this.userId = userId;
        this.uid = userId;
        this.dateId = dateId;
        this.cityLevel = cityLevel;
    }

}