package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "batch_operation_")
public class BatchOperation extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;
    private transient Object[] oldColumnValue;

    public static final transient String EntryTableName = "batch_operation";

    public static final int TYPE_USER_XP = 1;
    public static final int TYPE_ALLIANCE_BOSS = 2;
    public static final int TYPE_ATTACK_WORLDBOSS_ITEM_LOG = 3;

    protected long id;
    protected long targetId;
    protected int operationType;
    protected int value;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.targetId = rs.getLong("target_id");
        this.operationType = rs.getInt("operation_type");
        this.value = rs.getInt("value");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "target_id", "operation_type", "value" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, targetId, operationType, value };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getTargetId() {
        return targetId;
    }

    public void setTargetId(long targetId) {
        this.targetId = targetId;
    }

    public int getOperationType() {
        return operationType;
    }

    public void setOperationType(int operationType) {
        this.operationType = operationType;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public long getId() {
        return id;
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

}