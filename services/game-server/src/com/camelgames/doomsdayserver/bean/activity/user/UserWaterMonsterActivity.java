package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "user_water_mons_activity")
public class UserWaterMonsterActivity extends UserActivityBasic {

    /**
     * 
     */
    private static final long serialVersionUID = -1876817407634547970L;

    public static final String EntryTableName = "user_water_mons_activity";

    private int todayTimes;
    private int lastAttackTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.todayTimes = rs.getInt("today_times");
        this.lastAttackTime = rs.getInt("last_attack_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "today_times", "last_attack_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.todayTimes, this.lastAttackTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getTodayTimes() {
        return todayTimes;
    }

    public int getLastAttackTime() {
        return lastAttackTime;
    }

    public void setTodayTimes(int todayTimes) {
        this.todayTimes = todayTimes;
    }

    public void setLastAttackTime(int lastAttackTime) {
        this.lastAttackTime = lastAttackTime;
    }

    public void attackWin() {
        this.todayTimes++;
        this.lastAttackTime = Time.nowInt();
    }

}

