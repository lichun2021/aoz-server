package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "u_mc_bp_ai")
public class UserMainCityBPActInfo extends UserActivityBasic {
    private static final long serialVersionUID = 7549829582987944069L;

    public static final String EntryTableName = "user_maincity_bp_act_info";

    private boolean paid;
    private int normalRewardLevel; // 普通奖励已领取等级
    private int paidRewardLevel; // 付费奖励已领取等级
    private int settleTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        paid = rs.getBoolean("paid");
        normalRewardLevel = rs.getInt("normal_reward_level");
        paidRewardLevel = rs.getInt("paid_reward_level");
        settleTime = rs.getInt("settle_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "paid", "normal_reward_level", "paid_reward_level", "settle_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { paid, normalRewardLevel, paidRewardLevel, settleTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public int getNormalRewardLevel() {
        return normalRewardLevel;
    }

    public void setNormalRewardLevel(int normalRewardLevel) {
        this.normalRewardLevel = normalRewardLevel;
    }

    public int getPaidRewardLevel() {
        return paidRewardLevel;
    }

    public void setPaidRewardLevel(int paidRewardLevel) {
        this.paidRewardLevel = paidRewardLevel;
    }

    public int getSettleTime() {
        return settleTime;
    }

    public void setSettleTime(int settleTime) {
        this.settleTime = settleTime;
    }
}
