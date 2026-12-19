package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PaymentConf;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreatePaymentOrder;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPay3PartyReceipt;
import com.camelgames.doomsdayserver.rpc.impl.UraniumWishCardActivityHandler;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.view.ViewReceiptResult;
import com.camelgames.tools.ApplicationBeanFactory;
import com.google.common.base.Strings;

/**
 * Local Sandbox / Non-SDK Direct-Buy Payment Service (Scheme A).
 *
 * - Controlled by JVM system property `aoz.sandbox.pay` (default "true" in local/dev).
 *   When real third-party SDKs (Google/Apple/WeChat/Alipay) are integrated later,
 *   set `-Daoz.sandbox.pay=false` to disable all sandbox payment handling cleanly.
 * - Supports BOTH:
 *   1. All 2,273 legacy XML payment GIDs (MonthCard, WeekCard, Mojo, Packages, etc.)
 *      via real PaymentService.processReceiptResult -> paySuccess.
 *   2. All AOZ 1.3.885 new activity synthetic GIDs (KaiDiNew, TitanPlan, RisingSunStore,
 *      MagicWorkshop BP, SignInBP, OneWeekSignIn, Pinball, DigOres, ActSheep, TDG,
 *      SelectRedPackage, ShootTarget, TDArena, NumberFormation, HurrOp, FightBoss,
 *      Uncharted_MA, UraniumWishCard, OccupiedWar, CampaignFight, WorldDuel, MatchWar, etc.)
 *      by creating a real PaymentOrder, updating activity unlock state in MySQL,
 *      granting real Rewards via RewardService, and returning PaySuccess + rewards popup.
 */
public class SandboxPayment13885Service {

    public static final SandboxPayment13885Service instance = new SandboxPayment13885Service();
    public static final String SANDBOX_SOURCE = "sandbox_test";

    private final ConcurrentHashMap<Long, Object> userLocks = new ConcurrentHashMap<Long, Object>();

    public static boolean isEnabled() {
        return !"false".equalsIgnoreCase(System.getProperty("aoz.sandbox.pay", "true"));
    }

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

    private void safeJdbcUpdate(String sql, Object... args) {
        try {
            JdbcTemplate tpl = jdbc();
            if (tpl != null) {
                tpl.update(sql, args);
            }
        } catch (Exception e) {
            LoggerService.info("[SandboxPay] optional SQL update skipped: {} err={}", sql, e.getMessage());
        }
    }

    private float parseUsdPrice(RPCCreatePaymentOrder.Request request) {
        if (request != null && !Strings.isNullOrEmpty(request.currencyAmount)) {
            try {
                float v = Float.parseFloat(request.currencyAmount.replaceAll("[^0-9.]", ""));
                if (v > 0f && v < 10000f) {
                    return v;
                }
            } catch (Exception ignored) {
            }
        }
        if (request != null && !Strings.isNullOrEmpty(request.displayCurrency)) {
            try {
                String cleaned = request.displayCurrency.replaceAll("[^0-9.]", "");
                if (!cleaned.isEmpty()) {
                    float v = Float.parseFloat(cleaned);
                    if (v > 0f && v < 10000f) {
                        // Convert CNY display (e.g. ¥6.00, ¥30.00, ¥68.00) back to approximate USD
                        if (request.displayCurrency.contains("¥") || request.displayCurrency.contains("￥")) {
                            return Math.max(0.99f, Math.round((v / 6.5f) * 100f) / 100f);
                        }
                        return v;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        int gid = request != null ? request.gid : 0;
        if (gid == 10001) return 0.99f;
        if (gid == Phase2SocialAndCityService.CLAIM_ALL_WEEKCARD_GID || gid == PaymentType.ClaimAllWeekCard.id()) return 14.99f;
        if (gid == Phase4ActivityService.DR_BULANG_PAY_GID_TIER2 || gid == PaymentType.Dr_BuLangPack.id()) return 4.99f;
        if (gid == Phase4ActivityService.DR_BULANG_PAY_GID_TIER4) return 9.99f;
        if (gid == Phase4ActivityService.DR_BULANG_PAY_GID_TIER6) return 19.99f;
        if (Phase5MinigameService.isUnchartedTalentPayGid(gid)) return Phase5MinigameService.getUnchartedTalentPayPrice(gid);
        if (gid == 7302201 || gid == 7302101) return 4.99f;
        if (gid == 7302202 || gid == 7302102) return 9.99f;
        if (gid == 7302203 || gid == 7302103) return 19.99f;
        return 4.99f;
    }

    /**
     * Create a persisted PaymentOrder for any 1.3.885 synthetic GID not present in legacy XML configs.
     */
    public RPCCreatePaymentOrder.Response createSandboxOrder(UserInfo user, RPCCreatePaymentOrder.Request request) {
        int gid = request != null ? request.gid : 0;
        float usdPrice = parseUsdPrice(request);

        PaymentOrder order = new PaymentOrder();
        order.setUserId(user.getId());
        order.setGid(gid);
        order.setPaymentType(PaymentType.pack);
        order.setPaymentChannel("sandbox");
        order.setCreateTime(System.currentTimeMillis());
        order.setStatus(0);
        order.setAmmount(usdPrice);
        order.setGameUUID(UUID.randomUUID().toString());
        if (request != null && !Strings.isNullOrEmpty(request.displayCurrency)) {
            order.setDisplayCurrency(request.displayCurrency);
        }
        if (request != null && !Strings.isNullOrEmpty(request.currencyType)) {
            order.setLocalCurrencyType(request.currencyType);
        }
        PaymentService.instance.getDbTool().save(order);
        String orderId = String.format("%d_%d_%d_sbx", user.getId(), gid, order.getId());
        order.setOrderId(orderId);
        PaymentService.instance.updatePaymentOrder(order);

        LoggerService.info("[SandboxPay] Created 1.3.885 sandbox order uid={} gid={} price={} orderId={}",
                user.getId(), gid, usdPrice, orderId);

        RPCCreatePaymentOrder.Response resp = new RPCCreatePaymentOrder.Response();
        resp.gameOrderId = orderId;
        resp.gameUUID = order.getGameUUID();
        return resp;
    }

    /**
     * Credit 1.3.885 recharge-triggered activities on ANY successful payment (both legacy XML Gold/Pack
     * purchases and 1.3.885 synthetic sandbox pack purchases):
     *  1. StoredValue (储值有礼, Batch4ShopService): +goldAmount
     *  2. AllianceCumulativeRecharge (联盟累充, Stage1GameplayService): +floor(goldAmount / 10) (10黄金=1积分)
     */
    public void creditRechargeActivitiesOnPay(UserInfo user, int goldAmount) {
        if (user == null || goldAmount <= 0) {
            return;
        }
        try {
            Batch4ShopService.instance.addStoredValueRecharge(user, goldAmount);
        } catch (Exception e) {
            LoggerService.info("[SandboxPay] credit StoredValue skipped uid={} gold={}: {}",
                    user.getId(), goldAmount, e.getMessage());
        }
        try {
            int alliancePoints = Math.max(1, goldAmount / 10);
            Stage1GameplayService.instance.addAllianceRechargeScore(user, 0L, alliancePoints);
        } catch (Exception e) {
            LoggerService.info("[SandboxPay] credit AllianceRecharge skipped uid={} gold={}: {}",
                    user.getId(), goldAmount, e.getMessage());
        }
        try {
            int msPoints = Math.max(10, goldAmount / 5);
            Phase2SocialAndCityService.instance.addGiftPackMilestoneScore(user, msPoints);
        } catch (Exception e) {
            LoggerService.info("[SandboxPay] credit GiftPackMilestone skipped uid={} gold={}: {}",
                    user.getId(), goldAmount, e.getMessage());
        }
    }

    /**
     * Build a verified sandbox receipt for legacy XML GIDs (MonthCard, WeekCard, Mojo, Packages, etc.)
     * so they pass through the exact real PaymentService.processReceiptResult -> paySuccess pipeline.
     */
    public RPCPaymentReceipt.Response buildLegacySandboxReceipt(UserInfo user, String gameOrderId) {
        RPCPaymentReceipt.Response resp = new RPCPaymentReceipt.Response();
        ViewReceiptResult result = new ViewReceiptResult();
        resp.result = result;

        PaymentOrder order = PaymentService.instance.findPaymentOrder(gameOrderId);
        if (order == null || order.getUserId() != user.getId()) {
            result.status = 0;
            return resp;
        }
        String sourceOrderId = SANDBOX_SOURCE + "_" + gameOrderId;
        if (PaymentService.instance.isPaymentExist(SANDBOX_SOURCE, sourceOrderId)) {
            result.status = 4; // duplicate
            return resp;
        }
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        if (conf == null) {
            result.status = 0;
            return resp;
        }
        result.gameOrderId = gameOrderId;
        result.sourceOrderId = sourceOrderId;
        result.itemId = conf.getProductId();
        result.status = 3; // sandbox success
        LoggerService.info("[SandboxPay] Legacy XML order verified uid={} gid={} productId={} orderId={}",
                user.getId(), order.getGid(), conf.getProductId(), gameOrderId);
        return resp;
    }

    /**
     * Fulfill a 1.3.885 synthetic sandbox order directly (returns null if the order belongs to a legacy XML PaymentConf).
     */
    public RPCPay3PartyReceipt.Response tryFulfill13885SandboxOrder(UserInfo user, String gameOrderId) {
        PaymentOrder order = PaymentService.instance.findPaymentOrder(gameOrderId);
        if (order == null || order.getUserId() != user.getId()) {
            return null;
        }
        // If this order maps to a real legacy XML PaymentConf, let legacy PaymentService.processReceiptResult handle it!
        boolean isSyntheticOrder = "sandbox".equals(order.getPaymentChannel())
                || (gameOrderId != null && gameOrderId.endsWith("_sbx"));
        if (!isSyntheticOrder) {
            PaymentConf legacyConf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
            if (legacyConf != null) {
                return null;
            }
        }

        synchronized (lockFor(user.getId())) {
            // Re-read under lock for idempotency
            PaymentOrder fresh = PaymentService.instance.findPaymentOrder(gameOrderId);
            if (fresh == null) {
                fresh = order;
            }
            if (fresh.getStatus() == 2 || fresh.getStatus() == 3) {
                RPCPay3PartyReceipt.Response dup = new RPCPay3PartyReceipt.Response();
                dup.status = 4;
                dup.gid = fresh.getGid();
                dup.gameOrderId = gameOrderId;
                dup.sandBox = Boolean.TRUE;
                return dup;
            }

            int gid = fresh.getGid();
            float price = fresh.getAmmount() > 0f ? fresh.getAmmount() : 4.99f;
            List<Reward> granted = new ArrayList<Reward>();
            PaymentType resolvedPayType = PaymentType.pack;

            if (gid == 10001) {
                // KaiDiNew (最佳拍档 3日首充): unlock buy_status=1 + grant Day 1 rewards
                resolvedPayType = PaymentType.KaiDiNew;
                List<Reward> day1 = FirstPurchaseKaidiService.instance.takeDayReward(user, 1);
                if (day1 != null && !day1.isEmpty()) {
                    granted.addAll(day1);
                } else {
                    granted.add(new Reward(GlobalType.freeMojo, 150));
                    RewardService.getInstance().giveRewards(user, granted);
                }
            } else if (gid == Phase2SocialAndCityService.CLAIM_ALL_WEEKCARD_GID
                    || gid == PaymentType.ClaimAllWeekCard.id()
                    || (gid >= 134229100 && gid <= 134229119)) {
                // ClaimAllWeekCard (一键周卡 PaymentType=110): activate/extend all 5 core week cards + grant immediate bonus rewards
                resolvedPayType = PaymentType.ClaimAllWeekCard;
                List<Reward> bundleRewards = com.camelgames.doomsdayserver.service.WeekCardService.instance.activateAllWeekCards(user);
                if (bundleRewards != null && !bundleRewards.isEmpty()) {
                    granted.addAll(bundleRewards);
                } else {
                    granted.add(new Reward(GlobalType.freeMojo, 4000));
                    granted.add(new Reward(Phase2SocialAndCityService.ITEM_COMMON_SPEED, 1, 5));
                }
                RewardService.getInstance().giveRewards(user, granted);
                LoggerService.info("[SandboxPay] ClaimAllWeekCard(110) fulfilled uid={} gid={} rewards={}",
                        user.getId(), gid, granted.size());
            } else if ((gid >= 6155901 && gid <= 6155909) || gid == PaymentType.Dr_BuLangPack.id()) {
                // Dr_BuLangPack (布朗博士阶梯礼包 PaymentType=91): unlock ladder tier & grant Dr. BuLang shards + Gold + recruits
                resolvedPayType = PaymentType.Dr_BuLangPack;
                List<Reward> bulangRewards = Phase4ActivityService.instance.onDrBuLangPackPurchased(user, gid);
                if (bulangRewards != null && !bulangRewards.isEmpty()) {
                    granted.addAll(bulangRewards);
                } else {
                    granted.add(new Reward(Phase4ActivityService.ITEM_DR_BULANG_SHARD, 0, 15));
                    granted.add(new Reward(GlobalType.freeMojo, 500));
                    RewardService.getInstance().giveRewards(user, granted);
                }
                LoggerService.info("[SandboxPay] Dr_BuLangPack(91) fulfilled uid={} gid={} rewards={}",
                        user.getId(), gid, granted.size());
            } else if (Phase5MinigameService.isUnchartedTalentPayGid(gid)) {
                // UnchartedTalent (迷境超级天赋礼包 PaymentType=62): unlock super talent 3001..3005 & grant talent points + Gold
                resolvedPayType = PaymentType.UnchartedTalent;
                List<Reward> talentRewards = Phase5MinigameService.instance.onUnchartedTalentPurchased(user, gid, gameOrderId);
                if (talentRewards != null && !talentRewards.isEmpty()) {
                    granted.addAll(talentRewards);
                } else {
                    granted.add(new Reward(GlobalType.freeMojo, 300));
                    granted.add(new Reward(Phase5MinigameService.ITEM_UNCHARTED_TALENT_POINT, 0, 5));
                    RewardService.getInstance().giveRewards(user, granted);
                }
                LoggerService.info("[SandboxPay] UnchartedTalent(62) fulfilled uid={} gid={} rewards={}",
                        user.getId(), gid, granted.size());
            } else if (gid >= 7302100 && gid <= 7302299) {
                // TitanPlan (泰坦养成计划): ensure row, unlock bought=1 & lock_gid, return PaymentType.TitanPlan (134)
                resolvedPayType = PaymentType.TitanPlan;
                int packGid = (gid >= 7302200) ? (gid - 7302100) : gid;
                try {
                    Gameplay13885Service.instance.queryTitanPlan(user, 0L);
                } catch (Exception ignored) {
                }
                safeJdbcUpdate(
                        "UPDATE user_titan_plan SET bought = 1, lock_gid = CASE WHEN lock_gid = 0 THEN select_gid ELSE lock_gid END WHERE user_id = ?",
                        user.getId());
                granted.add(new Reward(GlobalType.freeMojo, Math.max(300, Math.round(price * 100f))));
                granted.add(new Reward(67240368, 0, 10)); // 泰坦装备合金
                RewardService.getInstance().giveRewards(user, granted);
                LoggerService.info("[SandboxPay] TitanPlan unlocked uid={} packGid={}", user.getId(), packGid);
            } else if (gid >= 9302401 && gid <= 9302499) {
                // MonthPay / SignInRecharge (月度连充 补签 & 每日礼包): advance user_month_pay sign_days + grant Gold & items
                try {
                    Gameplay13885Service.instance.queryMonthPayPanel(user, 0L);
                } catch (Exception ignored) {
                }
                safeJdbcUpdate(
                        "UPDATE user_month_pay SET sign_days = LEAST(30, sign_days + 1), total_claims = total_claims + 1 WHERE user_id = ?",
                        user.getId());
                if (gid == 9302499) {
                    resolvedPayType = PaymentType.MonthPayRetro;
                    granted.add(new Reward(GlobalType.freeMojo, 500));
                    granted.add(new Reward(67240179, 0, 2)); // 高级招募令
                } else {
                    resolvedPayType = PaymentType.MonthPayPack;
                    if (gid == 9302401) {
                        granted.add(new Reward(GlobalType.freeMojo, 200));
                        granted.add(new Reward(67240022, 0, 5));
                        granted.add(new Reward(67240178, 0, 2));
                    } else if (gid == 9302402) {
                        granted.add(new Reward(GlobalType.freeMojo, 1000));
                        granted.add(new Reward(67240179, 0, 2));
                        granted.add(new Reward(67240022, 1, 12));
                    } else {
                        granted.add(new Reward(GlobalType.freeMojo, 2500));
                        granted.add(new Reward(67240179, 0, 5));
                        granted.add(new Reward(67240195, 0, 3));
                    }
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9303001 && gid <= 9303006) {
                // ShootTarget / DrawLucky (打靶抽奖子弹礼包): grant real ShootTarget bullets (67240522) + Gold
                resolvedPayType = PaymentType.ShootTarget;
                int bullets;
                int goldCount;
                if (gid == 9303001) { bullets = 5; goldCount = 60; }
                else if (gid == 9303002) { bullets = 25; goldCount = 300; }
                else if (gid == 9303003) { bullets = 60; goldCount = 600; }
                else if (gid == 9303004) { bullets = 130; goldCount = 1200; }
                else if (gid == 9303005) { bullets = 350; goldCount = 3000; }
                else { bullets = 750; goldCount = 6000; }
                granted.add(new Reward(Batch5GameplayAService.OFFICIAL_ITEM_SHOOT_AMMO, 0, bullets));
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9302000 && gid <= 9302099) {
                // TreasureDiggingGame (寻宝奇兵 9302091..9302093): grant real shovels (67240415) + pickaxes + Gold
                resolvedPayType = PaymentType.TreasureDiggingGame;
                int shovels;
                int goldCount;
                if (gid == 9302091) { shovels = 5; goldCount = 150; }
                else if (gid == 9302092) { shovels = 20; goldCount = 600; }
                else { shovels = 50; goldCount = 1500; }
                try {
                    Stage3GameplayService.instance.queryDigOres(user, 0L);
                } catch (Exception ignored) {
                }
                safeJdbcUpdate("UPDATE user_dig_ores SET pickaxes = pickaxes + ? WHERE user_id = ?", shovels, user.getId());
                granted.add(new Reward(Stage3GameplayService.ITEM_DIG_NORMAL_SHOVEL, 0, shovels));
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                if (gid == 9302091) {
                    granted.add(new Reward(67240022, 1, 3));
                } else {
                    granted.add(new Reward(67240179, 0, gid == 9302092 ? 3 : 8));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9711000 && gid <= 9711099) {
                // HurrOpBP (飓风行动 BP 9711099): unlock user_hurr_op.bp_bought = 1 + grant Gold & recruits
                resolvedPayType = PaymentType.HurrOpBP;
                try {
                    Batch5GameplayBService.instance.queryHurrOpInfo(user, 0L);
                } catch (Exception ignored) {
                }
                safeJdbcUpdate("UPDATE doomsday_game1.user_hurr_op SET bp_bought = 1 WHERE user_id = ?", user.getId());
                granted.add(new Reward(GlobalType.freeMojo, 1000));
                granted.add(new Reward(67240179, 0, 5));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9711300 && gid <= 9711399) {
                // HurrOpLottery (飓风行动抽奖 9711391..9711393): grant lottery draw tokens + Gold + recruits
                resolvedPayType = PaymentType.HurrOpLottery;
                int tokenGid = Batch5GameplayBService.instance.resolveLotteryCostItemGid();
                int tokenCnt;
                int goldCount;
                int recruitCnt;
                if (gid == 9711391) { tokenCnt = 5; goldCount = 150; recruitCnt = 1; }
                else if (gid == 9711392) { tokenCnt = 20; goldCount = 600; recruitCnt = 5; }
                else { tokenCnt = 50; goldCount = 1500; recruitCnt = 10; }
                granted.add(new Reward(tokenGid, 0, tokenCnt));
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                granted.add(new Reward(67240179, 0, recruitCnt));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9302200 && gid <= 9302295) {
                // FightBossActivity Pay (玩具大冒险/打BOSS 充气锤礼包 9302291..9302293)
                resolvedPayType = PaymentType.FightBossAct_Pay;
                int hammers;
                int goldCount;
                if (gid == 9302291) { hammers = 5; goldCount = 150; }
                else if (gid == 9302292) { hammers = 25; goldCount = 600; }
                else { hammers = 60; goldCount = 1500; }
                granted.add(new Reward(Batch5GameplayAService.ITEM_FIGHTBOSS_AMMO, 0, hammers));
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9302296 && gid <= 9302299) {
                // FightBossActivity BoxPay (打BOSS 特惠礼盒 9302296..9302298)
                resolvedPayType = PaymentType.FightBossAct_BoxPay;
                int hammers;
                int goldCount;
                int recruits;
                if (gid == 9302296) { hammers = 15; goldCount = 600; recruits = 3; }
                else if (gid == 9302297) { hammers = 35; goldCount = 1500; recruits = 8; }
                else { hammers = 80; goldCount = 3200; recruits = 15; }
                granted.add(new Reward(Batch5GameplayAService.ITEM_FIGHTBOSS_AMMO, 0, hammers));
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                granted.add(new Reward(67240179, 0, recruits));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9400500 && gid <= 9400599) {
                // Uncharted_MA (割草月度活动 9400591..9400593): grant real 割草活动币 (67240410) + Gold + recruits
                resolvedPayType = PaymentType.unrivaledMonthly;
                int coinCnt;
                int goldCount;
                int recruits;
                if (gid == 9400591) { coinCnt = 100; goldCount = 150; recruits = 0; }
                else if (gid == 9400592) { coinCnt = 500; goldCount = 600; recruits = 3; }
                else { coinCnt = 1200; goldCount = 1500; recruits = 8; }
                granted.add(new Reward(GlobalType.itemUnrialedMonthlyCoin.id(), 0, coinCnt));
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                if (recruits > 0) {
                    granted.add(new Reward(67240179, 0, recruits));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9306000 && gid <= 9306099) {
                // ExpeditionPrepare (全球争霸备战 9306091..9306093): grant Gold + speedups + recruits
                resolvedPayType = PaymentType.expeditionPrepare;
                int goldCount;
                int speedCnt;
                int recruits;
                if (gid == 9306091) { goldCount = 150; speedCnt = 3; recruits = 1; }
                else if (gid == 9306092) { goldCount = 600; speedCnt = 10; recruits = 3; }
                else { goldCount = 1500; speedCnt = 25; recruits = 8; }
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                granted.add(new Reward(67240022, 1, speedCnt));
                granted.add(new Reward(67240179, 0, recruits));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 101 && gid <= 399) {
                // RisingSunStore (旭日商店): mark item bought & grant rewards without double-charging Gold
                resolvedPayType = PaymentType.risingSunStore;
                int groupType = gid / 100;
                int giftId = gid % 100;
                try {
                    Batch2GameplayService.RisingSunStoreResult rs =
                            Batch2GameplayService.instance.takeRisingSunRewardByPayment(user, groupType, giftId);
                    if (rs != null && rs.grantedRewards != null && !rs.grantedRewards.isEmpty()) {
                        granted.addAll(rs.grantedRewards);
                    }
                } catch (Exception e) {
                    LoggerService.info("[SandboxPay] RisingSunStore fallback grant uid={} gid={}: {}", user.getId(), gid, e.getMessage());
                }
                if (granted.isEmpty()) {
                    granted.add(new Reward(GlobalType.freeMojo, Math.max(150, Math.round(price * 60f))));
                    granted.add(new Reward(67240179, 0, 2)); // 高级招募令
                    RewardService.getInstance().giveRewards(user, granted);
                }
            } else if (gid >= 6310090 && gid <= 6310099) {
                // GiveFlower (鲜花庆典商店): grant real Flower Coins (67502349), Love Gift (67502354), Super Rocket (67502352)
                resolvedPayType = PaymentType.fifthAnniversaryGiveFlower;
                int flowerCoins;
                int loveGifts;
                int rockets;
                if (gid == 6310091) { flowerCoins = 100; loveGifts = 2; rockets = 0; }
                else if (gid == 6310092) { flowerCoins = 500; loveGifts = 5; rockets = 1; }
                else if (gid == 6310093) { flowerCoins = 1200; loveGifts = 10; rockets = 2; }
                else if (gid == 6310094) { flowerCoins = 2500; loveGifts = 20; rockets = 5; }
                else if (gid == 6310095) { flowerCoins = 6500; loveGifts = 50; rockets = 10; }
                else { flowerCoins = 15000; loveGifts = 100; rockets = 25; }
                granted.add(new Reward(67502349, 1, flowerCoins)); // 鲜花币
                if (loveGifts > 0) granted.add(new Reward(67502354, 1, loveGifts)); // 爱心礼物
                if (rockets > 0) granted.add(new Reward(67502352, 1, rockets)); // 超级火箭
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9301200 && gid <= 9301299) {
                // UraniumWishCard (铀矿许愿卡): unlock fallback paid status + grant real Uranium (67174437) & Gold
                UraniumWishCardActivityHandler.markFallbackPaid(user.getId());
                resolvedPayType = PaymentType.uraniumWishCard;
                granted.add(new Reward(GlobalType.highEnergeOre.id(), 0, 300)); // 高能矿石/铀矿
                granted.add(new Reward(GlobalType.freeMojo, 500));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9713500 && gid <= 9713599) {
                // MagicWorkshop (魔法工坊 BP/礼包): unlock BP via Stage2GameplayService + return MagicWorkBP (115)
                resolvedPayType = PaymentType.MagicWorkBP;
                try {
                    Stage2GameplayService.instance.unlockMagicBp(user, 0L);
                } catch (Exception e) {
                    LoggerService.info("[SandboxPay] MagicWorkshop unlockMagicBp skipped uid={}: {}", user.getId(), e.getMessage());
                }
                granted.add(new Reward(67502378, 0, 5)); // 魔法工坊体力
                granted.add(new Reward(GlobalType.freeMojo, 500));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9706190 && gid <= 9706199) {
                // Pinball (末日弹珠 BP / 弹珠商店礼包)
                if (gid == 9706199) {
                    resolvedPayType = PaymentType.pinballBPPay;
                    try {
                        Stage3GameplayService.instance.queryPinball(user, 0L);
                    } catch (Exception ignored) {
                    }
                    safeJdbcUpdate("UPDATE user_pinball SET bp_unlocked = 1 WHERE user_id = ?", user.getId());
                    granted.add(new Reward(Stage3GameplayService.ITEM_PINBALL_BALL, 0, 20));
                    granted.add(new Reward(GlobalType.freeMojo, 1000));
                } else {
                    resolvedPayType = PaymentType.pinballPay;
                    int ballCount;
                    int goldCount;
                    if (gid == 9706191) { ballCount = 5; goldCount = 60; }
                    else if (gid == 9706192) { ballCount = 20; goldCount = 300; }
                    else if (gid == 9706193) { ballCount = 45; goldCount = 600; }
                    else if (gid == 9706194) { ballCount = 100; goldCount = 1200; }
                    else if (gid == 9706195) { ballCount = 260; goldCount = 3000; }
                    else { ballCount = 550; goldCount = 6000; }
                    granted.add(new Reward(Stage3GameplayService.ITEM_PINBALL_BALL, 0, ballCount));
                    granted.add(new Reward(GlobalType.freeMojo, goldCount));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9301390 && gid <= 9301399) {
                // AdjutantLottery / HeroLottery (筹备军需礼包): add real draw coins + Gold
                resolvedPayType = PaymentType.heroLottery;
                int coinCount;
                int goldCount;
                if (gid == 9301391) { coinCount = 1; goldCount = 60; }
                else if (gid == 9301392) { coinCount = 5; goldCount = 300; }
                else if (gid == 9301393) { coinCount = 10; goldCount = 600; }
                else if (gid == 9301394) { coinCount = 25; goldCount = 1200; }
                else if (gid == 9301395) { coinCount = 60; goldCount = 3000; }
                else { coinCount = 130; goldCount = 6000; }
                Stage2GameplayService.instance.addAdjutantCoins(user, 0L, coinCount);
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                granted.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, Math.max(1, coinCount / 5)));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9712090 && gid <= 9712099) {
                // CollectionCard (9712099) vs CollectionLimitGift (9712090..9712098)
                if (gid == 9712099) {
                    resolvedPayType = PaymentType.CollectionCard;
                    try {
                        Stage2GameplayService.instance.queryCollection(user);
                    } catch (Exception ignored) {
                    }
                    safeJdbcUpdate("UPDATE user_collection SET wish_progress = wish_progress + 20 WHERE user_id = ?", user.getId());
                    granted.add(new Reward(Stage2GameplayService.ITEM_COLLECTION_HIGH, 0, 10));
                    granted.add(new Reward(Stage2GameplayService.ITEM_COLLECTION_NORMAL, 0, 20));
                    granted.add(new Reward(GlobalType.freeMojo, 500));
                } else {
                    resolvedPayType = PaymentType.collectionLimitGift;
                    int highCnt;
                    int normCnt;
                    int goldCount;
                    if (gid == 9712091) { highCnt = 5; normCnt = 10; goldCount = 60; }
                    else if (gid == 9712092) { highCnt = 15; normCnt = 20; goldCount = 300; }
                    else if (gid == 9712093) { highCnt = 30; normCnt = 30; goldCount = 600; }
                    else if (gid == 9712094) { highCnt = 60; normCnt = 50; goldCount = 1200; }
                    else if (gid == 9712095) { highCnt = 150; normCnt = 100; goldCount = 3000; }
                    else { highCnt = 320; normCnt = 200; goldCount = 6000; }
                    granted.add(new Reward(Stage2GameplayService.ITEM_COLLECTION_HIGH, 0, highCnt));
                    granted.add(new Reward(Stage2GameplayService.ITEM_COLLECTION_NORMAL, 0, normCnt));
                    granted.add(new Reward(GlobalType.freeMojo, goldCount));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9701090 && gid <= 9701099) {
                // ActSheep (末日消消重组助力礼包): grant REAL 移出(67240449) + 撤回(67240450) + 重构(67240451) props + Gold!
                resolvedPayType = PaymentType.actSheep;
                int propCount = (gid == 9701091) ? 2 : (gid == 9701092 ? 5 : 10);
                int goldCount = (gid == 9701091) ? 150 : (gid == 9701092 ? 600 : 1500);
                safeJdbcUpdate("UPDATE user_sheep_game SET power = power + 5 WHERE user_id = ?", user.getId());
                granted.add(new Reward(Stage3GameplayService.ITEM_SHEEP_POP, 0, propCount));     // 移出 67240449
                granted.add(new Reward(Stage3GameplayService.ITEM_SHEEP_UNDO, 0, propCount));    // 撤回 67240450
                granted.add(new Reward(Stage3GameplayService.ITEM_SHEEP_SHUFFLE, 0, propCount)); // 重构 67240451
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9700090 && gid <= 9700099) {
                // DigOres (掘金奇兵): differentiate BP (9700099 -> DigOresBp=97) vs shop packs (9700091..9700096 -> DigOresGift=96)
                try {
                    Stage3GameplayService.instance.queryDigOres(user, 0L);
                } catch (Exception ignored) {
                }
                if (gid == 9700099) {
                    resolvedPayType = PaymentType.DigOresBp;
                    safeJdbcUpdate("UPDATE user_dig_ores SET bp_unlocked = 1, pickaxes = pickaxes + 20 WHERE user_id = ?", user.getId());
                    granted.add(new Reward(Stage3GameplayService.ITEM_DIG_AXE, 0, 20));
                    granted.add(new Reward(GlobalType.freeMojo, 1000));
                    granted.add(new Reward(67240179, 0, 3));
                } else {
                    resolvedPayType = PaymentType.DigOresGift;
                    int axes;
                    int goldCount;
                    if (gid == 9700091) { axes = 5; goldCount = 60; }
                    else if (gid == 9700092) { axes = 20; goldCount = 300; }
                    else if (gid == 9700093) { axes = 45; goldCount = 600; }
                    else if (gid == 9700094) { axes = 100; goldCount = 1200; }
                    else if (gid == 9700095) { axes = 250; goldCount = 3000; }
                    else { axes = 500; goldCount = 6000; }
                    safeJdbcUpdate("UPDATE user_dig_ores SET pickaxes = pickaxes + ? WHERE user_id = ?", axes, user.getId());
                    granted.add(new Reward(Stage3GameplayService.ITEM_DIG_AXE, 0, axes));
                    granted.add(new Reward(GlobalType.freeMojo, goldCount));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 8300300 && gid <= 8300399) {
                // SignInBP (8300301 / 8300399 -> fifthAnniversaryBp=83) vs OneWeekSignIn (8300311 -> OneWeekSignIn=120)
                try {
                    Stage1GameplayService.instance.querySignInBp(user, 0L);
                    Batch4ActivityService.instance.queryOneWeekSignIn(user, 0L);
                } catch (Exception ignored) {
                }
                if (gid == 8300311) {
                    resolvedPayType = PaymentType.OneWeekSignIn;
                    safeJdbcUpdate("UPDATE user_one_week_signin SET bp_unlocked = 1 WHERE user_id = ?", user.getId());
                    safeJdbcUpdate("UPDATE user_signin_bp SET bp_unlocked = 1 WHERE user_id = ?", user.getId());
                } else {
                    resolvedPayType = PaymentType.fifthAnniversaryBp;
                    safeJdbcUpdate("UPDATE user_signin_bp SET bp_unlocked = 1 WHERE user_id = ?", user.getId());
                }
                granted.add(new Reward(GlobalType.freeMojo, 500));
                granted.add(new Reward(67240179, 0, 3));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 8304100 && gid <= 8304199) {
                // TDArena (塔防争霸 BP=8304199 -> towerDefenceArenaBP=136; items=8304101..8304198 -> towerDefenceArenaItem=135)
                if (gid == 8304199) {
                    resolvedPayType = PaymentType.towerDefenceArenaBP;
                    try {
                        Batch5GameplayBService.instance.queryTdArenaUserData(user, 0L);
                    } catch (Exception ignored) {
                    }
                    safeJdbcUpdate("UPDATE doomsday_game1.user_td_arena SET bp_bought = 1 WHERE user_id = ?", user.getId());
                    granted.add(new Reward(GlobalType.freeMojo, 500));
                    granted.add(new Reward(67829805, 0, 5)); // 核弹
                } else if (gid >= 8304101 && gid <= 8304109) {
                    resolvedPayType = PaymentType.towerDefenceArenaItem;
                    granted.add(new Reward(67829805, 0, Math.max(2, Math.round(price * 2f))));
                    granted.add(new Reward(GlobalType.freeMojo, Math.max(100, Math.round(price * 100f))));
                } else if (gid >= 8304111 && gid <= 8304119) {
                    resolvedPayType = PaymentType.towerDefenceArenaItem;
                    granted.add(new Reward(67829810, 0, Math.max(2, Math.round(price * 2f))));
                    granted.add(new Reward(GlobalType.freeMojo, Math.max(100, Math.round(price * 100f))));
                } else {
                    resolvedPayType = PaymentType.towerDefenceArenaItem;
                    granted.add(new Reward(67829804, 0, Math.max(3, Math.round(price * 3f))));
                    granted.add(new Reward(GlobalType.freeMojo, Math.max(100, Math.round(price * 100f))));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9700290 && gid <= 9700299) {
                // NumberFormation (秘仪千机双倍BP 9700299 -> DoubleBp=137): fix real column `bp_bought`
                resolvedPayType = PaymentType.DoubleBp;
                try {
                    Batch5GameplayBService.instance.queryCombinedActPanel(user, 0L);
                } catch (Exception ignored) {
                }
                safeJdbcUpdate("UPDATE doomsday_game1.user_number_formation SET bp_bought = 1 WHERE user_id = ?", user.getId());
                granted.add(new Reward(GlobalType.freeMojo, 500));
                granted.add(new Reward(67240179, 0, 5));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9712290 && gid <= 9712299) {
                // BlindBox (惊喜盲盒/盲盒派对/盲盒音游礼包 + 9712298 BP1 / 9712299 BP2)
                if (gid == 9712298 || gid == 9712299) {
                    int bpIdx = (gid == 9712299) ? 2 : 1;
                    resolvedPayType = (bpIdx == 2) ? PaymentType.AUBp2 : PaymentType.AUBp1;
                    Stage1GameplayService.instance.unlockBlindBoxMultipleConsumeBp(user.getId(), bpIdx);
                    granted.add(new Reward(Batch4ActivityService.ITEM_BLINDBOX_COIN, 0, bpIdx == 2 ? 30 : 15));
                    granted.add(new Reward(GlobalType.freeMojo, bpIdx == 2 ? 1200 : 600));
                } else {
                    resolvedPayType = PaymentType.blindBoxCoin;
                    int coinCnt;
                    int partyNoteCnt;
                    int guitarCnt;
                    int goldCount;
                    if (gid == 9712291) { coinCnt = 5; partyNoteCnt = 2; guitarCnt = 2; goldCount = 60; }
                    else if (gid == 9712292) { coinCnt = 20; partyNoteCnt = 5; guitarCnt = 5; goldCount = 300; }
                    else if (gid == 9712293) { coinCnt = 45; partyNoteCnt = 10; guitarCnt = 10; goldCount = 600; }
                    else if (gid == 9712294) { coinCnt = 100; partyNoteCnt = 20; guitarCnt = 20; goldCount = 1200; }
                    else if (gid == 9712295) { coinCnt = 260; partyNoteCnt = 40; guitarCnt = 40; goldCount = 3000; }
                    else { coinCnt = 550; partyNoteCnt = 80; guitarCnt = 80; goldCount = 6000; }
                    granted.add(new Reward(Batch4ActivityService.ITEM_BLINDBOX_COIN, 0, coinCnt));
                    granted.add(new Reward(Batch4ActivityService.OFFICIAL_ITEM_PARTY_NOTE, 0, partyNoteCnt));
                    granted.add(new Reward(Batch4ActivityService.OFFICIAL_ITEM_ROCK_GUITAR, 0, guitarCnt));
                    granted.add(new Reward(GlobalType.freeMojo, goldCount));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9713200 && gid <= 9713299) {
                // SelectRedPackage (9713201..9713289 -> RedEnvelope=114) vs RedPacket (9713290..9713299 -> RedPacket=111)
                resolvedPayType = (gid >= 9713290) ? PaymentType.RedPacket : PaymentType.redEnvelope;
                try {
                    Batch4ActivityService.instance.sendSelectedRedEnvelope(user, 0L, false);
                } catch (Exception e) {
                    LoggerService.info("[SandboxPay] SelectRedPackage sendSelectedRedEnvelope skipped uid={} gid={}: {}",
                            user.getId(), gid, e.getMessage());
                }
                granted.add(new Reward(67240152, 0, gid == 9713292 ? 3 : 2)); // 联盟红包
                granted.add(new Reward(GlobalType.freeMojo, Math.max(300, Math.round(price * 80f))));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 9707001 && gid <= 9707010) {
                // HeroBonds (副官羁绊礼包 9707001..9707010 -> HeroBonds=104): grant featured 3 heroes' shards + Gold
                resolvedPayType = PaymentType.HeroBonds;
                int tier = Math.max(1, gid - 9707000);
                int shardCnt = Math.min(50, 5 * tier);
                int goldCount = Math.max(300, Math.round(price * 100f));
                // Match featured bond b4 heroes (218103810, 218103819, 218103821) -> shards 67698710, 67698719, 67698721
                granted.add(new Reward(67698710, 0, shardCnt));
                granted.add(new Reward(67698719, 0, shardCnt));
                granted.add(new Reward(67698721, 0, shardCnt));
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 305701 && gid <= 305719) {
                // OccupiedWar (地格争夺 305701..305710 -> survivalWar=71 = OccupiedWarCoin): credit coupons + pay_score + ITEM_OCCUPIED_COIN
                resolvedPayType = PaymentType.survivalWar;
                int coinCnt;
                int goldCount;
                if (gid == 305701) { coinCnt = 100; goldCount = 60; }
                else if (gid == 305702) { coinCnt = 500; goldCount = 300; }
                else if (gid == 305703) { coinCnt = 1200; goldCount = 600; }
                else if (gid == 305704) { coinCnt = 2600; goldCount = 1200; }
                else if (gid == 305705) { coinCnt = 6800; goldCount = 3000; }
                else { coinCnt = 14000; goldCount = 6000; }
                try {
                    Batch6Wave51Service.instance.queryOccupiedWarInfo(user, 0L);
                } catch (Exception ignored) {
                }
                safeJdbcUpdate(
                        "UPDATE doomsday_game1.user_occupied_war SET coupons = coupons + ?, pay_score = pay_score + ? WHERE user_id = ?",
                        coinCnt, coinCnt, user.getId());
                granted.add(new Reward(Batch6Wave51Service.ITEM_OCCUPIED_COIN, 0, coinCnt));
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 308501 && gid <= 308519) {
                // AllianceDuel (联盟对决商店 308501..308510 -> AllianceDuelPay=109): grant shop rewards + advance score
                resolvedPayType = PaymentType.AllianceDuelPay;
                int goldCount;
                int recruits;
                int speedups;
                if (gid == 308501) { goldCount = 60; recruits = 1; speedups = 2; }
                else if (gid == 308502) { goldCount = 300; recruits = 3; speedups = 5; }
                else if (gid == 308503) { goldCount = 600; recruits = 6; speedups = 10; }
                else if (gid == 308504) { goldCount = 1200; recruits = 12; speedups = 20; }
                else if (gid == 308505) { goldCount = 3000; recruits = 25; speedups = 40; }
                else { goldCount = 6000; recruits = 50; speedups = 80; }
                try {
                    Batch6Wave51Service.instance.queryAllianceDuelInfo(user, 0L);
                } catch (Exception ignored) {
                }
                safeJdbcUpdate("UPDATE doomsday_game1.user_alliance_duel SET user_score = user_score + ? WHERE user_id = ?",
                        goldCount, user.getId());
                granted.add(new Reward(GlobalType.freeMojo, goldCount));
                granted.add(new Reward(67240179, 0, recruits));
                granted.add(new Reward(67240022, 1, speedups));
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 309501 && gid <= 309519) {
                // LeagueWar / AllianceChampion (联盟争霸 309501..309510 -> leagueWar=116; 309511 -> leagueWarBp=117)
                try {
                    Batch6Wave52Service.instance.queryLeagueWarPanel(user, 0L);
                } catch (Exception ignored) {
                }
                if (gid == 309511) {
                    resolvedPayType = PaymentType.leagueWarBp;
                    safeJdbcUpdate(
                            "UPDATE doomsday_game1.user_alliance_champion SET bp_unlocked = 1, personal_recharge_score = personal_recharge_score + 600 WHERE user_id = ?",
                            user.getId());
                    granted.add(new Reward(GlobalType.freeMojo, 600));
                    granted.add(new Reward(67240179, 0, 5));
                } else {
                    resolvedPayType = PaymentType.leagueWar;
                    int coinCnt;
                    int goldCount;
                    int recruits;
                    if (gid == 309501) { coinCnt = 100; goldCount = 60; recruits = 1; }
                    else if (gid == 309502) { coinCnt = 500; goldCount = 300; recruits = 3; }
                    else if (gid == 309503) { coinCnt = 1200; goldCount = 600; recruits = 6; }
                    else if (gid == 309504) { coinCnt = 2600; goldCount = 1200; recruits = 12; }
                    else if (gid == 309505) { coinCnt = 6800; goldCount = 3000; recruits = 25; }
                    else { coinCnt = 14000; goldCount = 6000; recruits = 50; }
                    safeJdbcUpdate(
                            "UPDATE doomsday_game1.user_alliance_champion SET coins = coins + ?, personal_recharge_score = personal_recharge_score + ? WHERE user_id = ?",
                            coinCnt, coinCnt, user.getId());
                    granted.add(new Reward(GlobalType.freeMojo, goldCount));
                    granted.add(new Reward(67240179, 0, recruits));
                    granted.add(new Reward(67240142, 1, Math.max(1, recruits / 2)));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 309401 && gid <= 309419) {
                // MatchWar (绝境战场 3094): grant real 希望印记 (67240504, level=0) + Gold + advance pay_mile_score / BP unlock
                if (gid == 309411) {
                    resolvedPayType = PaymentType.matchWarBp;
                    try {
                        Batch6Wave53BService.instance.creditMatchWarPayment(user, 0L, 500, 500, true);
                    } catch (Exception e) {
                        LoggerService.info("[SandboxPay] MatchWar BP state update skipped uid={}: {}", user.getId(), e.getMessage());
                    }
                    granted.add(new Reward(Batch6Wave53BService.MW_COIN_GID, 0, 500));
                    granted.add(new Reward(GlobalType.freeMojo, 600));
                } else {
                    resolvedPayType = PaymentType.matchWar;
                    int coinCnt;
                    int goldCount;
                    if (gid == 309401) { coinCnt = 100; goldCount = 60; }
                    else if (gid == 309402) { coinCnt = 500; goldCount = 300; }
                    else if (gid == 309403) { coinCnt = 1200; goldCount = 600; }
                    else if (gid == 309404) { coinCnt = 2600; goldCount = 1200; }
                    else if (gid == 309405) { coinCnt = 6800; goldCount = 3000; }
                    else { coinCnt = 14000; goldCount = 6000; }
                    try {
                        Batch6Wave53BService.instance.creditMatchWarPayment(user, 0L, coinCnt, coinCnt, false);
                    } catch (Exception e) {
                        LoggerService.info("[SandboxPay] MatchWar coin state update skipped uid={} gid={}: {}", user.getId(), gid, e.getMessage());
                    }
                    granted.add(new Reward(Batch6Wave53BService.MW_COIN_GID, 0, coinCnt));
                    granted.add(new Reward(GlobalType.freeMojo, goldCount));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 307501 && gid <= 307519) {
                // CampaignFight (阵营对抗 3075): grant real 单极磁石 (67240445, level=0) + Gold / BP unlock (real column: bp_stage_pay)
                resolvedPayType = PaymentType.campaignFight;
                try {
                    Batch6Wave53AService.instance.queryCampaignFightInfo(user, 0L);
                } catch (Exception ignored) {
                }
                if (gid == 307511 || gid == 307512) {
                    int stage = (gid == 307512) ? 2 : 1;
                    safeJdbcUpdate(
                            "UPDATE doomsday_game1.user_campaign_fight SET bp_stage_pay = GREATEST(bp_stage_pay, ?) WHERE user_id = ?",
                            stage, user.getId());
                    granted.add(new Reward(67240445, 0, gid == 307512 ? 1000 : 500));
                    granted.add(new Reward(GlobalType.freeMojo, gid == 307512 ? 1200 : 600));
                } else {
                    int coinCnt;
                    int goldCount;
                    if (gid == 307501) { coinCnt = 100; goldCount = 60; }
                    else if (gid == 307502) { coinCnt = 500; goldCount = 300; }
                    else if (gid == 307503) { coinCnt = 1200; goldCount = 600; }
                    else if (gid == 307504) { coinCnt = 2600; goldCount = 1200; }
                    else if (gid == 307505) { coinCnt = 6800; goldCount = 3000; }
                    else { coinCnt = 14000; goldCount = 6000; }
                    safeJdbcUpdate(
                            "UPDATE doomsday_game1.user_campaign_fight SET coins = coins + ?, pay_score = pay_score + ? WHERE user_id = ?",
                            coinCnt, coinCnt, user.getId());
                    granted.add(new Reward(67240445, 0, coinCnt));
                    granted.add(new Reward(GlobalType.freeMojo, goldCount));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 307701 && gid <= 307719) {
                // SoloFight (单人对决 3077): grant 微光治疗剂 (67240461, level=0) + Gold / BP unlock (real table: user_lord_war)
                try {
                    Batch6Wave52Service.instance.queryLordWarPanel(user, 0L);
                } catch (Exception ignored) {
                }
                if (gid == 307711) {
                    resolvedPayType = PaymentType.soloFightBp;
                    safeJdbcUpdate("UPDATE doomsday_game1.user_lord_war SET bp_unlocked = 1 WHERE user_id = ?", user.getId());
                    granted.add(new Reward(67240461, 0, 10));
                    granted.add(new Reward(GlobalType.freeMojo, 600));
                } else {
                    resolvedPayType = PaymentType.soloFight;
                    int bonus;
                    int goldCount;
                    if (gid == 307701) { bonus = 1; goldCount = 60; }
                    else if (gid == 307702) { bonus = 3; goldCount = 300; }
                    else if (gid == 307703) { bonus = 6; goldCount = 600; }
                    else if (gid == 307704) { bonus = 12; goldCount = 1200; }
                    else if (gid == 307705) { bonus = 25; goldCount = 3000; }
                    else { bonus = 50; goldCount = 6000; }
                    granted.add(new Reward(67240461, 0, bonus));
                    granted.add(new Reward(GlobalType.freeMojo, goldCount));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else if (gid >= 308701 && gid <= 308719) {
                // WorldDuel (世界对决 3087): credit user_world_duel coins/BP + grant Gold & 高级招募令
                try {
                    Batch6Wave53AService.instance.queryWorldDuelPanel(user, 0L);
                } catch (Exception ignored) {
                }
                if (gid == 308711) {
                    resolvedPayType = PaymentType.worldDuelBPPay;
                    safeJdbcUpdate("UPDATE doomsday_game1.user_world_duel SET bp_unlocked = 1 WHERE user_id = ?", user.getId());
                    granted.add(new Reward(GlobalType.freeMojo, 600));
                    granted.add(new Reward(67240179, 0, 5));
                } else {
                    resolvedPayType = PaymentType.worldDuelPay;
                    int coinCnt;
                    int goldCount;
                    if (gid == 308701) { coinCnt = 100; goldCount = 60; }
                    else if (gid == 308702) { coinCnt = 500; goldCount = 300; }
                    else if (gid == 308703) { coinCnt = 1200; goldCount = 600; }
                    else if (gid == 308704) { coinCnt = 2600; goldCount = 1200; }
                    else if (gid == 308705) { coinCnt = 6800; goldCount = 3000; }
                    else { coinCnt = 14000; goldCount = 6000; }
                    safeJdbcUpdate("UPDATE doomsday_game1.user_world_duel SET coins = coins + ? WHERE user_id = ?", coinCnt, user.getId());
                    granted.add(new Reward(GlobalType.freeMojo, goldCount));
                    granted.add(new Reward(67240179, 0, Math.max(1, coinCnt / 500)));
                }
                RewardService.getInstance().giveRewards(user, granted);
            } else {
                // Generic 1.3.885 fallback pack
                int gold = Math.max(150, Math.round(price * 100f));
                int tickets = Math.max(1, Math.min(20, Math.round(price)));
                granted.add(new Reward(GlobalType.freeMojo, gold));
                granted.add(new Reward(67240179, 0, tickets)); // 高级招募令
                granted.add(new Reward(67240022, 1, Math.max(1, tickets / 2))); // 1小时加速
                RewardService.getInstance().giveRewards(user, granted);
            }

            fresh.setStatus(3);
            fresh.setSource(SANDBOX_SOURCE);
            fresh.setSourceOrderId(SANDBOX_SOURCE + "_" + gameOrderId);
            PaymentService.instance.updatePaymentOrder(fresh);

            int creditGold = Math.max(60, Math.round(price * 100f));
            int grantedGold = 0;
            for (Reward rw : granted) {
                if (rw != null && (rw.getId() == GlobalType.mojo.id() || rw.getId() == GlobalType.freeMojo.id())) {
                    grantedGold += rw.getCount();
                }
            }
            if (grantedGold > 0) {
                creditGold = grantedGold;
            }
            creditRechargeActivitiesOnPay(user, creditGold);

            RPCPay3PartyReceipt.Response resp = new RPCPay3PartyReceipt.Response();
            resp.status = 1;
            resp.firstPay = false;
            resp.payType = resolvedPayType;
            resp.gid = gid;
            resp.price = price;
            resp.productId = "sandbox_" + gid;
            resp.gameOrderId = gameOrderId;
            resp.sandBox = Boolean.TRUE;
            resp.newRewards = granted;

            LoggerService.info("[SandboxPay] Fulfilled 1.3.885 order uid={} gid={} price={} rewards={} orderId={}",
                    user.getId(), gid, price, granted.size(), gameOrderId);
            return resp;
        }
    }
}
