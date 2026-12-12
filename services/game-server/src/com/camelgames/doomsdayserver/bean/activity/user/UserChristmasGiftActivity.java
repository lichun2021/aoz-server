package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "u_cg_a")
public class UserChristmasGiftActivity extends UserActivityBasic {

    private static final long serialVersionUID = 2766038117235227120L;
    private long lastGiftIntervalTime; //上次玩家领取礼物按照整点计算的时间

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.lastGiftIntervalTime = rs.getLong("last_gift_interval_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "last_gift_interval_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { lastGiftIntervalTime };
    }

    @Override
    public String getEntryTableName() {
        return "user_christmas_gift_activity";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getLastGiftIntervalTime() {
        return lastGiftIntervalTime;
    }

    public void setLastGiftIntervalTime(long lastGiftIntervalTime) {
        this.lastGiftIntervalTime = lastGiftIntervalTime;
    }
}
