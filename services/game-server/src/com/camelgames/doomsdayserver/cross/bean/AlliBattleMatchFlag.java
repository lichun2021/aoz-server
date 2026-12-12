package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alli_battle_match_flag_")
public class AlliBattleMatchFlag extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "alli_battle_match_flag";

    public static final long DefaultServerId = 1L;

    private int serverId;
    private int matchType; // 0.小于120天 1.>120天

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.serverId = rs.getInt("server_id");
        this.matchType = rs.getInt("match_type");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "server_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "server_id", "match_type" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.serverId, this.matchType };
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
        return new String[] { "server_id" };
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
        return new long[] { this.serverId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.serverId = (int) id;
    }

    @Override
    public long getEntryObjectId() {
        return this.serverId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public int getServerId() {
        return serverId;
    }

    public int getMatchType() {
        return matchType;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setMatchType(int matchType) {
        this.matchType = matchType;
    }

}