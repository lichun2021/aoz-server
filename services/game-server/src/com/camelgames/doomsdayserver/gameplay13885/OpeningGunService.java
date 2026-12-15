package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Opening Manual Machine-Gun & Barrel-Shooting Defense Service.
 * Handles newcomer auto-trigger state, high-score persistence, and idempotent first-clear rewards.
 */
public class OpeningGunService {

    public static final OpeningGunService instance = new OpeningGunService();

    // Verified valid item GID in item.xml (高级招募令)
    private static final int ITEM_ADVANCED_RECRUIT = 67240019;

    public static class OpeningGunState {
        public long userId;
        public int cleared;
        public int bestScore;
        public int bestKills;
        public int playCount;
        public int firstRewardClaimed;
    }

    public static class OpeningGunResult {
        public boolean ok = true;
        public String message = "OK";
        public OpeningGunState state = new OpeningGunState();
        public int castleLevel = 0;
        public boolean shouldAutoLaunch = false;
        public boolean firstClearGranted = false;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    private JdbcTemplate jdbc() {
        JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        if (tpl == null) {
            throw new IllegalStateException("Spring bean 'jdbcTemplate' is not initialized");
        }
        return tpl;
    }

    private OpeningGunState loadOrCreate(long userId) {
        JdbcTemplate tpl = jdbc();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = tpl.queryForList(
                "SELECT user_id, cleared, best_score, best_kills, play_count, first_reward_claimed " +
                "FROM user_opening_gun WHERE user_id = ?",
                new Object[] { userId });
        OpeningGunState st = new OpeningGunState();
        st.userId = userId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.cleared = ((Number) r.get("cleared")).intValue();
            st.bestScore = ((Number) r.get("best_score")).intValue();
            st.bestKills = ((Number) r.get("best_kills")).intValue();
            st.playCount = ((Number) r.get("play_count")).intValue();
            st.firstRewardClaimed = ((Number) r.get("first_reward_claimed")).intValue();
        } else {
            tpl.update(
                    "INSERT INTO user_opening_gun (user_id, cleared, best_score, best_kills, play_count, first_reward_claimed) " +
                    "VALUES (?, 0, 0, 0, 0, 0) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId });
        }
        return st;
    }

    private void save(OpeningGunState st) {
        jdbc().update(
                "INSERT INTO user_opening_gun (user_id, cleared, best_score, best_kills, play_count, first_reward_claimed) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE cleared = VALUES(cleared), best_score = VALUES(best_score), " +
                "best_kills = VALUES(best_kills), play_count = VALUES(play_count), " +
                "first_reward_claimed = VALUES(first_reward_claimed)",
                new Object[] { st.userId, st.cleared, st.bestScore, st.bestKills, st.playCount, st.firstRewardClaimed });
    }

    private List<Reward> buildFirstClearRewards() {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 200));
        list.add(new Reward(GlobalType.food, 15000));
        list.add(new Reward(GlobalType.oil, 15000));
        list.add(new Reward(ITEM_ADVANCED_RECRUIT, 2));
        return list;
    }

    private int getCastleLevelSafe(long userId) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT COALESCE(MAX(level), 0) AS lv FROM user_building WHERE user_id = ? AND gid = 16842755",
                    new Object[] { userId });
            if (rows != null && !rows.isEmpty() && rows.get(0).get("lv") != null) {
                int lv = ((Number) rows.get(0).get("lv")).intValue();
                if (lv > 0) return lv;
            }
            return CityService.instance.getCityLevel(userId);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public OpeningGunResult queryStatus(UserInfo user) {
        OpeningGunState st = loadOrCreate(user.getId());
        int castleLv = getCastleLevelSafe(user.getId());
        OpeningGunResult res = new OpeningGunResult();
        res.ok = true;
        res.message = "OK";
        res.state = st;
        res.castleLevel = castleLv;
        // Auto-launch on brand-new accounts (Castle Lv <= 1 and not yet cleared/skipped)
        res.shouldAutoLaunch = (st.cleared == 0 && castleLv <= 1);
        return res;
    }

    public OpeningGunResult finishBattle(UserInfo user, int kills, int score, boolean won, int weaponLv) {
        OpeningGunResult res = new OpeningGunResult();
        res.castleLevel = getCastleLevelSafe(user.getId());
        if (kills < 0 || kills > 2000 || score < 0 || score > 500000 || weaponLv < 1 || weaponLv > 10) {
            res.ok = false;
            res.message = "非法战斗结算参数";
            res.state = loadOrCreate(user.getId());
            return res;
        }

        OpeningGunState st = loadOrCreate(user.getId());
        st.playCount += 1;
        if (score > st.bestScore) st.bestScore = score;
        if (kills > st.bestKills) st.bestKills = kills;

        if (won) {
            st.cleared = 1;
            if (st.firstRewardClaimed == 0) {
                List<Reward> rewards = buildFirstClearRewards();
                RewardService.getInstance().giveRewards(user, rewards);
                st.firstRewardClaimed = 1;
                res.firstClearGranted = true;
                res.grantedRewards.addAll(rewards);
                res.message = "防线守卫胜利！首通奖励已发放：金币 x200 + 粮草 x15000 + 石油 x15000 + 高级招募令 x2";
            } else {
                res.message = "演练通关！本次击杀 " + kills + "，积分 " + score + "（最高分 " + st.bestScore + "）";
            }
        } else {
            res.message = "防线失守，已记录演练成绩（击杀 " + kills + "，积分 " + score + "），可再次挑战！";
        }

        save(st);
        res.state = st;
        res.shouldAutoLaunch = false;
        LoggerService.info("[OpeningGun] uid={} won={} kills={} score={} weaponLv={} firstGrant={}",
                user.getId(), won, kills, score, weaponLv, res.firstClearGranted);
        return res;
    }

    public OpeningGunResult skipOpening(UserInfo user) {
        OpeningGunState st = loadOrCreate(user.getId());
        st.cleared = 1;
        save(st);
        OpeningGunResult res = new OpeningGunResult();
        res.ok = true;
        res.message = "已跳过开局机枪战进入主城，可随时点击右侧【手动机枪战】重玩领取首通奖励";
        res.state = st;
        res.castleLevel = getCastleLevelSafe(user.getId());
        res.shouldAutoLaunch = false;
        return res;
    }

    public Map<String, Object> packResult(OpeningGunResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("cleared", r.state.cleared);
        m.put("bestScore", r.state.bestScore);
        m.put("bestKills", r.state.bestKills);
        m.put("playCount", r.state.playCount);
        m.put("firstRewardClaimed", r.state.firstRewardClaimed);
        m.put("castleLevel", r.castleLevel);
        m.put("shouldAutoLaunch", r.shouldAutoLaunch);
        m.put("firstClearGranted", r.firstClearGranted);
        m.put("rewardSummary", Gameplay13885Service.instance.formatRewardSummary(r.grantedRewards));
        return m;
    }
}
