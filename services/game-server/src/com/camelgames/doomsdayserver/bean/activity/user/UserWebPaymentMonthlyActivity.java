package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "user_web_payment_monthly_activity")
public class UserWebPaymentMonthlyActivity extends UserActivityBasic {

    private static final long serialVersionUID = -8119526594779006801L;
    private boolean webLoginReward;
    private boolean webPurchaseReward;

    public static final String EntryTableName = "user_web_payment_monthly_activity";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.webLoginReward = rs.getBoolean("web_login_reward");
        this.webPurchaseReward = rs.getBoolean("web_purchase_reward");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "web_login_reward", "web_purchase_reward" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.webLoginReward, this.webPurchaseReward };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public boolean isWebLoginReward() {
        return webLoginReward;
    }

    public void setWebLoginReward(boolean webLoginReward) {
        this.webLoginReward = webLoginReward;
    }

    public boolean isWebPurchaseReward() {
        return webPurchaseReward;
    }

    public void setWebPurchaseReward(boolean webPurchaseReward) {
        this.webPurchaseReward = webPurchaseReward;
    }
}
