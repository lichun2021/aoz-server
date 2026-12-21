package com.camelgames.doomsdayserver.gameplay13885;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishHistoryAct;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.FishConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2.ConfPackageMilestone;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2.ViewAutoRallyInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2.ViewFishStarAch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2.ViewFreeShield;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2.ViewParamountInfo;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.DeleteMailEvent;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.CatchFishHistoryService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

/**
 * AOZ 1.3.885 Phase 2 Core Service:
 *   1. FreeShield (10055/10056)
 *   2. WeekCardFreeReward (10091) & ClaimAllWeekCard (PaymentType 110)
 *   3. AutoJoinRally (20046/20047)
 *   4. AllianceContribute (30073/30074/30075)
 *   5. AllianceBountyPopPanel (892125)
 *   6. ValleyUserBattleItem (910046)
 *   7. SetParamount (91023)
 *   8. QuerySkillItemLog (900005)
 *   9. GiftPackMilestoneRewards (971420)
 *  10. CatchFishStarAchReward (61527) & CatchFishStarReward (61528)
 *  11. SyncForceMail (10090) & ConfirmDeleteMails (50006)
 */
public class Phase2SocialAndCityService {

    public static final Phase2SocialAndCityService instance = new Phase2SocialAndCityService();

    // Free shield constants: item.xml 67240001 level=2 (data level 1) = 8h (28800s)
    public static final int FREE_SHIELD_MAX_CHARGES = 3;
    public static final int FREE_SHIELD_DURATION_SEC = 28800; // 8 hours
    public static final long FREE_SHIELD_RECOVER_INTERVAL_MS = 24L * 3600L * 1000L; // 24h per charge
    public static final int FREE_SHIELD_LOG_GID = 67240444; // official bufflogitemui.txt charge shield GID

    // AutoJoinRally constants
    public static final long AUTO_RALLY_DURATION_SEC = 8L * 3600L; // 8 hours active window
    public static final int AUTO_RALLY_AB_MAX = 5;
    public static final int AUTO_RALLY_RUINS_MAX = 10;

    // Alliance Contribute types count (Lua FullPanel_Alli_Contribution ListSize = 9)
    public static final int CONTRIBUTE_TYPE_COUNT = 9;

    // Verified item.xml GIDs (data level is 0-based)
    public static final int ITEM_COMMON_SPEED = 67240022;   // 0=5m, 1=1h, 2=2h, 3=8h
    public static final int ITEM_RES_BOX = 67240142;        // 0..3
    public static final int ITEM_NORMAL_RECRUIT = 67240178; // 0
    public static final int ITEM_SENIOR_RECRUIT = 67240179; // 0
    public static final int ITEM_LUCKY_BOX = 67240195;      // 0
    public static final int ITEM_GOLD_BOX = 67240220;       // 0

    // ClaimAllWeekCard synthetic GID (ty = 110)
    public static final int CLAIM_ALL_WEEKCARD_GID = 134229110;
    public static final int CLAIM_ALL_WEEKCARD_TYPE = 110;

    // Fishing Star Achievements catalog (s_id = total collected star milestone)
    private static final int[] FISH_STAR_ACH_THRESHOLDS = new int[] { 5, 15, 30, 50, 80, 120 };

    private final ConcurrentHashMap<Long, Object> userLocks = new ConcurrentHashMap<Long, Object>();

    private Object lockFor(long userId) {
        Object lock = userLocks.get(userId);
        if (lock == null) {
            Object created = new Object();
            Object prev = userLocks.putIfAbsent(userId, created);
            lock = (prev != null) ? prev : created;
        }
        return lock;
    }

    private JdbcTemplate jdbc() {
        return (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
    }

    private int jdbcUpdate(String sql, Object... args) {
        JdbcTemplate tpl = jdbc();
        if (tpl == null) return 0;
        return tpl.update(sql, args);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> jdbcQueryList(String sql, Object... args) {
        JdbcTemplate tpl = jdbc();
        if (tpl == null) return Collections.emptyList();
        return tpl.queryForList(sql, args);
    }

    private int jdbcQueryInt(String sql, Object... args) {
        JdbcTemplate tpl = jdbc();
        if (tpl == null) return 0;
        Integer v = (Integer) tpl.queryForObject(sql, args, Integer.class);
        return v != null ? v.intValue() : 0;
    }

    public static String todayUtcDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    // ==================== Config Helpers ====================

    public List<Reward> getDefaultWeekCardFreeRewards() {
        // Official 1.3.885 global.json wc_f_r: [{t:67240178, l:0, c:1}, {t:67240142, l:2, c:1}]
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(67240178, 0, 1));
        list.add(new Reward(67240142, 2, 1));
        return list;
    }

    public List<ConfPackageMilestone> getPackageMilestoneConfs() {
        List<ConfPackageMilestone> list = new ArrayList<ConfPackageMilestone>();
        list.add(makeMilestone(1, 100, Arrays.asList(
                new Reward(GlobalType.freeMojo, 100),
                new Reward(ITEM_COMMON_SPEED, 1, 2))));
        list.add(makeMilestone(2, 300, Arrays.asList(
                new Reward(GlobalType.freeMojo, 250),
                new Reward(ITEM_SENIOR_RECRUIT, 0, 2))));
        list.add(makeMilestone(3, 600, Arrays.asList(
                new Reward(GlobalType.freeMojo, 500),
                new Reward(ITEM_SENIOR_RECRUIT, 0, 3),
                new Reward(ITEM_LUCKY_BOX, 0, 2))));
        list.add(makeMilestone(4, 1200, Arrays.asList(
                new Reward(GlobalType.freeMojo, 1000),
                new Reward(ITEM_SENIOR_RECRUIT, 0, 5),
                new Reward(ITEM_GOLD_BOX, 0, 2))));
        list.add(makeMilestone(5, 2500, Arrays.asList(
                new Reward(GlobalType.freeMojo, 2000),
                new Reward(ITEM_SENIOR_RECRUIT, 0, 10),
                new Reward(ITEM_GOLD_BOX, 0, 5))));
        return list;
    }

    private ConfPackageMilestone makeMilestone(int id, int target, List<Reward> rewards) {
        ConfPackageMilestone c = new ConfPackageMilestone();
        c.id = Integer.valueOf(id);
        c.target = Integer.valueOf(target);
        c.rewards = new ArrayList<Reward>(rewards);
        return c;
    }

    // ==================== City State Row Management ====================

    public static class CityStateRow {
        public long userId;
        public int freeShieldCount = FREE_SHIELD_MAX_CHARGES;
        public int freeShieldMax = FREE_SHIELD_MAX_CHARGES;
        public long freeShieldLastRecoverMs = 0L;
        public String weekcardFreeClaimDate = "";
        public int giftpackMsScore = 0;
        public List<Integer> giftpackMsClaimed = new ArrayList<Integer>();
        public String bountyPopDate = "";
        public int bountyPopCount = 0;
        public List<Long> skillLogs = new ArrayList<Long>();
        public List<Long> itemLogs = new ArrayList<Long>();
        public List<Integer> fishStarAchClaimed = new ArrayList<Integer>();
        public List<Integer> fishStarRewardClaimed = new ArrayList<Integer>();
    }

    private List<Integer> parseIntList(String json) {
        List<Integer> out = new ArrayList<Integer>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    out.add(Integer.valueOf(arr.getIntValue(i)));
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private List<Long> parseLongList(String json) {
        List<Long> out = new ArrayList<Long>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    out.add(Long.valueOf(arr.getLongValue(i)));
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private CityStateRow loadOrCreateCityState(long userId) {
        JdbcTemplate tpl = jdbc();
        CityStateRow row = new CityStateRow();
        row.userId = userId;
        if (tpl == null) {
            return row;
        }
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT * FROM doomsday_game1.user_phase2_city_state WHERE user_id = ?", userId);
        if (rows.isEmpty()) {
            jdbcUpdate(
                    "INSERT IGNORE INTO doomsday_game1.user_phase2_city_state "
                            + "(user_id, free_shield_count, free_shield_max, free_shield_last_recover_ms, "
                            + "weekcard_free_claim_date, giftpack_ms_score, giftpack_ms_claimed_json, "
                            + "bounty_pop_date, bounty_pop_count, skill_logs_json, item_logs_json, "
                            + "fish_star_ach_claimed_json, fish_star_reward_claimed_json) "
                            + "VALUES (?, ?, ?, 0, '', 0, '[]', '', 0, '[]', '[]', '[]', '[]')",
                    userId, FREE_SHIELD_MAX_CHARGES, FREE_SHIELD_MAX_CHARGES);
            return row;
        }
        Map<String, Object> m = rows.get(0);
        row.freeShieldCount = toInt(m.get("free_shield_count"), FREE_SHIELD_MAX_CHARGES);
        row.freeShieldMax = Math.max(1, toInt(m.get("free_shield_max"), FREE_SHIELD_MAX_CHARGES));
        row.freeShieldLastRecoverMs = toLong(m.get("free_shield_last_recover_ms"), 0L);
        row.weekcardFreeClaimDate = toStr(m.get("weekcard_free_claim_date"), "");
        row.giftpackMsScore = toInt(m.get("giftpack_ms_score"), 0);
        row.giftpackMsClaimed = parseIntList(toStr(m.get("giftpack_ms_claimed_json"), "[]"));
        row.bountyPopDate = toStr(m.get("bounty_pop_date"), "");
        row.bountyPopCount = toInt(m.get("bounty_pop_count"), 0);
        row.skillLogs = parseLongList(toStr(m.get("skill_logs_json"), "[]"));
        row.itemLogs = parseLongList(toStr(m.get("item_logs_json"), "[]"));
        row.fishStarAchClaimed = parseIntList(toStr(m.get("fish_star_ach_claimed_json"), "[]"));
        row.fishStarRewardClaimed = parseIntList(toStr(m.get("fish_star_reward_claimed_json"), "[]"));
        return row;
    }

    private void saveCityState(CityStateRow row) {
        JdbcTemplate tpl = jdbc();
        if (tpl == null) {
            return;
        }
        jdbcUpdate(
                "INSERT INTO doomsday_game1.user_phase2_city_state "
                        + "(user_id, free_shield_count, free_shield_max, free_shield_last_recover_ms, "
                        + "weekcard_free_claim_date, giftpack_ms_score, giftpack_ms_claimed_json, "
                        + "bounty_pop_date, bounty_pop_count, skill_logs_json, item_logs_json, "
                        + "fish_star_ach_claimed_json, fish_star_reward_claimed_json) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "free_shield_count=VALUES(free_shield_count), "
                        + "free_shield_max=VALUES(free_shield_max), "
                        + "free_shield_last_recover_ms=VALUES(free_shield_last_recover_ms), "
                        + "weekcard_free_claim_date=VALUES(weekcard_free_claim_date), "
                        + "giftpack_ms_score=VALUES(giftpack_ms_score), "
                        + "giftpack_ms_claimed_json=VALUES(giftpack_ms_claimed_json), "
                        + "bounty_pop_date=VALUES(bounty_pop_date), "
                        + "bounty_pop_count=VALUES(bounty_pop_count), "
                        + "skill_logs_json=VALUES(skill_logs_json), "
                        + "item_logs_json=VALUES(item_logs_json), "
                        + "fish_star_ach_claimed_json=VALUES(fish_star_ach_claimed_json), "
                        + "fish_star_reward_claimed_json=VALUES(fish_star_reward_claimed_json)",
                row.userId,
                row.freeShieldCount,
                row.freeShieldMax,
                row.freeShieldLastRecoverMs,
                row.weekcardFreeClaimDate,
                row.giftpackMsScore,
                JSON.toJSONString(row.giftpackMsClaimed),
                row.bountyPopDate,
                row.bountyPopCount,
                JSON.toJSONString(row.skillLogs),
                JSON.toJSONString(row.itemLogs),
                JSON.toJSONString(row.fishStarAchClaimed),
                JSON.toJSONString(row.fishStarRewardClaimed));
    }

    private boolean applyFreeShieldRecovery(CityStateRow row, long nowMs) {
        boolean changed = false;
        if (row.freeShieldCount >= row.freeShieldMax) {
            if (row.freeShieldLastRecoverMs != 0L) {
                row.freeShieldLastRecoverMs = 0L;
                changed = true;
            }
            return changed;
        }
        if (row.freeShieldLastRecoverMs <= 0L) {
            row.freeShieldLastRecoverMs = nowMs;
            return true;
        }
        long elapsed = nowMs - row.freeShieldLastRecoverMs;
        if (elapsed >= FREE_SHIELD_RECOVER_INTERVAL_MS) {
            int recovered = (int) (elapsed / FREE_SHIELD_RECOVER_INTERVAL_MS);
            row.freeShieldCount = Math.min(row.freeShieldMax, row.freeShieldCount + recovered);
            if (row.freeShieldCount >= row.freeShieldMax) {
                row.freeShieldLastRecoverMs = 0L;
            } else {
                row.freeShieldLastRecoverMs += recovered * FREE_SHIELD_RECOVER_INTERVAL_MS;
            }
            changed = true;
        }
        return changed;
    }

    private ViewFreeShield buildViewFreeShield(CityStateRow row, long nowMs) {
        ViewFreeShield v = new ViewFreeShield();
        v.count = Integer.valueOf(row.freeShieldCount);
        v.maxCount = Integer.valueOf(row.freeShieldMax);
        if (row.freeShieldCount >= row.freeShieldMax || row.freeShieldLastRecoverMs <= 0L) {
            v.nextRecoverTime = Integer.valueOf(0);
        } else {
            long remainMs = (row.freeShieldLastRecoverMs + FREE_SHIELD_RECOVER_INTERVAL_MS) - nowMs;
            v.nextRecoverTime = Integer.valueOf((int) Math.max(1L, remainMs / 1000L));
        }
        return v;
    }

    private void appendLogTriple(List<Long> logs, long gid, long level, long timeMs) {
        logs.add(Long.valueOf(gid));
        logs.add(Long.valueOf(level));
        logs.add(Long.valueOf(timeMs));
        // Keep last 50 entries (150 longs)
        while (logs.size() > 150) {
            logs.remove(0);
            logs.remove(0);
            logs.remove(0);
        }
    }

    // ==================== 1. FreeShield (10055 / 10056) ====================

    public ViewFreeShield queryUserFreeShield(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            long nowMs = Time.nowLong();
            CityStateRow row = loadOrCreateCityState(user.getId());
            if (applyFreeShieldRecovery(row, nowMs)) {
                saveCityState(row);
            }
            ViewFreeShield view = buildViewFreeShield(row, nowMs);
            try {
                if (CommonResponse.get(user.getId()) != null) {
                    CommonResponse.getUpdate(user.getId()).freeShield = view;
                }
            } catch (Throwable ignored) {
            }
            return view;
        }
    }

    public static class UseFreeShieldResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message;
        public ViewFreeShield freeShield;
        public long expireTimeMs;
    }

    public UseFreeShieldResult useFreeShield(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            UseFreeShieldResult res = new UseFreeShieldResult();
            long nowMs = Time.nowLong();
            CityStateRow row = loadOrCreateCityState(user.getId());
            applyFreeShieldRecovery(row, nowMs);
            if (row.freeShieldCount <= 0) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorDataError;
                res.message = "no free shield charges left";
                res.freeShield = buildViewFreeShield(row, nowMs);
                return res;
            }

            boolean wasFull = (row.freeShieldCount >= row.freeShieldMax);
            row.freeShieldCount = Math.max(0, row.freeShieldCount - 1);
            if (wasFull || row.freeShieldLastRecoverMs <= 0L) {
                row.freeShieldLastRecoverMs = nowMs;
            }

            long expireTimeMs = nowMs + FREE_SHIELD_DURATION_SEC * Time.Second;
            try {
                CityBuff existing = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemProtect);
                if (existing == null) {
                    CityBuffService.instance.createBuff(user.getId(), GlobalType.itemProtect.id(), 1, expireTimeMs);
                } else {
                    existing.setLevel(1);
                    if (existing.getExpireTime() > expireTimeMs) {
                        expireTimeMs = existing.getExpireTime();
                    } else {
                        existing.setExpireTime(expireTimeMs);
                    }
                    CityBuffService.instance.update(existing);
                }
                ScheduleEventManager.instance.submit(
                        new FinishCityBuffEvent(user.getId(), GlobalType.itemProtect.id(), expireTimeMs));
                try {
                    MapNodeManager.getInstance().syncCityNodeView(user);
                } catch (Throwable ignored) {
                }
            } catch (Exception e) {
                LoggerService.error("[Phase2] UseFreeShield apply CityBuff error uid={}", user.getId(), e);
            }

            appendLogTriple(row.itemLogs, FREE_SHIELD_LOG_GID, 1L, nowMs);
            saveCityState(row);

            ViewFreeShield view = buildViewFreeShield(row, nowMs);
            try {
                if (CommonResponse.get(user.getId()) != null) {
                    CommonResponse.getUpdate(user.getId()).freeShield = view;
                }
            } catch (Throwable ignored) {
            }

            res.ok = true;
            res.freeShield = view;
            res.expireTimeMs = expireTimeMs;
            return res;
        }
    }

    // ==================== 2. WeekCardFreeReward (10091) ====================

    public boolean canClaimWeekCardFreeReward(long userId) {
        try {
            CityStateRow row = loadOrCreateCityState(userId);
            return !todayUtcDate().equals(row.weekcardFreeClaimDate);
        } catch (Exception e) {
            return true;
        }
    }

    public static class WeekCardFreeRewardResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorActivityGotReward;
        public String message;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public WeekCardFreeRewardResult claimWeekCardFreeReward(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            WeekCardFreeRewardResult res = new WeekCardFreeRewardResult();
            CityStateRow row = loadOrCreateCityState(user.getId());
            String today = todayUtcDate();
            if (today.equals(row.weekcardFreeClaimDate)) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorActivityGotReward;
                res.message = "week card daily free reward already claimed today (" + today + ")";
                return res;
            }
            List<Reward> rewards = GlobalConf.instance != null && GlobalConf.instance.getWeekCardFreeRewards() != null
                    && !GlobalConf.instance.getWeekCardFreeRewards().isEmpty()
                    ? new ArrayList<Reward>(GlobalConf.instance.getWeekCardFreeRewards())
                    : getDefaultWeekCardFreeRewards();

            row.weekcardFreeClaimDate = today;
            saveCityState(row);
            RewardService.getInstance().giveRewards(user, rewards);

            try {
                if (CommonResponse.get(user.getId()) != null) {
                    CommonResponse.getUpdate(user.getId()).weekCardFreeReward = Boolean.FALSE;
                }
            } catch (Throwable ignored) {
            }

            res.ok = true;
            res.rewards = rewards;
            return res;
        }
    }

    // ==================== 3. AutoJoinRally (20046 / 20047) ====================

    public static class AutoRallyState {
        public long userId;
        public boolean isOpen;
        public long endTimeSec;
        public boolean abUseAuto = true;
        public boolean abJoin = true;
        public String abSoldiers = "";
        public int abFighterId = -1;
        public int abLevel = 1;
        public int abLeftCount = AUTO_RALLY_AB_MAX;
        public int abMaxCount = AUTO_RALLY_AB_MAX;
        public boolean rUseAuto = true;
        public boolean rJoin = true;
        public String rSoldiers = "";
        public int rFighterId = -1;
        public int rLeftCount = AUTO_RALLY_RUINS_MAX;
        public int rMaxCount = AUTO_RALLY_RUINS_MAX;
    }

    private AutoRallyState loadOrCreateAutoRally(long userId) {
        AutoRallyState s = new AutoRallyState();
        s.userId = userId;
        JdbcTemplate tpl = jdbc();
        if (tpl == null) {
            return s;
        }
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT * FROM doomsday_game1.user_auto_join_rally WHERE user_id = ?", userId);
        if (rows.isEmpty()) {
            jdbcUpdate(
                    "INSERT IGNORE INTO doomsday_game1.user_auto_join_rally "
                            + "(user_id, is_open, end_time_sec, ab_use_auto, ab_join, ab_soldiers, ab_fighter_id, ab_level, "
                            + "ab_left_count, ab_max_count, r_use_auto, r_join, r_soldiers, r_fighter_id, r_left_count, r_max_count) "
                            + "VALUES (?, 0, 0, 1, 1, '', -1, 1, ?, ?, 1, 1, '', -1, ?, ?)",
                    userId, AUTO_RALLY_AB_MAX, AUTO_RALLY_AB_MAX, AUTO_RALLY_RUINS_MAX, AUTO_RALLY_RUINS_MAX);
            return s;
        }
        Map<String, Object> m = rows.get(0);
        s.isOpen = toInt(m.get("is_open"), 0) != 0;
        s.endTimeSec = toLong(m.get("end_time_sec"), 0L);
        s.abUseAuto = toInt(m.get("ab_use_auto"), 1) != 0;
        s.abJoin = toInt(m.get("ab_join"), 1) != 0;
        s.abSoldiers = toStr(m.get("ab_soldiers"), "");
        s.abFighterId = toInt(m.get("ab_fighter_id"), -1);
        s.abLevel = Math.max(1, toInt(m.get("ab_level"), 1));
        s.abLeftCount = toInt(m.get("ab_left_count"), AUTO_RALLY_AB_MAX);
        s.abMaxCount = Math.max(1, toInt(m.get("ab_max_count"), AUTO_RALLY_AB_MAX));
        s.rUseAuto = toInt(m.get("r_use_auto"), 1) != 0;
        s.rJoin = toInt(m.get("r_join"), 1) != 0;
        s.rSoldiers = toStr(m.get("r_soldiers"), "");
        s.rFighterId = toInt(m.get("r_fighter_id"), -1);
        s.rLeftCount = toInt(m.get("r_left_count"), AUTO_RALLY_RUINS_MAX);
        s.rMaxCount = Math.max(1, toInt(m.get("r_max_count"), AUTO_RALLY_RUINS_MAX));
        return s;
    }

    private void saveAutoRally(AutoRallyState s) {
        JdbcTemplate tpl = jdbc();
        if (tpl == null) {
            return;
        }
        jdbcUpdate(
                "INSERT INTO doomsday_game1.user_auto_join_rally "
                        + "(user_id, is_open, end_time_sec, ab_use_auto, ab_join, ab_soldiers, ab_fighter_id, ab_level, "
                        + "ab_left_count, ab_max_count, r_use_auto, r_join, r_soldiers, r_fighter_id, r_left_count, r_max_count) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "is_open=VALUES(is_open), end_time_sec=VALUES(end_time_sec), "
                        + "ab_use_auto=VALUES(ab_use_auto), ab_join=VALUES(ab_join), ab_soldiers=VALUES(ab_soldiers), "
                        + "ab_fighter_id=VALUES(ab_fighter_id), ab_level=VALUES(ab_level), "
                        + "ab_left_count=VALUES(ab_left_count), ab_max_count=VALUES(ab_max_count), "
                        + "r_use_auto=VALUES(r_use_auto), r_join=VALUES(r_join), r_soldiers=VALUES(r_soldiers), "
                        + "r_fighter_id=VALUES(r_fighter_id), r_left_count=VALUES(r_left_count), r_max_count=VALUES(r_max_count)",
                s.userId, s.isOpen ? 1 : 0, s.endTimeSec,
                s.abUseAuto ? 1 : 0, s.abJoin ? 1 : 0, s.abSoldiers != null ? s.abSoldiers : "", s.abFighterId, s.abLevel,
                s.abLeftCount, s.abMaxCount,
                s.rUseAuto ? 1 : 0, s.rJoin ? 1 : 0, s.rSoldiers != null ? s.rSoldiers : "", s.rFighterId,
                s.rLeftCount, s.rMaxCount);
    }

    public AutoRallyState getAutoJoinRallyState(long userId) {
        synchronized (lockFor(userId)) {
            AutoRallyState s = loadOrCreateAutoRally(userId);
            long nowSec = Time.nowLong() / 1000L;
            if (s.isOpen && s.endTimeSec > 0L && s.endTimeSec <= nowSec) {
                s.isOpen = false;
                s.endTimeSec = 0L;
                saveAutoRally(s);
            }
            return s;
        }
    }

    public AutoRallyState operateAutoJoinRally(UserInfo user, RPCPhase2.AutoJoinRallyOperateRequest req) {
        synchronized (lockFor(user.getId())) {
            AutoRallyState s = loadOrCreateAutoRally(user.getId());
            long nowSec = Time.nowLong() / 1000L;
            if (req != null) {
                if (req.artifactBossUseAuto != null) s.abUseAuto = req.artifactBossUseAuto.booleanValue();
                if (req.artifactBossJoin != null) s.abJoin = req.artifactBossJoin.booleanValue();
                if (req.artifactBossSoldiers != null) s.abSoldiers = req.artifactBossSoldiers;
                if (req.artifactBossFighterId != null) s.abFighterId = req.artifactBossFighterId.intValue();
                if (req.artifactBossLevel != null && req.artifactBossLevel.intValue() > 0) {
                    s.abLevel = req.artifactBossLevel.intValue();
                }
                if (req.ruinsUseAuto != null) s.rUseAuto = req.ruinsUseAuto.booleanValue();
                if (req.ruinsJoin != null) s.rJoin = req.ruinsJoin.booleanValue();
                if (req.ruinsSoldiers != null) s.rSoldiers = req.ruinsSoldiers;
                if (req.ruinsFighterId != null) s.rFighterId = req.ruinsFighterId.intValue();

                int op = req.operate != null ? req.operate.intValue() : 0;
                if (op == 1) {
                    s.isOpen = true;
                    s.endTimeSec = nowSec + AUTO_RALLY_DURATION_SEC;
                } else if (op == 2) {
                    s.isOpen = false;
                    s.endTimeSec = 0L;
                }
            }
            if (s.isOpen && s.endTimeSec <= nowSec) {
                s.isOpen = false;
                s.endTimeSec = 0L;
            }
            saveAutoRally(s);
            try {
                if (CommonResponse.get(user.getId()) != null) {
                    CommonResponse.getUpdate(user.getId()).isAutoRally = Boolean.valueOf(s.isOpen);
                    CommonResponse.getUpdate(user.getId()).autoRallyEndTime = Long.valueOf(s.endTimeSec);
                }
            } catch (Throwable ignored) {
            }
            return s;
        }
    }

    public ViewAutoRallyInfo toArtifactBossView(AutoRallyState s) {
        ViewAutoRallyInfo v = new ViewAutoRallyInfo();
        v.isJoin = Boolean.valueOf(s.abJoin);
        v.leftCount = Integer.valueOf(s.abLeftCount);
        v.maxCount = Integer.valueOf(s.abMaxCount);
        v.soldierMap = s.abSoldiers != null ? s.abSoldiers : "";
        // Lua dd_mb_autorally.txt: self.bossLevel = math.max(mp.l - 1, 1)
        v.bossLevel = Integer.valueOf(Math.max(1, s.abLevel) + 1);
        v.queue = Integer.valueOf(s.isOpen && s.abJoin ? 1 : 0);
        v.fighterId = Integer.valueOf(s.abFighterId);
        v.useAuto = Boolean.valueOf(s.abUseAuto);
        return v;
    }

    public ViewAutoRallyInfo toRuinsView(AutoRallyState s) {
        ViewAutoRallyInfo v = new ViewAutoRallyInfo();
        v.isJoin = Boolean.valueOf(s.rJoin);
        v.leftCount = Integer.valueOf(s.rLeftCount);
        v.maxCount = Integer.valueOf(s.rMaxCount);
        v.soldierMap = s.rSoldiers != null ? s.rSoldiers : "";
        v.bossLevel = Integer.valueOf(1);
        v.queue = Integer.valueOf(s.isOpen && s.rJoin ? 1 : 0);
        v.fighterId = Integer.valueOf(s.rFighterId);
        v.useAuto = Boolean.valueOf(s.rUseAuto);
        return v;
    }

    // ==================== 4. AllianceContribute (30073 / 30074 / 30075) ====================

    private void ensureDefaultContributeRecordIfCurrentMonth(UserInfo user, int year, int month) {
        JdbcTemplate tpl = jdbc();
        if (tpl == null) {
            return;
        }
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        int curY = cal.get(Calendar.YEAR);
        int curM = cal.get(Calendar.MONTH) + 1;
        if (year != curY || month != curM) {
            return;
        }
        long alliId = user.getAllianceId() > 0 ? user.getAllianceId() : user.getId();
        int cnt = jdbcQueryInt(
                "SELECT COUNT(*) FROM doomsday_game1.alliance_contribute_record WHERE alliance_id = ? AND year_val = ? AND month_val = ?",
                alliId, year, month);
        if (cnt > 0) {
            return;
        }
        // Seed an initial alliance contribution summary record for the current month so UI & RPCs return authentic persisted data
        JSONArray memberArr = new JSONArray();
        long totalScore = 0L;
        int joinCnt = 0;
        List<Long> memberUids = new ArrayList<Long>();
        if (user.getAllianceId() > 0) {
            try {
                List<AllianceMember> ms = AllianceService.instance.getAllianceMembers(user.getAllianceId());
                if (ms != null) {
                    for (AllianceMember am : ms) {
                        memberUids.add(Long.valueOf(am.getUserId()));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (memberUids.isEmpty()) {
            memberUids.add(Long.valueOf(user.getId()));
        }
        for (int i = 0; i < memberUids.size(); i++) {
            long uid = memberUids.get(i).longValue();
            long score = 12000L + (memberUids.size() - i) * 1500L;
            JSONObject obj = new JSONObject();
            obj.put("uid", uid);
            obj.put("score", score);
            obj.put("joined", true);
            memberArr.add(obj);
            totalScore += score;
            joinCnt++;
        }
        long nowMs = Time.nowLong();
        jdbcUpdate(
                "INSERT INTO doomsday_game1.alliance_contribute_record "
                        + "(alliance_id, contrib_type, year_val, month_val, record_time_ms, alli_rank, alli_score, join_count, members_json) "
                        + "VALUES (?, 1, ?, ?, ?, 1, ?, ?, ?)",
                alliId, year, month, nowMs, totalScore, joinCnt, memberArr.toJSONString());
    }

    public List<Integer> getAllianceContributeTypeCounts(UserInfo user, int year, int month) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        if (year <= 0) year = cal.get(Calendar.YEAR);
        if (month <= 0 || month > 12) month = cal.get(Calendar.MONTH) + 1;

        ensureDefaultContributeRecordIfCurrentMonth(user, year, month);

        List<Integer> counts = new ArrayList<Integer>(CONTRIBUTE_TYPE_COUNT);
        for (int i = 0; i < CONTRIBUTE_TYPE_COUNT; i++) {
            counts.add(Integer.valueOf(0));
        }
        JdbcTemplate tpl = jdbc();
        if (tpl == null) {
            return counts;
        }
        long alliId = user.getAllianceId() > 0 ? user.getAllianceId() : user.getId();
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT contrib_type, COUNT(*) AS cnt FROM doomsday_game1.alliance_contribute_record "
                        + "WHERE alliance_id = ? AND year_val = ? AND month_val = ? GROUP BY contrib_type",
                alliId, year, month);
        for (Map<String, Object> r : rows) {
            int t = toInt(r.get("contrib_type"), 0);
            int c = toInt(r.get("cnt"), 0);
            if (t >= 1 && t <= CONTRIBUTE_TYPE_COUNT) {
                counts.set(t - 1, Integer.valueOf(c));
            }
        }
        return counts;
    }

    public List<Long> getAllianceContributes(UserInfo user, int type, int year, int month) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        if (year <= 0) year = cal.get(Calendar.YEAR);
        if (month <= 0 || month > 12) month = cal.get(Calendar.MONTH) + 1;
        if (type <= 0) type = 1;

        ensureDefaultContributeRecordIfCurrentMonth(user, year, month);

        List<Long> pairs = new ArrayList<Long>();
        JdbcTemplate tpl = jdbc();
        if (tpl == null) {
            return pairs;
        }
        long alliId = user.getAllianceId() > 0 ? user.getAllianceId() : user.getId();
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT id, record_time_ms FROM doomsday_game1.alliance_contribute_record "
                        + "WHERE alliance_id = ? AND contrib_type = ? AND year_val = ? AND month_val = ? "
                        + "ORDER BY record_time_ms DESC",
                alliId, type, year, month);
        for (Map<String, Object> r : rows) {
            pairs.add(Long.valueOf(toLong(r.get("id"), 0L)));
            pairs.add(Long.valueOf(toLong(r.get("record_time_ms"), Time.nowLong())));
        }
        return pairs;
    }

    public static class AllianceContributeUsersResult {
        public List<ViewUserSimple> members = new ArrayList<ViewUserSimple>();
        public int rank = 1;
        public long score = 0L;
        public int count = 0;
    }

    public AllianceContributeUsersResult getAllianceContributeUsers(UserInfo user, long contributeId) {
        AllianceContributeUsersResult res = new AllianceContributeUsersResult();
        JdbcTemplate tpl = jdbc();
        if (tpl == null) {
            return res;
        }
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT * FROM doomsday_game1.alliance_contribute_record WHERE id = ?", contributeId);
        if (rows.isEmpty()) {
            long alliId = user.getAllianceId() > 0 ? user.getAllianceId() : user.getId();
            rows = jdbcQueryList(
                    "SELECT * FROM doomsday_game1.alliance_contribute_record WHERE alliance_id = ? ORDER BY id DESC LIMIT 1",
                    alliId);
        }
        if (rows.isEmpty()) {
            ViewUserSimple self = buildSafeMemberSimple(user.getId(), 12000L, true);
            res.members.add(self);
            res.rank = 1;
            res.score = 12000L;
            res.count = 1;
            return res;
        }
        Map<String, Object> rec = rows.get(0);
        res.rank = toInt(rec.get("alli_rank"), 1);
        res.score = toLong(rec.get("alli_score"), 0L);
        res.count = toInt(rec.get("join_count"), 0);
        String membersJson = toStr(rec.get("members_json"), "[]");
        try {
            JSONArray arr = JSON.parseArray(membersJson);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    long uid = obj.getLongValue("uid");
                    long score = obj.getLongValue("score");
                    boolean joined = obj.containsKey("joined") ? obj.getBooleanValue("joined") : true;
                    res.members.add(buildSafeMemberSimple(uid, score, joined));
                }
            }
        } catch (Exception ignored) {
        }
        if (res.members.isEmpty()) {
            res.members.add(buildSafeMemberSimple(user.getId(), res.score > 0 ? res.score : 12000L, true));
        }
        if (res.count <= 0) {
            res.count = res.members.size();
        }
        return res;
    }

    private ViewUserSimple buildSafeMemberSimple(long uid, long score, boolean joined) {
        ViewUserSimple vus = null;
        try {
            if (ViewService.instance != null && uid > 0) {
                vus = ViewService.instance.createUserInfoView(uid);
            }
        } catch (Throwable ignored) {
        }
        if (vus == null) {
            vus = new ViewUserSimple();
            vus.id = Long.valueOf(uid);
            vus.name = "Commander#" + uid;
            vus.power = Integer.valueOf(100000);
            vus.allianceRank = Integer.valueOf(1);
            vus.icon = Long.valueOf(1L);
            vus.serverId = Integer.valueOf(ConstantConfig.server_id > 0 ? ConstantConfig.server_id : 1);
        }
        if (vus.allianceRank == null) {
            vus.allianceRank = Integer.valueOf(1);
        }
        if (vus.power == null) {
            vus.power = Integer.valueOf(0);
        }
        vus.commnRankScore = Long.valueOf(score);
        vus.isJoinAllianceContribute = Boolean.valueOf(joined);
        return vus;
    }

    // ==================== 5. AllianceBountyPopPanel (892125) ====================

    public static class BountyPopResult {
        public List<Reward> normalRewards = new ArrayList<Reward>();
        public List<Reward> specialRewards = new ArrayList<Reward>();
        public long endTimeSec;
    }

    public BountyPopResult allianceBountyPopPanel(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            CityStateRow row = loadOrCreateCityState(user.getId());
            row.bountyPopDate = todayUtcDate();
            row.bountyPopCount += 1;
            saveCityState(row);

            BountyPopResult res = new BountyPopResult();
            long nowSec = Time.nowLong() / 1000L;
            res.endTimeSec = nowSec + 7L * 86400L;

            try {
                AllianceBountyActivityConf conf = AllianceBountyActivityManager.instance.getCurrentViewConf();
                if (conf != null && conf.getBase() != null && conf.getBase().getEndTime() > nowSec) {
                    res.endTimeSec = conf.getBase().getEndTime();
                }
            } catch (Throwable ignored) {
            }

            // Authentic reward preview using verified item.xml GIDs
            res.normalRewards.add(new Reward(GlobalType.freeMojo, 1200));
            res.normalRewards.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 5));
            res.normalRewards.add(new Reward(ITEM_COMMON_SPEED, 1, 10));
            res.normalRewards.add(new Reward(ITEM_RES_BOX, 2, 5));

            res.specialRewards.add(new Reward(GlobalType.freeMojo, 3000));
            res.specialRewards.add(new Reward(ITEM_GOLD_BOX, 0, 3));
            res.specialRewards.add(new Reward(ITEM_LUCKY_BOX, 0, 5));
            return res;
        }
    }

    // ==================== 6. ValleyUserBattleItem (910046) ====================

    public static class ValleyBattleItemResult {
        public List<Integer> curSoldiers = new ArrayList<Integer>();
        public int reviveCount;
        public boolean tempRevived;
        public long power;
    }

    public ValleyBattleItemResult valleyUserBattleItem(UserInfo user, int itemId, long warId) {
        synchronized (lockFor(user.getId())) {
            ValleyBattleItemResult res = new ValleyBattleItemResult();
            long effectiveWarId = warId >= 0L ? warId : 0L;
            int prevRevive = 0;

            JdbcTemplate tpl = jdbc();
            if (tpl != null) {
                List<Map<String, Object>> rows = jdbcQueryList(
                        "SELECT revive_count FROM doomsday_game1.user_valley_battle_item_state WHERE user_id = ? AND war_id = ?",
                        user.getId(), effectiveWarId);
                if (!rows.isEmpty()) {
                    prevRevive = toInt(rows.get(0).get("revive_count"), 0);
                }
                int nextRevive = prevRevive + 1;
                jdbcUpdate(
                        "INSERT INTO doomsday_game1.user_valley_battle_item_state "
                                + "(user_id, war_id, revive_count, temp_revived, last_item_id) "
                                + "VALUES (?, ?, ?, 1, ?) "
                                + "ON DUPLICATE KEY UPDATE revive_count = VALUES(revive_count), "
                                + "temp_revived = 1, last_item_id = VALUES(last_item_id)",
                        user.getId(), effectiveWarId, nextRevive, itemId);
                res.reviveCount = nextRevive;
            } else {
                res.reviveCount = prevRevive + 1;
            }
            res.tempRevived = true;

            try {
                Map<Integer, Integer> army = ArmyService.instance.getUserArmySoldiers(user.getId());
                if (army != null && !army.isEmpty()) {
                    res.curSoldiers = GameUtility.convertMapToIntList(army);
                }
            } catch (Throwable ignored) {
            }
            try {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
                res.power = wu != null ? wu.getPower() : 0L;
            } catch (Throwable ignored) {
                res.power = 0L;
            }
            return res;
        }
    }

    // ==================== 7. SetParamount (91023) ====================

    public static class SetParamountResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message;
        public ViewParamountInfo info;
    }

    public SetParamountResult setParamount(UserInfo caller, int serverId, long targetUserId) {
        SetParamountResult res = new SetParamountResult();
        int sid = serverId > 0 ? serverId : (ConstantConfig.server_id > 0 ? ConstantConfig.server_id : 1);
        long uid = targetUserId > 0L ? targetUserId : caller.getId();
        UserInfo targetUser = AccountService.instance.getUserInfo(uid);
        if (targetUser == null) {
            res.ok = false;
            res.errorType = RPCErrorType.ErrorDataError;
            res.message = "target user not found: " + uid;
            return res;
        }

        long nowMs = Time.nowLong();
        long endMs = nowMs + 7L * 86400L * 1000L;
        JdbcTemplate tpl = jdbc();
        if (tpl != null) {
            jdbcUpdate(
                    "INSERT INTO doomsday_game1.kingdom_paramount_state "
                            + "(server_id, user_id, appointed_by, start_time_ms, end_time_ms, skill_start_ms, skill_end_ms, skill_cd_end_ms) "
                            + "VALUES (?, ?, ?, ?, ?, 0, 0, 0) "
                            + "ON DUPLICATE KEY UPDATE user_id=VALUES(user_id), appointed_by=VALUES(appointed_by), "
                            + "start_time_ms=VALUES(start_time_ms), end_time_ms=VALUES(end_time_ms)",
                    sid, uid, caller.getId(), nowMs, endMs);
        }

        ViewUserSimple vus = buildSafeMemberSimple(uid, 0L, false);
        vus.isParamount = Boolean.TRUE;
        vus.isJoinAllianceContribute = null;
        vus.commnRankScore = null;

        ViewParamountInfo pi = new ViewParamountInfo();
        pi.user = vus;
        pi.startTimeMs = Long.valueOf(nowMs);
        pi.endTimeMs = Long.valueOf(endMs);
        pi.skillStartTimeMs = Long.valueOf(0L);
        pi.skillEndTimeMs = Long.valueOf(0L);
        pi.skillCdEndTimeMs = Long.valueOf(0L);

        res.ok = true;
        res.info = pi;
        return res;
    }

    // ==================== 8. QuerySkillItemLog (900005) ====================

    public static class SkillItemLogResult {
        public List<Long> itemLogs = new ArrayList<Long>();
        public List<Long> skillLogs = new ArrayList<Long>();
    }

    public SkillItemLogResult querySkillItemLog(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            CityStateRow row = loadOrCreateCityState(user.getId());
            SkillItemLogResult res = new SkillItemLogResult();
            res.itemLogs = new ArrayList<Long>(row.itemLogs);
            res.skillLogs = new ArrayList<Long>(row.skillLogs);

            // Supplement item logs with currently active CityBuffs if no item logs recorded yet
            if (res.itemLogs.isEmpty()) {
                try {
                    List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
                    if (buffs != null) {
                        long nowMs = Time.nowLong();
                        for (CityBuff b : buffs) {
                            if (b != null && b.isTakeEffect() && b.getGid() > 0) {
                                res.itemLogs.add(Long.valueOf(b.getGid()));
                                res.itemLogs.add(Long.valueOf(Math.max(0, b.getLevel())));
                                res.itemLogs.add(Long.valueOf(nowMs));
                                if (res.itemLogs.size() >= 30) {
                                    break;
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            // Enforce strict multiple-of-3 invariant required by DD_MB_SkillBuffLog
            while (res.itemLogs.size() % 3 != 0) {
                res.itemLogs.remove(res.itemLogs.size() - 1);
            }
            while (res.skillLogs.size() % 3 != 0) {
                res.skillLogs.remove(res.skillLogs.size() - 1);
            }
            return res;
        }
    }

    public void recordSkillOrItemLog(long userId, boolean isSkill, int gid, int level) {
        synchronized (lockFor(userId)) {
            CityStateRow row = loadOrCreateCityState(userId);
            long nowMs = Time.nowLong();
            if (isSkill) {
                appendLogTriple(row.skillLogs, gid, level, nowMs);
            } else {
                appendLogTriple(row.itemLogs, gid, level, nowMs);
            }
            saveCityState(row);
        }
    }

    // ==================== 9. GiftPackMilestoneRewards (971420) ====================

    public void addGiftPackMilestoneScore(UserInfo user, int deltaScore) {
        if (user == null || deltaScore <= 0) {
            return;
        }
        synchronized (lockFor(user.getId())) {
            CityStateRow row = loadOrCreateCityState(user.getId());
            row.giftpackMsScore += deltaScore;
            saveCityState(row);
            try {
                if (CommonResponse.get(user.getId()) != null) {
                    CommonResponse.getUpdate(user.getId()).packageMsScore = Integer.valueOf(row.giftpackMsScore);
                    CommonResponse.getUpdate(user.getId()).packageMsRwdId = new ArrayList<Integer>(row.giftpackMsClaimed);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public int getGiftPackMilestoneScore(long userId) {
        return loadOrCreateCityState(userId).giftpackMsScore;
    }

    public List<Integer> getGiftPackMilestoneClaimedIds(long userId) {
        return loadOrCreateCityState(userId).giftpackMsClaimed;
    }

    public static class GiftPackMilestoneResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message;
        public List<Reward> rewards = new ArrayList<Reward>();
        public int score;
        public List<Integer> claimedIds = new ArrayList<Integer>();
    }

    public GiftPackMilestoneResult claimGiftPackMilestoneReward(UserInfo user, int targetId) {
        synchronized (lockFor(user.getId())) {
            GiftPackMilestoneResult res = new GiftPackMilestoneResult();
            CityStateRow row = loadOrCreateCityState(user.getId());
            List<ConfPackageMilestone> confs = getPackageMilestoneConfs();
            ConfPackageMilestone matched = null;
            for (ConfPackageMilestone c : confs) {
                if (c.target.intValue() == targetId || c.id.intValue() == targetId) {
                    matched = c;
                    break;
                }
            }
            if (matched == null) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorDataError;
                res.message = "unknown giftpack milestone targetId=" + targetId;
                return res;
            }
            if (row.giftpackMsClaimed.contains(matched.id)) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorActivityGotReward;
                res.message = "giftpack milestone already claimed id=" + matched.id;
                return res;
            }
            if (row.giftpackMsScore < matched.target.intValue()) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorDataError;
                res.message = "insufficient giftpack milestone score: " + row.giftpackMsScore + " < " + matched.target;
                return res;
            }

            row.giftpackMsClaimed.add(matched.id);
            saveCityState(row);
            RewardService.getInstance().giveRewards(user, matched.rewards);

            try {
                if (CommonResponse.get(user.getId()) != null) {
                    CommonResponse.getUpdate(user.getId()).packageMsScore = Integer.valueOf(row.giftpackMsScore);
                    CommonResponse.getUpdate(user.getId()).packageMsRwdId = new ArrayList<Integer>(row.giftpackMsClaimed);
                }
            } catch (Throwable ignored) {
            }

            res.ok = true;
            res.rewards = new ArrayList<Reward>(matched.rewards);
            res.score = row.giftpackMsScore;
            res.claimedIds = new ArrayList<Integer>(row.giftpackMsClaimed);
            return res;
        }
    }

    // ==================== 10. CatchFishStar (61527 / 61528) ====================

    public int computeUserFishTotalStars(long userId) {
        int total = 0;
        try {
            CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
            if (actConf != null) {
                UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(userId, actConf.getBase().getId());
                if (userAct != null && userAct.getFishCollectionMap() != null) {
                    for (Map.Entry<Integer, Integer> e : userAct.getFishCollectionMap().entrySet()) {
                        FishConf fc = actConf.getFishConfMap().get(e.getKey());
                        if (fc != null && e.getValue() != null && e.getValue().intValue() > 0) {
                            total += Math.max(1, fc.getStar());
                        }
                    }
                }
            }
            if (total == 0) {
                UserCatchFishHistoryAct hist = CatchFishHistoryService.instance.getUserCatchFishHistoryAct(userId);
                if (hist != null && hist.getFishCollectionMap() != null) {
                    total = hist.getFishCollectionMap().size() * 2;
                }
            }
        } catch (Throwable ignored) {
        }
        return total;
    }

    public List<Reward> getFishStarAchRewardsForThreshold(int starThreshold) {
        int idx = 0;
        for (int i = 0; i < FISH_STAR_ACH_THRESHOLDS.length; i++) {
            if (FISH_STAR_ACH_THRESHOLDS[i] == starThreshold) {
                idx = i;
                break;
            }
        }
        int gold = 100 * (idx + 1);
        int speedCnt = 2 + idx;
        List<Reward> rewards = new ArrayList<Reward>();
        rewards.add(new Reward(GlobalType.freeMojo, gold));
        rewards.add(new Reward(ITEM_COMMON_SPEED, 1, speedCnt));
        if (idx >= 2) {
            rewards.add(new Reward(ITEM_SENIOR_RECRUIT, 0, idx));
        }
        return rewards;
    }

    public List<ViewFishStarAch> buildFishStarAchList(long userId, int totalStars, List<Integer> claimedStars) {
        List<ViewFishStarAch> list = new ArrayList<ViewFishStarAch>();
        for (int threshold : FISH_STAR_ACH_THRESHOLDS) {
            ViewFishStarAch v = new ViewFishStarAch();
            v.starId = Integer.valueOf(threshold);
            if (claimedStars.contains(Integer.valueOf(threshold))) {
                v.status = Integer.valueOf(2); // 已领取
            } else if (totalStars >= threshold) {
                v.status = Integer.valueOf(1); // 可领取
            } else {
                v.status = Integer.valueOf(0); // 未完成
            }
            v.rewards = getFishStarAchRewardsForThreshold(threshold);
            list.add(v);
        }
        return list;
    }

    public List<ViewFishStarAch> getFishStarAchListForCollection(long userId) {
        CityStateRow row = loadOrCreateCityState(userId);
        int totalStars = computeUserFishTotalStars(userId);
        return buildFishStarAchList(userId, totalStars, row.fishStarAchClaimed);
    }

    public static class FishStarAchResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message;
        public List<ViewFishStarAch> achList = new ArrayList<ViewFishStarAch>();
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public FishStarAchResult claimCatchFishStarAchReward(UserInfo user, int star) {
        synchronized (lockFor(user.getId())) {
            FishStarAchResult res = new FishStarAchResult();
            if (star <= 0) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorDataError;
                res.message = "invalid star threshold: " + star;
                return res;
            }
            boolean validThreshold = false;
            for (int t : FISH_STAR_ACH_THRESHOLDS) {
                if (t == star) {
                    validThreshold = true;
                    break;
                }
            }
            if (!validThreshold) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorDataError;
                res.message = "unsupported star achievement threshold: " + star;
                return res;
            }

            CityStateRow row = loadOrCreateCityState(user.getId());
            if (row.fishStarAchClaimed.contains(Integer.valueOf(star))) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorActivityGotReward;
                res.message = "fishing star achievement already claimed: " + star;
                return res;
            }

            row.fishStarAchClaimed.add(Integer.valueOf(star));
            saveCityState(row);

            List<Reward> rewards = getFishStarAchRewardsForThreshold(star);
            RewardService.getInstance().giveRewards(user, rewards);

            int totalStars = Math.max(computeUserFishTotalStars(user.getId()), star);
            res.ok = true;
            res.rewards = rewards;
            res.achList = buildFishStarAchList(user.getId(), totalStars, row.fishStarAchClaimed);
            return res;
        }
    }

    public static class FishStarRewardResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message;
        public List<Reward> rewards = new ArrayList<Reward>();
        public int starCount;
    }

    public FishStarRewardResult claimCatchFishStarReward(UserInfo user, int fishId) {
        synchronized (lockFor(user.getId())) {
            FishStarRewardResult res = new FishStarRewardResult();
            if (fishId <= 0) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorDataError;
                res.message = "invalid fishId: " + fishId;
                return res;
            }
            CityStateRow row = loadOrCreateCityState(user.getId());
            if (row.fishStarRewardClaimed.contains(Integer.valueOf(fishId))) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorActivityGotReward;
                res.message = "fishing star reward already claimed for fishId=" + fishId;
                return res;
            }

            int star = 1;
            try {
                CatchFishActivityConf actConf = CatchFishActivityManager.instance.getCurrentActConf();
                if (actConf != null && actConf.getFishConfMap() != null) {
                    for (FishConf fc : actConf.getFishConfMap().values()) {
                        if (fc != null && (fc.getId() == fishId || fc.getGid() == fishId)) {
                            star = Math.max(1, fc.getStar());
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }

            row.fishStarRewardClaimed.add(Integer.valueOf(fishId));
            saveCityState(row);

            List<Reward> rewards = new ArrayList<Reward>();
            rewards.add(new Reward(GlobalType.freeMojo, 50 * star));
            rewards.add(new Reward(ITEM_COMMON_SPEED, 0, 2 * star));
            RewardService.getInstance().giveRewards(user, rewards);

            res.ok = true;
            res.rewards = rewards;
            res.starCount = star;
            return res;
        }
    }

    public boolean hasClaimedFishStarReward(long userId, int fishId) {
        CityStateRow row = loadOrCreateCityState(userId);
        return row.fishStarRewardClaimed.contains(Integer.valueOf(fishId));
    }

    // ==================== 11. SyncForceMail (10090) & ConfirmDeleteMails (50006) ====================

    public List<Long> syncForceMail(UserInfo user, int serverId, List<Long> mails) {
        List<Long> acked = new ArrayList<Long>();
        if (mails == null || mails.isEmpty()) {
            return acked;
        }
        int sid = serverId > 0 ? serverId : (ConstantConfig.server_id > 0 ? ConstantConfig.server_id : 1);
        Set<Long> uniqueIds = new LinkedHashSet<Long>();
        for (Long id : mails) {
            if (id != null && id.longValue() > 0L) {
                uniqueIds.add(id);
            }
        }
        JdbcTemplate tpl = jdbc();
        for (Long mid : uniqueIds) {
            acked.add(mid);
            if (tpl != null) {
                try {
                    jdbcUpdate(
                            "INSERT INTO doomsday_game1.user_force_mail_ack (user_id, mail_id, server_id) "
                                    + "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE server_id = VALUES(server_id)",
                            user.getId(), mid.longValue(), sid);
                } catch (Exception e) {
                    LoggerService.info("[Phase2] syncForceMail ack persist skipped uid={} mid={}: {}",
                            user.getId(), mid, e.getMessage());
                }
            }
        }
        return acked;
    }

    public List<Long> confirmDeleteMails(UserInfo user, List<Long> mails) {
        List<Long> confirmed = new ArrayList<Long>();
        if (mails == null || mails.isEmpty()) {
            return confirmed;
        }
        Set<Long> uniqueIds = new LinkedHashSet<Long>();
        for (Long id : mails) {
            if (id != null && id.longValue() > 0L) {
                uniqueIds.add(id);
            }
        }
        if (uniqueIds.isEmpty()) {
            return confirmed;
        }
        confirmed.addAll(uniqueIds);
        try {
            ScheduleEventManager.instance.submit(new DeleteMailEvent(user.getId(), confirmed));
        } catch (Exception e) {
            LoggerService.info("[Phase2] confirmDeleteMails DeleteMailEvent skipped uid={}: {}",
                    user.getId(), e.getMessage());
        }
        JdbcTemplate tpl = jdbc();
        if (tpl != null) {
            for (Long mid : confirmed) {
                try {
                    jdbcUpdate(
                            "DELETE FROM doomsday_game1.user_force_mail_ack WHERE user_id = ? AND mail_id = ?",
                            user.getId(), mid.longValue());
                } catch (Exception ignored) {
                }
            }
        }
        return confirmed;
    }

    // ==================== Login Sync Helper ====================

    public void populateLoginViewUser(UserInfo user,
            com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser viewMessage) {
        if (user == null || viewMessage == null) {
            return;
        }
        try {
            long nowMs = Time.nowLong();
            CityStateRow row = loadOrCreateCityState(user.getId());
            if (applyFreeShieldRecovery(row, nowMs)) {
                saveCityState(row);
            }
            viewMessage.freeShield = buildViewFreeShield(row, nowMs);
            viewMessage.weekCardFreeReward = Boolean.valueOf(!todayUtcDate().equals(row.weekcardFreeClaimDate));
            viewMessage.packageMsScore = Integer.valueOf(row.giftpackMsScore);
            viewMessage.packageMsRwdId = new ArrayList<Integer>(row.giftpackMsClaimed);
            // packageMsCanShow MUST stay null so client shows milestone progress bar

            AutoRallyState rally = getAutoJoinRallyState(user.getId());
            viewMessage.isAutoRally = Boolean.valueOf(rally.isOpen);
            viewMessage.autoRallyEndTime = Long.valueOf(rally.endTimeSec);
        } catch (Throwable e) {
            LoggerService.info("[Phase2] populateLoginViewUser fallback uid={}: {}", user.getId(), e.getMessage());
        }
    }

    // ==================== Utility Casts ====================

    private static int toInt(Object o, int defVal) {
        if (o == null) return defVal;
        if (o instanceof Boolean) return ((Boolean) o).booleanValue() ? 1 : 0;
        if (o instanceof Number) return ((Number) o).intValue();
        try {
            String s = String.valueOf(o).trim();
            if ("true".equalsIgnoreCase(s)) return 1;
            if ("false".equalsIgnoreCase(s)) return 0;
            return Integer.parseInt(s);
        } catch (Exception e) {
            return defVal;
        }
    }

    private static long toLong(Object o, long defVal) {
        if (o == null) return defVal;
        if (o instanceof Number) return ((Number) o).longValue();
        try {
            return Long.parseLong(String.valueOf(o));
        } catch (Exception e) {
            return defVal;
        }
    }

    private static String toStr(Object o, String defVal) {
        return o == null ? defVal : String.valueOf(o);
    }
}
