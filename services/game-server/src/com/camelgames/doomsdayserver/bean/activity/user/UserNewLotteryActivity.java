package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.configs.NewLotteryActivityPoolConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@CacheAnnotation(prefix = "user_new_lottery_")
public class UserNewLotteryActivity extends UserActivityBasic {
    private static final long serialVersionUID = 6321705644673539712L;
    public static final String EntryTableName = "user_new_lottery_activity";
    
    private int totalTimes;
    private int luckCount;
    private String boxStatus;
    private boolean unbox;
    private int dailyFreeTimes;
    private long lastFreePlay;
    private String bigRewardLuck;
    private long lastUpdateRankTime;
    private boolean localMailSent;
    private boolean crossMailSent;
    private int bigReward;
    private List<Integer> status = new ArrayList<>();
    private Set<Integer> finishNewTips = Sets.newHashSet();
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        totalTimes = rs.getInt("total_times");
        luckCount = rs.getInt("luck_count");
        boxStatus = rs.getString("box_status");
        unbox = rs.getBoolean("unbox");
        dailyFreeTimes = rs.getInt("daily_free_times");
        lastFreePlay = rs.getLong("last_free_play");
        bigRewardLuck = rs.getString("big_reward_luck");
        lastUpdateRankTime = rs.getLong("last_update_rank_time");
        localMailSent = rs.getBoolean("local_mail_sent");
        crossMailSent = rs.getBoolean("cross_mail_sent");
        bigReward = rs.getInt("big_reward");
        for (String s : boxStatus.split(",")) if (s != null && !s.isEmpty()) status.add(Integer.parseInt(s));
        this.finishNewTips = GameUtility.convertStringToSet(rs.getString("finish_new_tips"), Integer.class);
    }
    
    @Override
    protected String[] getExtraColumns() {
        return new String[] {"total_times", "luck_count", "box_status", "unbox", "daily_free_times", "last_free_play", "big_reward_luck", "last_update_rank_time", "local_mail_sent", "cross_mail_sent", "big_reward", "finish_new_tips"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] {totalTimes, luckCount, boxStatus, unbox, dailyFreeTimes, lastFreePlay, bigRewardLuck, lastUpdateRankTime, localMailSent, crossMailSent, bigReward, GameUtility.convertListToString(finishNewTips) };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public int getTotalTimes() {
        return totalTimes;
    }
    
    public void setTotalTimes(int t) {
        totalTimes = t;
    }
    
    public int getLuckCount() {
        return luckCount;
    }
    
    public void setLuckCount(int c) {
        luckCount = c;
    }
    
    public String getAllBoxStatus() {
        return boxStatus;
    }
    
    public void setAllBoxStatus(String s) {
        boxStatus = s;
    }
    
    public int getBoxStatus(int pos) {
        if (pos >= status.size()) return 0;
        return status.get(pos);
    }
    
    public void setBoxStatus(int pos, int value) {
        if (pos >= status.size()) return;
        status.set(pos, value);
        boxStatus = listToString(status);
    }
    
    public void appendBoxStatus(int value) {
        status.add(value);
        boxStatus = listToString(status);
    }
    
    public List<Integer> getStatusList() {
        return status;
    }
    
    public boolean getUnbox() {
        return unbox;
    }
    
    public void setUnbox(boolean b) {
        unbox = b;
    }
    
    public int getDailyFreeTimes() {
        return dailyFreeTimes;
    }
    
    public void setDailyFreeTimes(int t) {
        dailyFreeTimes = t;
    }
    
    public long getLastFreePlay() {
        return lastFreePlay;
    }
    
    public void setLastFreePlay(long time) {
        lastFreePlay = time;
    }
    
    public void appendBigRewardLuck(int luck) {
        if (bigRewardLuck == null || bigRewardLuck.isEmpty()) {
            bigRewardLuck = String.valueOf(luck);
        }
        else {
            bigRewardLuck += ","+String.valueOf(luck);
        }
    }
    
    public long getLastUpdateRankTime() {
        return lastUpdateRankTime;
    }
    
    public void setLastUpdateRankTime(long t) {
        lastUpdateRankTime = t;
    }
    
    public boolean getLocalMailSent() {
        return localMailSent;
    }
    
    public void setLocalMailSent(boolean b) {
        this.localMailSent = b;
    }
    
    public boolean getCrossMailSent() {
        return crossMailSent;
    }
    
    public void setCrossMailSent(boolean b) {
        this.crossMailSent = b;
    }
    
    private String listToString(List<Integer> list) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < list.size()-1; i++) {
            result.append(list.get(i));
            result.append(",");
        }
        result.append(list.get(list.size()-1));
        return result.toString();
    }

    public String getBigRewardLuck() {
        return bigRewardLuck;
    }

    public void setBigRewardLuck(String bigRewardLuck) {
        this.bigRewardLuck = bigRewardLuck;
    }

    public int getBigReward() {
        return bigReward;
    }

    public void setBigReward(int bigReward) {
        this.bigReward = bigReward;
    }

    public NewLotteryActivityPoolConf getBigReward(NewLotteryActivityPoolConf poolConf, NewLotteryActivityConf conf) {
        NewLotteryActivityPoolConf obj = new NewLotteryActivityPoolConf();
        obj.setGid(poolConf.getGid());
        obj.setIcon(poolConf.getIcon());
        obj.setPlace(poolConf.getPlace());
        obj.setQuality(poolConf.getQuality());
        obj.setRes(poolConf.getRes());
        obj.setWeight(poolConf.getWeight());
        obj.setWeight1(poolConf.getWeight1());
        obj.setReward(conf.getBonusMap().get(this.bigReward).getReward());
        return obj;
    }

    public Set<Integer> getFinishNewTips() {
        return finishNewTips;
    }
}
