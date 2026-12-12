package com.camelgames.doomsdayserver.cross.bean.dungeonexplorer;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "dungeon_explorer_a_c_s")
public class DungeonExplorerActivityCrossState extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 4368643446322157698L;
    public static final String EntryTableName = "dungeon_explorer_activity_cross_state";
    
    private long id;
    private long activityId;
    private int period;
    private long initGroupTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.period = rs.getInt("period");
        this.initGroupTime = rs.getLong("init_group_time");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "activity_id", "period", "init_group_time"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.activityId, this.period, this.initGroupTime
        };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getPeriod() {
        return period;
    }

    public void setPeriod(int period) {
        this.period = period;
    }

    public long getInitGroupTime() {
        return initGroupTime;
    }

    public void setInitGroupTime(long initGroupTime) {
        this.initGroupTime = initGroupTime;
    }
}
