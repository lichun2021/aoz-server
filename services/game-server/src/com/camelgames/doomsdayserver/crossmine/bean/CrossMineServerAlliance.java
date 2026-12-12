package com.camelgames.doomsdayserver.crossmine.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 抢矿中心服务器的联盟数据记录，每个游戏服务器会向中心服务器同步这个数据
 * 
 * @author ocean
 *
 */
@CacheAnnotation(prefix = "cross_mine_server_alliance")
public class CrossMineServerAlliance extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "cross_mine_alliance";

    private long allianceId;
    private String name;
    private String shortName;
    private int serverId;
    private long updateTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.allianceId = rs.getLong("alliance_id");
        this.serverId = rs.getInt("server_id");
        this.name = rs.getString("name");
        this.shortName = rs.getString("short_name");
        this.updateTime = rs.getLong("update_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "alliance_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "alliance_id", "name", "short_name", "server_id", "update_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.allianceId, this.name, this.shortName, this.serverId, this.updateTime };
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
        return new String[] {};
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

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

}
