package com.camelgames.doomsdayserver.bean.kingdomwar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "kingdom_b_")
public class KingdomBuff extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "kingdom_buff";
    
    private long id;
    private int gid;
    private int level;
    private long expireTime;
    private boolean defaultSkin;

    private transient Object[] oldColumnValue;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.expireTime = rs.getLong("expire_time");
        this.defaultSkin = rs.getBoolean("default_skin");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "gid", "level", "expire_time", "default_skin" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.gid, this.level, this.expireTime, defaultSkin };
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
        return new String[] { "gid" };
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
        return new long[] { gid };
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

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public long getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(long expireTime) {
        this.expireTime = expireTime;
    }

    public boolean isDefaultSkin() {
        return defaultSkin;
    }

    public void setDefaultSkin(boolean defaultSkin) {
        this.defaultSkin = defaultSkin;
    }

    public boolean isTakeEffect() {
        return this.defaultSkin && this.expireTime > Time.nowLong();
    }

    @Override
    public String toString() {
        return "id:" + this.id + ",gid:" + this.gid + ",level:" + this.level + ",defaultSkin:" + this.defaultSkin
                + ",expireTime:" + new Date(expireTime).toString();
    }
}
