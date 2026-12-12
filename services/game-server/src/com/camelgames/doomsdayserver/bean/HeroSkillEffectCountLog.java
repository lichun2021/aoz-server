package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "hero_skill_effect_log")
public class HeroSkillEffectCountLog extends EntryObject implements SqlObject{

    private static final long serialVersionUID = -913494227505788301L;

    public static final String EntryTableName = "hero_skill_effect_count_log";

    private long id;
    private long userId;
    private int skillGid;
    private int effectGid;
    private int triggerTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.skillGid = rs.getInt("skill_gid");
        this.effectGid = rs.getInt("effect_gid");
        this.triggerTime = rs.getInt("trigger_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id","skill_gid","effect_gid", "trigger_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.skillGid, this.effectGid, this.triggerTime};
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
        return new String[] { "user_id" };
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
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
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
    
    public int getSkillGid() {
        return skillGid;
    }

    public void setSkillGid(int skillGid) {
        this.skillGid = skillGid;
    }

    public int getEffectGid() {
        return effectGid;
    }

    public void setEffectGid(int effectGid) {
        this.effectGid = effectGid;
    }

    public int getTriggerTime() {
        return triggerTime;
    }

    public void setTriggerTime(int triggerTme) {
        this.triggerTime = triggerTme;
    }

   

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
}