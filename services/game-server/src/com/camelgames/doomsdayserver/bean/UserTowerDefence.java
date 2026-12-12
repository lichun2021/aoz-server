package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_td_")
public class UserTowerDefence extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -8257635859608975452L;

    public static final String EntryTableName = "user_tower_defence";

    private long userId;
    private int lastLevel;
    private int lastFightTime;
    private int lastViewTime; //上一次查看塔防界面的时间
    private boolean needRemind; //是否需要被提醒
    private String key;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        lastLevel = rs.getInt("last_level");
        lastFightTime = rs.getInt("last_fight_time");
        key = rs.getString("secret_key");
        lastViewTime = rs.getInt("last_view_time");
        needRemind = rs.getBoolean("need_remind");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "last_level", "secret_key", "last_fight_time", "last_view_time", "need_remind" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, lastLevel, key, lastFightTime, lastViewTime, needRemind };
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

    public int getLastLevel() {
        return lastLevel;
    }

    public void setLastLevel(int lastLevel) {
        this.lastLevel = lastLevel;
    }

    public int getLastFightTime() {
        return lastFightTime;
    }

    public void setLastFightTime(int lastFightTime) {
        this.lastFightTime = lastFightTime;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public int getLastViewTime() {
        return lastViewTime;
    }

    public void setLastViewTime(int lastViewTime) {
        this.lastViewTime = lastViewTime;
    }

    public boolean isNeedRemind() {
        return needRemind;
    }

    public void setNeedRemind(boolean needRemind) {
        this.needRemind = needRemind;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }


}
