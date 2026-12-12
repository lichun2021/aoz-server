package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "alli_vs_f_b")
public class AlliVsFlagBet extends AlliVsFlag {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "allivs_flag_bet";

    private long userId;
    private long roundId;
    private boolean settle;
    private int mojo;
    private int retMojo;
    private long createTime = Time.nowLong();

    @Override
    protected void processExtraColumns(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.roundId = rs.getLong("round_id");
        this.settle = rs.getBoolean("settle");
        this.mojo = rs.getInt("mojo");
        this.createTime = rs.getLong("create_time");
        this.retMojo = rs.getInt("ret_mojo");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "user_id", "round_id", "settle", "mojo", "create_time", "ret_mojo" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { userId, roundId, settle, mojo, createTime, retMojo };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public long getRoundId() {
        return roundId;
    }

    public AlliVsFlagBet setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public AlliVsFlagBet setRoundId(long roundId) {
        this.roundId = roundId;
        return this;
    }

    public boolean isSettle() {
        return settle;
    }

    public AlliVsFlagBet setSettle(boolean settle) {
        this.settle = settle;
        return this;
    }

    public int getMojo() {
        return mojo;
    }

    public AlliVsFlagBet setMojo(int mojo) {
        this.mojo = mojo;
        return this;
    }

    public long getCreateTime() {
        return createTime;
    }

    public AlliVsFlagBet setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public int getRetMojo() {
        return retMojo;
    }

    public AlliVsFlagBet setRetMojo(int retMojo) {
        this.retMojo = retMojo;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
