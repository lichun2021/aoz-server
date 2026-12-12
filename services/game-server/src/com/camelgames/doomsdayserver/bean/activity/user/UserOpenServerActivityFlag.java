package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "u_o_s_act_flag")
public class UserOpenServerActivityFlag extends UserActivityBasic {
    private static final long serialVersionUID = -7850917960550868347L;

    public static final String EntryTableName = "user_open_server_activity_flag";

    private int rewardTime; // 所有开服活动都完成以后, 会设置这个标记位

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.rewardTime = rs.getInt("reward_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "reward_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.rewardTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(int rewardTime) {
        this.rewardTime = rewardTime;
    }

    public boolean finish() {
        return this.rewardTime > 0;
    }

}
