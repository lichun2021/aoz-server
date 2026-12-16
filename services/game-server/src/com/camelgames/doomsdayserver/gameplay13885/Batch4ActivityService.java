package com.camelgames.doomsdayserver.gameplay13885;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TimeZone;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewBoxReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewCollectionLimitRecruit;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewRedEnvelopeMilestone;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewRedEnvelopePackage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewRhythmBeat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewRhythmCombo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewRhythmFinish;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewRhythmMusic;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewRhythmScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Activities.ViewRhythmTask;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 3 Batch 4 Quick Activities Service.
 * Single source of truth shared by:
 *   - Official MessagePack/HTTP RPC Handlers (Batch4ActivityHandler, Batch3P1Handler delegation)
 *   - HybridCLR / HTTP JSON Bridge Servlet (Gameplay13885Servlet)
 *
 * Modules (5 client-present 1.3.885 activities):
 *   1. 3111 CollectionLimitRecruit (971208-971209) -> user_collection_limit_recruit
 *   2. 3074 OneWeekSignIn          (830030-830031) -> user_one_week_signin (helper alongside Stage1GameplayService)
 *   3. 3090 BlindBoxParty          (971230-971234) -> user_blindbox_party
 *   4. 3091 BlindBoxMusicGame      (971300-971305) -> user_blindbox_rhythm
 *   5. 3092 SelectRedPackage       (971320-971322) -> user_select_red_package
 *
 * Strict Rules:
 *   - Per-user lock Batch2GameplayService.instance.lockFor(user.getId()) ONLY (never lock targetUid cross-user).
 *   - Cross-user party claim uses conditional atomic SQL UPDATE before RewardService.giveRewards().
 *   - NEVER return raw MessageBase or Reward objects inside any pack* / HTTP JSON Map.
 */
public class Batch4ActivityService {

    public static final Batch4ActivityService instance = new Batch4ActivityService();

    // Default Activity IDs
    public static final long DEFAULT_ONE_WEEK_SIGNIN_ACT_ID = 3074001L;
    public static final long DEFAULT_BLINDBOX_PARTY_ACT_ID = 3090001L;
    public static final long DEFAULT_BLINDBOX_RHYTHM_ACT_ID = 3091001L;
    public static final long DEFAULT_SELECT_RED_PACKAGE_ACT_ID = 3092001L;

    // Official 1.3.885 Item GIDs (verified from official-apk/extracted/locale/lualocale_40/string_zh_cn.txt)
    public static final int OFFICIAL_ITEM_LIMIT_RECRUIT = 67240565;  // 限定探索道具
    public static final int OFFICIAL_ITEM_PARTY_NOTE = 67502376;     // 派对音符
    public static final int OFFICIAL_ITEM_ROCK_GUITAR = 67502377;    // 摇滚吉他

    // Existing registered conf/item.xml GIDs (safe for RewardService & client fallback)
    public static final int ITEM_BLINDBOX_COIN = 67502375;           // 盲盒代币 / 摇滚币
    public static final int ITEM_COLLECTION_NORMAL = 67240466;       // 藏品普通探索券
    public static final int ITEM_COLLECTION_HIGH = 67240467;         // 藏品高级探索券
    public static final int ITEM_LUCKY_CHEST = 67240195;             // 幸运宝箱
    public static final int ITEM_RESOURCE_BOX = 67240142;            // 资源宝箱
    public static final int ITEM_FALLBACK_RED_ALLIANCE = 67240448;   // 荒原对决限定红包 (联盟)
    public static final int ITEM_FALLBACK_RED_WORLD = 67240447;      // 荒原对决荣耀红包 (世界)

    // 3111 CollectionLimitRecruit constants (verified from CollectionLimitedData.txt)
    public static final int LIMIT_RECRUIT_GUARANTEE_MAX = 50;
    public static final int LIMIT_RECRUIT_TIER1_MAX = 9;
    public static final int LIMIT_RECRUIT_TIER2_MAX = 39;
    public static final int LIMIT_RECRUIT_DEFAULT_FEATURED_GID = 71006;
    public static final int LIMIT_RECRUIT_UNIT_MOJO = 150;
    public static final long LIMIT_RECRUIT_PERIOD_SECONDS = 7L * 86400L;
    private static final List<Integer> LIMIT_RECRUIT_UP_GIDS = Collections.unmodifiableList(
            Arrays.asList(71006, 71005, 71003, 71001));
    private static final List<Integer> LIMIT_RECRUIT_RATES_PERMILLE = Collections.unmodifiableList(
            Arrays.asList(15, 65, 10, 50, 40, 160, 30, 130, 80, 170, 70, 180));

    // 3074 OneWeekSignIn constants
    public static final int ONE_WEEK_TOTAL_DAYS = 7;
    public static final int ONE_WEEK_RESIGN_MOJO = 100;
    public static final int ONE_WEEK_UNLOCK_BP_MOJO = 300;

    // 3090 BlindBoxParty constants
    public static final int PARTY_OPEN_USER_LIMIT = 1;
    public static final int PARTY_OPEN_ALLIANCE_LIMIT = 10;
    public static final int PARTY_PARTICIPATE_LIMIT = 20;
    public static final int PARTY_DAILY_CLAIM_LIMIT = 10;
    public static final long PARTY_DURATION_SECONDS = 7200L; // 2 hours
    public static final int PARTY_OPEN_MOJO_FALLBACK = 100;
    public static final int PARTY_PACKAGE_JUMP_ID = 134231671;

    // 3091 BlindBoxMusicGame (Rhythm) constants
    public static final int RHYTHM_FAST_SCORE = 500;
    public static final int RHYTHM_MAX_SCORE_CLAMP = 10000;
    public static final int RHYTHM_START_MOJO_FALLBACK = 50;
    public static final int RHYTHM_PACKAGE_JUMP_ID = 134231671;
    public static final int RHYTHM_TASK_JUMP_ID = 117440793; // pops task panel in dd_fp_bb_mg_task.txt:59

    // 3092 SelectRedPackage constants
    public static final int RED_ENVELOPE_DEFAULT_ID = 101;
    public static final int RED_ENVELOPE_ALLI_SCORE = 100;
    public static final int RED_ENVELOPE_WORLD_SCORE = 200;
    public static final int RED_ENVELOPE_TOTAL_BUY_LIMIT = 5;
    public static final int RED_ENVELOPE_ALLI_MOJO_COST = 100;
    public static final int RED_ENVELOPE_WORLD_MOJO_COST = 200;
    private static final int[] RED_ENVELOPE_MILESTONES = new int[] { 100, 300, 600, 1000, 1500 };

    private final Random random = new Random();

    // ==================== Shared Infrastructure ====================

    private JdbcTemplate jdbc() {
        JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        if (tpl == null) {
            throw new IllegalStateException("Spring bean 'jdbcTemplate' is not initialized");
        }
        return tpl;
    }

    private Object lockFor(long userId) {
        return Batch2GameplayService.instance.lockFor(userId);
    }

    private static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    private static String todayUtc() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    private static boolean isItemRegistered(int itemGid) {
        if (itemGid <= 0) {
            return false;
        }
        try {
            return ConfigManager.getInstance() != null
                    && ConfigManager.getInstance().getItemConfMap() != null
                    && ConfigManager.getInstance().getItemConfMap().containsKey(itemGid);
        } catch (Exception ignored) {
            return false;
        }
    }

    public int resolveLimitRecruitItemGid() {
        return isItemRegistered(OFFICIAL_ITEM_LIMIT_RECRUIT) ? OFFICIAL_ITEM_LIMIT_RECRUIT : ITEM_COLLECTION_HIGH;
    }

    public int resolvePartyCostItemGid() {
        return isItemRegistered(OFFICIAL_ITEM_PARTY_NOTE) ? OFFICIAL_ITEM_PARTY_NOTE : ITEM_BLINDBOX_COIN;
    }

    public int resolveRhythmCostItemGid() {
        return isItemRegistered(OFFICIAL_ITEM_ROCK_GUITAR) ? OFFICIAL_ITEM_ROCK_GUITAR : ITEM_BLINDBOX_COIN;
    }

    private int resolveRedEnvelopeItemGid(int officialGid, boolean isWorld) {
        if (isItemRegistered(officialGid)) {
            return officialGid;
        }
        return isWorld ? ITEM_FALLBACK_RED_WORLD : ITEM_FALLBACK_RED_ALLIANCE;
    }

    private int getTotalOwnedItemCount(long userId, int itemGid) {
        if (ItemService.instance == null || itemGid <= 0) {
            return 0;
        }
        try {
            List<ItemInfo> items = ItemService.instance.getItems(userId, itemGid);
            if (items == null || items.isEmpty()) {
                return 0;
            }
            int total = 0;
            for (ItemInfo item : items) {
                if (item != null && item.getCount() > 0 && !item.isExpireTime()) {
                    total += item.getCount();
                }
            }
            return total;
        } catch (Exception ignored) {
            return 0;
        }
    }

    /**
     * Pays item cost when the item is registered and owned in sufficient quantity;
     * otherwise falls back to mojo cost so gameplay stays playable even before item.xml patches.
     * Returns null on success, or a Chinese error message on insufficient funds.
     */
    private String payItemOrMojo(UserInfo user, int itemGid, int needCount, int totalMojoFallback, String sceneLabel) {
        if (needCount <= 0) {
            return null;
        }
        if (itemGid > 0 && isItemRegistered(itemGid)) {
            int owned = getTotalOwnedItemCount(user.getId(), itemGid);
            if (owned >= needCount) {
                List<ItemInfo> items = ItemService.instance.getItems(user.getId(), itemGid);
                int remain = needCount;
                if (items != null) {
                    for (ItemInfo item : items) {
                        if (remain <= 0) {
                            break;
                        }
                        if (item == null || item.getCount() <= 0 || item.isExpireTime()) {
                            continue;
                        }
                        int take = Math.min(remain, item.getCount());
                        RewardService.getInstance().pay(user, itemGid, take, item.getLevel());
                        remain -= take;
                    }
                }
                if (remain == 0) {
                    return null;
                }
            }
        }

        if (totalMojoFallback <= 0) {
            return null;
        }
        if (user.getMojoAndFreeMojo() < totalMojoFallback) {
            return sceneLabel + " 道具与金币不足（需要 " + rewardDisplayName(itemGid) + " x" + needCount
                    + " 或金币 " + totalMojoFallback + "）";
        }
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), totalMojoFallback);
        return null;
    }

    public String rewardDisplayName(int gid) {
        if (gid == OFFICIAL_ITEM_LIMIT_RECRUIT) return "限定探索道具";
        if (gid == OFFICIAL_ITEM_PARTY_NOTE) return "派对音符";
        if (gid == OFFICIAL_ITEM_ROCK_GUITAR) return "摇滚吉他";
        if (gid == ITEM_BLINDBOX_COIN) return "摇滚币";
        if (gid == ITEM_COLLECTION_NORMAL) return "藏品普通探索券";
        if (gid == ITEM_COLLECTION_HIGH) return "藏品高级探索券";
        if (gid == ITEM_LUCKY_CHEST) return "幸运宝箱";
        if (gid == ITEM_RESOURCE_BOX) return "资源宝箱";
        if (gid == ITEM_FALLBACK_RED_ALLIANCE) return "限定联盟红包";
        if (gid == ITEM_FALLBACK_RED_WORLD) return "限定世界红包";
        return Batch2GameplayService.instance.rewardDisplayName(gid);
    }

    public static Map<String, Object> packReward(Reward r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("id", r.getId());
        m.put("count", r.getCount());
        m.put("level", r.getLevel());
        m.put("name", instance.rewardDisplayName(r.getId()));
        return m;
    }

    public static List<Map<String, Object>> packRewards(List<Reward> rewards) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        if (rewards != null) {
            for (Reward r : rewards) {
                if (r == null) {
                    continue;
                }
                list.add(packReward(r));
            }
        }
        return list;
    }

    private static List<Long> parseLongListJson(String json) {
        List<Long> out = new ArrayList<Long>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    out.add(arr.getLongValue(i));
                }
            }
        } catch (Exception ignored) {
            // ignore corrupt json
        }
        return out;
    }

    private static Map<Integer, Integer> parseIntIntMapJson(String json) {
        Map<Integer, Integer> out = new LinkedHashMap<Integer, Integer>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONObject obj = JSON.parseObject(json);
            if (obj != null) {
                for (String key : obj.keySet()) {
                    try {
                        out.put(Integer.parseInt(key), obj.getIntValue(key));
                    } catch (Exception ignored) {
                        // skip non-integer keys
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore corrupt json
        }
        return out;
    }

    private static List<String> parseStringListJson(String json) {
        List<String> out = new ArrayList<String>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    String s = arr.getString(i);
                    if (s != null) {
                        out.add(s);
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore corrupt json
        }
        return out;
    }

    // ==================== 1. 3111 CollectionLimitRecruit (971208 - 971209) ====================

    public static class LimitRecruitResult {
        public boolean ok = true;
        public String message = "OK";
        public boolean open = true;
        public int periodId = 1;
        public long endTime;
        public int itemGid;
        public int itemCount;
        public int guaranteeCount;
        public int guaranteeMax = LIMIT_RECRUIT_GUARANTEE_MAX;
        public int tier1Count;
        public int tier1Max = LIMIT_RECRUIT_TIER1_MAX;
        public int tier2Count;
        public int tier2Max = LIMIT_RECRUIT_TIER2_MAX;
        public int totalPulls;
        public int featuredGid = LIMIT_RECRUIT_DEFAULT_FEATURED_GID;
        public boolean jackpotTriggered;
        public List<Integer> randomShowRates = new ArrayList<Integer>(LIMIT_RECRUIT_RATES_PERMILLE);
        public List<Integer> showUpGids = new ArrayList<Integer>(LIMIT_RECRUIT_UP_GIDS);
        public List<String> rewardClaims = new ArrayList<String>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    private static class LimitRecruitState {
        long userId;
        int periodId = 1;
        int guaranteeCount = 0;
        int tier1Count = 0;
        int tier2Count = 0;
        int totalPulls = 0;
        int featuredGid = LIMIT_RECRUIT_DEFAULT_FEATURED_GID;
        List<String> rewardClaims = new ArrayList<String>();
        long endTime = 0L;
    }

    private LimitRecruitState loadOrCreateLimitRecruit(long userId) {
        long now = nowSec();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, period_id, guarantee_count, tier1_count, tier2_count, total_pulls, " +
                "featured_gid, reward_claims_json, end_time FROM user_collection_limit_recruit WHERE user_id = ?",
                new Object[] { userId });
        LimitRecruitState st = new LimitRecruitState();
        st.userId = userId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.periodId = ((Number) r.get("period_id")).intValue();
            st.guaranteeCount = ((Number) r.get("guarantee_count")).intValue();
            st.tier1Count = ((Number) r.get("tier1_count")).intValue();
            st.tier2Count = ((Number) r.get("tier2_count")).intValue();
            st.totalPulls = ((Number) r.get("total_pulls")).intValue();
            st.featuredGid = ((Number) r.get("featured_gid")).intValue();
            if (st.featuredGid <= 0) {
                st.featuredGid = LIMIT_RECRUIT_DEFAULT_FEATURED_GID;
            }
            st.rewardClaims = parseStringListJson((String) r.get("reward_claims_json"));
            st.endTime = ((Number) r.get("end_time")).longValue();
            if (st.endTime <= now) {
                // Roll to next period while preserving pity counters (cross-period inheritance)
                st.periodId = Math.max(1, st.periodId + 1);
                st.endTime = now + LIMIT_RECRUIT_PERIOD_SECONDS;
                saveLimitRecruit(st);
            }
        } else {
            st.endTime = now + LIMIT_RECRUIT_PERIOD_SECONDS;
            jdbc().update(
                    "INSERT IGNORE INTO user_collection_limit_recruit " +
                    "(user_id, period_id, guarantee_count, tier1_count, tier2_count, total_pulls, featured_gid, reward_claims_json, end_time) " +
                    "VALUES (?, 1, 0, 0, 0, 0, ?, '[]', ?)",
                    new Object[] { userId, st.featuredGid, st.endTime });
        }
        return st;
    }

    private void saveLimitRecruit(LimitRecruitState st) {
        String claimsJson = JSON.toJSONString(st.rewardClaims);
        jdbc().update(
                "INSERT INTO user_collection_limit_recruit " +
                "(user_id, period_id, guarantee_count, tier1_count, tier2_count, total_pulls, featured_gid, reward_claims_json, end_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE period_id = VALUES(period_id), guarantee_count = VALUES(guarantee_count), " +
                "tier1_count = VALUES(tier1_count), tier2_count = VALUES(tier2_count), total_pulls = VALUES(total_pulls), " +
                "featured_gid = VALUES(featured_gid), reward_claims_json = VALUES(reward_claims_json), end_time = VALUES(end_time)",
                new Object[] {
                        st.userId, st.periodId, st.guaranteeCount, st.tier1Count, st.tier2Count,
                        st.totalPulls, st.featuredGid, claimsJson, st.endTime
                });
    }

    private LimitRecruitResult buildLimitRecruitResult(UserInfo user, LimitRecruitState st, boolean ok,
            String msg, List<Reward> granted, boolean jackpotTriggered) {
        int itemGid = resolveLimitRecruitItemGid();
        LimitRecruitResult res = new LimitRecruitResult();
        res.ok = ok;
        res.message = msg;
        res.open = true;
        res.periodId = st.periodId;
        res.endTime = st.endTime;
        res.itemGid = itemGid;
        res.itemCount = getTotalOwnedItemCount(user.getId(), itemGid);
        res.guaranteeCount = st.guaranteeCount;
        res.guaranteeMax = LIMIT_RECRUIT_GUARANTEE_MAX;
        res.tier1Count = st.tier1Count;
        res.tier1Max = LIMIT_RECRUIT_TIER1_MAX;
        res.tier2Count = st.tier2Count;
        res.tier2Max = LIMIT_RECRUIT_TIER2_MAX;
        res.totalPulls = st.totalPulls;
        res.featuredGid = st.featuredGid;
        res.jackpotTriggered = jackpotTriggered;
        res.rewardClaims = new ArrayList<String>(st.rewardClaims);
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }
        return res;
    }

    public LimitRecruitResult limitRecruitInfo(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            LimitRecruitState st = loadOrCreateLimitRecruit(user.getId());
            return buildLimitRecruitResult(user, st, true, "OK", null, false);
        }
    }

    public LimitRecruitResult limitRecruitCollection(UserInfo user, boolean multi) {
        synchronized (lockFor(user.getId())) {
            LimitRecruitState st = loadOrCreateLimitRecruit(user.getId());
            int pulls = multi ? 10 : 1;
            int itemGid = resolveLimitRecruitItemGid();
            int mojoCost = multi ? (LIMIT_RECRUIT_UNIT_MOJO * 9) : LIMIT_RECRUIT_UNIT_MOJO;

            String payErr = payItemOrMojo(user, itemGid, pulls, mojoCost, "藏品限定探索");
            if (payErr != null) {
                return buildLimitRecruitResult(user, st, false, payErr, null, false);
            }

            List<Reward> rawRewards = new ArrayList<Reward>();
            boolean jackpot = false;

            for (int i = 0; i < pulls; i++) {
                st.totalPulls++;
                st.guaranteeCount++;
                st.tier1Count++;
                st.tier2Count++;

                if (st.guaranteeCount >= LIMIT_RECRUIT_GUARANTEE_MAX) {
                    // 50-pull orange legendary whole-card pity trigger
                    st.guaranteeCount = 0;
                    jackpot = true;
                    rawRewards.add(new Reward(GlobalType.freeMojo, 500));
                    rawRewards.add(new Reward(ITEM_COLLECTION_HIGH, 0, 3));
                    rawRewards.add(new Reward(ITEM_LUCKY_CHEST, 0, 5));
                    st.rewardClaims.add("P" + st.periodId + ":JACKPOT@" + st.totalPulls + ":gid=" + st.featuredGid);
                    if (st.rewardClaims.size() > 30) {
                        st.rewardClaims.remove(0);
                    }
                } else if (st.tier2Count >= LIMIT_RECRUIT_TIER2_MAX) {
                    // 39-pull tier-2 epic/legendary pity
                    st.tier2Count = 0;
                    rawRewards.add(new Reward(GlobalType.freeMojo, 150));
                    rawRewards.add(new Reward(ITEM_COLLECTION_HIGH, 0, 2));
                    rawRewards.add(new Reward(GlobalType.food, 20000));
                    st.rewardClaims.add("P" + st.periodId + ":TIER2@" + st.totalPulls);
                    if (st.rewardClaims.size() > 30) {
                        st.rewardClaims.remove(0);
                    }
                } else if (st.tier1Count >= LIMIT_RECRUIT_TIER1_MAX) {
                    // 9-pull tier-1 rare/epic pity
                    st.tier1Count = 0;
                    rawRewards.add(new Reward(GlobalType.freeMojo, 60));
                    rawRewards.add(new Reward(ITEM_COLLECTION_NORMAL, 0, 2));
                    rawRewards.add(new Reward(GlobalType.food, 8000));
                } else {
                    rawRewards.add(new Reward(GlobalType.freeMojo, 20));
                    rawRewards.add(new Reward(GlobalType.food, 3000));
                    if ((st.totalPulls & 1) == 1) {
                        rawRewards.add(new Reward(ITEM_COLLECTION_NORMAL, 0, 1));
                    } else {
                        rawRewards.add(new Reward(ITEM_RESOURCE_BOX, 1, 1));
                    }
                }
            }

            List<Reward> combined = Reward.getCombineRewards(rawRewards);
            RewardService.getInstance().giveRewards(user, combined);
            saveLimitRecruit(st);

            LoggerService.info("[Batch4Activity] LimitRecruitCollection uid={} pulls={} g={}/{} totalPulls={} jackpot={}",
                    user.getId(), pulls, st.guaranteeCount, LIMIT_RECRUIT_GUARANTEE_MAX, st.totalPulls, jackpot);
            return buildLimitRecruitResult(user, st, true,
                    jackpot ? "藏品限定探索 x" + pulls + " 触发传说保底！" : "藏品限定探索 x" + pulls + " 成功！",
                    combined, jackpot);
        }
    }

    public ViewCollectionLimitRecruit toLimitRecruitView(LimitRecruitResult r) {
        ViewCollectionLimitRecruit v = new ViewCollectionLimitRecruit();
        v.open = Boolean.valueOf(r.open);
        v.endTime = Long.valueOf(r.endTime);
        v.itemGid = Integer.valueOf(r.itemGid);
        v.guaranteeCount = Integer.valueOf(r.guaranteeCount);
        v.guaranteeMax = Integer.valueOf(r.guaranteeMax);
        v.tier1Count = Integer.valueOf(r.tier1Count);
        v.tier1Max = Integer.valueOf(r.tier1Max);
        v.tier2Count = Integer.valueOf(r.tier2Count);
        v.tier2Max = Integer.valueOf(r.tier2Max);
        v.randomShowRates = new ArrayList<Integer>(r.randomShowRates);
        v.showUpGids = new ArrayList<Integer>(r.showUpGids);
        return v;
    }

    public Map<String, Object> packLimitRecruit(LimitRecruitResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("open", r.open);
        m.put("periodId", r.periodId);
        m.put("et", r.endTime);
        m.put("ig", r.itemGid);
        m.put("item_count", r.itemCount);
        m.put("g", r.guaranteeCount);
        m.put("gm", r.guaranteeMax);
        m.put("d", r.tier1Count);
        m.put("dm", r.tier1Max);
        m.put("e", r.tier2Count);
        m.put("em", r.tier2Max);
        m.put("totalPulls", r.totalPulls);
        m.put("featuredGid", r.featuredGid);
        m.put("jackpotTriggered", r.jackpotTriggered);
        m.put("rs", new ArrayList<Integer>(r.randomShowRates));
        m.put("sg", new ArrayList<Integer>(r.showUpGids));
        m.put("rewardClaims", new ArrayList<String>(r.rewardClaims));
        m.put("r", packRewards(r.grantedRewards));
        return m;
    }

    // ==================== 2. 3074 OneWeekSignIn Helper (830030 - 830031) ====================
    // NOTE: Official RPC handlers 830030/830031 remain in Batch3P0Handler to prevent duplicate registration.

    public static class OneWeekSignInDayView {
        public int day;
        public int freeState; // 1=locked, 2=claimable, 3=claimed
        public int paidState; // 1=locked, 2=claimable, 3=claimed
        public List<Reward> freeRewards = new ArrayList<Reward>();
        public List<Reward> paidRewards = new ArrayList<Reward>();
    }

    public static class OneWeekSignInResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int currentDay;
        public boolean unlockPayment;
        public List<Integer> resignDays = new ArrayList<Integer>();
        public List<OneWeekSignInDayView> days = new ArrayList<OneWeekSignInDayView>();
        public List<Reward> payRewards = new ArrayList<Reward>();
        public List<Reward> signRewards = new ArrayList<Reward>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    private static class OneWeekSignInState {
        long userId;
        long actId;
        int currentDay = 1;
        boolean bpUnlocked = false;
        int freeMask = 0;
        int paidMask = 0;
        int resignMask = 0;
        String lastSignDate = "";
    }

    private OneWeekSignInState loadOrCreateOneWeekSignIn(long userId, long actId) {
        long effAct = (actId > 0L) ? actId : DEFAULT_ONE_WEEK_SIGNIN_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, act_id, current_day, bp_unlocked, free_mask, paid_mask, resign_mask, last_sign_date " +
                "FROM user_one_week_signin WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effAct });
        OneWeekSignInState st = new OneWeekSignInState();
        st.userId = userId;
        st.actId = effAct;
        String today = todayUtc();
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.currentDay = Math.max(1, Math.min(ONE_WEEK_TOTAL_DAYS, ((Number) r.get("current_day")).intValue()));
            Object bpObj = r.get("bp_unlocked");
            st.bpUnlocked = (bpObj instanceof Boolean) ? ((Boolean) bpObj).booleanValue()
                    : (bpObj instanceof Number && ((Number) bpObj).intValue() != 0);
            st.freeMask = ((Number) r.get("free_mask")).intValue();
            st.paidMask = ((Number) r.get("paid_mask")).intValue();
            st.resignMask = ((Number) r.get("resign_mask")).intValue();
            st.lastSignDate = (r.get("last_sign_date") != null) ? String.valueOf(r.get("last_sign_date")) : "";
            // Advance day automatically when a new UTC day starts
            if (!st.lastSignDate.isEmpty() && !today.equals(st.lastSignDate) && st.currentDay < ONE_WEEK_TOTAL_DAYS) {
                st.currentDay++;
                st.lastSignDate = today;
                saveOneWeekSignIn(st);
            }
        } else {
            st.currentDay = 1;
            st.lastSignDate = today;
            jdbc().update(
                    "INSERT IGNORE INTO user_one_week_signin " +
                    "(user_id, act_id, current_day, bp_unlocked, free_mask, paid_mask, resign_mask, last_sign_date) " +
                    "VALUES (?, ?, 1, 0, 0, 0, 0, ?)",
                    new Object[] { userId, effAct, today });
        }
        return st;
    }

    private void saveOneWeekSignIn(OneWeekSignInState st) {
        jdbc().update(
                "INSERT INTO user_one_week_signin " +
                "(user_id, act_id, current_day, bp_unlocked, free_mask, paid_mask, resign_mask, last_sign_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE current_day = VALUES(current_day), bp_unlocked = VALUES(bp_unlocked), " +
                "free_mask = VALUES(free_mask), paid_mask = VALUES(paid_mask), resign_mask = VALUES(resign_mask), " +
                "last_sign_date = VALUES(last_sign_date)",
                new Object[] {
                        st.userId, st.actId, st.currentDay, st.bpUnlocked ? 1 : 0,
                        st.freeMask, st.paidMask, st.resignMask, st.lastSignDate
                });
    }

    private List<Reward> getOneWeekFreeRewards(int day) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 40 + day * 20));
        list.add(new Reward(GlobalType.food, 4000 * day));
        if (day == 7) {
            list.add(new Reward(ITEM_COLLECTION_HIGH, 0, 1));
        } else if (day % 2 == 0) {
            list.add(new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, 3));
        } else {
            list.add(new Reward(ITEM_RESOURCE_BOX, 1, 1));
        }
        return list;
    }

    private List<Reward> getOneWeekPaidRewards(int day) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 80 + day * 30));
        if (day == 7) {
            list.add(new Reward(ITEM_LUCKY_CHEST, 0, 3));
        } else {
            list.add(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, day + 1));
        }
        return list;
    }

    private OneWeekSignInResult buildOneWeekSignInResult(OneWeekSignInState st, boolean ok, String msg, List<Reward> granted) {
        OneWeekSignInResult res = new OneWeekSignInResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.currentDay = st.currentDay;
        res.unlockPayment = st.bpUnlocked;
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }
        for (int day = 1; day <= ONE_WEEK_TOTAL_DAYS; day++) {
            int bit = 1 << (day - 1);
            boolean unlocked = day <= st.currentDay;
            boolean freeClaimed = (st.freeMask & bit) != 0;
            boolean paidClaimed = (st.paidMask & bit) != 0;
            if (day < st.currentDay && !freeClaimed) {
                res.resignDays.add(Integer.valueOf(day));
            }
            OneWeekSignInDayView dv = new OneWeekSignInDayView();
            dv.day = day;
            dv.freeRewards = getOneWeekFreeRewards(day);
            dv.paidRewards = getOneWeekPaidRewards(day);
            dv.freeState = freeClaimed ? 3 : (unlocked ? 2 : 1);
            dv.paidState = paidClaimed ? 3 : ((unlocked && st.bpUnlocked) ? 2 : 1);
            res.days.add(dv);
        }
        res.signRewards = getOneWeekFreeRewards(1);
        res.payRewards = getOneWeekPaidRewards(ONE_WEEK_TOTAL_DAYS);
        return res;
    }

    public OneWeekSignInResult queryOneWeekSignIn(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            OneWeekSignInState st = loadOrCreateOneWeekSignIn(user.getId(), actId);
            return buildOneWeekSignInResult(st, true, "OK", null);
        }
    }

    public OneWeekSignInResult claimOneWeekSignIn(UserInfo user, long actId, Integer resignDay) {
        synchronized (lockFor(user.getId())) {
            OneWeekSignInState st = loadOrCreateOneWeekSignIn(user.getId(), actId);
            List<Reward> granted = new ArrayList<Reward>();
            if (resignDay != null && resignDay.intValue() >= 1 && resignDay.intValue() <= ONE_WEEK_TOTAL_DAYS) {
                int day = resignDay.intValue();
                if (day > st.currentDay) {
                    return buildOneWeekSignInResult(st, false, "第 " + day + " 天尚未解锁", null);
                }
                int bit = 1 << (day - 1);
                if ((st.freeMask & bit) != 0) {
                    return buildOneWeekSignInResult(st, false, "第 " + day + " 天已领取", null);
                }
                if (day < st.currentDay) {
                    if (user.getMojoAndFreeMojo() < ONE_WEEK_RESIGN_MOJO) {
                        return buildOneWeekSignInResult(st, false, "补签金币不足，需要 " + ONE_WEEK_RESIGN_MOJO, null);
                    }
                    RewardService.getInstance().pay(user, GlobalType.mojo.id(), ONE_WEEK_RESIGN_MOJO);
                    st.resignMask |= bit;
                }
                st.freeMask |= bit;
                granted.addAll(getOneWeekFreeRewards(day));
                if (st.bpUnlocked && (st.paidMask & bit) == 0) {
                    st.paidMask |= bit;
                    granted.addAll(getOneWeekPaidRewards(day));
                }
            } else {
                // Claim all currently unlocked claimable free (+ paid if unlocked) rewards
                for (int day = 1; day <= st.currentDay; day++) {
                    int bit = 1 << (day - 1);
                    if ((st.freeMask & bit) == 0) {
                        st.freeMask |= bit;
                        granted.addAll(getOneWeekFreeRewards(day));
                    }
                    if (st.bpUnlocked && (st.paidMask & bit) == 0) {
                        st.paidMask |= bit;
                        granted.addAll(getOneWeekPaidRewards(day));
                    }
                }
                if (granted.isEmpty()) {
                    return buildOneWeekSignInResult(st, false, "当前没有可领取的七日签到奖励", null);
                }
            }
            List<Reward> combined = Reward.getCombineRewards(granted);
            RewardService.getInstance().giveRewards(user, combined);
            st.lastSignDate = todayUtc();
            saveOneWeekSignIn(st);
            return buildOneWeekSignInResult(st, true, "领取成功", combined);
        }
    }

    public OneWeekSignInResult unlockOneWeekSignInBp(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            OneWeekSignInState st = loadOrCreateOneWeekSignIn(user.getId(), actId);
            if (st.bpUnlocked) {
                return buildOneWeekSignInResult(st, false, "七日签到进阶战令已解锁", null);
            }
            if (user.getMojoAndFreeMojo() < ONE_WEEK_UNLOCK_BP_MOJO) {
                return buildOneWeekSignInResult(st, false, "金币不足，需要 " + ONE_WEEK_UNLOCK_BP_MOJO, null);
            }
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), ONE_WEEK_UNLOCK_BP_MOJO);
            st.bpUnlocked = true;
            saveOneWeekSignIn(st);
            return buildOneWeekSignInResult(st, true, "解锁七日签到进阶战令成功", null);
        }
    }

    public Map<String, Object> packOneWeekSignIn(OneWeekSignInResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("actId", r.actId);
        m.put("currentDay", r.currentDay);
        m.put("u_p", r.unlockPayment);
        m.put("s_d", new ArrayList<Integer>(r.resignDays));
        List<Map<String, Object>> dayList = new ArrayList<Map<String, Object>>();
        for (OneWeekSignInDayView dv : r.days) {
            Map<String, Object> dm = new LinkedHashMap<String, Object>();
            dm.put("d", dv.day);
            dm.put("r_s", dv.freeState);
            dm.put("p_r_s", dv.paidState);
            dm.put("r", packRewards(dv.freeRewards));
            dm.put("p_r", packRewards(dv.paidRewards));
            dayList.add(dm);
        }
        m.put("v_n_s", dayList);
        m.put("s_r", packRewards(r.payRewards));
        m.put("s_c_r", packRewards(r.signRewards));
        m.put("s_r_r", packRewards(r.grantedRewards));
        return m;
    }

    // ==================== 3. 3090 BlindBoxParty (971230 - 971234) ====================

    public static class PartyBoxPoolView {
        public int id;
        public int tag;
        public int count;
        public String res = "";
        public List<Integer> probs = new ArrayList<Integer>();
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class PartyEntryView {
        public long partyId;
        public long hostUserId;
        public String hostName = "";
        public long allianceId;
        public long startTime;
        public long endTime;
        public int participateCount;
        public int participateCountLimit;
        public int status; // 0=available, 1=claimed/full
    }

    public static class BlindBoxPartyResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public Reward costReward;
        public long activePartyId;
        public long partyStartTime;
        public long partyEndTime;
        public int activeUserOpenCount;
        public int openPartyLimit = PARTY_OPEN_USER_LIMIT;
        public int allianceOpenCount;
        public int openPartyAllianceLimit = PARTY_OPEN_ALLIANCE_LIMIT;
        public int totalOpenCount;
        public int participateCount;
        public int participateLimit = PARTY_PARTICIPATE_LIMIT;
        public int dailyClaimCount;
        public int dailyClaimLimit = PARTY_DAILY_CLAIM_LIMIT;
        public int totalClaims;
        public int shareCount;
        public int packageJumpId = PARTY_PACKAGE_JUMP_ID;
        public List<PartyBoxPoolView> rewardPools = new ArrayList<PartyBoxPoolView>();
        public List<PartyEntryView> parties = new ArrayList<PartyEntryView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    private static class PartyRowState {
        long userId;
        long actId;
        long allianceId;
        long activePartyId;
        int partyStatus;
        long partyStartTime;
        long partyEndTime;
        int openCount;
        int participateCount;
        int participateLimit = PARTY_PARTICIPATE_LIMIT;
        List<Long> claimers = new ArrayList<Long>();
        String dailyClaimDate = "";
        int dailyClaimCount;
        int totalClaims;
        int shareCount;
    }

    private PartyRowState mapPartyRow(Map<String, Object> r) {
        PartyRowState st = new PartyRowState();
        st.userId = ((Number) r.get("user_id")).longValue();
        st.actId = ((Number) r.get("act_id")).longValue();
        st.allianceId = ((Number) r.get("alliance_id")).longValue();
        st.activePartyId = ((Number) r.get("active_party_id")).longValue();
        st.partyStatus = ((Number) r.get("party_status")).intValue();
        st.partyStartTime = ((Number) r.get("party_start_time")).longValue();
        st.partyEndTime = ((Number) r.get("party_end_time")).longValue();
        st.openCount = ((Number) r.get("open_count")).intValue();
        st.participateCount = ((Number) r.get("participate_count")).intValue();
        st.participateLimit = ((Number) r.get("participate_limit")).intValue();
        if (st.participateLimit <= 0) {
            st.participateLimit = PARTY_PARTICIPATE_LIMIT;
        }
        st.claimers = parseLongListJson((String) r.get("claimers_json"));
        st.dailyClaimDate = (r.get("daily_claim_date") != null) ? String.valueOf(r.get("daily_claim_date")) : "";
        st.dailyClaimCount = ((Number) r.get("daily_claim_count")).intValue();
        st.totalClaims = ((Number) r.get("total_claims")).intValue();
        st.shareCount = ((Number) r.get("share_count")).intValue();
        return st;
    }

    private PartyRowState loadOrCreatePartyRow(UserInfo user, long actId) {
        long effAct = (actId > 0L) ? actId : DEFAULT_BLINDBOX_PARTY_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT * FROM user_blindbox_party WHERE user_id = ? AND act_id = ?",
                new Object[] { user.getId(), effAct });
        PartyRowState st;
        if (rows != null && !rows.isEmpty()) {
            st = mapPartyRow(rows.get(0));
            if (st.allianceId != user.getAllianceId()) {
                st.allianceId = user.getAllianceId();
            }
        } else {
            st = new PartyRowState();
            st.userId = user.getId();
            st.actId = effAct;
            st.allianceId = user.getAllianceId();
            st.participateLimit = PARTY_PARTICIPATE_LIMIT;
            st.dailyClaimDate = todayUtc();
            jdbc().update(
                    "INSERT IGNORE INTO user_blindbox_party " +
                    "(user_id, act_id, alliance_id, active_party_id, party_status, party_start_time, party_end_time, " +
                    "open_count, participate_count, participate_limit, claimers_json, daily_claim_date, daily_claim_count, total_claims, share_count) " +
                    "VALUES (?, ?, ?, 0, 0, 0, 0, 0, 0, ?, '[]', ?, 0, 0, 0)",
                    new Object[] { user.getId(), effAct, user.getAllianceId(), PARTY_PARTICIPATE_LIMIT, st.dailyClaimDate });
        }
        String today = todayUtc();
        if (!today.equals(st.dailyClaimDate)) {
            st.dailyClaimDate = today;
            st.dailyClaimCount = 0;
        }
        long now = nowSec();
        if (st.partyStatus == 1 && st.partyEndTime <= now) {
            st.partyStatus = 0;
        }
        return st;
    }

    private void savePartyRow(PartyRowState st) {
        jdbc().update(
                "INSERT INTO user_blindbox_party " +
                "(user_id, act_id, alliance_id, active_party_id, party_status, party_start_time, party_end_time, " +
                "open_count, participate_count, participate_limit, claimers_json, daily_claim_date, daily_claim_count, total_claims, share_count) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE alliance_id = VALUES(alliance_id), active_party_id = VALUES(active_party_id), " +
                "party_status = VALUES(party_status), party_start_time = VALUES(party_start_time), " +
                "party_end_time = VALUES(party_end_time), open_count = VALUES(open_count), " +
                "participate_count = VALUES(participate_count), participate_limit = VALUES(participate_limit), " +
                "claimers_json = VALUES(claimers_json), daily_claim_date = VALUES(daily_claim_date), " +
                "daily_claim_count = VALUES(daily_claim_count), total_claims = VALUES(total_claims), " +
                "share_count = VALUES(share_count)",
                new Object[] {
                        st.userId, st.actId, st.allianceId, st.activePartyId, st.partyStatus,
                        st.partyStartTime, st.partyEndTime, st.openCount, st.participateCount,
                        st.participateLimit, JSON.toJSONString(st.claimers),
                        st.dailyClaimDate, st.dailyClaimCount, st.totalClaims, st.shareCount
                });
    }

    private int countActiveAllianceParties(long actId, long allianceId, long selfUid, boolean selfActive) {
        long now = nowSec();
        if (allianceId <= 0L) {
            return selfActive ? 1 : 0;
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT COUNT(*) AS cnt FROM user_blindbox_party " +
                "WHERE act_id = ? AND alliance_id = ? AND party_status = 1 AND party_end_time > ?",
                new Object[] { actId, allianceId, now });
        int cnt = (rows != null && !rows.isEmpty() && rows.get(0).get("cnt") instanceof Number)
                ? ((Number) rows.get(0).get("cnt")).intValue() : 0;
        return cnt;
    }

    public List<PartyBoxPoolView> buildPartyRewardPools() {
        List<PartyBoxPoolView> pools = new ArrayList<PartyBoxPoolView>(3);

        PartyBoxPoolView grand = new PartyBoxPoolView();
        grand.id = 1001; // 豪华奖励 (dd_mb_pty_reward.txt)
        grand.tag = 10;
        grand.count = 1;
        grand.rewards.add(new Reward(GlobalType.freeMojo, 300));
        grand.rewards.add(new Reward(ITEM_LUCKY_CHEST, 0, 3));
        grand.rewards.add(new Reward(ITEM_COLLECTION_HIGH, 0, 1));
        grand.probs.addAll(Arrays.asList(40, 35, 25));
        pools.add(grand);

        PartyBoxPoolView excel = new PartyBoxPoolView();
        excel.id = 1002; // 卓越奖励
        excel.tag = 30;
        excel.count = 1;
        excel.rewards.add(new Reward(GlobalType.freeMojo, 120));
        excel.rewards.add(new Reward(ITEM_BLINDBOX_COIN, 0, 2));
        excel.rewards.add(new Reward(ITEM_RESOURCE_BOX, 2, 2));
        excel.probs.addAll(Arrays.asList(40, 30, 30));
        pools.add(excel);

        PartyBoxPoolView normal = new PartyBoxPoolView();
        normal.id = 1003; // 平凡奖励
        normal.tag = 60;
        normal.count = 1;
        normal.rewards.add(new Reward(GlobalType.food, 15000));
        normal.rewards.add(new Reward(GlobalType.oil, 15000));
        normal.rewards.add(new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, 3));
        normal.probs.addAll(Arrays.asList(40, 35, 25));
        pools.add(normal);

        return pools;
    }

    private List<Reward> rollPartyReward() {
        List<PartyBoxPoolView> pools = buildPartyRewardPools();
        int rollGroup = random.nextInt(100);
        int acc = 0;
        PartyBoxPoolView selectedPool = pools.get(pools.size() - 1);
        for (PartyBoxPoolView p : pools) {
            acc += p.tag;
            if (rollGroup < acc) {
                selectedPool = p;
                break;
            }
        }
        int rollItem = random.nextInt(100);
        int itemAcc = 0;
        Reward chosen = selectedPool.rewards.get(0);
        for (int i = 0; i < selectedPool.rewards.size(); i++) {
            itemAcc += selectedPool.probs.get(i);
            if (rollItem < itemAcc) {
                chosen = selectedPool.rewards.get(i);
                break;
            }
        }
        List<Reward> out = new ArrayList<Reward>(1);
        out.add(chosen.clone());
        return out;
    }

    private BlindBoxPartyResult buildPartyResult(PartyRowState st, boolean ok, String msg,
            List<Reward> granted, List<PartyEntryView> parties) {
        long now = nowSec();
        boolean active = (st.partyStatus == 1 && st.partyEndTime > now && st.activePartyId > 0L);
        BlindBoxPartyResult res = new BlindBoxPartyResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.costReward = new Reward(resolvePartyCostItemGid(), 0, 1);
        res.activePartyId = active ? st.activePartyId : 0L;
        res.partyStartTime = active ? st.partyStartTime : 0L;
        res.partyEndTime = active ? st.partyEndTime : 0L;
        res.activeUserOpenCount = active ? 1 : 0;
        res.openPartyLimit = PARTY_OPEN_USER_LIMIT;
        res.allianceOpenCount = countActiveAllianceParties(st.actId, st.allianceId, st.userId, active);
        res.openPartyAllianceLimit = PARTY_OPEN_ALLIANCE_LIMIT;
        res.totalOpenCount = st.openCount;
        res.participateCount = st.participateCount;
        res.participateLimit = st.participateLimit;
        res.dailyClaimCount = st.dailyClaimCount;
        res.dailyClaimLimit = PARTY_DAILY_CLAIM_LIMIT;
        res.totalClaims = st.totalClaims;
        res.shareCount = st.shareCount;
        res.packageJumpId = PARTY_PACKAGE_JUMP_ID;
        res.rewardPools = buildPartyRewardPools();
        if (parties != null) {
            res.parties.addAll(parties);
        }
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }
        return res;
    }

    public BlindBoxPartyResult queryBlindBoxPartyInfo(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            PartyRowState st = loadOrCreatePartyRow(user, actId);
            return buildPartyResult(st, true, "OK", null, null);
        }
    }

    public BlindBoxPartyResult openBlindBoxParty(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            PartyRowState st = loadOrCreatePartyRow(user, actId);
            long now = nowSec();
            boolean selfActive = (st.partyStatus == 1 && st.partyEndTime > now && st.activePartyId > 0L);
            if (selfActive && PARTY_OPEN_USER_LIMIT <= 1) {
                return buildPartyResult(st, false, "同时可开启的派对已达数量上限，无法继续开启", null, null);
            }
            int alliActive = countActiveAllianceParties(st.actId, st.allianceId, user.getId(), selfActive);
            if (alliActive >= PARTY_OPEN_ALLIANCE_LIMIT) {
                return buildPartyResult(st, false, "联盟同时可开启派对已达上限，无法继续", null, null);
            }

            int costGid = resolvePartyCostItemGid();
            String payErr = payItemOrMojo(user, costGid, 1, PARTY_OPEN_MOJO_FALLBACK, "开启音乐派对");
            if (payErr != null) {
                return buildPartyResult(st, false, payErr, null, null);
            }

            long partyId = System.currentTimeMillis() * 100L + (user.getId() % 100L);
            st.allianceId = user.getAllianceId();
            st.activePartyId = partyId;
            st.partyStatus = 1;
            st.partyStartTime = now;
            st.partyEndTime = now + PARTY_DURATION_SECONDS;
            st.openCount++;
            st.participateCount = 0;
            st.participateLimit = PARTY_PARTICIPATE_LIMIT;
            st.claimers = new ArrayList<Long>();
            savePartyRow(st);

            LoggerService.info("[Batch4Activity] MusicFestivalPartyOpen uid={} pid={} endTime={} totalOpens={}",
                    user.getId(), partyId, st.partyEndTime, st.openCount);
            return buildPartyResult(st, true, "音乐派对已开启！", null, null);
        }
    }

    public BlindBoxPartyResult claimBlindBoxPartyReward(UserInfo user, long actId, long targetUserId) {
        synchronized (lockFor(user.getId())) {
            PartyRowState selfSt = loadOrCreatePartyRow(user, actId);
            long effAct = selfSt.actId;
            long hostUid = (targetUserId > 0L) ? targetUserId : user.getId();
            long now = nowSec();

            if (selfSt.dailyClaimCount >= PARTY_DAILY_CLAIM_LIMIT) {
                return buildPartyResult(selfSt, false, "今日派对奖励领取次数已达上限 (" + PARTY_DAILY_CLAIM_LIMIT + ")", null, null);
            }

            // Load host party row without acquiring lockFor(hostUid) (D2 cross-user deadlock safety)
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> hostRows = jdbc().queryForList(
                    "SELECT * FROM user_blindbox_party WHERE user_id = ? AND act_id = ?",
                    new Object[] { hostUid, effAct });
            if (hostRows == null || hostRows.isEmpty()) {
                return buildPartyResult(selfSt, false, "目标玩家当前没有开启中的音乐派对", null, null);
            }
            PartyRowState hostSt = mapPartyRow(hostRows.get(0));
            if (hostSt.partyStatus != 1 || hostSt.activePartyId <= 0L || hostSt.partyEndTime <= now) {
                return buildPartyResult(selfSt, false, "该音乐派对已结束或未开启", null, null);
            }
            if (hostSt.participateCount >= hostSt.participateLimit) {
                return buildPartyResult(selfSt, false, "该音乐派对奖励已被领完", null, null);
            }
            if (hostSt.claimers.contains(Long.valueOf(user.getId()))) {
                return buildPartyResult(selfSt, false, "你已经领取过本场音乐派对的奖励", null, null);
            }

            List<Long> newClaimers = new ArrayList<Long>(hostSt.claimers);
            newClaimers.add(Long.valueOf(user.getId()));
            int updated = jdbc().update(
                    "UPDATE user_blindbox_party SET participate_count = participate_count + 1, claimers_json = ? " +
                    "WHERE user_id = ? AND act_id = ? AND active_party_id = ? AND party_status = 1 " +
                    "AND party_end_time > ? AND participate_count < participate_limit",
                    new Object[] { JSON.toJSONString(newClaimers), hostUid, effAct, hostSt.activePartyId, now });
            if (updated <= 0) {
                return buildPartyResult(selfSt, false, "该音乐派对已满员或已结束", null, null);
            }

            List<Reward> rolled = rollPartyReward();
            RewardService.getInstance().giveRewards(user, rolled);

            if (hostUid == user.getId()) {
                selfSt.participateCount = hostSt.participateCount + 1;
                selfSt.claimers = newClaimers;
            }
            selfSt.dailyClaimDate = todayUtc();
            selfSt.dailyClaimCount++;
            selfSt.totalClaims++;
            savePartyRow(selfSt);

            LoggerService.info("[Batch4Activity] MusicFestivalPartyReward claimer={} host={} pid={} daily={}",
                    user.getId(), hostUid, hostSt.activePartyId, selfSt.dailyClaimCount);
            return buildPartyResult(selfSt, true, "领取派对奖励成功！", rolled, null);
        }
    }

    public BlindBoxPartyResult shareBlindBoxParty(UserInfo user, long actId, boolean world, long partyId) {
        synchronized (lockFor(user.getId())) {
            PartyRowState st = loadOrCreatePartyRow(user, actId);
            long now = nowSec();
            if (st.partyStatus != 1 || st.activePartyId <= 0L || st.partyEndTime <= now) {
                return buildPartyResult(st, false, "当前没有正在进行中的音乐派对可分享", null, null);
            }
            if (partyId > 0L && partyId != st.activePartyId) {
                return buildPartyResult(st, false, "派对 ID 不匹配 pid=" + partyId, null, null);
            }
            st.shareCount++;
            savePartyRow(st);

            LoggerService.info("[Batch4Activity] ShareMusicFestivalParty uid={} pid={} world={} shareCount={}",
                    user.getId(), st.activePartyId, world, st.shareCount);
            return buildPartyResult(st, true, "分享派对成功！", null, null);
        }
    }

    public BlindBoxPartyResult getBlindBoxPartyList(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            PartyRowState selfSt = loadOrCreatePartyRow(user, actId);
            long effAct = selfSt.actId;
            long now = nowSec();
            List<Map<String, Object>> rows;
            if (user.getAllianceId() > 0L) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> r = jdbc().queryForList(
                        "SELECT p.*, COALESCE(u.name, '') AS user_name " +
                        "FROM user_blindbox_party p LEFT JOIN user_info u ON u.id = p.user_id " +
                        "WHERE p.act_id = ? AND (p.alliance_id = ? OR p.user_id = ?) " +
                        "AND p.party_status = 1 AND p.party_end_time > ? " +
                        "ORDER BY p.party_end_time DESC LIMIT 50",
                        new Object[] { effAct, user.getAllianceId(), user.getId(), now });
                rows = r;
            } else {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> r = jdbc().queryForList(
                        "SELECT p.*, COALESCE(u.name, '') AS user_name " +
                        "FROM user_blindbox_party p LEFT JOIN user_info u ON u.id = p.user_id " +
                        "WHERE p.act_id = ? AND p.user_id = ? " +
                        "AND p.party_status = 1 AND p.party_end_time > ? LIMIT 10",
                        new Object[] { effAct, user.getId(), now });
                rows = r;
            }

            List<PartyEntryView> entries = new ArrayList<PartyEntryView>();
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    PartyRowState pst = mapPartyRow(r);
                    PartyEntryView e = new PartyEntryView();
                    e.partyId = pst.activePartyId;
                    e.hostUserId = pst.userId;
                    e.hostName = (r.get("user_name") != null) ? String.valueOf(r.get("user_name")) : ("Commander#" + pst.userId);
                    e.allianceId = pst.allianceId;
                    e.startTime = pst.partyStartTime;
                    e.endTime = pst.partyEndTime;
                    e.participateCount = pst.participateCount;
                    e.participateCountLimit = pst.participateLimit;
                    boolean claimed = pst.claimers.contains(Long.valueOf(user.getId()));
                    e.status = (claimed || pst.participateCount >= pst.participateLimit) ? 1 : 0;
                    entries.add(e);
                }
            }
            return buildPartyResult(selfSt, true, "OK", null, entries);
        }
    }

    public List<ViewBoxReward> toPartyBoxRewardViews(List<PartyBoxPoolView> pools) {
        List<ViewBoxReward> list = new ArrayList<ViewBoxReward>();
        if (pools != null) {
            for (PartyBoxPoolView p : pools) {
                ViewBoxReward v = new ViewBoxReward();
                v.id = Integer.valueOf(p.id);
                v.count = Integer.valueOf(p.count);
                v.probs = new ArrayList<Integer>(p.probs);
                v.rewards = new ArrayList<Reward>(p.rewards);
                v.res = p.res;
                v.tag = Integer.valueOf(p.tag);
                list.add(v);
            }
        }
        return list;
    }

    public Map<String, Object> packBlindBoxParty(BlindBoxPartyResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("actId", r.actId);
        m.put("pid", r.activePartyId);
        m.put("partyStartTime", r.partyStartTime);
        m.put("partyEndTime", r.partyEndTime);
        m.put("cnt", r.activeUserOpenCount);
        m.put("open_u_l", r.openPartyLimit);
        m.put("a_cnt", r.allianceOpenCount);
        m.put("open_a_l", r.openPartyAllianceLimit);
        m.put("totalOpenCount", r.totalOpenCount);
        m.put("participateCount", r.participateCount);
        m.put("participateLimit", r.participateLimit);
        m.put("r_cnt", r.dailyClaimCount);
        m.put("r_cnt_conf", r.dailyClaimLimit);
        m.put("totalClaims", r.totalClaims);
        m.put("shareCount", r.shareCount);
        m.put("p_j_id", r.packageJumpId);
        m.put("c", packReward(r.costReward));

        List<Map<String, Object>> poolsOut = new ArrayList<Map<String, Object>>();
        for (PartyBoxPoolView p : r.rewardPools) {
            Map<String, Object> pm = new LinkedHashMap<String, Object>();
            pm.put("id", p.id);
            pm.put("tag", p.tag);
            pm.put("c", p.count);
            pm.put("prob", new ArrayList<Integer>(p.probs));
            pm.put("r", packRewards(p.rewards));
            poolsOut.add(pm);
        }
        m.put("rewardPools", poolsOut);

        List<Map<String, Object>> partyListOut = new ArrayList<Map<String, Object>>();
        for (PartyEntryView pe : r.parties) {
            Map<String, Object> em = new LinkedHashMap<String, Object>();
            em.put("id", pe.partyId);
            em.put("hostUserId", pe.hostUserId);
            em.put("hostName", pe.hostName);
            em.put("allianceId", pe.allianceId);
            em.put("st", pe.startTime);
            em.put("et", pe.endTime);
            em.put("pc", pe.participateCount);
            em.put("pcl", pe.participateCountLimit);
            em.put("status", pe.status);
            partyListOut.add(em);
        }
        m.put("pt", partyListOut);
        m.put("r", packRewards(r.grantedRewards));
        return m;
    }

    // ==================== 4. 3091 BlindBoxMusicGame / Rhythm (971300 - 971305) ====================

    public static class RhythmTaskView {
        public int taskId;
        public int taskType;
        public int taskCurrent;
        public int taskReq;
        public String taskDesc;
        public int taskJump = RHYTHM_TASK_JUMP_ID;
        public int taskStatus; // 1=in_progress, 2=claimable, 3=claimed
        public List<Reward> rewardList = new ArrayList<Reward>();
    }

    public static class RhythmRankRow {
        public int rank;
        public long uid;
        public String name;
        public int bestScore;
        public long totalScore;
        public int serverId;
    }

    public static class RhythmResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int bestScore;
        public long totalScore;
        public int playCount;
        public int autoPlayCount;
        public int activeMusicIndex;
        public int taskClaimedMask;
        public int fastScore = RHYTHM_FAST_SCORE;
        public int packageJumpId = RHYTHM_PACKAGE_JUMP_ID;
        public boolean newRecord;
        public int lastScore;
        public int musicIndex;
        public List<Reward> costRewards = new ArrayList<Reward>();
        public List<RhythmTaskView> tasks = new ArrayList<RhythmTaskView>();
        public List<RhythmRankRow> ranks = new ArrayList<RhythmRankRow>();
        public RhythmRankRow selfRank;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    private static class RhythmState {
        long userId;
        long actId;
        int bestScore;
        long totalScore;
        int playCount;
        int autoPlayCount;
        int activeMusicIndex;
        long gameStartTime;
        int taskClaimedMask;
    }

    private RhythmState loadOrCreateRhythm(long userId, long actId) {
        long effAct = (actId > 0L) ? actId : DEFAULT_BLINDBOX_RHYTHM_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT * FROM user_blindbox_rhythm WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effAct });
        RhythmState st = new RhythmState();
        st.userId = userId;
        st.actId = effAct;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.bestScore = ((Number) r.get("best_score")).intValue();
            st.totalScore = ((Number) r.get("total_score")).longValue();
            st.playCount = ((Number) r.get("play_count")).intValue();
            st.autoPlayCount = ((Number) r.get("auto_play_count")).intValue();
            st.activeMusicIndex = ((Number) r.get("active_music_index")).intValue();
            st.gameStartTime = ((Number) r.get("game_start_time")).longValue();
            st.taskClaimedMask = ((Number) r.get("task_claimed_mask")).intValue();
        } else {
            jdbc().update(
                    "INSERT IGNORE INTO user_blindbox_rhythm " +
                    "(user_id, act_id, best_score, total_score, play_count, auto_play_count, active_music_index, game_start_time, task_claimed_mask) " +
                    "VALUES (?, ?, 0, 0, 0, 0, 0, 0, 0)",
                    new Object[] { userId, effAct });
        }
        return st;
    }

    private void saveRhythm(RhythmState st) {
        jdbc().update(
                "INSERT INTO user_blindbox_rhythm " +
                "(user_id, act_id, best_score, total_score, play_count, auto_play_count, active_music_index, game_start_time, task_claimed_mask) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE best_score = VALUES(best_score), total_score = VALUES(total_score), " +
                "play_count = VALUES(play_count), auto_play_count = VALUES(auto_play_count), " +
                "active_music_index = VALUES(active_music_index), game_start_time = VALUES(game_start_time), " +
                "task_claimed_mask = VALUES(task_claimed_mask)",
                new Object[] {
                        st.userId, st.actId, st.bestScore, st.totalScore, st.playCount,
                        st.autoPlayCount, st.activeMusicIndex, st.gameStartTime, st.taskClaimedMask
                });
    }

    public List<ViewRhythmFinish> buildRhythmFinishList() {
        List<ViewRhythmFinish> list = new ArrayList<ViewRhythmFinish>(3);

        ViewRhythmFinish gradeB = new ViewRhythmFinish();
        gradeB.id = Integer.valueOf(1001); // B
        gradeB.point = Integer.valueOf(0);
        gradeB.rewards.add(new Reward(GlobalType.food, 10000));
        gradeB.rewards.add(new Reward(GlobalType.freeMojo, 40));
        gradeB.probs.addAll(Arrays.asList(60, 40));
        list.add(gradeB);

        ViewRhythmFinish gradeA = new ViewRhythmFinish();
        gradeA.id = Integer.valueOf(1002); // A
        gradeA.point = Integer.valueOf(800);
        gradeA.rewards.add(new Reward(GlobalType.freeMojo, 100));
        gradeA.rewards.add(new Reward(ITEM_BLINDBOX_COIN, 0, 1));
        gradeA.rewards.add(new Reward(ITEM_RESOURCE_BOX, 1, 2));
        gradeA.probs.addAll(Arrays.asList(40, 35, 25));
        list.add(gradeA);

        ViewRhythmFinish gradeS = new ViewRhythmFinish();
        gradeS.id = Integer.valueOf(1003); // S
        gradeS.point = Integer.valueOf(1600);
        gradeS.rewards.add(new Reward(GlobalType.freeMojo, 220));
        gradeS.rewards.add(new Reward(ITEM_BLINDBOX_COIN, 0, 2));
        gradeS.rewards.add(new Reward(ITEM_LUCKY_CHEST, 0, 2));
        gradeS.probs.addAll(Arrays.asList(40, 35, 25));
        list.add(gradeS);

        return list;
    }

    public List<ActivityRankReward> buildRhythmRankRewards() {
        List<ActivityRankReward> list = new ArrayList<ActivityRankReward>(4);

        ActivityRankReward r1 = new ActivityRankReward();
        r1.startIndex = 1;
        r1.endIndex = 1;
        r1.rewards.add(new Reward(GlobalType.freeMojo, 1000));
        r1.rewards.add(new Reward(ITEM_LUCKY_CHEST, 0, 5));
        list.add(r1);

        ActivityRankReward r2 = new ActivityRankReward();
        r2.startIndex = 2;
        r2.endIndex = 3;
        r2.rewards.add(new Reward(GlobalType.freeMojo, 600));
        r2.rewards.add(new Reward(ITEM_LUCKY_CHEST, 0, 3));
        list.add(r2);

        ActivityRankReward r3 = new ActivityRankReward();
        r3.startIndex = 4;
        r3.endIndex = 10;
        r3.rewards.add(new Reward(GlobalType.freeMojo, 300));
        r3.rewards.add(new Reward(ITEM_BLINDBOX_COIN, 0, 3));
        list.add(r3);

        ActivityRankReward r4 = new ActivityRankReward();
        r4.startIndex = 11;
        r4.endIndex = 50;
        r4.rewards.add(new Reward(GlobalType.freeMojo, 150));
        r4.rewards.add(new Reward(ITEM_BLINDBOX_COIN, 0, 1));
        list.add(r4);

        return list;
    }

    public List<ViewRhythmScore> buildRhythmScoreList() {
        int[][] defs = new int[][] {
            { 1, 100 }, // once-Perfect
            { 2, 60 },  // Common
            { 3, 10 },  // once-Miss
            { 4, 160 }, // twice-Perfect
            { 5, 20 }   // twice-Miss
        };
        List<ViewRhythmScore> list = new ArrayList<ViewRhythmScore>(defs.length);
        for (int[] d : defs) {
            ViewRhythmScore vs = new ViewRhythmScore();
            vs.type = Integer.valueOf(d[0]);
            vs.score = Integer.valueOf(d[1]);
            list.add(vs);
        }
        return list;
    }

    public List<ViewRhythmCombo> buildRhythmComboList() {
        int[][] defs = new int[][] {
            { 1, 5, 120 },
            { 2, 10, 150 },
            { 3, 15, 200 }
        };
        List<ViewRhythmCombo> list = new ArrayList<ViewRhythmCombo>(defs.length);
        for (int[] d : defs) {
            ViewRhythmCombo vc = new ViewRhythmCombo();
            vc.id = Integer.valueOf(d[0]);
            vc.combo = Integer.valueOf(d[1]);
            vc.rate = Integer.valueOf(d[2]);
            list.add(vc);
        }
        return list;
    }

    public List<ViewRhythmMusic> buildRhythmMusicList() {
        List<ViewRhythmMusic> list = new ArrayList<ViewRhythmMusic>(2);

        ViewRhythmMusic m1 = new ViewRhythmMusic();
        m1.musicId = Integer.valueOf(1);
        m1.musicName = "musicgame_1.mp3";
        m1.maxPoints = Integer.valueOf(2400);
        m1.times = Integer.valueOf(30);
        m1.volume = Integer.valueOf(80);
        list.add(m1);

        ViewRhythmMusic m2 = new ViewRhythmMusic();
        m2.musicId = Integer.valueOf(2);
        m2.musicName = "musicgame_2.mp3";
        m2.maxPoints = Integer.valueOf(2800);
        m2.times = Integer.valueOf(30);
        m2.volume = Integer.valueOf(80);
        list.add(m2);

        return list;
    }

    public List<ViewRhythmBeat> buildRhythmBeatList() {
        List<ViewRhythmBeat> list = new ArrayList<ViewRhythmBeat>(38);
        // Track 1: 18 ascending beats from 2.0s to 27.5s (< 30s duration)
        double[] t1Times = new double[] {
            2.0, 3.5, 5.0, 6.5, 8.0, 9.5, 11.0, 12.5, 14.0,
            15.5, 17.0, 18.5, 20.0, 21.5, 23.0, 24.5, 26.0, 27.5
        };
        int id = 1;
        for (int i = 0; i < t1Times.length; i++) {
            ViewRhythmBeat b = new ViewRhythmBeat();
            b.id = Integer.valueOf(id++);
            b.type = Integer.valueOf(1);
            b.beatType = Integer.valueOf((i >= 9 && i % 3 == 0) ? 2 : 1);
            b.time = Double.valueOf(t1Times[i]);
            list.add(b);
        }

        // Track 2: 20 ascending beats from 1.8s to 27.4s (< 30s duration)
        double[] t2Times = new double[] {
            1.8, 3.1, 4.4, 5.8, 7.1, 8.5, 9.8, 11.2, 12.6, 14.0,
            15.3, 16.7, 18.0, 19.4, 20.7, 22.1, 23.4, 24.8, 26.1, 27.4
        };
        for (int i = 0; i < t2Times.length; i++) {
            ViewRhythmBeat b = new ViewRhythmBeat();
            b.id = Integer.valueOf(id++);
            b.type = Integer.valueOf(2);
            b.beatType = Integer.valueOf((i >= 8 && i % 2 == 0) ? 2 : 1);
            b.time = Double.valueOf(t2Times[i]);
            list.add(b);
        }
        return list;
    }

    private List<RhythmTaskView> buildRhythmTasks(RhythmState st) {
        List<RhythmTaskView> tasks = new ArrayList<RhythmTaskView>(5);

        tasks.add(makeRhythmTask(1, 1, st.playCount, 1, "参与一起摇滚 $0 次", st.taskClaimedMask,
                Arrays.asList(new Reward(GlobalType.freeMojo, 50), new Reward(ITEM_BLINDBOX_COIN, 0, 1))));
        tasks.add(makeRhythmTask(2, 1, st.playCount, 3, "参与一起摇滚 $0 次", st.taskClaimedMask,
                Arrays.asList(new Reward(GlobalType.freeMojo, 100), new Reward(ITEM_BLINDBOX_COIN, 0, 2))));
        tasks.add(makeRhythmTask(3, 2, st.bestScore, 800, "单局摇滚得分达到 $0", st.taskClaimedMask,
                Arrays.asList(new Reward(GlobalType.freeMojo, 120), new Reward(ITEM_LUCKY_CHEST, 0, 1))));
        tasks.add(makeRhythmTask(4, 2, st.bestScore, 1600, "单局摇滚得分达到 $0", st.taskClaimedMask,
                Arrays.asList(new Reward(GlobalType.freeMojo, 200), new Reward(ITEM_LUCKY_CHEST, 0, 2))));
        int clampedTotal = (st.totalScore > Integer.MAX_VALUE) ? Integer.MAX_VALUE : (int) st.totalScore;
        tasks.add(makeRhythmTask(5, 3, clampedTotal, 3000, "累计摇滚积分达到 $0", st.taskClaimedMask,
                Arrays.asList(new Reward(GlobalType.freeMojo, 300), new Reward(ITEM_COLLECTION_HIGH, 0, 1))));

        return tasks;
    }

    private RhythmTaskView makeRhythmTask(int id, int type, int current, int req, String desc, int mask, List<Reward> rewards) {
        RhythmTaskView tv = new RhythmTaskView();
        tv.taskId = id;
        tv.taskType = type;
        tv.taskCurrent = Math.min(current, req);
        tv.taskReq = req;
        tv.taskDesc = desc;
        tv.taskJump = RHYTHM_TASK_JUMP_ID;
        boolean claimed = (mask & (1 << (id - 1))) != 0;
        tv.taskStatus = claimed ? 3 : ((current >= req) ? 2 : 1);
        tv.rewardList = new ArrayList<Reward>(rewards);
        return tv;
    }

    public List<ViewRhythmTask> toRhythmTaskViews(List<RhythmTaskView> tasks) {
        List<ViewRhythmTask> out = new ArrayList<ViewRhythmTask>();
        if (tasks != null) {
            for (RhythmTaskView t : tasks) {
                ViewRhythmTask v = new ViewRhythmTask();
                v.taskId = Integer.valueOf(t.taskId);
                v.taskType = Integer.valueOf(t.taskType);
                v.taskCurrent = Integer.valueOf(t.taskCurrent);
                v.taskReq = Integer.valueOf(t.taskReq);
                v.taskDesc = t.taskDesc;
                v.taskJump = Integer.valueOf(t.taskJump);
                v.taskStatus = Integer.valueOf(t.taskStatus);
                v.rewardList = new ArrayList<Reward>(t.rewardList);
                out.add(v);
            }
        }
        return out;
    }

    private List<Reward> computeRhythmScoreRewards(int score, int runs) {
        List<Reward> raw = new ArrayList<Reward>();
        for (int i = 0; i < runs; i++) {
            if (score >= 1600) {
                raw.add(new Reward(GlobalType.freeMojo, 220));
                raw.add(new Reward(ITEM_BLINDBOX_COIN, 0, 2));
                raw.add(new Reward(ITEM_LUCKY_CHEST, 0, 1));
            } else if (score >= 800) {
                raw.add(new Reward(GlobalType.freeMojo, 100));
                raw.add(new Reward(ITEM_BLINDBOX_COIN, 0, 1));
                raw.add(new Reward(ITEM_RESOURCE_BOX, 1, 1));
            } else {
                raw.add(new Reward(GlobalType.food, 10000));
                raw.add(new Reward(GlobalType.freeMojo, 40));
            }
        }
        return Reward.getCombineRewards(raw);
    }

    private RhythmResult buildRhythmResult(RhythmState st, boolean ok, String msg,
            boolean newRecord, int lastScore, int musicIndex, List<Reward> granted) {
        RhythmResult res = new RhythmResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.bestScore = st.bestScore;
        res.totalScore = st.totalScore;
        res.playCount = st.playCount;
        res.autoPlayCount = st.autoPlayCount;
        res.activeMusicIndex = st.activeMusicIndex;
        res.taskClaimedMask = st.taskClaimedMask;
        res.fastScore = RHYTHM_FAST_SCORE;
        res.packageJumpId = RHYTHM_PACKAGE_JUMP_ID;
        res.newRecord = newRecord;
        res.lastScore = lastScore;
        res.musicIndex = (musicIndex > 0) ? musicIndex : st.activeMusicIndex;
        res.costRewards.add(new Reward(resolveRhythmCostItemGid(), 0, 1));
        res.tasks = buildRhythmTasks(st);
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }
        return res;
    }

    public RhythmResult rhythmQueryInfo(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            RhythmState st = loadOrCreateRhythm(user.getId(), actId);
            return buildRhythmResult(st, true, "OK", false, 0, 0, null);
        }
    }

    public RhythmResult rhythmStartGame(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            RhythmState st = loadOrCreateRhythm(user.getId(), actId);
            int costGid = resolveRhythmCostItemGid();
            String payErr = payItemOrMojo(user, costGid, 1, RHYTHM_START_MOJO_FALLBACK, "开始一起摇滚");
            if (payErr != null) {
                return buildRhythmResult(st, false, payErr, false, 0, 0, null);
            }
            int track = (st.playCount % 2) + 1; // alternates 1 and 2
            st.activeMusicIndex = track;
            st.gameStartTime = nowSec();
            saveRhythm(st);

            LoggerService.info("[Batch4Activity] RhythmStartGame uid={} track={}", user.getId(), track);
            return buildRhythmResult(st, true, "开始摇滚！", false, 0, track, null);
        }
    }

    public RhythmResult rhythmFinishGame(UserInfo user, long actId, int rawScore) {
        synchronized (lockFor(user.getId())) {
            RhythmState st = loadOrCreateRhythm(user.getId(), actId);
            if (st.activeMusicIndex <= 0) {
                return buildRhythmResult(st, false, "当前没有进行中的摇滚对局，请先开始游戏", false, 0, 0, null);
            }
            int score = Math.max(0, Math.min(RHYTHM_MAX_SCORE_CLAMP, rawScore));
            boolean newRecord = score > st.bestScore;
            int playedTrack = st.activeMusicIndex;
            if (newRecord) {
                st.bestScore = score;
            }
            st.totalScore += score;
            st.playCount++;
            st.activeMusicIndex = 0;
            st.gameStartTime = 0L;

            List<Reward> rewards = computeRhythmScoreRewards(score, 1);
            RewardService.getInstance().giveRewards(user, rewards);
            saveRhythm(st);

            LoggerService.info("[Batch4Activity] RhythmFinishGame uid={} score={} best={} newRecord={}",
                    user.getId(), score, st.bestScore, newRecord);
            return buildRhythmResult(st, true, newRecord ? "刷新最高分记录！" : "结算完成",
                    newRecord, score, playedTrack, rewards);
        }
    }

    public RhythmResult rhythmTask(UserInfo user, long actId, int opType, Integer taskId) {
        synchronized (lockFor(user.getId())) {
            RhythmState st = loadOrCreateRhythm(user.getId(), actId);
            if (opType == 0) {
                return buildRhythmResult(st, true, "OK", false, 0, 0, null);
            }
            if (opType != 1 || taskId == null) {
                return buildRhythmResult(st, false, "非法的任务操作参数 opType=" + opType, false, 0, 0, null);
            }
            int tid = taskId.intValue();
            List<RhythmTaskView> tasks = buildRhythmTasks(st);
            RhythmTaskView target = null;
            for (RhythmTaskView t : tasks) {
                if (t.taskId == tid) {
                    target = t;
                    break;
                }
            }
            if (target == null) {
                return buildRhythmResult(st, false, "不存在的摇滚任务 taskId=" + tid, false, 0, 0, null);
            }
            if (target.taskStatus == 3) {
                return buildRhythmResult(st, false, "该任务奖励已领取", false, 0, 0, null);
            }
            if (target.taskStatus != 2) {
                return buildRhythmResult(st, false, "任务尚未完成 (" + target.taskCurrent + "/" + target.taskReq + ")", false, 0, 0, null);
            }

            st.taskClaimedMask |= (1 << (tid - 1));
            List<Reward> granted = Reward.getCombineRewards(target.rewardList);
            RewardService.getInstance().giveRewards(user, granted);
            saveRhythm(st);

            LoggerService.info("[Batch4Activity] RhythmTaskClaim uid={} taskId={}", user.getId(), tid);
            return buildRhythmResult(st, true, "领取任务奖励成功！", false, 0, 0, granted);
        }
    }

    public RhythmResult rhythmRank(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            RhythmState st = loadOrCreateRhythm(user.getId(), actId);
            RhythmResult res = buildRhythmResult(st, true, "OK", false, 0, 0, null);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT r.user_id, r.best_score, r.total_score, COALESCE(u.name, '') AS user_name " +
                    "FROM user_blindbox_rhythm r LEFT JOIN user_info u ON u.id = r.user_id " +
                    "WHERE r.act_id = ? AND r.best_score > 0 " +
                    "ORDER BY r.best_score DESC, r.total_score DESC, r.user_id ASC LIMIT 50",
                    new Object[] { st.actId });
            int idx = 1;
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    RhythmRankRow rr = new RhythmRankRow();
                    rr.rank = idx++;
                    rr.uid = ((Number) r.get("user_id")).longValue();
                    String nm = (r.get("user_name") != null) ? String.valueOf(r.get("user_name")) : "";
                    rr.name = nm.isEmpty() ? ("Commander#" + rr.uid) : nm;
                    rr.bestScore = ((Number) r.get("best_score")).intValue();
                    rr.totalScore = ((Number) r.get("total_score")).longValue();
                    rr.serverId = ConstantConfig.server_id;
                    res.ranks.add(rr);
                    if (rr.uid == user.getId()) {
                        res.selfRank = rr;
                    }
                }
            }
            if (res.selfRank == null) {
                RhythmRankRow self = new RhythmRankRow();
                self.uid = user.getId();
                self.name = (user.getName() != null && !user.getName().isEmpty()) ? user.getName() : ("Commander#" + user.getId());
                self.bestScore = st.bestScore;
                self.totalScore = st.totalScore;
                self.serverId = ConstantConfig.server_id;
                if (st.bestScore > 0) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> cntRows = jdbc().queryForList(
                            "SELECT COUNT(*) AS ahead FROM user_blindbox_rhythm " +
                            "WHERE act_id = ? AND (best_score > ? OR (best_score = ? AND total_score > ?) " +
                            "OR (best_score = ? AND total_score = ? AND user_id < ?))",
                            new Object[] { st.actId, st.bestScore, st.bestScore, st.totalScore, st.bestScore, st.totalScore, user.getId() });
                    int ahead = (cntRows != null && !cntRows.isEmpty() && cntRows.get(0).get("ahead") instanceof Number)
                            ? ((Number) cntRows.get(0).get("ahead")).intValue() : 0;
                    self.rank = ahead + 1;
                } else {
                    self.rank = 0;
                }
                res.selfRank = self;
            }
            return res;
        }
    }

    public RhythmResult rhythmAutoGame(UserInfo user, long actId, int useCount) {
        synchronized (lockFor(user.getId())) {
            RhythmState st = loadOrCreateRhythm(user.getId(), actId);
            if (useCount <= 0 || useCount > 100) {
                return buildRhythmResult(st, false, "非法的扫荡次数 useCount=" + useCount, false, 0, 0, null);
            }
            if (st.bestScore < RHYTHM_FAST_SCORE) {
                return buildRhythmResult(st, false, "最高分达到 " + RHYTHM_FAST_SCORE + " 后才可开启一键摇滚", false, 0, 0, null);
            }
            int costGid = resolveRhythmCostItemGid();
            String payErr = payItemOrMojo(user, costGid, useCount, useCount * RHYTHM_START_MOJO_FALLBACK, "一键摇滚");
            if (payErr != null) {
                return buildRhythmResult(st, false, payErr, false, 0, 0, null);
            }

            List<Reward> rewards = computeRhythmScoreRewards(st.bestScore, useCount);
            RewardService.getInstance().giveRewards(user, rewards);

            st.playCount += useCount;
            st.autoPlayCount += useCount;
            st.totalScore += (long) st.bestScore * useCount;
            saveRhythm(st);

            LoggerService.info("[Batch4Activity] RhythmAutoGame uid={} useCount={} bestScore={} totalScore={}",
                    user.getId(), useCount, st.bestScore, st.totalScore);
            return buildRhythmResult(st, true, "一键摇滚 x" + useCount + " 结算成功！", false, st.bestScore, 0, rewards);
        }
    }

    public Map<String, Object> packRhythm(RhythmResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("actId", r.actId);
        m.put("m_s", r.bestScore);
        m.put("totalScore", r.totalScore);
        m.put("playCount", r.playCount);
        m.put("autoPlayCount", r.autoPlayCount);
        m.put("activeMusicIndex", r.activeMusicIndex);
        m.put("b", r.musicIndex);
        m.put("f_r_s", r.fastScore);
        m.put("p_j_id", r.packageJumpId);
        m.put("n_r", r.newRecord);
        m.put("lastScore", r.lastScore);
        m.put("c_r", packRewards(r.costRewards));
        m.put("s_r", packRewards(r.grantedRewards));

        List<Map<String, Object>> tasksOut = new ArrayList<Map<String, Object>>();
        for (RhythmTaskView t : r.tasks) {
            Map<String, Object> tm = new LinkedHashMap<String, Object>();
            tm.put("t_id", t.taskId);
            tm.put("t_ty", t.taskType);
            tm.put("t_c", t.taskCurrent);
            tm.put("t_req", t.taskReq);
            tm.put("t_d", t.taskDesc);
            tm.put("t_j", t.taskJump);
            tm.put("t_s", t.taskStatus);
            tm.put("r_l", packRewards(t.rewardList));
            tasksOut.add(tm);
        }
        m.put("t_l", tasksOut);

        List<Map<String, Object>> ranksOut = new ArrayList<Map<String, Object>>();
        for (RhythmRankRow rr : r.ranks) {
            Map<String, Object> rm = new LinkedHashMap<String, Object>();
            rm.put("rank", rr.rank);
            rm.put("uid", rr.uid);
            rm.put("name", rr.name);
            rm.put("bestScore", rr.bestScore);
            rm.put("totalScore", rr.totalScore);
            rm.put("serverId", rr.serverId);
            ranksOut.add(rm);
        }
        m.put("r_l", ranksOut);
        if (r.selfRank != null) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("rank", r.selfRank.rank);
            sm.put("uid", r.selfRank.uid);
            sm.put("name", r.selfRank.name);
            sm.put("bestScore", r.selfRank.bestScore);
            sm.put("totalScore", r.selfRank.totalScore);
            sm.put("serverId", r.selfRank.serverId);
            m.put("m_r", sm);
        }
        return m;
    }

    // ==================== 5. 3092 SelectRedPackage / RedEnvelope (971320 - 971322) ====================

    public static class RedEnvelopePackageView {
        public int id;
        public int gid;
        public int packageType; // 1=alliance, 2=world
        public int buyCount;
        public int totalCount;
    }

    public static class RedEnvelopeMilestoneView {
        public int points;
        public boolean specialShow;
        public int status; // 1=locked, 2=claimable, 3=claimed
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class RedEnvelopeResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int selectedEnvelopeId;
        public int currentScore;
        public int alliScore = RED_ENVELOPE_ALLI_SCORE;
        public int worldScore = RED_ENVELOPE_WORLD_SCORE;
        public int milestoneClaimedMask;
        public List<RedEnvelopePackageView> packages = new ArrayList<RedEnvelopePackageView>();
        public List<RedEnvelopeMilestoneView> milestones = new ArrayList<RedEnvelopeMilestoneView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    private static class RedEnvelopeState {
        long userId;
        long actId;
        int selectedEnvelopeId = RED_ENVELOPE_DEFAULT_ID;
        int score;
        Map<Integer, Integer> buyCounts = new LinkedHashMap<Integer, Integer>();
        int milestoneClaimedMask;
    }

    private RedEnvelopeState loadOrCreateRedEnvelope(long userId, long actId) {
        long effAct = (actId > 0L) ? actId : DEFAULT_SELECT_RED_PACKAGE_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT * FROM user_select_red_package WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effAct });
        RedEnvelopeState st = new RedEnvelopeState();
        st.userId = userId;
        st.actId = effAct;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.selectedEnvelopeId = ((Number) r.get("selected_envelope_id")).intValue();
            if (!isValidRedEnvelopeId(st.selectedEnvelopeId)) {
                st.selectedEnvelopeId = RED_ENVELOPE_DEFAULT_ID;
            }
            st.score = ((Number) r.get("score")).intValue();
            st.buyCounts = parseIntIntMapJson((String) r.get("buy_counts_json"));
            st.milestoneClaimedMask = ((Number) r.get("milestone_claimed_mask")).intValue();
        } else {
            jdbc().update(
                    "INSERT IGNORE INTO user_select_red_package " +
                    "(user_id, act_id, selected_envelope_id, score, buy_counts_json, milestone_claimed_mask) " +
                    "VALUES (?, ?, ?, 0, '{}', 0)",
                    new Object[] { userId, effAct, RED_ENVELOPE_DEFAULT_ID });
        }
        return st;
    }

    private void saveRedEnvelope(RedEnvelopeState st) {
        jdbc().update(
                "INSERT INTO user_select_red_package " +
                "(user_id, act_id, selected_envelope_id, score, buy_counts_json, milestone_claimed_mask) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE selected_envelope_id = VALUES(selected_envelope_id), score = VALUES(score), " +
                "buy_counts_json = VALUES(buy_counts_json), milestone_claimed_mask = VALUES(milestone_claimed_mask)",
                new Object[] {
                        st.userId, st.actId, st.selectedEnvelopeId, st.score,
                        JSON.toJSONString(st.buyCounts), st.milestoneClaimedMask
                });
    }

    private static boolean isValidRedEnvelopeId(int id) {
        return (id >= 101 && id <= 105) || (id >= 201 && id <= 205);
    }

    private List<RedEnvelopePackageView> buildRedEnvelopePackages(RedEnvelopeState st) {
        List<RedEnvelopePackageView> list = new ArrayList<RedEnvelopePackageView>(10);
        // 101..105: Alliance envelopes (official item GIDs 67240478..67240482)
        for (int i = 0; i < 5; i++) {
            RedEnvelopePackageView p = new RedEnvelopePackageView();
            p.id = 101 + i;
            p.gid = resolveRedEnvelopeItemGid(67240478 + i, false);
            p.packageType = 1;
            p.buyCount = st.buyCounts.containsKey(p.id) ? st.buyCounts.get(p.id).intValue() : 0;
            p.totalCount = RED_ENVELOPE_TOTAL_BUY_LIMIT;
            list.add(p);
        }
        // 201..205: World envelopes (official item GIDs 67240483..67240487)
        for (int i = 0; i < 5; i++) {
            RedEnvelopePackageView p = new RedEnvelopePackageView();
            p.id = 201 + i;
            p.gid = resolveRedEnvelopeItemGid(67240483 + i, true);
            p.packageType = 2;
            p.buyCount = st.buyCounts.containsKey(p.id) ? st.buyCounts.get(p.id).intValue() : 0;
            p.totalCount = RED_ENVELOPE_TOTAL_BUY_LIMIT;
            list.add(p);
        }
        return list;
    }

    private List<Reward> getRedEnvelopeMilestoneRewards(int idx) {
        List<Reward> list = new ArrayList<Reward>();
        switch (idx) {
        case 0:
            list.add(new Reward(GlobalType.freeMojo, 100));
            list.add(new Reward(ITEM_BLINDBOX_COIN, 0, 1));
            break;
        case 1:
            list.add(new Reward(GlobalType.freeMojo, 200));
            list.add(new Reward(ITEM_BLINDBOX_COIN, 0, 2));
            list.add(new Reward(ITEM_RESOURCE_BOX, 2, 2));
            break;
        case 2:
            list.add(new Reward(GlobalType.freeMojo, 350));
            list.add(new Reward(ITEM_BLINDBOX_COIN, 0, 3));
            list.add(new Reward(ITEM_LUCKY_CHEST, 0, 2));
            break;
        case 3:
            list.add(new Reward(ITEM_LUCKY_CHEST, 0, 4));
            list.add(new Reward(GlobalType.freeMojo, 500));
            list.add(new Reward(ITEM_COLLECTION_HIGH, 0, 1));
            break;
        default:
            list.add(new Reward(ITEM_COLLECTION_HIGH, 0, 3));
            list.add(new Reward(GlobalType.freeMojo, 800));
            list.add(new Reward(ITEM_LUCKY_CHEST, 0, 6));
            break;
        }
        return list;
    }

    private List<RedEnvelopeMilestoneView> buildRedEnvelopeMilestones(RedEnvelopeState st) {
        List<RedEnvelopeMilestoneView> list = new ArrayList<RedEnvelopeMilestoneView>(RED_ENVELOPE_MILESTONES.length);
        for (int i = 0; i < RED_ENVELOPE_MILESTONES.length; i++) {
            int pts = RED_ENVELOPE_MILESTONES[i];
            boolean claimed = (st.milestoneClaimedMask & (1 << i)) != 0;
            RedEnvelopeMilestoneView mv = new RedEnvelopeMilestoneView();
            mv.points = pts;
            mv.specialShow = (i >= 3);
            mv.status = claimed ? 3 : ((st.score >= pts) ? 2 : 1);
            mv.rewards = getRedEnvelopeMilestoneRewards(i);
            list.add(mv);
        }
        return list;
    }

    private RedEnvelopeResult buildRedEnvelopeResult(RedEnvelopeState st, boolean ok, String msg, List<Reward> granted) {
        RedEnvelopeResult res = new RedEnvelopeResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.selectedEnvelopeId = st.selectedEnvelopeId;
        res.currentScore = st.score;
        res.alliScore = RED_ENVELOPE_ALLI_SCORE;
        res.worldScore = RED_ENVELOPE_WORLD_SCORE;
        res.milestoneClaimedMask = st.milestoneClaimedMask;
        res.packages = buildRedEnvelopePackages(st);
        res.milestones = buildRedEnvelopeMilestones(st);
        if (granted != null) {
            res.grantedRewards.addAll(granted);
        }
        return res;
    }

    public RedEnvelopeResult queryRedEnvelope(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            RedEnvelopeState st = loadOrCreateRedEnvelope(user.getId(), actId);
            return buildRedEnvelopeResult(st, true, "OK", null);
        }
    }

    public RedEnvelopeResult setRedEnvelopePackage(UserInfo user, long actId, int envelopeId) {
        synchronized (lockFor(user.getId())) {
            RedEnvelopeState st = loadOrCreateRedEnvelope(user.getId(), actId);
            if (!isValidRedEnvelopeId(envelopeId)) {
                return buildRedEnvelopeResult(st, false, "非法的红包挡位 id=" + envelopeId, null);
            }
            int bought = st.buyCounts.containsKey(envelopeId) ? st.buyCounts.get(envelopeId).intValue() : 0;
            if (bought >= RED_ENVELOPE_TOTAL_BUY_LIMIT) {
                return buildRedEnvelopeResult(st, false, "当前红包已发完，请重新选择", null);
            }
            st.selectedEnvelopeId = envelopeId;
            saveRedEnvelope(st);

            LoggerService.info("[Batch4Activity] RedEnvelopeSetPackage uid={} envelopeId={}", user.getId(), envelopeId);
            return buildRedEnvelopeResult(st, true, "已切换红包挡位 id=" + envelopeId, null);
        }
    }

    public RedEnvelopeResult claimRedEnvelopeMilestone(UserInfo user, long actId, int milestoneScore) {
        synchronized (lockFor(user.getId())) {
            RedEnvelopeState st = loadOrCreateRedEnvelope(user.getId(), actId);
            int targetIdx = -1;
            for (int i = 0; i < RED_ENVELOPE_MILESTONES.length; i++) {
                if (RED_ENVELOPE_MILESTONES[i] == milestoneScore) {
                    targetIdx = i;
                    break;
                }
            }
            if (targetIdx < 0) {
                return buildRedEnvelopeResult(st, false, "不存在的里程碑分数 score=" + milestoneScore, null);
            }
            int bit = 1 << targetIdx;
            if ((st.milestoneClaimedMask & bit) != 0) {
                return buildRedEnvelopeResult(st, false, "该里程碑奖励已领取", null);
            }
            if (st.score < milestoneScore) {
                return buildRedEnvelopeResult(st, false, "当前积分不足 (" + st.score + "/" + milestoneScore + ")", null);
            }

            List<Reward> rewards = getRedEnvelopeMilestoneRewards(targetIdx);
            RewardService.getInstance().giveRewards(user, rewards);
            st.milestoneClaimedMask |= bit;
            saveRedEnvelope(st);

            LoggerService.info("[Batch4Activity] RedEnvelopeMilestoneReward uid={} score={}", user.getId(), milestoneScore);
            return buildRedEnvelopeResult(st, true, "领取红包里程碑奖励成功！", rewards);
        }
    }

    /**
     * Helper for payment hook / HTTP servlet testing: sends the currently selected red envelope,
     * increments its buyCount and awards alliScore (100) or worldScore (200) points.
     */
    public RedEnvelopeResult sendSelectedRedEnvelope(UserInfo user, long actId, boolean chargeMojo) {
        synchronized (lockFor(user.getId())) {
            RedEnvelopeState st = loadOrCreateRedEnvelope(user.getId(), actId);
            int envId = st.selectedEnvelopeId;
            boolean isWorld = (envId >= 201);
            int bought = st.buyCounts.containsKey(envId) ? st.buyCounts.get(envId).intValue() : 0;
            if (bought >= RED_ENVELOPE_TOTAL_BUY_LIMIT) {
                return buildRedEnvelopeResult(st, false, "当前红包已发完，请重新选择", null);
            }
            if (chargeMojo) {
                int cost = isWorld ? RED_ENVELOPE_WORLD_MOJO_COST : RED_ENVELOPE_ALLI_MOJO_COST;
                if (user.getMojoAndFreeMojo() < cost) {
                    return buildRedEnvelopeResult(st, false, "金币不足，发送该红包需要 " + cost, null);
                }
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), cost);
            }
            int addScore = isWorld ? RED_ENVELOPE_WORLD_SCORE : RED_ENVELOPE_ALLI_SCORE;
            st.buyCounts.put(envId, Integer.valueOf(bought + 1));
            st.score += addScore;
            saveRedEnvelope(st);

            LoggerService.info("[Batch4Activity] RedEnvelopeSend uid={} envId={} addScore={} totalScore={}",
                    user.getId(), envId, addScore, st.score);
            return buildRedEnvelopeResult(st, true, "发送红包成功！积分 +" + addScore, null);
        }
    }

    public List<ViewRedEnvelopePackage> toRedEnvelopePackageViews(List<RedEnvelopePackageView> pkgs) {
        List<ViewRedEnvelopePackage> out = new ArrayList<ViewRedEnvelopePackage>();
        if (pkgs != null) {
            for (RedEnvelopePackageView p : pkgs) {
                ViewRedEnvelopePackage v = new ViewRedEnvelopePackage();
                v.id = Integer.valueOf(p.id);
                v.gid = Integer.valueOf(p.gid);
                v.buyCount = Integer.valueOf(p.buyCount);
                v.totalCount = Integer.valueOf(p.totalCount);
                out.add(v);
            }
        }
        return out;
    }

    public List<ViewRedEnvelopeMilestone> toRedEnvelopeMilestoneViews(List<RedEnvelopeMilestoneView> ms) {
        List<ViewRedEnvelopeMilestone> out = new ArrayList<ViewRedEnvelopeMilestone>();
        if (ms != null) {
            for (RedEnvelopeMilestoneView m : ms) {
                ViewRedEnvelopeMilestone v = new ViewRedEnvelopeMilestone();
                v.points = Integer.valueOf(m.points);
                v.specialShow = Boolean.valueOf(m.specialShow);
                v.status = Integer.valueOf(m.status);
                v.rewards = new ArrayList<Reward>(m.rewards);
                out.add(v);
            }
        }
        return out;
    }

    public Map<String, Object> packRedEnvelope(RedEnvelopeResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("actId", r.actId);
        m.put("r_e_id", r.selectedEnvelopeId);
        m.put("c_s", r.currentScore);
        m.put("a_s", r.alliScore);
        m.put("w_s", r.worldScore);
        m.put("milestoneClaimedMask", r.milestoneClaimedMask);

        List<Map<String, Object>> pkgsOut = new ArrayList<Map<String, Object>>();
        for (RedEnvelopePackageView p : r.packages) {
            Map<String, Object> pm = new LinkedHashMap<String, Object>();
            pm.put("id", p.id);
            pm.put("gid", p.gid);
            pm.put("packageType", p.packageType);
            pm.put("b_c", p.buyCount);
            pm.put("t_c", p.totalCount);
            pkgsOut.add(pm);
        }
        m.put("p_l", pkgsOut);

        List<Map<String, Object>> msOut = new ArrayList<Map<String, Object>>();
        for (RedEnvelopeMilestoneView mv : r.milestones) {
            Map<String, Object> mm = new LinkedHashMap<String, Object>();
            mm.put("p", mv.points);
            mm.put("s_s", mv.specialShow);
            mm.put("s", mv.status);
            mm.put("r", packRewards(mv.rewards));
            msOut.add(mm);
        }
        m.put("m_l", msOut);
        m.put("r", packRewards(r.grantedRewards));
        return m;
    }

    // ==================== Unified Snapshot Helper (for HTTP Servlet) ====================

    public Map<String, Object> buildSnapshot(UserInfo user) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("collectionLimitRecruit", packLimitRecruit(limitRecruitInfo(user)));
        out.put("oneWeekSignIn", packOneWeekSignIn(queryOneWeekSignIn(user, 0L)));
        out.put("blindBoxParty", packBlindBoxParty(queryBlindBoxPartyInfo(user, 0L)));
        out.put("blindBoxRhythm", packRhythm(rhythmQueryInfo(user, 0L)));
        out.put("selectRedPackage", packRedEnvelope(queryRedEnvelope(user, 0L)));
        return out;
    }
}
