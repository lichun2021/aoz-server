package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "user_open_power_act_rank_")
public class UserOpenPowerActRank extends UserActivityBasic {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_open_power_act_rank";

    private int rank;
    private long power;
    private long rewardTime;
    private List<Integer> reward = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.rank = rs.getInt("rank");
        this.power = rs.getLong("power");
        this.rewardTime = rs.getLong("reward_time");
        this.reward = GameUtility.convertStringToList(rs.getString("reward"), Integer.class);
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "`rank`", "power", "reward_time", "reward" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.rank, this.power, this.rewardTime, GameUtility.convertListToString(this.reward) };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public long getPower() {
        return power;
    }

    public void setPower(long power) {
        this.power = power;
    }

    public long getRewardTime() {
        return rewardTime;
    }

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    public List<Integer> getReward() {
        return reward;
    }

    public void setReward(List<Integer> reward) {
        this.reward = reward;
    }

    public boolean isReward() {
        return this.rewardTime > 0;
    }

}
