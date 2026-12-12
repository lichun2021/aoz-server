package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "uap_item_a")
public class UserAccumulatePaymentItemActivity extends UserActivityBasic {

    private static final long serialVersionUID = -2528307431791792353L;
    private int totalMojo; //总的充值金额
    private int totalReward; //总的奖励数量

    @Deprecated
    private int takeReward; //已经获取的奖励数量

    private List<Integer> takeRewards = Lists.newArrayList(); //已经获取的奖励列表
    private boolean sendRewardMail; //是否发送了奖励邮件
    private int sendMailTime;


    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.totalMojo = rs.getInt("total_mojo");
        this.totalReward = rs.getInt("total_reward");
        this.takeReward = rs.getInt("take_reward");
        this.sendRewardMail = rs.getBoolean("send_reward_mail");
        this.sendMailTime = rs.getInt("send_mail_time");
        this.takeRewards = GameUtility.splitAsIntegerList(rs.getString("take_rewards"), ",");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "total_mojo", "total_reward", "take_reward", "take_rewards", "send_reward_mail", "send_mail_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { totalMojo, totalReward, takeReward, GameUtility.convertListToString(takeRewards), sendRewardMail, sendMailTime };
    }

    @Override
    public String getEntryTableName() {
        return "user_accumulate_payment_item_act";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public void addMojo(int mojo) {
        this.totalMojo = this.totalMojo + mojo;
    }

    public int getTotalMojo() {
        return totalMojo;
    }

    public int getTotalReward() {
        return totalReward;
    }

    public void setTotalReward(int totalReward) {
        this.totalReward = totalReward;
    }

    //    public int getTakeReward() {
    //        return takeReward;
    //    }
    //
    //    public void setTakeReward(int takeReward) {
    //        this.takeReward = takeReward;
    //    }


    public boolean isSendRewardMail() {
        return sendRewardMail;
    }

    public void setSendRewardMail(boolean sendRewardMail) {
        this.sendRewardMail = sendRewardMail;
    }

    public boolean needRewardMail() {
        return this.takeReward < this.totalReward && !this.sendRewardMail;
    }

    public int getSendMailTime() {
        return sendMailTime;
    }

    public void setSendMailTime(int sendMailTime) {
        this.sendMailTime = sendMailTime;
    }

    public int getTakeReward(int index) {
        return takeRewards != null && index < takeRewards.size() ? takeRewards.get(index) : 0;
    }

    public int getTotalTakeReward() {
        if (takeRewards == null) {
            return 0;
        } else {
            int total = 0;
            for (int t : takeRewards) {
                total += t;
            }
            return total;
        }
    }

    public void setTakeReward(int index, int count) {
        if (takeRewards == null) {
            takeRewards = Lists.newArrayList();
        }
        Assertion.isTrue(index < 100, "reward type can not exceed 100!");
        while (index >= takeRewards.size()) {
            takeRewards.add(0);
        }
        takeRewards.set(index, count);
    }

}
