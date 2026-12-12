package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "troop_info_delete")
public class TroopInfoDelete extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryName = "troop_info_delete";

    long id;
    long userId;
    long troopId;
    int dateId; // 删除的日期,方便建立索引清除数据
    int serverId; // 删除这只部队时的服务器ID
    long deleteTime; // 删除时间

    Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.troopId = rs.getLong("troop_id");
        this.dateId = rs.getInt("date_id");
        this.serverId = rs.getInt("server_id");
        this.deleteTime = rs.getLong("delete_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "troop_id", "date_id", "server_id", "delete_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.troopId, this.dateId, this.serverId, this.deleteTime };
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
        return new String[] { "user_id" };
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

    @Override
    public String getEntryTableName() {
        return EntryName;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getTroopId() {
        return troopId;
    }

    public int getDateId() {
        return dateId;
    }

    public int getServerId() {
        return serverId;
    }

    public long getDeleteTime() {
        return deleteTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setTroopId(long troopId) {
        this.troopId = troopId;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setDeleteTime(long deleteTime) {
        this.deleteTime = deleteTime;
    }

}

