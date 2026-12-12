package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @ClassName CumulativeLoinData
 * @BelongPackage com.camelgames.doomsdayserver.bean.cumulativelogin
 * @Description: 用户累积登录数据对象
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/6/29
 * @Version V1.1.0
 */
@CacheAnnotation(prefix = "cumulative_login_")
public class UserCumulativeLoginActivity extends UserActivityBasic {
    private static final long serialVersionUID = -7120254335691776906L;

    public static final String EntryTableName = "user_cumulative_login_act";
    /**
     * 登录的当前秒级时间戳
     */
    private int loginTime;
    /**
     * 持续登录的总天数
     */
    private int cumulativeDays;
    /**
     * 奖励状态
     */
    private boolean rewardState;

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] {  "login_time", "cumulative_days", "reward_state" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { loginTime, cumulativeDays, rewardState };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.loginTime = rs.getInt("login_time");
        this.cumulativeDays = rs.getInt("cumulative_days");
        this.rewardState = rs.getBoolean("reward_state");
    }

    public int getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(int loginTime) {
        this.loginTime = loginTime;
    }

    public int getCumulativeDays() {
        return cumulativeDays;
    }

    public void setCumulativeDays(int cumulativeDays) {
        this.cumulativeDays = cumulativeDays;
    }

    public boolean getRewardState() {
        return rewardState;
    }

    public void setRewardState(boolean rewardState) {
        this.rewardState = rewardState;
    }


}
