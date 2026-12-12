package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "m_s_s")
public class SystemMailSync extends EntryObject implements SqlObject {
    /**
     * 
     */
    private static final long serialVersionUID = 6471800340486544617L;

    public final transient String EntryTableName = "mail_system_sync";

    private transient Object[] oldColumnValue;

    private long id;
    private int syncTime;
    private long maxSysMailId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.syncTime = rs.getInt("sync_time");
        this.maxSysMailId = rs.getLong("max_sys_mail_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "sync_time", "max_sys_mail_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.syncTime, maxSysMailId };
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
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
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

    public void setId(long id) {
        this.id = id;
    }

    public int getSyncTime() {
        return syncTime;
    }

    public void setSyncTime(int syncTime) {
        this.syncTime = syncTime;
    }
    public long getMaxSysMailId() {
        return maxSysMailId;
    }

    public void setMaxSysMailId(long maxSysMailId) {
        this.maxSysMailId = maxSysMailId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

 
}
