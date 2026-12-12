package com.camelgames.doomsdayserver.bean;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "power_st")
public class UserPowerStatistic extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776998L;

    public static final String EntryTableName = "user_power_stat";

    public static enum UserPowerStatType {
        troop, building, academyTech, defence;
    }

    long userId;
    int troop;
    int building;
    int academyTech;
    int defence;
    int equip;
    int pure;
    int pet;
    int badge;
    int hero;
    int zombieGenePower;
    int armament;
    int decorate;
    int fighter;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        troop = rs.getInt("troop");
        building = rs.getInt("building");
        academyTech = rs.getInt("academy_tech");
        defence = rs.getInt("defence");
        equip = rs.getInt("equip");
        pure = rs.getInt("pure");
        pet = rs.getInt("pet");
        badge = rs.getInt("badge");
        hero = rs.getInt("hero");
        zombieGenePower = rs.getInt("zombie_gene");
        armament = rs.getInt("armament");
        decorate = rs.getInt("decorate");
        fighter = rs.getInt("fighter");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"user_id", "troop", "building", "academy_tech", "defence", "equip", "pure", "pet", "badge", "hero", "zombie_gene","armament", "decorate", "fighter" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.userId, this.troop, this.building, this.academyTech, this.defence, this.equip, this.pure, this.pet, this.badge, this.hero,
                this.zombieGenePower,armament, decorate, this.fighter };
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
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getTroop() {
        return troop;
    }

    public void setTroop(int troop) {
        this.troop = troop;
    }

    public int getBuilding() {
        return building;
    }

    public void setBuilding(int building) {
        this.building = building;
    }

    public int getAcademyTech() {
        return academyTech;
    }

    public void setAcademyTech(int academyTech) {
        this.academyTech = academyTech;
    }

    public int getDefence() {
        return defence;
    }

    public void setDefence(int defence) {
        this.defence = defence;
    }

    public int getEquip() {
        return equip;
    }

    public void setEquip(int equip) {
        this.equip = equip;
    }

    public int getPure() {
        return pure;
    }

    public void setPure(int pure) {
        this.pure = pure;
    }

    public int getPower() {
        return troop + building + academyTech + defence + equip + pure + pet + badge + hero + zombieGenePower + armament + decorate + fighter;
    }

    public int getPet() {
        return pet;
    }

    public void setPet(int pet) {
        this.pet = pet;
    }

    public int getBadge() {
        return badge;
    }

    public void setBadge(int badge) {
        this.badge = badge;
    }

    public int getHero() {
        return hero;
    }

    public void setHero(int hero) {
        this.hero = hero;
    }

    public int getZombieGenePower() {
        return zombieGenePower;
    }

    public void setZombieGenePower(int zombieGenePower) {
        this.zombieGenePower = zombieGenePower;
    }
    
    public int getArmament() {
		return armament;
	}

	public void setArmament(int armament) {
		this.armament = armament;
	}

    public int getDecorate() {
        return decorate;
    }

    public void setDecorate(int decorate) {
        this.decorate = decorate;
    }

    public int getFighter() {
        return fighter;
    }

    public void setFighter(int fighter) {
        this.fighter = fighter;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}