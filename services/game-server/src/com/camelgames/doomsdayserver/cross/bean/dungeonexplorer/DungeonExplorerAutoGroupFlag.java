package com.camelgames.doomsdayserver.cross.bean.dungeonexplorer;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "dungeon_explorer_auto_config_flag")
public class DungeonExplorerAutoGroupFlag extends EntryObject implements SqlObject {
    public static final String EntryTableName = "dungeon_explorer_auto_group_flag";
    private static final long serialVersionUID = -8516889542737408162L;

    protected long id;
    private int status;
    private int timeInt;

    public DungeonExplorerAutoGroupFlag() {
    }

    public DungeonExplorerAutoGroupFlag(long id, int status, int timeInt) {
        this.id = id;
        this.status = status;
        this.timeInt = timeInt;
    }

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.status = rs.getInt("status");
        this.timeInt = rs.getInt("time_int");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "status", "time_int"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.status, this.timeInt};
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
        return new String[]{"id"};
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
        return new long[]{this.id};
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


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getTimeInt() {
        return timeInt;
    }

    public void setTimeInt(int timeInt) {
        this.timeInt = timeInt;
    }

    @Override
    public String toString() {
        return "DungeonExplorerAutoGroupFlag{" +
                "id=" + id +
                ", status=" + status +
                ", timeInt=" + timeInt +
                '}';
    }
}
