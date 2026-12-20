package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFirstPurchaseKaidi.ViewStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFirstPurchasePayment;
import com.camelgames.doomsdayserver.service.AOZCoinPayService;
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
    public static final long KAIDI_NEW_ACTIVITY_ID = 9100030L;
    public static final int KAIDI_NEW_PAY_GID = 10001;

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

    /**
     * Build official 1.3.885 FirstPurchasePayment (ViewCreate.f_p_b) for KaiDiNew (3100).
     */
    public ViewFirstPurchasePayment buildFirstPurchasePaymentView(UserInfo user) {
        if (user == null) {
            return null;
        }
        ViewFirstPurchasePayment view = new ViewFirstPurchasePayment();
        view.gid = KAIDI_NEW_PAY_GID;
        String ch = PaymentConfManager.instance.getPaymentChannel(user.getLoginChannel());
        view.paymentChannel = (ch != null && !ch.isEmpty()) ? ch : "camel_google";
        view.productId = "com.camelgames.aoz.pack1";
        view.price = user.isRMBClient() ? 6.0f : 0.99f;
        view.type = PaymentType.KaiDiNew.id();
        view.discount = OFFICIAL_REBATE;
        view.rewards = getDayRewards(1);
        view.aozCoinPrice = AOZCoinPayService.getAOZCoinFromUsd(0.99f);
        return view;
    }

    /**
     * Build official 1.3.885 Event Hall item for KaiDiNew (type=3100, icon_novicepack_1).
     * Matches official screenshot: 新指挥官礼包-凯蒂 / 获得极品副官凯蒂\n属性：降低敌军攻击，打击敌军主力部队.
     */
    public ActivityExhibitionItem buildKaiDiNewExhibitionItem(UserInfo user) {
        if (user == null) {
            return null;
        }
        KaidiState st;
        try {
            synchronized (lockFor(user.getId())) {
                st = loadOrCreate(user.getId());
            }
        } catch (Exception e) {
            LoggerService.error("[KaiDiNew] buildKaiDiNewExhibitionItem load failed uid=" + user.getId(), e);
            return null;
        }
        // Hide only after all 3 days are claimed (bitmask 0b111 = 7)
        if ((st.claimedMask & 0x7) == 0x7) {
            return null;
        }
        long nowSec = System.currentTimeMillis() / 1000L;
        ActivityExhibitionItem item = new ActivityExhibitionItem();
        item.id = KAIDI_NEW_ACTIVITY_ID;
        item.type = ActivityType.KaiDiNew.id();
        item.icon = "icon_novicepack_1";
        item.background = "activity_tyrannosaurus";
        item.banner = "";
        item.startTime = nowSec - 86400L;
        item.endTime = nowSec + 1471L * 86400L + 21L * 3600L;
        item.hideMainIcon = 0;

        GameLanguage lang = user.getLanguage();
        if (lang == GameLanguage.zh_CN) {
            item.title = "新指挥官礼包-凯蒂";
            item.desc = "获得极品副官凯蒂\n属性：降低敌军攻击，打击敌军主力部队";
            item.content = "新指挥官礼包";
        } else if (lang == GameLanguage.zh_TW) {
            item.title = "新指揮官禮包-凱蒂";
            item.desc = "獲得極品副官凱蒂\n屬性：降低敵軍攻擊，打擊敵軍主力部隊";
            item.content = "新指揮官禮包";
        } else {
            item.title = "New Commander Pack - Katie";
            item.desc = "Get Elite Officer Katie\nEffect: Reduces enemy Attack and strikes main enemy forces";
            item.content = "New Pack";
        }
        return item;
    }

    /**
     * Event Hall / right-HUD red dot for claimable KaiDiNew days.
     */
    public List<Long> getKaiDiNewActTips(long userId) {
        List<Long> list = new ArrayList<Long>();
        try {
            KaidiState st;
            synchronized (lockFor(userId)) {
                st = loadOrCreate(userId);
            }
            if (st.buyStatus != 1) {
                return list;
            }
            int unlocked = unlockedDays(st);
            long claimable = 0L;
            for (int day = 1; day <= unlocked; day++) {
                if (((st.claimedMask >> (day - 1)) & 1) == 0) {
                    claimable++;
                }
            }
            if (claimable > 0L) {
                list.add(KAIDI_NEW_ACTIVITY_ID);
                list.add(claimable);
            }
        } catch (Exception e) {
            // non-fatal
        }
        return list;
    }
}
