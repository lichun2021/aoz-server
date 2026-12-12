package com.camelgames.doomsdayserver.bean.kingdomwar;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "kingdom_info_expedition_")
public class KingdomInfoExpedition extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -4389413619927631006L;

    public static final String EntryTableName = "kingdom_info_expedition";

    private long id;
    private long kingId;
    private int kingTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.kingId = rs.getLong("king_id");
        this.kingTime = rs.getInt("king_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "king_id", "king_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, this.kingId, this.kingTime };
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
        return new String[] { "id" };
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
        return new long[] { this.id };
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
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getKingId() {
        return kingId;
    }

    public void setKingId(long kingId) {
        this.kingId = kingId;
    }

    public int getKingTime() {
        return kingTime;
    }

    public void setKingTime(int kingTime) {
        this.kingTime = kingTime;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
