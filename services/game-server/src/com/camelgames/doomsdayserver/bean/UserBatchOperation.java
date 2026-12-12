package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.UserBatchOperationType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "user_batch_operation_")
public class UserBatchOperation extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;
    private transient Object[] oldColumnValue;

    public static final transient String EntryTableName = "user_batch_operation";

    protected long id;
    protected long userId;
    protected UserBatchOperationType operationType;
    protected int value;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.operationType = (UserBatchOperationType) IdEnum.tryGet(UserBatchOperationType.class, rs.getInt("operation_type"));
        this.value = rs.getInt("value");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "operation_type", "value" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, operationType != null ? operationType.id() : 0, value };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }


    public UserBatchOperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(UserBatchOperationType operationType) {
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
        return new String[] { "user_id" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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