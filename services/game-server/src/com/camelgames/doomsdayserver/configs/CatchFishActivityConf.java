package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameEnums.CatchFish;
import com.camelgames.doomsdayserver.GameEnums.CatchFishAch;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.Lottery;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.ActivityRankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishAchieve;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFishLevelReward;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Range;
import com.google.common.collect.RangeMap;
import com.google.common.collect.Sets;
import com.google.common.collect.TreeRangeMap;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * 捕鱼活动的配置
 *
 * @author liming
 * @date 2022-05-27 15:33
 */
public class CatchFishActivityConf extends CommonActivityConf {
    
    
    // 挑战任务奖励补发邮件
    //public static final String mail_title_challenge = "110";
    //public static final String mail_content_challenge = "111";
    // 等级奖励补发邮件
    public static final String mail_title_level = "120";
    public static final String mail_content_level = "121";
    // 奇遇\成就奖励补发邮件
    public static final String mail_title_achieve = "130";
    public static final String mail_content_achieve = "131";
    // 排名奖励邮件
    public static final String mail_title_rank = "200";
    public static final String mail_content_rank = "201";
    // TOP10
    public static final String mail_title_top10 = "210";
    public static final String mail_content_top10 = "211";

    // 文本描述
    private static final String idx_text = "text";
    // 背景图等通用配置
    private static final String idx_base_image = "base_image";
    // 鱼
    private static final String idx_fish_pond = "fish_pond";
    // 鱼池捕鱼权重
    private static final String idx_fish_random = "fish_random";
    // 偷鱼权重
    private static final String idx_steal_random = "steal_random";
    // 钓鱼等级
    private static final String idx_fish_level = "fish_level";
    // 等级奖励
    private static final String idx_fish_levelReward = "fish_levelReward";
    // 成就奖励
    private static final String idx_fish_achievement = "fish_achievement";
    // 排名奖励
    private static final String idx_fish_rankReward = "fish_rankReward";
    // 世界分组
    private static final String idx_fish_group = "fish_group";
    
    // 有两次"累计保底"
    private static final int TOTAL_TIMES = 2;
    // 防止死循环
    private static final int LOOP_MAX_99 = 99;
    private static final int LOOP_MAX = 999;
    // 特殊池子最多抽3种鱼
    private static final int SPECIAL_POOL_FISH_ID_COUNT = 3;
    
    private int cityLvLimit;
    private int fishFoodGid;
    private int expCnt;
    private int rankScoreLimit;
    private int stealScoreLimit;
    // 最多被偷的次数
    private int stealTimes;
    private int foodNum;
    private int catchIdCount;
    private int stealIdCount;
    // 活动开启openStealTime分钟后，可以偷鱼
    private int openStealTime;
    private List<Integer> achIdsOrder;
    private List<Integer> operationScoreList; // 客户端评分用
    private List<Integer> stealRefreshMojoList;
    private Map<Integer, Integer[]> fishStarScoreMap;
    private List<Integer> showFishStarScores;
    private int[] fishRange;
    private Map<Integer, List<FishConf>> fishStarConfMap = Maps.newHashMap();
    private Map<Integer, Integer> fishIdStarMap = Maps.newHashMap();
    private Map<Integer, FishConf> fishConfMap = Maps.newHashMap();
    private Map<Integer, RandomElementFactory<Integer>> randomFishMap;
    private Map<Integer, PoolConf> poolConfMap;
    private PoolStealConf poolStealConf;
    private int groupId = -1;
    private Map<Integer, Integer> serverGroupMap = Maps.newHashMap();
    private Map<Integer, List<Integer>> groupMap = Maps.newHashMap();
    // 配置从1级到N级，中间不可跳级，否则升级会失败
    private Map<Integer, CatchFishLevelConf> levelConfMap = Maps.newTreeMap();
    private Set<Integer> newTipsSet = Sets.newHashSet();
    private boolean showNewTip;
    private Map<Integer, CatchFishAchieveConf> achConfMap = Maps.newTreeMap();
    private Map<Integer, List<CatchFishAchieveConf>> achTypeConfMap = Maps.newHashMap();
    private RangeMap<Integer, ActivityRankRewardConf> rankRewardMap = TreeRangeMap.create();
    private int maxRank;
    // 自动捕鱼的时间间隔(秒)
    private int autoCatchIntervalSec = 2;
    // 自动捕鱼时低于这个评分会提示
    private int autoCatchScore;

    public int getCityLvLimit() {
        return cityLvLimit;
    }

    public int getFishFoodGid() {
        return fishFoodGid;
    }

    public int getExpCnt() {
        return expCnt;
    }

    public int getRankScoreLimit() {
        return rankScoreLimit;
    }

    public int getStealScoreLimit() {
        return stealScoreLimit;
    }

    public int getStealTimes() {
        return stealTimes;
    }

    public int getFoodNum() {
        return foodNum;
    }

    public int getCatchIdCount() {
        return catchIdCount;
    }

    public int getStealIdCount() {
        return stealIdCount;
    }

    public int getOpenStealTime() {
        return base.getBeginTime() + openStealTime * 60;
    }

    public List<Integer> getAchIdsOrder() {
        return achIdsOrder;
    }

    public Integer getAchieveOrder(int achieveId) {
        return achIdsOrder.indexOf(achieveId);
    }

    public List<Integer> getOperationScoreList() {
        return operationScoreList;
    }

    public List<Integer> getStealRefreshMojoList() {
        return stealRefreshMojoList;
    }

    /**
     * 获取当前次数所需的消耗
     *
     * @param userStealRefresh 当前刷新的次数
     * @return
     */
    public Integer getStealRefreshMojo(int userStealRefresh) {
        return stealRefreshMojoList.get(userStealRefresh < stealRefreshMojoList.size() ? userStealRefresh : stealRefreshMojoList.size() - 1);
    }

    public Map<Integer, Integer[]> getFishStarScoreMap() {
        return fishStarScoreMap;
    }

    public List<Integer> showFishStarScore() {
        return showFishStarScores;
    }

    public int[] getFishRange() {
        return fishRange;
    }

    public double randomFishRange() {
        return Double.parseDouble(String.format("%.2f", GameUtility.randomInt(fishRange[0], fishRange[1]) / (fishRange[1] * 1.0D)));
    }
    
    public Map<Integer, List<FishConf>> getFishStarConfMap() {
        return fishStarConfMap;
    }

    public Map<Integer, Integer> getFishIdStarMap() {
        return fishIdStarMap;
    }

    public Integer getFishStar(int id) {
        return fishIdStarMap.getOrDefault(id,0);
    }
    
    public Map<Integer, FishConf> getFishConfMap() {
        return fishConfMap;
    }

    public boolean isValidFishGid(int gid) {
        return this.fishConfMap.values().stream().filter(conf -> { return conf.getGid() == gid; }).findFirst().isPresent();
    }

    public boolean isRareFish(int gid) {
        return this.fishConfMap.values().stream().filter(conf -> { return conf.getGid() == gid && conf.isRareFish() && conf.unlock(); }).findFirst().isPresent();
    }

    public boolean isRareFishById(int id) {
        return this.fishConfMap.values().stream().filter(conf -> { return conf.getId() == id && conf.isRareFish() && conf.unlock(); }).findFirst().isPresent();
    }

    public boolean unlockFish(int id) {
        FishConf fishConf;
        return (fishConf = this.fishConfMap.get(id)) != null ? fishConf.unlock() : false;
    }

    public Map<Integer, PoolConf> getPoolConfMap() {
        return poolConfMap;
    }

    public int catchCntTotalX() {
        return poolConfMap.get(CatchFish.CatchType1.id()).catchCntTotalX;
    }

    public int catchCntTotalY() {
        return poolConfMap.get(CatchFish.CatchType1.id()).catchCntTotalY;
    }
    
    /** 用于保底提示, 展示累计抽X次可获得的gid */
    public int fishX() {
        return fishConfMap.get(poolConfMap.get(CatchFish.CatchType3.id()).getCatchPoolTotalX().get()).gid;
    }
    
    /** 用于保底提示, 展示累计抽Y次可获得的gid */
    public int fishY() {
        return fishConfMap.get(poolConfMap.get(CatchFish.CatchType3.id()).getCatchPoolTotalY().get()).gid;
    }

    /**
     * 捕获3星鱼的保底提示
     * 
     * @param userAct 
     * @return 0:不显示保底提示
     */
    public List<Integer> catch3StarFishTip(UserCatchFishAct userAct) {
        if (userAct == null) {
            return Arrays.asList(0, 0);
        }
        if (userAct.getFishMapType() <= 0) {
            return Arrays.asList(Math.max(catchCntTotalX() - userAct.getCatchFishCount(), 1), fishX());
        }
        if (userAct.getCatchCntTotalSet().size() >= TOTAL_TIMES) {
            // 共两次保底, 都抽到了, 则不用展示保底提示
            return Arrays.asList(0, 0);
        }
        if (userAct.getFishMapType() > 0 &&  !userAct.getCatchCntTotalSet().contains(catchCntTotalX()) && userAct.getCatchFishCount() > catchCntTotalX()) {
            return Arrays.asList(1, fishX());
        }
        if (userAct.getFishMapType() > 0 && !userAct.getCatchCntTotalSet().contains(catchCntTotalY()) && userAct.getCatchFishCount() > catchCntTotalY()) {
            return Arrays.asList(1, fishY());
        }
        if (userAct.getCatchFishCount() <= catchCntTotalX() && !userAct.getCatchCntTotalSet().contains(catchCntTotalX())) {
            return Arrays.asList(catchCntTotalX() - userAct.getCatchFishCount(), fishX());
        }
        if (userAct.getCatchFishCount() <= catchCntTotalY() && !userAct.getCatchCntTotalSet().contains(catchCntTotalY())) {
            return Arrays.asList(catchCntTotalY() - userAct.getCatchFishCount(), fishY());
        }
        return Arrays.asList(0, 0);
    }

    public PoolStealConf getPoolStealConf() {
        return poolStealConf;
    }
    
    public Map<Integer, Integer> catchFish(int type, int distance, UserCatchFishAct userAct, Set<Integer> catchCntTotalSet, Map<Integer, TreeSet<Integer>> logs) {
        PoolConf poolConf = selectPool(userAct.getFishMapType(), type);
        return catchFish(poolConf, type, userAct.getCatchFishCount(), distance, getCatchIdCount(), catchCntTotalSet, logs);
    }

    /**
     * 测试鱼池概率
     *
     * @param count GameEnums#Lottery 1单抽\10十连抽
     * @param mapType 渔网类型(0普通渔网，1高级渔网)
     * @param distance 渔网中心距鱼群中心的距离
     * @param userCatchFishCount 玩家已经捕鱼的次数
     * @param catchCntTotalSet 玩家已经抽到的保底
     * @param logs 捕鱼日志
     * @return
     */
    public Map<Integer, Integer> catchFishTest(int count, int mapType, int distance, int userCatchFishCount, Set<Integer> catchCntTotalSet, Map<Integer, TreeSet<Integer>> logs) {
        PoolConf poolConf = selectPool(mapType, count);
        return catchFish(poolConf, count, userCatchFishCount, distance, getCatchIdCount(), catchCntTotalSet, logs);
    }
    
    /**
     * 选择鱼池
     * 
     * @param fishMapType 渔网类型(0普通渔网，1高级渔网)
     * @param type 1单抽\10十连抽
     * @return 本次捕鱼的鱼池
     */
    public PoolConf selectPool(int fishMapType, int type) {
        boolean isSuperMap = fishMapType != 0;
        PoolConf poolConf = null;
        if (type == Lottery.NUM_1.id()) {
            poolConf = isSuperMap ? poolConfMap.get(CatchFish.CatchType3.id()) : poolConfMap.get(CatchFish.CatchType1.id());
        } else if (type == Lottery.NUM_10.id()) {
            poolConf = isSuperMap ? poolConfMap.get(CatchFish.CatchType4.id()) : poolConfMap.get(CatchFish.CatchType2.id());
        }
        //Assertion.notNull(poolConf, RPCErrorType.ErrorDataError, "user %d PoolConf is null.", fishMapType.getUserId());
        return poolConf;
    }
    
    /**
     * 根据距离算出鱼总数，然后根据总数随机鱼
     * 
     * @param poolConf 目标鱼池的配置
     * @param catchFishCount 玩家已捕鱼的次数
     * @param distance 0:渔网中心和鱼群中心重合，本次捕获的鱼的数量为最大值
     * @param catchIdCountConf 该配置用于限制捕鱼的种类
     * @param catchCntTotalSet treeSet，输入：已抽到的保底，返回：新抽到的保底。
     * @return 本次捕鱼结果
     */
    public Map<Integer, Integer> catchFish(PoolConf poolConf, int type, int catchFishCount, int distance, int catchIdCountConf, Set<Integer> catchCntTotalSet, Map<Integer, TreeSet<Integer>> logs) {
        List<Integer> distanceList = poolConf.getDistanceList();
        List<Integer> fishNumList = poolConf.getFishNumList();
        List<Integer> star2fishNumList = poolConf.getStar2fishNumList();
        int max = 0; // 远
        int min = 0; // 近
        // distance==100时下面的循环取不到max和min
        // distanceList 必须从0开始
        for (int i = 0; i < distanceList.size(); i++) {
            if (distanceList.get(i) > distance) {
                max = i;
                min = i - 1;
                break;
            }
            if (distanceList.get(i) == distance && distanceList.get(distanceList.size() - 1) == distance) {
                max = i;
                min = i - 1;
                break;
            }
        }
        int maxD = distanceList.get(max);
        int minD = distanceList.get(min);
        int maxN = fishNumList.get(max);
        int minN = fishNumList.get(min);
        int maxS2 = star2fishNumList.get(max);
        int minS2 = star2fishNumList.get(min);
        int fishCount = (int) (((maxD - distance) * 1.0D) / ((maxD - minD) * 1.0D) * (minN - maxN)) + maxN;
        int s2fishPer = (int) (((maxD - distance) * 1.0D) / ((maxD - minD) * 1.0D) * (minS2 - maxS2)) + maxS2;
        int needS2Count = fishCount * s2fishPer / 100;
        Map<Integer, Integer> fish = randomFish(poolConf, type, catchFishCount, fishCount, needS2Count, s2fishPer, catchIdCountConf, catchCntTotalSet, logs);
        // 统计每个星级捕了几种鱼
        Map<Integer, List<Integer>> starTypeMap = Maps.newHashMap();
        for (Entry<Integer, Integer> ent : fish.entrySet()) {
            starTypeMap.computeIfAbsent(getFishStar(ent.getKey()), v -> Lists.newArrayList()).add(ent.getKey());
        }
        LoggerService.debug("TEST FISH--- t {} distance= {} fishCount {} s2fishPer {} needS2Count {} star1={}, star2={}, star3={} size={}, star={},  fish={}",
                poolConf.getType(), distance, fishCount, s2fishPer, needS2Count, starCount(fish, 1), starCount(fish, 2), starCount(fish, 3), fish.size(), starTypeMap, fish);
        return fish;
    }

    /**
     * 根据总数随机摸鱼
     * 
     * @param poolConf 目标鱼池的配置
     * @param type 1:抽一次，10:抽十次
     * @param catchFishCount 玩家已捕鱼的次数
     * @param fishCount 本次捕到的总条数
     * @param catchIdCountConf 该配置用于限制捕鱼的种类
     * @param catchCntTotalSet treeSet，输入：已抽到的保底，返回：新抽到的保底。
     * @return 本次捕鱼结果
     */
    private Map<Integer, Integer> randomFish(PoolConf poolConf, int type, int catchFishCount, int fishCount, int needS2Count, int s2fishPer, int catchIdCountConf, Set<Integer> catchCntTotalSet, Map<Integer, TreeSet<Integer>> logs) {
        Map<Integer, Integer> fishIdCountMap = Maps.newHashMap();
        // 控制2星和3星鱼的产出
        Set<Integer> s2s3Total = Sets.newHashSet();
        // 先抽特殊池子的
        int times = catchFishCount + type;
        // 第X次\第Y次 X < Y
        if (poolConf.getType() == 3 || poolConf.getType() == 4) {
            if (times >= poolConf.getCatchCntTotalX() && !catchCntTotalSet.contains(poolConf.getCatchCntTotalX())) {
                int id = poolConf.getCatchPoolTotalX().get();
                Integer cnt = fishIdCountMap.get(id);
                fishIdCountMap.put(id, cnt == null ? 1 : cnt + 1);
                catchCntTotalSet.add(poolConf.getCatchCntTotalX());
                logs.computeIfAbsent(4, v -> Sets.newTreeSet()).add(id);
                Integer star = getFishStar(id);
                if (star > 1) {
                    s2s3Total.add(id);
                }
                if (star == 3) {
                    needS2Count--;
                }
            }
            if (times >= poolConf.getCatchCntTotalY() && !catchCntTotalSet.contains(poolConf.getCatchCntTotalY())) {
                int id = poolConf.getCatchPoolTotalY().get();
                Integer cnt = fishIdCountMap.get(id);
                fishIdCountMap.put(id, cnt == null ? 1 : cnt + 1);
                catchCntTotalSet.add(poolConf.getCatchCntTotalY());
                logs.computeIfAbsent(5, v -> Sets.newTreeSet()).add(id);
                Integer star = getFishStar(id);
                if (star > 1) {
                    s2s3Total.add(id);
                }
                if (star == 3) {
                    needS2Count--;;
                }
            }
        }
        times = 0;
        // 每N次
        for (int n = 1; n <= type; n++) {
            times = n + catchFishCount;
            if (times % poolConf.getCatchCntEveryN() == 0) {
                for (int loop = 0; loop < LOOP_MAX_99; loop++) {
                    int id = poolConf.getCatchPoolEveryN().get();
                    if (fishIdCountMap.containsKey(id) || fishIdCountMap.size() < SPECIAL_POOL_FISH_ID_COUNT) {
                        Integer cnt = fishIdCountMap.get(id);
                        fishIdCountMap.put(id, cnt == null ? 1 : cnt + 1);
                        logs.computeIfAbsent(3, v -> Sets.newTreeSet()).add(id);
                        Integer star = getFishStar(id);
                        if (star > 1) {
                            s2s3Total.add(id);
                        }
                        if (star == 3) {
                            needS2Count--;;
                        }
                        break;
                    }
                }
            }
        }
        int specialFishCnt = (int) fishIdCountMap.values().stream().collect(Collectors.summarizingInt(Integer::intValue)).getSum();
        fishCount -= specialFishCnt;
        // 在"第1~M次鱼池"中捕鱼的条数
        int catchN = 0;
        // 在"第1~M次鱼池"中捕鱼的次数
        int catchNPoolCount = poolConf.getCatchCntN().get(1) - catchFishCount;
        if (catchNPoolCount > 0) {
            if (type == Lottery.NUM_1.id()) {
                catchN = fishCount;
                fishCount = 0;
            } else {
                int num = fishCount + (type - fishCount % type);
                int per = num / type;
                int c = type;
                if (catchNPoolCount < type) {
                    // 如果在"1~M"中可捕次数小于10次
                    c = catchNPoolCount;
                    catchN = c * per;
                    fishCount -= catchN;
                } else {
                    catchN = fishCount;
                    fishCount = 0;
                }
            }
        }
        Map<Integer, Integer> rand1EleCountMap = Maps.newHashMap();
        Map<Integer, RandomElementFactory<Integer>> rand1  = Maps.newHashMap();
        if (catchN > 0) {
            // Map<Integer, Integer> starType = Maps.newHashMap();
            Map<Integer, List<Integer>> starType = Maps.newHashMap();
            starType.put(1, Lists.newArrayList());
            starType.put(2, Lists.newArrayList());
            starType.put(3, Lists.newArrayList());
            for (Integer id : fishIdCountMap.keySet()) {
                starType.get(getFishStar(id)).add(id);
            }
            int s1IdCount0 = 0;
            if (s2fishPer != 100) {
                s1IdCount0 = catchIdCountConf - catchIdCountConf * s2fishPer / 100;
            }
            int s1IdCount = s1IdCount0 - starType.get(1).size();
            int s2IdCount = catchIdCountConf - starType.get(3).size() - s1IdCount0 - starType.get(2).size();
            if (s1IdCount == 0) {
                rand1.put(2, poolConf.getCatchPoolN(2));
                rand1EleCountMap.put(1, 0);
                rand1EleCountMap.put(2, poolConf.getCatchDefaultTypeCntMap().get(2).size());
            } else if (s2IdCount == 0) {
                rand1.put(1, poolConf.getCatchPoolN(1));
                rand1EleCountMap.put(1, poolConf.getCatchDefaultTypeCntMap().get(1).size());
                rand1EleCountMap.put(2, 0);
            } else {
                Set<Integer> s1Id = Sets.newHashSet();
                for (int i = 0; i < LOOP_MAX; i++) {
                    s1Id.add(poolConf.getCatchPoolN(1).get());
                    if (s1Id.size() >= s1IdCount) {
                        break;
                    }
                }
                rand1EleCountMap.put(1, s1Id.size());
                RandomElementFactory<Integer> randS1 = new RandomElementFactory<>();
                for (Integer id : s1Id) {
                    randS1.add(id, poolConf.getCatchPoolNMap().get(id));
                }
                rand1.put(1, randS1);
                Set<Integer> s2Id = Sets.newHashSet();
                for (int i = 0; i < LOOP_MAX; i++) {
                    s2Id.add(poolConf.getCatchPoolN(2).get());
                    if (s2Id.size() >= s2IdCount) {
                        break;
                    }
                }
                rand1EleCountMap.put(2, s2Id.size());
                RandomElementFactory<Integer> randS2 = new RandomElementFactory<>();
                for (Integer id : s2Id) {
                    randS2.add(id, poolConf.getCatchPoolNMap().get(id));
                }
                rand1.put(2, randS2);
            }
        }
        LoggerService.debug("TEST FISH--- t {} rand1EleCountMap = {} , rand1={}", poolConf.getType(), rand1EleCountMap.toString(), rand1.toString());
        int loop = 0;
        for (int i = 0; i < catchN;) {
            if (loop++ >= LOOP_MAX + catchN) {
                break;
            }
            Integer id = 0;
            if (starCount(fishIdCountMap, 2) >= needS2Count) {
                id = rand1.get(1).get();
            } else {
                id = rand1.get(2).get();
            }
            if (isRareFishById(id)) {
                Integer star = getFishStar(id);
                if (rand1EleCountMap.getOrDefault(star, 0) > 1) {
                    List<Integer> rareFishList = fishIdCountMap.keySet().stream().filter(this::isRareFishById).collect(Collectors.toList());
                    if (!rareFishList.isEmpty()) {
                        continue;
                    }
                }
                // else {
                //     // 当前的随机池里只有不到1个元素，不能再随机出新元素，只能继续往下走
                // }
            }
            if (fishIdCountMap.size() >= catchIdCountConf && !fishIdCountMap.containsKey(id)) {
                continue;
            }
            i++;
            fishIdCountMap.compute(id, (k, cnt) -> { return cnt == null ? 1 : ++cnt;});
            logs.computeIfAbsent(2, v -> Sets.newTreeSet()).add(id);
            Integer star = getFishStar(id);
            if (star > 1) {
                s2s3Total.add(id);
            }
            if (star == 3) {
                needS2Count--;
            }
        }

        Map<Integer, Integer> rand2EleCountMap = Maps.newHashMap();
        Map<Integer, RandomElementFactory<Integer>> rand2 = Maps.newHashMap();
        if (fishCount > 0) {
            // Map<Integer, Integer> starType = Maps.newHashMap();
            Map<Integer, List<Integer>> starType = Maps.newHashMap();
            starType.put(1, Lists.newArrayList());
            starType.put(2, Lists.newArrayList());
            starType.put(3, Lists.newArrayList());
            for (Integer id : fishIdCountMap.keySet()) {
                starType.get(getFishStar(id)).add(id);
            }
            int s1IdCount0 = 0;
            if (s2fishPer != 100) {
                s1IdCount0 = catchIdCountConf - catchIdCountConf * s2fishPer / 100;
            }
            int s1IdCount = s1IdCount0 - starType.get(1).size();
            int s2IdCount = catchIdCountConf - starType.get(3).size() - s1IdCount0 - starType.get(2).size();

            if (s1IdCount == 0) {
                RandomElementFactory<Integer> randS1 = new RandomElementFactory<>();
                for (Integer id : starType.get(1)) {
                    randS1.add(id, poolConf.getCatchDefaultMap().get(id));
                }
                rand2.put(1, randS1);
                rand2.put(2, poolConf.getCatchDefault(2));
                rand2EleCountMap.put(1, starType.get(1).size());
                rand2EleCountMap.put(2, poolConf.getCatchPoolNTypeCntMap().get(1).size());
            } else if (s2IdCount == 0) {
                rand2.put(1, poolConf.getCatchDefault(1));
                RandomElementFactory<Integer> randS2 = new RandomElementFactory<>();
                for (Integer id : starType.get(2)) {
                    randS2.add(id, poolConf.getCatchDefaultMap().get(id));
                }
                rand2.put(2, randS2);
                rand2EleCountMap.put(1, poolConf.getCatchPoolNTypeCntMap().get(2).size());
                rand2EleCountMap.put(2, starType.get(2).size());
            } else {
                Set<Integer> s1Id = Sets.newHashSet();
                for (int i = 0; i < LOOP_MAX; i++) {
                    s1Id.add(poolConf.getCatchDefault(1).get());
                    if (s1Id.size() >= s1IdCount) {
                        break;
                    }
                }
                RandomElementFactory<Integer> randS1 = new RandomElementFactory<>();
                for (Integer id : s1Id) {
                    randS1.add(id, poolConf.getCatchDefaultMap().get(id));
                }
                rand2.put(1, randS1);
                rand2EleCountMap.put(1, s1Id.size());
                Set<Integer> s2Id = Sets.newHashSet();
                for (int i = 0; i < LOOP_MAX; i++) {
                    s2Id.add(poolConf.getCatchDefault(2).get());
                    if (s2Id.size() >= s2IdCount) {
                        break;
                    }
                }
                RandomElementFactory<Integer> randS2 = new RandomElementFactory<>();
                for (Integer id : s2Id) {
                    randS2.add(id, poolConf.getCatchDefaultMap().get(id));
                }
                rand2.put(2, randS2);
                rand2EleCountMap.put(2, s2Id.size());
            }
        }
        LoggerService.debug("TEST FISH--- t {} rand2EleCountMap = {} , rand2={}", poolConf.getType(), rand2EleCountMap , rand2.toString());
        loop = 0;
        for (int i = 0; i < fishCount;) {
            if (loop++ >= LOOP_MAX + fishCount) {
                break;
            }
            Integer id = 0;
            if (starCount(fishIdCountMap, 2) >= needS2Count) {
                id = rand2.get(1).get();
            } else {
                id = rand2.get(2).get();
            }
            if (isRareFishById(id)) {
                Integer star = getFishStar(id);
                if (rand2EleCountMap.getOrDefault(star, 0) > 1) {
                    List<Integer> rareFishList = fishIdCountMap.keySet().stream().filter(this::isRareFishById).collect(Collectors.toList());
                    if (!rareFishList.isEmpty()) {
                        continue;
                    }
                }
                // else {
                //     // 当前的随机池里只有不到1个元素，不能再随机出新元素，只能继续往下走
                // }
            }
            if (fishIdCountMap.size() >= catchIdCountConf && !fishIdCountMap.containsKey(id)) {
                continue;
            }
            i++;
            fishIdCountMap.compute(id, (k, cnt) -> { return cnt == null ? 1 : ++cnt;});
            logs.computeIfAbsent(1, v -> Sets.newTreeSet()).add(id);
            Integer star = getFishStar(id);
            if (star > 1) {
                s2s3Total.add(id);
            }
            if (star == 3) {
                needS2Count--;
            }
        }
        
        return fishIdCountMap;
    }

    private int starCount(Map<Integer, Integer> fishIdCountMap, int star) {
        int count = 0;
        for (Entry<Integer, Integer> fi : fishIdCountMap.entrySet()) {
            if (getFishStar(fi.getKey()) == star) {
                count += fi.getValue();
            }
        }
        return count;
    }

    private boolean checkFishId(Map<Integer, Integer> fishIdCountMap, int id) {
        return false;
    }

    public int getGroupId() {
        return groupId;
    }

    public Map<Integer, Integer> getServerGroupMap() {
        return serverGroupMap;
    }

    public Map<Integer, List<Integer>> getGroupMap() {
        return groupMap;
    }

    public Map<Integer, CatchFishLevelConf> getLevelConfMap() {
        return levelConfMap;
    }
    
    /**
     * 升级到下一级需要的经验
     * 
     * @param level 当前等级
     * @return 升级到下一级需要的经验
     */
    public int showMaxExp(int level) {
        CatchFishLevelConf levelConf = levelConfMap.get(level + 1);
        if (levelConf == null) {
            return 0;
        }
        return levelConf.getExp();
    }

    public Map<Integer, CatchFishAchieveConf> getAchConfMap() {
        return achConfMap;
    }

    public Map<Integer, List<CatchFishAchieveConf>> getAchTypeConfMap() {
        return achTypeConfMap;
    }
    
    public List<CatchFishAchieveConf> getAchTypeConfList(CatchFishAch type) {
        return achTypeConfMap.get(type.id());
    }

    public Collection<ActivityRankRewardConf> getRankRewardConfList() {
        return rankRewardMap.asMapOfRanges().values();
    }

    public RangeMap<Integer, ActivityRankRewardConf> getRankRewardMap() {
        return rankRewardMap;
    }

    public ActivityRankRewardConf getRankReward(int rank) {
        return rankRewardMap.get(rank);
    }

    public int getMaxRank() {
        return maxRank;
    }

    public int getAutoCatchIntervalSec() {
        return autoCatchIntervalSec;
    }

    public int getAutoCatchScore() {
        return autoCatchScore;
    }

    public Set<Integer> getNewTipsSet() {
        return newTipsSet;
    }

    public boolean isShowNewTip() {
        return showNewTip;
    }

    /**
     * 本次捕鱼的积分
     * 
     * @param fishIdMap 本次捕鱼的记录 key:fish-id, val:fish-count
     * @return
     */
    public int calcCatchFishScore(Map<Integer, Integer> fishIdMap) {
        int score = 0;
        for (Entry<Integer, Integer> fish : fishIdMap.entrySet()) {
            int id = fish.getKey();
            int num = fish.getValue();
            FishConf fishConf = getFishConfMap().get(id);
            if (fishConf == null) {
                continue;
            }
            Integer[] scores = getFishStarScoreMap().get(fishConf.getStar());
            Integer add;
            if (fishConf.isRareFish()) {
                add = scores[1];
            } else {
                add = scores[0];
            }
            if (add == null) {
                continue;
            }
            score += (add * num);
        }
        return score;
    }

    @Override
    public void init() {
        parseConf();
        parseFishConf();
        parsePoolConf();
        parseStealConf();
        parseCatchLevelConf();
        parseAchieveConf();
        parseRankConf();
        parseGroupConf();
    }

    private void parseConf() {
        elements(idx_text).forEach(e -> {
            
        });
        elements(idx_base_image).forEach(e -> {
            Row row = new Row(e);
            this.cityLvLimit = row.getCellByName("cityLevel").getInt();
            this.fishFoodGid = row.getCellByName("expGid").getInt();
            this.expCnt = row.getCellByName("expCnt").getInt();
            this.rankScoreLimit = row.getCellByName("RankMinScore").getInt();
            this.stealScoreLimit = row.getCellByName("StealMinScore").getInt();
            this.stealTimes = row.getCellByName("stealTimes").getInt(20);
            this.operationScoreList = GameUtility.convertStringToList(row.getCellByName("operationScore").getString(), Integer.class);
            this.stealRefreshMojoList = GameUtility.convertStringToList(row.getCellByName("stealRefreshMojo").getString(), Integer.class);
            Map<Integer, Integer[]> fishStarScoreMap = Maps.newTreeMap();
            String[] fishStarScore = row.getCellByName("fishStarScore").getString().split(";");
            Integer[] commonFishScore = new Integer[3];
            Integer[] rareFishScore = new Integer[3];
            for (int i = 0; i < fishStarScore.length; i++) {
                String[] el = fishStarScore[i].split(",");
                Integer commonScore = Integer.valueOf(el[1]);
                Integer rareScore = commonScore + 50;
                if (el.length > 2) {
                    rareScore = Integer.valueOf(el[2]);
                }
                fishStarScoreMap.put(Integer.valueOf(el[0]), new Integer[] {commonScore, rareScore});
                commonFishScore[i] = commonScore;
                rareFishScore[i] = rareScore;
            }
            this.fishStarScoreMap = fishStarScoreMap;
            this.showFishStarScores = Lists.newArrayList((Integer[]) ArrayUtils.addAll(commonFishScore, rareFishScore));
            String range = row.getCellByName("fishRange").getString();
            String[] rangeArr = range.split(",");
            this.fishRange = new int[] {Integer.parseInt(rangeArr[0]), Integer.parseInt(rangeArr[1])};
            this.foodNum = row.getCellByName("foodNum").getInt();
            this.catchIdCount = row.getCellByName("catchIdCount").getInt();
            this.stealIdCount = row.getCellByName("stealIdCount").getInt();
            this.openStealTime = row.getCellByName("openStealTime").getInt();
            this.achIdsOrder = GameUtility.convertStringToList(row.getCellByName("order").getString(), Integer.class);
            this.autoCatchIntervalSec = row.getCellByName("autoCatchIntervalSec").getInt();
            this.autoCatchScore = row.getCellByName("autoCatchScore").getInt();
            this.showNewTip = row.getInt("new", 0) == 1;
        });
    }

    private void parseFishConf() {
        Map<Integer, List<FishConf>> fishStarConfMap = Maps.newHashMap();
        Map<Integer, Integer> fishIdStarMap = Maps.newHashMap();
        Map<Integer, FishConf> fishConfMap = Maps.newHashMap();
        elements(idx_fish_pond).forEach(e -> {
            Row row = new Row(e);
            FishConf fishConf = new FishConf(row);
            List<FishConf> fishConfList = fishStarConfMap.computeIfAbsent(fishConf.getStar(), k -> Lists.newArrayList());
            fishConfList.add(fishConf);
            fishIdStarMap.put(fishConf.getId(), fishConf.getStar());
            fishConfMap.put(fishConf.getId(), fishConf);
        });
        this.fishStarConfMap = fishStarConfMap;
        this.fishIdStarMap = fishIdStarMap;
        this.fishConfMap = fishConfMap;
    }

    private void parsePoolConf() {
        Map<Integer, PoolConf> poolConfMap = Maps.newHashMap();
        elements(idx_fish_random).forEach(e -> {
            PoolConf poolConf = new PoolConf(new Row(e));
            // 默认的鱼池分类随机
            Map<Integer, RandomElementFactory<Integer>> randomFishMap = Maps.newHashMap();
            Map<Integer, Set<Integer>> catchDefaultTypeCntMap = Maps.newHashMap();
            for (Entry<Integer, Integer> pool : poolConf.getCatchDefaultMap().entrySet()) {
                FishConf fishConf = getFishConfMap().get(pool.getKey());
                RandomElementFactory<Integer> fac = randomFishMap.get(fishConf.getStar());
                if (fac == null) {
                    fac = new RandomElementFactory<>();
                    randomFishMap.put(fishConf.getStar(), fac);
                }
                fac.add(pool.getKey(), pool.getValue());
                catchDefaultTypeCntMap.computeIfAbsent(fishConf.getStar(), v -> Sets.newTreeSet()).add(pool.getKey());
            }
            poolConf.setCatchDefaultByType(randomFishMap);
            poolConf.setCatchDefaultTypeCntMap(catchDefaultTypeCntMap);
            // 每N次的鱼池分类随机
            Map<Integer, Set<Integer>> catchPoolNTypeCntMap = Maps.newHashMap();
            Map<Integer, RandomElementFactory<Integer>> catchPoolNByType = Maps.newHashMap();
            for (Entry<Integer, Integer> pool : poolConf.getCatchPoolNMap().entrySet()) {
                FishConf fishConf = getFishConfMap().get(pool.getKey());
                RandomElementFactory<Integer> fac = catchPoolNByType.get(fishConf.getStar());
                if (fac == null) {
                    fac = new RandomElementFactory<>();
                    catchPoolNByType.put(fishConf.getStar(), fac);
                }
                fac.add(pool.getKey(), pool.getValue());
                catchPoolNTypeCntMap.computeIfAbsent(fishConf.getStar(), v -> Sets.newTreeSet()).add(pool.getKey());
            }
            poolConf.setCatchPoolNByType(catchPoolNByType);
            poolConf.setCatchPoolNTypeCntMap(catchPoolNTypeCntMap);
            poolConfMap.put(poolConf.getType(), poolConf);
        });
        this.poolConfMap = poolConfMap;
    }

    private void parseStealConf() {
        elements(idx_steal_random).forEach(e -> {
            this.poolStealConf = new PoolStealConf(new Row(e));
        });
    }

    private void parseCatchLevelConf() {
        Map<Integer, CatchFishLevelConf> levelConfMap = Maps.newTreeMap();
        elements(idx_fish_level).forEach(e -> {
            CatchFishLevelConf conf = new CatchFishLevelConf(new Row(e));
            levelConfMap.put(conf.getLevel(), conf);
        });
        elements(idx_fish_levelReward).forEach(e -> {
            Row row = new Row(e);
            Integer lv = row.getCellByName("lv").getInt();
            CatchFishLevelConf conf = levelConfMap.get(lv);
            if (conf == null) {
                return;
            }
            String reward = row.getCellByName("reward").getString();
            if (StringUtils.isBlank(reward)) {
                return;
            }
            List<Reward> rewardList = ConfUtil.parseRewardStr(reward);
            conf.setRewardList(rewardList);

            boolean isNew = row.getInt("new", 0) == 1;
            if (isNew) {
                conf.setNew(true);
                newTipsSet.add(conf.getLevel());
            } else {
                conf.setNew(false);
            }
        });
        this.levelConfMap = levelConfMap;
    }

    private void parseAchieveConf() {
        Map<Integer, CatchFishAchieveConf> confMap = Maps.newTreeMap();
        Map<Integer, List<CatchFishAchieveConf>> confTypeMap = Maps.newHashMap();
        elements(idx_fish_achievement).forEach(e -> {
            CatchFishAchieveConf conf = new CatchFishAchieveConf(new Row(e));
            confMap.put(conf.getId(), conf);
            List<CatchFishAchieveConf> typeConfList = confTypeMap.computeIfAbsent(conf.getType(), k -> Lists.newArrayList());
            typeConfList.add(conf);
        });
        this.achConfMap = confMap;
        this.achTypeConfMap = confTypeMap;
    }

    private void parseRankConf() {
        RangeMap<Integer, ActivityRankRewardConf> rankRewardMap = TreeRangeMap.create();
        elements(idx_fish_rankReward).forEach(e -> {
            Row row = new Row(e);
            Integer min = row.getCellByName("min").getInt();
            Integer max = row.getCellByName("max").getInt();
            this.maxRank = Math.max(max, this.maxRank);
            List<Reward> reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            rankRewardMap.put(Range.closed(min, max), new ActivityRankRewardConf(min, max, reward));
        });
        this.rankRewardMap = rankRewardMap;
    }

    private void parseGroupConf() {
        elements(idx_fish_group).forEach(e -> {
            Row row = new Row(e);
            int groupId = row.getCellByName("groupId").getInt();
            List<Integer> servList = Lists.newArrayList();
            for (String s : row.getCellByName("servers").getString().split(",")) {
                int serverId = Integer.parseInt(s);
                serverGroupMap.put(serverId, groupId);
                if (serverId == ConstantConfig.server_id) {
                    this.groupId = groupId;
                }
                servList.add(serverId);
            }
            groupMap.put(groupId, servList);
        });
        if (this.groupId == -1) {
            this.groupId = Collections.max(groupMap.keySet());
        }
    }

    public boolean isViewValid(long id) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(id);
        return user.getCityLevel() + 1 >= cityLvLimit;
    }

    public static class FishConf {
        // 序号
        private int id;
        // 鱼的gid
        private int gid;
        // 鱼的星级
        private int star;
        // 0普通 1高级
        private int type;
        private int unlock;

        @Override
        public String toString() {
            return "FishConf{" +
                    "id=" + id +
                    ", gid=" + gid +
                    ", star=" + star +
                    ", type=" + type +
                    ", unlock=" + unlock +
                    '}';
        }

        public FishConf(Row row) {
            this.id = row.getCellByName("confId").getInt();
            this.gid = row.getCellByName("gid").getInt();
            this.star = row.getCellByName("star").getInt();
            this.type = row.getCellByName("type").getInt();
            this.unlock = row.getCellByName("unlock").getInt();
        }

        public int getId() {
            return id;
        }

        public int getGid() {
            return gid;
        }

        public int getStar() {
            return star;
        }

        public int getType() {
            return type;
        }

        public boolean isRareFish() {
            return type == 1;
        }

        public int getUnlock() {
            return unlock;
        }

        public boolean unlock() {
            return unlock == 1;
        }

        public ViewFishInfo toView() {
            ViewFishInfo view = new ViewFishInfo();
            view.id = this.id;
            view.gid = this.gid;
            view.star = this.star;
            view.type = this.type;
            view.unlock = this.unlock;
            return view;
        }
    }

    public static class PoolConf {
        private int type;
        // 玩家抛网的距离落在此区间并计算捕鱼数量
        private List<Integer> distanceList;
        private List<Integer> fishNumList;
        private List<Integer> star2fishNumList;
        // 默认鱼池里鱼的权重
        private Map<Integer, Integer> catchDefaultMap = Maps.newHashMap();
        private RandomElementFactory<Integer> catchDefault = new RandomElementFactory<>();
        private Map<Integer, RandomElementFactory<Integer>> catchDefaultByType = Maps.newHashMap();
        private Map<Integer, Set<Integer>> catchDefaultTypeCntMap = Maps.newHashMap();
        // 第1次~第n次捕鱼
        private List<Integer> catchCntN;
        private Map<Integer, Integer> catchPoolNMap = Maps.newHashMap();
        private RandomElementFactory<Integer> catchPoolN = new RandomElementFactory<>();
        private Map<Integer, RandomElementFactory<Integer>> catchPoolNByType = Maps.newHashMap();
        private Map<Integer, Set<Integer>> catchPoolNTypeCntMap = Maps.newHashMap();
        // 每N次捕鱼
        private int catchCntEveryN;
        private RandomElementFactory<Integer> catchPoolEveryN = new RandomElementFactory<>();
        // 累计第X次捕鱼
        private int catchCntTotalX;
        private RandomElementFactory<Integer> catchPoolTotalX = new RandomElementFactory<>();
        // 累计第Y次捕鱼池子
        private int catchCntTotalY;
        private RandomElementFactory<Integer> catchPoolTotalY = new RandomElementFactory<>();

        public PoolConf(Row row) {
            this.type = row.getCellByName("type").getInt();
            Map<Integer, Integer[]> catchRangeMap = Maps.newTreeMap();
            for (String arr : row.getCellByName("catchRange").getString().split(";")) {
                String[] el = arr.split(",");
                catchRangeMap.put(Integer.parseInt(el[0]), new Integer[] {Integer.parseInt(el[1]), el.length > 2 ? Integer.parseInt(el[2]) : 0});
            }
            this.distanceList = Lists.newArrayList(catchRangeMap.keySet());
            List<Integer> fn = Lists.newArrayList();
            List<Integer> s2fn = Lists.newArrayList();
            for (Integer[] nums : catchRangeMap.values()) {
                fn.add(nums[0]);
                s2fn.add(nums[1]);
            }
            this.fishNumList = fn;
            this.star2fishNumList = s2fn;
            // 默认的鱼池
            Map<Integer, Integer> catchDefaultMap = GameUtility.convertStringToIntTreeMap(row.getCellByName("catchDefault").getString());
            RandomElementFactory<Integer> catchDefault = new RandomElementFactory<>();
            for (Entry<Integer, Integer> pool : catchDefaultMap.entrySet()) {
                catchDefault.add(pool.getKey(), pool.getValue());
            }
            this.catchDefaultMap = catchDefaultMap;
            this.catchDefault = catchDefault;
            // 第m到第n次使用的鱼池
            List<Integer> catchCntN = GameUtility.convertStringToList(row.getCellByName("catchCntN").getString(), Integer.class);
            Collections.sort(catchCntN);
            this.catchCntN = catchCntN;
            Map<Integer, Integer> catchPoolNMap = GameUtility.convertStringToIntTreeMap(row.getCellByName("catchPoolN").getString());
            RandomElementFactory<Integer> catchPoolN = new RandomElementFactory<>();
            for (Entry<Integer, Integer> pool : catchPoolNMap.entrySet()) {
                catchPoolN.add(pool.getKey(), pool.getValue());
            }
            this.catchPoolNMap = catchPoolNMap;
            this.catchPoolN = catchPoolN;
            // 每抽N次的鱼池
            this.catchCntEveryN = row.getCellByName("catchCntEveryN").getInt();
            Map<Integer, Integer> catchPoolEveryNMap = GameUtility.convertStringToIntTreeMap(row.getCellByName("catchPoolEveryN").getString());
            RandomElementFactory<Integer> catchPoolEveryN = new RandomElementFactory<>();
            for (Entry<Integer, Integer> pool : catchPoolEveryNMap.entrySet()) {
                catchPoolEveryN.add(pool.getKey(), pool.getValue());
            }
            this.catchPoolEveryN = catchPoolEveryN;
            // 累计抽X次的鱼池
            this.catchCntTotalX = row.getCellByName("catchCntTotalX").getInt();
            Map<Integer, Integer> catchPoolTotalXMap = GameUtility.convertStringToIntTreeMap(row.getCellByName("catchPoolTotalX").getString());
            RandomElementFactory<Integer> catchPoolTotalX = new RandomElementFactory<>();
            for (Entry<Integer, Integer> pool : catchPoolTotalXMap.entrySet()) {
                catchPoolTotalX.add(pool.getKey(), pool.getValue());
            }
            this.catchPoolTotalX = catchPoolTotalX;
            // 累计抽Y次的鱼池
            this.catchCntTotalY = row.getCellByName("catchCntTotalY").getInt();
            Map<Integer, Integer> catchPoolTotalYMap = GameUtility.convertStringToIntTreeMap(row.getCellByName("catchPoolTotalY").getString());
            RandomElementFactory<Integer> catchPoolTotalY = new RandomElementFactory<>();
            for (Entry<Integer, Integer> pool : catchPoolTotalYMap.entrySet()) {
                catchPoolTotalY.add(pool.getKey(), pool.getValue());
            }
            this.catchPoolTotalY = catchPoolTotalY;
        }

        private boolean errorFish(Integer gid, Map<Integer, FishConf> fishIdConfMap) {
            FishConf fishConf;
            return fishIdConfMap == null || (fishConf = fishIdConfMap.get(gid)) == null || !fishConf.unlock();
        }

        public int getType() {
            return type;
        }

        public Map<Integer, Integer> getCatchRangeMap() {
            return null;
        }

        public List<Integer> getDistanceList() {
            return distanceList;
        }

        public List<Integer> getFishNumList() {
            return fishNumList;
        }

        public List<Integer> getStar2fishNumList() {
            return star2fishNumList;
        }

        public Map<Integer, Integer> getCatchDefaultMap() {
            return catchDefaultMap;
        }

        public RandomElementFactory<Integer> getCatchDefault() {
            return catchDefault;
        }

        public RandomElementFactory<Integer> getCatchDefault(int star) {
            return catchDefaultByType.get(star);
        }

        public void setCatchDefaultByType(Map<Integer, RandomElementFactory<Integer>> catchDefaultByType) {
            this.catchDefaultByType = catchDefaultByType;
        }

        public Map<Integer, Set<Integer>> getCatchDefaultTypeCntMap() {
            return catchDefaultTypeCntMap;
        }

        public void setCatchDefaultTypeCntMap(Map<Integer, Set<Integer>> catchDefaultTypeCntMap) {
            this.catchDefaultTypeCntMap = catchDefaultTypeCntMap;
        }

        public List<Integer> getCatchCntN() {
            return catchCntN;
        }

        public RandomElementFactory<Integer> getCatchPoolN() {
            return catchPoolN;
        }

        public RandomElementFactory<Integer> getCatchPoolN(int star) {
            return catchPoolNByType.get(star);
        }

        public Map<Integer, Integer> getCatchPoolNMap() {
            return catchPoolNMap;
        }

        public void setCatchPoolNByType(Map<Integer, RandomElementFactory<Integer>> catchPoolNByType) {
            this.catchPoolNByType = catchPoolNByType;
        }

        public Map<Integer, Set<Integer>> getCatchPoolNTypeCntMap() {
            return catchPoolNTypeCntMap;
        }

        public void setCatchPoolNTypeCntMap(Map<Integer, Set<Integer>> catchPoolNTypeCntMap) {
            this.catchPoolNTypeCntMap = catchPoolNTypeCntMap;
        }

        public int getCatchCntEveryN() {
            return catchCntEveryN;
        }

        public RandomElementFactory<Integer> getCatchPoolEveryN() {
            return catchPoolEveryN;
        }

        public int getCatchCntTotalX() {
            return catchCntTotalX;
        }

        public RandomElementFactory<Integer> getCatchPoolTotalX() {
            return catchPoolTotalX;
        }

        public int getCatchCntTotalY() {
            return catchCntTotalY;
        }

        public RandomElementFactory<Integer> getCatchPoolTotalY() {
            return catchPoolTotalY;
        }

    }

    /**
     * 偷鱼的配置
     *
     * @author liming
     * @date 2022-05-30 11:10
     */
    public static class PoolStealConf {
        // 本次偷鱼的数量
        private final RandomElementFactory<Integer> stealCountWeight;
        // 鱼的权重
        private final Map<Integer, Integer> fishWeightMap;

        public PoolStealConf(Row row) {
            
            Map<Integer, Integer> stealCountWeightMap = GameUtility.convertStringToIntMap(row.getCellByName("stealAmount1").getString());
            RandomElementFactory<Integer> stealCountWeight = new RandomElementFactory<>();
            for (Entry<Integer, Integer> cw : stealCountWeightMap.entrySet()) {
                stealCountWeight.add(cw.getKey(), cw.getValue());
            }
            this.stealCountWeight = stealCountWeight;
            
            this.fishWeightMap = GameUtility.convertStringToIntMap(row.getCellByName("stealPool1").getString());;
        }

        public RandomElementFactory<Integer> getStealCountWeight() {
            return stealCountWeight;
        }

        public Map<Integer, Integer> getFishWeightMap() {
            return fishWeightMap;
        }
    }

    public static class CatchFishLevelConf {
        private final int level;
        private final int exp;
        private List<Reward> rewardList;
        private boolean isNew;

        public CatchFishLevelConf(Row row) {
            this.level = row.getCellByName("lvl").getInt();
            this.exp = row.getCellByName("exp").getInt();
        }

        public List<Reward> getRewardList() {
            return rewardList;
        }

        public void setRewardList(List<Reward> rewardList) {
            this.rewardList = rewardList;
        }

        public void setNew(boolean aNew) {
            isNew = aNew;
        }

        public int getLevel() {
            return level;
        }

        public int getExp() {
            return exp;
        }

        public ViewFishLevelReward toView() {
            ViewFishLevelReward view = new ViewFishLevelReward();
            view.level = this.level;
            view.exp = this.exp;
            view.rewardList = this.rewardList;
            return view;
        }
    }

    public static class CatchFishAchieveConf {
        private int id;
        private int type;
        private String desc;
        private String detail;
        private String icon;
        private List<Integer> condList;
        private List<Reward> rewardList;
        private int checkNum;
        private int order;

        public CatchFishAchieveConf(Row row) {
            this.id = row.getCellByName("achID").getInt();
            this.type = row.getCellByName("achType").getInt();
            this.desc = row.getCellByName("achDes").getString();
            this.detail = row.getCellByName("achDetail").getString();
            this.icon = row.getCellByName("icon").getString();
            this.condList = GameUtility.convertStringToList(row.getCellByName("achRequirement").getString(), Integer.class);
            // 这种写法容易和配置冲突
            this.checkNum = this.condList.size() > 1 ? this.condList.get(1) : this.condList.get(0);
            this.rewardList = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        }
        
        public ViewCatchFishAchieve toView(ActivityBaseConf base, GameLanguage lan, int order) {
            lan = lan == null ? GameLanguage.en_US : lan;
            ViewCatchFishAchieve view = new ViewCatchFishAchieve();
            view.id = id;
            view.type = type;
            view.desc = base.getl10nText(String.format("%s_des", type), lan);
            view.detail = base.getl10nText(String.format("%s_det", type), lan);
            view.icon = icon;
            view.condList = condList;
            view.rewardList = rewardList;
            view.progressMax = checkNum;
            view.order = order < 0 ? type : order + 1;
            return view;
        }

        public int getId() {
            return id;
        }

        public int getType() {
            return type;
        }

        public String getDesc() {
            return desc;
        }

        public String getDetail() {
            return detail;
        }

        public String getIcon() {
            return icon;
        }

        public List<Integer> getCondList() {
            return condList;
        }

        public List<Reward> getRewardList() {
            return rewardList;
        }

        public int getCheckNum() {
            return checkNum;
        }

        public int getOrder() {
            return order;
        }
    }

}
