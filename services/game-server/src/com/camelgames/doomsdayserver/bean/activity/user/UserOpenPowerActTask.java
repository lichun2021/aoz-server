package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "user_open_power_act_task_")
public class UserOpenPowerActTask extends UserActivityBasic {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_open_power_act_task";

    private long currentValue;
    private long targetValue;
    private long rewardTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.currentValue = rs.getLong("cur_val");
        this.targetValue = rs.getLong("tar_val");
        this.rewardTime = rs.getLong("reward_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "cur_val", "tar_val", "reward_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.currentValue, this.targetValue, this.rewardTime };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(long currentValue) {
        this.currentValue = currentValue;
    }

    public long getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(long targetValue) {
        this.targetValue = targetValue;
    }

    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    public boolean isReward() {
        return this.rewardTime > 0;
    }

    public boolean isFinish() {
        return this.currentValue >= this.targetValue;
    }

}
