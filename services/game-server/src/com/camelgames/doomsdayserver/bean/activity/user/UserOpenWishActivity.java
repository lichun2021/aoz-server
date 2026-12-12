package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "u_wish_flag")
public class UserOpenWishActivity extends UserActivityBasic {
    private static final long serialVersionUID = -7850917960550868347L;

    public static final String EntryTableName = "user_open_wish_activity";

    private int level;
    private int pay;
    private int win;
    private int rewardTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.level = rs.getInt("level");
        this.pay = rs.getInt("pay");
        this.win = rs.getInt("win");
        this.rewardTime = rs.getInt("reward_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "level", "pay", "win", "reward_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.level, this.pay, this.win, this.rewardTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getLevel() {
        return level;
    }

    public int getPay() {
        return pay;
    }

    public int getWin() {
        return win;
    }

    public int getRewardTime() {
        return rewardTime;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setPay(int pay) {
        this.pay = pay;
    }

    public void setWin(int win) {
        this.win = win;
    }

    public void setRewardTime(int rewardTime) {
        this.rewardTime = rewardTime;
    }

    public boolean isFinish() {
        return this.rewardTime > 0;
    }

}
