package com.camelgames.doomsdayserver.bean.supercarnival;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "super_carnival_war_kill_log")
public class SuperCarnivalWarKillLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "super_carnival_war_kill_log";

    private long id;
    private long userId;
    private long warId;
    private long warTime;
    private int userServerId;
    private int battleServerId;
    private long killCount;
    private long woundCount;
    private long deadCount;
    private double titanDamage;
    private double warPlaneDamage;


    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.warTime = rs.getLong("war_time");
        this.userServerId = rs.getInt("user_server_id");
        this.battleServerId = rs.getInt("battle_server_id");
        this.killCount = rs.getLong("kill_count");
        this.woundCount = rs.getLong("wound_count");
        this.deadCount = rs.getLong("dead_Count");
        this.titanDamage = rs.getDouble("titan_dmg");
        this.warPlaneDamage = rs.getDouble("warplane_dmg");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "war_time", "user_server_id", "battle_server_id", "kill_count", "wound_count", "dead_Count", "titan_dmg", "warplane_dmg" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, warId, warTime, userServerId, battleServerId, killCount, woundCount, deadCount, titanDamage, warPlaneDamage };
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getWarTime() {
        return warTime;
    }

    public void setWarTime(long warTime) {
        this.warTime = warTime;
    }

    public int getUserServerId() {
        return userServerId;
    }

    public void setUserServerId(int userServerId) {
        this.userServerId = userServerId;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }

    public long getKillCount() {
        return killCount;
    }

    public void setKillCount(long killCount) {
        this.killCount = killCount;
    }

    public long getWoundCount() {
        return woundCount;
    }

    public void setWoundCount(long woundCount) {
        this.woundCount = woundCount;
    }

    public long getDeadCount() {
        return deadCount;
    }

    public void setDeadCount(long deadCount) {
        this.deadCount = deadCount;
    }

    public double getTitanDamage() {
        return titanDamage;
    }

    public void setTitanDamage(double titanDamage) {
        this.titanDamage = titanDamage;
    }

    public double getWarPlaneDamage() {
        return warPlaneDamage;
    }

    public void setWarPlaneDamage(double warPlaneDamage) {
        this.warPlaneDamage = warPlaneDamage;
    }
}
