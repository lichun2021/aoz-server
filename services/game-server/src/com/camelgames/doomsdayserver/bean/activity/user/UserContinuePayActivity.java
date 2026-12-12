package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "UserContinuePayActivity_")
public class UserContinuePayActivity extends UserActivityBasic {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "user_continue_pay_activity";

    private int days;
    private long startTime;
    private long endTime;
    private int curPay;
    private int maxPay;
    private long rewardTime;
    private List<Integer> reward = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.days = rs.getInt("days");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.curPay = rs.getInt("cur_pay");
        this.maxPay = rs.getInt("max_pay");
        this.rewardTime = rs.getLong("reward_time");
        this.reward = GameUtility.convertStringToList(rs.getString("reward"), Integer.class);
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "days", "start_time", "end_time", "cur_pay", "max_pay", "reward_time", "reward" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.days, this.startTime, this.endTime, this.curPay, this.maxPay, this.rewardTime, GameUtility.convertListToString(this.reward) };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public int getCurPay() {
        return curPay;
    }

    public void setCurPay(int curPay) {
        this.curPay = curPay;
    }

    public int getMaxPay() {
        return maxPay;
    }

    public void setMaxPay(int maxPay) {
        this.maxPay = maxPay;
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

    public boolean isTodayAct() {
        long now = Time.nowLong();
        return this.startTime <= now && now <= this.endTime;
    }

    public boolean isComplete() {
        return this.curPay >= this.maxPay;
    }

    public boolean isReward() {
        return this.rewardTime > 0;
    }

    public void addPay(int payMojo) {
        this.curPay += payMojo;
    }

}
