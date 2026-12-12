package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "OperateIconLog_")
public class OperateIconLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_icon_log";

    private long id;
    private long userId;
    private long logType;
    private long v1;
    private long v2;
    private long v3;
    private int createTime = Time.nowInt();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.logType = rs.getLong("log_type");
        this.v1 = rs.getLong("v1");
        this.v2 = rs.getLong("v2");
        this.v3 = rs.getLong("v3");
        this.createTime = rs.getInt("create_time");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "log_type", "v1", "v2", "v3", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, this.logType, this.v1, this.v2, this.v3, this.createTime };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getLogType() {
        return logType;
    }

    public void setLogType(long logType) {
        this.logType = logType;
    }

    public long getV1() {
        return v1;
    }

    public void setV1(long v1) {
        this.v1 = v1;
    }

    public long getV2() {
        return v2;
    }

    public void setV2(long v2) {
        this.v2 = v2;
    }

    public long getV3() {
        return v3;
    }

    public void setV3(long v3) {
        this.v3 = v3;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

}