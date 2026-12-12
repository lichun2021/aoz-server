package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "ti_n")
public class TickerNotice extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 8951184616478016909L;

    private static final transient String EntryTableName = "ticker_notification";
    private long id;
    private TickerNoticeType type;
    private long targetId;
    private int count;
    private int targetCount;
    private transient Object[] oldColumnValue;

    public TickerNotice() {

    }

    public TickerNotice(TickerNoticeType type, long targetId) {
        this.type = type;
        this.targetId = targetId;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.type = IdEnum.get(TickerNoticeType.class, rs.getInt("type"));
        this.targetId = rs.getLong("target_id");
        this.count = rs.getInt("count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "type", "target_id", "count"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, type.id(), targetId, count};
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
        return new String[] { "target_id" };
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
        return new long[] { targetId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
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


    public TickerNoticeType getType() {
        return type;
    }

    public void setType(TickerNoticeType type) {
        this.type = type;
    }

    public long getTargetId() {
        return targetId;
    }

    public void setTargetId(long targetId) {
        this.targetId = targetId;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public boolean isSystemNotification() {
        if (this.type == TickerNoticeType.Maintain || this.type == TickerNoticeType.ServerMerge || this.type == TickerNoticeType.System) {
            return true;
        }
        return false;

    }

    public boolean isActivityStartNotification() {
        if (this.type == TickerNoticeType.ActiviceStart) {
            return true;
        }
        return false;

    }

    public boolean isActivityEndNotification() {
        if (this.type == TickerNoticeType.ActiviceEnd) {
            return true;
        }
        return false;

    }

    public int getTargetCount() {
        return targetCount;
    }

    public void setTargetCount(int targetCount) {
        this.targetCount = targetCount;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
