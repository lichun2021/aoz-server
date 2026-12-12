package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.ServerUtility;

@CacheAnnotation(prefix = "u_l_r_a")
public class UserLoginRewardActivity extends UserActivityBasic {
    private static final long serialVersionUID = -7850917960550868347L;
    private int rewardTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        rewardTime = rs.getInt("reward_time");
    }

    public boolean canGetReward(int currentTime) {
        if (rewardTime > 0 && ServerUtility.isIntTimeSameDate(currentTime, rewardTime)) {
            return false;
        }
        return true;
    }

    public int getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(int rewardTime) {
        this.rewardTime = rewardTime;
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "reward_time" };
    }

    @Override
    protected Object[] getExtraValues() {

        return new Object[] { rewardTime };
    }

    @Override
    public String getEntryTableName() {
        return "user_login_reward_act";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}
