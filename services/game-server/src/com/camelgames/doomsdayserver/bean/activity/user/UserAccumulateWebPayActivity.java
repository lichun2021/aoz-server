package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "user_accumulate_webpay_activity")
public class UserAccumulateWebPayActivity extends UserActivityBasic {

    private int lastPayAmount; // 上一次支付成功累计的数量
    private int payAmount;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.lastPayAmount = rs.getInt("last_pay_amount");
        this.payAmount = rs.getInt("pay_amount");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "last_pay_amount", "pay_amount" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.lastPayAmount, this.payAmount};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return "user_accumulate_webpay_activity";
    }

    public int getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(int payAmount) {
        this.payAmount = payAmount;
    }

    public int getLastPayAmount() {
        return lastPayAmount;
    }

    public void setLastPayAmount(int lastPayAmount) {
        this.lastPayAmount = lastPayAmount;
    }
}
