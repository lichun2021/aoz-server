package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "ServerShieldLog_")
public class ServerShieldLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "server_shield_log";

    private long id;
    private long shieldVersion;
    private long userId;
    private boolean shielded;
    private long createTime = Time.nowLong();
    private long shieldTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.shieldVersion = rs.getLong("shield_version");
        this.userId = rs.getLong("user_id");
        this.shielded = rs.getBoolean("shielded");
        this.createTime = rs.getLong("create_time");
        this.shieldTime = rs.getLong("shield_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "shield_version", "user_id", "shielded", "create_time", "shield_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.shieldVersion, this.userId, this.shielded, this.createTime, this.shieldTime };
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
        return new String[] { "shield_version" };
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
        return new long[] { this.shieldVersion };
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
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getShieldVersion() {
        return shieldVersion;
    }

    public void setShieldVersion(long shieldVersion) {
        this.shieldVersion = shieldVersion;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public boolean isShielded() {
        return shielded;
    }

    public void setShielded(boolean shielded) {
        this.shielded = shielded;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getShieldTime() {
        return shieldTime;
    }

    public void setShieldTime(long shieldTime) {
        this.shieldTime = shieldTime;
    }

}
