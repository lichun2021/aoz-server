package com.camelgames.doomsdayserver.gameplay13885;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Gameplay Landing Core Service.
 * Single source of truth shared by:
 *   - Official MessagePack/HTTP RPC Handlers (930241-930243 MonthPay, 730210-730213 TitanPlan)
 *   - HybridCLR C# Gameplay Bridge Servlet (/gameplay_13885)
 *
 * Persists state in MySQL (doomsday_game1.user_month_pay & doomsday_game1.user_titan_plan)
 * and credits real player resources via RewardService.getInstance().giveRewards().
 */
public class Gameplay13885Service {

    public static final Gameplay13885Service instance = new Gameplay13885Service();

    public static final long DEFAULT_MONTH_PAY_ACT_ID = 3097001L;
    public static final long DEFAULT_TITAN_PLAN_ACT_ID = 7302001L;
    public static final int MONTH_PAY_TOTAL_DAYS = 30;
    public static final int TITAN_PLAN_TOTAL_DAYS = 7;
    public static final int TITAN_PLAN_UNLOCKED_DAYS = 3;

    private final ConcurrentHashMap<Long, Object> userLocks = new ConcurrentHashMap<Long, Object>();

    private Object lockFor(long userId) {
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

    private String todayKey() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    private long secondsLeftToday() {
        long nowSec = System.currentTimeMillis() / 1000L;
        long secOfDay = nowSec % 86400L;
        return 86400L - secOfDay;
    }

    // ==================== Data Models ====================

    public static class MonthPayState {
        public long userId;
        public long actId;
        public int signDays;
        public String lastSignDate = "";
        public String freeChestDate = "";
        public int totalClaims;
    }

    public static class MonthPayResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int signDays;         // d
        public int canSignDay;       // can_d
        public int processDay;       // p
        public int rewardIndex;      // g
        public long leftTime;        // tl
        public int todayPackBought;  // t_p_b
        public int freeChestClaimed; // fc (0=unclaimed, 1=claimed)
        public int lastPackGid;      // l_p_i
        public List<Reward> dailyRewards = new ArrayList<Reward>(); // dr (day primary preview)
        public List<Reward> grantedRewards = new ArrayList<Reward>(); // rw
        public List<Map<String, Object>> daySchedule = new ArrayList<Map<String, Object>>();
    }

    public static class TitanPlanState {
        public long userId;
        public long actId;
        public int selectGid = 1001;
        public int lockGid = 0;
        public int bought = 0;
        public int claimedDaysMask = 0;
        public int freeClaimed = 0;
    }

    public static class TitanPlanResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int selectGid;        // sg
        public int lockGid;          // lg
        public int bought;           // bought
        public int freeClaimed;      // frc
        public int refunded;         // refunded
        public int unlockedDays;
        public int claimedDaysMask;
        public List<Reward> grantedRewards = new ArrayList<Reward>(); // r
        public List<Reward> freeChestRewards = new ArrayList<Reward>(); // fre
        public List<Map<String, Object>> packs = new ArrayList<Map<String, Object>>();
        public List<Map<String, Object>> days = new ArrayList<Map<String, Object>>();
    }

    // ==================== MonthPay (930241 - 930243) ====================

    private MonthPayState loadOrCreateMonthPay(long userId, long actId) {
        long effActId = (actId > 0) ? actId : DEFAULT_MONTH_PAY_ACT_ID;
        JdbcTemplate tpl = jdbc();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = tpl.queryForList(
                "SELECT user_id, act_id, sign_days, last_sign_date, free_chest_date, total_claims " +
                "FROM user_month_pay WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effActId });
        MonthPayState st = new MonthPayState();
        st.userId = userId;
        st.actId = effActId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.signDays = ((Number) r.get("sign_days")).intValue();
            st.lastSignDate = String.valueOf(r.get("last_sign_date") == null ? "" : r.get("last_sign_date"));
            st.freeChestDate = String.valueOf(r.get("free_chest_date") == null ? "" : r.get("free_chest_date"));
            st.totalClaims = ((Number) r.get("total_claims")).intValue();
        } else {
            tpl.update(
                    "INSERT INTO user_month_pay (user_id, act_id, sign_days, last_sign_date, free_chest_date, total_claims) " +
                    "VALUES (?, ?, 0, '', '', 0) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, effActId });
        }
        return st;
    }

    private void saveMonthPay(MonthPayState st) {
        jdbc().update(
                "INSERT INTO user_month_pay (user_id, act_id, sign_days, last_sign_date, free_chest_date, total_claims) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE sign_days = VALUES(sign_days), last_sign_date = VALUES(last_sign_date), " +
                "free_chest_date = VALUES(free_chest_date), total_claims = VALUES(total_claims)",
                new Object[] { st.userId, st.actId, st.signDays, st.lastSignDate, st.freeChestDate, st.totalClaims });
    }

    public List<Reward> getMonthPayDayRewards(int day) {
        List<Reward> list = new ArrayList<Reward>();
        int d = Math.max(1, Math.min(MONTH_PAY_TOTAL_DAYS, day));
        if (d % 7 == 0 || d == 30) {
            int bonusGold = (d == 30) ? 500 : (150 + d * 10);
            list.add(new Reward(GlobalType.freeMojo, bonusGold));
            list.add(new Reward(67240179, 0, d >= 21 ? 2 : 1));
            list.add(new Reward(67240142, 1, d >= 21 ? 3 : 2));
        } else {
            int mod = d % 6;
            if (mod == 1) {
                list.add(new Reward(GlobalType.freeMojo, 50 + d * 5));
                list.add(new Reward(GlobalType.food, 5000 + d * 500));
            } else if (mod == 2) {
                list.add(new Reward(67240022, 1, 2 + (d / 10)));
                list.add(new Reward(GlobalType.oil, 5000 + d * 500));
            } else if (mod == 3) {
                list.add(new Reward(67240142, 1, 1 + (d / 10)));
                list.add(new Reward(GlobalType.iron, 3000 + d * 300));
            } else if (mod == 4) {
                list.add(new Reward(67240036, 1, 2 + (d / 10)));
                list.add(new Reward(GlobalType.freeMojo, 60 + d * 5));
            } else if (mod == 5) {
                list.add(new Reward(67240177, 1, 2 + (d / 10)));
                list.add(new Reward(GlobalType.food, 8000 + d * 500));
            } else {
                list.add(new Reward(67240078, 1, 2 + (d / 10)));
                list.add(new Reward(GlobalType.oil, 8000 + d * 500));
            }
        }
        return list;
    }

    public List<Reward> getMonthPayFreeChestRewards() {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 30));
        list.add(new Reward(GlobalType.food, 3000));
        list.add(new Reward(GlobalType.oil, 3000));
        return list;
    }

    private MonthPayResult buildMonthPayResult(MonthPayState st, List<Reward> granted, boolean ok, String msg) {
        String today = todayKey();
        boolean signedToday = today.equals(st.lastSignDate);
        boolean chestToday = today.equals(st.freeChestDate);

        MonthPayResult res = new MonthPayResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.signDays = st.signDays;
        res.canSignDay = signedToday ? st.signDays : Math.min(MONTH_PAY_TOTAL_DAYS, st.signDays + 1);
        res.processDay = Math.min(MONTH_PAY_TOTAL_DAYS, Math.max(1, res.canSignDay));
        res.rewardIndex = st.signDays;
        res.leftTime = secondsLeftToday();
        res.todayPackBought = 0;
        res.freeChestClaimed = chestToday ? 1 : 0;
        res.lastPackGid = 0;
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }

        for (int d = 1; d <= MONTH_PAY_TOTAL_DAYS; d++) {
            List<Reward> dr = getMonthPayDayRewards(d);
            res.dailyRewards.add(dr.get(0));
            Map<String, Object> item = new LinkedHashMap<String, Object>();
            item.put("day", d);
            item.put("claimed", d <= st.signDays);
            item.put("canClaim", !signedToday && d == st.signDays + 1 && d <= MONTH_PAY_TOTAL_DAYS);
            item.put("summary", formatRewardSummary(dr));
            item.put("rewards", toRewardMaps(dr));
            res.daySchedule.add(item);
        }
        return res;
    }

    public MonthPayResult queryMonthPayPanel(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            MonthPayState st = loadOrCreateMonthPay(user.getId(), actId);
            return buildMonthPayResult(st, null, true, "OK");
        }
    }

    public MonthPayResult doMonthPaySign(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            MonthPayState st = loadOrCreateMonthPay(user.getId(), actId);
            String today = todayKey();
            if (today.equals(st.lastSignDate)) {
                return buildMonthPayResult(st, null, false, "今日已完成月度签到，请明日再来");
            }
            if (st.signDays >= MONTH_PAY_TOTAL_DAYS) {
                return buildMonthPayResult(st, null, false, "本期30天签到已全部完成");
            }
            int nextDay = st.signDays + 1;
            List<Reward> rewards = getMonthPayDayRewards(nextDay);
            RewardService.getInstance().giveRewards(user, rewards);

            st.signDays = nextDay;
            st.lastSignDate = today;
            st.totalClaims += 1;
            saveMonthPay(st);

            LoggerService.info("[Gameplay13885] MonthPaySign uid={} actId={} day={} rewards={}",
                    user.getId(), st.actId, nextDay, formatRewardSummary(rewards));
            return buildMonthPayResult(st, rewards, true, "第" + nextDay + "天签到成功！已发放: " + formatRewardSummary(rewards));
        }
    }

    public MonthPayResult doMonthPayFreeChest(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            MonthPayState st = loadOrCreateMonthPay(user.getId(), actId);
            String today = todayKey();
            if (today.equals(st.freeChestDate)) {
                return buildMonthPayResult(st, null, false, "今日免费宝箱已领取");
            }
            List<Reward> rewards = getMonthPayFreeChestRewards();
            RewardService.getInstance().giveRewards(user, rewards);

            st.freeChestDate = today;
            st.totalClaims += 1;
            saveMonthPay(st);

            LoggerService.info("[Gameplay13885] MonthPayFreeChest uid={} actId={} rewards={}",
                    user.getId(), st.actId, formatRewardSummary(rewards));
            return buildMonthPayResult(st, rewards, true, "免费宝箱领取成功！已发放: " + formatRewardSummary(rewards));
        }
    }

    // ==================== TitanPlan (730210 - 730213) ====================

    private TitanPlanState loadOrCreateTitanPlan(long userId, long actId) {
        long effActId = (actId > 0) ? actId : DEFAULT_TITAN_PLAN_ACT_ID;
        JdbcTemplate tpl = jdbc();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = tpl.queryForList(
                "SELECT user_id, act_id, select_gid, lock_gid, bought, claimed_days_mask, free_claimed " +
                "FROM user_titan_plan WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effActId });
        TitanPlanState st = new TitanPlanState();
        st.userId = userId;
        st.actId = effActId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.selectGid = ((Number) r.get("select_gid")).intValue();
            st.lockGid = ((Number) r.get("lock_gid")).intValue();
            st.bought = ((Number) r.get("bought")).intValue();
            st.claimedDaysMask = ((Number) r.get("claimed_days_mask")).intValue();
            st.freeClaimed = ((Number) r.get("free_claimed")).intValue();
        } else {
            tpl.update(
                    "INSERT INTO user_titan_plan (user_id, act_id, select_gid, lock_gid, bought, claimed_days_mask, free_claimed) " +
                    "VALUES (?, ?, 1001, 0, 0, 0, 0) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, effActId });
        }
        return st;
    }

    private void saveTitanPlan(TitanPlanState st) {
        jdbc().update(
                "INSERT INTO user_titan_plan (user_id, act_id, select_gid, lock_gid, bought, claimed_days_mask, free_claimed) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE select_gid = VALUES(select_gid), lock_gid = VALUES(lock_gid), " +
                "bought = VALUES(bought), claimed_days_mask = VALUES(claimed_days_mask), free_claimed = VALUES(free_claimed)",
                new Object[] { st.userId, st.actId, st.selectGid, st.lockGid, st.bought, st.claimedDaysMask, st.freeClaimed });
    }

    public boolean isValidTitanPackGid(int gid) {
        return gid == 1001 || gid == 1002 || gid == 1003;
    }

    public List<Reward> getTitanPlanDayRewards(int packGid, int day) {
        List<Reward> list = new ArrayList<Reward>();
        int gold = 60 + day * 30;
        list.add(new Reward(GlobalType.freeMojo, gold));
        if (packGid == 1002) {
            list.add(new Reward(GlobalType.food, 6000 * day));
        } else if (packGid == 1003) {
            list.add(new Reward(GlobalType.iron, 4000 * day));
            list.add(new Reward(GlobalType.oil, 4000 * day));
        } else {
            list.add(new Reward(GlobalType.oil, 6000 * day));
        }
        return list;
    }

    public List<Reward> getTitanOneTimeRewards() {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 120));
        list.add(new Reward(GlobalType.food, 10000));
        list.add(new Reward(GlobalType.oil, 10000));
        return list;
    }

    private Map<String, Object> makePackMeta(int gid, int cg, String name, String desc, int sr) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("gid", gid);
        m.put("cg", cg);
        m.put("name", name);
        m.put("desc", desc);
        m.put("sr", sr);
        return m;
    }

    private TitanPlanResult buildTitanPlanResult(TitanPlanState st, List<Reward> granted, boolean ok, String msg) {
        TitanPlanResult res = new TitanPlanResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.selectGid = st.selectGid;
        res.lockGid = st.lockGid;
        res.bought = st.bought;
        res.freeClaimed = st.freeClaimed;
        res.refunded = 0;
        res.unlockedDays = TITAN_PLAN_UNLOCKED_DAYS;
        res.claimedDaysMask = st.claimedDaysMask;
        res.freeChestRewards.addAll(getTitanOneTimeRewards());
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }

        res.packs.add(makePackMeta(1001, 1, "机械泰坦核心方案", "高额金币 + 石油补给 (800%返利)", 800));
        res.packs.add(makePackMeta(1002, 2, "生化泰坦基因方案", "高额金币 + 粮草补给 (900%返利)", 900));
        res.packs.add(makePackMeta(1003, 3, "烈焰泰坦武装方案", "高额金币 + 钢铁石油双补给 (1000%返利)", 1000));

        for (int d = 1; d <= TITAN_PLAN_TOTAL_DAYS; d++) {
            boolean claimed = (st.claimedDaysMask & (1 << (d - 1))) != 0;
            boolean unlocked = d <= TITAN_PLAN_UNLOCKED_DAYS;
            List<Reward> dr = getTitanPlanDayRewards(st.selectGid, d);
            Map<String, Object> dayItem = new LinkedHashMap<String, Object>();
            dayItem.put("day", d);
            dayItem.put("unlocked", unlocked);
            dayItem.put("claimed", claimed);
            dayItem.put("canClaim", unlocked && !claimed && st.bought == 1);
            dayItem.put("summary", formatRewardSummary(dr));
            dayItem.put("rewards", toRewardMaps(dr));
            res.days.add(dayItem);
        }
        return res;
    }

    public TitanPlanResult queryTitanPlan(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TitanPlanState st = loadOrCreateTitanPlan(user.getId(), actId);
            return buildTitanPlanResult(st, null, true, "OK");
        }
    }

    public TitanPlanResult selectTitanPlan(UserInfo user, long actId, int packGid) {
        synchronized (lockFor(user.getId())) {
            TitanPlanState st = loadOrCreateTitanPlan(user.getId(), actId);
            if (!isValidTitanPackGid(packGid)) {
                return buildTitanPlanResult(st, null, false, "无效的泰坦方案 gid=" + packGid);
            }
            st.selectGid = packGid;
            saveTitanPlan(st);
            LoggerService.info("[Gameplay13885] SelectTitanPlan uid={} actId={} gid={}", user.getId(), st.actId, packGid);
            return buildTitanPlanResult(st, null, true, "已切换泰坦养成方案 #" + packGid);
        }
    }

    public TitanPlanResult takeTitanPlanReward(UserInfo user, long actId, boolean claimAll, int day) {
        synchronized (lockFor(user.getId())) {
            TitanPlanState st = loadOrCreateTitanPlan(user.getId(), actId);
            List<Reward> totalRewards = new ArrayList<Reward>();
            List<Integer> claimedList = new ArrayList<Integer>();

            if (claimAll) {
                for (int d = 1; d <= TITAN_PLAN_UNLOCKED_DAYS; d++) {
                    int bit = 1 << (d - 1);
                    if ((st.claimedDaysMask & bit) == 0) {
                        st.claimedDaysMask |= bit;
                        claimedList.add(d);
                        for (Reward r : getTitanPlanDayRewards(st.selectGid, d)) {
                            Reward.combine(totalRewards, r);
                        }
                    }
                }
            } else {
                if (day < 1 || day > TITAN_PLAN_TOTAL_DAYS) {
                    return buildTitanPlanResult(st, null, false, "非法天数 day=" + day);
                }
                if (day > TITAN_PLAN_UNLOCKED_DAYS) {
                    return buildTitanPlanResult(st, null, false, "第" + day + "天奖励尚未解锁");
                }
                int bit = 1 << (day - 1);
                if ((st.claimedDaysMask & bit) != 0) {
                    return buildTitanPlanResult(st, null, false, "第" + day + "天泰坦计划奖励已领取");
                }
                st.claimedDaysMask |= bit;
                claimedList.add(day);
                for (Reward r : getTitanPlanDayRewards(st.selectGid, day)) {
                    Reward.combine(totalRewards, r);
                }
            }

            if (totalRewards.isEmpty()) {
                return buildTitanPlanResult(st, null, false, "当前没有可领取的泰坦计划每日奖励");
            }

            RewardService.getInstance().giveRewards(user, totalRewards);
            saveTitanPlan(st);

            LoggerService.info("[Gameplay13885] TakeTitanPlanReward uid={} actId={} days={} rewards={}",
                    user.getId(), st.actId, claimedList, formatRewardSummary(totalRewards));
            return buildTitanPlanResult(st, totalRewards, true,
                    "领取泰坦第" + claimedList + "天奖励成功！已发放: " + formatRewardSummary(totalRewards));
        }
    }

    public TitanPlanResult takeTitanPlanOneTimeReward(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TitanPlanState st = loadOrCreateTitanPlan(user.getId(), actId);
            if (st.freeClaimed == 1) {
                return buildTitanPlanResult(st, null, false, "泰坦计划一次性免费宝箱已领取");
            }
            List<Reward> rewards = getTitanOneTimeRewards();
            RewardService.getInstance().giveRewards(user, rewards);
            st.freeClaimed = 1;
            saveTitanPlan(st);

            LoggerService.info("[Gameplay13885] TakeTitanPlanOneTimeReward uid={} actId={} rewards={}",
                    user.getId(), st.actId, formatRewardSummary(rewards));
            return buildTitanPlanResult(st, rewards, true,
                    "泰坦计划免费宝箱领取成功！已发放: " + formatRewardSummary(rewards));
        }
    }

    // ==================== Utilities ====================

    public Map<String, Object> buildUserSnapshot(UserInfo user) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("uid", user.getId());
        m.put("name", user.getName());
        m.put("level", user.getLevel());
        m.put("mojo", user.getMojo());
        m.put("freeMojo", user.getFreeMojo());
        m.put("totalGold", user.getMojoAndFreeMojo());
        m.put("food", user.getTotalRes(GlobalType.food));
        m.put("oil", user.getTotalRes(GlobalType.oil));
        m.put("iron", user.getTotalRes(GlobalType.iron));
        return m;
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

    public String rewardDisplayName(int gid) {
        if (gid == GlobalType.freeMojo.id() || gid == GlobalType.mojo.id()) return "金币";
        if (gid == GlobalType.food.id()) return "粮草";
        if (gid == GlobalType.oil.id()) return "石油";
        if (gid == GlobalType.iron.id()) return "钢铁";
        if (gid == GlobalType.rareEarth.id()) return "稀土";
        return "道具#" + gid;
    }

    public String formatRewardSummary(List<Reward> rewards) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rewards.size(); i++) {
            if (i > 0) sb.append(" + ");
            Reward r = rewards.get(i);
            sb.append(rewardDisplayName(r.getId())).append(" x").append(r.getCount());
        }
        return sb.toString();
    }
}
