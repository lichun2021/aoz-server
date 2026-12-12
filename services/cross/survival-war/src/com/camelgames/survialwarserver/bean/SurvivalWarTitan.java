package com.camelgames.survialwarserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "survival_war_titan")
public class SurvivalWarTitan extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120222335691776996L;
    public static final String EntryTableName = "survival_war_titan";

    long id;
    long userId;
    int type;
    String name;
    int gid;
    int advanceLevel = 0;
    long troopId;
    List<Integer> skills = Lists.newArrayList();
    int wearSkin;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        type = rs.getInt("type");
        name = rs.getString("name");
        gid = rs.getInt("gid");
        advanceLevel = rs.getInt("advance_level");
        troopId = rs.getLong("troop_id");
        skills = GameUtility.convertStringToList(rs.getString("skills"), Integer.class);
        wearSkin = rs.getInt("wear_skin");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "type","name", "gid", "advance_level", "troop_id", "skills","wear_skin"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.type, name, gid,  advanceLevel, troopId ,GameUtility.convertListToString(skills),wearSkin };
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
        return false;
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
        return id;
    }


    @Override
    public String toString() {
        return String.format("");
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getAdvanceLevel() {
        return advanceLevel;
    }

    public void setAdvanceLevel(int advanceLevel) {
        this.advanceLevel = advanceLevel;
    }

    public long getTroopId() {
        return troopId;
    }

    public void setTroopId(long troopId) {
        this.troopId = troopId;
    }

    public List<Integer> getSkills() {
        return skills;
    }

    public void setSkills(List<Integer> skills) {
        this.skills = skills;
    }

    public boolean isTitanIdle() {
        return this.troopId == 0l;
    }

    public int getWearSkin() {
        return wearSkin;
    }

    public void setWearSkin(int wearSkin) {
        this.wearSkin = wearSkin;
    }
}
