package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "u_bp_a")
public class UserBattlePassActivity extends UserActivityBasic {

    private static final long serialVersionUID = -5055321638853975581L;
    private int score;
    private List<Integer> finishTierRewards = Lists.newArrayList();
    private boolean buyBattlePass;

    private boolean finish; //本赛季是否结束，并发送了相关未领取的奖品
    private int finishTime; //结束的时间

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.score = rs.getInt("score");
        this.finishTierRewards = GameUtility.splitAsIntegerList(rs.getString("finish_tier_reward"), ",");
        this.buyBattlePass = rs.getBoolean("buy_battle_pass");
        this.finish = rs.getBoolean("finish");
        this.finishTime = rs.getInt("finish_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "score", "buy_battle_pass", "finish_tier_reward", "finish", "finish_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { score, buyBattlePass, StringUtils.join(finishTierRewards, ","), finish, finishTime };
    }

    @Override
    public String getEntryTableName() {
        return "user_battle_pass_activity";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public List<Integer> getFinishTierRewards() {
        return Collections.unmodifiableList(finishTierRewards);
    }

    public void addFinishRewardId(int rewardId) {
        if (!finishTierRewards.contains(rewardId)) {
            finishTierRewards.add(rewardId);
        }
    }

    public boolean containRewardId(int rewardId) {
        return finishTierRewards.contains(rewardId);
    }

    public void testClearRewardId() {
        finishTierRewards.clear();
    }

    public boolean isBuyBattlePass() {
        return buyBattlePass;
    }

    public void setBuyBattlePass(boolean buyBattlePass) {
        this.buyBattlePass = buyBattlePass;
    }

    public boolean isFinish() {
        return finish;
    }

    public void setFinish(boolean finish) {
        this.finish = finish;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

}
