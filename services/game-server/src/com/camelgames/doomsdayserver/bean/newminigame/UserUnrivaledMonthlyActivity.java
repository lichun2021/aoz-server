package com.camelgames.doomsdayserver.bean.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.user.UserActivityBasic;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;

@CacheAnnotation(prefix = "user_unrivaled_monthly_activity")
public class UserUnrivaledMonthlyActivity extends UserActivityBasic {


    private static final long serialVersionUID = 6664151086669293164L;
    public static final String EntryTableName = "user_unrivaled_monthly_activity";
    private int accumulateScore; // 累充积分
    private int rankScore; // 排名积分
    private int lastScore; // 用于分享的上次战斗积分
    private int battleCount; // 今天战斗次数
    private int buyCount; // 购买次数
    private long lastRefreshTime;
    private Set<Integer> accumulateRewardLevel = Sets.newHashSet();
    private Map<Integer, Integer> payCount = Maps.newHashMap();
    private Map<Integer, Integer> buyItemGoldCount = Maps.newHashMap();
    private boolean inLevel; // 在关卡中
    private int levelId; // 关卡id
    private List<Integer> initItem = Lists.newArrayList(); // 开启关卡带进去的道具，结束时扣除，没结束活动结束扣除
    private String myKey;
    private boolean finish; // 活动结束补发字段

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.accumulateScore = rs.getInt("accumulate_score");
        this.rankScore = rs.getInt("rank_score");
        this.lastScore = rs.getInt("last_score");
        this.battleCount = rs.getInt("battle_count");
        this.buyCount = rs.getInt("buy_count");
        this.lastRefreshTime = rs.getLong("last_refresh_time");
        this.accumulateRewardLevel = GameUtility.convertStringToSet(rs.getString("accumulate_reward_level"), Integer.class);
        this.payCount = GameUtility.convertListStringToMap(rs.getString("pay_count"));
        this.buyItemGoldCount = GameUtility.convertListStringToMap(rs.getString("buy_item_gold_count"));
        this.inLevel = rs.getBoolean("in_level");
        this.levelId = rs.getInt("level_id");
        this.initItem = GameUtility.convertStringToList(rs.getString("init_item"), Integer.class);
        this.myKey = rs.getString("my_key");
        this.finish = rs.getBoolean("finish");
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.accumulateScore, this.rankScore, this.lastScore, this.battleCount, this.buyCount, this.lastRefreshTime, GameUtility.convertListToString(this.accumulateRewardLevel), GameUtility.convertIntMapToStr(this.payCount),
                GameUtility.convertIntMapToStr(this.buyItemGoldCount), this.inLevel, this.levelId, GameUtility.convertListToString(this.initItem), this.myKey, this.finish };
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "accumulate_score", "rank_score", "last_score", "battle_count", "buy_count", "last_refresh_time", "accumulate_reward_level", "pay_count", "buy_item_gold_count",
                "in_level", "level_id", "init_item", "my_key", "finish" };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getAccumulateScore() {
        return accumulateScore;
    }

    public void setAccumulateScore(int accumulateScore) {
        this.accumulateScore = accumulateScore;
    }

    public Set<Integer> getAccumulateRewardLevel() {
        return accumulateRewardLevel;
    }

    public int getBuyCount() {
        return buyCount;
    }

    public long getLastRefreshTime() {
        return lastRefreshTime;
    }

    public int getBattleCount() {
        return battleCount;
    }

    public void setBattleCount(int battleCount) {
        this.battleCount = battleCount;
    }

    public void setBuyCount(int buyCount) {
        this.buyCount = buyCount;
    }

    public void setLastRefreshTime(long lastRefreshTime) {
        this.lastRefreshTime = lastRefreshTime;
    }

    public boolean isAccumulateRewarded(int level) {
        return accumulateRewardLevel.contains(level);
    }

    public void rewardAccumulate(int count) {
        accumulateRewardLevel.add(count);
    }

    public int getRankScore() {
        return rankScore;
    }

    public int getLastScore() {
        return lastScore;
    }

    public void setLastScore(int lastScore) {
        this.lastScore = lastScore;
    }

    public void setRankScore(int rankScore) {
        this.rankScore = rankScore;
    }

    public int payCount(int gid) {
        return payCount.getOrDefault(gid, 0);
    }

    public void addPayCount(int gid) {
        payCount.compute(gid, (k, v) -> (v == null) ? 1 : v + 1);
    }

    public void refundCount(int gid) {
        if (payCount.containsKey(gid)) {
            payCount.put(gid, payCount.get(gid) - 1);
        }
    }

    public boolean isInLevel() {
        return inLevel;
    }

    public void setInLevel(boolean inLevel) {
        this.inLevel = inLevel;
    }

    public int getLevelId() {
        return levelId;
    }

    public void setLevelId(int levelId) {
        this.levelId = levelId;
    }

    public void setAccumulateRewardLevel(Set<Integer> accumulateRewardLevel) {
        this.accumulateRewardLevel = accumulateRewardLevel;
    }

    public Map<Integer, Integer> getPayCount() {
        return payCount;
    }

    public void setPayCount(Map<Integer, Integer> payCount) {
        this.payCount = payCount;
    }

    public void setBuyItemGoldCount(Map<Integer, Integer> buyItemGoldCount) {
        this.buyItemGoldCount = buyItemGoldCount;
    }

    public List<Integer> getInitItem() {
        return initItem;
    }

    public void setInitItem(List<Integer> initItem) {
        this.initItem = initItem;
    }

    public String getMyKey() {
        return myKey;
    }

    public void setMyKey(String myKey) {
        this.myKey = myKey;
    }

    public boolean isFinish() {
        return finish;
    }

    public void setFinish(boolean finish) {
        this.finish = finish;
    }

    public Map<Integer, Integer> getBuyItemGoldCount() {
        return buyItemGoldCount;
    }

    public boolean canBuyItemGold(int gid, int count) {
        return count > buyItemGoldCount.getOrDefault(gid, 0);
    }

    public int buyItemGold(int gid) {
        int oldCount = buyItemGoldCount.getOrDefault(gid, 0);
        int newCount = oldCount + 1;
        buyItemGoldCount.put(gid, newCount);
        return newCount;
    }

    public void initLevel(int levelId, List<Integer> initItem) {
        this.inLevel = true;
        this.levelId = levelId;
        this.initItem = initItem;
    }

    public void finishLevel() {
        this.battleCount += 1;
        this.inLevel = false;
        this.levelId = 0;
        this.initItem = Lists.newArrayList();
        this.myKey = "";
    }
}
