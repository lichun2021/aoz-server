package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Sets;

@CacheAnnotation(prefix = "user_incity_war_act")
public class UserIncityWarActivity extends UserActivityBasic {

    private static final long serialVersionUID = 6321705644673539776L;

    public static final String EntryTableName = "user_incity_war_activity";

    private int weaponLevel;
    private int weaponExp;
    private int bestScore;
    private int todayBestScore;
    private int fightCount;
    private int buyCount;
    private long refreshTime;
    private long dailyRewardTime;
    private long finalRewardTime;
    private long bestScoreTime;
    private String secretKey;
    private int enterCityLevel;
    private boolean refund;
    private int refundCount;
    private int curStage;
    private Set<Integer> levelRewards = Sets.newHashSet();
    private long levelRewardTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.weaponLevel = rs.getInt("weapon_level");
        this.weaponExp = rs.getInt("weapon_exp");
        this.bestScore = rs.getInt("best_score");
        this.todayBestScore = rs.getInt("today_best_score");
        this.fightCount = rs.getInt("fight_count");
        this.buyCount = rs.getInt("buy_count");
        this.refreshTime = rs.getLong("refresh_time");
        this.dailyRewardTime = rs.getLong("daily_reward_time");
        this.finalRewardTime = rs.getLong("final_reward_time");
        this.secretKey = rs.getString("secret_key");
        this.bestScoreTime = rs.getLong("best_score_time");
        this.enterCityLevel = rs.getInt("enter_city_level");
        this.refund = rs.getBoolean("refund");
        this.refundCount = rs.getInt("refund_count");
        this.curStage = rs.getInt("cur_stage");
        this.levelRewards = GameUtility.convertStringToSet(rs.getString("level_reward"), Integer.TYPE);
        this.levelRewardTime = rs.getLong("level_reward_time");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "weapon_level", "weapon_exp", "best_score", "today_best_score", "fight_count", "buy_count", "refresh_time", "daily_reward_time",
                "final_reward_time", "secret_key", "best_score_time", "enter_city_level", "refund", "refund_count", "cur_stage", "level_reward", "level_reward_time" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.weaponLevel, this.weaponExp, this.bestScore, todayBestScore, fightCount, buyCount, refreshTime, dailyRewardTime,
                finalRewardTime, secretKey, bestScoreTime, enterCityLevel, refund, refundCount, curStage, GameUtility.convertListToString(levelRewards),
                levelRewardTime
        };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getWeaponLevel() {
        return weaponLevel;
    }

    public void setWeaponLevel(int weaponLevel) {
        this.weaponLevel = weaponLevel;
    }

    public int getWeaponExp() {
        return weaponExp;
    }

    public void setWeaponExp(int weaponExp) {
        this.weaponExp = weaponExp;
    }

    public int getBestScore() {
        return bestScore;
    }

    public void setBestScore(int bestScore) {
        this.bestScore = bestScore;
    }

    public int getTodayBestScore() {
        return todayBestScore;
    }

    public void setTodayBestScore(int todayBestScore) {
        this.todayBestScore = todayBestScore;
    }

    public int getFightCount() {
        return fightCount;
    }

    public void setFightCount(int fightCount) {
        this.fightCount = fightCount;
    }

    public int getBuyCount() {
        return buyCount;
    }

    public void setBuyCount(int buyCount) {
        this.buyCount = buyCount;
    }

    public long getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(long refreshTime) {
        this.refreshTime = refreshTime;
    }

    public long getDailyRewardTime() {
        return dailyRewardTime;
    }

    public void setDailyRewardTime(long dailyRewardTime) {
        this.dailyRewardTime = dailyRewardTime;
    }

    public long getFinalRewardTime() {
        return finalRewardTime;
    }

    public void setFinalRewardTime(long finalRewardTime) {
        this.finalRewardTime = finalRewardTime;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public long getBestScoreTime() {
        return bestScoreTime;
    }

    public void setBestScoreTime(long bestScoreTime) {
        this.bestScoreTime = bestScoreTime;
    }

    public int getEnterCityLevel() {
        return enterCityLevel;
    }

    public void setEnterCityLevel(int enterCityLevel) {
        this.enterCityLevel = enterCityLevel;
    }

    public boolean isRefund() {
        return refund;
    }

    public void setRefund(boolean refund) {
        this.refund = refund;
    }

    public int getRefundCount() {
        return refundCount;
    }

    public void setRefundCount(int refundCount) {
        this.refundCount = refundCount;
    }

    public int getCurStage() {
        return curStage;
    }

    public void setCurStage(int curStage) {
        this.curStage = curStage;
    }

    public Set<Integer> getLevelRewards() {
        return levelRewards;
    }

    public void addLevelReward(int level) {
        this.levelRewards.add(level);
    }
    
    public boolean hasLevelReward(int level) {
        return this.levelRewards.contains(level);
    }

    public long getLevelRewardTime() {
        return levelRewardTime;
    }

    public void setLevelRewardTime(long levelRewardTime) {
        this.levelRewardTime = levelRewardTime;
    }
}

