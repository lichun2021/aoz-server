package com.camelgames.doomsdayserver.gameplay13885;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Stage 1 (Batch 3 P0) Gameplay Service.
 * Single source of truth shared by:
 *   - Official MessagePack/HTTP RPC Handler (Batch3P0Handler)
 *   - HybridCLR JSON Bridge Servlet (Gameplay13885Servlet)
 *
 * Modules:
 *   1. signinbp (NewServerSign / SignInBP: 830030-830031)
 *   2. activity_blindbox (Lucky BlindBox: 971221-971227)
 *   3. recallusers (ReturnUser / RecallUsers: 971001-971003)
 *   4. giveflower (GiveFlower: 63100-63112, 63101 new)
 *   5. activity_alliancerecharge (AllianceCumRecharge: 971600-971603)
 *
 * Strict D2 Transaction Order & Lock Safety:
 *   - Per-user lock Batch2GameplayService.instance.lockFor(uid) strictly outside RequestContext.
 *   - Never acquire lockFor(targetUid) inside RequestContext.
 *   - Cross-user receiver charm_score and shared alliance_score use single atomic MySQL increment SQL.
 *   - RewardService.pay() / giveRewards() executed BEFORE mutating business tables.
 */
public class Stage1GameplayService {

    public static final Stage1GameplayService instance = new Stage1GameplayService();

    public static final long DEFAULT_SIGNIN_BP_ACT_ID = 8300301L;
    public static final long DEFAULT_BLINDBOX_ACT_ID = 9712201L;
    public static final long DEFAULT_RECALL_ACT_ID = 9710001L;
    public static final long DEFAULT_GIVEFLOWER_ACT_ID = 6310001L;
    public static final long DEFAULT_ALLIANCE_RECHARGE_ACT_ID = 9716001L;

    public static final int SIGNIN_TOTAL_DAYS = 7;
    public static final int SIGNIN_DEFAULT_CURRENT_DAY = 3;
    public static final int SIGNIN_RESIGN_COST_MOJO = 100;
    public static final int SIGNIN_UNLOCK_BP_COST_MOJO = 300;

    public static final int ITEM_BLINDBOX_COIN = 67502375;
    public static final int BLINDBOX_FILL_COST_MOJO = 30;
    private static final int[] BLINDBOX_MILESTONES = new int[] { 100, 300, 600, 1000 };

    public static final int RECALL_TOTAL_DAYS = 7;

    private static final int[] GIVEFLOWER_MILESTONES = new int[] { 50, 150, 400, 800 };
    private static final int[] GIVEFLOWER_CHARM_MILESTONES = new int[] { 50, 150, 400, 800 };

    private static final int[] ALLIANCE_RECHARGE_THRESHOLDS = new int[] { 200, 600, 1200, 2000 };
    private static final int[] PERSONAL_RECHARGE_THRESHOLDS = new int[] { 100, 300, 600, 1000 };

    private final Random random = new Random();
    private final ConcurrentHashMap<Long, Integer> blindBoxMultipleConsumeBpMap = new ConcurrentHashMap<Long, Integer>();

    public void unlockBlindBoxMultipleConsumeBp(long userId, int bpIndex) {
        int bit = (bpIndex == 2) ? 2 : 1;
        blindBoxMultipleConsumeBpMap.compute(Long.valueOf(userId), (k, v) -> Integer.valueOf((v == null ? 0 : v.intValue()) | bit));
    }

    public int getBlindBoxMultipleConsumeBpMask(long userId) {
        Integer v = blindBoxMultipleConsumeBpMap.get(Long.valueOf(userId));
        return (v != null) ? v.intValue() : 0;
    }

    private Object lockFor(long userId) {
        return Batch2GameplayService.instance.lockFor(userId);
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

    public String rewardDisplayName(int gid) {
        if (gid == ITEM_BLINDBOX_COIN) return "盲盒代币";
        if (gid == GlobalType.fifthAnniversaryFlower.id()) return "星光鲜花";
        if (gid == GlobalType.fifthAnniversaryRocket.id()) return "超级火箭";
        if (gid == GlobalType.fifthAnniversaryLove.id()) return "爱心礼物";
        return Batch2GameplayService.instance.rewardDisplayName(gid);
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

    private boolean userExistsInDb(long uid) {
        if (uid <= 0L) return false;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT id FROM user_info WHERE id = ? LIMIT 1",
                new Object[] { uid });
        return rows != null && !rows.isEmpty();
    }

    private int getItemCountSafe(long uid, int gid) {
        try {
            if (ItemService.instance != null) {
                ItemInfo info = ItemService.instance.getItem(uid, gid, 0);
                if (info != null && info.getCount() > 0) {
                    return info.getCount();
                }
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    // ==================== Result Models ====================

    public static class SignInBpDayView {
        public int day;
        public boolean unlocked;
        public boolean signed;
        public boolean canResign;
        public boolean freeClaimed;
        public boolean paidClaimed;
        public boolean canClaimFree;
        public boolean canClaimPaid;
        public List<Reward> freeRewards;
        public List<Reward> paidRewards;
        public String freeSummary;
        public String paidSummary;
    }

    public static class SignInBpResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int currentDay;
        public int signDay;
        public boolean bpUnlocked;
        public List<Integer> resignDays = new ArrayList<Integer>();
        public List<SignInBpDayView> days = new ArrayList<SignInBpDayView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public int redCount;
    }

    public static class BlindBoxCellView {
        public int pos;
        public int x;
        public int y;
        public int color;
        public int status;
    }

    public static class BlindBoxBoxView {
        public int id;
        public String name;
        public int count;
        public List<Reward> rewards;
        public String summary;
    }

    public static class BlindBoxMilestoneView {
        public int idx;
        public int point;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class BlindBoxEliminateView {
        public int resultType;
        public int score;
        public int boxId;
        public List<BlindBoxCellView> group = new ArrayList<BlindBoxCellView>();
    }

    public static class BlindBoxRankRow {
        public int rank;
        public long uid;
        public String name;
        public int score;
    }

    public static class BlindBoxResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int luckyColor;
        public int score;
        public int addScore;
        public int totalFills;
        public int coinCount;
        public List<BlindBoxCellView> grid = new ArrayList<BlindBoxCellView>();
        public List<BlindBoxCellView> filled = new ArrayList<BlindBoxCellView>();
        public List<BlindBoxEliminateView> eliminates = new ArrayList<BlindBoxEliminateView>();
        public List<BlindBoxBoxView> boxes = new ArrayList<BlindBoxBoxView>();
        public List<BlindBoxBoxView> addBoxes = new ArrayList<BlindBoxBoxView>();
        public List<BlindBoxMilestoneView> milestones = new ArrayList<BlindBoxMilestoneView>();
        public List<BlindBoxRankRow> ranks = new ArrayList<BlindBoxRankRow>();
        public BlindBoxRankRow selfRank;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public int redCount;
    }

    public static class RecallDayView {
        public int day;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class RecommendServerView {
        public int serverId;
        public String name;
        public int status;
        public boolean recommended;
    }

    public static class RecallUsersResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public boolean accepted;
        public int currentIndex;
        public boolean canClaim;
        public int newServerId;
        public List<RecallDayView> days = new ArrayList<RecallDayView>();
        public List<RecommendServerView> recommendServers = new ArrayList<RecommendServerView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public int redCount;
    }

    public static class GiveFlowerGiftView {
        public int effectId;
        public String name;
        public int costMojo;
        public int score;
        public int itemGid;
    }

    public static class GiveFlowerMilestoneView {
        public int level;
        public int threshold;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class GiveFlowerRankRow {
        public int rank;
        public long uid;
        public String name;
        public int score;
    }

    public static class GiveFlowerRecordRow {
        public long id;
        public long senderUid;
        public String senderName;
        public long receiverUid;
        public String receiverName;
        public int effectId;
        public int count;
        public int score;
        public String createdAt;
    }

    public static class GiveFlowerSearchRow {
        public long uid;
        public String name;
        public int level;
        public int serverId;
    }

    public static class GiveFlowerResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int sendScore;
        public int charmScore;
        public boolean guideDone;
        public List<GiveFlowerGiftView> gifts = new ArrayList<GiveFlowerGiftView>();
        public List<GiveFlowerMilestoneView> milestones = new ArrayList<GiveFlowerMilestoneView>();
        public List<GiveFlowerMilestoneView> charmRewards = new ArrayList<GiveFlowerMilestoneView>();
        public List<GiveFlowerRankRow> sendRank = new ArrayList<GiveFlowerRankRow>();
        public List<GiveFlowerRankRow> charmRank = new ArrayList<GiveFlowerRankRow>();
        public List<GiveFlowerRecordRow> records = new ArrayList<GiveFlowerRecordRow>();
        public List<GiveFlowerSearchRow> searchResults = new ArrayList<GiveFlowerSearchRow>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public int redCount;
    }

    public static class AllianceRechargeTierView {
        public int lv;
        public int threshold;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class AllianceRechargeRankRow {
        public int rank;
        public long uid;
        public String name;
        public int score;
        public int thumbCount;
        public boolean thumbedByMe;
    }

    public static class AllianceRechargeResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public long allianceId;
        public int allianceLevel;
        public int allianceScore;
        public int personalScore;
        public List<AllianceRechargeTierView> allianceRewards = new ArrayList<AllianceRechargeTierView>();
        public List<AllianceRechargeTierView> personalRewards = new ArrayList<AllianceRechargeTierView>();
        public List<AllianceRechargeRankRow> ranks = new ArrayList<AllianceRechargeRankRow>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public int redCount;
    }

    // ==================== 1. SignInBP (830030 - 830031) ====================

    private static class SignInBpState {
        long userId;
        long actId;
        int currentDay = SIGNIN_DEFAULT_CURRENT_DAY;
        int signDay = 1;
        int bpUnlocked = 0;
        int freeMask = 0;
        int paidMask = 0;
        int resignMask = 0;
        String lastSignDate = "";
    }

    private SignInBpState loadOrCreateSignInBp(long userId, long actId) {
        long effAct = (actId > 0) ? actId : DEFAULT_SIGNIN_BP_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, act_id, current_day, sign_day, bp_unlocked, free_mask, paid_mask, resign_mask, last_sign_date " +
                "FROM user_signin_bp WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effAct });
        SignInBpState st = new SignInBpState();
        st.userId = userId;
        st.actId = effAct;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.currentDay = ((Number) r.get("current_day")).intValue();
            st.signDay = ((Number) r.get("sign_day")).intValue();
            st.bpUnlocked = ((Number) r.get("bp_unlocked")).intValue();
            st.freeMask = ((Number) r.get("free_mask")).intValue();
            st.paidMask = ((Number) r.get("paid_mask")).intValue();
            st.resignMask = ((Number) r.get("resign_mask")).intValue();
            st.lastSignDate = (r.get("last_sign_date") != null) ? String.valueOf(r.get("last_sign_date")) : "";
        } else {
            jdbc().update(
                    "INSERT INTO user_signin_bp (user_id, act_id, current_day, sign_day, bp_unlocked, free_mask, paid_mask, resign_mask, last_sign_date) " +
                    "VALUES (?, ?, ?, 1, 0, 0, 0, 0, '') ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, effAct, SIGNIN_DEFAULT_CURRENT_DAY });
        }
        return st;
    }

    private void saveSignInBp(SignInBpState st) {
        jdbc().update(
                "INSERT INTO user_signin_bp (user_id, act_id, current_day, sign_day, bp_unlocked, free_mask, paid_mask, resign_mask, last_sign_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE current_day = VALUES(current_day), sign_day = VALUES(sign_day), " +
                "bp_unlocked = VALUES(bp_unlocked), free_mask = VALUES(free_mask), paid_mask = VALUES(paid_mask), " +
                "resign_mask = VALUES(resign_mask), last_sign_date = VALUES(last_sign_date)",
                new Object[] { st.userId, st.actId, st.currentDay, st.signDay, st.bpUnlocked,
                        st.freeMask, st.paidMask, st.resignMask, st.lastSignDate });
    }

    private List<Reward> getSignInFreeRewards(int day) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 30 + day * 15));
        list.add(new Reward(Batch4ActivityService.OFFICIAL_ITEM_PARTY_NOTE, 0, 1));
        list.add(new Reward(Batch4ActivityService.OFFICIAL_ITEM_ROCK_GUITAR, 0, 1));
        return list;
    }

    private List<Reward> getSignInPaidRewards(int day) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 60 + day * 25));
        list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, (day >= 5) ? 2 : 1));
        return list;
    }

    private SignInBpResult buildSignInBpResult(SignInBpState st, List<Reward> granted, boolean ok, String msg) {
        SignInBpResult res = new SignInBpResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.currentDay = st.currentDay;
        res.signDay = st.signDay;
        res.bpUnlocked = (st.bpUnlocked != 0);
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }

        int red = 0;
        for (int d = 1; d <= SIGNIN_TOTAL_DAYS; d++) {
            int bit = 1 << (d - 1);
            boolean unlocked = (d <= st.currentDay);
            boolean signed = (d <= st.signDay) || ((st.resignMask & bit) != 0);
            boolean canResign = unlocked && !signed;
            boolean freeClaimed = (st.freeMask & bit) != 0;
            boolean paidClaimed = (st.paidMask & bit) != 0;
            boolean canClaimFree = signed && !freeClaimed;
            boolean canClaimPaid = res.bpUnlocked && signed && !paidClaimed;
            if (canResign) res.resignDays.add(d);
            if (canClaimFree) red++;
            if (canClaimPaid) red++;

            SignInBpDayView dv = new SignInBpDayView();
            dv.day = d;
            dv.unlocked = unlocked;
            dv.signed = signed;
            dv.canResign = canResign;
            dv.freeClaimed = freeClaimed;
            dv.paidClaimed = paidClaimed;
            dv.canClaimFree = canClaimFree;
            dv.canClaimPaid = canClaimPaid;
            dv.freeRewards = getSignInFreeRewards(d);
            dv.paidRewards = getSignInPaidRewards(d);
            dv.freeSummary = formatRewardSummary(dv.freeRewards);
            dv.paidSummary = formatRewardSummary(dv.paidRewards);
            res.days.add(dv);
        }
        res.redCount = red;
        return res;
    }

    public SignInBpResult querySignInBp(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            SignInBpState st = loadOrCreateSignInBp(user.getId(), actId);
            return buildSignInBpResult(st, null, true, "OK");
        }
    }

    public SignInBpResult unlockSignInBp(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            SignInBpState st = loadOrCreateSignInBp(user.getId(), actId);
            if (st.bpUnlocked != 0) {
                return buildSignInBpResult(st, null, false, "签到战令进阶权限已解锁");
            }
            if (user.getMojoAndFreeMojo() < SIGNIN_UNLOCK_BP_COST_MOJO) {
                return buildSignInBpResult(st, null, false,
                        "金币不足！解锁签到战令需要 " + SIGNIN_UNLOCK_BP_COST_MOJO + " 金币，当前 " + user.getMojoAndFreeMojo());
            }
            // D2 Step 2: Pay FIRST
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), SIGNIN_UNLOCK_BP_COST_MOJO);
            // D2 Step 3: Persist DB AFTER RewardService succeeds
            st.bpUnlocked = 1;
            saveSignInBp(st);
            LoggerService.info("[Stage1Gameplay] SignInBpUnlock uid={} cost={}", user.getId(), SIGNIN_UNLOCK_BP_COST_MOJO);
            return buildSignInBpResult(st, null, true, "解锁签到战令成功！消耗 " + SIGNIN_UNLOCK_BP_COST_MOJO + " 金币");
        }
    }

    public SignInBpResult claimSignInBp(UserInfo user, long actId, int day, int paid, int resign) {
        synchronized (lockFor(user.getId())) {
            SignInBpState st = loadOrCreateSignInBp(user.getId(), actId);
            if (day < 1 || day > SIGNIN_TOTAL_DAYS) {
                return buildSignInBpResult(st, null, false, "无效的签到天数 day=" + day);
            }
            if (day > st.currentDay) {
                return buildSignInBpResult(st, null, false, "第" + day + "天尚未到达解锁天数 (当前第" + st.currentDay + "天)");
            }
            int bit = 1 << (day - 1);
            boolean isSigned = (day <= st.signDay) || ((st.resignMask & bit) != 0);
            boolean wantPaid = (paid != 0);
            boolean wantResign = (resign != 0);

            if (wantPaid && st.bpUnlocked == 0) {
                return buildSignInBpResult(st, null, false, "请先解锁签到战令进阶奖励");
            }
            if (!isSigned && !wantResign) {
                return buildSignInBpResult(st, null, false, "第" + day + "天未签到，需要补签 (resign=1, 消耗100金币)");
            }
            if (isSigned && wantResign) {
                return buildSignInBpResult(st, null, false, "第" + day + "天已签到，无需重复补签");
            }
            if (!wantPaid && (st.freeMask & bit) != 0) {
                return buildSignInBpResult(st, null, false, "第" + day + "天基础签到奖励已领取");
            }
            if (wantPaid && (st.paidMask & bit) != 0) {
                return buildSignInBpResult(st, null, false, "第" + day + "天战令进阶奖励已领取");
            }

            int resignCost = (!isSigned && wantResign) ? SIGNIN_RESIGN_COST_MOJO : 0;
            if (resignCost > 0 && user.getMojoAndFreeMojo() < resignCost) {
                return buildSignInBpResult(st, null, false,
                        "金币不足！补签第" + day + "天需要 " + resignCost + " 金币，当前 " + user.getMojoAndFreeMojo());
            }

            List<Reward> rewards = wantPaid ? getSignInPaidRewards(day) : getSignInFreeRewards(day);

            // D2 Step 2: Pay (if resign) and giveRewards FIRST
            if (resignCost > 0) {
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), resignCost);
            }
            RewardService.getInstance().giveRewards(user, rewards);

            // D2 Step 3: Update business state & persist DB AFTER RewardService succeeds
            if (resignCost > 0) {
                st.resignMask |= bit;
                if (day > st.signDay) {
                    st.signDay = day;
                }
            }
            if (wantPaid) {
                st.paidMask |= bit;
            } else {
                st.freeMask |= bit;
            }
            st.lastSignDate = todayKey();
            saveSignInBp(st);

            LoggerService.info("[Stage1Gameplay] SignInBpClaim uid={} day={} paid={} resignCost={} rewards={}",
                    user.getId(), day, wantPaid, resignCost, formatRewardSummary(rewards));
            return buildSignInBpResult(st, rewards, true,
                    (resignCost > 0 ? "补签第" + day + "天(-" + resignCost + "金币)并" : "第" + day + "天")
                            + (wantPaid ? "战令奖励" : "签到奖励") + "领取成功: " + formatRewardSummary(rewards));
        }
    }

    public SignInBpResult claimNewServerSignRpc(UserInfo user, int day) {
        synchronized (lockFor(user.getId())) {
            SignInBpState st = loadOrCreateSignInBp(user.getId(), DEFAULT_SIGNIN_BP_ACT_ID);
            // Official 1.3.885 DD_MB_SignIn_NewPlayer sends signDay=nil (day<=0) for normal sign-in,
            // meaning claim all currently claimable free/paid signed days; day>=1 is explicit/resign day.
            if (day <= 0) {
                List<Reward> totalGranted = new ArrayList<Reward>();
                for (int d = 1; d <= SIGNIN_TOTAL_DAYS; d++) {
                    int bit = 1 << (d - 1);
                    boolean isSigned = (d <= st.signDay) || ((st.resignMask & bit) != 0);
                    if (!isSigned) continue;
                    if ((st.freeMask & bit) == 0) {
                        SignInBpResult r = claimSignInBp(user, DEFAULT_SIGNIN_BP_ACT_ID, d, 0, 0);
                        if (r.ok && r.grantedRewards != null) totalGranted.addAll(r.grantedRewards);
                        st = loadOrCreateSignInBp(user.getId(), DEFAULT_SIGNIN_BP_ACT_ID);
                    }
                    if (st.bpUnlocked != 0 && (st.paidMask & bit) == 0) {
                        SignInBpResult r = claimSignInBp(user, DEFAULT_SIGNIN_BP_ACT_ID, d, 1, 0);
                        if (r.ok && r.grantedRewards != null) totalGranted.addAll(r.grantedRewards);
                        st = loadOrCreateSignInBp(user.getId(), DEFAULT_SIGNIN_BP_ACT_ID);
                    }
                }
                if (totalGranted.isEmpty()) {
                    return buildSignInBpResult(st, null, false, "当前暂无可领取的签到奖励");
                }
                return buildSignInBpResult(st, totalGranted, true, "签到领奖成功");
            }
            if (day > SIGNIN_TOTAL_DAYS) {
                return buildSignInBpResult(st, null, false, "无效的签到天数 day=" + day);
            }
            int bit = 1 << (day - 1);
            boolean isSigned = (day <= st.signDay) || ((st.resignMask & bit) != 0);
            int resign = isSigned ? 0 : 1;
            if ((st.freeMask & bit) == 0) {
                return claimSignInBp(user, DEFAULT_SIGNIN_BP_ACT_ID, day, 0, resign);
            }
            if (st.bpUnlocked != 0 && (st.paidMask & bit) == 0) {
                return claimSignInBp(user, DEFAULT_SIGNIN_BP_ACT_ID, day, 1, resign);
            }
            return buildSignInBpResult(st, null, false, "第" + day + "天奖励已全部领取");
        }
    }

    // ==================== 2. Activity BlindBox (971221 - 971227) ====================

    private static class BlindBoxState {
        long userId;
        long actId;
        int luckyColor = 1;
        int[] grid = new int[9];
        int score = 0;
        int[] boxes = new int[4]; // index 0..3 -> box id 1..4
        int milestoneMask = 0;
        int totalFills = 0;
    }

    private BlindBoxState loadOrCreateBlindBox(long userId, long actId) {
        long effAct = (actId > 0) ? actId : DEFAULT_BLINDBOX_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, act_id, lucky_color, grid_json, score, boxes_json, milestone_mask, total_fills " +
                "FROM user_blindbox WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effAct });
        BlindBoxState st = new BlindBoxState();
        st.userId = userId;
        st.actId = effAct;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.luckyColor = Math.max(1, Math.min(5, ((Number) r.get("lucky_color")).intValue()));
            st.score = ((Number) r.get("score")).intValue();
            st.milestoneMask = ((Number) r.get("milestone_mask")).intValue();
            st.totalFills = ((Number) r.get("total_fills")).intValue();
            String gridStr = (r.get("grid_json") != null) ? String.valueOf(r.get("grid_json")) : "";
            if (!gridStr.trim().isEmpty()) {
                try {
                    JSONArray arr = JSON.parseArray(gridStr);
                    if (arr != null) {
                        for (int i = 0; i < Math.min(9, arr.size()); i++) {
                            st.grid[i] = arr.getIntValue(i);
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            String boxStr = (r.get("boxes_json") != null) ? String.valueOf(r.get("boxes_json")) : "";
            if (!boxStr.trim().isEmpty()) {
                try {
                    JSONArray arr = JSON.parseArray(boxStr);
                    if (arr != null) {
                        for (int i = 0; i < Math.min(4, arr.size()); i++) {
                            st.boxes[i] = Math.max(0, arr.getIntValue(i));
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        } else {
            String gJson = JSON.toJSONString(st.grid);
            String bJson = JSON.toJSONString(st.boxes);
            jdbc().update(
                    "INSERT INTO user_blindbox (user_id, act_id, lucky_color, grid_json, score, boxes_json, milestone_mask, total_fills) " +
                    "VALUES (?, ?, 1, ?, 0, ?, 0, 0) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, effAct, gJson, bJson });
        }
        return st;
    }

    private void saveBlindBox(BlindBoxState st) {
        String gJson = JSON.toJSONString(st.grid);
        String bJson = JSON.toJSONString(st.boxes);
        jdbc().update(
                "INSERT INTO user_blindbox (user_id, act_id, lucky_color, grid_json, score, boxes_json, milestone_mask, total_fills) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE lucky_color = VALUES(lucky_color), grid_json = VALUES(grid_json), " +
                "score = VALUES(score), boxes_json = VALUES(boxes_json), milestone_mask = VALUES(milestone_mask), " +
                "total_fills = VALUES(total_fills)",
                new Object[] { st.userId, st.actId, st.luckyColor, gJson, st.score, bJson, st.milestoneMask, st.totalFills });
    }

    private List<Reward> getBlindBoxRewards(int id) {
        List<Reward> list = new ArrayList<Reward>();
        if (id == 1) {
            list.add(new Reward(GlobalType.freeMojo, 40));
            list.add(new Reward(GlobalType.food, 3000));
        } else if (id == 2) {
            list.add(new Reward(GlobalType.freeMojo, 80));
            list.add(new Reward(GlobalType.oil, 4000));
            list.add(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, 1));
        } else if (id == 3) {
            list.add(new Reward(GlobalType.freeMojo, 150));
            list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 1));
        } else {
            list.add(new Reward(GlobalType.freeMojo, 300));
            list.add(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, 3));
            list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 2));
        }
        return list;
    }

    private List<Reward> getBlindBoxMilestoneRewards(int idx) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 60 + idx * 50));
        list.add(new Reward(Batch4ActivityService.OFFICIAL_ITEM_PARTY_NOTE, 0, 1));
        list.add(new Reward(Batch4ActivityService.OFFICIAL_ITEM_ROCK_GUITAR, 0, 1));
        if (idx == 0) {
            list.add(new Reward(Batch2GameplayService.ITEM_FOOD_PACK_1K, 0, 3));
        } else if (idx == 1) {
            list.add(new Reward(Batch2GameplayService.ITEM_OIL_PACK_1K, 0, 4));
        } else if (idx == 2) {
            list.add(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, 4));
        } else {
            list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 2));
        }
        return list;
    }

    private String blindBoxName(int id) {
        switch (id) {
            case 1: return "常规盲盒";
            case 2: return "幸运色盲盒";
            case 3: return "三连消除礼盒";
            default: return "满贯至尊礼盒";
        }
    }

    private BlindBoxResult buildBlindBoxResult(UserInfo user, BlindBoxState st, List<BlindBoxCellView> filled,
            List<BlindBoxEliminateView> elims, List<BlindBoxBoxView> addBoxes, int addScore,
            List<Reward> granted, boolean ok, String msg) {
        BlindBoxResult res = new BlindBoxResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.luckyColor = st.luckyColor;
        res.score = st.score;
        res.addScore = addScore;
        res.totalFills = st.totalFills;
        res.coinCount = getItemCountSafe(user.getId(), ITEM_BLINDBOX_COIN);
        if (filled != null) res.filled.addAll(filled);
        if (elims != null) res.eliminates.addAll(elims);
        if (addBoxes != null) res.addBoxes.addAll(addBoxes);
        if (granted != null) res.grantedRewards.addAll(granted);

        for (int i = 0; i < 9; i++) {
            BlindBoxCellView cv = new BlindBoxCellView();
            cv.pos = i + 1;
            cv.x = i % 3;
            cv.y = i / 3;
            cv.color = st.grid[i];
            cv.status = (st.grid[i] > 0) ? 1 : 0;
            res.grid.add(cv);
        }

        int red = 0;
        for (int b = 1; b <= 4; b++) {
            BlindBoxBoxView bv = new BlindBoxBoxView();
            bv.id = b;
            bv.name = blindBoxName(b);
            bv.count = st.boxes[b - 1];
            bv.rewards = getBlindBoxRewards(b);
            bv.summary = formatRewardSummary(bv.rewards);
            red += bv.count;
            res.boxes.add(bv);
        }

        for (int i = 0; i < BLINDBOX_MILESTONES.length; i++) {
            int pt = BLINDBOX_MILESTONES[i];
            int bit = 1 << i;
            boolean claimed = (st.milestoneMask & bit) != 0;
            boolean canClaim = !claimed && st.score >= pt;
            if (canClaim) red++;

            BlindBoxMilestoneView mv = new BlindBoxMilestoneView();
            mv.idx = i + 1;
            mv.point = pt;
            mv.claimed = claimed;
            mv.canClaim = canClaim;
            mv.rewards = getBlindBoxMilestoneRewards(i);
            mv.summary = formatRewardSummary(mv.rewards);
            res.milestones.add(mv);
        }

        res.redCount = red;
        return res;
    }

    public BlindBoxResult queryBlindBox(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            BlindBoxState st = loadOrCreateBlindBox(user.getId(), actId);
            return buildBlindBoxResult(user, st, null, null, null, 0, null, true, "OK");
        }
    }

    public BlindBoxResult setBlindBoxColor(UserInfo user, long actId, Integer color) {
        synchronized (lockFor(user.getId())) {
            BlindBoxState st = loadOrCreateBlindBox(user.getId(), actId);
            int targetColor;
            if (color == null || color.intValue() == 0) {
                targetColor = (st.luckyColor % 5) + 1;
            } else {
                targetColor = color.intValue();
                if (targetColor < 1 || targetColor > 5) {
                    return buildBlindBoxResult(user, st, null, null, null, 0, null, false,
                            "幸运色超出范围 (1..5): color=" + targetColor);
                }
            }
            st.luckyColor = targetColor;
            saveBlindBox(st);
            LoggerService.info("[Stage1Gameplay] BlindBoxSetColor uid={} color={}", user.getId(), targetColor);
            return buildBlindBoxResult(user, st, null, null, null, 0, null, true,
                    "幸运色已设为 #" + targetColor);
        }
    }

    public BlindBoxResult fillBlindBoxGrid(UserInfo user, long actId, int num) {
        synchronized (lockFor(user.getId())) {
            BlindBoxState st = loadOrCreateBlindBox(user.getId(), actId);
            if (num < 1 || num > 9) {
                return buildBlindBoxResult(user, st, null, null, null, 0, null, false,
                        "抽取格数 num 必须在 1..9 之间: num=" + num);
            }

            int coinCount = getItemCountSafe(user.getId(), ITEM_BLINDBOX_COIN);
            boolean useCoin = (coinCount >= num);
            int costMojo = useCoin ? 0 : (BLINDBOX_FILL_COST_MOJO * num);
            if (!useCoin && user.getMojoAndFreeMojo() < costMojo) {
                return buildBlindBoxResult(user, st, null, null, null, 0, null, false,
                        "金币不足！开启 " + num + " 个盲盒需要 " + costMojo + " 金币，当前 " + user.getMojoAndFreeMojo());
            }

            // D2 Step 2: Pay FIRST before mutating grid/score
            if (useCoin) {
                RewardService.getInstance().pay(user, ITEM_BLINDBOX_COIN, num);
            } else {
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
            }

            // D2 Step 3: Fill empty grid cells & evaluate matches
            List<BlindBoxCellView> filledCells = new ArrayList<BlindBoxCellView>();
            List<Integer> emptyIdx = new ArrayList<Integer>();
            for (int i = 0; i < 9; i++) {
                if (st.grid[i] == 0) emptyIdx.add(i);
            }
            if (emptyIdx.size() < num) {
                // Board reset if insufficient empty slots before placing new batch
                Arrays.fill(st.grid, 0);
                emptyIdx.clear();
                for (int i = 0; i < 9; i++) emptyIdx.add(i);
            }

            int addScore = 20 * num;
            int[] addedBoxCounts = new int[4];
            addedBoxCounts[0] += 1; // guaranteed box #1 per draw

            for (int k = 0; k < num; k++) {
                int idx = emptyIdx.get(k);
                int c = 1 + random.nextInt(5);
                // Ensure lucky color has a fair 30% chance
                if (random.nextInt(10) < 3) {
                    c = st.luckyColor;
                }
                st.grid[idx] = c;
                BlindBoxCellView cv = new BlindBoxCellView();
                cv.pos = idx + 1;
                cv.x = idx % 3;
                cv.y = idx / 3;
                cv.color = c;
                cv.status = 1;
                filledCells.add(cv);
                if (c == st.luckyColor) {
                    addScore += 15;
                    addedBoxCounts[1] += 1;
                }
            }

            List<BlindBoxEliminateView> elims = new ArrayList<BlindBoxEliminateView>();
            int[][] lines = new int[][] {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
                {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
                {0, 4, 8}, {2, 4, 6}
            };
            Set<Integer> toClear = new LinkedHashSet<Integer>();
            for (int[] line : lines) {
                int c0 = st.grid[line[0]];
                if (c0 > 0 && st.grid[line[1]] == c0 && st.grid[line[2]] == c0) {
                    BlindBoxEliminateView ev = new BlindBoxEliminateView();
                    ev.resultType = 10003;
                    ev.score = 60;
                    ev.boxId = 3;
                    for (int idx : line) {
                        toClear.add(idx);
                        BlindBoxCellView cv = new BlindBoxCellView();
                        cv.pos = idx + 1;
                        cv.x = idx % 3;
                        cv.y = idx / 3;
                        cv.color = c0;
                        cv.status = 1;
                        ev.group.add(cv);
                    }
                    elims.add(ev);
                    addScore += 60;
                    addedBoxCounts[2] += 1;
                }
            }
            for (Integer idx : toClear) {
                st.grid[idx] = 0;
            }

            // Check full board after line clears
            boolean allFull = true;
            for (int i = 0; i < 9; i++) {
                if (st.grid[i] == 0) {
                    allFull = false;
                    break;
                }
            }
            if (allFull) {
                BlindBoxEliminateView ev = new BlindBoxEliminateView();
                ev.resultType = 10001;
                ev.score = 100;
                ev.boxId = 4;
                for (int i = 0; i < 9; i++) {
                    BlindBoxCellView cv = new BlindBoxCellView();
                    cv.pos = i + 1;
                    cv.x = i % 3;
                    cv.y = i / 3;
                    cv.color = st.grid[i];
                    cv.status = 1;
                    ev.group.add(cv);
                }
                elims.add(ev);
                Arrays.fill(st.grid, 0);
                addScore += 100;
                addedBoxCounts[3] += 1;
            }

            st.score += addScore;
            st.totalFills += num;
            List<BlindBoxBoxView> addBoxList = new ArrayList<BlindBoxBoxView>();
            for (int b = 0; b < 4; b++) {
                if (addedBoxCounts[b] > 0) {
                    st.boxes[b] += addedBoxCounts[b];
                    BlindBoxBoxView bv = new BlindBoxBoxView();
                    bv.id = b + 1;
                    bv.name = blindBoxName(b + 1);
                    bv.count = addedBoxCounts[b];
                    addBoxList.add(bv);
                }
            }
            saveBlindBox(st);

            LoggerService.info("[Stage1Gameplay] BlindBoxFill uid={} num={} costMojo={} addScore={} totalScore={}",
                    user.getId(), num, costMojo, addScore, st.score);
            return buildBlindBoxResult(user, st, filledCells, elims, addBoxList, addScore, null, true,
                    "开启 " + num + " 个盲盒成功！积分 +" + addScore + " (总分 " + st.score + ")");
        }
    }

    public BlindBoxResult openBlindBoxRewardBox(UserInfo user, long actId, int boxId) {
        synchronized (lockFor(user.getId())) {
            BlindBoxState st = loadOrCreateBlindBox(user.getId(), actId);
            if (boxId < 1 || boxId > 4) {
                return buildBlindBoxResult(user, st, null, null, null, 0, null, false, "无效礼盒 id=" + boxId);
            }
            if (st.boxes[boxId - 1] <= 0) {
                return buildBlindBoxResult(user, st, null, null, null, 0, null, false,
                        blindBoxName(boxId) + " 库存不足 (当前 0 个)");
            }
            List<Reward> rewards = getBlindBoxRewards(boxId);
            // D2 Step 2: Give rewards FIRST
            RewardService.getInstance().giveRewards(user, rewards);
            // D2 Step 3: Decrement count & persist DB AFTER RewardService succeeds
            st.boxes[boxId - 1] -= 1;
            saveBlindBox(st);
            LoggerService.info("[Stage1Gameplay] BlindBoxOpenBox uid={} boxId={} rewards={}",
                    user.getId(), boxId, formatRewardSummary(rewards));
            return buildBlindBoxResult(user, st, null, null, null, 0, rewards, true,
                    "开启" + blindBoxName(boxId) + "成功: " + formatRewardSummary(rewards));
        }
    }

    public BlindBoxResult claimBlindBoxMilestone(UserInfo user, long actId, int point) {
        synchronized (lockFor(user.getId())) {
            BlindBoxState st = loadOrCreateBlindBox(user.getId(), actId);
            int idx = -1;
            for (int i = 0; i < BLINDBOX_MILESTONES.length; i++) {
                if (BLINDBOX_MILESTONES[i] == point) {
                    idx = i;
                    break;
                }
            }
            if (idx < 0) {
                return buildBlindBoxResult(user, st, null, null, null, 0, null, false,
                        "无效盲盒里程碑积分 point=" + point);
            }
            if (st.score < point) {
                return buildBlindBoxResult(user, st, null, null, null, 0, null, false,
                        "盲盒积分不足！需 " + point + "，当前 " + st.score);
            }
            int bit = 1 << idx;
            if ((st.milestoneMask & bit) != 0) {
                return buildBlindBoxResult(user, st, null, null, null, 0, null, false,
                        "盲盒里程碑 (" + point + ") 已领取");
            }
            List<Reward> rewards = getBlindBoxMilestoneRewards(idx);
            // D2 Step 2: Give rewards FIRST
            RewardService.getInstance().giveRewards(user, rewards);
            // D2 Step 3: Persist DB AFTER RewardService succeeds
            st.milestoneMask |= bit;
            saveBlindBox(st);
            LoggerService.info("[Stage1Gameplay] BlindBoxMilestone uid={} point={} rewards={}",
                    user.getId(), point, formatRewardSummary(rewards));
            return buildBlindBoxResult(user, st, null, null, null, 0, rewards, true,
                    "领取盲盒里程碑(" + point + "分)成功: " + formatRewardSummary(rewards));
        }
    }

    public BlindBoxResult queryBlindBoxRank(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            BlindBoxState st = loadOrCreateBlindBox(user.getId(), actId);
            BlindBoxResult res = buildBlindBoxResult(user, st, null, null, null, 0, null, true, "OK");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT b.user_id, COALESCE(u.name, CONCAT('Commander', b.user_id)) AS uname, b.score " +
                    "FROM user_blindbox b LEFT JOIN user_info u ON b.user_id = u.id " +
                    "WHERE b.act_id = ? ORDER BY b.score DESC, b.updated_at ASC LIMIT 20",
                    new Object[] { st.actId });
            int idx = 1;
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    BlindBoxRankRow row = new BlindBoxRankRow();
                    row.rank = idx++;
                    row.uid = ((Number) r.get("user_id")).longValue();
                    row.name = String.valueOf(r.get("uname"));
                    row.score = ((Number) r.get("score")).intValue();
                    res.ranks.add(row);
                    if (row.uid == user.getId()) {
                        res.selfRank = row;
                    }
                }
            }
            if (res.selfRank == null) {
                BlindBoxRankRow self = new BlindBoxRankRow();
                self.rank = 0;
                self.uid = user.getId();
                self.name = user.getName();
                self.score = st.score;
                res.selfRank = self;
            }
            return res;
        }
    }

    public BlindBoxResult updateBlindBoxScoreRpc(UserInfo user, int delta) {
        synchronized (lockFor(user.getId())) {
            BlindBoxState st = loadOrCreateBlindBox(user.getId(), DEFAULT_BLINDBOX_ACT_ID);
            LoggerService.error("[Stage1Gameplay] Blocked direct BlindBox score update uid={} delta={}", user.getId(), delta);
            return buildBlindBoxResult(user, st, null, null, null, 0, null, false,
                    "内部跨服同步接口禁止公网或无消耗加分 (971226)");
        }
    }

    // ==================== 3. RecallUsers (971001 - 971003) ====================

    private static class RecallState {
        long userId;
        long actId;
        int accepted = 0;
        int currentIndex = 0;
        int claimedMask = 0;
        String lastSignDate = "";
        int newServerId = 0;
    }

    private RecallState loadOrCreateRecall(long userId, long actId) {
        long effAct = (actId > 0) ? actId : DEFAULT_RECALL_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, act_id, accepted, current_index, claimed_mask, last_sign_date, new_server_id " +
                "FROM user_recall_activity WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effAct });
        RecallState st = new RecallState();
        st.userId = userId;
        st.actId = effAct;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.accepted = ((Number) r.get("accepted")).intValue();
            st.currentIndex = ((Number) r.get("current_index")).intValue();
            st.claimedMask = ((Number) r.get("claimed_mask")).intValue();
            st.lastSignDate = (r.get("last_sign_date") != null) ? String.valueOf(r.get("last_sign_date")) : "";
            st.newServerId = ((Number) r.get("new_server_id")).intValue();
        } else {
            jdbc().update(
                    "INSERT INTO user_recall_activity (user_id, act_id, accepted, current_index, claimed_mask, last_sign_date, new_server_id) " +
                    "VALUES (?, ?, 0, 0, 0, '', 0) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, effAct });
        }
        return st;
    }

    private void saveRecall(RecallState st) {
        jdbc().update(
                "INSERT INTO user_recall_activity (user_id, act_id, accepted, current_index, claimed_mask, last_sign_date, new_server_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE accepted = VALUES(accepted), current_index = VALUES(current_index), " +
                "claimed_mask = VALUES(claimed_mask), last_sign_date = VALUES(last_sign_date), " +
                "new_server_id = VALUES(new_server_id)",
                new Object[] { st.userId, st.actId, st.accepted, st.currentIndex, st.claimedMask, st.lastSignDate, st.newServerId });
    }

    public List<Reward> getRecallDayRewards(int day) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 50 + day * 20));
        list.add(new Reward(GlobalType.food, 3000 * day));
        if (day == 7) {
            list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 3));
        } else if (day % 2 == 0) {
            list.add(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, 2));
        } else {
            list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 1));
        }
        return list;
    }

    private List<RecommendServerView> buildRecommendServers() {
        List<RecommendServerView> list = new ArrayList<RecommendServerView>();
        RecommendServerView s1 = new RecommendServerView();
        s1.serverId = 1;
        s1.name = "S1 曙光前线";
        s1.status = 1;
        s1.recommended = true;
        list.add(s1);
        RecommendServerView s2 = new RecommendServerView();
        s2.serverId = 2;
        s2.name = "S2 末日要塞";
        s2.status = 1;
        s2.recommended = true;
        list.add(s2);
        return list;
    }

    private RecallUsersResult buildRecallResult(RecallState st, List<Reward> granted, boolean ok, String msg) {
        RecallUsersResult res = new RecallUsersResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.accepted = (st.accepted != 0);
        res.currentIndex = st.currentIndex;
        res.canClaim = res.accepted && st.currentIndex < RECALL_TOTAL_DAYS;
        res.newServerId = st.newServerId;
        res.recommendServers = buildRecommendServers();
        if (granted != null) res.grantedRewards.addAll(granted);

        for (int d = 1; d <= RECALL_TOTAL_DAYS; d++) {
            int bit = 1 << (d - 1);
            boolean claimed = (st.claimedMask & bit) != 0;
            boolean canClaimDay = res.accepted && !claimed && (d == st.currentIndex + 1);
            RecallDayView dv = new RecallDayView();
            dv.day = d;
            dv.claimed = claimed;
            dv.canClaim = canClaimDay;
            dv.rewards = getRecallDayRewards(d);
            dv.summary = formatRewardSummary(dv.rewards);
            res.days.add(dv);
        }
        res.redCount = (!res.accepted || res.canClaim) ? 1 : 0;
        return res;
    }

    public RecallUsersResult queryRecall(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            RecallState st = loadOrCreateRecall(user.getId(), actId);
            return buildRecallResult(st, null, true, "OK");
        }
    }

    public RecallUsersResult acceptRecall(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            RecallState st = loadOrCreateRecall(user.getId(), actId);
            if (st.accepted == 0) {
                st.accepted = 1;
                saveRecall(st);
            }
            LoggerService.info("[Stage1Gameplay] RecallAccept uid={}", user.getId());
            return buildRecallResult(st, null, true, "已接受老战友回归召回！可领取7日回归豪礼");
        }
    }

    public RecallUsersResult signRecall(UserInfo user, long actId, Integer dayOpt) {
        synchronized (lockFor(user.getId())) {
            RecallState st = loadOrCreateRecall(user.getId(), actId);
            if (st.accepted == 0) {
                return buildRecallResult(st, null, false, "请先点击接受回流邀请 (recall_accept)");
            }
            if (st.currentIndex >= RECALL_TOTAL_DAYS) {
                return buildRecallResult(st, null, false, "7日回流签到奖励已全部领取");
            }
            int nextDay = st.currentIndex + 1;
            if (dayOpt != null && dayOpt.intValue() != nextDay) {
                return buildRecallResult(st, null, false,
                        "请按顺序领取第 " + nextDay + " 天回流奖励 (收到 day=" + dayOpt + ")");
            }
            int bit = 1 << (nextDay - 1);
            if ((st.claimedMask & bit) != 0) {
                return buildRecallResult(st, null, false, "第" + nextDay + "天回流奖励已领取");
            }

            List<Reward> rewards = getRecallDayRewards(nextDay);
            // D2 Step 2: Give rewards FIRST
            RewardService.getInstance().giveRewards(user, rewards);

            // D2 Step 3: Persist DB AFTER RewardService succeeds
            st.currentIndex = nextDay;
            st.claimedMask |= bit;
            st.lastSignDate = todayKey();
            saveRecall(st);

            LoggerService.info("[Stage1Gameplay] RecallSign uid={} day={} rewards={}",
                    user.getId(), nextDay, formatRewardSummary(rewards));
            return buildRecallResult(st, rewards, true,
                    "第" + nextDay + "天回流奖励领取成功: " + formatRewardSummary(rewards));
        }
    }

    public RecallUsersResult recommendRecallServer(UserInfo user, long actId, Integer selectServerId) {
        synchronized (lockFor(user.getId())) {
            RecallState st = loadOrCreateRecall(user.getId(), actId);
            if (selectServerId != null && selectServerId.intValue() > 0) {
                if (selectServerId.intValue() > 100) {
                    return buildRecallResult(st, null, false, "无效服务器 ID=" + selectServerId);
                }
                st.newServerId = selectServerId.intValue();
                saveRecall(st);
            }
            return buildRecallResult(st, null, true, "获取推荐新服列表成功");
        }
    }

    // ==================== 4. GiveFlower (63100 - 63112, 63101 new) ====================

    private static class GiveFlowerState {
        long userId;
        long actId;
        int sendScore = 0;
        int charmScore = 0;
        int milestoneMask = 0;
        int charmMask = 0;
        int guideDone = 0;
    }

    private GiveFlowerState loadOrCreateGiveFlower(long userId, long actId) {
        long effAct = (actId > 0) ? actId : DEFAULT_GIVEFLOWER_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, act_id, send_score, charm_score, milestone_mask, charm_mask, guide_done " +
                "FROM user_give_flower WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effAct });
        GiveFlowerState st = new GiveFlowerState();
        st.userId = userId;
        st.actId = effAct;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.sendScore = ((Number) r.get("send_score")).intValue();
            st.charmScore = ((Number) r.get("charm_score")).intValue();
            st.milestoneMask = ((Number) r.get("milestone_mask")).intValue();
            st.charmMask = ((Number) r.get("charm_mask")).intValue();
            st.guideDone = ((Number) r.get("guide_done")).intValue();
        } else {
            jdbc().update(
                    "INSERT INTO user_give_flower (user_id, act_id, send_score, charm_score, milestone_mask, charm_mask, guide_done) " +
                    "VALUES (?, ?, 0, 0, 0, 0, 0) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, effAct });
        }
        return st;
    }

    private void saveGiveFlowerSender(GiveFlowerState st) {
        jdbc().update(
                "INSERT INTO user_give_flower (user_id, act_id, send_score, charm_score, milestone_mask, charm_mask, guide_done) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE send_score = VALUES(send_score), milestone_mask = VALUES(milestone_mask), " +
                "charm_mask = VALUES(charm_mask), guide_done = VALUES(guide_done)",
                new Object[] { st.userId, st.actId, st.sendScore, st.charmScore, st.milestoneMask, st.charmMask, st.guideDone });
    }

    private int giftCostMojo(int effectId) {
        if (effectId == 1) return 20;
        if (effectId == 2) return 50;
        if (effectId == 3) return 200;
        return -1;
    }

    private int giftScore(int effectId) {
        if (effectId == 1) return 10;
        if (effectId == 2) return 30;
        if (effectId == 3) return 150;
        return 0;
    }

    private String giftName(int effectId) {
        if (effectId == 1) return "星光鲜花";
        if (effectId == 2) return "爱心礼物";
        return "超级火箭";
    }

    private int giftItemGid(int effectId) {
        if (effectId == 1) return GlobalType.fifthAnniversaryFlower.id();
        if (effectId == 2) return GlobalType.fifthAnniversaryLove.id();
        return GlobalType.fifthAnniversaryRocket.id();
    }

    private List<Reward> getGiveFlowerMilestoneRewards(int level) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 40 + level * 30));
        list.add(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, level + 1));
        if (level >= 3) {
            list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, level - 1));
        }
        return list;
    }

    private List<Reward> getGiveFlowerCharmRewards(int level) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 50 + level * 35));
        list.add(new Reward(GlobalType.food, 4000 * level));
        if (level >= 2) {
            list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 1));
        }
        return list;
    }

    private List<GiveFlowerRankRow> queryGiveFlowerRank(long actId, boolean sendRank) {
        String col = sendRank ? "send_score" : "charm_score";
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT g.user_id, COALESCE(u.name, CONCAT('Commander', g.user_id)) AS uname, g." + col + " AS sc " +
                "FROM user_give_flower g LEFT JOIN user_info u ON g.user_id = u.id " +
                "WHERE g.act_id = ? AND g." + col + " > 0 ORDER BY g." + col + " DESC, g.user_id ASC LIMIT 20",
                new Object[] { actId });
        List<GiveFlowerRankRow> out = new ArrayList<GiveFlowerRankRow>();
        int idx = 1;
        if (rows != null) {
            for (Map<String, Object> r : rows) {
                GiveFlowerRankRow row = new GiveFlowerRankRow();
                row.rank = idx++;
                row.uid = ((Number) r.get("user_id")).longValue();
                row.name = String.valueOf(r.get("uname"));
                row.score = ((Number) r.get("sc")).intValue();
                out.add(row);
            }
        }
        return out;
    }

    private List<GiveFlowerRecordRow> queryGiveFlowerRecordRows(long uid, long actId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT l.id, l.sender_uid, COALESCE(us.name, CONCAT('Commander', l.sender_uid)) AS sname, " +
                "l.receiver_uid, COALESCE(ur.name, CONCAT('Commander', l.receiver_uid)) AS rname, " +
                "l.effect_id, l.count, l.score, l.created_at " +
                "FROM user_give_flower_log l " +
                "LEFT JOIN user_info us ON l.sender_uid = us.id " +
                "LEFT JOIN user_info ur ON l.receiver_uid = ur.id " +
                "WHERE l.act_id = ? AND (l.receiver_uid = ? OR l.sender_uid = ?) " +
                "ORDER BY l.id DESC LIMIT 30",
                new Object[] { actId, uid, uid });
        List<GiveFlowerRecordRow> out = new ArrayList<GiveFlowerRecordRow>();
        if (rows != null) {
            for (Map<String, Object> r : rows) {
                GiveFlowerRecordRow row = new GiveFlowerRecordRow();
                row.id = ((Number) r.get("id")).longValue();
                row.senderUid = ((Number) r.get("sender_uid")).longValue();
                row.senderName = String.valueOf(r.get("sname"));
                row.receiverUid = ((Number) r.get("receiver_uid")).longValue();
                row.receiverName = String.valueOf(r.get("rname"));
                row.effectId = ((Number) r.get("effect_id")).intValue();
                row.count = ((Number) r.get("count")).intValue();
                row.score = ((Number) r.get("score")).intValue();
                row.createdAt = String.valueOf(r.get("created_at"));
                out.add(row);
            }
        }
        return out;
    }

    private GiveFlowerResult buildGiveFlowerResult(GiveFlowerState st, boolean includeLists,
            List<GiveFlowerSearchRow> searchRows, List<Reward> granted, boolean ok, String msg) {
        GiveFlowerResult res = new GiveFlowerResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.sendScore = st.sendScore;
        res.charmScore = st.charmScore;
        res.guideDone = (st.guideDone != 0);
        if (granted != null) res.grantedRewards.addAll(granted);
        if (searchRows != null) res.searchResults.addAll(searchRows);

        for (int e = 1; e <= 3; e++) {
            GiveFlowerGiftView gv = new GiveFlowerGiftView();
            gv.effectId = e;
            gv.name = giftName(e);
            gv.costMojo = giftCostMojo(e);
            gv.score = giftScore(e);
            gv.itemGid = giftItemGid(e);
            res.gifts.add(gv);
        }

        int red = 0;
        for (int i = 0; i < GIVEFLOWER_MILESTONES.length; i++) {
            int lv = i + 1;
            int thr = GIVEFLOWER_MILESTONES[i];
            int bit = 1 << i;
            boolean claimed = (st.milestoneMask & bit) != 0;
            boolean canClaim = !claimed && st.sendScore >= thr;
            if (canClaim) red++;

            GiveFlowerMilestoneView mv = new GiveFlowerMilestoneView();
            mv.level = lv;
            mv.threshold = thr;
            mv.claimed = claimed;
            mv.canClaim = canClaim;
            mv.rewards = getGiveFlowerMilestoneRewards(lv);
            mv.summary = formatRewardSummary(mv.rewards);
            res.milestones.add(mv);
        }

        for (int i = 0; i < GIVEFLOWER_CHARM_MILESTONES.length; i++) {
            int lv = i + 1;
            int thr = GIVEFLOWER_CHARM_MILESTONES[i];
            int bit = 1 << i;
            boolean claimed = (st.charmMask & bit) != 0;
            boolean canClaim = !claimed && st.charmScore >= thr;
            if (canClaim) red++;

            GiveFlowerMilestoneView mv = new GiveFlowerMilestoneView();
            mv.level = lv;
            mv.threshold = thr;
            mv.claimed = claimed;
            mv.canClaim = canClaim;
            mv.rewards = getGiveFlowerCharmRewards(lv);
            mv.summary = formatRewardSummary(mv.rewards);
            res.charmRewards.add(mv);
        }

        if (includeLists) {
            res.sendRank = queryGiveFlowerRank(st.actId, true);
            res.charmRank = queryGiveFlowerRank(st.actId, false);
            res.records = queryGiveFlowerRecordRows(st.userId, st.actId);
        }
        res.redCount = red;
        return res;
    }

    public GiveFlowerResult queryGiveFlower(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            GiveFlowerState st = loadOrCreateGiveFlower(user.getId(), actId);
            return buildGiveFlowerResult(st, true, null, null, true, "OK");
        }
    }

    public GiveFlowerResult searchGiveFlowerUsers(UserInfo user, long actId, String query) {
        synchronized (lockFor(user.getId())) {
            GiveFlowerState st = loadOrCreateGiveFlower(user.getId(), actId);
            String q = (query == null) ? "" : query.trim();
            List<Map<String, Object>> rows;
            if (q.isEmpty()) {
                rows = jdbc().queryForList(
                        "SELECT id, name, level, server_id FROM user_info WHERE id != ? ORDER BY id DESC LIMIT 20",
                        new Object[] { user.getId() });
            } else {
                String like = "%" + q + "%";
                rows = jdbc().queryForList(
                        "SELECT id, name, level, server_id FROM user_info " +
                        "WHERE id != ? AND (CAST(id AS CHAR) = ? OR name LIKE ?) ORDER BY id DESC LIMIT 20",
                        new Object[] { user.getId(), q, like });
            }
            List<GiveFlowerSearchRow> found = new ArrayList<GiveFlowerSearchRow>();
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    GiveFlowerSearchRow sr = new GiveFlowerSearchRow();
                    sr.uid = ((Number) r.get("id")).longValue();
                    sr.name = (r.get("name") != null) ? String.valueOf(r.get("name")) : ("Commander" + sr.uid);
                    sr.level = (r.get("level") != null) ? ((Number) r.get("level")).intValue() : 1;
                    sr.serverId = (r.get("server_id") != null) ? ((Number) r.get("server_id")).intValue() : 1;
                    found.add(sr);
                }
            }
            return buildGiveFlowerResult(st, false, found, null, true, "搜索到 " + found.size() + " 名玩家");
        }
    }

    public GiveFlowerResult sendGiveFlower(UserInfo user, long actId, long targetUid, int effectId, int count) {
        synchronized (lockFor(user.getId())) {
            GiveFlowerState st = loadOrCreateGiveFlower(user.getId(), actId);
            if (targetUid <= 0L || targetUid == user.getId()) {
                return buildGiveFlowerResult(st, true, null, null, false,
                        "非法目标玩家 targetUid=" + targetUid + " (不允许给自己送花)");
            }
            int unitCost = giftCostMojo(effectId);
            if (unitCost <= 0) {
                return buildGiveFlowerResult(st, true, null, null, false, "无效的礼物 effectId=" + effectId);
            }
            if (count < 1 || count > 999) {
                return buildGiveFlowerResult(st, true, null, null, false, "送花数量 count 必须在 1..999 之间");
            }
            if (!userExistsInDb(targetUid)) {
                return buildGiveFlowerResult(st, true, null, null, false, "目标玩家不存在 targetUid=" + targetUid);
            }

            long totalCostLong = (long) unitCost * (long) count;
            if (totalCostLong > Integer.MAX_VALUE) {
                return buildGiveFlowerResult(st, true, null, null, false, "送花消耗溢出");
            }
            int totalCost = (int) totalCostLong;
            if (user.getMojoAndFreeMojo() < totalCost) {
                return buildGiveFlowerResult(st, true, null, null, false,
                        "金币不足！送出 " + giftName(effectId) + " x" + count + " 需要 " + totalCost + " 金币，当前 " + user.getMojoAndFreeMojo());
            }

            int addScore = giftScore(effectId) * count;

            // D2 Step 2: Pay FIRST
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), totalCost);

            // D2 Step 3: Persist sender state, atomic receiver charm_score increment (NO nested lock!), and log
            st.sendScore += addScore;
            saveGiveFlowerSender(st);

            jdbc().update(
                    "INSERT INTO user_give_flower (user_id, act_id, send_score, charm_score, milestone_mask, charm_mask, guide_done) " +
                    "VALUES (?, ?, 0, ?, 0, 0, 0) " +
                    "ON DUPLICATE KEY UPDATE charm_score = charm_score + VALUES(charm_score)",
                    new Object[] { targetUid, st.actId, addScore });

            jdbc().update(
                    "INSERT INTO user_give_flower_log (act_id, sender_uid, receiver_uid, effect_id, count, score) " +
                    "VALUES (?, ?, ?, ?, ?, ?)",
                    new Object[] { st.actId, user.getId(), targetUid, effectId, count, addScore });

            LoggerService.info("[Stage1Gameplay] GiveFlowerSend uid={} target={} effect={} count={} cost={} score=+{}",
                    user.getId(), targetUid, effectId, count, totalCost, addScore);
            return buildGiveFlowerResult(st, true, null, null, true,
                    "向玩家#" + targetUid + " 送出" + giftName(effectId) + " x" + count + " (-" + totalCost + "金币, 积分+" + addScore + ")");
        }
    }

    public GiveFlowerResult sendGiveFlowerWithBagItem(UserInfo user, long actId, long targetUid, int giftGid,
            int costItemGid, int costItemLevel, int unitCost, int unitCharm, int count) {
        synchronized (lockFor(user.getId())) {
            GiveFlowerState st = loadOrCreateGiveFlower(user.getId(), actId);
            if (targetUid <= 0L || targetUid == user.getId()) {
                return buildGiveFlowerResult(st, true, null, null, false,
                        "不能给自己送花");
            }
            if (count < 1 || count > 999) {
                return buildGiveFlowerResult(st, true, null, null, false, "送花数量无效");
            }
            if (!userExistsInDb(targetUid)) {
                return buildGiveFlowerResult(st, true, null, null, false, "目标玩家不存在");
            }
            int totalCost = unitCost * count;
            if (totalCost > 0) {
                RewardService.getInstance().pay(user, costItemGid, totalCost, costItemLevel);
            }
            int addScore = Math.max(1, unitCharm) * count;
            st.sendScore += addScore;
            saveGiveFlowerSender(st);

            jdbc().update(
                    "INSERT INTO user_give_flower (user_id, act_id, send_score, charm_score, milestone_mask, charm_mask, guide_done) " +
                    "VALUES (?, ?, 0, ?, 0, 0, 0) " +
                    "ON DUPLICATE KEY UPDATE charm_score = charm_score + VALUES(charm_score)",
                    new Object[] { targetUid, st.actId, addScore });

            jdbc().update(
                    "INSERT INTO user_give_flower_log (act_id, sender_uid, receiver_uid, effect_id, count, score) " +
                    "VALUES (?, ?, ?, ?, ?, ?)",
                    new Object[] { st.actId, user.getId(), targetUid, giftGid, count, addScore });

            LoggerService.info("[Stage1Gameplay] GiveFlowerBagSend uid={} target={} giftGid={} costItem={}x{} score=+{}",
                    user.getId(), targetUid, giftGid, costItemGid, totalCost, addScore);
            return buildGiveFlowerResult(st, true, null, null, true, "OK");
        }
    }

    public GiveFlowerResult claimGiveFlowerMilestone(UserInfo user, long actId, int level) {
        synchronized (lockFor(user.getId())) {
            GiveFlowerState st = loadOrCreateGiveFlower(user.getId(), actId);
            if (level < 1 || level > GIVEFLOWER_MILESTONES.length) {
                return buildGiveFlowerResult(st, true, null, null, false, "无效送花里程碑 level=" + level);
            }
            int thr = GIVEFLOWER_MILESTONES[level - 1];
            if (st.sendScore < thr) {
                return buildGiveFlowerResult(st, true, null, null, false,
                        "送花积分不足！需 " + thr + "，当前 " + st.sendScore);
            }
            int bit = 1 << (level - 1);
            if ((st.milestoneMask & bit) != 0) {
                return buildGiveFlowerResult(st, true, null, null, false,
                        "送花里程碑 #" + level + " 已领取");
            }
            List<Reward> rewards = getGiveFlowerMilestoneRewards(level);
            // D2 Step 2: Give rewards FIRST
            RewardService.getInstance().giveRewards(user, rewards);
            // D2 Step 3: Persist DB AFTER RewardService succeeds
            st.milestoneMask |= bit;
            saveGiveFlowerSender(st);
            LoggerService.info("[Stage1Gameplay] GiveFlowerMilestone uid={} lv={} rewards={}",
                    user.getId(), level, formatRewardSummary(rewards));
            return buildGiveFlowerResult(st, true, null, rewards, true,
                    "领取送花里程碑 #" + level + " 成功: " + formatRewardSummary(rewards));
        }
    }

    public GiveFlowerResult claimGiveFlowerCharm(UserInfo user, long actId, int level) {
        synchronized (lockFor(user.getId())) {
            GiveFlowerState st = loadOrCreateGiveFlower(user.getId(), actId);
            if (level < 1 || level > GIVEFLOWER_CHARM_MILESTONES.length) {
                return buildGiveFlowerResult(st, true, null, null, false, "无效魅力奖励 level=" + level);
            }
            int thr = GIVEFLOWER_CHARM_MILESTONES[level - 1];
            if (st.charmScore < thr) {
                return buildGiveFlowerResult(st, true, null, null, false,
                        "魅力值不足！需 " + thr + "，当前 " + st.charmScore);
            }
            int bit = 1 << (level - 1);
            if ((st.charmMask & bit) != 0) {
                return buildGiveFlowerResult(st, true, null, null, false,
                        "魅力奖励 #" + level + " 已领取");
            }
            List<Reward> rewards = getGiveFlowerCharmRewards(level);
            // D2 Step 2: Give rewards FIRST
            RewardService.getInstance().giveRewards(user, rewards);
            // D2 Step 3: Persist DB AFTER RewardService succeeds
            st.charmMask |= bit;
            saveGiveFlowerSender(st);
            LoggerService.info("[Stage1Gameplay] GiveFlowerCharm uid={} lv={} rewards={}",
                    user.getId(), level, formatRewardSummary(rewards));
            return buildGiveFlowerResult(st, true, null, rewards, true,
                    "领取魅力奖励 #" + level + " 成功: " + formatRewardSummary(rewards));
        }
    }

    public GiveFlowerResult queryGiveFlowerRecords(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            GiveFlowerState st = loadOrCreateGiveFlower(user.getId(), actId);
            return buildGiveFlowerResult(st, true, null, null, true, "OK");
        }
    }

    // ==================== 5. AllianceCumulativeRecharge (971600 - 971603) ====================

    private static class AllianceRechargeState {
        long userId;
        long actId;
        long allianceId;
        int personalScore = 0;
        int allianceClaimedMask = 0;
        int personalClaimedMask = 0;
        Set<Long> thumbedUids = new LinkedHashSet<Long>();
        int allianceScore = 0;
    }

    private long effectiveAllianceId(UserInfo user) {
        return (user.getAllianceId() > 0L) ? user.getAllianceId() : 0L;
    }

    private AllianceRechargeState loadOrCreateAllianceRecharge(UserInfo user, long actId) {
        long effAct = (actId > 0) ? actId : DEFAULT_ALLIANCE_RECHARGE_ACT_ID;
        long alliId = effectiveAllianceId(user);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, act_id, alliance_id, personal_score, alliance_claimed_mask, personal_claimed_mask, thumbed_uids_json " +
                "FROM user_alliance_cumulative_recharge WHERE user_id = ? AND act_id = ?",
                new Object[] { user.getId(), effAct });
        AllianceRechargeState st = new AllianceRechargeState();
        st.userId = user.getId();
        st.actId = effAct;
        st.allianceId = alliId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.personalScore = ((Number) r.get("personal_score")).intValue();
            st.allianceClaimedMask = ((Number) r.get("alliance_claimed_mask")).intValue();
            st.personalClaimedMask = ((Number) r.get("personal_claimed_mask")).intValue();
            String jsonStr = (r.get("thumbed_uids_json") != null) ? String.valueOf(r.get("thumbed_uids_json")) : "";
            if (!jsonStr.trim().isEmpty()) {
                try {
                    JSONArray arr = JSON.parseArray(jsonStr);
                    if (arr != null) {
                        for (int i = 0; i < arr.size(); i++) {
                            st.thumbedUids.add(arr.getLongValue(i));
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            long dbAlli = ((Number) r.get("alliance_id")).longValue();
            if (dbAlli != alliId) {
                jdbc().update(
                        "UPDATE user_alliance_cumulative_recharge SET alliance_id = ? WHERE user_id = ? AND act_id = ?",
                        new Object[] { alliId, user.getId(), effAct });
            }
        } else {
            jdbc().update(
                    "INSERT INTO user_alliance_cumulative_recharge " +
                    "(user_id, act_id, alliance_id, personal_score, alliance_claimed_mask, personal_claimed_mask, thumbed_uids_json) " +
                    "VALUES (?, ?, ?, 0, 0, 0, '[]') ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { user.getId(), effAct, alliId });
        }

        jdbc().update(
                "INSERT INTO alliance_cumulative_recharge (alliance_id, act_id, alliance_score) " +
                "VALUES (?, ?, 0) ON DUPLICATE KEY UPDATE alliance_id = alliance_id",
                new Object[] { alliId, effAct });
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> aRows = jdbc().queryForList(
                "SELECT alliance_score FROM alliance_cumulative_recharge WHERE alliance_id = ? AND act_id = ?",
                new Object[] { alliId, effAct });
        if (aRows != null && !aRows.isEmpty()) {
            st.allianceScore = ((Number) aRows.get(0).get("alliance_score")).intValue();
        }
        return st;
    }

    private void saveUserAllianceRecharge(AllianceRechargeState st) {
        String thumbedJson = JSON.toJSONString(new ArrayList<Long>(st.thumbedUids));
        jdbc().update(
                "INSERT INTO user_alliance_cumulative_recharge " +
                "(user_id, act_id, alliance_id, personal_score, alliance_claimed_mask, personal_claimed_mask, thumbed_uids_json) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE alliance_id = VALUES(alliance_id), personal_score = VALUES(personal_score), " +
                "alliance_claimed_mask = VALUES(alliance_claimed_mask), personal_claimed_mask = VALUES(personal_claimed_mask), " +
                "thumbed_uids_json = VALUES(thumbed_uids_json)",
                new Object[] { st.userId, st.actId, st.allianceId, st.personalScore,
                        st.allianceClaimedMask, st.personalClaimedMask, thumbedJson });
    }

    private List<Reward> getAllianceTierRewards(int lv) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 60 + lv * 40));
        list.add(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, lv + 1));
        if (lv >= 3) {
            list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, lv - 1));
        }
        return list;
    }

    private List<Reward> getPersonalTierRewards(int lv) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 40 + lv * 30));
        list.add(new Reward(GlobalType.food, 5000 * lv));
        if (lv >= 2) {
            list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 1));
        }
        return list;
    }

    private List<AllianceRechargeRankRow> queryAllianceRechargeRankRows(AllianceRechargeState st) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> allRows = jdbc().queryForList(
                "SELECT r.user_id, COALESCE(u.name, CONCAT('Commander', r.user_id)) AS uname, r.personal_score, r.thumbed_uids_json " +
                "FROM user_alliance_cumulative_recharge r LEFT JOIN user_info u ON r.user_id = u.id " +
                "WHERE r.act_id = ? AND r.alliance_id = ? ORDER BY r.personal_score DESC, r.user_id ASC LIMIT 50",
                new Object[] { st.actId, st.allianceId });
        Map<Long, Integer> thumbCountMap = new LinkedHashMap<Long, Integer>();
        if (allRows != null) {
            for (Map<String, Object> r : allRows) {
                String jsonStr = (r.get("thumbed_uids_json") != null) ? String.valueOf(r.get("thumbed_uids_json")) : "";
                if (!jsonStr.trim().isEmpty()) {
                    try {
                        JSONArray arr = JSON.parseArray(jsonStr);
                        if (arr != null) {
                            for (int i = 0; i < arr.size(); i++) {
                                long target = arr.getLongValue(i);
                                thumbCountMap.put(target, (thumbCountMap.containsKey(target) ? thumbCountMap.get(target) : 0) + 1);
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        List<AllianceRechargeRankRow> out = new ArrayList<AllianceRechargeRankRow>();
        int idx = 1;
        if (allRows != null) {
            for (Map<String, Object> r : allRows) {
                if (idx > 30) break;
                long uid = ((Number) r.get("user_id")).longValue();
                AllianceRechargeRankRow row = new AllianceRechargeRankRow();
                row.rank = idx++;
                row.uid = uid;
                row.name = String.valueOf(r.get("uname"));
                row.score = ((Number) r.get("personal_score")).intValue();
                row.thumbCount = thumbCountMap.containsKey(uid) ? thumbCountMap.get(uid) : 0;
                row.thumbedByMe = st.thumbedUids.contains(uid);
                out.add(row);
            }
        }
        return out;
    }

    private AllianceRechargeResult buildAllianceRechargeResult(AllianceRechargeState st, boolean includeRank,
            List<Reward> granted, boolean ok, String msg) {
        AllianceRechargeResult res = new AllianceRechargeResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.allianceId = st.allianceId;
        res.allianceScore = st.allianceScore;
        res.personalScore = st.personalScore;
        if (granted != null) res.grantedRewards.addAll(granted);

        int alliLv = 0;
        int red = 0;
        for (int i = 0; i < ALLIANCE_RECHARGE_THRESHOLDS.length; i++) {
            int lv = i + 1;
            int thr = ALLIANCE_RECHARGE_THRESHOLDS[i];
            if (st.allianceScore >= thr) alliLv = lv;
            int bit = 1 << i;
            boolean claimed = (st.allianceClaimedMask & bit) != 0;
            boolean canClaim = !claimed && st.allianceScore >= thr;
            if (canClaim) red++;

            AllianceRechargeTierView tv = new AllianceRechargeTierView();
            tv.lv = lv;
            tv.threshold = thr;
            tv.claimed = claimed;
            tv.canClaim = canClaim;
            tv.rewards = getAllianceTierRewards(lv);
            tv.summary = formatRewardSummary(tv.rewards);
            res.allianceRewards.add(tv);
        }
        res.allianceLevel = alliLv;

        for (int i = 0; i < PERSONAL_RECHARGE_THRESHOLDS.length; i++) {
            int lv = i + 1;
            int thr = PERSONAL_RECHARGE_THRESHOLDS[i];
            int bit = 1 << i;
            boolean claimed = (st.personalClaimedMask & bit) != 0;
            boolean canClaim = !claimed && st.personalScore >= thr;
            if (canClaim) red++;

            AllianceRechargeTierView tv = new AllianceRechargeTierView();
            tv.lv = lv;
            tv.threshold = thr;
            tv.claimed = claimed;
            tv.canClaim = canClaim;
            tv.rewards = getPersonalTierRewards(lv);
            tv.summary = formatRewardSummary(tv.rewards);
            res.personalRewards.add(tv);
        }

        if (includeRank) {
            res.ranks = queryAllianceRechargeRankRows(st);
        }
        res.redCount = red;
        return res;
    }

    public AllianceRechargeResult queryAllianceRecharge(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AllianceRechargeState st = loadOrCreateAllianceRecharge(user, actId);
            return buildAllianceRechargeResult(st, true, null, true, "OK");
        }
    }

    public AllianceRechargeResult claimAllianceRechargeReward(UserInfo user, long actId, int lv, int pa) {
        synchronized (lockFor(user.getId())) {
            AllianceRechargeState st = loadOrCreateAllianceRecharge(user, actId);
            if (pa != 1 && pa != 2) {
                return buildAllianceRechargeResult(st, false, null, false, "非法领奖类型 pa=" + pa + " (仅支持 1=联盟, 2=个人)");
            }

            if (pa == 1) {
                if (lv < 1 || lv > ALLIANCE_RECHARGE_THRESHOLDS.length) {
                    return buildAllianceRechargeResult(st, false, null, false, "无效联盟累充档位 lv=" + lv);
                }
                int thr = ALLIANCE_RECHARGE_THRESHOLDS[lv - 1];
                if (st.allianceScore < thr) {
                    return buildAllianceRechargeResult(st, false, null, false,
                            "联盟累充积分不足！需 " + thr + "，当前 " + st.allianceScore);
                }
                int bit = 1 << (lv - 1);
                if ((st.allianceClaimedMask & bit) != 0) {
                    return buildAllianceRechargeResult(st, false, null, false,
                            "联盟累充第 " + lv + " 档奖励已领取");
                }
                List<Reward> rewards = getAllianceTierRewards(lv);
                RewardService.getInstance().giveRewards(user, rewards);
                st.allianceClaimedMask |= bit;
                saveUserAllianceRecharge(st);
                LoggerService.info("[Stage1Gameplay] AllianceRechargeClaim uid={} pa=1 lv={} rewards={}",
                        user.getId(), lv, formatRewardSummary(rewards));
                return buildAllianceRechargeResult(st, false, rewards, true,
                        "领取联盟累充第 " + lv + " 档成功: " + formatRewardSummary(rewards));
            } else {
                int tierIdx = -1;
                if (lv >= 1 && lv <= PERSONAL_RECHARGE_THRESHOLDS.length) {
                    tierIdx = lv - 1;
                } else {
                    for (int i = 0; i < PERSONAL_RECHARGE_THRESHOLDS.length; i++) {
                        if (PERSONAL_RECHARGE_THRESHOLDS[i] == lv) {
                            tierIdx = i;
                            break;
                        }
                    }
                }
                if (tierIdx < 0) {
                    return buildAllianceRechargeResult(st, false, null, false, "无效个人累充档位 lv=" + lv);
                }
                int thr = PERSONAL_RECHARGE_THRESHOLDS[tierIdx];
                if (st.personalScore < thr) {
                    return buildAllianceRechargeResult(st, false, null, false,
                            "个人累充积分不足！需 " + thr + "，当前 " + st.personalScore);
                }
                int bit = 1 << tierIdx;
                if ((st.personalClaimedMask & bit) != 0) {
                    return buildAllianceRechargeResult(st, false, null, false,
                            "个人累充第 " + (tierIdx + 1) + " 档奖励已领取");
                }
                List<Reward> rewards = getPersonalTierRewards(tierIdx + 1);
                RewardService.getInstance().giveRewards(user, rewards);
                st.personalClaimedMask |= bit;
                saveUserAllianceRecharge(st);
                LoggerService.info("[Stage1Gameplay] AllianceRechargeClaim uid={} pa=2 lv={} rewards={}",
                        user.getId(), tierIdx + 1, formatRewardSummary(rewards));
                return buildAllianceRechargeResult(st, false, rewards, true,
                        "领取个人累充第 " + (tierIdx + 1) + " 档成功: " + formatRewardSummary(rewards));
            }
        }
    }

    public AllianceRechargeResult queryAllianceRechargeRank(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AllianceRechargeState st = loadOrCreateAllianceRecharge(user, actId);
            return buildAllianceRechargeResult(st, true, null, true, "OK");
        }
    }

    public AllianceRechargeResult thumbAllianceRechargeRank(UserInfo user, long actId, long tid) {
        synchronized (lockFor(user.getId())) {
            AllianceRechargeState st = loadOrCreateAllianceRecharge(user, actId);
            if (tid <= 0L || tid == user.getId()) {
                return buildAllianceRechargeResult(st, true, null, false,
                        "非法点赞目标 tid=" + tid + " (禁止给自己点赞)");
            }
            if (!userExistsInDb(tid)) {
                return buildAllianceRechargeResult(st, true, null, false, "目标玩家不存在 tid=" + tid);
            }
            if (st.thumbedUids.contains(tid)) {
                return buildAllianceRechargeResult(st, true, null, false, "已对玩家 #" + tid + " 点过赞");
            }
            List<Reward> rewards = Arrays.asList(new Reward(GlobalType.freeMojo, 10));
            // D2 Step 2: Give rewards FIRST
            RewardService.getInstance().giveRewards(user, rewards);
            // D2 Step 3: Persist DB AFTER RewardService succeeds
            st.thumbedUids.add(tid);
            saveUserAllianceRecharge(st);
            LoggerService.info("[Stage1Gameplay] AllianceRechargeThumb uid={} tid={}", user.getId(), tid);
            return buildAllianceRechargeResult(st, true, rewards, true,
                    "点赞玩家 #" + tid + " 成功！获得 " + formatRewardSummary(rewards));
        }
    }

    public AllianceRechargeResult addAllianceRechargeScore(UserInfo user, long actId, int delta) {
        synchronized (lockFor(user.getId())) {
            AllianceRechargeState st = loadOrCreateAllianceRecharge(user, actId);
            if (delta <= 0 || delta > 50000) {
                return buildAllianceRechargeResult(st, true, null, false,
                        "delta 必须在 1..50000 之间: delta=" + delta);
            }
            // Atomic SQL increment on shared alliance_cumulative_recharge row (no cross-user lock)
            jdbc().update(
                    "INSERT INTO alliance_cumulative_recharge (alliance_id, act_id, alliance_score) " +
                    "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE alliance_score = alliance_score + VALUES(alliance_score)",
                    new Object[] { st.allianceId, st.actId, delta });
            st.personalScore += delta;
            saveUserAllianceRecharge(st);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> aRows = jdbc().queryForList(
                    "SELECT alliance_score FROM alliance_cumulative_recharge WHERE alliance_id = ? AND act_id = ?",
                    new Object[] { st.allianceId, st.actId });
            if (aRows != null && !aRows.isEmpty()) {
                st.allianceScore = ((Number) aRows.get(0).get("alliance_score")).intValue();
            }
            LoggerService.info("[Stage1Gameplay] AllianceRechargeAddScore uid={} alli={} delta={} pScore={} aScore={}",
                    user.getId(), st.allianceId, delta, st.personalScore, st.allianceScore);
            return buildAllianceRechargeResult(st, true, null, true,
                    "累充积分 +" + delta + " (个人 " + st.personalScore + ", 联盟 " + st.allianceScore + ")");
        }
    }

    // ==================== EntryHub Red-Dot Merge ====================

    public Map<String, Object> buildStage1RedCounts(UserInfo user, SignInBpResult sb, BlindBoxResult bb,
            RecallUsersResult rc, GiveFlowerResult gf, AllianceRechargeResult ar) {
        SignInBpResult effSb = (sb != null) ? sb : querySignInBp(user, 0L);
        BlindBoxResult effBb = (bb != null) ? bb : queryBlindBox(user, 0L);
        RecallUsersResult effRc = (rc != null) ? rc : queryRecall(user, 0L);
        GiveFlowerResult effGf = (gf != null) ? gf : queryGiveFlower(user, 0L);
        AllianceRechargeResult effAr = (ar != null) ? ar : queryAllianceRecharge(user, 0L);

        Map<String, Object> m = new LinkedHashMap<String, Object>();
        int total = effSb.redCount + effBb.redCount + effRc.redCount + effGf.redCount + effAr.redCount;
        m.put("redStage1", total);
        m.put("redSigninBp", effSb.redCount);
        m.put("redBlindBox", effBb.redCount);
        m.put("redRecallUsers", effRc.redCount);
        m.put("redGiveFlower", effGf.redCount);
        m.put("redAllianceRecharge", effAr.redCount);
        return m;
    }

    // ==================== JSON Serialization Packs (100% JsonUtility AOT-safe) ====================

    public Map<String, Object> packSignInBp(SignInBpResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("currentDay", r.currentDay);
        m.put("signDay", r.signDay);
        m.put("bpUnlocked", r.bpUnlocked);
        m.put("resignCostMojo", SIGNIN_RESIGN_COST_MOJO);
        m.put("unlockBpCostMojo", SIGNIN_UNLOCK_BP_COST_MOJO);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> daysList = new ArrayList<Map<String, Object>>();
        for (SignInBpDayView dv : r.days) {
            Map<String, Object> dm = new LinkedHashMap<String, Object>();
            dm.put("day", dv.day);
            dm.put("unlocked", dv.unlocked);
            dm.put("signed", dv.signed);
            dm.put("canResign", dv.canResign);
            dm.put("freeClaimed", dv.freeClaimed);
            dm.put("paidClaimed", dv.paidClaimed);
            dm.put("canClaimFree", dv.canClaimFree);
            dm.put("canClaimPaid", dv.canClaimPaid);
            dm.put("freeSummary", dv.freeSummary);
            dm.put("paidSummary", dv.paidSummary);
            daysList.add(dm);
        }
        m.put("days", daysList);
        return m;
    }

    public Map<String, Object> packBlindBox(BlindBoxResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("luckyColor", r.luckyColor);
        m.put("score", r.score);
        m.put("addScore", r.addScore);
        m.put("totalFills", r.totalFills);
        m.put("fillCostMojo", BLINDBOX_FILL_COST_MOJO);
        m.put("coinCount", r.coinCount);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> glist = new ArrayList<Map<String, Object>>();
        for (BlindBoxCellView cv : r.grid) {
            Map<String, Object> cm = new LinkedHashMap<String, Object>();
            cm.put("pos", cv.pos);
            cm.put("x", cv.x);
            cm.put("y", cv.y);
            cm.put("color", cv.color);
            cm.put("status", cv.status);
            glist.add(cm);
        }
        m.put("grid", glist);

        List<Map<String, Object>> blist = new ArrayList<Map<String, Object>>();
        for (BlindBoxBoxView bv : r.boxes) {
            Map<String, Object> bm = new LinkedHashMap<String, Object>();
            bm.put("id", bv.id);
            bm.put("name", bv.name);
            bm.put("count", bv.count);
            bm.put("summary", bv.summary);
            blist.add(bm);
        }
        m.put("boxes", blist);

        List<Map<String, Object>> mlist = new ArrayList<Map<String, Object>>();
        for (BlindBoxMilestoneView mv : r.milestones) {
            Map<String, Object> mm = new LinkedHashMap<String, Object>();
            mm.put("idx", mv.idx);
            mm.put("point", mv.point);
            mm.put("claimed", mv.claimed);
            mm.put("canClaim", mv.canClaim);
            mm.put("summary", mv.summary);
            mlist.add(mm);
        }
        m.put("milestones", mlist);

        if (!r.ranks.isEmpty()) {
            List<Map<String, Object>> rlist = new ArrayList<Map<String, Object>>();
            for (BlindBoxRankRow rr : r.ranks) {
                Map<String, Object> rm = new LinkedHashMap<String, Object>();
                rm.put("rank", rr.rank);
                rm.put("uid", rr.uid);
                rm.put("name", rr.name);
                rm.put("score", rr.score);
                rlist.add(rm);
            }
            m.put("ranks", rlist);
        }
        return m;
    }

    public Map<String, Object> packRecallUsers(RecallUsersResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("accepted", r.accepted);
        m.put("currentIndex", r.currentIndex);
        m.put("canClaim", r.canClaim);
        m.put("newServerId", r.newServerId);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> dlist = new ArrayList<Map<String, Object>>();
        for (RecallDayView dv : r.days) {
            Map<String, Object> dm = new LinkedHashMap<String, Object>();
            dm.put("day", dv.day);
            dm.put("claimed", dv.claimed);
            dm.put("canClaim", dv.canClaim);
            dm.put("summary", dv.summary);
            dlist.add(dm);
        }
        m.put("days", dlist);

        List<Map<String, Object>> slist = new ArrayList<Map<String, Object>>();
        for (RecommendServerView sv : r.recommendServers) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("serverId", sv.serverId);
            sm.put("name", sv.name);
            sm.put("status", sv.status);
            sm.put("recommended", sv.recommended);
            slist.add(sm);
        }
        m.put("recommendServers", slist);
        return m;
    }

    public Map<String, Object> packGiveFlower(GiveFlowerResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("sendScore", r.sendScore);
        m.put("charmScore", r.charmScore);
        m.put("guideDone", r.guideDone);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> glist = new ArrayList<Map<String, Object>>();
        for (GiveFlowerGiftView gv : r.gifts) {
            Map<String, Object> gm = new LinkedHashMap<String, Object>();
            gm.put("effectId", gv.effectId);
            gm.put("name", gv.name);
            gm.put("costMojo", gv.costMojo);
            gm.put("score", gv.score);
            gm.put("itemGid", gv.itemGid);
            glist.add(gm);
        }
        m.put("gifts", glist);

        List<Map<String, Object>> mlist = new ArrayList<Map<String, Object>>();
        for (GiveFlowerMilestoneView mv : r.milestones) {
            Map<String, Object> mm = new LinkedHashMap<String, Object>();
            mm.put("level", mv.level);
            mm.put("threshold", mv.threshold);
            mm.put("claimed", mv.claimed);
            mm.put("canClaim", mv.canClaim);
            mm.put("summary", mv.summary);
            mlist.add(mm);
        }
        m.put("milestones", mlist);

        List<Map<String, Object>> clist = new ArrayList<Map<String, Object>>();
        for (GiveFlowerMilestoneView mv : r.charmRewards) {
            Map<String, Object> cm = new LinkedHashMap<String, Object>();
            cm.put("level", mv.level);
            cm.put("threshold", mv.threshold);
            cm.put("claimed", mv.claimed);
            cm.put("canClaim", mv.canClaim);
            cm.put("summary", mv.summary);
            clist.add(cm);
        }
        m.put("charmRewards", clist);

        List<Map<String, Object>> srank = new ArrayList<Map<String, Object>>();
        for (GiveFlowerRankRow rr : r.sendRank) {
            Map<String, Object> rm = new LinkedHashMap<String, Object>();
            rm.put("rank", rr.rank);
            rm.put("uid", rr.uid);
            rm.put("name", rr.name);
            rm.put("score", rr.score);
            srank.add(rm);
        }
        m.put("sendRank", srank);

        List<Map<String, Object>> crank = new ArrayList<Map<String, Object>>();
        for (GiveFlowerRankRow rr : r.charmRank) {
            Map<String, Object> rm = new LinkedHashMap<String, Object>();
            rm.put("rank", rr.rank);
            rm.put("uid", rr.uid);
            rm.put("name", rr.name);
            rm.put("score", rr.score);
            crank.add(rm);
        }
        m.put("charmRank", crank);

        List<Map<String, Object>> recs = new ArrayList<Map<String, Object>>();
        for (GiveFlowerRecordRow rec : r.records) {
            Map<String, Object> rm = new LinkedHashMap<String, Object>();
            rm.put("id", rec.id);
            rm.put("senderUid", rec.senderUid);
            rm.put("senderName", rec.senderName);
            rm.put("receiverUid", rec.receiverUid);
            rm.put("receiverName", rec.receiverName);
            rm.put("effectId", rec.effectId);
            rm.put("count", rec.count);
            rm.put("score", rec.score);
            rm.put("createdAt", rec.createdAt);
            recs.add(rm);
        }
        m.put("records", recs);

        if (!r.searchResults.isEmpty()) {
            List<Map<String, Object>> slist = new ArrayList<Map<String, Object>>();
            for (GiveFlowerSearchRow sr : r.searchResults) {
                Map<String, Object> sm = new LinkedHashMap<String, Object>();
                sm.put("uid", sr.uid);
                sm.put("name", sr.name);
                sm.put("level", sr.level);
                sm.put("serverId", sr.serverId);
                slist.add(sm);
            }
            m.put("searchResults", slist);
        }
        return m;
    }

    public Map<String, Object> packAllianceRecharge(AllianceRechargeResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("allianceId", r.allianceId);
        m.put("allianceLevel", r.allianceLevel);
        m.put("allianceScore", r.allianceScore);
        m.put("personalScore", r.personalScore);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> alist = new ArrayList<Map<String, Object>>();
        for (AllianceRechargeTierView tv : r.allianceRewards) {
            Map<String, Object> tm = new LinkedHashMap<String, Object>();
            tm.put("lv", tv.lv);
            tm.put("threshold", tv.threshold);
            tm.put("claimed", tv.claimed);
            tm.put("canClaim", tv.canClaim);
            tm.put("summary", tv.summary);
            alist.add(tm);
        }
        m.put("allianceRewards", alist);

        List<Map<String, Object>> plist = new ArrayList<Map<String, Object>>();
        for (AllianceRechargeTierView tv : r.personalRewards) {
            Map<String, Object> tm = new LinkedHashMap<String, Object>();
            tm.put("lv", tv.lv);
            tm.put("threshold", tv.threshold);
            tm.put("claimed", tv.claimed);
            tm.put("canClaim", tv.canClaim);
            tm.put("summary", tv.summary);
            plist.add(tm);
        }
        m.put("personalRewards", plist);

        List<Map<String, Object>> rlist = new ArrayList<Map<String, Object>>();
        for (AllianceRechargeRankRow rr : r.ranks) {
            Map<String, Object> rm = new LinkedHashMap<String, Object>();
            rm.put("rank", rr.rank);
            rm.put("uid", rr.uid);
            rm.put("name", rr.name);
            rm.put("score", rr.score);
            rm.put("thumbCount", rr.thumbCount);
            rm.put("thumbedByMe", rr.thumbedByMe);
            rlist.add(rm);
        }
        m.put("ranks", rlist);
        return m;
    }
}
