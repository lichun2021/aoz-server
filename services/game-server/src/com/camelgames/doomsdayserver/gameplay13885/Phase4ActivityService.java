package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.UserPackageGiftType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUserLog;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserDiligenceTotal;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerLayerData;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.LegendWarKillConfManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ConfWorldBossMilestone;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewActivityPocketItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewCommonWindowPop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewDrBuLangPackPayment;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewGVGRankInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewHeroPackItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewHonorRankEntry;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewWorldBossMilestone;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserDiligenceService;
import com.camelgames.doomsdayserver.service.UserPackageGiftService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService;
import com.camelgames.doomsdayserver.service.newPortfolioActivities.DecorateChrisTreeService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

/**
 * AOZ 1.3.885 Phase 4 Core Service:
 *   1.  61559  CollectHeroPackageReward + Dr_BuLangPack(91) ladder packs & ViewUser.v_c_h_n_p / ActEx.c_h_n_p
 *   2.  71033  WorldBossMilestoneReward + Conf wrd_bs_q_m_c/wrd_bs_i_m_c + QueryUserWorldBoss maxd/miles
 *   3.  72306  GVGRankInfo (2002..2012 Honor Rank boards)
 *   4.  73033  SyncDungeonExplorerLayerData (+ inline d sync for 730028/730031/730036/73025/pickup)
 *   5.  91024  UseParamountSkill (linked to V023 kingdom_paramount_state & ViewUser.p_i)
 *   6.  100067 ConfirmAgeVerify (+ ViewUser.o_age)
 *   7.  730202 QueryCommonActivityPocketPanel (HotActivity 3101)
 *   8.  730203 QueryHotActivityPocketPanel (ActivityCenter 3102)
 *   9.  800026 AWQueryRule (score rules)
 *   10. 840009 RewardDiligenceOneKey (one-key claim diligence zcoins & god reward)
 *   11. 860251 DecorateChrisTreeItemLog (grouped item usage reward log)
 *   12. 892506 ThirdAnniversaryShowAnimation (+ RPCThirdAnniversaryActivity.Response.anim)
 *   13. 920021 GroupPurchasingIndividualPopup (+ GroupPurchasingQuery.Response i_p / n_b_p)
 *   14. 971154 ADWarCrossJoinInternal (delegates to Batch6Wave51Service.adWarCrossJoin)
 *   15. 972001 PowerReminderTime (+ ViewUser.pwr_rt)
 */
public class Phase4ActivityService {

    public static final Phase4ActivityService instance = new Phase4ActivityService();

    // Verified item.xml GIDs
    public static final int ITEM_DR_BULANG_SHARD = 67698710; // Hero 218103810 (Dr. BuLang / 博士) shard
    public static final int ITEM_COMMON_SPEED = 67240022;    // 通用加速 (0=5m, 1=1h, 2=2h)
    public static final int ITEM_RES_BOX = 67240142;         // 资源箱
    public static final int ITEM_SENIOR_RECRUIT = 67240179;  // 高级招募令
    public static final int ITEM_LUCKY_BOX = 67240195;       // 幸运宝箱

    // Dr. BuLang Pack synthetic payment GIDs (PaymentType.Dr_BuLangPack = 91)
    public static final int DR_BULANG_PAY_GID_TIER2 = 6155902; // $4.99
    public static final int DR_BULANG_PAY_GID_TIER4 = 6155904; // $9.99
    public static final int DR_BULANG_PAY_GID_TIER6 = 6155906; // $19.99
    public static final int DR_BULANG_TOTAL_TIERS = 6;

    // Official GActivityType constants from utils/globaltype.txt
    public static final int ACT_TYPE_ADJUTANT_EVOLUTION = 3042;
    public static final int ACT_TYPE_COMMON_WINDOW = 3099;
    public static final int ACT_TYPE_HOT_ACTIVITY = 3101;
    public static final int ACT_TYPE_ACTIVITY_CENTER = 3102;

    // Paramount skill timings (4 hours active, 24 hours CD)
    private static final long PARAMOUNT_SKILL_DURATION_MS = 4L * 3600L * 1000L;
    private static final long PARAMOUNT_SKILL_CD_MS = 24L * 3600L * 1000L;
    private static final long POWER_REMINDER_SUPPRESS_MS = 24L * 3600L * 1000L;

    // WorldBoss 8 damage milestones (Queen / IronFist)
    private static final long[] WB_QUEEN_TARGETS = new long[] {
            100000L, 300000L, 600000L, 1200000L, 2500000L, 5000000L, 10000000L, 20000000L
    };
    private static final long[] WB_IRON_TARGETS = new long[] {
            150000L, 450000L, 900000L, 1800000L, 3500000L, 7000000L, 14000000L, 28000000L
    };

    private final ConcurrentHashMap<Long, Object> userLocks = new ConcurrentHashMap<Long, Object>();
    private final ConcurrentHashMap<Integer, Object> serverLocks = new ConcurrentHashMap<Integer, Object>();

    private volatile List<ConfWorldBossMilestone> cachedQueenMilestones;
    private volatile List<ConfWorldBossMilestone> cachedIronMilestones;

    private Object lockFor(long userId) {
        Object lock = userLocks.get(userId);
        if (lock == null) {
            Object created = new Object();
            Object prev = userLocks.putIfAbsent(userId, created);
            lock = (prev != null) ? prev : created;
        }
        return lock;
    }

    private Object serverLockFor(int serverId) {
        Object lock = serverLocks.get(serverId);
        if (lock == null) {
            Object created = new Object();
            Object prev = serverLocks.putIfAbsent(serverId, created);
            lock = (prev != null) ? prev : created;
        }
        return lock;
    }

    private JdbcTemplate jdbc() {
        return (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> queryRows(String sql, Object... args) {
        JdbcTemplate tpl = jdbc();
        if (tpl == null) {
            return Collections.emptyList();
        }
        return tpl.queryForList(sql, args);
    }

    private int execUpdate(String sql, Object... args) {
        JdbcTemplate tpl = jdbc();
        if (tpl == null) {
            return 0;
        }
        return tpl.update(sql, args);
    }

    private int currentServerId() {
        return ConstantConfig.server_id > 0 ? ConstantConfig.server_id : 1;
    }

    // =========================================================================
    // Static Conf Builders (WorldBoss Milestones: wrd_bs_q_m_c / wrd_bs_i_m_c)
    // =========================================================================

    public List<ConfWorldBossMilestone> getWorldBossQueenMilestoneConfs() {
        if (cachedQueenMilestones == null) {
            cachedQueenMilestones = buildWorldBossMilestoneConfs(WB_QUEEN_TARGETS, false);
        }
        return cachedQueenMilestones;
    }

    public List<ConfWorldBossMilestone> getWorldBossIronMilestoneConfs() {
        if (cachedIronMilestones == null) {
            cachedIronMilestones = buildWorldBossMilestoneConfs(WB_IRON_TARGETS, true);
        }
        return cachedIronMilestones;
    }

    private List<ConfWorldBossMilestone> buildWorldBossMilestoneConfs(long[] targets, boolean isIron) {
        List<ConfWorldBossMilestone> list = new ArrayList<ConfWorldBossMilestone>(targets.length);
        for (int i = 0; i < targets.length; i++) {
            int tier = i + 1;
            ConfWorldBossMilestone c = new ConfWorldBossMilestone();
            c.id = Integer.valueOf(tier);
            c.targetDamage = Long.valueOf(targets[i]);
            List<Reward> rwds = new ArrayList<Reward>();
            rwds.add(new Reward(GlobalType.freeMojo, 100 * tier));
            rwds.add(new Reward(ITEM_COMMON_SPEED, 1, Math.min(20, tier * 2)));
            if (tier >= 3) {
                rwds.add(new Reward(ITEM_SENIOR_RECRUIT, 0, Math.min(10, tier - 1)));
            }
            if (isIron && tier >= 5) {
                rwds.add(new Reward(ITEM_LUCKY_BOX, 0, tier - 3));
            }
            c.rewards = rwds;
            list.add(c);
        }
        return Collections.unmodifiableList(list);
    }

    // =========================================================================
    // Login ViewUser & ActivityExhibitionItem Population
    // =========================================================================

    public void populateLoginViewUser(UserInfo user, ViewUser viewUser) {
        if (user == null || viewUser == null) {
            return;
        }
        long uid = user.getId();
        try {
            MiscStateRow misc = loadOrCreateMiscState(uid);
            // o_age: null means verified / disabled; never blocks gameplay
            viewUser.openAgeVerify = null;
            if (misc.powerReminderTimeMs > 0L) {
                viewUser.powerReminderTime = Long.valueOf(misc.powerReminderTimeMs);
            }
        } catch (Exception e) {
            LoggerService.info("[Phase4] populateLoginViewUser misc skipped uid={}: {}", uid, e.getMessage());
        }

        try {
            // Dr. BuLang Pack payments (v_c_h_n_p)
            viewUser.drBuLangPackPayments = buildDrBuLangPackPayments(uid);
        } catch (Exception e) {
            LoggerService.info("[Phase4] populateLoginViewUser drBuLangPayments skipped uid={}: {}", uid, e.getMessage());
        }

        try {
            // Paramount state (p_i) from V023 kingdom_paramount_state
            int sid = currentServerId();
            RPCPhase2.ViewParamountInfo pi = loadParamountInfo(sid);
            if (pi != null) {
                viewUser.paramountInfo = pi;
            }
        } catch (Exception e) {
            LoggerService.info("[Phase4] populateLoginViewUser paramount skipped uid={}: {}", uid, e.getMessage());
        }

        try {
            // Enrich ActivityExhibitionItem entries for 1.3.885 client (3042/3099/3101/3102)
            List<Long> pocketTips = new ArrayList<Long>();
            if (viewUser.actExItems != null) {
                List<ViewHeroPackItem> heroPacks = null;
                for (ActivityExhibitionItem item : viewUser.actExItems) {
                    if (item == null) {
                        continue;
                    }
                    if (item.type == ACT_TYPE_ADJUTANT_EVOLUTION) {
                        if (heroPacks == null) {
                            heroPacks = buildDrBuLangHeroPackItems(uid);
                        }
                        item.heroPack = heroPacks;
                    } else if (item.type == ACT_TYPE_HOT_ACTIVITY) {
                        List<ViewActivityPocketItem> pItems = queryActivityPocketItems(user, false);
                        item.pocketItems = pItems;
                        if (item.hideMainIcon == null) {
                            item.hideMainIcon = Integer.valueOf(0);
                        }
                        pocketTips.add(Long.valueOf(item.id));
                        pocketTips.add(Long.valueOf(0L));
                    } else if (item.type == ACT_TYPE_ACTIVITY_CENTER) {
                        List<ViewActivityPocketItem> pItems = queryActivityPocketItems(user, true);
                        item.pocketItems = pItems;
                        if (item.hideMainIcon == null) {
                            item.hideMainIcon = Integer.valueOf(0);
                        }
                        pocketTips.add(Long.valueOf(item.id));
                        pocketTips.add(Long.valueOf(0L));
                    } else if (item.type == ACT_TYPE_COMMON_WINDOW && item.commonWindowPop == null) {
                        ViewCommonWindowPop pop = new ViewCommonWindowPop();
                        pop.num = Integer.valueOf(1);
                        pop.level = Integer.valueOf(0);
                        pop.res = "";
                        pop.jump = Integer.valueOf(0);
                        pop.gid = Integer.valueOf(ITEM_DR_BULANG_SHARD);
                        pop.icon = item.icon != null ? item.icon : "icon_201326620";
                        pop.showText = item.desc != null ? item.desc : "";
                        pop.theme = item.actTheme != null ? item.actTheme : Integer.valueOf(1);
                        pop.resType = Integer.valueOf(1);
                        pop.todayPopCount = Integer.valueOf(0);
                        item.commonWindowPop = pop;
                    }
                }
            }
            if (!pocketTips.isEmpty()) {
                viewUser.pocketTipCounts = pocketTips;
            }
        } catch (Exception e) {
            LoggerService.info("[Phase4] populateLoginViewUser actExItems enrich skipped uid={}: {}", uid, e.getMessage());
        }
    }

    // =========================================================================
    // 1. CollectHeroPackageReward (61559) & Dr_BuLangPack (PaymentType = 91)
    // =========================================================================

    public static class HeroPackageRewardResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    private int loadDrBuLangClaimedMask(long userId) {
        List<Map<String, Object>> rows = queryRows(
                "SELECT claimed_mask FROM doomsday_game1.user_phase4_dr_bulang_pack WHERE user_id = ?",
                Long.valueOf(userId));
        if (rows.isEmpty()) {
            execUpdate(
                    "INSERT IGNORE INTO doomsday_game1.user_phase4_dr_bulang_pack (user_id, claimed_mask) VALUES (?, 0)",
                    Long.valueOf(userId));
            return 0;
        }
        Object v = rows.get(0).get("claimed_mask");
        return v instanceof Number ? ((Number) v).intValue() : 0;
    }

    private void saveDrBuLangClaimedMask(long userId, int mask) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_phase4_dr_bulang_pack (user_id, claimed_mask) VALUES (?, ?) "
                        + "ON DUPLICATE KEY UPDATE claimed_mask = VALUES(claimed_mask)",
                Long.valueOf(userId), Integer.valueOf(mask));
    }

    private List<Reward> getDrBuLangTierRewards(int index) {
        List<Reward> rwds = new ArrayList<Reward>();
        if (index == 1) {
            rwds.add(new Reward(ITEM_DR_BULANG_SHARD, 0, 5));
            rwds.add(new Reward(GlobalType.freeMojo, 100));
        } else if (index == 2) {
            rwds.add(new Reward(ITEM_DR_BULANG_SHARD, 0, 15));
            rwds.add(new Reward(GlobalType.freeMojo, 500));
            rwds.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 3));
        } else if (index == 3) {
            rwds.add(new Reward(ITEM_DR_BULANG_SHARD, 0, 10));
            rwds.add(new Reward(ITEM_COMMON_SPEED, 1, 5));
        } else if (index == 4) {
            rwds.add(new Reward(ITEM_DR_BULANG_SHARD, 0, 30));
            rwds.add(new Reward(GlobalType.freeMojo, 1200));
            rwds.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 8));
        } else if (index == 5) {
            rwds.add(new Reward(ITEM_DR_BULANG_SHARD, 0, 15));
            rwds.add(new Reward(ITEM_LUCKY_BOX, 0, 3));
        } else {
            rwds.add(new Reward(ITEM_DR_BULANG_SHARD, 0, 60));
            rwds.add(new Reward(GlobalType.freeMojo, 2500));
            rwds.add(new Reward(ITEM_SENIOR_RECRUIT, 0, 15));
        }
        return rwds;
    }

    public List<ViewHeroPackItem> buildDrBuLangHeroPackItems(long userId) {
        int mask = loadDrBuLangClaimedMask(userId);
        List<ViewHeroPackItem> list = new ArrayList<ViewHeroPackItem>(DR_BULANG_TOTAL_TIERS);
        for (int idx = 1; idx <= DR_BULANG_TOTAL_TIERS; idx++) {
            ViewHeroPackItem item = new ViewHeroPackItem();
            item.index = Integer.valueOf(idx);
            boolean claimed = (mask & (1 << (idx - 1))) != 0;
            item.status = Integer.valueOf(claimed ? 2 : 1);
            if (idx == 2) {
                item.payGid = Integer.valueOf(DR_BULANG_PAY_GID_TIER2);
            } else if (idx == 4) {
                item.payGid = Integer.valueOf(DR_BULANG_PAY_GID_TIER4);
            } else if (idx == 6) {
                item.payGid = Integer.valueOf(DR_BULANG_PAY_GID_TIER6);
            } else {
                item.rewards = getDrBuLangTierRewards(idx);
            }
            list.add(item);
        }
        return list;
    }

    public List<ViewDrBuLangPackPayment> buildDrBuLangPackPayments(long userId) {
        int mask = loadDrBuLangClaimedMask(userId);
        List<ViewDrBuLangPackPayment> list = new ArrayList<ViewDrBuLangPackPayment>(3);
        int[][] tiers = new int[][] {
                { DR_BULANG_PAY_GID_TIER2, 2, 499, 500 },
                { DR_BULANG_PAY_GID_TIER4, 4, 999, 1000 },
                { DR_BULANG_PAY_GID_TIER6, 6, 1999, 2000 }
        };
        for (int[] t : tiers) {
            int gid = t[0];
            int idx = t[1];
            boolean bought = (mask & (1 << (idx - 1))) != 0;
            ViewDrBuLangPackPayment p = new ViewDrBuLangPackPayment();
            p.gid = Integer.valueOf(gid);
            p.price = Float.valueOf(t[2] / 100.0f);
            p.aozCoinPrice = Integer.valueOf(t[3]);
            p.paymentChannel = Integer.valueOf(0);
            p.productId = "com.camelgames.aoz.dr_bulang_" + idx;
            p.leftCount = Integer.valueOf(bought ? 0 : 1);
            p.rewards = getDrBuLangTierRewards(idx);
            list.add(p);
        }
        return list;
    }

    public HeroPackageRewardResult collectHeroPackageReward(UserInfo user, int index) {
        HeroPackageRewardResult res = new HeroPackageRewardResult();
        if (user == null) {
            res.message = "user is null";
            return res;
        }
        if (index < 1 || index > DR_BULANG_TOTAL_TIERS) {
            res.message = "invalid hero package index " + index;
            return res;
        }
        // Paid tiers (2, 4, 6) must be unlocked via Dr_BuLangPack(91) payment
        if (index == 2 || index == 4 || index == 6) {
            res.message = "tier " + index + " requires Dr_BuLangPack(91) purchase";
            return res;
        }
        synchronized (lockFor(user.getId())) {
            int mask = loadDrBuLangClaimedMask(user.getId());
            int bit = 1 << (index - 1);
            if ((mask & bit) != 0) {
                res.message = "hero package tier " + index + " already claimed";
                return res;
            }
            // Enforce sequential unlock: all previous tiers 1..(index-1) must be completed
            int requiredPrevMask = bit - 1;
            if ((mask & requiredPrevMask) != requiredPrevMask) {
                res.message = "previous hero package tier not unlocked yet";
                return res;
            }
            List<Reward> rewards = getDrBuLangTierRewards(index);
            RewardService.getInstance().giveRewards(user, rewards);
            int newMask = mask | bit;
            saveDrBuLangClaimedMask(user.getId(), newMask);

            try {
                CommonResponse.getUpdate(user.getId()).drBuLangPackPayments = buildDrBuLangPackPayments(user.getId());
            } catch (Exception ignored) {
            }

            res.ok = true;
            res.rewards = rewards;
            LoggerService.info("[Phase4] CollectHeroPackageReward(61559) uid={} index={} mask={}",
                    user.getId(), index, newMask);
            return res;
        }
    }

    /**
     * Called by SandboxPayment13885Service when a Dr_BuLangPack(91) order is fulfilled.
     */
    public List<Reward> onDrBuLangPackPurchased(UserInfo user, int gid) {
        if (user == null) {
            return Collections.emptyList();
        }
        int tierIndex;
        if (gid == DR_BULANG_PAY_GID_TIER2 || gid == 6155901 || gid == 91) {
            tierIndex = 2;
        } else if (gid == DR_BULANG_PAY_GID_TIER4 || gid == 6155903) {
            tierIndex = 4;
        } else {
            tierIndex = 6;
        }
        synchronized (lockFor(user.getId())) {
            int mask = loadDrBuLangClaimedMask(user.getId());
            // Ensure tier 1..tierIndex unlocked smoothly if bought directly in sandbox
            int bit = 1 << (tierIndex - 1);
            int newMask = mask | bit;
            if (tierIndex == 2 && (mask & 1) == 0) {
                newMask |= 1;
            }
            saveDrBuLangClaimedMask(user.getId(), newMask);

            List<Reward> rewards = getDrBuLangTierRewards(tierIndex);
            RewardService.getInstance().giveRewards(user, rewards);

            try {
                CommonResponse.getUpdate(user.getId()).drBuLangPackPayments = buildDrBuLangPackPayments(user.getId());
            } catch (Exception ignored) {
            }
            LoggerService.info("[Phase4] Dr_BuLangPack(91) purchased uid={} gid={} tier={} mask={}",
                    user.getId(), gid, tierIndex, newMask);
            return rewards;
        }
    }

    // =========================================================================
    // 2. WorldBossMilestoneReward (71033) & QueryUserWorldBoss maxd/miles
    // =========================================================================

    public static class WorldBossMilestoneState {
        public long maxDamage;
        public int claimedMask;
    }

    public static class WorldBossMilestoneClaimResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message;
        public List<ViewWorldBossMilestone> miles = new ArrayList<ViewWorldBossMilestone>();
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    private int normalizeWorldBossType(Integer actType) {
        if (actType != null && actType.intValue() == ActivityType.WorldBossNew.id()) {
            return ActivityType.WorldBossNew.id();
        }
        return ActivityType.WorldBoss.id();
    }

    private WorldBossMilestoneState loadOrCreateWorldBossState(long userId, int actType, long observedDamage) {
        WorldBossMilestoneState st = new WorldBossMilestoneState();
        List<Map<String, Object>> rows = queryRows(
                "SELECT max_damage, claimed_mask FROM doomsday_game1.user_phase4_worldboss_milestone "
                        + "WHERE user_id = ? AND act_type = ?",
                Long.valueOf(userId), Integer.valueOf(actType));
        if (rows.isEmpty()) {
            long initDamage = Math.max(0L, observedDamage);
            execUpdate(
                    "INSERT IGNORE INTO doomsday_game1.user_phase4_worldboss_milestone "
                            + "(user_id, act_type, max_damage, claimed_mask) VALUES (?, ?, ?, 0)",
                    Long.valueOf(userId), Integer.valueOf(actType), Long.valueOf(initDamage));
            st.maxDamage = initDamage;
            st.claimedMask = 0;
        } else {
            Map<String, Object> row = rows.get(0);
            st.maxDamage = row.get("max_damage") instanceof Number ? ((Number) row.get("max_damage")).longValue() : 0L;
            st.claimedMask = row.get("claimed_mask") instanceof Number ? ((Number) row.get("claimed_mask")).intValue() : 0;
            if (observedDamage > st.maxDamage) {
                st.maxDamage = observedDamage;
                execUpdate(
                        "UPDATE doomsday_game1.user_phase4_worldboss_milestone SET max_damage = ? "
                                + "WHERE user_id = ? AND act_type = ?",
                        Long.valueOf(st.maxDamage), Long.valueOf(userId), Integer.valueOf(actType));
            }
        }
        return st;
    }

    public List<ViewWorldBossMilestone> buildWorldBossMilestones(int actType, long maxDamage, int claimedMask) {
        List<ConfWorldBossMilestone> confs = (actType == ActivityType.WorldBossNew.id())
                ? getWorldBossIronMilestoneConfs()
                : getWorldBossQueenMilestoneConfs();
        List<ViewWorldBossMilestone> list = new ArrayList<ViewWorldBossMilestone>(confs.size());
        for (ConfWorldBossMilestone conf : confs) {
            int id = conf.id.intValue();
            int bit = 1 << (id - 1);
            int status;
            if ((claimedMask & bit) != 0) {
                status = 2; // claimed
            } else if (maxDamage >= conf.targetDamage.longValue()) {
                status = 1; // claimable
            } else {
                status = 0; // not reached
            }
            ViewWorldBossMilestone v = new ViewWorldBossMilestone();
            v.id = Integer.valueOf(id);
            v.status = Integer.valueOf(status);
            list.add(v);
        }
        return list;
    }

    public void populateWorldBossQueryResponse(UserInfo user, Integer actType, Long currentDamage,
            com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryUserWorldBoss.Response response) {
        if (user == null || response == null) {
            return;
        }
        int normType = normalizeWorldBossType(actType);
        long obs = currentDamage != null ? Math.max(0L, currentDamage.longValue()) : 0L;
        synchronized (lockFor(user.getId())) {
            WorldBossMilestoneState st = loadOrCreateWorldBossState(user.getId(), normType, obs);
            response.maxDamage = Long.valueOf(st.maxDamage);
            response.miles = buildWorldBossMilestones(normType, st.maxDamage, st.claimedMask);
        }
    }

    public WorldBossMilestoneClaimResult claimWorldBossMilestone(UserInfo user, Integer actType, Integer milestoneId) {
        WorldBossMilestoneClaimResult res = new WorldBossMilestoneClaimResult();
        if (user == null) {
            res.message = "user is null";
            return res;
        }
        int normType = normalizeWorldBossType(actType);
        List<ConfWorldBossMilestone> confs = (normType == ActivityType.WorldBossNew.id())
                ? getWorldBossIronMilestoneConfs()
                : getWorldBossQueenMilestoneConfs();
        int targetId = milestoneId != null ? milestoneId.intValue() : 1;
        ConfWorldBossMilestone matched = null;
        for (ConfWorldBossMilestone c : confs) {
            if (c.id.intValue() == targetId) {
                matched = c;
                break;
            }
        }
        if (matched == null) {
            res.message = "invalid world boss milestone id " + targetId;
            return res;
        }

        synchronized (lockFor(user.getId())) {
            WorldBossMilestoneState st = loadOrCreateWorldBossState(user.getId(), normType, 0L);
            int bit = 1 << (targetId - 1);
            if ((st.claimedMask & bit) != 0) {
                res.message = "world boss milestone " + targetId + " already claimed";
                return res;
            }
            if (st.maxDamage < matched.targetDamage.longValue()) {
                res.message = "maxDamage " + st.maxDamage + " below target " + matched.targetDamage;
                return res;
            }

            st.claimedMask |= bit;
            execUpdate(
                    "UPDATE doomsday_game1.user_phase4_worldboss_milestone SET claimed_mask = ? "
                            + "WHERE user_id = ? AND act_type = ?",
                    Integer.valueOf(st.claimedMask), Long.valueOf(user.getId()), Integer.valueOf(normType));
            RewardService.getInstance().giveRewards(user, matched.rewards);
            res.ok = true;
            res.rewards = matched.rewards;
            res.miles = buildWorldBossMilestones(normType, st.maxDamage, st.claimedMask);
            LoggerService.info("[Phase4] WorldBossMilestoneReward(71033) uid={} type={} id={} mask={}",
                    user.getId(), normType, targetId, st.claimedMask);
            return res;
        }
    }

    // =========================================================================
    // 3. GVGRankInfo (72306)
    // =========================================================================

    private ViewHonorRankEntry buildUserHonorEntry(UserInfo user, int rankIndex, long score) {
        int sid = currentServerId();
        ViewHonorRankEntry e = new ViewHonorRankEntry();
        e.id = Long.valueOf(user.getId());
        e.serverId = Integer.valueOf(sid);
        e.commonRankIndex = Integer.valueOf(rankIndex);
        e.commonRankScore = Long.valueOf(score);
        ViewUserSimple vus = null;
        try {
            if (ViewService.instance != null) {
                vus = ViewService.instance.createUserInfoView(user.getId());
            }
        } catch (Throwable ignored) {
        }
        e.nickName = (vus != null && vus.name != null) ? vus.name : (user.getName() != null ? user.getName() : ("Commander" + user.getId()));
        e.level = Integer.valueOf(Math.max(1, user.getLevel()));
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        e.cityLevel = Integer.valueOf(wu != null ? Math.max(1, wu.getCityLevel()) : 1);
        e.power = Long.valueOf(wu != null ? Math.max(1000L, wu.getPower()) : 10000L);
        e.icon = (vus != null && vus.icon != null) ? vus.icon : Long.valueOf(1L);
        e.vip = (vus != null && vus.vip != null) ? vus.vip : Integer.valueOf(1);
        if (user.hasAlliance()) {
            AllianceInfo alli = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            if (alli != null) {
                e.allianceId = Long.valueOf(alli.getId());
                e.allianceFullName = alli.getName();
                e.allianceShortName = alli.getShortName();
            }
        }
        return e;
    }

    private ViewHonorRankEntry buildAllianceHonorEntry(UserInfo user, int rankIndex, long score) {
        int sid = currentServerId();
        ViewHonorRankEntry e = new ViewHonorRankEntry();
        AllianceInfo alli = user.hasAlliance() ? AllianceService.instance.getAllianceInfo(user.getAllianceId()) : null;
        e.id = Long.valueOf(alli != null ? alli.getId() : 10001L);
        e.serverId = Integer.valueOf(sid);
        e.commonRankIndex = Integer.valueOf(rankIndex);
        e.commonRankScore = Long.valueOf(score);
        e.name = alli != null && alli.getName() != null ? alli.getName() : "Vanguard";
        e.shortName = alli != null && alli.getShortName() != null ? alli.getShortName() : "VGD";
        e.flag = alli != null && alli.getFlag() != null ? alli.getFlag() : "1";
        e.flagIconBox = "";
        e.swLadderXp = Integer.valueOf((int) Math.min(Integer.MAX_VALUE, Math.max(1000L, score)));
        return e;
    }

    private ViewHonorRankEntry buildWorldHonorEntry(int rankIndex, long score) {
        int sid = currentServerId();
        ViewHonorRankEntry e = new ViewHonorRankEntry();
        e.id = Long.valueOf(sid);
        e.serverId = Integer.valueOf(sid);
        e.worldServerId = Integer.valueOf(sid);
        e.worldServerFlag = Integer.valueOf(1);
        e.flagId = Integer.valueOf(1);
        e.kingdomName = "World #" + sid;
        e.commonRankIndex = Integer.valueOf(rankIndex);
        e.commonRankScore = Long.valueOf(score);
        return e;
    }

    public ViewGVGRankInfo queryGVGRankInfo(UserInfo user, int actType) {
        ViewGVGRankInfo ranks = new ViewGVGRankInfo();
        ViewHonorRankEntry selfUser = buildUserHonorEntry(user, 1, 10000L);
        ViewHonorRankEntry selfAlli = buildAllianceHonorEntry(user, 1, 50000L);
        ViewHonorRankEntry selfWorld = buildWorldHonorEntry(1, 200000L);

        if (actType == 2002) {
            // OccupiedWar (极地远征): l_r = Alliance list, r = self alliance
            ranks.list1.add(selfAlli);
            ranks.self1 = selfAlli;
        } else if (actType == 2003 || actType == 2011) {
            // SurvivalWar / SoloFight (铁血战场 / 个人争霸): 4 stages of user lists
            ranks.list1.add(selfUser);
            ranks.list2.add(selfUser);
            ranks.list3.add(selfUser);
            ranks.list4.add(selfUser);
            ranks.self1 = selfUser;
            ranks.self2 = selfUser;
            ranks.self3 = selfUser;
            ranks.self4 = selfUser;
        } else if (actType == 2004 || actType == 2005) {
            // GVGWar / ThreeKingdom: l_r = Alliance list, l_r2 = User list, r2 = self user
            ranks.list1.add(selfAlli);
            ranks.list2.add(selfUser);
            ranks.self1 = selfAlli;
            ranks.self2 = selfUser;
        } else if (actType == 2006) {
            // Paramount (元首争夺战): l_r = Alliance, l_r2 = Server, l_r3 = User, r3 = self user
            ranks.list1.add(selfAlli);
            ranks.list2.add(selfWorld);
            ranks.list3.add(selfUser);
            ranks.self1 = selfAlli;
            ranks.self2 = selfWorld;
            ranks.self3 = selfUser;
        } else if (actType == 2007 || actType == 2008) {
            // SuperCycle (最强时空 / 最强激战): l_r = User, l_r2 = Alliance, l_r3 = Server, r = self user, r2 = self alli
            ranks.list1.add(selfUser);
            ranks.list2.add(selfAlli);
            ranks.list3.add(selfWorld);
            ranks.self1 = selfUser;
            ranks.self2 = selfAlli;
            ranks.self3 = selfWorld;
        } else if (actType == 2012) {
            // WorldDuel (世界对决): l_r = Server ({s_id, s_f}), l_r2 = Top 3 Users
            ranks.list1.add(selfWorld);
            ranks.list2.add(selfUser);
            ranks.self1 = selfWorld;
            ranks.self2 = selfUser;
        } else {
            // Generic fallback
            ranks.list1.add(selfUser);
            ranks.list2.add(selfAlli);
            ranks.list3.add(selfWorld);
            ranks.self1 = selfUser;
            ranks.self2 = selfAlli;
        }
        return ranks;
    }

    // =========================================================================
    // 4. SyncDungeonExplorerLayerData (73033)
    // =========================================================================

    /**
     * Synchronizes cached client dungeon cell operations (DECacheOperation).
     * Official Lua wire encoding (dungeonexplore/data/deblockdata.txt:200 & deblockitem.txt:583):
     *   op = x * 10000 + y * 100 + status
     *   status: 0=Normal, 1=Opened, 2=Complete (WaitToPick=3 maps to Opened=1)
     */
    public int syncDungeonExplorerLayerData(UserInfo user, List<Integer> ops) {
        if (user == null || ops == null || ops.isEmpty()) {
            return 0;
        }
        synchronized (lockFor(user.getId())) {
            int appliedCount = 0;
            try {
                UserDungeonExplorerLayerData layerData = DungeonExplorerService.instance != null
                        ? DungeonExplorerService.instance.getUserLayerData(user.getId())
                        : null;
                if (layerData != null && layerData.getCellDataMap() != null) {
                    boolean dirty = false;
                    for (Integer rawOp : ops) {
                        if (rawOp == null) {
                            continue;
                        }
                        int op = rawOp.intValue();
                        int x = op / 10000;
                        int y = (op % 10000) / 100;
                        int rawStatus = op % 100;
                        if (x < 0 || x >= DungeonExplorerActivityManager.xWidth
                                || y < 0 || y >= DungeonExplorerActivityManager.yWidth) {
                            continue;
                        }
                        int cellId = DungeonExplorerActivityManager.getIdByXy(x, y);
                        DungeonExplorerCellObject cellObj = layerData.getCellDataMap().get(cellId);
                        if (cellObj == null) {
                            continue;
                        }
                        byte targetState;
                        if (rawStatus == DungeonExplorerCellObject.CellState.Complete.getValue()) {
                            targetState = DungeonExplorerCellObject.CellState.Complete.getValue();
                        } else if (rawStatus == DungeonExplorerCellObject.CellState.Opened.getValue()
                                || rawStatus == 3) {
                            // Empty cells complete immediately when opened
                            if (cellObj.getType() == DungeonExplorerCellObject.CellType.None.getType()) {
                                targetState = DungeonExplorerCellObject.CellState.Complete.getValue();
                            } else {
                                targetState = DungeonExplorerCellObject.CellState.Opened.getValue();
                            }
                        } else {
                            continue;
                        }
                        // Only advance state monotonically: Normal(0) -> Opened(1) -> Complete(2)
                        if (targetState > cellObj.getState()) {
                            cellObj.setState(targetState);
                            dirty = true;
                            appliedCount++;
                        }
                    }
                    if (dirty) {
                        DungeonExplorerService.instance.updateUserLayerData(layerData);
                    }
                }
            } catch (Exception e) {
                LoggerService.info("[Phase4] SyncDungeonExplorerLayerData live layer update skipped uid={}: {}",
                        user.getId(), e.getMessage());
            }

            // Persist audit record in V025 user_phase4_dungeon_sync
            int recorded = Math.max(appliedCount, ops.size());
            try {
                String opsJson = JSON.toJSONString(ops);
                if (opsJson.length() > 2000) {
                    opsJson = opsJson.substring(0, 2000);
                }
                execUpdate(
                        "INSERT INTO doomsday_game1.user_phase4_dungeon_sync (user_id, last_ops_json, total_synced) "
                                + "VALUES (?, ?, ?) "
                                + "ON DUPLICATE KEY UPDATE last_ops_json = VALUES(last_ops_json), "
                                + "total_synced = total_synced + VALUES(total_synced)",
                        Long.valueOf(user.getId()), opsJson, Integer.valueOf(recorded));
            } catch (Exception e) {
                LoggerService.info("[Phase4] SyncDungeonExplorerLayerData DB persist skipped uid={}: {}",
                        user.getId(), e.getMessage());
            }

            LoggerService.info("[Phase4] SyncDungeonExplorerLayerData(73033) uid={} ops={} applied={}",
                    user.getId(), ops.size(), appliedCount);
            return recorded;
        }
    }

    // =========================================================================
    // 5. UseParamountSkill (91024) — linked to V023 kingdom_paramount_state
    // =========================================================================

    public static class ParamountSkillResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message;
        public RPCPhase2.ViewParamountInfo info;
    }

    private ViewUserSimple buildSafeParamountUserSimple(long uid) {
        ViewUserSimple vus = null;
        try {
            if (ViewService.instance != null && uid > 0L) {
                vus = ViewService.instance.createUserInfoView(uid);
            }
        } catch (Throwable ignored) {
        }
        if (vus == null) {
            vus = new ViewUserSimple();
            vus.id = Long.valueOf(uid);
            vus.serverId = Integer.valueOf(currentServerId());
            vus.level = Integer.valueOf(1);
            vus.icon = Long.valueOf(1L);
            UserInfo u = AccountService.instance != null ? AccountService.instance.getUserInfo(uid) : null;
            vus.name = (u != null && u.getName() != null) ? u.getName() : ("Commander" + uid);
        }
        vus.isParamount = Boolean.TRUE;
        return vus;
    }

    public RPCPhase2.ViewParamountInfo loadParamountInfo(int serverId) {
        List<Map<String, Object>> rows = queryRows(
                "SELECT user_id, start_time_ms, end_time_ms, skill_start_ms, skill_end_ms, skill_cd_end_ms "
                        + "FROM doomsday_game1.kingdom_paramount_state WHERE server_id = ?",
                Integer.valueOf(serverId));
        if (rows.isEmpty()) {
            return null;
        }
        Map<String, Object> row = rows.get(0);
        long pUid = row.get("user_id") instanceof Number ? ((Number) row.get("user_id")).longValue() : 0L;
        if (pUid <= 0L) {
            return null;
        }
        RPCPhase2.ViewParamountInfo pi = new RPCPhase2.ViewParamountInfo();
        pi.user = buildSafeParamountUserSimple(pUid);
        pi.startTimeMs = Long.valueOf(row.get("start_time_ms") instanceof Number ? ((Number) row.get("start_time_ms")).longValue() : 0L);
        pi.endTimeMs = Long.valueOf(row.get("end_time_ms") instanceof Number ? ((Number) row.get("end_time_ms")).longValue() : 0L);
        pi.skillStartTimeMs = Long.valueOf(row.get("skill_start_ms") instanceof Number ? ((Number) row.get("skill_start_ms")).longValue() : 0L);
        pi.skillEndTimeMs = Long.valueOf(row.get("skill_end_ms") instanceof Number ? ((Number) row.get("skill_end_ms")).longValue() : 0L);
        pi.skillCdEndTimeMs = Long.valueOf(row.get("skill_cd_end_ms") instanceof Number ? ((Number) row.get("skill_cd_end_ms")).longValue() : 0L);
        return pi;
    }

    public ParamountSkillResult useParamountSkill(UserInfo caller, Integer serverId) {
        ParamountSkillResult res = new ParamountSkillResult();
        if (caller == null) {
            res.message = "caller is null";
            return res;
        }
        int sid = (serverId != null && serverId.intValue() > 0)
                ? serverId.intValue()
                : currentServerId();

        synchronized (serverLockFor(sid)) {
            long nowMs = System.currentTimeMillis();
            long paramountUid = caller.getId();
            long startMs = nowMs;
            long endMs = nowMs + 7L * 24L * 3600L * 1000L;
            long prevCdEndMs = 0L;

            List<Map<String, Object>> rows = queryRows(
                    "SELECT user_id, start_time_ms, end_time_ms, skill_cd_end_ms "
                            + "FROM doomsday_game1.kingdom_paramount_state WHERE server_id = ?",
                    Integer.valueOf(sid));
            if (!rows.isEmpty()) {
                Map<String, Object> row = rows.get(0);
                long dbUid = row.get("user_id") instanceof Number ? ((Number) row.get("user_id")).longValue() : 0L;
                long dbStart = row.get("start_time_ms") instanceof Number ? ((Number) row.get("start_time_ms")).longValue() : 0L;
                long dbEnd = row.get("end_time_ms") instanceof Number ? ((Number) row.get("end_time_ms")).longValue() : 0L;
                prevCdEndMs = row.get("skill_cd_end_ms") instanceof Number ? ((Number) row.get("skill_cd_end_ms")).longValue() : 0L;
                if (dbUid > 0L) {
                    paramountUid = dbUid;
                }
                if (dbStart > 0L) {
                    startMs = dbStart;
                }
                if (dbEnd > nowMs) {
                    endMs = dbEnd;
                }
            }

            if (prevCdEndMs > nowMs) {
                res.message = "paramount skill is on cooldown until " + prevCdEndMs;
                return res;
            }

            long skillStartMs = nowMs;
            long skillEndMs = nowMs + PARAMOUNT_SKILL_DURATION_MS;
            long skillCdEndMs = nowMs + PARAMOUNT_SKILL_CD_MS;

            execUpdate(
                    "INSERT INTO doomsday_game1.kingdom_paramount_state "
                            + "(server_id, user_id, appointed_by, start_time_ms, end_time_ms, skill_start_ms, skill_end_ms, skill_cd_end_ms) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                            + "ON DUPLICATE KEY UPDATE user_id = VALUES(user_id), "
                            + "start_time_ms = VALUES(start_time_ms), end_time_ms = VALUES(end_time_ms), "
                            + "skill_start_ms = VALUES(skill_start_ms), skill_end_ms = VALUES(skill_end_ms), "
                            + "skill_cd_end_ms = VALUES(skill_cd_end_ms)",
                    Integer.valueOf(sid), Long.valueOf(paramountUid), Long.valueOf(caller.getId()),
                    Long.valueOf(startMs), Long.valueOf(endMs), Long.valueOf(skillStartMs),
                    Long.valueOf(skillEndMs), Long.valueOf(skillCdEndMs));

            RPCPhase2.ViewParamountInfo pi = new RPCPhase2.ViewParamountInfo();
            pi.user = buildSafeParamountUserSimple(paramountUid);
            pi.startTimeMs = Long.valueOf(startMs);
            pi.endTimeMs = Long.valueOf(endMs);
            pi.skillStartTimeMs = Long.valueOf(skillStartMs);
            pi.skillEndTimeMs = Long.valueOf(skillEndMs);
            pi.skillCdEndTimeMs = Long.valueOf(skillCdEndMs);

            try {
                CommonResponse.getUpdate(caller.getId()).paramountInfo = pi;
            } catch (Exception ignored) {
            }

            res.ok = true;
            res.info = pi;
            LoggerService.info("[Phase4] UseParamountSkill(91024) uid={} sid={} skillEndMs={}",
                    caller.getId(), sid, skillEndMs);
            return res;
        }
    }

    // =========================================================================
    // 6. ConfirmAgeVerify (100067) & 15. PowerReminderTime (972001) &
    // 12. ThirdAnniversaryShowAnimation (892506) & 13. GroupPurchasingIndividualPopup (920021)
    // =========================================================================

    public static class MiscStateRow {
        public boolean ageVerified;
        public long powerReminderTimeMs;
        public long groupBuyPopupActId;
        public boolean groupBuyPopupShown;
        public Set<Long> shownAnimActIds = new LinkedHashSet<Long>();
    }

    private MiscStateRow loadOrCreateMiscState(long userId) {
        MiscStateRow st = new MiscStateRow();
        List<Map<String, Object>> rows = queryRows(
                "SELECT age_verified, power_reminder_time_ms, group_buy_popup_act_id, "
                        + "group_buy_popup_shown, shown_anim_act_ids_json "
                        + "FROM doomsday_game1.user_phase4_misc_state WHERE user_id = ?",
                Long.valueOf(userId));
        if (rows.isEmpty()) {
            execUpdate(
                    "INSERT IGNORE INTO doomsday_game1.user_phase4_misc_state (user_id) VALUES (?)",
                    Long.valueOf(userId));
            return st;
        }
        Map<String, Object> row = rows.get(0);
        st.ageVerified = row.get("age_verified") instanceof Number && ((Number) row.get("age_verified")).intValue() != 0;
        st.powerReminderTimeMs = row.get("power_reminder_time_ms") instanceof Number
                ? ((Number) row.get("power_reminder_time_ms")).longValue() : 0L;
        st.groupBuyPopupActId = row.get("group_buy_popup_act_id") instanceof Number
                ? ((Number) row.get("group_buy_popup_act_id")).longValue() : 0L;
        st.groupBuyPopupShown = row.get("group_buy_popup_shown") instanceof Number
                && ((Number) row.get("group_buy_popup_shown")).intValue() != 0;
        Object rawAnim = row.get("shown_anim_act_ids_json");
        if (rawAnim != null) {
            try {
                JSONArray arr = JSON.parseArray(String.valueOf(rawAnim));
                if (arr != null) {
                    for (int i = 0; i < arr.size(); i++) {
                        st.shownAnimActIds.add(arr.getLong(i));
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return st;
    }

    public boolean confirmAgeVerify(UserInfo user) {
        if (user == null) {
            return false;
        }
        synchronized (lockFor(user.getId())) {
            execUpdate(
                    "INSERT INTO doomsday_game1.user_phase4_misc_state (user_id, age_verified) VALUES (?, 1) "
                            + "ON DUPLICATE KEY UPDATE age_verified = 1",
                    Long.valueOf(user.getId()));
            try {
                CommonResponse.getUpdate(user.getId()).openAgeVerify = null;
            } catch (Exception ignored) {
            }
            LoggerService.info("[Phase4] ConfirmAgeVerify(100067) uid={}", user.getId());
            return true;
        }
    }

    public long setPowerReminderTime(UserInfo user) {
        if (user == null) {
            return 0L;
        }
        synchronized (lockFor(user.getId())) {
            long untilMs = System.currentTimeMillis() + POWER_REMINDER_SUPPRESS_MS;
            execUpdate(
                    "INSERT INTO doomsday_game1.user_phase4_misc_state (user_id, power_reminder_time_ms) VALUES (?, ?) "
                            + "ON DUPLICATE KEY UPDATE power_reminder_time_ms = VALUES(power_reminder_time_ms)",
                    Long.valueOf(user.getId()), Long.valueOf(untilMs));
            try {
                CommonResponse.getUpdate(user.getId()).powerReminderTime = Long.valueOf(untilMs);
            } catch (Exception ignored) {
            }
            LoggerService.info("[Phase4] PowerReminderTime(972001) uid={} pwr_rt={}", user.getId(), untilMs);
            return untilMs;
        }
    }

    public boolean markThirdAnniversaryShowAnimation(UserInfo user, Long activityId) {
        if (user == null) {
            return false;
        }
        long aid = activityId != null ? activityId.longValue() : 0L;
        synchronized (lockFor(user.getId())) {
            MiscStateRow st = loadOrCreateMiscState(user.getId());
            st.shownAnimActIds.add(Long.valueOf(aid));
            String json = JSON.toJSONString(new ArrayList<Long>(st.shownAnimActIds));
            execUpdate(
                    "UPDATE doomsday_game1.user_phase4_misc_state SET shown_anim_act_ids_json = ? WHERE user_id = ?",
                    json, Long.valueOf(user.getId()));
            LoggerService.info("[Phase4] ThirdAnniversaryShowAnimation(892506) uid={} aid={}", user.getId(), aid);
            return true;
        }
    }

    public boolean shouldShowThirdAnniversaryAnimation(long userId, long activityId) {
        try {
            MiscStateRow st = loadOrCreateMiscState(userId);
            return !st.shownAnimActIds.contains(Long.valueOf(activityId))
                    && !st.shownAnimActIds.contains(Long.valueOf(0L));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean markGroupPurchasingIndividualPopup(UserInfo user) {
        if (user == null) {
            return false;
        }
        long curActId = 0L;
        try {
            GroupPurchasingAct act = GroupPurchasingDataManager.instance != null
                    ? GroupPurchasingDataManager.instance.getCurAct()
                    : null;
            if (act != null) {
                curActId = act.getActId();
            }
        } catch (Exception ignored) {
        }
        synchronized (lockFor(user.getId())) {
            execUpdate(
                    "INSERT INTO doomsday_game1.user_phase4_misc_state "
                            + "(user_id, group_buy_popup_act_id, group_buy_popup_shown) VALUES (?, ?, 1) "
                            + "ON DUPLICATE KEY UPDATE group_buy_popup_act_id = VALUES(group_buy_popup_act_id), "
                            + "group_buy_popup_shown = 1",
                    Long.valueOf(user.getId()), Long.valueOf(curActId));
            LoggerService.info("[Phase4] GroupPurchasingIndividualPopup(920021) uid={} actId={}", user.getId(), curActId);
            return true;
        }
    }

    public boolean isGroupPurchasingIndividualPopupShown(long userId, long curActId) {
        try {
            MiscStateRow st = loadOrCreateMiscState(userId);
            if (!st.groupBuyPopupShown) {
                return false;
            }
            return curActId == 0L || st.groupBuyPopupActId == 0L || st.groupBuyPopupActId == curActId;
        } catch (Exception e) {
            return false;
        }
    }

    // =========================================================================
    // 7 & 8. Activity Pocket Panels (730202 Common / 730203 Hot)
    // =========================================================================

    public List<ViewActivityPocketItem> queryActivityPocketItems(UserInfo user, boolean isActivityCenter) {
        List<ViewActivityPocketItem> items = new ArrayList<ViewActivityPocketItem>();
        if (user == null) {
            return items;
        }
        try {
            List<ActivityExhibitionItem> all = ActivityConfManager.instance != null
                    ? ActivityConfManager.instance.getActivityExhibitionList(user.getLanguage())
                    : Collections.<ActivityExhibitionItem>emptyList();
            long nowSec = System.currentTimeMillis() / 1000L;
            int seq = 1;
            for (ActivityExhibitionItem ex : all) {
                if (ex == null) {
                    continue;
                }
                if (ex.type == ACT_TYPE_HOT_ACTIVITY || ex.type == ACT_TYPE_ACTIVITY_CENTER
                        || ex.type == ACT_TYPE_COMMON_WINDOW) {
                    continue;
                }
                if (ex.endTime > 0 && ex.endTime < nowSec) {
                    continue;
                }
                // Partition: ActivityCenter (3102) hosts core/major events, HotActivity (3101) hosts hot/light events;
                // include all currently active items in their respective pocket with clean weight sorting.
                boolean belongs = isActivityCenter
                        ? (ex.type < 3050 || ex.recommend == Boolean.TRUE)
                        : (ex.type >= 3040 || ex.recommend == Boolean.TRUE);
                if (!belongs) {
                    continue;
                }
                ViewActivityPocketItem p = new ViewActivityPocketItem();
                p.id = Integer.valueOf(seq++);
                p.actType = Integer.valueOf(ex.type);
                p.activityId = Long.valueOf(ex.id);
                p.icon = ex.icon != null ? ex.icon : "";
                p.startTime = Long.valueOf(ex.startTime);
                p.endTime = Long.valueOf(ex.endTime);
                p.weight = Integer.valueOf(ex.weight != null ? ex.weight.intValue() : 10);
                items.add(p);
            }
            Collections.sort(items, new Comparator<ViewActivityPocketItem>() {
                @Override
                public int compare(ViewActivityPocketItem a, ViewActivityPocketItem b) {
                    int wb = b.weight != null ? b.weight.intValue() : 0;
                    int wa = a.weight != null ? a.weight.intValue() : 0;
                    if (wb != wa) {
                        return Integer.compare(wb, wa);
                    }
                    return Long.compare(a.activityId != null ? a.activityId.longValue() : 0L,
                            b.activityId != null ? b.activityId.longValue() : 0L);
                }
            });
        } catch (Exception e) {
            LoggerService.info("[Phase4] queryActivityPocketItems skipped uid={}: {}", user.getId(), e.getMessage());
        }
        return items;
    }

    // =========================================================================
    // 9. AWQueryRule (800026)
    // =========================================================================

    public RPCPhase4.AWQueryRuleResponse queryAWRule() {
        RPCPhase4.AWQueryRuleResponse resp = new RPCPhase4.AWQueryRuleResponse();
        try {
            List<Integer> ss = LegendWarKillConfManager.getLevelScoreList(1);
            List<Integer> ms = LegendWarKillConfManager.getLevelScoreList(2);
            if (ss != null && !ss.isEmpty()) {
                resp.soldierScore.addAll(ss);
            }
            if (ms != null && !ms.isEmpty()) {
                resp.monsterScore.addAll(ms);
            }
        } catch (Exception ignored) {
        }
        if (resp.soldierScore.isEmpty()) {
            resp.soldierScore.addAll(Arrays.asList(1, 2, 3, 5, 8, 12, 18, 25, 35, 50, 70, 100));
        }
        if (resp.monsterScore.isEmpty()) {
            resp.monsterScore.addAll(Arrays.asList(10, 20, 35, 50, 75, 100, 150, 200, 300, 500));
        }
        return resp;
    }

    // =========================================================================
    // 10. RewardDiligenceOneKey (840009)
    // =========================================================================

    public RPCPhase4.RewardDiligenceOneKeyResponse rewardDiligenceOneKey(UserInfo user) {
        RPCPhase4.RewardDiligenceOneKeyResponse resp = new RPCPhase4.RewardDiligenceOneKeyResponse();
        if (user == null) {
            return resp;
        }
        synchronized (lockFor(user.getId())) {
            UserDiligenceTotal diligenceTotal = UserDiligenceService.instance.findDiligenceTotal(user.getId());
            if (diligenceTotal == null) {
                resp.currentValue = Integer.valueOf(0);
                return resp;
            }
            List<Integer> stepStatus = diligenceTotal.getStepStatus();
            List<Integer> godRewardsZcoin = GlobalConf.instance.getGodRewardsZcoin();
            int godRewardsNum = GlobalConf.instance.getGodRewardsNum();

            int totalZcoin = 0;
            if (stepStatus != null && godRewardsZcoin != null) {
                for (int i = 0; i < stepStatus.size(); i++) {
                    if (stepStatus.get(i) != null && stepStatus.get(i).intValue() == 1) {
                        stepStatus.set(i, 2);
                        int valIdx = i * 2 + 1;
                        if (valIdx < godRewardsZcoin.size()) {
                            totalZcoin += godRewardsZcoin.get(valIdx).intValue();
                        }
                    }
                }
            }

            List<Reward> claimedGodRewards = new ArrayList<Reward>();
            boolean claimedGod = false;
            if (godRewardsNum > 0 && diligenceTotal.getValue() >= godRewardsNum) {
                diligenceTotal.setValue(Math.max(diligenceTotal.getValue() - godRewardsNum, 0));
                if (stepStatus != null) {
                    for (int i = 0; i < stepStatus.size(); i++) {
                        stepStatus.set(i, 0);
                    }
                }
                List<Reward> godRewards = GlobalConf.instance.getGodRewards();
                if (godRewards != null && !godRewards.isEmpty()) {
                    claimedGodRewards.addAll(godRewards);
                    RewardService.getInstance().giveRewards(user, claimedGodRewards);
                }
                claimedGod = true;
            }

            if (totalZcoin > 0) {
                RewardService.getInstance().giveReward(user, GlobalType.zcoin.id(), totalZcoin);
                resp.zcoinReward = new Reward(GlobalType.zcoin.id(), 0, totalZcoin);
            }

            if (claimedGod) {
                UserDiligenceService.instance.refreshDiligenceTotalSteps(diligenceTotal, true);
                if (user.hasAlliance()) {
                    try {
                        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
                        List<Integer> list = GlobalConf.instance.getDiligencePackageGifts();
                        if (members != null && list != null && list.size() >= 4) {
                            for (AllianceMember member : members) {
                                RandomElementFactory<Reward> randoms = new RandomElementFactory<Reward>();
                                for (int idx = 0; idx + 3 < list.size(); idx += 4) {
                                    Reward rw = new Reward(list.get(idx), ConfUtil.getDataLevel(list.get(idx + 1)), list.get(idx + 2));
                                    randoms.add(rw, list.get(idx + 3));
                                }
                                List<Reward> giveRewards = Lists.newArrayList();
                                RewardUtil.combine(giveRewards, randoms.get());
                                UserPackageGiftService.instance.createPackageGift(
                                        user.getId(), UserPackageGiftType.Diligence, member.getUserId(),
                                        AccountExtService.instance.getAnonymousSendPackageGift(user.getId()),
                                        giveRewards, "", 0);
                            }
                        }
                    } catch (Exception e) {
                        LoggerService.info("[Phase4] DiligenceOneKey alliance gift skipped uid={}: {}",
                                user.getId(), e.getMessage());
                    }
                }
            } else if (totalZcoin > 0) {
                UserDiligenceService.instance.update(diligenceTotal);
            }

            try {
                CommonResponse.getUpdate(user.getId()).diligenceTotalValue = diligenceTotal.getValue();
                UserDiligenceService.instance.checkCanReward(user.getId());
            } catch (Exception ignored) {
            }

            resp.currentValue = Integer.valueOf(diligenceTotal.getValue());
            resp.godRewards = claimedGodRewards;
            if (diligenceTotal.getStepStatus() != null) {
                resp.stepStatus = new ArrayList<Integer>(diligenceTotal.getStepStatus());
            }
            LoggerService.info("[Phase4] RewardDiligenceOneKey(840009) uid={} zcoin={} god={} curVal={}",
                    user.getId(), totalZcoin, claimedGod, diligenceTotal.getValue());
            return resp;
        }
    }

    // =========================================================================
    // 11. DecorateChrisTreeItemLog (860251)
    // =========================================================================

    /**
     * Aggregates user's DecorateChrisTreeUserLog rows by consumed item GID for activityId.
     * Matches official Lua ui/activity/newgroupactivity/dd_mb_activity_ngitems_log.txt:18-43:
     *   response.i_l = Map<itemGid, List<Reward>>
     *   Each list contains one entry with reward.gid == itemGid (total used count)
     *   plus all aggregated random rewards received from using that item.
     */
    public Map<Integer, List<Reward>> queryDecorateChrisTreeItemLog(UserInfo user, Long activityId) {
        Map<Integer, List<Reward>> grouped = new LinkedHashMap<Integer, List<Reward>>();
        if (user == null) {
            return grouped;
        }
        long targetActId = activityId != null ? activityId.longValue() : 0L;
        List<DecorateChrisTreeUserLog> logs = null;
        try {
            if (DecorateChrisTreeService.instance != null
                    && DecorateChrisTreeService.instance.getStorageManager() != null) {
                logs = DecorateChrisTreeService.instance.getStorageManager()
                        .query(DecorateChrisTreeUserLog.class, user.getId());
            }
        } catch (Exception e) {
            LoggerService.info("[Phase4] DecorateChrisTreeUserLog storage query fallback uid={}: {}",
                    user.getId(), e.getMessage());
        }
        if (logs == null || logs.isEmpty()) {
            return grouped;
        }

        Map<Integer, Integer> usedCounts = new LinkedHashMap<Integer, Integer>();
        Map<Integer, List<Reward>> lootByItem = new LinkedHashMap<Integer, List<Reward>>();

        for (DecorateChrisTreeUserLog log : logs) {
            if (log == null) {
                continue;
            }
            if (targetActId > 0L && log.getActivityId() != targetActId) {
                continue;
            }
            List<Reward> costs = log.getCostReward();
            if (costs == null || costs.isEmpty()) {
                continue;
            }
            Reward cost = costs.get(0);
            int itemGid = cost.getId();
            int cnt = Math.max(1, cost.getCount());
            Integer prev = usedCounts.get(itemGid);
            usedCounts.put(itemGid, Integer.valueOf((prev != null ? prev.intValue() : 0) + cnt));

            List<Reward> acc = lootByItem.get(itemGid);
            if (acc == null) {
                acc = new ArrayList<Reward>();
                lootByItem.put(itemGid, acc);
            }
            if (log.getRandomReward() != null && !log.getRandomReward().isEmpty()) {
                for (Reward rw : log.getRandomReward()) {
                    if (rw != null && rw.getId() != itemGid) {
                        RewardUtil.combine(acc, new Reward(rw.getId(), rw.getLevel(), rw.getCount()));
                    }
                }
            }
        }

        for (Map.Entry<Integer, Integer> entry : usedCounts.entrySet()) {
            int itemGid = entry.getKey().intValue();
            int totalUsed = entry.getValue().intValue();
            List<Reward> combined = new ArrayList<Reward>();
            // Client scans for reward.gid == id to extract itemInfo & remove from rewardList
            combined.add(new Reward(itemGid, 0, totalUsed));
            List<Reward> loots = lootByItem.get(itemGid);
            if (loots != null) {
                combined.addAll(loots);
            }
            grouped.put(Integer.valueOf(itemGid), combined);
        }
        return grouped;
    }
}
