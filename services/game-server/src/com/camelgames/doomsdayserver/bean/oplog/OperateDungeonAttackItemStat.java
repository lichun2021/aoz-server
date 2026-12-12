package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.LoggerService;

@CacheAnnotation(prefix = "Op_dungeon_atk_item_")
public class OperateDungeonAttackItemStat extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 6181563084704511815L;
    public static final String EntryTableName = "operation_attack_dungeon_item_stat";

    private transient Object[] oldColumnValue;

    protected long id;

    protected int[] lvCounts = new int[3];

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        for (int index = 0; index < lvCounts.length; ++index) {
            lvCounts[index] = rs.getInt("lv" + (index + 1) + "_count");
        }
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
    public boolean isArrayElement() {
        return false;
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
    public String[] getEntryColunms() {
        return new String[] { "id", "lv1_count", "lv2_count", "lv3_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, lvCounts[0], lvCounts[1], lvCounts[2]};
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

    public void addLevelCount(int level) {
        if (level >= 0 && level < lvCounts.length) {
            lvCounts[level]++;
        } else {
            LoggerService.error("add dungeon attack item stat error! level={}", level);
        }
    }
}