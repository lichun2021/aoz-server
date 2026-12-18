package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserVip;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service.MonthPayResult;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service.TitanPlanResult;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserVipService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Batch 2 Gameplay Service.
 * Independent service decoupled from Gameplay13885Service (only reuses its public helpers)
 * serving:
 *   - SevenDayPlan (971700-971703)
 *   - ArmsRace (971020-971023)
 *   - RisingSunStore (930340-930342)
 *   - Cosmetic (60044-60047)
 *
 * Enforces strict D2 transaction order:
 *   1) Read state & pre-validate all conditions
 *   2) Execute RewardService.pay() / RewardService.giveRewards() first
 *   3) Persist business MySQL tables via JdbcTemplate ONLY AFTER RewardService succeeds.
 */
public class Batch2GameplayService {

    public static final Batch2GameplayService instance = new Batch2GameplayService();

    public static final long DEFAULT_SEVEN_DAY_ACT_ID = 9717001L;
    public static final long DEFAULT_ARMS_RACE_SEASON_ID = 9710201L;
    public static final long DEFAULT_RISING_SUN_ACT_ID = 9303401L;

    public static final int SEVEN_DAY_TOTAL_DAYS = 7;
    public static final int SEVEN_DAY_DEFAULT_DAY = 3;
    public static final int SEVEN_DAY_TASKS_PER_DAY = 4;
    public static final int SEVEN_DAY_TASK_SCORE = 25;

    // Real bag item GIDs (verified in item.xml, level=0 in item_info)
    public static final int ITEM_FOOD_PACK_1K = 67240110;
    public static final int ITEM_OIL_PACK_1K = 67240092;
    public static final int ITEM_IRON_PACK_200 = 67240098;
    public static final int ITEM_BUILD_SPEED_5M = 67240036;
    public static final int ITEM_RECRUIT_SPEED_5M = 67240064;
    public static final int ITEM_COMMON_SPEED_5M = 67240022;
    public static final int ITEM_SENIOR_RECRUIT = 67240179;

    private static final int[] COSMETIC_MODULE_ORDER = new int[] { 2, 1, 3, 6, 10, 4, 5, 9 };
    private static final int[] COSMETIC_STAGE_POINTS = new int[] { 100, 250, 450, 700, 1000, 1400, 1900, 2500, 3200 };
    private static final int[] COSMETIC_BG_GIDS = new int[] { 7001, 7002, 7003, 7004 };
    private static final int[] ARMS_RACE_SCORE_THRESHOLDS = new int[] { 1000, 3000, 6000 };
    private static final int[] ARMS_RACE_SCORE_BADGES = new int[] { 3, 5, 8 };
    private static final int[] ARMS_RACE_BADGE_THRESHOLDS = new int[] { 5, 10, 15 };
    private static final int[] SEVEN_DAY_STAGE_THRESHOLDS = new int[] { 100, 200, 350, 500, 700 };

    private final ConcurrentHashMap<Long, Object> userLocks = new ConcurrentHashMap<Long, Object>();

    public Object lockFor(long userId) {
        Object lock = userLocks.get(userId);
        if (lock == null) {
            Object newLock = new Object();
            Object prev = userLocks.putIfAbsent(userId, newLock);
            lock = (prev != null) ? prev : newLock;
        }
        return lock;
    }

    private JdbcTemplate jdbc() {
        JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        if (tpl == null) {
            throw new IllegalStateException("Spring bean 'jdbcTemplate' is not initialized");
        }
        return tpl;
    }

    private long secondsLeftToday() {
        long nowSec = System.currentTimeMillis() / 1000L;
        long secOfDay = nowSec % 86400L;
        return 86400L - secOfDay;
    }

    private long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    // ==================== Reward Helpers ====================

    public String rewardDisplayName(int gid) {
        if (gid == GlobalType.freeMojo.id() || gid == GlobalType.mojo.id()) return "金币";
        if (gid == GlobalType.food.id()) return "粮草";
        if (gid == GlobalType.oil.id()) return "石油";
        if (gid == GlobalType.iron.id()) return "钢铁";
        if (gid == GlobalType.rareEarth.id()) return "稀土";
        if (gid == GlobalType.xp.id()) return "指挥官经验";
        if (gid == GlobalType.stamina.id()) return "体力";
        if (gid == ITEM_FOOD_PACK_1K) return "粮食包1K";
        if (gid == ITEM_OIL_PACK_1K) return "石油包1K";
        if (gid == ITEM_IRON_PACK_200) return "铁矿包200";
        if (gid == ITEM_BUILD_SPEED_5M) return "建筑加速5m";
        if (gid == ITEM_RECRUIT_SPEED_5M) return "招募加速5m";
        if (gid == ITEM_COMMON_SPEED_5M) return "通用加速5m";
        if (gid == ITEM_SENIOR_RECRUIT) return "高级招募令";
        return Gameplay13885Service.instance.rewardDisplayName(gid);
    }

    public String formatRewardSummary(List<Reward> rewards) {
        if (rewards == null || rewards.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rewards.size(); i++) {
            if (i > 0) sb.append(" + ");
            Reward r = rewards.get(i);
            sb.append(rewardDisplayName(r.getId())).append(" x").append(r.getCount());
        }
        return sb.toString();
    }

    public List<Map<String, Object>> toRewardMaps(List<Reward> rewards) {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        if (rewards != null) {
            for (Reward r : rewards) {
                Map<String, Object> m = new LinkedHashMap<String, Object>();
                m.put("t", r.getId());
                m.put("c", r.getCount());
                m.put("l", r.getLevel());
                m.put("name", rewardDisplayName(r.getId()));
                out.add(m);
            }
        }
        return out;
    }

    public int countUserBagItems(long userId) {
        int total = 0;
        try {
            if (ItemService.instance != null) {
                List<ItemInfo> items = ItemService.instance.findByOwnerId(ItemInfo.class, userId);
                if (items != null) {
                    for (ItemInfo item : items) {
                        if (item != null && item.getCount() > 0) {
                            total += item.getCount();
                        }
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("[Batch2Gameplay] countUserBagItems error uid=" + userId, e);
        }
        return total;
    }

    public Map<String, Object> buildUserSnapshot(UserInfo user) {
        Map<String, Object> m = Gameplay13885Service.instance.buildUserSnapshot(user);
        m.put("itemCount", countUserBagItems(user.getId()));
        return m;
    }

    // ==================== Result Models ====================

    public static class SevenDayTaskDef {
        public int day;
        public int idx;
        public int group;
        public String groupText;
        public String titleTemplate;
        public int taskType;
        public int target;
        public int jumpId;
        public List<Reward> rewards;
    }

    public static class SevenDayPlanState {
        public long userId;
        public long actId;
        public int currentDay = SEVEN_DAY_DEFAULT_DAY;
        public int score = 0;
        public Map<String, Integer> taskProgress = new LinkedHashMap<String, Integer>();
        public long taskClaimedMask = 0L;
        public int stageBaseMask = 0;
        public int stageVipMask = 0;
        public int challengeKilledMask = 0;
        public int challengeClaimedMask = 0;
    }

    public static class SevenDayPlanResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int currentDay;
        public int score;
        public int maxScore = 700;
        public long activateTime;
        public long endTime;
        public int userVipLevel = 1;
        public int marchToX;
        public int marchToY;
        public boolean marchKilled;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<SevenDayDayView> days = new ArrayList<SevenDayDayView>();
        public List<SevenDayStageView> stages = new ArrayList<SevenDayStageView>();
        public List<SevenDayChallengeView> challenges = new ArrayList<SevenDayChallengeView>();
        public int redCount;
    }

    public static class SevenDayDayView {
        public int day;
        public boolean unlocked;
        public int claimedCount;
        public int totalCount;
        public List<SevenDayTaskView> tasks = new ArrayList<SevenDayTaskView>();
    }

    public static class SevenDayTaskView {
        public int day;
        public int idx;
        public int group;
        public String groupText;
        public int taskType;
        public int jumpId;
        public String title;
        public int progress;
        public int target;
        public boolean completed;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class SevenDayStageView {
        public int idx;
        public int threshold;
        public int vipLevel;
        public boolean rewardedBase;
        public boolean rewardedVip;
        public boolean canClaimBase;
        public boolean canClaimVip;
        public List<Reward> baseRewards;
        public List<Reward> vipRewards;
        public String baseSummary;
        public String vipSummary;
    }

    public static class SevenDayChallengeView {
        public int idx;
        public int monsterLevel;
        public int monsterGid;
        public String name;
        public String desc;
        public boolean killed;
        public boolean claimed;
        public boolean canClaim;
        public int toX;
        public int toY;
        public List<Reward> rewards;
        public String summary;
    }

    public static class ArmsRaceState {
        public long userId;
        public long seasonId;
        public int stageDay = 1;
        public int stageType = 1;
        public int stageScore = 0;
        public int badgeCount = 0;
        public int scoreBoxMask = 0;
        public int badgeBoxMask = 0;
    }

    public static class ArmsRaceBoxView {
        public int id;
        public int threshold;
        public int badgeReward;
        public int state; // 0=locked, 1=claimable, 2=claimed
        public List<Reward> rewards;
        public String summary;
    }

    public static class ArmsRaceTaskView {
        public int id;
        public int taskType;
        public int jumpId;
        public int score;
        public boolean recommend;
        public String title;
        public String desc;
        public int level;
    }

    public static class ArmsRaceScheView {
        public int day;
        public int type;
        public String name;
        public long startTime;
        public long endTime;
        public boolean current;
    }

    public static class ArmsRaceRankRow {
        public int rank;
        public long uid;
        public String name;
        public int score;
    }

    public static class ArmsRaceResult {
        public boolean ok = true;
        public String message = "OK";
        public long seasonId;
        public int stageDay;
        public int stageType;
        public String stageName;
        public int stageScore;
        public int badgeCount;
        public long stageEndTime;
        public long dayEndTime;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<ArmsRaceBoxView> scoreBoxes = new ArrayList<ArmsRaceBoxView>();
        public List<ArmsRaceBoxView> badgeBoxes = new ArrayList<ArmsRaceBoxView>();
        public List<ArmsRaceTaskView> tasks = new ArrayList<ArmsRaceTaskView>();
        public List<ArmsRaceScheView> schedule = new ArrayList<ArmsRaceScheView>();
        public int redCount;
    }

    public static class RisingSunStoreState {
        public long userId;
        public long actId;
        public int curGroup = 1;
        public int boughtMaskG1 = 0;
        public int boughtMaskG2 = 0;
        public int boughtMaskG3 = 0;
        public int needChange = 0;
    }

    public static class RisingSunItemView {
        public int groupType;
        public int giftId;
        public String title;
        public boolean isFree;
        public int payGid;
        public int priceMojo;
        public boolean bought;
        public boolean locked;
        public boolean canTake;
        public List<Reward> rewards;
        public String summary;
    }

    public static class RisingSunGroupView {
        public int groupType;
        public String title;
        public boolean hasFree;
        public int boughtCount;
        public int totalCount;
    }

    public static class RisingSunStoreResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int curGroup;
        public boolean needChange;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<RisingSunGroupView> groups = new ArrayList<RisingSunGroupView>();
        public List<RisingSunItemView> items = new ArrayList<RisingSunItemView>();
        public int redCount;
    }

    public static class CosmeticState {
        public long userId;
        public int cosmeticPoint = 120;
        public int visible = 1;
        public int wearBgGid = 0;
        public int unlockedBgMask = 3;
        public int claimedStageMask = 0;
        public Map<Integer, Integer> sourcePoints = new LinkedHashMap<Integer, Integer>();
    }

    public static class CosmeticModuleView {
        public int sourceType;
        public String name;
        public int point;
        public int maxPoint;
    }

    public static class CosmeticStageView {
        public int stageId;
        public int level;
        public String name;
        public int needPoint;
        public int state; // 0=locked, 1=claimable, 2=claimed
        public List<Reward> rewards;
        public String summary;
    }

    public static class CosmeticBgView {
        public int gid;
        public String name;
        public boolean unlocked;
        public boolean wearing;
        public String unlockDesc;
    }

    public static class CosmeticResult {
        public boolean ok = true;
        public String message = "OK";
        public boolean hasData = true;
        public int cosmeticPoint;
        public int cosmeticLevel;
        public boolean visible;
        public boolean rewardRedPoint;
        public int wearBgGid;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<CosmeticModuleView> modules = new ArrayList<CosmeticModuleView>();
        public List<CosmeticStageView> stages = new ArrayList<CosmeticStageView>();
        public List<CosmeticBgView> profileBgs = new ArrayList<CosmeticBgView>();
        public int redCount;
    }

    // ==================== 1. SevenDayPlan (971700 - 971703) ====================

    private SevenDayPlanState loadOrCreateSevenDayPlan(long userId, long actId) {
        long effActId = (actId > 0) ? actId : DEFAULT_SEVEN_DAY_ACT_ID;
        JdbcTemplate tpl = jdbc();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = tpl.queryForList(
                "SELECT user_id, act_id, current_day, score, task_progress_json, task_claimed_mask, " +
                "stage_base_mask, stage_vip_mask, challenge_killed_mask, challenge_claimed_mask " +
                "FROM user_seven_day_plan WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effActId });
        SevenDayPlanState st = new SevenDayPlanState();
        st.userId = userId;
        st.actId = effActId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.currentDay = ((Number) r.get("current_day")).intValue();
            st.score = ((Number) r.get("score")).intValue();
            st.taskClaimedMask = ((Number) r.get("task_claimed_mask")).longValue();
            st.stageBaseMask = ((Number) r.get("stage_base_mask")).intValue();
            st.stageVipMask = ((Number) r.get("stage_vip_mask")).intValue();
            st.challengeKilledMask = ((Number) r.get("challenge_killed_mask")).intValue();
            st.challengeClaimedMask = ((Number) r.get("challenge_claimed_mask")).intValue();
            String jsonStr = (r.get("task_progress_json") != null) ? String.valueOf(r.get("task_progress_json")) : "";
            if (!jsonStr.trim().isEmpty()) {
                try {
                    JSONObject obj = JSON.parseObject(jsonStr);
                    if (obj != null) {
                        for (String key : obj.keySet()) {
                            st.taskProgress.put(key, obj.getIntValue(key));
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        } else {
            tpl.update(
                    "INSERT INTO user_seven_day_plan (user_id, act_id, current_day, score, task_progress_json, " +
                    "task_claimed_mask, stage_base_mask, stage_vip_mask, challenge_killed_mask, challenge_claimed_mask) " +
                    "VALUES (?, ?, ?, 0, '{}', 0, 0, 0, 0, 0) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, effActId, SEVEN_DAY_DEFAULT_DAY });
        }
        return st;
    }

    private void saveSevenDayPlan(SevenDayPlanState st) {
        String progressJson = JSON.toJSONString(st.taskProgress);
        jdbc().update(
                "INSERT INTO user_seven_day_plan (user_id, act_id, current_day, score, task_progress_json, " +
                "task_claimed_mask, stage_base_mask, stage_vip_mask, challenge_killed_mask, challenge_claimed_mask) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE current_day = VALUES(current_day), score = VALUES(score), " +
                "task_progress_json = VALUES(task_progress_json), task_claimed_mask = VALUES(task_claimed_mask), " +
                "stage_base_mask = VALUES(stage_base_mask), stage_vip_mask = VALUES(stage_vip_mask), " +
                "challenge_killed_mask = VALUES(challenge_killed_mask), challenge_claimed_mask = VALUES(challenge_claimed_mask)",
                new Object[] { st.userId, st.actId, st.currentDay, st.score, progressJson, st.taskClaimedMask,
                        st.stageBaseMask, st.stageVipMask, st.challengeKilledMask, st.challengeClaimedMask });
    }

    private SevenDayTaskDef getSevenDayTaskDef(int day, int idx) {
        SevenDayTaskDef def = new SevenDayTaskDef();
        def.day = day;
        def.idx = idx;
        def.group = (idx <= 2) ? 1 : 2;
        def.groupText = (def.group == 1) ? "每日成长" : "资源备战";
        def.jumpId = 100 + day * 10 + idx;
        List<Reward> rw = new ArrayList<Reward>();

        if (day == 1 && idx == 1) {
            def.taskType = 1001;
            def.target = 3;
            def.titleTemplate = "指挥官主城达到 " + def.target + " 级";
            rw.add(new Reward(GlobalType.freeMojo, 50));
            rw.add(new Reward(GlobalType.food, 3000));
            rw.add(new Reward(ITEM_BUILD_SPEED_5M, 0, 1));
        } else if (day == 1 && idx == 2) {
            def.taskType = 1002;
            def.target = 1;
            def.titleTemplate = "第1天累计登录打卡";
            rw.add(new Reward(GlobalType.freeMojo, 40));
            rw.add(new Reward(ITEM_FOOD_PACK_1K, 0, 2));
        } else if (day == 1 && idx == 3) {
            def.taskType = 1003;
            def.target = 10000;
            def.titleTemplate = "粮草储备达到 10000";
            rw.add(new Reward(GlobalType.oil, 3000));
            rw.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 1));
        } else if (day == 1 && idx == 4) {
            def.taskType = 1004;
            def.target = 10000;
            def.titleTemplate = "石油储备达到 10000";
            rw.add(new Reward(GlobalType.iron, 2000));
            rw.add(new Reward(ITEM_OIL_PACK_1K, 0, 2));
        } else if (idx == 1) {
            def.taskType = 1010 + day;
            def.target = 1;
            def.titleTemplate = "第" + day + "天完成城防演练打卡";
            rw.add(new Reward(GlobalType.freeMojo, 40 + day * 10));
            rw.add(new Reward(ITEM_BUILD_SPEED_5M, 0, 1));
        } else if (idx == 2) {
            def.taskType = 1020 + day;
            def.target = 1;
            def.titleTemplate = "第" + day + "天部队招募整备";
            rw.add(new Reward(GlobalType.food, 2500 * day));
            rw.add(new Reward(ITEM_RECRUIT_SPEED_5M, 0, 1));
        } else if (idx == 3) {
            def.taskType = 1030 + day;
            def.target = 2;
            def.titleTemplate = "第" + day + "天科研与采集协同 (需2次)";
            rw.add(new Reward(GlobalType.oil, 2500 * day));
            rw.add(new Reward(ITEM_IRON_PACK_200, 0, 2));
        } else {
            def.taskType = 1040 + day;
            def.target = 1;
            def.titleTemplate = "第" + day + "天战术补给清点";
            rw.add(new Reward(GlobalType.freeMojo, 35 + day * 5));
            rw.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 1));
        }
        def.rewards = rw;
        return def;
    }

    private int resolveTaskProgress(UserInfo user, SevenDayPlanState st, SevenDayTaskDef def) {
        String key = def.day + "_" + def.idx;
        int manual = st.taskProgress.containsKey(key) ? st.taskProgress.get(key) : 0;
        int live = 0;
        if (def.day == 1 && def.idx == 1) {
            live = Math.max(1, user.getLevel());
        } else if (def.day == 1 && def.idx == 2) {
            live = 1;
        } else if (def.day == 1 && def.idx == 3) {
            live = (int) Math.min(Integer.MAX_VALUE, Math.max(0L, user.getTotalRes(GlobalType.food)));
        } else if (def.day == 1 && def.idx == 4) {
            live = (int) Math.min(Integer.MAX_VALUE, Math.max(0L, user.getTotalRes(GlobalType.oil)));
        } else if (def.day <= st.currentDay && def.idx == 1) {
            live = 1; // daily login/drill auto-ready on unlocked days
        }
        return Math.max(manual, live);
    }

    private int sevenDayTaskBitIndex(int day, int idx) {
        return (day - 1) * SEVEN_DAY_TASKS_PER_DAY + (idx - 1);
    }

    private List<Reward> getSevenDayStageBaseRewards(int idx) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 60 + idx * 30));
        if (idx == 1) {
            list.add(new Reward(ITEM_FOOD_PACK_1K, 0, 2));
        } else if (idx == 2) {
            list.add(new Reward(ITEM_OIL_PACK_1K, 0, 2));
        } else if (idx == 3) {
            list.add(new Reward(ITEM_BUILD_SPEED_5M, 0, 3));
        } else if (idx == 4) {
            list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 4));
        } else {
            list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 2));
        }
        return list;
    }

    private List<Reward> getSevenDayStageVipRewards(int idx) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 80 + idx * 40));
        list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, idx + 1));
        if (idx >= 3) {
            list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 1));
        }
        return list;
    }

    private List<Reward> getSevenDayChallengeRewards(int idx) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 80 + idx * 40));
        list.add(new Reward(GlobalType.food, 4000 * idx));
        list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, (idx >= 4) ? 2 : 1));
        return list;
    }

    private int getEffectiveVipLevel(UserInfo user) {
        try {
            if (UserVipService.instance != null) {
                UserVip vip = UserVipService.instance.find(user.getId());
                if (vip != null && vip.getLevel() > 0) {
                    return vip.getLevel();
                }
            }
        } catch (Exception ignored) {
        }
        return 1;
    }

    private SevenDayPlanResult buildSevenDayPlanResult(UserInfo user, SevenDayPlanState st, List<Reward> granted,
            boolean ok, String msg) {
        SevenDayPlanResult res = new SevenDayPlanResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.currentDay = st.currentDay;
        res.score = st.score;
        res.maxScore = SEVEN_DAY_STAGE_THRESHOLDS[SEVEN_DAY_STAGE_THRESHOLDS.length - 1];
        res.activateTime = nowSec() - 86400L * (Math.max(1, st.currentDay) - 1);
        res.endTime = res.activateTime + 86400L * SEVEN_DAY_TOTAL_DAYS;
        res.userVipLevel = getEffectiveVipLevel(user);
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }

        int red = 0;
        for (int d = 1; d <= SEVEN_DAY_TOTAL_DAYS; d++) {
            SevenDayDayView dv = new SevenDayDayView();
            dv.day = d;
            dv.unlocked = (d <= st.currentDay);
            dv.totalCount = SEVEN_DAY_TASKS_PER_DAY;
            for (int i = 1; i <= SEVEN_DAY_TASKS_PER_DAY; i++) {
                SevenDayTaskDef def = getSevenDayTaskDef(d, i);
                int prog = resolveTaskProgress(user, st, def);
                boolean completed = prog >= def.target;
                int bit = sevenDayTaskBitIndex(d, i);
                boolean claimed = (st.taskClaimedMask & (1L << bit)) != 0L;
                boolean canClaim = dv.unlocked && completed && !claimed;
                if (claimed) dv.claimedCount++;
                if (canClaim) red++;

                SevenDayTaskView tv = new SevenDayTaskView();
                tv.day = d;
                tv.idx = i;
                tv.group = def.group;
                tv.groupText = def.groupText;
                tv.taskType = def.taskType;
                tv.jumpId = def.jumpId;
                tv.progress = Math.min(prog, def.target);
                tv.target = def.target;
                tv.title = def.titleTemplate + " (" + tv.progress + "/" + def.target + ")";
                tv.completed = completed;
                tv.claimed = claimed;
                tv.canClaim = canClaim;
                tv.rewards = def.rewards;
                tv.summary = formatRewardSummary(def.rewards);
                dv.tasks.add(tv);
            }
            res.days.add(dv);
        }

        for (int s = 1; s <= SEVEN_DAY_STAGE_THRESHOLDS.length; s++) {
            SevenDayStageView sv = new SevenDayStageView();
            sv.idx = s;
            sv.threshold = SEVEN_DAY_STAGE_THRESHOLDS[s - 1];
            sv.vipLevel = s;
            int bit = 1 << (s - 1);
            sv.rewardedBase = (st.stageBaseMask & bit) != 0;
            sv.rewardedVip = (st.stageVipMask & bit) != 0;
            sv.canClaimBase = !sv.rewardedBase && st.score >= sv.threshold;
            sv.canClaimVip = !sv.rewardedVip && st.score >= sv.threshold && res.userVipLevel >= sv.vipLevel;
            sv.baseRewards = getSevenDayStageBaseRewards(s);
            sv.vipRewards = getSevenDayStageVipRewards(s);
            sv.baseSummary = formatRewardSummary(sv.baseRewards);
            sv.vipSummary = formatRewardSummary(sv.vipRewards);
            if (sv.canClaimBase) red++;
            if (sv.canClaimVip) red++;
            res.stages.add(sv);
        }

        String[] bossNames = new String[] { "荒野游荡者", "变异重装兵", "生化督军", "钢铁巨蝎", "末日主宰" };
        for (int c = 1; c <= 5; c++) {
            SevenDayChallengeView cv = new SevenDayChallengeView();
            cv.idx = c;
            cv.monsterLevel = c;
            cv.monsterGid = 17100 + c;
            cv.name = bossNames[c - 1] + " Lv." + c;
            cv.desc = "击败 " + bossNames[c - 1] + " (Lv." + c + ")";
            int bit = 1 << (c - 1);
            cv.killed = (st.challengeKilledMask & bit) != 0;
            cv.claimed = (st.challengeClaimedMask & bit) != 0;
            cv.canClaim = cv.killed && !cv.claimed;
            cv.toX = 120 + c;
            cv.toY = 240 + c;
            cv.rewards = getSevenDayChallengeRewards(c);
            cv.summary = formatRewardSummary(cv.rewards);
            if (cv.canClaim) red++;
            res.challenges.add(cv);
        }

        res.redCount = red;
        return res;
    }

    public SevenDayPlanResult querySevenDayPlan(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            SevenDayPlanState st = loadOrCreateSevenDayPlan(user.getId(), actId);
            return buildSevenDayPlanResult(user, st, null, true, "OK");
        }
    }

    public SevenDayPlanResult advanceSevenDayTask(UserInfo user, long actId, int day, int idx) {
        synchronized (lockFor(user.getId())) {
            SevenDayPlanState st = loadOrCreateSevenDayPlan(user.getId(), actId);
            if (day < 1 || day > SEVEN_DAY_TOTAL_DAYS || idx < 1 || idx > SEVEN_DAY_TASKS_PER_DAY) {
                return buildSevenDayPlanResult(user, st, null, false, "无效的任务坐标 day=" + day + " idx=" + idx);
            }
            if (day > st.currentDay) {
                st.currentDay = day;
            }
            SevenDayTaskDef def = getSevenDayTaskDef(day, idx);
            st.taskProgress.put(day + "_" + idx, def.target);
            saveSevenDayPlan(st);
            LoggerService.info("[Batch2Gameplay] SevenDayProgress uid={} day={} idx={}", user.getId(), day, idx);
            return buildSevenDayPlanResult(user, st, null, true, "第" + day + "天任务#" + idx + "演练达标，可领取奖励");
        }
    }

    public SevenDayPlanResult claimSevenDayReward(UserInfo user, long actId, int type, List<Integer> param) {
        synchronized (lockFor(user.getId())) {
            SevenDayPlanState st = loadOrCreateSevenDayPlan(user.getId(), actId);
            if (param == null || param.isEmpty()) {
                return buildSevenDayPlanResult(user, st, null, false, "缺少领奖参数 param");
            }

            List<Reward> rewards = new ArrayList<Reward>();
            String successMsg;

            if (type == 1) {
                // Task reward: param = [day, idx]
                if (param.size() < 2) {
                    return buildSevenDayPlanResult(user, st, null, false, "任务领奖需要 [day, idx]");
                }
                int day = param.get(0);
                int idx = param.get(1);
                if (day < 1 || day > SEVEN_DAY_TOTAL_DAYS || idx < 1 || idx > SEVEN_DAY_TASKS_PER_DAY) {
                    return buildSevenDayPlanResult(user, st, null, false, "非法任务 day=" + day + " idx=" + idx);
                }
                if (day > st.currentDay) {
                    return buildSevenDayPlanResult(user, st, null, false, "第" + day + "天尚未解锁");
                }
                int bit = sevenDayTaskBitIndex(day, idx);
                if ((st.taskClaimedMask & (1L << bit)) != 0L) {
                    return buildSevenDayPlanResult(user, st, null, false, "第" + day + "天任务#" + idx + "奖励已领取");
                }
                SevenDayTaskDef def = getSevenDayTaskDef(day, idx);
                int prog = resolveTaskProgress(user, st, def);
                if (prog < def.target) {
                    return buildSevenDayPlanResult(user, st, null, false, "任务进度未达标 (" + prog + "/" + def.target + ")");
                }
                rewards.addAll(def.rewards);

                // D2 Step 2: Give rewards FIRST
                RewardService.getInstance().giveRewards(user, rewards);

                // D2 Step 3: Update state & MySQL AFTER RewardService succeeds
                st.taskClaimedMask |= (1L << bit);
                st.score += SEVEN_DAY_TASK_SCORE;
                saveSevenDayPlan(st);
                successMsg = "第" + day + "天任务#" + idx + "领奖成功 (+" + SEVEN_DAY_TASK_SCORE + "积分): " + formatRewardSummary(rewards);
            } else if (type == 2 || type == 3) {
                // Stage progress reward (2=Base, 3=VIP): param = [stageIdx]
                int stageIdx = param.get(0);
                if (stageIdx < 1 || stageIdx > SEVEN_DAY_STAGE_THRESHOLDS.length) {
                    return buildSevenDayPlanResult(user, st, null, false, "非法积分档位 idx=" + stageIdx);
                }
                int threshold = SEVEN_DAY_STAGE_THRESHOLDS[stageIdx - 1];
                if (st.score < threshold) {
                    return buildSevenDayPlanResult(user, st, null, false, "当前积分 " + st.score + " 未达到 " + threshold);
                }
                int bit = 1 << (stageIdx - 1);
                if (type == 2) {
                    if ((st.stageBaseMask & bit) != 0) {
                        return buildSevenDayPlanResult(user, st, null, false, "积分档位 #" + stageIdx + " 基础奖励已领取");
                    }
                    rewards.addAll(getSevenDayStageBaseRewards(stageIdx));
                    RewardService.getInstance().giveRewards(user, rewards);
                    st.stageBaseMask |= bit;
                    saveSevenDayPlan(st);
                    successMsg = "积分档位 #" + stageIdx + " 奖励领取成功: " + formatRewardSummary(rewards);
                } else {
                    int vipLv = getEffectiveVipLevel(user);
                    if (vipLv < stageIdx) {
                        return buildSevenDayPlanResult(user, st, null, false, "VIP等级不足 (需VIP" + stageIdx + ")");
                    }
                    if ((st.stageVipMask & bit) != 0) {
                        return buildSevenDayPlanResult(user, st, null, false, "积分档位 #" + stageIdx + " VIP奖励已领取");
                    }
                    rewards.addAll(getSevenDayStageVipRewards(stageIdx));
                    RewardService.getInstance().giveRewards(user, rewards);
                    st.stageVipMask |= bit;
                    saveSevenDayPlan(st);
                    successMsg = "VIP档位 #" + stageIdx + " 奖励领取成功: " + formatRewardSummary(rewards);
                }
            } else if (type == 4) {
                // Challenge boss reward: param = [challengeIdx]
                int idx = param.get(0);
                if (idx < 1 || idx > 5) {
                    return buildSevenDayPlanResult(user, st, null, false, "非法挑战关卡 idx=" + idx);
                }
                int bit = 1 << (idx - 1);
                if ((st.challengeKilledMask & bit) == 0) {
                    return buildSevenDayPlanResult(user, st, null, false, "请先击败挑战首领 Lv." + idx);
                }
                if ((st.challengeClaimedMask & bit) != 0) {
                    return buildSevenDayPlanResult(user, st, null, false, "挑战首领 Lv." + idx + " 奖励已领取");
                }
                rewards.addAll(getSevenDayChallengeRewards(idx));
                RewardService.getInstance().giveRewards(user, rewards);
                st.challengeClaimedMask |= bit;
                saveSevenDayPlan(st);
                successMsg = "首领挑战 Lv." + idx + " 领奖成功: " + formatRewardSummary(rewards);
            } else {
                return buildSevenDayPlanResult(user, st, null, false, "未知领奖类型 type=" + type);
            }

            LoggerService.info("[Batch2Gameplay] SevenDayReward uid={} type={} param={} rewards={}",
                    user.getId(), type, param, formatRewardSummary(rewards));
            return buildSevenDayPlanResult(user, st, rewards, true, successMsg);
        }
    }

    public SevenDayPlanResult challengeSevenDayBoss(UserInfo user, long actId, int lv) {
        synchronized (lockFor(user.getId())) {
            SevenDayPlanState st = loadOrCreateSevenDayPlan(user.getId(), actId);
            if (lv < 1 || lv > 5) {
                return buildSevenDayPlanResult(user, st, null, false, "非法首领等级 lv=" + lv);
            }
            if (lv > 1 && (st.challengeKilledMask & (1 << (lv - 2))) == 0) {
                return buildSevenDayPlanResult(user, st, null, false, "请先击败前置首领 Lv." + (lv - 1));
            }
            int bit = 1 << (lv - 1);
            st.challengeKilledMask |= bit;
            saveSevenDayPlan(st);
            SevenDayPlanResult res = buildSevenDayPlanResult(user, st, null, true, "已定位并击败七日挑战首领 Lv." + lv + "，可领取首通奖励！");
            res.marchToX = 120 + lv;
            res.marchToY = 240 + lv;
            res.marchKilled = true;
            LoggerService.info("[Batch2Gameplay] SevenDayChallenge uid={} lv={}", user.getId(), lv);
            return res;
        }
    }

    // ==================== 2. ArmsRace (971020 - 971023) ====================

    private ArmsRaceState loadOrCreateArmsRace(long userId, long seasonId) {
        long effSeason = (seasonId > 0) ? seasonId : DEFAULT_ARMS_RACE_SEASON_ID;
        JdbcTemplate tpl = jdbc();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = tpl.queryForList(
                "SELECT user_id, season_id, stage_day, stage_type, stage_score, badge_count, score_box_mask, badge_box_mask " +
                "FROM user_arms_race WHERE user_id = ? AND season_id = ?",
                new Object[] { userId, effSeason });
        ArmsRaceState st = new ArmsRaceState();
        st.userId = userId;
        st.seasonId = effSeason;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.stageDay = ((Number) r.get("stage_day")).intValue();
            st.stageType = ((Number) r.get("stage_type")).intValue();
            st.stageScore = ((Number) r.get("stage_score")).intValue();
            st.badgeCount = ((Number) r.get("badge_count")).intValue();
            st.scoreBoxMask = ((Number) r.get("score_box_mask")).intValue();
            st.badgeBoxMask = ((Number) r.get("badge_box_mask")).intValue();
        } else {
            tpl.update(
                    "INSERT INTO user_arms_race (user_id, season_id, stage_day, stage_type, stage_score, badge_count, score_box_mask, badge_box_mask) " +
                    "VALUES (?, ?, 1, 1, 0, 0, 0, 0) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, effSeason });
        }
        return st;
    }

    private void saveArmsRace(ArmsRaceState st) {
        jdbc().update(
                "INSERT INTO user_arms_race (user_id, season_id, stage_day, stage_type, stage_score, badge_count, score_box_mask, badge_box_mask) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE stage_day = VALUES(stage_day), stage_type = VALUES(stage_type), " +
                "stage_score = VALUES(stage_score), badge_count = VALUES(badge_count), " +
                "score_box_mask = VALUES(score_box_mask), badge_box_mask = VALUES(badge_box_mask)",
                new Object[] { st.userId, st.seasonId, st.stageDay, st.stageType, st.stageScore, st.badgeCount,
                        st.scoreBoxMask, st.badgeBoxMask });
    }

    private String armsRaceStageName(int stageType) {
        switch (stageType) {
            case 1: return "城建竞赛";
            case 2: return "科研竞赛";
            case 3: return "募兵竞赛";
            default: return "综合演练";
        }
    }

    private List<Reward> getArmsRaceScoreBoxRewards(int boxIdx) {
        List<Reward> list = new ArrayList<Reward>();
        if (boxIdx == 1) {
            list.add(new Reward(GlobalType.freeMojo, 60));
            list.add(new Reward(ITEM_FOOD_PACK_1K, 0, 2));
        } else if (boxIdx == 2) {
            list.add(new Reward(GlobalType.freeMojo, 120));
            list.add(new Reward(ITEM_OIL_PACK_1K, 0, 3));
            list.add(new Reward(ITEM_BUILD_SPEED_5M, 0, 2));
        } else {
            list.add(new Reward(GlobalType.freeMojo, 220));
            list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 4));
            list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 1));
        }
        return list;
    }

    private List<Reward> getArmsRaceBadgeBoxRewards(int boxIdx) {
        List<Reward> list = new ArrayList<Reward>();
        if (boxIdx == 1) {
            list.add(new Reward(GlobalType.freeMojo, 120));
            list.add(new Reward(ITEM_BUILD_SPEED_5M, 0, 3));
        } else if (boxIdx == 2) {
            list.add(new Reward(GlobalType.freeMojo, 200));
            list.add(new Reward(ITEM_RECRUIT_SPEED_5M, 0, 4));
            list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 1));
        } else {
            list.add(new Reward(GlobalType.freeMojo, 350));
            list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 5));
            list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 2));
        }
        return list;
    }

    private ArmsRaceResult buildArmsRaceResult(ArmsRaceState st, List<Reward> granted, boolean ok, String msg) {
        ArmsRaceResult res = new ArmsRaceResult();
        res.ok = ok;
        res.message = msg;
        res.seasonId = st.seasonId;
        res.stageDay = st.stageDay;
        res.stageType = st.stageType;
        res.stageName = armsRaceStageName(st.stageType);
        res.stageScore = st.stageScore;
        res.badgeCount = st.badgeCount;
        long left = secondsLeftToday();
        res.dayEndTime = nowSec() + left;
        res.stageEndTime = res.dayEndTime;
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }

        int red = 0;
        for (int i = 0; i < ARMS_RACE_SCORE_THRESHOLDS.length; i++) {
            int thr = ARMS_RACE_SCORE_THRESHOLDS[i];
            int bit = 1 << i;
            boolean claimed = (st.scoreBoxMask & bit) != 0;
            int state = claimed ? 2 : (st.stageScore >= thr ? 1 : 0);
            if (state == 1) red++;

            ArmsRaceBoxView bv = new ArmsRaceBoxView();
            bv.id = i + 1;
            bv.threshold = thr;
            bv.badgeReward = ARMS_RACE_SCORE_BADGES[i];
            bv.state = state;
            bv.rewards = getArmsRaceScoreBoxRewards(i + 1);
            bv.summary = formatRewardSummary(bv.rewards) + " + 徽章 x" + bv.badgeReward;
            res.scoreBoxes.add(bv);
        }

        for (int i = 0; i < ARMS_RACE_BADGE_THRESHOLDS.length; i++) {
            int thr = ARMS_RACE_BADGE_THRESHOLDS[i];
            int bit = 1 << i;
            boolean claimed = (st.badgeBoxMask & bit) != 0;
            int state = claimed ? 2 : (st.badgeCount >= thr ? 1 : 0);
            if (state == 1) red++;

            ArmsRaceBoxView bv = new ArmsRaceBoxView();
            bv.id = i + 1;
            bv.threshold = thr;
            bv.badgeReward = 0;
            bv.state = state;
            bv.rewards = getArmsRaceBadgeBoxRewards(i + 1);
            bv.summary = formatRewardSummary(bv.rewards);
            res.badgeBoxes.add(bv);
        }

        int jump1;
        int jump2;
        if (st.stageType == 1) {
            jump1 = 117440737; // 主城升级
            jump2 = 117440721; // 建筑升级加速
        } else if (st.stageType == 2) {
            jump1 = 117440743; // 学院升级
            jump2 = 117440723; // 科技研究加速
        } else if (st.stageType == 3) {
            jump1 = 117440740; // 兵营升级
            jump2 = 117440722; // 士兵招募加速
        } else {
            jump1 = 117440755; // 提升战力
            jump2 = 6;         // 通用加速队列
        }

        ArmsRaceTaskView t1 = new ArmsRaceTaskView();
        t1.id = st.stageType * 100 + 1;
        t1.taskType = 1050 + st.stageType;
        t1.jumpId = jump1;
        t1.score = 500;
        t1.recommend = true;
        t1.level = 1;
        t1.title = armsRaceStageName(st.stageType) + " · 核心积分规则";
        t1.desc = "完成" + armsRaceStageName(st.stageType) + "行动或演练一次 +500 军备积分";
        res.tasks.add(t1);

        ArmsRaceTaskView t2 = new ArmsRaceTaskView();
        t2.id = st.stageType * 100 + 2;
        t2.taskType = 1060 + st.stageType;
        t2.jumpId = jump2;
        t2.score = 1500;
        t2.recommend = false;
        t2.level = 2;
        t2.title = armsRaceStageName(st.stageType) + " · 加速冲刺规则";
        t2.desc = "使用加速道具或高阶演练一次 +1500 军备积分";
        res.tasks.add(t2);

        long baseDay = nowSec() - (nowSec() % 86400L);
        for (int d = 1; d <= 4; d++) {
            ArmsRaceScheView sv = new ArmsRaceScheView();
            sv.day = d;
            sv.type = d;
            sv.name = armsRaceStageName(d);
            sv.startTime = baseDay + (d - 1) * 86400L;
            sv.endTime = sv.startTime + 86400L;
            sv.current = (d == st.stageDay);
            res.schedule.add(sv);
        }

        res.redCount = red;
        return res;
    }

    public ArmsRaceResult queryArmsRace(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            ArmsRaceState st = loadOrCreateArmsRace(user.getId(), DEFAULT_ARMS_RACE_SEASON_ID);
            return buildArmsRaceResult(st, null, true, "OK");
        }
    }

    public List<ArmsRaceRankRow> queryArmsRaceRanks(long seasonId, int limit) {
        long effSeason = (seasonId > 0L) ? seasonId : DEFAULT_ARMS_RACE_SEASON_ID;
        int effLimit = Math.max(1, Math.min(100, limit));
        List<ArmsRaceRankRow> ranks = new ArrayList<ArmsRaceRankRow>();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT a.user_id, a.stage_score, COALESCE(u.name, CONCAT('Commander#', a.user_id)) AS uname " +
                    "FROM user_arms_race a LEFT JOIN user_info u ON a.user_id = u.id " +
                    "WHERE a.season_id = ? ORDER BY a.stage_score DESC, a.user_id ASC LIMIT " + effLimit,
                    new Object[] { effSeason });
            int idx = 1;
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    ArmsRaceRankRow rr = new ArmsRaceRankRow();
                    rr.rank = idx++;
                    rr.uid = ((Number) r.get("user_id")).longValue();
                    rr.name = String.valueOf(r.get("uname"));
                    rr.score = ((Number) r.get("stage_score")).intValue();
                    ranks.add(rr);
                }
            }
        } catch (Exception e) {
            LoggerService.error("[Batch2Gameplay] queryArmsRaceRanks error", e);
        }
        return ranks;
    }

    public ArmsRaceResult trainArmsRaceScore(UserInfo user, int delta) {
        synchronized (lockFor(user.getId())) {
            ArmsRaceState st = loadOrCreateArmsRace(user.getId(), DEFAULT_ARMS_RACE_SEASON_ID);
            if (delta <= 0) {
                return buildArmsRaceResult(st, null, false, "delta 必须为正整数");
            }
            int effDelta = Math.min(delta, 10000);
            st.stageScore += effDelta;
            saveArmsRace(st);
            LoggerService.info("[Batch2Gameplay] ArmsRaceTrain uid={} delta={} totalScore={}",
                    user.getId(), effDelta, st.stageScore);
            return buildArmsRaceResult(st, null, true, "军备演练完成！积分 +" + effDelta + " (当前 " + st.stageScore + ")");
        }
    }

    public ArmsRaceResult switchArmsRaceDay(UserInfo user, int day) {
        synchronized (lockFor(user.getId())) {
            ArmsRaceState st = loadOrCreateArmsRace(user.getId(), DEFAULT_ARMS_RACE_SEASON_ID);
            if (day < 1 || day > 4) {
                return buildArmsRaceResult(st, null, false, "无效阶段天数 day=" + day);
            }
            st.stageDay = day;
            st.stageType = day;
            st.stageScore = 0;
            st.scoreBoxMask = 0;
            saveArmsRace(st);
            LoggerService.info("[Batch2Gameplay] ArmsRaceSwitchDay uid={} day={}", user.getId(), day);
            return buildArmsRaceResult(st, null, true, "已切换至第" + day + "阶段: " + armsRaceStageName(day));
        }
    }

    public ArmsRaceResult claimArmsRaceScoreReward(UserInfo user, int scoreThreshold) {
        synchronized (lockFor(user.getId())) {
            ArmsRaceState st = loadOrCreateArmsRace(user.getId(), DEFAULT_ARMS_RACE_SEASON_ID);
            int idx = -1;
            for (int i = 0; i < ARMS_RACE_SCORE_THRESHOLDS.length; i++) {
                if (ARMS_RACE_SCORE_THRESHOLDS[i] == scoreThreshold) {
                    idx = i;
                    break;
                }
            }
            if (idx < 0) {
                return buildArmsRaceResult(st, null, false, "无效的阶段积分档位 score=" + scoreThreshold);
            }
            if (st.stageScore < scoreThreshold) {
                return buildArmsRaceResult(st, null, false, "当前阶段积分 " + st.stageScore + " 未达到 " + scoreThreshold);
            }
            int bit = 1 << idx;
            if ((st.scoreBoxMask & bit) != 0) {
                return buildArmsRaceResult(st, null, false, "阶段积分宝箱 (" + scoreThreshold + ") 已领取");
            }
            List<Reward> rewards = getArmsRaceScoreBoxRewards(idx + 1);
            // D2 Step 2: Give rewards FIRST
            RewardService.getInstance().giveRewards(user, rewards);

            // D2 Step 3: Persist DB AFTER RewardService succeeds
            int badgeAdd = ARMS_RACE_SCORE_BADGES[idx];
            st.scoreBoxMask |= bit;
            st.badgeCount += badgeAdd;
            saveArmsRace(st);

            LoggerService.info("[Batch2Gameplay] ArmsRaceScoreReward uid={} score={} badges=+{} rewards={}",
                    user.getId(), scoreThreshold, badgeAdd, formatRewardSummary(rewards));
            return buildArmsRaceResult(st, rewards, true,
                    "领取阶段积分宝箱(" + scoreThreshold + ")成功！获得徽章 x" + badgeAdd + " + " + formatRewardSummary(rewards));
        }
    }

    public ArmsRaceResult claimArmsRaceBadgeBox(UserInfo user, int badgeThreshold) {
        synchronized (lockFor(user.getId())) {
            ArmsRaceState st = loadOrCreateArmsRace(user.getId(), DEFAULT_ARMS_RACE_SEASON_ID);
            int idx = -1;
            for (int i = 0; i < ARMS_RACE_BADGE_THRESHOLDS.length; i++) {
                if (ARMS_RACE_BADGE_THRESHOLDS[i] == badgeThreshold) {
                    idx = i;
                    break;
                }
            }
            if (idx < 0) {
                return buildArmsRaceResult(st, null, false, "无效的徽章宝箱门槛 badge=" + badgeThreshold);
            }
            if (st.badgeCount < badgeThreshold) {
                return buildArmsRaceResult(st, null, false, "当前徽章 " + st.badgeCount + " 未达到 " + badgeThreshold);
            }
            int bit = 1 << idx;
            if ((st.badgeBoxMask & bit) != 0) {
                return buildArmsRaceResult(st, null, false, "徽章宝箱 (" + badgeThreshold + ") 已领取");
            }
            List<Reward> rewards = getArmsRaceBadgeBoxRewards(idx + 1);
            // D2 Step 2: Give rewards FIRST
            RewardService.getInstance().giveRewards(user, rewards);

            // D2 Step 3: Persist DB AFTER RewardService succeeds
            st.badgeBoxMask |= bit;
            saveArmsRace(st);

            LoggerService.info("[Batch2Gameplay] ArmsRaceBadgeBox uid={} badge={} rewards={}",
                    user.getId(), badgeThreshold, formatRewardSummary(rewards));
            return buildArmsRaceResult(st, rewards, true,
                    "领取军备徽章宝箱(" + badgeThreshold + "枚)成功！已发放: " + formatRewardSummary(rewards));
        }
    }

    // ==================== 3. RisingSunStore (930340 - 930342) ====================

    private RisingSunStoreState loadOrCreateRisingSunStore(long userId, long actId) {
        long effActId = (actId > 0) ? actId : DEFAULT_RISING_SUN_ACT_ID;
        JdbcTemplate tpl = jdbc();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = tpl.queryForList(
                "SELECT user_id, act_id, cur_group, bought_mask_g1, bought_mask_g2, bought_mask_g3, need_change " +
                "FROM user_rising_sun_store WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effActId });
        RisingSunStoreState st = new RisingSunStoreState();
        st.userId = userId;
        st.actId = effActId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.curGroup = ((Number) r.get("cur_group")).intValue();
            st.boughtMaskG1 = ((Number) r.get("bought_mask_g1")).intValue();
            st.boughtMaskG2 = ((Number) r.get("bought_mask_g2")).intValue();
            st.boughtMaskG3 = ((Number) r.get("bought_mask_g3")).intValue();
            st.needChange = ((Number) r.get("need_change")).intValue();
        } else {
            tpl.update(
                    "INSERT INTO user_rising_sun_store (user_id, act_id, cur_group, bought_mask_g1, bought_mask_g2, bought_mask_g3, need_change) " +
                    "VALUES (?, ?, 1, 0, 0, 0, 0) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, effActId });
        }
        return st;
    }

    private void saveRisingSunStore(RisingSunStoreState st) {
        jdbc().update(
                "INSERT INTO user_rising_sun_store (user_id, act_id, cur_group, bought_mask_g1, bought_mask_g2, bought_mask_g3, need_change) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE cur_group = VALUES(cur_group), bought_mask_g1 = VALUES(bought_mask_g1), " +
                "bought_mask_g2 = VALUES(bought_mask_g2), bought_mask_g3 = VALUES(bought_mask_g3), need_change = VALUES(need_change)",
                new Object[] { st.userId, st.actId, st.curGroup, st.boughtMaskG1, st.boughtMaskG2, st.boughtMaskG3, st.needChange });
    }

    private int getRisingSunGroupMask(RisingSunStoreState st, int groupType) {
        if (groupType == 1) return st.boughtMaskG1;
        if (groupType == 2) return st.boughtMaskG2;
        return st.boughtMaskG3;
    }

    private void setRisingSunGroupMask(RisingSunStoreState st, int groupType, int mask) {
        if (groupType == 1) st.boughtMaskG1 = mask;
        else if (groupType == 2) st.boughtMaskG2 = mask;
        else st.boughtMaskG3 = mask;
    }

    private String risingSunGroupTitle(int groupType) {
        if (groupType == 1) return "军需补给套系";
        if (groupType == 2) return "建设提速套系";
        return "精英招募套系";
    }

    private int risingSunTierPriceMojo(int giftId) {
        if (giftId == 1) return 0;
        if (giftId == 2) return 60;
        if (giftId == 3) return 150;
        return 300;
    }

    private List<Reward> getRisingSunRewards(int groupType, int giftId) {
        List<Reward> list = new ArrayList<Reward>();
        if (groupType == 1) {
            if (giftId == 1) {
                list.add(new Reward(ITEM_FOOD_PACK_1K, 0, 2));
                list.add(new Reward(ITEM_OIL_PACK_1K, 0, 2));
            } else if (giftId == 2) {
                list.add(new Reward(GlobalType.food, 8000));
                list.add(new Reward(ITEM_IRON_PACK_200, 0, 3));
                list.add(new Reward(ITEM_BUILD_SPEED_5M, 0, 2));
            } else if (giftId == 3) {
                list.add(new Reward(GlobalType.oil, 15000));
                list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 4));
                list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 1));
            } else {
                list.add(new Reward(GlobalType.food, 30000));
                list.add(new Reward(GlobalType.iron, 15000));
                list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 3));
            }
        } else if (groupType == 2) {
            if (giftId == 1) {
                list.add(new Reward(ITEM_BUILD_SPEED_5M, 0, 2));
                list.add(new Reward(ITEM_RECRUIT_SPEED_5M, 0, 2));
            } else if (giftId == 2) {
                list.add(new Reward(ITEM_BUILD_SPEED_5M, 0, 4));
                list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 3));
            } else if (giftId == 3) {
                list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 6));
                list.add(new Reward(ITEM_RECRUIT_SPEED_5M, 0, 6));
            } else {
                list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 10));
                list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 2));
            }
        } else {
            if (giftId == 1) {
                list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 1));
                list.add(new Reward(GlobalType.food, 3000));
            } else if (giftId == 2) {
                list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 2));
                list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 2));
            } else if (giftId == 3) {
                list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 3));
                list.add(new Reward(ITEM_FOOD_PACK_1K, 0, 5));
            } else {
                list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 5));
                list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, 8));
            }
        }
        return list;
    }

    private RisingSunStoreResult buildRisingSunStoreResult(RisingSunStoreState st, List<Reward> granted,
            boolean ok, String msg) {
        RisingSunStoreResult res = new RisingSunStoreResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.curGroup = st.curGroup;
        res.needChange = st.needChange != 0;
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }

        int red = 0;
        for (int g = 1; g <= 3; g++) {
            int mask = getRisingSunGroupMask(st, g);
            RisingSunGroupView gv = new RisingSunGroupView();
            gv.groupType = g;
            gv.title = risingSunGroupTitle(g);
            gv.totalCount = 4;

            for (int id = 1; id <= 4; id++) {
                int bit = 1 << (id - 1);
                boolean bought = (mask & bit) != 0;
                boolean prevBought = (id == 1) || ((mask & (1 << (id - 2))) != 0);
                boolean locked = !prevBought;
                boolean isFree = (id == 1);
                int price = risingSunTierPriceMojo(id);

                if (bought) gv.boughtCount++;
                if (isFree && !bought && !locked) {
                    gv.hasFree = true;
                    red++;
                }

                RisingSunItemView iv = new RisingSunItemView();
                iv.groupType = g;
                iv.giftId = id;
                iv.title = gv.title + " · 第" + id + "档" + (isFree ? "(免费)" : "");
                iv.isFree = isFree;
                iv.payGid = g * 100 + id;
                iv.priceMojo = isFree ? 500 : price;
                iv.bought = bought;
                iv.locked = locked;
                iv.canTake = !bought && !locked;
                iv.rewards = getRisingSunRewards(g, id);
                iv.summary = formatRewardSummary(iv.rewards);
                res.items.add(iv);
            }
            res.groups.add(gv);
        }
        res.redCount = red;
        return res;
    }

    public RisingSunStoreResult queryRisingSunStore(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            RisingSunStoreState st = loadOrCreateRisingSunStore(user.getId(), DEFAULT_RISING_SUN_ACT_ID);
            return buildRisingSunStoreResult(st, null, true, "OK");
        }
    }

    public RisingSunStoreResult takeRisingSunReward(UserInfo user, int groupType, int giftId) {
        return takeRisingSunRewardInternal(user, groupType, giftId, false);
    }

    public RisingSunStoreResult takeRisingSunRewardByPayment(UserInfo user, int groupType, int giftId) {
        return takeRisingSunRewardInternal(user, groupType, giftId, true);
    }

    private RisingSunStoreResult takeRisingSunRewardInternal(UserInfo user, int groupType, int giftId, boolean skipMojoCost) {
        synchronized (lockFor(user.getId())) {
            RisingSunStoreState st = loadOrCreateRisingSunStore(user.getId(), DEFAULT_RISING_SUN_ACT_ID);
            if (groupType < 1 || groupType > 3 || giftId < 1 || giftId > 4) {
                return buildRisingSunStoreResult(st, null, false, "无效的商店档位 gt=" + groupType + " gid=" + giftId);
            }
            int mask = getRisingSunGroupMask(st, groupType);
            int bit = 1 << (giftId - 1);
            if ((mask & bit) != 0) {
                return buildRisingSunStoreResult(st, null, false, "该档位礼包已领取/购买");
            }
            if (giftId > 1 && (mask & (1 << (giftId - 2))) == 0) {
                return buildRisingSunStoreResult(st, null, false, "请先解锁并领取前置第" + (giftId - 1) + "档礼包");
            }

            int costMojo = skipMojoCost ? 0 : risingSunTierPriceMojo(giftId);
            if (costMojo > 0 && user.getMojoAndFreeMojo() < costMojo) {
                return buildRisingSunStoreResult(st, null, false,
                        "金币不足！需要 " + costMojo + " 金币，当前余额 " + user.getMojoAndFreeMojo());
            }

            List<Reward> rewards = getRisingSunRewards(groupType, giftId);

            // D2 Step 2: Pay FIRST (if paid tier and not cash payment), then giveRewards
            if (costMojo > 0) {
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
            }
            RewardService.getInstance().giveRewards(user, rewards);

            // D2 Step 3: Persist DB ONLY AFTER RewardService pay + giveRewards succeed
            int newMask = mask | bit;
            setRisingSunGroupMask(st, groupType, newMask);
            st.curGroup = groupType;
            if (giftId == 4) {
                st.needChange = 1;
            }
            saveRisingSunStore(st);

            String actionVerb = skipMojoCost ? "直购解锁成功" : ((costMojo > 0) ? ("消耗 " + costMojo + " 金币购买成功") : "免费领取成功");
            LoggerService.info("[Batch2Gameplay] RisingSunTake uid={} gt={} gid={} cost={} skipMojo={} rewards={}",
                    user.getId(), groupType, giftId, costMojo, skipMojoCost, formatRewardSummary(rewards));
            return buildRisingSunStoreResult(st, rewards, true,
                    risingSunGroupTitle(groupType) + "第" + giftId + "档" + actionVerb + "！已发放: " + formatRewardSummary(rewards));
        }
    }

    public RisingSunStoreResult ackRisingSunChange(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            RisingSunStoreState st = loadOrCreateRisingSunStore(user.getId(), DEFAULT_RISING_SUN_ACT_ID);
            st.needChange = 0;
            saveRisingSunStore(st);
            return buildRisingSunStoreResult(st, null, true, "已确认套系切换状态");
        }
    }

    // ==================== 4. Cosmetic (60044 - 60047) ====================

    private CosmeticState loadOrCreateCosmetic(long userId) {
        JdbcTemplate tpl = jdbc();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = tpl.queryForList(
                "SELECT user_id, cosmetic_point, visible, wear_bg_gid, unlocked_bg_mask, claimed_stage_mask, source_points_json " +
                "FROM user_cosmetic WHERE user_id = ?",
                new Object[] { userId });
        CosmeticState st = new CosmeticState();
        st.userId = userId;
        initDefaultSourcePoints(st);
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.cosmeticPoint = ((Number) r.get("cosmetic_point")).intValue();
            st.visible = ((Number) r.get("visible")).intValue();
            st.wearBgGid = ((Number) r.get("wear_bg_gid")).intValue();
            st.unlockedBgMask = ((Number) r.get("unlocked_bg_mask")).intValue();
            st.claimedStageMask = ((Number) r.get("claimed_stage_mask")).intValue();
            String jsonStr = (r.get("source_points_json") != null) ? String.valueOf(r.get("source_points_json")) : "";
            if (!jsonStr.trim().isEmpty()) {
                try {
                    JSONObject obj = JSON.parseObject(jsonStr);
                    if (obj != null && !obj.isEmpty()) {
                        for (String key : obj.keySet()) {
                            st.sourcePoints.put(Integer.parseInt(key), obj.getIntValue(key));
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        } else {
            String srcJson = JSON.toJSONString(st.sourcePoints);
            tpl.update(
                    "INSERT INTO user_cosmetic (user_id, cosmetic_point, visible, wear_bg_gid, unlocked_bg_mask, claimed_stage_mask, source_points_json) " +
                    "VALUES (?, 120, 1, 0, 3, 0, ?) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, srcJson });
        }
        return st;
    }

    private void initDefaultSourcePoints(CosmeticState st) {
        st.sourcePoints.clear();
        st.sourcePoints.put(2, 40);
        st.sourcePoints.put(1, 20);
        st.sourcePoints.put(3, 15);
        st.sourcePoints.put(6, 10);
        st.sourcePoints.put(10, 10);
        st.sourcePoints.put(4, 10);
        st.sourcePoints.put(5, 10);
        st.sourcePoints.put(9, 5);
    }

    private void saveCosmetic(CosmeticState st) {
        String srcJson = JSON.toJSONString(st.sourcePoints);
        jdbc().update(
                "INSERT INTO user_cosmetic (user_id, cosmetic_point, visible, wear_bg_gid, unlocked_bg_mask, claimed_stage_mask, source_points_json) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE cosmetic_point = VALUES(cosmetic_point), visible = VALUES(visible), " +
                "wear_bg_gid = VALUES(wear_bg_gid), unlocked_bg_mask = VALUES(unlocked_bg_mask), " +
                "claimed_stage_mask = VALUES(claimed_stage_mask), source_points_json = VALUES(source_points_json)",
                new Object[] { st.userId, st.cosmeticPoint, st.visible, st.wearBgGid, st.unlockedBgMask,
                        st.claimedStageMask, srcJson });
    }

    private String cosmeticModuleName(int sourceType) {
        switch (sourceType) {
            case 2: return "永久城市皮肤";
            case 1: return "城卫外观";
            case 3: return "永久行军皮肤";
            case 6: return "永久领域皮肤";
            case 10: return "永久名牌皮肤";
            case 4: return "永久头像框";
            case 5: return "永久聊天框";
            case 9: return "动态头像";
            default: return "未知外观";
        }
    }

    private int cosmeticModuleMaxPoint(int sourceType) {
        switch (sourceType) {
            case 2: return 1000;
            case 1: return 600;
            case 3: return 500;
            case 6: return 400;
            case 10: return 300;
            case 4: return 250;
            case 5: return 200;
            case 9: return 200;
            default: return 300;
        }
    }

    private String cosmeticStageName(int level) {
        if (level <= 3) return "华彩 " + level + "阶";
        if (level <= 6) return "典藏 " + (level - 3) + "阶";
        return "至臻 " + (level - 6) + "阶";
    }

    private List<Reward> getCosmeticStageRewards(int level) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 60 + level * 30));
        if (level % 3 == 1) {
            list.add(new Reward(ITEM_COMMON_SPEED_5M, 0, level + 1));
        } else if (level % 3 == 2) {
            list.add(new Reward(ITEM_FOOD_PACK_1K, 0, level + 1));
            list.add(new Reward(ITEM_OIL_PACK_1K, 0, level + 1));
        } else {
            list.add(new Reward(ITEM_SENIOR_RECRUIT, 0, (level >= 6) ? 2 : 1));
        }
        return list;
    }

    private CosmeticResult buildCosmeticResult(CosmeticState st, List<Reward> granted, boolean hasData, boolean ok, String msg) {
        CosmeticResult res = new CosmeticResult();
        res.ok = ok;
        res.message = msg;
        res.hasData = hasData;
        res.cosmeticPoint = st.cosmeticPoint;
        res.visible = (st.visible != 0);
        res.wearBgGid = st.wearBgGid;
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }

        if (!hasData) {
            return res;
        }

        int curLv = 0;
        for (int i = 0; i < COSMETIC_STAGE_POINTS.length; i++) {
            if (st.cosmeticPoint >= COSMETIC_STAGE_POINTS[i]) {
                curLv = i + 1;
            }
        }
        res.cosmeticLevel = curLv;

        for (int src : COSMETIC_MODULE_ORDER) {
            CosmeticModuleView mv = new CosmeticModuleView();
            mv.sourceType = src;
            mv.name = cosmeticModuleName(src);
            mv.point = st.sourcePoints.containsKey(src) ? st.sourcePoints.get(src) : 0;
            mv.maxPoint = cosmeticModuleMaxPoint(src);
            res.modules.add(mv);
        }

        int red = 0;
        for (int i = 0; i < COSMETIC_STAGE_POINTS.length; i++) {
            int stageId = 101 + i;
            int lv = i + 1;
            int need = COSMETIC_STAGE_POINTS[i];
            int bit = 1 << i;
            boolean claimed = (st.claimedStageMask & bit) != 0;
            int state = claimed ? 2 : (st.cosmeticPoint >= need ? 1 : 0);
            if (state == 1) red++;

            CosmeticStageView sv = new CosmeticStageView();
            sv.stageId = stageId;
            sv.level = lv;
            sv.name = cosmeticStageName(lv);
            sv.needPoint = need;
            sv.state = state;
            sv.rewards = getCosmeticStageRewards(lv);
            sv.summary = formatRewardSummary(sv.rewards);
            res.stages.add(sv);
        }
        res.rewardRedPoint = (red > 0);
        res.redCount = red;

        String[] bgNames = new String[] { "曙光要塞背景", "霓虹都市背景", "冰原极光背景", "星穹远征背景" };
        String[] bgDescs = new String[] { "默认解锁", "默认解锁", "华彩值 >= 250 解锁", "华彩值 >= 700 解锁" };
        for (int i = 0; i < COSMETIC_BG_GIDS.length; i++) {
            int gid = COSMETIC_BG_GIDS[i];
            int bit = 1 << i;
            boolean unlocked = (st.unlockedBgMask & bit) != 0;
            CosmeticBgView bg = new CosmeticBgView();
            bg.gid = gid;
            bg.name = bgNames[i];
            bg.unlocked = unlocked;
            bg.wearing = (st.wearBgGid == gid);
            bg.unlockDesc = bgDescs[i];
            res.profileBgs.add(bg);
        }

        return res;
    }

    private CosmeticState loadCosmeticReadOnly(long userId) {
        JdbcTemplate tpl = jdbc();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = tpl.queryForList(
                "SELECT user_id, cosmetic_point, visible, wear_bg_gid, unlocked_bg_mask, claimed_stage_mask, source_points_json " +
                "FROM user_cosmetic WHERE user_id = ?",
                new Object[] { userId });
        CosmeticState st = new CosmeticState();
        st.userId = userId;
        initDefaultSourcePoints(st);
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.cosmeticPoint = ((Number) r.get("cosmetic_point")).intValue();
            st.visible = ((Number) r.get("visible")).intValue();
            st.wearBgGid = ((Number) r.get("wear_bg_gid")).intValue();
            st.unlockedBgMask = ((Number) r.get("unlocked_bg_mask")).intValue();
            st.claimedStageMask = ((Number) r.get("claimed_stage_mask")).intValue();
            String jsonStr = (r.get("source_points_json") != null) ? String.valueOf(r.get("source_points_json")) : "";
            if (!jsonStr.trim().isEmpty()) {
                try {
                    JSONObject obj = JSON.parseObject(jsonStr);
                    if (obj != null && !obj.isEmpty()) {
                        for (String key : obj.keySet()) {
                            st.sourcePoints.put(Integer.parseInt(key), obj.getIntValue(key));
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return st;
    }

    public CosmeticResult queryCosmetic(UserInfo viewer, Long targetUid) {
        long target = (targetUid != null && targetUid > 0L) ? targetUid : viewer.getId();
        boolean isSelf = (target == viewer.getId());
        synchronized (lockFor(target)) {
            CosmeticState st = isSelf ? loadOrCreateCosmetic(target) : loadCosmeticReadOnly(target);
            if (!isSelf && st.visible == 0) {
                return buildCosmeticResult(st, null, false, true, "对方已关闭万象华彩展示");
            }
            return buildCosmeticResult(st, null, true, true, "OK");
        }
    }

    public CosmeticResult claimCosmeticReward(UserInfo user, int stageId) {
        synchronized (lockFor(user.getId())) {
            CosmeticState st = loadOrCreateCosmetic(user.getId());
            int idx = stageId - 101;
            if (idx < 0 || idx >= COSMETIC_STAGE_POINTS.length) {
                return buildCosmeticResult(st, null, true, false, "无效的华彩阶段 stage=" + stageId);
            }
            int need = COSMETIC_STAGE_POINTS[idx];
            if (st.cosmeticPoint < need) {
                return buildCosmeticResult(st, null, true, false, "华彩积分不足，需 " + need + "，当前 " + st.cosmeticPoint);
            }
            int bit = 1 << idx;
            if ((st.claimedStageMask & bit) != 0) {
                return buildCosmeticResult(st, null, true, false, "华彩阶段 #" + stageId + " 奖励已领取");
            }

            List<Reward> rewards = getCosmeticStageRewards(idx + 1);
            // D2 Step 2: Give rewards FIRST
            RewardService.getInstance().giveRewards(user, rewards);

            // D2 Step 3: Persist DB AFTER RewardService succeeds
            st.claimedStageMask |= bit;
            saveCosmetic(st);

            LoggerService.info("[Batch2Gameplay] CosmeticClaim uid={} stage={} rewards={}",
                    user.getId(), stageId, formatRewardSummary(rewards));
            return buildCosmeticResult(st, rewards, true, true,
                    "领取 " + cosmeticStageName(idx + 1) + " 奖励成功！已发放: " + formatRewardSummary(rewards));
        }
    }

    public CosmeticResult switchCosmeticVisible(UserInfo user, boolean visible) {
        synchronized (lockFor(user.getId())) {
            CosmeticState st = loadOrCreateCosmetic(user.getId());
            st.visible = visible ? 1 : 0;
            saveCosmetic(st);
            LoggerService.info("[Batch2Gameplay] CosmeticVisible uid={} visible={}", user.getId(), visible);
            return buildCosmeticResult(st, null, true, true,
                    visible ? "已开启万象华彩他人可见" : "已隐藏万象华彩他人可见");
        }
    }

    public CosmeticResult wearCosmeticProfileBg(UserInfo user, int gid) {
        synchronized (lockFor(user.getId())) {
            CosmeticState st = loadOrCreateCosmetic(user.getId());
            if (gid <= 0) {
                st.wearBgGid = 0;
                saveCosmetic(st);
                LoggerService.info("[Batch2Gameplay] CosmeticWearBg uid={} gid=0 (unequip)", user.getId());
                return buildCosmeticResult(st, null, true, true, "已卸下资料背景");
            }
            int foundIdx = -1;
            for (int i = 0; i < COSMETIC_BG_GIDS.length; i++) {
                if (COSMETIC_BG_GIDS[i] == gid) {
                    foundIdx = i;
                    break;
                }
            }
            if (foundIdx < 0) {
                return buildCosmeticResult(st, null, true, false, "无效的资料背景 gid=" + gid);
            }
            if ((st.unlockedBgMask & (1 << foundIdx)) == 0) {
                return buildCosmeticResult(st, null, true, false, "资料背景 #" + gid + " 尚未解锁");
            }
            st.wearBgGid = gid;
            saveCosmetic(st);
            LoggerService.info("[Batch2Gameplay] CosmeticWearBg uid={} gid={}", user.getId(), gid);
            return buildCosmeticResult(st, null, true, true, "已穿戴资料背景 #" + gid);
        }
    }

    public CosmeticResult addCosmeticPoints(UserInfo user, int delta) {
        synchronized (lockFor(user.getId())) {
            CosmeticState st = loadOrCreateCosmetic(user.getId());
            if (delta <= 0) {
                return buildCosmeticResult(st, null, true, false, "pt 必须为正整数");
            }
            int eff = Math.min(delta, 2000);
            st.cosmeticPoint += eff;
            int curSkinPt = st.sourcePoints.containsKey(2) ? st.sourcePoints.get(2) : 0;
            st.sourcePoints.put(2, curSkinPt + eff);
            if (st.cosmeticPoint >= 250) st.unlockedBgMask |= (1 << 2);
            if (st.cosmeticPoint >= 700) st.unlockedBgMask |= (1 << 3);
            saveCosmetic(st);
            LoggerService.info("[Batch2Gameplay] CosmeticAddPt uid={} delta={} total={}",
                    user.getId(), eff, st.cosmeticPoint);
            return buildCosmeticResult(st, null, true, true,
                    "华彩积分解锁演练 +" + eff + "（当前总华彩值 " + st.cosmeticPoint + "）");
        }
    }

    // ==================== EntryHub Red-Dot Summary ====================

    @SuppressWarnings("unchecked")
    private int countMonthPayRed(MonthPayResult mp) {
        if (mp == null) return 0;
        int red = (mp.freeChestClaimed == 0) ? 1 : 0;
        if (mp.daySchedule != null) {
            for (Map<String, Object> d : mp.daySchedule) {
                Object cc = d.get("canClaim");
                if (Boolean.TRUE.equals(cc)) red++;
            }
        }
        return red;
    }

    private int countTitanPlanRed(TitanPlanResult tp) {
        if (tp == null) return 0;
        int red = (tp.freeClaimed == 0) ? 1 : 0;
        if (tp.days != null) {
            for (Map<String, Object> d : tp.days) {
                Object cc = d.get("canClaim");
                if (Boolean.TRUE.equals(cc)) red++;
            }
        }
        return red;
    }

    public Map<String, Object> buildEntryHub(UserInfo user, MonthPayResult mp, TitanPlanResult tp,
            SevenDayPlanResult sd, ArmsRaceResult ar, RisingSunStoreResult rs, CosmeticResult cos) {
        MonthPayResult effMp = (mp != null) ? mp : Gameplay13885Service.instance.queryMonthPayPanel(user, 0L);
        TitanPlanResult effTp = (tp != null) ? tp : Gameplay13885Service.instance.queryTitanPlan(user, 0L);
        SevenDayPlanResult effSd = (sd != null) ? sd : querySevenDayPlan(user, 0L);
        ArmsRaceResult effAr = (ar != null) ? ar : queryArmsRace(user);
        RisingSunStoreResult effRs = (rs != null) ? rs : queryRisingSunStore(user);
        CosmeticResult effCos = (cos != null) ? cos : queryCosmetic(user, null);

        int redMp = countMonthPayRed(effMp);
        int redTp = countTitanPlanRed(effTp);
        int redSd = effSd.redCount;
        int redAr = effAr.redCount;
        int redRs = effRs.redCount;
        int redCos = effCos.redCount;

        Map<String, Object> hub = new LinkedHashMap<String, Object>();
        hub.put("redCount", redMp + redTp + redSd + redAr + redRs + redCos);
        hub.put("redMonthPay", redMp);
        hub.put("redTitanPlan", redTp);
        hub.put("redSevenDays", redSd);
        hub.put("redArmsRace", redAr);
        hub.put("redRisingSunStore", redRs);
        hub.put("redCosmetic", redCos);
        return hub;
    }

    // ==================== JSON Serialization Packs (100% JsonUtility AOT-safe) ====================

    public Map<String, Object> packSevenDayPlan(SevenDayPlanResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("currentDay", r.currentDay);
        m.put("score", r.score);
        m.put("maxScore", r.maxScore);
        m.put("endTime", r.endTime);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> daysList = new ArrayList<Map<String, Object>>();
        for (SevenDayDayView dv : r.days) {
            Map<String, Object> dm = new LinkedHashMap<String, Object>();
            dm.put("day", dv.day);
            dm.put("unlocked", dv.unlocked);
            dm.put("claimedCount", dv.claimedCount);
            dm.put("totalCount", dv.totalCount);
            List<Map<String, Object>> taskList = new ArrayList<Map<String, Object>>();
            for (SevenDayTaskView tv : dv.tasks) {
                Map<String, Object> tm = new LinkedHashMap<String, Object>();
                tm.put("day", tv.day);
                tm.put("idx", tv.idx);
                tm.put("group", tv.group);
                tm.put("groupText", tv.groupText);
                tm.put("title", tv.title);
                tm.put("progress", tv.progress);
                tm.put("target", tv.target);
                tm.put("completed", tv.completed);
                tm.put("claimed", tv.claimed);
                tm.put("canClaim", tv.canClaim);
                tm.put("summary", tv.summary);
                taskList.add(tm);
            }
            dm.put("tasks", taskList);
            daysList.add(dm);
        }
        m.put("days", daysList);

        List<Map<String, Object>> stageList = new ArrayList<Map<String, Object>>();
        for (SevenDayStageView sv : r.stages) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("idx", sv.idx);
            sm.put("threshold", sv.threshold);
            sm.put("vipLevel", sv.vipLevel);
            sm.put("rewardedBase", sv.rewardedBase);
            sm.put("rewardedVip", sv.rewardedVip);
            sm.put("canClaimBase", sv.canClaimBase);
            sm.put("canClaimVip", sv.canClaimVip);
            sm.put("baseSummary", sv.baseSummary);
            sm.put("vipSummary", sv.vipSummary);
            stageList.add(sm);
        }
        m.put("stages", stageList);

        List<Map<String, Object>> chalList = new ArrayList<Map<String, Object>>();
        for (SevenDayChallengeView cv : r.challenges) {
            Map<String, Object> cm = new LinkedHashMap<String, Object>();
            cm.put("idx", cv.idx);
            cm.put("monsterLevel", cv.monsterLevel);
            cm.put("name", cv.name);
            cm.put("desc", cv.desc);
            cm.put("killed", cv.killed);
            cm.put("claimed", cv.claimed);
            cm.put("canClaim", cv.canClaim);
            cm.put("toX", cv.toX);
            cm.put("toY", cv.toY);
            cm.put("summary", cv.summary);
            chalList.add(cm);
        }
        m.put("challenges", chalList);
        return m;
    }

    public Map<String, Object> packArmsRace(ArmsRaceResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("seasonId", r.seasonId);
        m.put("stageDay", r.stageDay);
        m.put("stageType", r.stageType);
        m.put("stageName", r.stageName);
        m.put("stageScore", r.stageScore);
        m.put("badgeCount", r.badgeCount);
        m.put("stageEndTime", r.stageEndTime);
        m.put("dayEndTime", r.dayEndTime);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> sboxes = new ArrayList<Map<String, Object>>();
        for (ArmsRaceBoxView bv : r.scoreBoxes) {
            Map<String, Object> bm = new LinkedHashMap<String, Object>();
            bm.put("id", bv.id);
            bm.put("score", bv.threshold);
            bm.put("badgeReward", bv.badgeReward);
            bm.put("state", bv.state);
            bm.put("summary", bv.summary);
            sboxes.add(bm);
        }
        m.put("scoreBoxes", sboxes);

        List<Map<String, Object>> bboxes = new ArrayList<Map<String, Object>>();
        for (ArmsRaceBoxView bv : r.badgeBoxes) {
            Map<String, Object> bm = new LinkedHashMap<String, Object>();
            bm.put("threshold", bv.threshold);
            bm.put("state", bv.state);
            bm.put("summary", bv.summary);
            bboxes.add(bm);
        }
        m.put("badgeBoxes", bboxes);

        List<Map<String, Object>> tlist = new ArrayList<Map<String, Object>>();
        for (ArmsRaceTaskView tv : r.tasks) {
            Map<String, Object> tm = new LinkedHashMap<String, Object>();
            tm.put("id", tv.id);
            tm.put("title", tv.title);
            tm.put("score", tv.score);
            tm.put("desc", tv.desc);
            tlist.add(tm);
        }
        m.put("tasks", tlist);

        List<Map<String, Object>> slist = new ArrayList<Map<String, Object>>();
        for (ArmsRaceScheView sv : r.schedule) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("day", sv.day);
            sm.put("type", sv.type);
            sm.put("name", sv.name);
            sm.put("startTime", sv.startTime);
            sm.put("endTime", sv.endTime);
            sm.put("isCurrent", sv.current);
            slist.add(sm);
        }
        m.put("schedule", slist);
        return m;
    }

    public Map<String, Object> packRisingSunStore(RisingSunStoreResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("curGroup", r.curGroup);
        m.put("needChange", r.needChange);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> glist = new ArrayList<Map<String, Object>>();
        for (RisingSunGroupView gv : r.groups) {
            Map<String, Object> gm = new LinkedHashMap<String, Object>();
            gm.put("groupType", gv.groupType);
            gm.put("title", gv.title);
            gm.put("hasFree", gv.hasFree);
            gm.put("boughtCount", gv.boughtCount);
            gm.put("totalCount", gv.totalCount);
            glist.add(gm);
        }
        m.put("groups", glist);

        List<Map<String, Object>> ilist = new ArrayList<Map<String, Object>>();
        for (RisingSunItemView iv : r.items) {
            Map<String, Object> im = new LinkedHashMap<String, Object>();
            im.put("groupType", iv.groupType);
            im.put("giftId", iv.giftId);
            im.put("title", iv.title);
            im.put("isFree", iv.isFree);
            im.put("priceMojo", iv.priceMojo);
            im.put("bought", iv.bought);
            im.put("locked", iv.locked);
            im.put("canTake", iv.canTake);
            im.put("summary", iv.summary);
            ilist.add(im);
        }
        m.put("items", ilist);
        return m;
    }

    public Map<String, Object> packCosmetic(CosmeticResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("cosmeticPoint", r.cosmeticPoint);
        m.put("cosmeticLevel", r.cosmeticLevel);
        m.put("visible", r.visible);
        m.put("rewardRedPoint", r.rewardRedPoint);
        m.put("wearBgGid", r.wearBgGid);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> mlist = new ArrayList<Map<String, Object>>();
        for (CosmeticModuleView mv : r.modules) {
            Map<String, Object> mm = new LinkedHashMap<String, Object>();
            mm.put("sourceType", mv.sourceType);
            mm.put("name", mv.name);
            mm.put("point", mv.point);
            mm.put("maxPoint", mv.maxPoint);
            mlist.add(mm);
        }
        m.put("modules", mlist);

        List<Map<String, Object>> slist = new ArrayList<Map<String, Object>>();
        for (CosmeticStageView sv : r.stages) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("stageId", sv.stageId);
            sm.put("level", sv.level);
            sm.put("name", sv.name);
            sm.put("needPoint", sv.needPoint);
            sm.put("state", sv.state);
            sm.put("summary", sv.summary);
            slist.add(sm);
        }
        m.put("stages", slist);

        List<Map<String, Object>> blist = new ArrayList<Map<String, Object>>();
        for (CosmeticBgView bv : r.profileBgs) {
            Map<String, Object> bm = new LinkedHashMap<String, Object>();
            bm.put("gid", bv.gid);
            bm.put("name", bv.name);
            bm.put("unlocked", bv.unlocked);
            bm.put("wearing", bv.wearing);
            bm.put("unlockDesc", bv.unlockDesc);
            blist.add(bm);
        }
        m.put("profileBgs", blist);
        return m;
    }
}
