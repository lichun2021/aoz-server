package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.CatchFishLevelConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.FishConf;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

@CacheAnnotation(prefix = "u_c_fish_a")
public class UserCatchFishAct extends UserActivityBasic {

    private static final long serialVersionUID = 7549829582987944069L;

    public static final String EntryTableName = "user_catch_fish_act";

    // 渔网类型：0普通网，1高级网
    private int fishMapType;
    // 捕鱼积分
    private int score;
    // 积分更新时间
    private long scoreTime;
    // 图鉴
    private Map<Integer, Integer> fishCollectionMap = Maps.newHashMap();
    // 成就
    private Map<Integer, Integer> achieveMap = Maps.newHashMap();
    // 成就领奖
    private Set<Integer> achieveRewardSet = Sets.newHashSet();
    // 捕鱼经验
    private int catchExp;
    // 捕鱼等级
    private int catchLevel;
    // 捕鱼等级领奖状态 0或null:未领奖,1:可领奖,2:已领奖
    private Map<Integer, Integer> catchLevelRewardMap = Maps.newHashMap();
    // 捕鱼记录(计算成就时，捕鱼的成就和偷鱼的是分开算的，所以捕鱼和偷鱼需要分开记录，但是都需要放到图鉴里)
    private Map<Integer, Integer> fishMap = Maps.newHashMap();
    // 捕鱼次数
    private int catchFishCount;
    // 抽到保底时的次数
    private Set<Integer> catchCntTotalSet;
    // 偷鱼的捞网剩余数量
    private int stealMapNum;
    // 偷鱼的记录
    private Map<Integer, Integer> stealFishMap = Maps.newHashMap();
    // 刷新偷鱼榜单每日次数
    private int stealRefresh;
    // 刷新偷鱼榜单次数每日重置时间
    private long stealRefreshTime;
    // 红点提示
    private List<Integer> tipList = Lists.newArrayList();
    // 每日首次登录时间，用于红点
    private long dailyFirstLoginTime;
    // 偷鱼排行榜上的玩家ID,key:userId,val:0:没偷,1:已偷或不能偷
    private Map<Long, Long> stealRankUserMap = Maps.newHashMap();
    // 判断奖励是否领取完毕或者发完，成就\等级奖励，玩家自己领取完毕，则用补发邮件的id在这里做一下标记
    private Set<Integer> rewardMailSet = Sets.newHashSet();
    // 引导记录
    private Map<Integer, Integer> guideMap = Maps.newHashMap();
    private Set<Integer> finishNewTips = Sets.newHashSet();

    @Override
    public String toString() {
        return "UserCatchFishAct{" +
                "userId=" + userId +
                ", fishMapType=" + fishMapType +
                ", score=" + score +
                ", catchExp=" + catchExp +
                ", catchLevel=" + catchLevel +
                ", catchFishCount=" + catchFishCount +
                ", stealMapNum=" + stealMapNum +
                ", stealRefresh=" + stealRefresh +
                ", stealRefreshTime=" + stealRefreshTime +
                ", dailyFirstLoginTime=" + dailyFirstLoginTime +
                '}';
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        fishMapType = rs.getInt("fish_map");
        score = rs.getInt("score");
        scoreTime = rs.getLong("score_time");
        fishCollectionMap = GameUtility.convertListStringToMap(rs.getString("fish_collection"));
        achieveMap = GameUtility.convertListStringToMap(rs.getString("achieve"));
        achieveRewardSet = GameUtility.convertStringToSet(rs.getString("achieve_reward"), Integer.class);
        catchExp = rs.getInt("catch_exp");
        catchLevel = rs.getInt("catch_level");
        catchLevelRewardMap = GameUtility.convertListStringToMap(rs.getString("catch_level_reward"));
        fishMap = GameUtility.convertListStringToMap(rs.getString("fish"));
        catchFishCount = rs.getInt("catch_fish_count");
        catchCntTotalSet = GameUtility.convertStringToSet(rs.getString("catch_cnt_total"), Integer.class);
        stealMapNum= rs.getInt("steal_map");
        stealFishMap= GameUtility.convertListStringToMap(rs.getString("steal_fish"));
        tipList = GameUtility.convertStringToList(rs.getString("tips"), Integer.class);
        stealRefresh = rs.getInt("steal_refresh");
        stealRefreshTime = rs.getLong("steal_refresh_time");
        dailyFirstLoginTime = rs.getLong("daily_first_login");
        stealRankUserMap = GameUtility.convertListStringToLongMap(rs.getString("steal_target"));
        rewardMailSet = GameUtility.convertStringToSet(rs.getString("mail_type"), Integer.class);
        guideMap = GameUtility.convertListStringToMap(rs.getString("guide"));
        finishNewTips = GameUtility.convertStringToSet(rs.getString("finish_new_tips"), Integer.class);
    }
    
    public int getFishMapType() {
        return fishMapType;
    }

    public void setFishMapType(int fishMapType) {
        this.fishMapType = fishMapType;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public long getScoreTime() {
        return scoreTime;
    }

    public void setScoreTime(long scoreTime) {
        this.scoreTime = scoreTime;
    }

    /** 这里的key不是gid */
    public Map<Integer, Integer> getFishCollectionMap() {
        return fishCollectionMap;
    }

    public void setFishCollectionMap(Map<Integer, Integer> fishCollectionMap) {
        this.fishCollectionMap = fishCollectionMap;
    }
    
    public Map<Integer, Integer> calcFishCollectionLog() {
        CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return null;
        }
        Map<Integer, Integer> fishStarCountMap = Maps.newHashMap();
        for (Integer id : fishCollectionMap.keySet()) {
            FishConf fishConf = actConf.getFishConfMap().get(id);
            fishStarCountMap.compute(fishConf.getStar(), (k, v) -> v == null ? 1 : ++v);
        }
        // 0表示所有星级的总数
        fishStarCountMap.put(0, fishCollectionMap.size());
        return fishStarCountMap;
    }

    public Map<Integer, Integer> getAchieveMap() {
        return achieveMap;
    }

    public void setAchieveMap(Map<Integer, Integer> achieveMap) {
        this.achieveMap = achieveMap;
    }

    public Set<Integer> getAchieveRewardSet() {
        return achieveRewardSet;
    }

    public void setAchieveRewardSet(Set<Integer> achieveRewardSet) {
        this.achieveRewardSet = achieveRewardSet;
    }

    public int getCatchExp() {
        return catchExp;
    }

    public void setCatchExp(int catchExp) {
        this.catchExp = catchExp;
    }
    
    public void addCatchExp(int addExp, CatchFishActivityConf actConf) {
        int exp = getCatchExp() + addExp;
        for (Entry<Integer, CatchFishLevelConf> c : actConf.getLevelConfMap().entrySet()) {
            int level = c.getKey();
            if (getCatchLevel() >= level) {
                continue;
            }
            CatchFishLevelConf levelConf = c.getValue();
            // 是否可以升下一级
            if (exp >= levelConf.getExp()) {
                exp = exp - levelConf.getExp();
                setCatchLevel(level);
            }
            CatchFishLevelConf nextLevelConf = actConf.getLevelConfMap().get(getCatchLevel() + 1);
            if (nextLevelConf == null) {
                // 已经是满级，经验条归0
                exp = 0;
                break;
            }
            if (exp < nextLevelConf.getExp()) {
                break;
            }
        }
        setCatchExp(exp);
        // 加完经验等级，处理等级奖励
        for (Entry<Integer, CatchFishLevelConf> c : actConf.getLevelConfMap().entrySet()) {
            int lvl = c.getKey();
//            if (getCatchLevel() > lvl) {
//                // 等级还没到
//                break;
//            }
            if (c.getValue().getRewardList() == null || c.getValue().getRewardList().isEmpty()) {
                continue;
            }
            if (getCatchLevel() < lvl) {
                break;
            }
            Integer userLvl = getCatchLevelRewardMap().get(lvl);
            if (userLvl != null && userLvl == 2) {
                // 已领奖
                continue;
            }
            getCatchLevelRewardMap().put(lvl, 1);
        }
    }

    public int getCatchLevel() {
        return catchLevel;
    }

    public void setCatchLevel(int catchLevel) {
        this.catchLevel = catchLevel;
    }

    public Map<Integer, Integer> getCatchLevelRewardMap() {
        return catchLevelRewardMap;
    }

    public void setCatchLevelRewardMap(Map<Integer, Integer> catchLevelRewardMap) {
        this.catchLevelRewardMap = catchLevelRewardMap;
    }

    public Map<Integer, Integer> getFishMap() {
        return fishMap;
    }

    public void setFishMap(Map<Integer, Integer> fishMap) {
        this.fishMap = fishMap;
    }

    public int getCatchFishCount() {
        return catchFishCount;
    }

    public void setCatchFishCount(int catchFishCount) {
        this.catchFishCount = catchFishCount;
    }

    public Set<Integer> getCatchCntTotalSet() {
        return catchCntTotalSet;
    }

    public void setCatchCntTotalSet(Set<Integer> catchCntTotalSet) {
        this.catchCntTotalSet = catchCntTotalSet;
    }

    public int getStealMapNum() {
        return stealMapNum;
    }

    public void setStealMapNum(int stealMapNum) {
        this.stealMapNum = stealMapNum;
    }

    public Map<Integer, Integer> getStealFishMap() {
        return stealFishMap;
    }

    public void setStealFishMap(Map<Integer, Integer> stealFishMap) {
        this.stealFishMap = stealFishMap;
    }
    
    public boolean resetDailyStealRefresh() {
        long now = Time.nowLong();
        if (Time.isSameDay(now, stealRefreshTime)) {
            return false;
        }
        setStealRefresh(0);
        setStealRefreshTime(now);
        getStealRankUserMap().clear();
        return true;
    }

    public int getStealRefresh() {
        return stealRefresh;
    }

    public void setStealRefresh(int stealRefresh) {
        this.stealRefresh = stealRefresh;
    }

    public long getStealRefreshTime() {
        return stealRefreshTime;
    }

    public void setStealRefreshTime(long stealRefreshTime) {
        this.stealRefreshTime = stealRefreshTime;
    }

    public List<Integer> getTipList() {
        return tipList;
    }

    public void setTipList(List<Integer> tipList) {
        this.tipList = tipList;
    }

    public long getDailyFirstLoginTime() {
        return dailyFirstLoginTime;
    }

    public void setDailyFirstLoginTime(long dailyFirstLoginTime) {
        this.dailyFirstLoginTime = dailyFirstLoginTime;
    }

    // 这里map-val只放0和1
    public Map<Long, Long> getStealRankUserMap() {
        return stealRankUserMap;
    }

    public void setStealRankUserMap(Map<Long, Long> stealRankUserMap) {
        this.stealRankUserMap = stealRankUserMap;
    }

    public Set<Integer> getRewardMailSet() {
        return rewardMailSet;
    }

    public void setRewardMailSet(Set<Integer> rewardMailSet) {
        this.rewardMailSet = rewardMailSet;
    }

    public Map<Integer, Integer> getGuideMap() {
        return guideMap;
    }

    /**
     * 引导后的首次捕鱼或之后每次活动开启首次捕鱼，都需要弹窗提示购买高级渔网
     *
     * @return 0:需要提示,1:不用提示
     */
    public Integer getPanelGuideState() {
        int panelGuide = guideMap.getOrDefault(1, 0);
        if (panelGuide > 0) {
            return panelGuide;
        }
        // 已经捕了一次鱼，第二次捕鱼提示购买高级渔网
        return catchFishCount == 1 ? 0 : 1;
    }

    public void setGuideMap(Map<Integer, Integer> guideMap) {
        this.guideMap = guideMap;
    }

    public Set<Integer> getFinishNewTips() {
        return finishNewTips;
    }

    public void setFinishNewTips(Set<Integer> finishNewTips) {
        this.finishNewTips = finishNewTips;
    }

    /**
     * 设置引导状态
     *
     * @param guide 1:提醒玩家购买高级渔网
     * @param state 0:未完成; 1:已完成
     */
    public void setGuideState(int guide, int state) {
        this.guideMap.put(guide, state);
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "fish_map", "score", "score_time", "fish_collection", "achieve", "achieve_reward", "catch_exp",
                "catch_level", "catch_level_reward", "fish", "catch_fish_count", "catch_cnt_total", "steal_map", "steal_fish", "tips",
                "steal_refresh", "steal_refresh_time", "daily_first_login", "steal_target", "mail_type", "guide", "finish_new_tips"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { fishMapType, score, scoreTime,
                GameUtility.convertIntMapToStr(fishCollectionMap),
                GameUtility.convertIntMapToStr(achieveMap),
                GameUtility.convertListToString(achieveRewardSet),
                catchExp, catchLevel,
                GameUtility.convertIntMapToStr(catchLevelRewardMap),
                GameUtility.convertIntMapToStr(fishMap), catchFishCount, 
                GameUtility.convertListToString(catchCntTotalSet), stealMapNum,
                GameUtility.convertIntMapToStr(stealFishMap),
                GameUtility.convertListToString(tipList),
                stealRefresh, stealRefreshTime, dailyFirstLoginTime,
                GameUtility.convertLongMapToStr(stealRankUserMap),
                GameUtility.convertListToString(rewardMailSet),
                GameUtility.convertIntMapToStr(guideMap),
                GameUtility.convertListToString(finishNewTips)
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

}
