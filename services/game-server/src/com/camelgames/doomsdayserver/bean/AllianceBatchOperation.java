package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AllianceBatchOperationType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "alliance_batch_operation_")
public class AllianceBatchOperation extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;
    private transient Object[] oldColumnValue;

    public static final transient String EntryTableName = "alliance_batch_operation";


    protected long id;
    protected long allianceId;
    protected AllianceBatchOperationType operationType;
    protected int value;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.operationType = (AllianceBatchOperationType) IdEnum.tryGet(AllianceBatchOperationType.class, rs.getInt("operation_type"));
        this.value = rs.getInt("value");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "operation_type", "value" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, allianceId, operationType != null ? operationType.id() : 0, value };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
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
        return new String[] { "alliance_id" };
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
    public OwnerType getOwnerType() {
        return OwnerType.Alliance;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public AllianceBatchOperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(AllianceBatchOperationType operationType) {
        this.operationType = operationType;
    }

}