package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "UserFirstPayActivity_")
public class UserFirstPayActivity extends UserActivityBasic {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "user_first_pay_activity";

    private int paymentType;
    private int rewardTime; // 0: 1: >1:领取奖励时间
    private int monthCard;
    private int fadeCard;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.paymentType = rs.getInt("payment_type");
        this.rewardTime = rs.getInt("reward_time");
        this.monthCard = rs.getInt("month_card");
        this.fadeCard = rs.getInt("fade_card");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "payment_type", "reward_time", "month_card", "fade_card" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.paymentType, this.rewardTime, this.monthCard, this.fadeCard };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(int paymentType) {
        this.paymentType = paymentType;
    }

    public int getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(int rewardTime) {
        this.rewardTime = rewardTime;
    }

    public boolean canRewardFirstPay() {
        return this.paymentType > 0;
    }

    public boolean hasRewardFirstPay() {
        return this.rewardTime > 0;
    }

    public int getMonthCard() {
        return monthCard;
    }

    public int getFadeCard() {
        return fadeCard;
    }

    public void setMonthCard(int monthCard) {
        this.monthCard = monthCard;
    }

    public void setFadeCard(int fadeCard) {
        this.fadeCard = fadeCard;
    }

    public boolean hasRewardMonthCard() {
        return this.monthCard > 0;
    }

    public boolean hasRewardFadeCard() {
        return this.fadeCard > 0;
    }

}
