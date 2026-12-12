package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "forbid_war_chat_")
public class ForbidWarChat extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public final transient String EntryTableName = "forbid_war_chat";

    private transient Object[] oldColumnValue;

    private long id;
    private long allianceId;
    private int warType;
    private long warId;
    private int warStatus;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.warId = rs.getLong("war_id");
        this.warType = rs.getInt("war_type");
        this.warStatus = rs.getInt("war_status");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "war_id", "war_type", "war_status" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.warId, this.warType, this.warStatus };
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
        return new long[] { this.allianceId };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    public long getId() {
        return id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public int getWarType() {
        return warType;
    }

    public long getWarId() {
        return warId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setWarType(int warType) {
        this.warType = warType;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public int getWarStatus() {
        return warStatus;
    }

    public void setWarStatus(int warStatus) {
        this.warStatus = warStatus;
    }

}