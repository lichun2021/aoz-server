package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "c_r_s")
public class CheatResSeller extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060526L;

    public static final String EntryTableName = "res_seller";

    long id;
    long userId;
    int teleportTime;
    int attackedTime;
    String ip;

    int attackedAfterTpCount;
    int food;
    int oil;
    int iron;
    int rareEarth;
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.teleportTime = rs.getInt("teleport_time");
        this.attackedTime = rs.getInt("attacked_time");
        this.ip = rs.getString("ip");
        this.attackedAfterTpCount = rs.getInt("attacked_count");
        this.food = rs.getInt("food");
        this.oil = rs.getInt("oil");
        this.iron = rs.getInt("iron");
        this.rareEarth = rs.getInt("rare_earth");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "teleport_time", "attacked_time", "ip", "attacked_count", "food", "oil", "iron", "rare_earth" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, teleportTime, attackedTime, ip, attackedAfterTpCount, food, oil, iron, rareEarth };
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public int getTeleportTime() {
        return teleportTime;
    }

    public void setTeleportTime(int teleportTime) {
        this.teleportTime = teleportTime;
    }

    public int getAttackedTime() {
        return attackedTime;
    }

    public void setAttackedTime(int attackedTime) {
        this.attackedTime = attackedTime;
    }

    public int getAttackedAfterTpCount() {
        return attackedAfterTpCount;
    }

    public void setAttackedAfterTpCount(int attackedAfterTpCount) {
        this.attackedAfterTpCount = attackedAfterTpCount;
    }

    public int getFood() {
        return food;
    }

    public void setFood(int food) {
        this.food = food;
    }

    public int getOil() {
        return oil;
    }

    public void setOil(int oil) {
        this.oil = oil;
    }

    public int getIron() {
        return iron;
    }

    public void setIron(int iron) {
        this.iron = iron;
    }

    public int getRareEarth() {
        return rareEarth;
    }

    public void setRareEarth(int rareEarth) {
        this.rareEarth = rareEarth;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}