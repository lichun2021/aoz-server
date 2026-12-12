package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "user_world_mission")
public class UserWorldMission extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060526L;

    public final transient String EntryTableName = "user_world_mission_rewarded";

    private transient Object[] oldColumnValue;

    private long id;
    private long userId;
    private long gid;
    private boolean target1Rewarded = false;
    private boolean target2Rewarded = false;
    private boolean target3Rewarded = false;
    private boolean target4Rewarded = false;
    private boolean target5Rewarded = false;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getLong("gid");
        this.target1Rewarded = rs.getBoolean("target_1_rewarded");
        this.target2Rewarded = rs.getBoolean("target_2_rewarded");
        this.target3Rewarded = rs.getBoolean("target_3_rewarded");
        this.target4Rewarded = rs.getBoolean("target_4_rewarded");
        this.target5Rewarded = rs.getBoolean("target_5_rewarded");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "target_1_rewarded", "target_2_rewarded", "target_3_rewarded", "target_4_rewarded", "target_5_rewarded" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.gid, this.target1Rewarded, this.target2Rewarded, this.target3Rewarded, this.target4Rewarded, this.target5Rewarded };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long uid) {
        userId = uid;
    }
    
    public long getMissionGid() {
        return gid;
    }
    
    public void setMissionGid(long g) {
        gid = g;
    }
    
    public boolean getTarget1Rewarded() {
        return target1Rewarded;
    }

    public void setTarget1Rewarded(boolean b) {
        target1Rewarded = b;
    }
    
    public boolean getTarget2Rewarded() {
        return target2Rewarded;
    }

    public void setTarget2Rewarded(boolean b) {
        target2Rewarded = b;
    }
    public boolean getTarget3Rewarded() {
        return target3Rewarded;
    }

    public void setTarget3Rewarded(boolean b) {
        target3Rewarded = b;
    }
    public boolean getTarget4Rewarded() {
        return target4Rewarded;
    }

    public void setTarget4Rewarded(boolean b) {
        target4Rewarded = b;
    }
    public boolean getTarget5Rewarded() {
        return target5Rewarded;
    }

    public void setTarget5Rewarded(boolean b) {
        target5Rewarded = b;
    }

}
