package com.camelgames.doomsdayserver.survivalwar.bean.gamedb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

@CacheAnnotation(prefix = "sw_user")
public class SurvivalWarUser extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 5591768369869921119L;
    private static final String EntryTableName = "survival_war_user";

    private long id;
    private boolean recycleItem;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.recycleItem = rs.getBoolean("recycle_item");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "recycle_item"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                id, recycleItem
        };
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
        return new String[] {"id"};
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
        return new long[] {this.id};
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
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public boolean isRecycleItem() {
        return recycleItem;
    }

    public void setRecycleItem(boolean recycleItem) {
        this.recycleItem = recycleItem;
    }
}
