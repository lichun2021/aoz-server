package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFirstPurchaseKaidi.ViewStageReward;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Official KaiDiNew (3100 最佳拍档 凯蒂3日首充) Service.
 * Persists purchase & 3-day claim status in doomsday_game1.user_first_purchase_kaidi.
 */
public class FirstPurchaseKaidiService {

    public static final FirstPurchaseKaidiService instance = new FirstPurchaseKaidiService();
    public static final int OFFICIAL_REBATE = 23767;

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
        JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        if (tpl == null) {
            throw new IllegalStateException("Spring bean 'jdbcTemplate' is not initialized");
        }
        return tpl;
    }

    public static class KaidiState {
        public long userId;
        public int buyStatus;
        public long buyTime;
        public int claimedMask;
    }

    public static class PanelResult {
        public int buyStatus;
        public int rebate = OFFICIAL_REBATE;
        public List<ViewStageReward> stages = new ArrayList<ViewStageReward>();
    }

    public List<Reward> getDayRewards(int day) {
        List<Reward> list = new ArrayList<Reward>();
        if (day == 1) {
            list.add(new Reward(67698789, 0, 10)); // 凯蒂碎片 x10
            list.add(new Reward(67240179, 0, 10)); // 高级招募令 x10
            list.add(new Reward(67240177, 2, 2));  // 副官经验 3.0K x2
            list.add(new Reward(67240022, 1, 1));  // 1小时加速 x1
            list.add(new Reward(67240036, 1, 1));  // 1小时建筑加速 x1
        } else if (day == 2) {
            list.add(new Reward(67698789, 0, 10)); // 凯蒂碎片 x10
            list.add(new Reward(67240179, 0, 5));  // 高级招募令 x5
            list.add(new Reward(67240177, 2, 3));  // 副官经验 3.0K x3
            list.add(new Reward(67240078, 1, 2));  // 1小时科技研究加速 x2
            list.add(new Reward(67240064, 1, 2));  // 1小时士兵招募加速 x2
        } else {
            list.add(new Reward(67698789, 0, 20)); // 凯蒂碎片 x20
            list.add(new Reward(67240179, 0, 10)); // 高级招募令 x10
            list.add(new Reward(67240177, 2, 5));  // 副官经验 3.0K x5
            list.add(new Reward(67240022, 2, 2));  // 2小时加速 x2
            list.add(new Reward(67239980, 0, 2));  // 黄金礼包 x2
        }
        return list;
    }

    private KaidiState loadOrCreate(long userId) {
        JdbcTemplate tpl = jdbc();
        List<Map<String, Object>> rows = tpl.queryForList(
                "SELECT buy_status, buy_time, claimed_mask FROM user_first_purchase_kaidi WHERE user_id = ?",
                new Object[] { userId });
        KaidiState st = new KaidiState();
        st.userId = userId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.buyStatus = ((Number) r.get("buy_status")).intValue();
            st.buyTime = ((Number) r.get("buy_time")).longValue();
            st.claimedMask = ((Number) r.get("claimed_mask")).intValue();
        } else {
            long now = System.currentTimeMillis() / 1000L;
            tpl.update(
                    "INSERT INTO user_first_purchase_kaidi (user_id, buy_status, buy_time, claimed_mask, updated_at) " +
                    "VALUES (?, 0, 0, 0, ?) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, now });
        }
        return st;
    }

    private void save(KaidiState st) {
        long now = System.currentTimeMillis() / 1000L;
        jdbc().update(
                "INSERT INTO user_first_purchase_kaidi (user_id, buy_status, buy_time, claimed_mask, updated_at) " +
                "VALUES (?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE buy_status = VALUES(buy_status), buy_time = VALUES(buy_time), " +
                "claimed_mask = VALUES(claimed_mask), updated_at = VALUES(updated_at)",
                new Object[] { st.userId, st.buyStatus, st.buyTime, st.claimedMask, now });
    }

    private int unlockedDays(KaidiState st) {
        if (st.buyStatus == 0) {
            return 0;
        }
        long nowSec = System.currentTimeMillis() / 1000L;
        if (st.buyTime <= 0 || nowSec <= st.buyTime) {
            return 1;
        }
        long elapsedDays = (nowSec - st.buyTime) / 86400L;
        return (int) Math.min(3L, 1L + elapsedDays);
    }

    public PanelResult queryPanel(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            KaidiState st = loadOrCreate(user.getId());
            int unlocked = unlockedDays(st);
            PanelResult res = new PanelResult();
            res.buyStatus = st.buyStatus;
            res.rebate = OFFICIAL_REBATE;
            for (int day = 1; day <= 3; day++) {
                ViewStageReward stage = new ViewStageReward();
                boolean claimed = ((st.claimedMask >> (day - 1)) & 1) != 0;
                if (claimed) {
                    stage.status = 2;
                } else if (st.buyStatus == 1 && day <= unlocked) {
                    stage.status = 1;
                } else {
                    stage.status = 0;
                }
                stage.rewards = getDayRewards(day);
                res.stages.add(stage);
            }
            return res;
        }
    }

    public List<Reward> takeDayReward(UserInfo user, int day) {
        if (day < 1 || day > 3) {
            return new ArrayList<Reward>();
        }
        synchronized (lockFor(user.getId())) {
            KaidiState st = loadOrCreate(user.getId());
            if (st.buyStatus == 0) {
                // Local debug / non-SDK fallback: unlock purchase cleanly when explicitly claimed
                st.buyStatus = 1;
                st.buyTime = System.currentTimeMillis() / 1000L;
            }
            int bit = 1 << (day - 1);
            if ((st.claimedMask & bit) != 0) {
                return new ArrayList<Reward>();
            }
            if (day > unlockedDays(st)) {
                return new ArrayList<Reward>();
            }
            List<Reward> rewards = getDayRewards(day);
            RewardService.getInstance().giveRewards(user, rewards);
            st.claimedMask |= bit;
            save(st);
            LoggerService.info("[KaiDiNew] TakeFirstPurchaseRwd uid={} day={} mask={}",
                    user.getId(), day, st.claimedMask);
            return rewards;
        }
    }
}
