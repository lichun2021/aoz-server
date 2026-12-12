package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "usr_d")
public class UserDonateInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -6884505732644060528L;

    public static final String EntryTableName = "user_donate";

    private long userId;
    private int resTimes;
    private int resRefreshTime;
    private int mojoTimes;
    private int mojoRefreshTime;
    int score;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.resTimes = rs.getInt("res_times");
        this.resRefreshTime = rs.getInt("res_refresh_time");
        this.mojoTimes = rs.getInt("mojo_times");
        this.mojoRefreshTime = rs.getInt("mojo_refresh_time");
        this.score = rs.getInt("score");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "res_times", "res_refresh_time", "mojo_times", "mojo_refresh_time", "score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.resTimes, this.resRefreshTime, this.mojoTimes, this.mojoRefreshTime, score };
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

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getResTimes() {
        return resTimes;
    }

    public void setResTimes(int resTimes) {
        this.resTimes = resTimes;
    }

    public int getResRefreshTime() {
        return resRefreshTime;
    }

    public void setResRefreshTime(int resRefreshTime) {
        this.resRefreshTime = resRefreshTime;
    }

    public int getMojoTimes() {
        return mojoTimes;
    }

    public void setMojoTimes(int mojoTimes) {
        this.mojoTimes = mojoTimes;
    }

    public int getMojoRefreshTime() {
        return mojoRefreshTime;
    }

    public void setMojoRefreshTime(int mojoRefreshTime) {
        this.mojoRefreshTime = mojoRefreshTime;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

}