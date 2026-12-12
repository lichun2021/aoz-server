package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "AlliBattleRecommentWar_")
public class AlliBattleRecommentWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1l;

    public static final long DefaultOwnerId = 1l;

    public static final String EntryTableName = "alli_battle_recomment_war";

    private long warId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.warId = rs.getLong("war_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "war_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "war_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.warId };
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
        return new String[] { "war_id" };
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
        return new long[] { this.warId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.warId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.warId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

}