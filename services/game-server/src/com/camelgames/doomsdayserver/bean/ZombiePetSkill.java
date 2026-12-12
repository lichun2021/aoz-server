package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ZombiePetSkillStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "z_pet_skill_")
public class ZombiePetSkill extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 412025433569112345L;
    public static final String EntryTableName = "zombie_pet_skill";

    private long id;
    private long userId;
    private int gid;
    private int petGid;
    private ZombiePetSkillStatus state = ZombiePetSkillStatus.available;
    private long startTime;
    private long finishTime;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.petGid = rs.getInt("pet_gid");
        this.state = IdEnum.get(ZombiePetSkillStatus.class, rs.getInt("state"));
        this.startTime = rs.getLong("start_time");
        this.finishTime = rs.getLong("finish_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "pet_gid", "state", "start_time", "finish_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.gid, petGid, this.state.id(), this.startTime, this.finishTime };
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

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public int getPetGid() {
        return petGid;
    }

    public void setPetGid(int petGid) {
        this.petGid = petGid;
    }

    public ZombiePetSkillStatus getState() {
        return state;
    }

    public void markStateAvailable() {
        this.state = ZombiePetSkillStatus.available;
        this.startTime = this.finishTime = 0L;
    }

    public void markStateCD(long cd) {
        this.state = ZombiePetSkillStatus.inCD;
        this.startTime = Time.nowLong();
        this.finishTime = this.startTime + cd;
    }

    public boolean inCD() {
        return this.state == ZombiePetSkillStatus.inCD;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}