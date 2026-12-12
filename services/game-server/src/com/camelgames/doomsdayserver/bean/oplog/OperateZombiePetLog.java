package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "OperateZombiePetLog_")
public class OperateZombiePetLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "operate_zombie_pet_log";

    private transient Object[] oldColumnValue;

    private long id;
    private long userId;
    private long operateTime = Time.nowLong();
    private int gid;
    private int healType;// 1免费 2 黄金
    private int intimacyType;//1免费
    private int exploreType; //品质

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.operateTime = rs.getLong("operate_time");
        this.gid = rs.getInt("gid");
        this.healType = rs.getInt("heal_type");
        this.intimacyType = rs.getInt("intimacy_type");
        this.exploreType = rs.getInt("explore_type");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "operate_time", "gid", "heal_type", "intimacy_type", "explore_type"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.operateTime, this.gid, this.healType, this.intimacyType, this.exploreType};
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

    @Override
    public String[] getIncrementColunmNames() {
        return null;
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

    
    public long getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(long operateTime) {
        this.operateTime = operateTime;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getHealType() {
        return healType;
    }

    public void setHealType(int healType) {
        this.healType = healType;
    }

    public int getIntimacyType() {
        return intimacyType;
    }

    public void setIntimacyType(int intimacyType) {
        this.intimacyType = intimacyType;
    }

    public int getExploreType() {
        return exploreType;
    }

    public void setExploreType(int exploreType) {
        this.exploreType = exploreType;
    }
}