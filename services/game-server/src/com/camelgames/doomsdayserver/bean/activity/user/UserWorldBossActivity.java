package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "UserWorldBossActivity_")
public class UserWorldBossActivity extends UserActivityBasic {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "user_world_boss_activity";

    private int num;
    private long damage;
    private int todayTimes;
    private int lastAttackTime;
    private int activityType;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.num = rs.getInt("num");
        this.damage = rs.getLong("damage");
        this.todayTimes = rs.getInt("today_times");
        this.lastAttackTime = rs.getInt("last_attack_time");
        this.activityType = rs.getInt("activity_type");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "num", "damage", "today_times", "last_attack_time", "activity_type" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.num, this.damage, this.todayTimes, this.lastAttackTime, activityType };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public long getDamage() {
        return damage;
    }

    public void setDamage(long damage) {
        this.damage = damage;
    }

    public int getTodayTimes() {
        return todayTimes;
    }

    public void setTodayTimes(int todayTimes) {
        this.todayTimes = todayTimes;
    }

    public int getLastAttackTime() {
        return lastAttackTime;
    }

    public void setLastAttackTime(int lastAttackTime) {
        this.lastAttackTime = lastAttackTime;
    }

    public int getActivityType() {
        return activityType;
    }

    public void setActivityType(int activityType) {
        this.activityType = activityType;
    }

}
