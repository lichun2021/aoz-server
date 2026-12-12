package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "city_b")
public class CityBuff extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "city_buff";

    private long id;
    private long userId;
    private int gid;
    private int level;
    private long expireTime;
    private boolean defaultSkin;
    private boolean permanentSkin;
    private String fromUserName;
    private String fromAllianceName;
    private int effectValue;
    

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.expireTime = rs.getLong("expire_time");
        this.defaultSkin = rs.getBoolean("default_skin");
        this.permanentSkin = rs.getBoolean("permanent_skin");
        this.fromUserName = rs.getString("from_user_name");
        this.fromAllianceName = rs.getString("from_alliance_name");
        this.effectValue = rs.getInt("effect_value");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "level", "expire_time", "default_skin", "permanent_skin" ,"from_user_name","from_alliance_name","effect_value"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.gid, this.level, this.expireTime, this.defaultSkin, this.permanentSkin,this.fromUserName ,this.fromAllianceName,this.effectValue};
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
    public String[] getIncrementColunmNames() {
        return null;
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    public boolean isTakeEffect() {
        return this.permanentSkin || (!this.permanentSkin && this.expireTime > Time.nowLong());
    }

    public int getExpireTimeInt() {
        return (int) (this.expireTime / 1000);
    }
    
    public boolean isDefaultSkin() {
        return defaultSkin;
    }

    public void setDefaultSkin(boolean defaultSkin) {
        this.defaultSkin = defaultSkin;
    }

    public boolean isPermanentSkin() {
        return permanentSkin;
    }

    public void setPermanentSkin(boolean permanentSkin) {
        this.permanentSkin = permanentSkin;
    }
    
    public String getFromUserName() {
        return fromUserName;
    }

    public void setFromUserName(String fromUserName) {
        this.fromUserName = fromUserName;
    }
    
    public String getFromAllianceName() {
        return fromAllianceName;
    }

    public void setFromAllianceName(String fromAllianceName) {
        this.fromAllianceName = fromAllianceName;
    }
    
    public int getEffectValue() {
        return effectValue;
    }

    public void setEffectValue(int effectValue) {
        this.effectValue = effectValue;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}
