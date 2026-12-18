package com.camelgames.doomsdayserver.gameplay13885;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;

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
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.TowerDefenceEndlessWaveConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceMonsterConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewBingoAutoResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewBingoBoard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewBingoDetail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewBingoKingdomRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewBingoLineStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewBingoMatrixConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewBingoMatrixPoolConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewBingoPersonalRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewBingoRankRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewBingoRewardProb;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewCombinedBingo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewCombinedDoubleBp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewCombinedExchangeShop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewCombinedLattice;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewDoubleBpTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewDoubleBpTier;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewExchangeShopItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewLatticeItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionAwardReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionBp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionBpLevel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionDay;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionLotteryDayReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionLotteryDrawReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionLotteryLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionLotteryRewardShow;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionScoreReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionServer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionServerAwardPhaseOne;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionServerReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionServerScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionShowRatio;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewStormActionTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewTDArenaCommonTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewTDArenaGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewTDArenaStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayB.ViewTDArenaTowerSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessOrdnanceShopItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessOrdnanceUserItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInfTDWave;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 4 Batch 5 GameplayB Service.
 * Single source of truth shared by:
 *   - Official MessagePack RPC Handler: Batch5GameplayBHandler (48 actions)
 *   - HybridCLR / HTTP JSON Bridge Servlet: Gameplay13885Servlet
 *
 * Modules (4 standalone high-value 1.3.885 gameplay activities):
 *   1. 3083 HurrOp (飓风行动, 971100-971112)                   -> doomsday_game1.user_hurr_op
 *   2. 3084 HurrOpLottery (飓风行动抽奖, 971130-971133)          -> doomsday_game1.user_hurr_op_lottery
 *   3. 3107 NumberFormation (秘仪千机 4 合一, 970009-970026)     -> doomsday_game1.user_number_formation
 *   4. 3105 TDArena (塔防争霸, 830416-830431)                    -> doomsday_game1.user_td_arena
 *
 * Strict Engineering Rules:
 *   - Static init order: `instance` is declared BELOW all `static final` constants.
 *   - FastJSON safety: ZERO raw `MessageBase` or `Reward` objects in any `pack*` Map/List.
 *   - Every Reward item GID + 0-based data level is verified in conf/item.xml.
 */
public class Batch5GameplayBService {

    // ==================== Default Activity IDs ====================
    public static final long DEFAULT_HURR_OP_ACT_ID = 3083001L;
    public static final long DEFAULT_HURR_OP_LOTTERY_ACT_ID = 3084001L;
    public static final long DEFAULT_NUMBER_FORMATION_ACT_ID = 3107001L;
    public static final long DEFAULT_TD_ARENA_ACT_ID = 3105001L;

    // ==================== Verified conf/item.xml GIDs (0-based data levels) ====================
    public static final int ITEM_RESOURCE_BOX = 67240142;      // xml level 1..4 -> data level 0..3
    public static final int ITEM_SPEEDUP_5M = 67240022;        // xml level 1=5m(dl=0), 2=1h(dl=1)
    public static final int ITEM_RECRUIT_NORMAL = 67240178;    // xml level 1 -> dl=0
    public static final int ITEM_RECRUIT_HIGH = 67240179;      // xml level 1 -> dl=0
    public static final int ITEM_LUCKY_CHEST = 67240195;       // xml level 1 -> dl=0
    public static final int ITEM_GOLD_MAGIC_BOX = 67240220;    // xml level 1..3 -> dl=0..2
    public static final int ITEM_HERO_EXP = 67240177;          // xml level 1..3 -> dl=0..2
    public static final int ITEM_ORE_BOX = 67240191;           // xml level 1..7 -> dl=0..6
    public static final int ITEM_PERIPHERAL_BOX = 67240205;    // xml level 1..6 -> dl=0..5
    public static final int ITEM_TITAN_ALLOY = 67240368;       // xml level 1 -> dl=0
    public static final int ITEM_MAT_CHEST = 67436553;         // xml level 1 -> dl=0
    public static final int ITEM_BLUEPRINT_A = 67240211;       // xml level 1 -> dl=0
    public static final int ITEM_BLUEPRINT_S = 67240214;       // xml level 1 -> dl=0
    public static final int ITEM_LUCKY_COIN = 67240300;        // xml level 1 -> dl=0
    public static final int ITEM_BLINDBOX_COIN = 67502375;     // xml level 1 -> dl=0
    public static final int ITEM_COLLECTION_NORMAL = 67240466; // xml level 0 -> dl=0
    public static final int ITEM_COLLECTION_HIGH = 67240467;   // xml level 0 -> dl=0

    // Official 1.3.885 cost/token item GIDs (used dynamically when registered in item.xml)
    public static final int OFFICIAL_NF_GEAR = 67502382;
    public static final int OFFICIAL_NF_BADGE = 67502383;
    public static final int OFFICIAL_NF_BP_SCORE = 67502384;
    public static final int OFFICIAL_NF_UPGRADE_CARD = 67502385;
    public static final int OFFICIAL_TD_REVIVE_COIN = 67829804;
    public static final int OFFICIAL_TD_BOMB = 67829805;

    // ==================== 1. 3083 HurrOp Constants ====================
    public static final int HURR_OP_TOTAL_DAYS = 5;
    public static final long HURR_OP_SERVER_BASE_SCORE = 1500L;
    public static final long HURR_OP_SERVER_FULL_SCORE = 30000L;
    public static final long HURR_OP_AWARD_REQUIRE_SCORE = 500L;
    public static final int HURR_OP_BP_MAX_LEVEL = 15;
    public static final int HURR_OP_BP_MAX_GLO_LEVEL = 30;
    public static final long HURR_OP_BP_SCORE_PER_LEVEL = 2000L;
    public static final int HURR_OP_BP_UNLOCK_MOJO = 300;
    private static final long[] HURR_OP_SERVER_MILESTONES = new long[] { 1000L, 3000L, 6000L, 12000L, 20000L, 30000L };
    private static final int[] HURR_OP_DAY_MILESTONES = new int[] { 100, 300, 600, 1000, 1500 };

    // ==================== 2. 3084 HurrOpLottery Constants ====================
    public static final int HURR_LOTTERY_PITY_MAX = 50;
    public static final int HURR_LOTTERY_DAY_REQUIRE_SCORE = 10;
    public static final int HURR_LOTTERY_UNIT_MOJO_FALLBACK = 50;
    public static final int HURR_LOTTERY_MAX_LOGS = 50;
    private static final List<Integer> HURR_LOTTERY_SWITCH_DRAWS = Collections.unmodifiableList(Arrays.asList(1, 10));

    // ==================== 3. 3107 NumberFormation Constants ====================
    public static final int BINGO_BOARD_SIZE = 5;
    public static final int BINGO_CELL_COUNT = 25;
    public static final int BINGO_TOTAL_LINES = 10;
    public static final int BINGO_POOL_MAX_NUM = 50;
    public static final int BINGO_ROUND_OPEN_LINES = 3;
    public static final int BINGO_ULTIMATE_UNLOCK_LINES = 3;
    public static final int BINGO_AUTO_LIMIT = 5;
    public static final int BINGO_AUTO_REQUIRE_ROUNDS = 2;
    public static final int BINGO_AUTO_TIME = 3;
    public static final int BINGO_NORMAL_UPGRADE_PROB = 50; // 5%/line (permille)
    public static final int BINGO_MID_UPGRADE_PROB = 30;    // 3%/line (permille)
    public static final int BINGO_RANK_SCORE_LIMIT = 5;
    public static final int BINGO_DRAW_MOJO_FALLBACK = 40;
    public static final int BINGO_UPGRADE_CARD_MOJO_FALLBACK = 150;
    public static final int BINGO_DOUBLE_BP_UNLOCK_MOJO = 300;
    public static final int BINGO_MAX_RECORDS = 30;
    private static final int[] BINGO_LINE_STAGE_THRESHOLDS = new int[] { 3, 6, 10, 15, 25, 40, 60 };
    private static final int[] DOUBLE_BP_TIER_EXPS = new int[] { 100, 200, 350, 500, 700, 900, 1150, 1400, 1700, 2000 };
    public static final int DOUBLE_BP_EXTRA_STEP_EXP = 200;

    // ==================== 4. 3105 TDArena Constants ====================
    public static final int TD_ARENA_DAILY_CHALLENGES = 3;
    public static final int TD_ARENA_MAX_WAVES = 30;
    public static final int TD_ARENA_INIT_HP = 20;
    public static final int TD_ARENA_INIT_MONEY = 300;
    public static final int TD_ARENA_REVIVE_BONUS_MONEY = 2000;
    public static final int TD_ARENA_REVIVE_MOJO_FALLBACK = 100;
    public static final int TD_ARENA_RANK_SCORE_LIMIT = 100;
    public static final int TD_ARENA_BP_UNLOCK_MOJO = 300;
    public static final String TD_ARENA_CHALLENGE_COSTS = "1,0,2,50,2,100,2,200";
    private static final int[] TD_ARENA_CHALLENGE_COST_TYPES = new int[] { 1, 2, 2, 2 };
    private static final int[] TD_ARENA_CHALLENGE_COST_AMOUNTS = new int[] { 0, 50, 100, 200 };
    private static final int[] TD_ARENA_BP_POINTS = new int[] { 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000 };
    public static final int TD_ARENA_BP_EXTRA_STEP = 200;
    private static final int[] TD_ORDNANCE_GIDS = new int[] {
            270467074, 270467075, 270467076, 270467077, 270467078, 270467079, 270467080, 270467081
    };
    private static final int[] TD_ORDNANCE_BASE_PRICES = new int[] { 40, 60, 40, 80, 80, 100, 100, 120 };

    // CRITICAL STATIC INIT ORDER: `instance` declared BELOW all static final constants!
    public static final Batch5GameplayBService instance = new Batch5GameplayBService();

    private final Random random = new Random();

    // ==================== Shared Infrastructure ====================

    private JdbcTemplate jdbc() {
        JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        if (tpl == null) {
            throw new IllegalStateException("Spring bean 'jdbcTemplate' is not initialized");
        }
        return tpl;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> queryRows(String sql, Object... args) {
        return (List<Map<String, Object>>) (List<?>) jdbc().queryForList(sql, args);
    }

    private int execUpdate(String sql, Object... args) {
        return jdbc().update(sql, args);
    }

    private long queryLong(String sql, Object... args) {
        Object val = jdbc().queryForObject(sql, args, Long.class);
        return (val instanceof Number) ? ((Number) val).longValue() : 0L;
    }

    private int queryInt(String sql, Object... args) {
        Object val = jdbc().queryForObject(sql, args, Integer.class);
        return (val instanceof Number) ? ((Number) val).intValue() : 0;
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

    private static int serverId() {
        try {
            return ConstantConfig.server_id > 0 ? ConstantConfig.server_id : 1;
        } catch (Throwable ignored) {
            return 1;
        }
    }

    private static boolean isCurrencyGid(int gid) {
        return gid == GlobalType.mojo.id()
                || gid == GlobalType.freeMojo.id()
                || gid == GlobalType.food.id()
                || gid == GlobalType.oil.id()
                || gid == GlobalType.iron.id()
                || gid == GlobalType.rareEarth.id()
                || gid == GlobalType.endlessCoin.id();
    }

    private static boolean isItemRegistered(int itemGid) {
        if (itemGid <= 0) {
            return false;
        }
        try {
            return ConfigManager.getInstance() != null
                    && ConfigManager.getInstance().getItemConfMap() != null
                    && ConfigManager.getInstance().getItemConfMap().containsKey(itemGid);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isRewardValidForService(Reward r) {
        if (r == null || r.getId() <= 0 || r.getCount() <= 0) {
            return false;
        }
        if (isCurrencyGid(r.getId())) {
            return true;
        }
        try {
            if (ConfigManager.getInstance() == null || ConfigManager.getInstance().getItemConfMap() == null) {
                return true;
            }
            return ItemConfManager.getInstance().getItemLevelConf(r.getId(), r.getLevel()) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void safeGiveRewards(UserInfo user, List<Reward> rewards) {
        if (user == null || rewards == null || rewards.isEmpty()) {
            return;
        }
        List<Reward> valid = new ArrayList<Reward>();
        for (Reward r : rewards) {
            if (isRewardValidForService(r)) {
                valid.add(r);
            }
        }
        if (!valid.isEmpty() && RewardService.getInstance() != null) {
            RewardService.getInstance().giveRewards(user, Reward.getCombineRewards(valid));
        }
    }

    public int resolveLotteryCostItemGid() {
        return isItemRegistered(ITEM_LUCKY_COIN) ? ITEM_LUCKY_COIN : ITEM_BLINDBOX_COIN;
    }

    public int resolveNfGearItemGid() {
        return isItemRegistered(OFFICIAL_NF_GEAR) ? OFFICIAL_NF_GEAR : ITEM_LUCKY_COIN;
    }

    public int resolveNfBadgeItemGid() {
        return isItemRegistered(OFFICIAL_NF_BADGE) ? OFFICIAL_NF_BADGE : ITEM_BLINDBOX_COIN;
    }

    public int resolveNfBpScoreGid() {
        return isItemRegistered(OFFICIAL_NF_BP_SCORE) ? OFFICIAL_NF_BP_SCORE : ITEM_LUCKY_COIN;
    }

    public int resolveNfUpgradeCardGid() {
        return isItemRegistered(OFFICIAL_NF_UPGRADE_CARD) ? OFFICIAL_NF_UPGRADE_CARD : ITEM_COLLECTION_HIGH;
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
        } catch (Throwable ignored) {
            return 0;
        }
    }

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
        if (gid == GlobalType.mojo.id()) return "金币";
        if (gid == GlobalType.endlessCoin.id()) return "无尽币";
        if (gid == ITEM_RESOURCE_BOX) return "资源宝箱";
        if (gid == ITEM_SPEEDUP_5M) return "加速道具";
        if (gid == ITEM_RECRUIT_NORMAL) return "普通招募令";
        if (gid == ITEM_RECRUIT_HIGH) return "高级招募令";
        if (gid == ITEM_LUCKY_CHEST) return "幸运宝箱";
        if (gid == ITEM_GOLD_MAGIC_BOX) return "黄金魔盒";
        if (gid == ITEM_HERO_EXP) return "英雄经验";
        if (gid == ITEM_ORE_BOX) return "高能矿石箱";
        if (gid == ITEM_PERIPHERAL_BOX) return "外设元件箱";
        if (gid == ITEM_TITAN_ALLOY) return "泰坦装备合金";
        if (gid == ITEM_MAT_CHEST) return "材料宝箱";
        if (gid == ITEM_BLUEPRINT_A) return "图纸宝箱A";
        if (gid == ITEM_BLUEPRINT_S) return "图纸宝箱S";
        if (gid == ITEM_LUCKY_COIN) return "幸运币";
        if (gid == ITEM_BLINDBOX_COIN) return "活动代币";
        if (gid == ITEM_COLLECTION_NORMAL) return "藏品普通探索券";
        if (gid == ITEM_COLLECTION_HIGH) return "藏品高级探索券";
        if (gid == OFFICIAL_NF_GEAR) return "秘仪齿轮";
        if (gid == OFFICIAL_NF_BADGE) return "王庭徽记";
        if (gid == OFFICIAL_NF_BP_SCORE) return "秘仪战令积分";
        if (gid == OFFICIAL_NF_UPGRADE_CARD) return "升阶奇遇卡";
        return "道具#" + gid;
    }

    // ==================== FastJSON-Safe Plain Map Packers ====================

    private static boolean asBool(Object v) {
        if (v == null) {
            return false;
        }
        if (v instanceof Boolean) {
            return ((Boolean) v).booleanValue();
        }
        if (v instanceof Number) {
            return ((Number) v).intValue() != 0;
        }
        String s = String.valueOf(v).trim();
        return "1".equals(s) || "true".equalsIgnoreCase(s);
    }

    public static Map<String, Object> packReward(Reward r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("id", r.getId());
        m.put("level", r.getLevel());
        m.put("count", r.getCount());
        m.put("name", instance.rewardDisplayName(r.getId()));
        return m;
    }

    public static List<Map<String, Object>> packRewards(List<Reward> rewards) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        if (rewards != null) {
            for (Reward r : rewards) {
                if (r != null) {
                    list.add(packReward(r));
                }
            }
        }
        return list;
    }

    private static Map<String, Object> packRankRow(RankRow row) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (row == null) {
            return m;
        }
        m.put("uid", row.uid);
        m.put("name", row.name);
        m.put("serverId", row.serverId);
        m.put("rank", row.rank);
        m.put("score", row.score);
        m.put("thumbCount", row.thumbCount);
        return m;
    }

    private static List<Map<String, Object>> packRankRows(List<RankRow> rows) {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        if (rows != null) {
            for (RankRow r : rows) {
                if (r != null) {
                    out.add(packRankRow(r));
                }
            }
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
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static Map<Integer, Long> parseIntLongMapJson(String json) {
        Map<Integer, Long> out = new LinkedHashMap<Integer, Long>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONObject obj = JSON.parseObject(json);
            if (obj != null) {
                for (String key : obj.keySet()) {
                    try {
                        out.put(Integer.parseInt(key), obj.getLongValue(key));
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static List<Integer> parseIntListJson(String json) {
        List<Integer> out = new ArrayList<Integer>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    out.add(arr.getIntValue(i));
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static String toIntMapJson(Map<Integer, ?> map) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        if (map != null) {
            for (Map.Entry<Integer, ?> e : map.entrySet()) {
                out.put(String.valueOf(e.getKey()), e.getValue());
            }
        }
        return JSON.toJSONString(out);
    }

    private String lookupUserName(long uid, String fallback) {
        if (fallback != null && !fallback.isEmpty()) {
            return fallback;
        }
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT name FROM doomsday_game1.user_info WHERE id=? LIMIT 1", uid);
            if (rows != null && !rows.isEmpty() && rows.get(0).get("name") != null) {
                String n = String.valueOf(rows.get(0).get("name"));
                if (!n.isEmpty()) {
                    return n;
                }
            }
        } catch (Throwable ignored) {
        }
        return "Commander#" + uid;
    }

    public static class RankRow {
        public long uid;
        public String name;
        public int serverId;
        public int rank;
        public long score;
        public int thumbCount;
    }

    // =========================================================================
    // 1. 3083 HurrOp (飓风行动, 971100 - 971112)
    // =========================================================================

    public static class HurrOpState {
        public long userId;
        public long actId;
        public int currentDay = 1;
        public int buildPhase = 1;
        public long userScore = 0L;
        public Map<Integer, Long> dayScores = new LinkedHashMap<Integer, Long>();
        public int serverRewardMask = 0;
        public Map<Integer, Integer> dayRewardMasks = new LinkedHashMap<Integer, Integer>();
        public boolean bpBought = false;
        public long bpFreeMask = 0L;
        public long bpPaidMask = 0L;
        public int bpExtraClaimed = 0;
        public boolean awardClaimed = false;
        public List<Integer> thumbRanks = new ArrayList<Integer>();
        public int thumbReceived = 0;
        public int shareCount = 0;
    }

    public static class HurrOpResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId = DEFAULT_HURR_OP_ACT_ID;
        public int currentDay = 1;
        public int buildPhase = 1;
        public long countDownTimestamp;
        public long serverScore;
        public long serverFullScore = HURR_OP_SERVER_FULL_SCORE;
        public int serverPhase = 1;
        public long userScore;
        public boolean bpBought;
        public int bpLevel;
        public int bpExtraAvailable;
        public boolean awardClaimed;
        public int shareCount;
        public List<Integer> tabRedIndices = new ArrayList<Integer>();
        public List<Integer> thumbRanks = new ArrayList<Integer>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<RankRow> ranks = new ArrayList<RankRow>();
        public RankRow selfRank;
        public List<RankRow> top3 = new ArrayList<RankRow>();
        public HurrOpState state;
    }

    private long resolveHurrOpActId(long actId) {
        return actId > 0L ? actId : DEFAULT_HURR_OP_ACT_ID;
    }

    private HurrOpState loadOrCreateHurrOpState(long userId, long actId) {
        long aid = resolveHurrOpActId(actId);
        List<Map<String, Object>> rows = queryRows(
                "SELECT current_day, build_phase, user_score, day_scores_json, server_reward_mask, "
                        + "day_reward_json, bp_bought, bp_free_mask, bp_paid_mask, bp_extra_claimed, "
                        + "award_claimed, thumb_ranks_json, thumb_received, share_count "
                        + "FROM doomsday_game1.user_hurr_op WHERE user_id=? AND act_id=?",
                userId, aid);
        HurrOpState s = new HurrOpState();
        s.userId = userId;
        s.actId = aid;
        if (rows == null || rows.isEmpty()) {
            s.currentDay = 1;
            s.buildPhase = 1;
            s.userScore = 0L;
            saveHurrOpState(s);
            return s;
        }
        Map<String, Object> r = rows.get(0);
        s.currentDay = Math.max(1, Math.min(HURR_OP_TOTAL_DAYS, ((Number) r.get("current_day")).intValue()));
        s.buildPhase = ((Number) r.get("build_phase")).intValue();
        s.userScore = ((Number) r.get("user_score")).longValue();
        s.dayScores = parseIntLongMapJson((String) r.get("day_scores_json"));
        s.serverRewardMask = ((Number) r.get("server_reward_mask")).intValue();
        s.dayRewardMasks = parseIntIntMapJson((String) r.get("day_reward_json"));
        s.bpBought = asBool(r.get("bp_bought"));
        s.bpFreeMask = ((Number) r.get("bp_free_mask")).longValue();
        s.bpPaidMask = ((Number) r.get("bp_paid_mask")).longValue();
        s.bpExtraClaimed = ((Number) r.get("bp_extra_claimed")).intValue();
        s.awardClaimed = asBool(r.get("award_claimed"));
        s.thumbRanks = parseIntListJson((String) r.get("thumb_ranks_json"));
        s.thumbReceived = ((Number) r.get("thumb_received")).intValue();
        s.shareCount = ((Number) r.get("share_count")).intValue();
        return s;
    }

    private void saveHurrOpState(HurrOpState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_hurr_op "
                        + "(user_id, act_id, current_day, build_phase, user_score, day_scores_json, "
                        + "server_reward_mask, day_reward_json, bp_bought, bp_free_mask, bp_paid_mask, "
                        + "bp_extra_claimed, award_claimed, thumb_ranks_json, thumb_received, share_count) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "current_day=VALUES(current_day), build_phase=VALUES(build_phase), "
                        + "user_score=VALUES(user_score), day_scores_json=VALUES(day_scores_json), "
                        + "server_reward_mask=VALUES(server_reward_mask), day_reward_json=VALUES(day_reward_json), "
                        + "bp_bought=VALUES(bp_bought), bp_free_mask=VALUES(bp_free_mask), "
                        + "bp_paid_mask=VALUES(bp_paid_mask), bp_extra_claimed=VALUES(bp_extra_claimed), "
                        + "award_claimed=VALUES(award_claimed), thumb_ranks_json=VALUES(thumb_ranks_json), "
                        + "thumb_received=VALUES(thumb_received), share_count=VALUES(share_count)",
                s.userId, s.actId, s.currentDay, s.buildPhase, s.userScore, toIntMapJson(s.dayScores),
                s.serverRewardMask, toIntMapJson(s.dayRewardMasks), s.bpBought ? 1 : 0, s.bpFreeMask, s.bpPaidMask,
                s.bpExtraClaimed, s.awardClaimed ? 1 : 0, JSON.toJSONString(s.thumbRanks), s.thumbReceived,
                s.shareCount);
    }

    private long computeHurrOpServerScore(long actId) {
        try {
            long sum = queryLong(
                    "SELECT COALESCE(SUM(user_score), 0) FROM doomsday_game1.user_hurr_op WHERE act_id=?",
                    actId);
            return HURR_OP_SERVER_BASE_SCORE + sum;
        } catch (Throwable ignored) {
            return HURR_OP_SERVER_BASE_SCORE;
        }
    }

    private int computeHurrOpServerPhase(long serverScore) {
        if (serverScore >= 20000L) return 3;
        if (serverScore >= 6000L) return 2;
        return 1;
    }

    private int computeHurrOpBpLevel(long serverScore) {
        int lv = (int) (serverScore / HURR_OP_BP_SCORE_PER_LEVEL);
        return Math.min(HURR_OP_BP_MAX_GLO_LEVEL, Math.max(0, lv));
    }

    private List<Reward> hurrOpServerMilestoneRewards(int phaseIdx) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(ITEM_RESOURCE_BOX, 0, phaseIdx * 2));
        list.add(new Reward(ITEM_SPEEDUP_5M, 0, phaseIdx * 3));
        if (phaseIdx >= 4) {
            list.add(new Reward(ITEM_RECRUIT_HIGH, 0, phaseIdx - 2));
        } else {
            list.add(new Reward(ITEM_RECRUIT_NORMAL, 0, phaseIdx));
        }
        return list;
    }

    private List<Reward> hurrOpDayMilestoneRewards(int day, int milestoneIdx) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(ITEM_RESOURCE_BOX, 0, milestoneIdx + 1));
        list.add(new Reward(ITEM_HERO_EXP, 0, (milestoneIdx + 1) * 2));
        if (milestoneIdx >= 3) {
            list.add(new Reward(ITEM_LUCKY_COIN, 0, milestoneIdx));
        } else {
            list.add(new Reward(ITEM_SPEEDUP_5M, 0, (milestoneIdx + 1) * 2));
        }
        return list;
    }

    private List<Reward> hurrOpBpFreeRewards(int level) {
        List<Reward> list = new ArrayList<Reward>();
        if (level % 5 == 0) {
            list.add(new Reward(ITEM_RECRUIT_HIGH, 0, 1));
        } else if (level % 2 == 0) {
            list.add(new Reward(ITEM_LUCKY_COIN, 0, 2));
        } else {
            list.add(new Reward(ITEM_RESOURCE_BOX, 0, 2));
        }
        return list;
    }

    private List<Reward> hurrOpBpPaidRewards(int level) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(ITEM_ORE_BOX, 0, 2));
        if (level % 3 == 0) {
            list.add(new Reward(ITEM_GOLD_MAGIC_BOX, 0, 1));
        } else {
            list.add(new Reward(ITEM_SPEEDUP_5M, 1, 1));
        }
        return list;
    }

    private List<Reward> hurrOpBpExtraChestRewards(int chests) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(ITEM_LUCKY_CHEST, 0, Math.max(1, chests)));
        list.add(new Reward(ITEM_SPEEDUP_5M, 0, Math.max(1, chests) * 2));
        return list;
    }

    public List<Reward> hurrOpSettlementRewards() {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(ITEM_GOLD_MAGIC_BOX, 0, 3));
        list.add(new Reward(ITEM_RECRUIT_HIGH, 0, 5));
        list.add(new Reward(ITEM_TITAN_ALLOY, 0, 3));
        return list;
    }

    private List<Integer> computeHurrOpTabReds(HurrOpState s, long serverScore) {
        List<Integer> reds = new ArrayList<Integer>();
        // Tab 1: server contribution milestones
        if (s.userScore > 0L) {
            for (int i = 0; i < HURR_OP_SERVER_MILESTONES.length; i++) {
                if (serverScore >= HURR_OP_SERVER_MILESTONES[i] && ((s.serverRewardMask & (1 << i)) == 0)) {
                    reds.add(1);
                    break;
                }
            }
        }
        // Tab 2: daily user score milestones
        long dayScore = s.dayScores.containsKey(s.currentDay) ? s.dayScores.get(s.currentDay).longValue() : 0L;
        int dMask = s.dayRewardMasks.containsKey(s.currentDay) ? s.dayRewardMasks.get(s.currentDay).intValue() : 0;
        for (int i = 0; i < HURR_OP_DAY_MILESTONES.length; i++) {
            if (dayScore >= HURR_OP_DAY_MILESTONES[i] && ((dMask & (1 << i)) == 0)) {
                reds.add(2);
                break;
            }
        }
        // Tab 3: BP rewards
        int bpLv = computeHurrOpBpLevel(serverScore);
        if (s.userScore > 0L) {
            boolean hasBp = false;
            int capped = Math.min(bpLv, HURR_OP_BP_MAX_LEVEL);
            for (int lv = 1; lv <= capped; lv++) {
                long bit = 1L << (lv - 1);
                if ((s.bpFreeMask & bit) == 0L || (s.bpBought && (s.bpPaidMask & bit) == 0L)) {
                    hasBp = true;
                    break;
                }
            }
            if (!hasBp && bpLv > HURR_OP_BP_MAX_LEVEL && (bpLv - HURR_OP_BP_MAX_LEVEL) > s.bpExtraClaimed) {
                hasBp = true;
            }
            if (hasBp) {
                reds.add(3);
            }
        }
        // Tab 4: settlement reward
        if (s.buildPhase == 2 && !s.awardClaimed && s.userScore >= HURR_OP_AWARD_REQUIRE_SCORE) {
            reds.add(4);
        }
        return reds;
    }

    private HurrOpResult buildHurrOpResult(HurrOpState s) {
        long serverScore = computeHurrOpServerScore(s.actId);
        int bpLv = computeHurrOpBpLevel(serverScore);
        HurrOpResult res = new HurrOpResult();
        res.ok = true;
        res.actId = s.actId;
        res.currentDay = s.currentDay;
        res.buildPhase = s.buildPhase;
        res.countDownTimestamp = nowSec() + 5L * 86400L;
        res.serverScore = serverScore;
        res.serverFullScore = HURR_OP_SERVER_FULL_SCORE;
        res.serverPhase = computeHurrOpServerPhase(serverScore);
        res.userScore = s.userScore;
        res.bpBought = s.bpBought;
        res.bpLevel = bpLv;
        res.bpExtraAvailable = Math.max(0, Math.max(0, bpLv - HURR_OP_BP_MAX_LEVEL) - s.bpExtraClaimed);
        res.awardClaimed = s.awardClaimed;
        res.shareCount = s.shareCount;
        res.tabRedIndices = computeHurrOpTabReds(s, serverScore);
        res.thumbRanks = new ArrayList<Integer>(s.thumbRanks);
        res.state = s;
        return res;
    }

    public ViewStormActionServer toStormActionServerView(HurrOpResult res) {
        ViewStormActionServer v = new ViewStormActionServer();
        v.currentScore = Long.valueOf(res.serverScore);
        v.fullScore = Long.valueOf(res.serverFullScore);
        v.userScore = Long.valueOf(res.userScore);
        v.phase = Integer.valueOf(res.serverPhase);
        int mask = (res.state != null) ? res.state.serverRewardMask : 0;
        for (int i = 0; i < HURR_OP_SERVER_MILESTONES.length; i++) {
            ViewStormActionServerReward sr = new ViewStormActionServerReward();
            sr.phase = Integer.valueOf(i + 1);
            sr.requireScore = Long.valueOf(HURR_OP_SERVER_MILESTONES[i]);
            sr.rewards = hurrOpServerMilestoneRewards(i + 1);
            boolean claimed = (mask & (1 << i)) != 0;
            if (claimed) {
                sr.rewardStatus = Integer.valueOf(3);
            } else if (res.serverScore >= HURR_OP_SERVER_MILESTONES[i]) {
                sr.rewardStatus = Integer.valueOf(2);
            } else {
                sr.rewardStatus = Integer.valueOf(1);
            }
            v.serverRewards.add(sr);
        }
        return v;
    }

    public List<ViewStormActionDay> toStormActionDayViews(HurrOpResult res, int myRank) {
        List<ViewStormActionDay> days = new ArrayList<ViewStormActionDay>();
        long now = nowSec();
        HurrOpState s = res.state;
        for (int d = 1; d <= HURR_OP_TOTAL_DAYS; d++) {
            ViewStormActionDay vd = new ViewStormActionDay();
            vd.day = Integer.valueOf(d);
            vd.countDownTimestamp = Long.valueOf(now + (long) (HURR_OP_TOTAL_DAYS - d + 1) * 86400L);
            long dScore = (s != null && s.dayScores.containsKey(d)) ? s.dayScores.get(d).longValue() : 0L;
            vd.currentScore = Long.valueOf(dScore);
            vd.dayExpireStatus = Integer.valueOf(d < res.currentDay ? 2 : (d == res.currentDay ? 1 : 0));
            vd.rank = Integer.valueOf(d == res.currentDay ? myRank : 0);
            int dMask = (s != null && s.dayRewardMasks.containsKey(d)) ? s.dayRewardMasks.get(d).intValue() : 0;
            for (int i = 0; i < HURR_OP_DAY_MILESTONES.length; i++) {
                ViewStormActionScoreReward sr = new ViewStormActionScoreReward();
                sr.score = Integer.valueOf(HURR_OP_DAY_MILESTONES[i]);
                sr.rewards = hurrOpDayMilestoneRewards(d, i);
                boolean claimed = (dMask & (1 << i)) != 0;
                if (claimed) {
                    sr.rewardStatus = Integer.valueOf(3);
                } else if (dScore >= HURR_OP_DAY_MILESTONES[i]) {
                    sr.rewardStatus = Integer.valueOf(2);
                } else {
                    sr.rewardStatus = Integer.valueOf(1);
                }
                vd.scoreRewards.add(sr);
            }
            // Daily point-source tasks
            ViewStormActionTask t1 = new ViewStormActionTask();
            t1.taskId = Integer.valueOf(d * 100 + 1);
            t1.points = Integer.valueOf(50);
            t1.jumpId = Integer.valueOf(0);
            t1.taskDesc = "参与飓风行动抽奖或日常建设获取动员值";
            vd.tasks.add(t1);
            ViewStormActionTask t2 = new ViewStormActionTask();
            t2.taskId = Integer.valueOf(d * 100 + 2);
            t2.points = Integer.valueOf(100);
            t2.jumpId = Integer.valueOf(0);
            t2.taskDesc = "击败世界地图丧尸或采集资源获取动员值";
            vd.tasks.add(t2);
            ViewStormActionTask t3 = new ViewStormActionTask();
            t3.taskId = Integer.valueOf(d * 100 + 3);
            t3.points = Integer.valueOf(200);
            t3.jumpId = Integer.valueOf(0);
            t3.taskDesc = "加速建筑升级或训练部队获取动员值";
            vd.tasks.add(t3);
            days.add(vd);
        }
        return days;
    }

    public ViewStormActionBp toStormActionBpView(HurrOpResult res) {
        ViewStormActionBp v = new ViewStormActionBp();
        HurrOpState s = res.state;
        int lv = res.bpLevel;
        v.buyBp = Boolean.valueOf(res.bpBought);
        v.currentLevel = Integer.valueOf(lv);
        v.maxLevel = Integer.valueOf(HURR_OP_BP_MAX_LEVEL);
        v.maxGloLevel = Integer.valueOf(HURR_OP_BP_MAX_GLO_LEVEL);
        v.currentScore = Long.valueOf(res.serverScore % HURR_OP_BP_SCORE_PER_LEVEL);
        v.fullScore = Long.valueOf(HURR_OP_BP_SCORE_PER_LEVEL);
        v.bpReward = Boolean.valueOf(res.userScore > 0L);
        v.extraRewardCount = Integer.valueOf(res.bpExtraAvailable);
        v.refundBp = Boolean.FALSE;
        v.showIcon = Arrays.asList(new Reward(ITEM_GOLD_MAGIC_BOX, 0, 5), new Reward(ITEM_RECRUIT_HIGH, 0, 10));
        v.showExtraRewards = hurrOpBpExtraChestRewards(1);
        long freeMask = (s != null) ? s.bpFreeMask : 0L;
        long paidMask = (s != null) ? s.bpPaidMask : 0L;
        for (int i = 1; i <= HURR_OP_BP_MAX_LEVEL; i++) {
            ViewStormActionBpLevel bl = new ViewStormActionBpLevel();
            bl.level = Integer.valueOf(i);
            bl.freeRewards = hurrOpBpFreeRewards(i);
            bl.paidRewards = hurrOpBpPaidRewards(i);
            long bit = 1L << (i - 1);
            boolean unlocked = lv >= i;
            bl.freeRewardStatus = Integer.valueOf((freeMask & bit) != 0L ? 3 : (unlocked ? 2 : 1));
            bl.paidRewardStatus = Integer.valueOf((paidMask & bit) != 0L ? 3 : ((unlocked && res.bpBought) ? 2 : 1));
            v.levels.add(bl);
        }
        return v;
    }

    public List<ViewStormActionServerScore> buildHurrOpServerScores(long serverScore) {
        List<ViewStormActionServerScore> list = new ArrayList<ViewStormActionServerScore>();
        int mySid = serverId();
        ViewStormActionServerScore s1 = new ViewStormActionServerScore();
        s1.serverId = Integer.valueOf(mySid);
        s1.rank = Integer.valueOf(1);
        s1.serverScore = Long.valueOf(serverScore);
        list.add(s1);
        ViewStormActionServerScore s2 = new ViewStormActionServerScore();
        s2.serverId = Integer.valueOf(mySid + 1);
        s2.rank = Integer.valueOf(2);
        s2.serverScore = Long.valueOf(Math.max(1000L, serverScore * 3 / 4));
        list.add(s2);
        return list;
    }

    public ViewStormActionServerAwardPhaseOne toStormActionAwardPhaseOneView(HurrOpResult res) {
        ViewStormActionServerAwardPhaseOne v = new ViewStormActionServerAwardPhaseOne();
        v.currentScore = Long.valueOf(res.userScore);
        v.requireScore = Long.valueOf(HURR_OP_AWARD_REQUIRE_SCORE);
        v.countDownTimeStamp = Long.valueOf(res.countDownTimestamp);
        v.serverScores = buildHurrOpServerScores(res.serverScore);
        // Pioneer (type=1) and Normal (type=2) tiers
        int[] tiers = new int[] { 500, 1500, 3000 };
        for (int t = 1; t <= 2; t++) {
            for (int i = 0; i < tiers.length; i++) {
                ViewStormActionAwardReward ar = new ViewStormActionAwardReward();
                ar.type = Integer.valueOf(t);
                ar.score = Integer.valueOf(tiers[i]);
                ar.rewards = Arrays.asList(
                        new Reward(ITEM_GOLD_MAGIC_BOX, 0, (3 - t) * (i + 1)),
                        new Reward(ITEM_RECRUIT_HIGH, 0, (3 - t) * (i + 2)));
                v.awardRewards.add(ar);
            }
        }
        return v;
    }

    public List<ViewStormActionRankReward> buildHurrOpRankRewards(boolean total) {
        List<ViewStormActionRankReward> list = new ArrayList<ViewStormActionRankReward>();
        int[][] brackets = new int[][] { { 1, 1 }, { 2, 3 }, { 4, 10 }, { 11, 50 }, { 51, 200 } };
        int mult = total ? 2 : 1;
        for (int i = 0; i < brackets.length; i++) {
            ViewStormActionRankReward rr = new ViewStormActionRankReward();
            rr.beginRank = Integer.valueOf(brackets[i][0]);
            rr.endRank = Integer.valueOf(brackets[i][1]);
            int scale = Math.max(1, (5 - i) * mult);
            rr.rewards = Arrays.asList(
                    new Reward(ITEM_GOLD_MAGIC_BOX, 0, scale),
                    new Reward(ITEM_RECRUIT_HIGH, 0, scale * 2),
                    new Reward(ITEM_SPEEDUP_5M, 1, scale));
            list.add(rr);
        }
        return list;
    }

    public List<RankRow> loadHurrOpTop3(long actId) {
        List<RankRow> top3 = new ArrayList<RankRow>();
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT user_id, user_score, thumb_received FROM doomsday_game1.user_hurr_op "
                            + "WHERE act_id=? AND user_score > 0 ORDER BY user_score DESC, updated_at ASC LIMIT 3",
                    actId);
            int rank = 1;
            for (Map<String, Object> r : rows) {
                RankRow rr = new RankRow();
                rr.uid = ((Number) r.get("user_id")).longValue();
                rr.name = lookupUserName(rr.uid, null);
                rr.serverId = serverId();
                rr.rank = rank++;
                rr.score = ((Number) r.get("user_score")).longValue();
                rr.thumbCount = ((Number) r.get("thumb_received")).intValue();
                top3.add(rr);
            }
        } catch (Throwable ignored) {
        }
        return top3;
    }

    public HurrOpResult queryHurrOpInfo(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            HurrOpResult res = buildHurrOpResult(s);
            res.top3 = loadHurrOpTop3(s.actId);
            return res;
        }
    }

    public HurrOpResult queryHurrOpTasks(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            HurrOpResult res = buildHurrOpResult(s);
            HurrOpResult rankRes = queryHurrOpDayRank(user, s.actId, s.currentDay);
            res.selfRank = rankRes.selfRank;
            return res;
        }
    }

    public HurrOpResult queryHurrOpBp(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            return buildHurrOpResult(s);
        }
    }

    public HurrOpResult queryHurrOpAward(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            HurrOpResult res = buildHurrOpResult(s);
            res.top3 = loadHurrOpTop3(s.actId);
            return res;
        }
    }

    public HurrOpResult claimHurrOpInfoReward(UserInfo user, long actId, int phase) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            HurrOpResult res = buildHurrOpResult(s);
            if (phase < 1 || phase > HURR_OP_SERVER_MILESTONES.length) {
                res.ok = false;
                res.message = "无效的阶段编号: " + phase;
                return res;
            }
            if (s.userScore <= 0L) {
                res.ok = false;
                res.message = "需要活动期间个人获得动员值>0才可领取世界建设奖励";
                return res;
            }
            int idx = phase - 1;
            if (res.serverScore < HURR_OP_SERVER_MILESTONES[idx]) {
                res.ok = false;
                res.message = "世界总动员值尚未达到该阶段要求";
                return res;
            }
            if ((s.serverRewardMask & (1 << idx)) != 0) {
                res.ok = false;
                res.message = "该阶段奖励已领取";
                return res;
            }
            s.serverRewardMask |= (1 << idx);
            saveHurrOpState(s);
            List<Reward> rewards = hurrOpServerMilestoneRewards(phase);
            safeGiveRewards(user, rewards);
            res = buildHurrOpResult(s);
            res.grantedRewards = rewards;
            res.message = "领取飓风行动世界阶段 " + phase + " 奖励成功";
            return res;
        }
    }

    public HurrOpResult claimHurrOpUserReward(UserInfo user, long actId, int day, int score) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            HurrOpResult res = buildHurrOpResult(s);
            if (day < 1 || day > HURR_OP_TOTAL_DAYS) {
                res.ok = false;
                res.message = "无效的活动天数: " + day;
                return res;
            }
            int idx = -1;
            for (int i = 0; i < HURR_OP_DAY_MILESTONES.length; i++) {
                if (HURR_OP_DAY_MILESTONES[i] == score) {
                    idx = i;
                    break;
                }
            }
            if (idx < 0) {
                res.ok = false;
                res.message = "无效的动员值档位: " + score;
                return res;
            }
            long dayScore = s.dayScores.containsKey(day) ? s.dayScores.get(day).longValue() : 0L;
            if (dayScore < score) {
                res.ok = false;
                res.message = "本日动员值不足，需要 " + score;
                return res;
            }
            int dMask = s.dayRewardMasks.containsKey(day) ? s.dayRewardMasks.get(day).intValue() : 0;
            if ((dMask & (1 << idx)) != 0) {
                res.ok = false;
                res.message = "该档位奖励已领取";
                return res;
            }
            s.dayRewardMasks.put(day, dMask | (1 << idx));
            saveHurrOpState(s);
            List<Reward> rewards = hurrOpDayMilestoneRewards(day, idx);
            safeGiveRewards(user, rewards);
            res = buildHurrOpResult(s);
            res.grantedRewards = rewards;
            res.message = "领取第 " + day + " 天动员值 " + score + " 奖励成功";
            return res;
        }
    }

    public HurrOpResult claimHurrOpBpReward(UserInfo user, long actId, int type) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            HurrOpResult res = buildHurrOpResult(s);
            if (s.userScore <= 0L) {
                res.ok = false;
                res.message = "需要个人获得动员值>0才可领取战令奖励";
                return res;
            }
            List<Reward> granted = new ArrayList<Reward>();
            if (type == 2) {
                int avail = res.bpExtraAvailable;
                if (avail <= 0) {
                    res.ok = false;
                    res.message = "暂无可领取的满级额外宝箱";
                    return res;
                }
                s.bpExtraClaimed += avail;
                granted.addAll(hurrOpBpExtraChestRewards(avail));
            } else {
                int capped = Math.min(res.bpLevel, HURR_OP_BP_MAX_LEVEL);
                for (int lv = 1; lv <= capped; lv++) {
                    long bit = 1L << (lv - 1);
                    if ((s.bpFreeMask & bit) == 0L) {
                        s.bpFreeMask |= bit;
                        granted.addAll(hurrOpBpFreeRewards(lv));
                    }
                    if (s.bpBought && (s.bpPaidMask & bit) == 0L) {
                        s.bpPaidMask |= bit;
                        granted.addAll(hurrOpBpPaidRewards(lv));
                    }
                }
                if (granted.isEmpty()) {
                    res.ok = false;
                    res.message = "当前没有可领取的动员战令奖励";
                    return res;
                }
            }
            saveHurrOpState(s);
            List<Reward> combined = Reward.getCombineRewards(granted);
            safeGiveRewards(user, combined);
            res = buildHurrOpResult(s);
            res.grantedRewards = combined;
            res.message = "领取飓风行动战令奖励成功";
            return res;
        }
    }

    public HurrOpResult claimHurrOpAwardReward(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            HurrOpResult res = buildHurrOpResult(s);
            if (s.awardClaimed) {
                res.ok = false;
                res.message = "授勋仪式世界奖励已领取";
                return res;
            }
            if (s.userScore < HURR_OP_AWARD_REQUIRE_SCORE) {
                res.ok = false;
                res.message = "个人动员值不足 " + HURR_OP_AWARD_REQUIRE_SCORE + "，无法领取授勋奖励";
                return res;
            }
            s.awardClaimed = true;
            saveHurrOpState(s);
            List<Reward> rewards = hurrOpSettlementRewards();
            safeGiveRewards(user, rewards);
            res = buildHurrOpResult(s);
            res.top3 = loadHurrOpTop3(s.actId);
            res.grantedRewards = rewards;
            res.message = "领取授勋仪式世界奖励成功";
            return res;
        }
    }

    public HurrOpResult queryHurrOpDayRank(UserInfo user, long actId, int day) {
        long aid = resolveHurrOpActId(actId);
        HurrOpState s = loadOrCreateHurrOpState(user.getId(), aid);
        HurrOpResult res = buildHurrOpResult(s);
        List<RankRow> list = new ArrayList<RankRow>();
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT user_id, user_score, day_scores_json, thumb_received FROM doomsday_game1.user_hurr_op "
                            + "WHERE act_id=? ORDER BY user_score DESC LIMIT 200",
                    aid);
            for (Map<String, Object> r : rows) {
                long uid = ((Number) r.get("user_id")).longValue();
                long sc;
                if (day >= 1 && day <= HURR_OP_TOTAL_DAYS) {
                    Map<Integer, Long> ds = parseIntLongMapJson((String) r.get("day_scores_json"));
                    sc = ds.containsKey(day) ? ds.get(day).longValue() : 0L;
                } else {
                    sc = ((Number) r.get("user_score")).longValue();
                }
                if (sc <= 0L) {
                    continue;
                }
                RankRow rr = new RankRow();
                rr.uid = uid;
                rr.name = lookupUserName(uid, null);
                rr.serverId = serverId();
                rr.score = sc;
                rr.thumbCount = ((Number) r.get("thumb_received")).intValue();
                list.add(rr);
            }
        } catch (Throwable ignored) {
        }
        Collections.sort(list, (a, b) -> Long.compare(b.score, a.score));
        RankRow self = null;
        for (int i = 0; i < list.size(); i++) {
            list.get(i).rank = i + 1;
            if (list.get(i).uid == user.getId()) {
                self = list.get(i);
            }
        }
        if (list.size() > 100) {
            list = new ArrayList<RankRow>(list.subList(0, 100));
        }
        if (self == null) {
            self = new RankRow();
            self.uid = user.getId();
            self.name = user.getName();
            self.serverId = serverId();
            self.rank = 0;
            self.score = (day >= 1 && day <= HURR_OP_TOTAL_DAYS)
                    ? (s.dayScores.containsKey(day) ? s.dayScores.get(day).longValue() : 0L)
                    : s.userScore;
        }
        res.ranks = list;
        res.selfRank = self;
        return res;
    }

    public HurrOpResult queryHurrOpDonateRank(UserInfo user, long actId) {
        return queryHurrOpDayRank(user, actId, 0);
    }

    public HurrOpResult shareHurrOp(UserInfo user, long actId, boolean world) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            s.shareCount += 1;
            if (s.shareCount == 1) {
                s.userScore += 50L;
                long prev = s.dayScores.containsKey(s.currentDay) ? s.dayScores.get(s.currentDay).longValue() : 0L;
                s.dayScores.put(s.currentDay, prev + 50L);
            }
            saveHurrOpState(s);
            HurrOpResult res = buildHurrOpResult(s);
            res.message = world ? "已分享至世界频道" : "已分享至联盟频道";
            return res;
        }
    }

    public HurrOpResult thumbHurrOp(UserInfo user, long actId, int rank) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            HurrOpResult res = buildHurrOpResult(s);
            if (rank < 1 || rank > 3) {
                res.ok = false;
                res.message = "无效的点赞名次: " + rank;
                return res;
            }
            if (s.thumbRanks.contains(Integer.valueOf(rank))) {
                res.ok = false;
                res.message = "已经为第 " + rank + " 名点赞过";
                return res;
            }
            s.thumbRanks.add(Integer.valueOf(rank));
            saveHurrOpState(s);
            List<RankRow> top3 = loadHurrOpTop3(s.actId);
            if (rank <= top3.size()) {
                long targetUid = top3.get(rank - 1).uid;
                try {
                    execUpdate(
                            "UPDATE doomsday_game1.user_hurr_op SET thumb_received = thumb_received + 1 "
                                    + "WHERE user_id=? AND act_id=?",
                            targetUid, s.actId);
                    top3.get(rank - 1).thumbCount += 1;
                } catch (Throwable ignored) {
                }
            }
            List<Reward> rewards = Arrays.asList(new Reward(ITEM_SPEEDUP_5M, 0, 2), new Reward(ITEM_RESOURCE_BOX, 0, 1));
            safeGiveRewards(user, rewards);
            res = buildHurrOpResult(s);
            res.top3 = top3;
            res.grantedRewards = rewards;
            res.message = "点赞成功";
            return res;
        }
    }

    public HurrOpResult addHurrOpScore(UserInfo user, long actId, long delta, int day) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            long add = Math.max(1L, Math.min(100000L, delta));
            int targetDay = (day >= 1 && day <= HURR_OP_TOTAL_DAYS) ? day : s.currentDay;
            s.userScore += add;
            long prev = s.dayScores.containsKey(targetDay) ? s.dayScores.get(targetDay).longValue() : 0L;
            s.dayScores.put(targetDay, prev + add);
            saveHurrOpState(s);
            HurrOpResult res = buildHurrOpResult(s);
            res.message = "增加动员值 +" + add;
            return res;
        }
    }

    public HurrOpResult unlockHurrOpBp(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            HurrOpState s = loadOrCreateHurrOpState(user.getId(), actId);
            HurrOpResult res = buildHurrOpResult(s);
            if (s.bpBought) {
                res.ok = false;
                res.message = "飓风行动高级战令已解锁";
                return res;
            }
            String err = payItemOrMojo(user, 0, 1, HURR_OP_BP_UNLOCK_MOJO, "解锁飓风行动战令");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            s.bpBought = true;
            saveHurrOpState(s);
            res = buildHurrOpResult(s);
            res.message = "成功解锁飓风行动高级战令";
            return res;
        }
    }

    public Map<String, Object> packHurrOp(HurrOpResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("currentDay", r.currentDay);
        m.put("buildPhase", r.buildPhase);
        m.put("countDownTimestamp", r.countDownTimestamp);
        m.put("serverScore", r.serverScore);
        m.put("serverFullScore", r.serverFullScore);
        m.put("serverPhase", r.serverPhase);
        m.put("userScore", r.userScore);
        m.put("bpBought", r.bpBought);
        m.put("bpLevel", r.bpLevel);
        m.put("bpExtraAvailable", r.bpExtraAvailable);
        m.put("awardClaimed", r.awardClaimed);
        m.put("shareCount", r.shareCount);
        m.put("tabRedIndices", new ArrayList<Integer>(r.tabRedIndices));
        m.put("thumbRanks", new ArrayList<Integer>(r.thumbRanks));
        m.put("grantedRewards", packRewards(r.grantedRewards));
        m.put("ranks", packRankRows(r.ranks));
        if (r.selfRank != null) {
            m.put("selfRank", packRankRow(r.selfRank));
        }
        m.put("top3", packRankRows(r.top3));
        return m;
    }

    // =========================================================================
    // 2. 3084 HurrOpLottery (飓风行动抽奖, 971130 - 971133)
    // =========================================================================

    public static class LotteryLogRow {
        public int gid;
        public int level;
        public int count;
        public int type; // 1=grand prize, 0=normal
    }

    public static class HurrOpLotteryState {
        public long userId;
        public long actId;
        public int totalDraws = 0;
        public int pityCount = 0;
        public boolean needGuide = true;
        public String dayDate = "";
        public int dayScore = 0;
        public boolean dayRewardClaimed = false;
        public List<LotteryLogRow> logs = new ArrayList<LotteryLogRow>();
    }

    public static class HurrOpLotteryResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId = DEFAULT_HURR_OP_LOTTERY_ACT_ID;
        public int costItemGid;
        public int costItemCountPerAttack = 1;
        public int totalDraws;
        public int pityCount;
        public int willRewardCount;
        public boolean needGuide;
        public int dayScore;
        public int dayRequireScore = HURR_LOTTERY_DAY_REQUIRE_SCORE;
        public int dayRewardStatus; // 1=locked, 2=claimable, 3=claimed
        public List<Reward> dayRewards = new ArrayList<Reward>();
        public List<Reward> normalDrawRewards = new ArrayList<Reward>();
        public List<Reward> specialDrawRewards = new ArrayList<Reward>();
        public List<LotteryLogRow> logs = new ArrayList<LotteryLogRow>();
    }

    private long resolveHurrLotteryActId(long actId) {
        return actId > 0L ? actId : DEFAULT_HURR_OP_LOTTERY_ACT_ID;
    }

    private List<LotteryLogRow> parseLotteryLogsJson(String json) {
        List<LotteryLogRow> list = new ArrayList<LotteryLogRow>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (o == null) continue;
                    LotteryLogRow row = new LotteryLogRow();
                    row.gid = o.getIntValue("gid");
                    row.level = o.getIntValue("lvl");
                    row.count = o.getIntValue("cnt");
                    row.type = o.getIntValue("t");
                    if (row.gid > 0 && row.count > 0) {
                        list.add(row);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private String toLotteryLogsJson(List<LotteryLogRow> logs) {
        List<Map<String, Object>> arr = new ArrayList<Map<String, Object>>();
        if (logs != null) {
            for (LotteryLogRow row : logs) {
                Map<String, Object> m = new LinkedHashMap<String, Object>();
                m.put("gid", row.gid);
                m.put("lvl", row.level);
                m.put("cnt", row.count);
                m.put("t", row.type);
                arr.add(m);
            }
        }
        return JSON.toJSONString(arr);
    }

    private HurrOpLotteryState loadOrCreateHurrLotteryState(long userId, long actId) {
        long aid = resolveHurrLotteryActId(actId);
        String today = todayUtc();
        List<Map<String, Object>> rows = queryRows(
                "SELECT total_draws, pity_count, need_guide, day_date, day_score, day_reward_claimed, reward_logs_json "
                        + "FROM doomsday_game1.user_hurr_op_lottery WHERE user_id=? AND act_id=?",
                userId, aid);
        HurrOpLotteryState s = new HurrOpLotteryState();
        s.userId = userId;
        s.actId = aid;
        if (rows == null || rows.isEmpty()) {
            s.dayDate = today;
            s.needGuide = true;
            saveHurrLotteryState(s);
            return s;
        }
        Map<String, Object> r = rows.get(0);
        s.totalDraws = ((Number) r.get("total_draws")).intValue();
        s.pityCount = ((Number) r.get("pity_count")).intValue();
        s.needGuide = asBool(r.get("need_guide"));
        s.dayDate = r.get("day_date") != null ? String.valueOf(r.get("day_date")) : "";
        s.dayScore = ((Number) r.get("day_score")).intValue();
        s.dayRewardClaimed = asBool(r.get("day_reward_claimed"));
        s.logs = parseLotteryLogsJson((String) r.get("reward_logs_json"));
        if (!today.equals(s.dayDate)) {
            s.dayDate = today;
            s.dayScore = 0;
            s.dayRewardClaimed = false;
            saveHurrLotteryState(s);
        }
        return s;
    }

    private void saveHurrLotteryState(HurrOpLotteryState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_hurr_op_lottery "
                        + "(user_id, act_id, total_draws, pity_count, need_guide, day_date, day_score, "
                        + "day_reward_claimed, reward_logs_json) "
                        + "VALUES (?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "total_draws=VALUES(total_draws), pity_count=VALUES(pity_count), "
                        + "need_guide=VALUES(need_guide), day_date=VALUES(day_date), "
                        + "day_score=VALUES(day_score), day_reward_claimed=VALUES(day_reward_claimed), "
                        + "reward_logs_json=VALUES(reward_logs_json)",
                s.userId, s.actId, s.totalDraws, s.pityCount, s.needGuide ? 1 : 0, s.dayDate, s.dayScore,
                s.dayRewardClaimed ? 1 : 0, toLotteryLogsJson(s.logs));
    }

    private List<Reward> hurrLotteryDayRewards() {
        return Arrays.asList(
                new Reward(ITEM_RECRUIT_HIGH, 0, 2),
                new Reward(ITEM_GOLD_MAGIC_BOX, 0, 1));
    }

    private HurrOpLotteryResult buildHurrLotteryResult(HurrOpLotteryState s) {
        HurrOpLotteryResult res = new HurrOpLotteryResult();
        res.ok = true;
        res.actId = s.actId;
        res.costItemGid = resolveLotteryCostItemGid();
        res.costItemCountPerAttack = 1;
        res.totalDraws = s.totalDraws;
        res.pityCount = s.pityCount;
        res.willRewardCount = Math.max(1, HURR_LOTTERY_PITY_MAX - s.pityCount);
        res.needGuide = s.needGuide;
        res.dayScore = s.dayScore;
        res.dayRequireScore = HURR_LOTTERY_DAY_REQUIRE_SCORE;
        res.dayRewardStatus = s.dayRewardClaimed ? 3 : (s.dayScore >= HURR_LOTTERY_DAY_REQUIRE_SCORE ? 2 : 1);
        res.dayRewards = hurrLotteryDayRewards();
        res.logs = new ArrayList<LotteryLogRow>(s.logs);
        return res;
    }

    public List<ViewStormActionLotteryRewardShow> buildHurrLotteryRewardShows() {
        List<ViewStormActionLotteryRewardShow> list = new ArrayList<ViewStormActionLotteryRewardShow>();
        ViewStormActionLotteryRewardShow s1 = new ViewStormActionLotteryRewardShow();
        s1.id = Integer.valueOf(1);
        s1.type = Integer.valueOf(1);
        s1.showRewards = Collections.singletonList(new Reward(ITEM_GOLD_MAGIC_BOX, 0, 10));
        list.add(s1);

        ViewStormActionLotteryRewardShow s2 = new ViewStormActionLotteryRewardShow();
        s2.id = Integer.valueOf(2);
        s2.type = Integer.valueOf(1);
        s2.showRewards = Arrays.asList(
                new Reward(ITEM_TITAN_ALLOY, 0, 5),
                new Reward(ITEM_COLLECTION_HIGH, 0, 3),
                new Reward(ITEM_BLUEPRINT_S, 0, 2));
        list.add(s2);

        ViewStormActionLotteryRewardShow s3 = new ViewStormActionLotteryRewardShow();
        s3.id = Integer.valueOf(3);
        s3.type = Integer.valueOf(0);
        s3.showRewards = Arrays.asList(
                new Reward(ITEM_RECRUIT_HIGH, 0, 2),
                new Reward(ITEM_ORE_BOX, 0, 3),
                new Reward(ITEM_PERIPHERAL_BOX, 0, 3));
        list.add(s3);

        ViewStormActionLotteryRewardShow s4 = new ViewStormActionLotteryRewardShow();
        s4.id = Integer.valueOf(4);
        s4.type = Integer.valueOf(0);
        s4.showRewards = Arrays.asList(
                new Reward(ITEM_RESOURCE_BOX, 0, 3),
                new Reward(ITEM_SPEEDUP_5M, 0, 5),
                new Reward(ITEM_HERO_EXP, 0, 4));
        list.add(s4);
        return list;
    }

    public List<ViewStormActionShowRatio> buildHurrLotteryShowRatios() {
        List<ViewStormActionShowRatio> ratios = new ArrayList<ViewStormActionShowRatio>();
        Reward[] pool = new Reward[] {
                new Reward(ITEM_GOLD_MAGIC_BOX, 0, 10),
                new Reward(ITEM_TITAN_ALLOY, 0, 5),
                new Reward(ITEM_RECRUIT_HIGH, 0, 2),
                new Reward(ITEM_ORE_BOX, 0, 3),
                new Reward(ITEM_RESOURCE_BOX, 0, 3),
                new Reward(ITEM_SPEEDUP_5M, 0, 5),
                new Reward(ITEM_HERO_EXP, 0, 4)
        };
        double[] probs = new double[] { 0.02d, 0.06d, 0.12d, 0.15d, 0.22d, 0.23d, 0.20d };
        for (int i = 0; i < pool.length; i++) {
            ViewStormActionShowRatio sr = new ViewStormActionShowRatio();
            sr.reward = pool[i];
            sr.ratio = Double.valueOf(probs[i]);
            ratios.add(sr);
        }
        return ratios;
    }

    public List<Integer> getHurrLotterySwitchDraws() {
        return new ArrayList<Integer>(HURR_LOTTERY_SWITCH_DRAWS);
    }

    public ViewStormActionLotteryDayReward toHurrLotteryDayRewardView(HurrOpLotteryResult r) {
        ViewStormActionLotteryDayReward v = new ViewStormActionLotteryDayReward();
        v.rewards = new ArrayList<Reward>(r.dayRewards);
        v.requireScore = Integer.valueOf(r.dayRequireScore);
        v.rewardStatus = Integer.valueOf(r.dayRewardStatus);
        v.userScore = Integer.valueOf(r.dayScore);
        return v;
    }

    public ViewStormActionLotteryDrawReward toHurrLotteryDrawRewardView(HurrOpLotteryResult r) {
        ViewStormActionLotteryDrawReward v = new ViewStormActionLotteryDrawReward();
        v.normalShowRewards = new ArrayList<Reward>(r.normalDrawRewards);
        v.specialRewards = new ArrayList<Reward>(r.specialDrawRewards);
        return v;
    }

    public List<ViewStormActionLotteryLog> toHurrLotteryLogViews(List<LotteryLogRow> rows) {
        List<ViewStormActionLotteryLog> out = new ArrayList<ViewStormActionLotteryLog>();
        if (rows != null) {
            for (LotteryLogRow row : rows) {
                ViewStormActionLotteryLog l = new ViewStormActionLotteryLog();
                l.reward = new Reward(row.gid, row.level, row.count);
                l.type = Integer.valueOf(row.type);
                out.add(l);
            }
        }
        return out;
    }

    public HurrOpLotteryResult queryHurrOpLotteryInfo(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            HurrOpLotteryState s = loadOrCreateHurrLotteryState(user.getId(), actId);
            return buildHurrLotteryResult(s);
        }
    }

    public HurrOpLotteryResult drawHurrOpLottery(UserInfo user, long actId, int drawType, int drawCount) {
        synchronized (lockFor(user.getId())) {
            HurrOpLotteryState s = loadOrCreateHurrLotteryState(user.getId(), actId);
            HurrOpLotteryResult res = buildHurrLotteryResult(s);
            List<Reward> normal = new ArrayList<Reward>();
            List<Reward> special = new ArrayList<Reward>();
            if (drawType == 0) {
                // Free tutorial draw
                s.needGuide = false;
                Reward r = new Reward(ITEM_RECRUIT_HIGH, 0, 2);
                normal.add(r);
                appendLotteryLog(s, r, 0);
                s.totalDraws += 1;
                s.dayScore += 1;
            } else {
                int count = Math.max(1, Math.min(50, drawCount));
                int costGid = resolveLotteryCostItemGid();
                String err = payItemOrMojo(user, costGid, count, count * HURR_LOTTERY_UNIT_MOJO_FALLBACK, "飓风行动抽奖");
                if (err != null) {
                    res.ok = false;
                    res.message = err;
                    return res;
                }
                for (int i = 0; i < count; i++) {
                    s.totalDraws += 1;
                    s.pityCount += 1;
                    s.dayScore += 1;
                    boolean hitGrand = (s.pityCount >= HURR_LOTTERY_PITY_MAX) || (random.nextInt(100) < 2);
                    if (hitGrand) {
                        s.pityCount = 0;
                        Reward grand = new Reward(ITEM_GOLD_MAGIC_BOX, 0, 5);
                        special.add(grand);
                        appendLotteryLog(s, grand, 1);
                    } else {
                        int roll = random.nextInt(98);
                        Reward r;
                        if (roll < 8) {
                            r = new Reward(ITEM_TITAN_ALLOY, 0, 2);
                        } else if (roll < 22) {
                            r = new Reward(ITEM_RECRUIT_HIGH, 0, 1);
                        } else if (roll < 40) {
                            r = new Reward(ITEM_ORE_BOX, 0, 2);
                        } else if (roll < 64) {
                            r = new Reward(ITEM_RESOURCE_BOX, 0, 2);
                        } else if (roll < 84) {
                            r = new Reward(ITEM_SPEEDUP_5M, 0, 3);
                        } else {
                            r = new Reward(ITEM_HERO_EXP, 0, 3);
                        }
                        normal.add(r);
                        appendLotteryLog(s, r, 0);
                    }
                }
                s.needGuide = false;
            }
            saveHurrLotteryState(s);
            List<Reward> all = new ArrayList<Reward>();
            all.addAll(normal);
            all.addAll(special);
            safeGiveRewards(user, all);
            res = buildHurrLotteryResult(s);
            res.normalDrawRewards = Reward.getCombineRewards(normal);
            res.specialDrawRewards = Reward.getCombineRewards(special);
            res.message = "飓风行动开火抽奖完成";
            return res;
        }
    }

    private void appendLotteryLog(HurrOpLotteryState s, Reward r, int type) {
        LotteryLogRow row = new LotteryLogRow();
        row.gid = r.getId();
        row.level = r.getLevel();
        row.count = r.getCount();
        row.type = type;
        s.logs.add(0, row);
        while (s.logs.size() > HURR_LOTTERY_MAX_LOGS) {
            s.logs.remove(s.logs.size() - 1);
        }
    }

    public HurrOpLotteryResult queryHurrOpLotteryLogs(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            HurrOpLotteryState s = loadOrCreateHurrLotteryState(user.getId(), actId);
            return buildHurrLotteryResult(s);
        }
    }

    public HurrOpLotteryResult takeHurrOpLotteryDayReward(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            HurrOpLotteryState s = loadOrCreateHurrLotteryState(user.getId(), actId);
            HurrOpLotteryResult res = buildHurrLotteryResult(s);
            if (s.dayRewardClaimed) {
                res.ok = false;
                res.message = "今日保底奖励已领取";
                return res;
            }
            if (s.dayScore < HURR_LOTTERY_DAY_REQUIRE_SCORE) {
                res.ok = false;
                res.message = "今日开火积分不足 " + HURR_LOTTERY_DAY_REQUIRE_SCORE;
                return res;
            }
            s.dayRewardClaimed = true;
            saveHurrLotteryState(s);
            List<Reward> rewards = hurrLotteryDayRewards();
            safeGiveRewards(user, rewards);
            res = buildHurrLotteryResult(s);
            res.normalDrawRewards = rewards;
            res.message = "领取每日保底奖励成功";
            return res;
        }
    }

    public Map<String, Object> packHurrOpLottery(HurrOpLotteryResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("costItemGid", r.costItemGid);
        m.put("costItemCountPerAttack", r.costItemCountPerAttack);
        m.put("totalDraws", r.totalDraws);
        m.put("pityCount", r.pityCount);
        m.put("willRewardCount", r.willRewardCount);
        m.put("needGuide", r.needGuide);
        m.put("dayScore", r.dayScore);
        m.put("dayRequireScore", r.dayRequireScore);
        m.put("dayRewardStatus", r.dayRewardStatus);
        m.put("dayRewards", packRewards(r.dayRewards));
        m.put("normalDrawRewards", packRewards(r.normalDrawRewards));
        m.put("specialDrawRewards", packRewards(r.specialDrawRewards));
        List<Map<String, Object>> logsList = new ArrayList<Map<String, Object>>();
        for (LotteryLogRow row : r.logs) {
            Map<String, Object> lm = new LinkedHashMap<String, Object>();
            lm.put("id", row.gid);
            lm.put("level", row.level);
            lm.put("count", row.count);
            lm.put("type", row.type);
            lm.put("name", rewardDisplayName(row.gid));
            logsList.add(lm);
        }
        m.put("logs", logsList);
        return m;
    }

    // =========================================================================
    // 3. 3107 NumberFormation 4-in-1 (970009-970019, 970021, 970023, 970025-970026)
    // =========================================================================

    public static class BingoRecordRow {
        public long id;
        public long userId;
        public String userName;
        public int matrixLevel;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class BingoAutoBucket {
        public int matrixLevel;
        public int count;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class NumberFormationState {
        public long userId;
        public long actId;
        public int roundCount = 1;
        public int matrixLevel = 1;
        public List<Integer> board = new ArrayList<Integer>();
        public List<Integer> drawnNumbers = new ArrayList<Integer>();
        public List<Integer> litNumbers = new ArrayList<Integer>();
        public int totalLines = 0;
        public int score = 0;
        public int ultimateStatus = 0;
        public int stageRewardMask = 0;
        public boolean tutorialClaimed = false;
        public boolean upgradeCardActive = false;
        public boolean bpBought = false;
        public long bpFreeMask = 0L;
        public long bpPaidMask = 0L;
        public Map<Integer, Integer> bpTaskClaims = new LinkedHashMap<Integer, Integer>();
        public int bpExtraClaimed = 0;
        public Map<Integer, Integer> shopLimits = new LinkedHashMap<Integer, Integer>();
        public int latticeTaskMask = 0;
        public int latticeBoxMask = 0;
        public List<BingoRecordRow> records = new ArrayList<BingoRecordRow>();
    }

    public static class NumberFormationResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId = DEFAULT_NUMBER_FORMATION_ACT_ID;
        public long closeTime;
        public NumberFormationState state;
        public List<Integer> drawnThisCall = new ArrayList<Integer>();
        public boolean rolledToNewRound = false;
        public List<Integer> maybeNumbers = new ArrayList<Integer>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public int autoItemUsed = 0;
        public List<BingoAutoBucket> autoResults = new ArrayList<BingoAutoBucket>();
        public List<RankRow> ranks = new ArrayList<RankRow>();
        public RankRow selfRank;
        public List<BingoRecordRow> kingdomRecords = new ArrayList<BingoRecordRow>();
        public List<BingoRecordRow> personalRecords = new ArrayList<BingoRecordRow>();
    }

    private long resolveNfActId(long actId) {
        return actId > 0L ? actId : DEFAULT_NUMBER_FORMATION_ACT_ID;
    }

    private List<Integer> generateRandomBingoBoard() {
        List<Integer> pool = new ArrayList<Integer>(BINGO_POOL_MAX_NUM);
        for (int i = 1; i <= BINGO_POOL_MAX_NUM; i++) {
            pool.add(Integer.valueOf(i));
        }
        Collections.shuffle(pool, random);
        return new ArrayList<Integer>(pool.subList(0, BINGO_CELL_COUNT));
    }

    private List<BingoRecordRow> parseBingoRecordsJson(String json, long defaultUid) {
        List<BingoRecordRow> out = new ArrayList<BingoRecordRow>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (o == null) continue;
                    BingoRecordRow rr = new BingoRecordRow();
                    rr.id = o.getLongValue("id");
                    rr.userId = o.containsKey("uid") ? o.getLongValue("uid") : defaultUid;
                    rr.userName = o.getString("name");
                    rr.matrixLevel = Math.max(1, Math.min(3, o.getIntValue("ml")));
                    JSONArray rws = o.getJSONArray("lr");
                    if (rws != null) {
                        for (int j = 0; j < rws.size(); j++) {
                            JSONObject ro = rws.getJSONObject(j);
                            if (ro != null && ro.getIntValue("id") > 0 && ro.getIntValue("c") > 0) {
                                rr.rewards.add(new Reward(ro.getIntValue("id"), ro.getIntValue("l"), ro.getIntValue("c")));
                            }
                        }
                    }
                    out.add(rr);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private String toBingoRecordsJson(List<BingoRecordRow> rows) {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        if (rows != null) {
            for (BingoRecordRow rr : rows) {
                Map<String, Object> m = new LinkedHashMap<String, Object>();
                m.put("id", rr.id);
                m.put("uid", rr.userId);
                m.put("name", rr.userName != null ? rr.userName : "");
                m.put("ml", rr.matrixLevel);
                List<Map<String, Object>> rws = new ArrayList<Map<String, Object>>();
                for (Reward r : rr.rewards) {
                    Map<String, Object> rm = new LinkedHashMap<String, Object>();
                    rm.put("id", r.getId());
                    rm.put("l", r.getLevel());
                    rm.put("c", r.getCount());
                    rws.add(rm);
                }
                m.put("lr", rws);
                out.add(m);
            }
        }
        return JSON.toJSONString(out);
    }

    private NumberFormationState loadOrCreateNfState(long userId, long actId) {
        long aid = resolveNfActId(actId);
        List<Map<String, Object>> rows = queryRows(
                "SELECT round_count, matrix_level, board_json, drawn_numbers_json, lit_numbers_json, "
                        + "total_lines, score, ultimate_status, stage_reward_mask, tutorial_claimed, "
                        + "upgrade_card_active, bp_bought, bp_free_mask, bp_paid_mask, bp_task_json, "
                        + "bp_extra_claimed, shop_limits_json, lattice_task_mask, lattice_box_mask, records_json "
                        + "FROM doomsday_game1.user_number_formation WHERE user_id=? AND act_id=?",
                userId, aid);
        NumberFormationState s = new NumberFormationState();
        s.userId = userId;
        s.actId = aid;
        if (rows == null || rows.isEmpty()) {
            s.roundCount = 1;
            s.matrixLevel = 1;
            s.board = generateRandomBingoBoard();
            saveNfState(s);
            return s;
        }
        Map<String, Object> r = rows.get(0);
        s.roundCount = Math.max(1, ((Number) r.get("round_count")).intValue());
        s.matrixLevel = Math.max(1, Math.min(3, ((Number) r.get("matrix_level")).intValue()));
        s.board = parseIntListJson((String) r.get("board_json"));
        if (s.board.size() != BINGO_CELL_COUNT) {
            s.board = generateRandomBingoBoard();
        }
        s.drawnNumbers = parseIntListJson((String) r.get("drawn_numbers_json"));
        s.litNumbers = parseIntListJson((String) r.get("lit_numbers_json"));
        s.totalLines = ((Number) r.get("total_lines")).intValue();
        s.score = ((Number) r.get("score")).intValue();
        s.ultimateStatus = ((Number) r.get("ultimate_status")).intValue();
        s.stageRewardMask = ((Number) r.get("stage_reward_mask")).intValue();
        s.tutorialClaimed = asBool(r.get("tutorial_claimed"));
        s.upgradeCardActive = asBool(r.get("upgrade_card_active"));
        s.bpBought = asBool(r.get("bp_bought"));
        s.bpFreeMask = ((Number) r.get("bp_free_mask")).longValue();
        s.bpPaidMask = ((Number) r.get("bp_paid_mask")).longValue();
        s.bpTaskClaims = parseIntIntMapJson((String) r.get("bp_task_json"));
        s.bpExtraClaimed = ((Number) r.get("bp_extra_claimed")).intValue();
        s.shopLimits = parseIntIntMapJson((String) r.get("shop_limits_json"));
        s.latticeTaskMask = ((Number) r.get("lattice_task_mask")).intValue();
        s.latticeBoxMask = ((Number) r.get("lattice_box_mask")).intValue();
        s.records = parseBingoRecordsJson((String) r.get("records_json"), userId);
        return s;
    }

    private void saveNfState(NumberFormationState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_number_formation "
                        + "(user_id, act_id, round_count, matrix_level, board_json, drawn_numbers_json, "
                        + "lit_numbers_json, total_lines, score, ultimate_status, stage_reward_mask, "
                        + "tutorial_claimed, upgrade_card_active, bp_bought, bp_free_mask, bp_paid_mask, "
                        + "bp_task_json, bp_extra_claimed, shop_limits_json, lattice_task_mask, "
                        + "lattice_box_mask, records_json) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "round_count=VALUES(round_count), matrix_level=VALUES(matrix_level), "
                        + "board_json=VALUES(board_json), drawn_numbers_json=VALUES(drawn_numbers_json), "
                        + "lit_numbers_json=VALUES(lit_numbers_json), total_lines=VALUES(total_lines), "
                        + "score=VALUES(score), ultimate_status=VALUES(ultimate_status), "
                        + "stage_reward_mask=VALUES(stage_reward_mask), tutorial_claimed=VALUES(tutorial_claimed), "
                        + "upgrade_card_active=VALUES(upgrade_card_active), bp_bought=VALUES(bp_bought), "
                        + "bp_free_mask=VALUES(bp_free_mask), bp_paid_mask=VALUES(bp_paid_mask), "
                        + "bp_task_json=VALUES(bp_task_json), bp_extra_claimed=VALUES(bp_extra_claimed), "
                        + "shop_limits_json=VALUES(shop_limits_json), lattice_task_mask=VALUES(lattice_task_mask), "
                        + "lattice_box_mask=VALUES(lattice_box_mask), records_json=VALUES(records_json)",
                s.userId, s.actId, s.roundCount, s.matrixLevel, JSON.toJSONString(s.board),
                JSON.toJSONString(s.drawnNumbers), JSON.toJSONString(s.litNumbers), s.totalLines, s.score,
                s.ultimateStatus, s.stageRewardMask, s.tutorialClaimed ? 1 : 0, s.upgradeCardActive ? 1 : 0,
                s.bpBought ? 1 : 0, s.bpFreeMask, s.bpPaidMask, toIntMapJson(s.bpTaskClaims), s.bpExtraClaimed,
                toIntMapJson(s.shopLimits), s.latticeTaskMask, s.latticeBoxMask, toBingoRecordsJson(s.records));
    }

    private boolean[] computeBingoLines(List<Integer> board, List<Integer> litNumbers) {
        boolean[] lines = new boolean[BINGO_TOTAL_LINES];
        Set<Integer> lit = new HashSet<Integer>(litNumbers);
        for (int r = 0; r < BINGO_BOARD_SIZE; r++) {
            boolean done = true;
            for (int c = 0; c < BINGO_BOARD_SIZE; c++) {
                if (!lit.contains(board.get(r * BINGO_BOARD_SIZE + c))) {
                    done = false;
                    break;
                }
            }
            lines[r] = done;
        }
        for (int c = 0; c < BINGO_BOARD_SIZE; c++) {
            boolean done = true;
            for (int r = 0; r < BINGO_BOARD_SIZE; r++) {
                if (!lit.contains(board.get(r * BINGO_BOARD_SIZE + c))) {
                    done = false;
                    break;
                }
            }
            lines[BINGO_BOARD_SIZE + c] = done;
        }
        return lines;
    }

    private int countTrue(boolean[] arr) {
        int c = 0;
        for (boolean b : arr) {
            if (b) c++;
        }
        return c;
    }

    private List<Integer> computeMaybeNumbers(NumberFormationState s) {
        Set<Integer> drawn = new HashSet<Integer>(s.drawnNumbers);
        List<Integer> remain = new ArrayList<Integer>();
        for (int n = 1; n <= BINGO_POOL_MAX_NUM; n++) {
            if (!drawn.contains(Integer.valueOf(n))) {
                remain.add(Integer.valueOf(n));
            }
        }
        return remain;
    }

    private List<Reward> bingoLineRewardsForLevel(int matrixLevel) {
        int mult = Math.max(1, matrixLevel);
        int badgeGid = resolveNfBadgeItemGid();
        List<Reward> list = new ArrayList<Reward>(BINGO_TOTAL_LINES);
        list.add(new Reward(badgeGid, 0, 5 * mult));
        list.add(new Reward(ITEM_RESOURCE_BOX, 0, 2 * mult));
        list.add(new Reward(ITEM_SPEEDUP_5M, 0, 4 * mult));
        list.add(new Reward(ITEM_HERO_EXP, 0, 3 * mult));
        list.add(new Reward(ITEM_RECRUIT_NORMAL, 0, mult));
        list.add(new Reward(badgeGid, 0, 6 * mult));
        list.add(new Reward(ITEM_ORE_BOX, 0, mult));
        list.add(new Reward(ITEM_PERIPHERAL_BOX, 0, mult));
        list.add(new Reward(ITEM_LUCKY_CHEST, 0, mult));
        list.add(new Reward(ITEM_RECRUIT_HIGH, 0, mult));
        return list;
    }

    private List<Reward> bingoUltimateRewardsForLevel(int matrixLevel) {
        int mult = Math.max(1, matrixLevel);
        int badgeGid = resolveNfBadgeItemGid();
        return Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, 0, mult),
                new Reward(badgeGid, 0, 20 * mult),
                new Reward(ITEM_TITAN_ALLOY, 0, mult));
    }

    private List<Reward> bingoStageRewards(int idx) {
        int scale = idx + 1;
        return Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, 0, scale),
                new Reward(ITEM_RECRUIT_HIGH, 0, scale),
                new Reward(resolveNfBadgeItemGid(), 0, scale * 10));
    }

    private int rollNextMatrixLevel(NumberFormationState s, int completedLines) {
        if (s.matrixLevel >= 3) {
            return 1;
        }
        if (s.upgradeCardActive) {
            return s.matrixLevel + 1;
        }
        int perLine = (s.matrixLevel == 1) ? BINGO_NORMAL_UPGRADE_PROB : BINGO_MID_UPGRADE_PROB;
        int prob = Math.min(1000, perLine * completedLines);
        return (random.nextInt(1000) < prob) ? (s.matrixLevel + 1) : 1;
    }

    private void recordBingoRound(NumberFormationState s, UserInfo user, List<Reward> roundRewards) {
        BingoRecordRow rr = new BingoRecordRow();
        rr.id = System.currentTimeMillis();
        rr.userId = s.userId;
        rr.userName = (user != null && user.getName() != null) ? user.getName() : ("Commander#" + s.userId);
        rr.matrixLevel = s.matrixLevel;
        rr.rewards = Reward.getCombineRewards(roundRewards);
        s.records.add(0, rr);
        while (s.records.size() > BINGO_MAX_RECORDS) {
            s.records.remove(s.records.size() - 1);
        }
    }

    private void advanceToNextRound(NumberFormationState s, UserInfo user, int completedLines, List<Reward> grantedOut) {
        List<Reward> roundLogRewards = new ArrayList<Reward>();
        if (s.ultimateStatus == 1) {
            List<Reward> ult = bingoUltimateRewardsForLevel(s.matrixLevel);
            grantedOut.addAll(ult);
            roundLogRewards.addAll(ult);
            s.ultimateStatus = 2;
        } else {
            roundLogRewards.add(new Reward(resolveNfBadgeItemGid(), 0, Math.max(1, completedLines) * 5));
        }
        recordBingoRound(s, user, roundLogRewards);
        s.matrixLevel = rollNextMatrixLevel(s, completedLines);
        s.roundCount += 1;
        s.board = generateRandomBingoBoard();
        s.drawnNumbers = new ArrayList<Integer>();
        s.litNumbers = new ArrayList<Integer>();
        s.ultimateStatus = 0;
        s.upgradeCardActive = false;
    }

    public ViewBingoBoard toBingoBoardView(NumberFormationState s) {
        ViewBingoBoard v = new ViewBingoBoard();
        v.autoStatus = Integer.valueOf(s.roundCount >= BINGO_AUTO_REQUIRE_ROUNDS ? 1 : 0);
        v.board = new ArrayList<Integer>(s.board);
        v.litNumbers = new ArrayList<Integer>(s.litNumbers);
        v.lineRewards = bingoLineRewardsForLevel(s.matrixLevel);
        v.matrixLevel = Integer.valueOf(s.matrixLevel);
        v.ultimateRewardStatus = Integer.valueOf(s.ultimateStatus);
        v.ultimateRewards = bingoUltimateRewardsForLevel(s.matrixLevel);
        v.roundCount = Integer.valueOf(s.roundCount);
        v.maybeNumbersCount = Integer.valueOf(Math.max(0, BINGO_POOL_MAX_NUM - s.drawnNumbers.size()));
        int completedLines = countTrue(computeBingoLines(s.board, s.litNumbers));
        int perLine = (s.matrixLevel == 1) ? BINGO_NORMAL_UPGRADE_PROB : (s.matrixLevel == 2 ? BINGO_MID_UPGRADE_PROB : 0);
        v.nextUpgradeProb = Integer.valueOf(s.upgradeCardActive ? 1000 : Math.min(1000, perLine * completedLines));
        v.upgradeCardActivated = Integer.valueOf(s.upgradeCardActive ? 1 : 0);
        return v;
    }

    public ViewBingoDetail toBingoDetailView(NumberFormationState s) {
        ViewBingoDetail v = new ViewBingoDetail();
        v.totalLines = Integer.valueOf(s.totalLines);
        v.tutorialRewards = Integer.valueOf(s.tutorialClaimed ? 1 : 0);
        for (int i = 0; i < BINGO_LINE_STAGE_THRESHOLDS.length; i++) {
            ViewBingoLineStageReward st = new ViewBingoLineStageReward();
            st.score = Integer.valueOf(BINGO_LINE_STAGE_THRESHOLDS[i]);
            st.rewards = bingoStageRewards(i);
            st.newLabel = "";
            boolean claimed = (s.stageRewardMask & (1 << i)) != 0;
            st.status = Integer.valueOf(claimed ? 2 : (s.totalLines >= BINGO_LINE_STAGE_THRESHOLDS[i] ? 1 : 0));
            v.lineStageRewards.add(st);
        }
        return v;
    }

    public List<ViewBingoRankRewardConf> buildBingoRankRewardConfs() {
        List<ViewBingoRankRewardConf> list = new ArrayList<ViewBingoRankRewardConf>();
        int[][] brackets = new int[][] { { 1, 1 }, { 2, 3 }, { 4, 10 }, { 11, 50 }, { 51, 100 } };
        for (int i = 0; i < brackets.length; i++) {
            ViewBingoRankRewardConf c = new ViewBingoRankRewardConf();
            c.startRank = Integer.valueOf(brackets[i][0]);
            c.endRank = Integer.valueOf(brackets[i][1]);
            c.isNew = Boolean.FALSE;
            int mult = 5 - i;
            c.rewards = Arrays.asList(
                    new Reward(ITEM_GOLD_MAGIC_BOX, 0, mult * 2),
                    new Reward(ITEM_RECRUIT_HIGH, 0, mult * 3),
                    new Reward(resolveNfBadgeItemGid(), 0, mult * 25));
            list.add(c);
        }
        return list;
    }

    public List<ViewBingoMatrixConf> buildBingoRewardConfs() {
        List<ViewBingoMatrixConf> out = new ArrayList<ViewBingoMatrixConf>();
        for (int lv = 1; lv <= 3; lv++) {
            ViewBingoMatrixConf mc = new ViewBingoMatrixConf();
            mc.matrixLevel = Integer.valueOf(lv);
            mc.ultimateRewards = bingoUltimateRewardsForLevel(lv);
            List<Reward> lineRws = bingoLineRewardsForLevel(lv);
            for (int p = 1; p <= 3; p++) {
                ViewBingoMatrixPoolConf pc = new ViewBingoMatrixPoolConf();
                pc.poolId = Integer.valueOf(p);
                pc.num = Integer.valueOf(p == 1 ? 4 : (p == 2 ? 4 : 2));
                int start = (p - 1) * 3;
                int end = Math.min(lineRws.size(), start + 3);
                int shareProb = 1000 / Math.max(1, end - start);
                for (int idx = start; idx < end; idx++) {
                    ViewBingoRewardProb rp = new ViewBingoRewardProb();
                    rp.prob = Integer.valueOf(shareProb);
                    rp.reward = lineRws.get(idx);
                    pc.rewardProbs.add(rp);
                }
                mc.poolConfs.add(pc);
            }
            out.add(mc);
        }
        return out;
    }

    public List<ViewDoubleBpTier> toDoubleBpTierViews(NumberFormationState s) {
        List<ViewDoubleBpTier> list = new ArrayList<ViewDoubleBpTier>();
        for (int i = 0; i < DOUBLE_BP_TIER_EXPS.length; i++) {
            ViewDoubleBpTier t = new ViewDoubleBpTier();
            t.exp = Integer.valueOf(DOUBLE_BP_TIER_EXPS[i]);
            t.normalRewards = Collections.singletonList(new Reward(ITEM_RESOURCE_BOX, 0, i + 2));
            t.advancedRewards = Arrays.asList(
                    new Reward(resolveNfGearItemGid(), 0, 2),
                    new Reward(ITEM_RECRUIT_HIGH, 0, (i % 2 == 0) ? 1 : 2));
            t.gachaReward = Integer.valueOf(0);
            t.newLabel = "";
            long bit = 1L << i;
            boolean unlocked = s.score >= DOUBLE_BP_TIER_EXPS[i];
            boolean freeClaimed = (s.bpFreeMask & bit) != 0L;
            boolean paidClaimed = (s.bpPaidMask & bit) != 0L;
            boolean canClaim = unlocked && (!freeClaimed || (s.bpBought && !paidClaimed));
            boolean allClaimed = freeClaimed && (!s.bpBought || paidClaimed);
            t.status = Integer.valueOf(canClaim ? 1 : (allClaimed ? 2 : 0));
            list.add(t);
        }
        return list;
    }

    private int computeDoubleBpExtraAvailable(NumberFormationState s) {
        int maxExp = DOUBLE_BP_TIER_EXPS[DOUBLE_BP_TIER_EXPS.length - 1];
        if (s.score <= maxExp) {
            return 0;
        }
        int earned = (s.score - maxExp) / DOUBLE_BP_EXTRA_STEP_EXP;
        return Math.max(0, earned - s.bpExtraClaimed);
    }

    private int computeDoubleBpTaskProgress(NumberFormationState s, int taskId) {
        switch (taskId) {
            case 1: return s.drawnNumbers.size() + (s.roundCount - 1) * 15;
            case 2: return s.totalLines;
            case 3: return s.roundCount;
            case 4: return s.totalLines;
            case 5: return s.score;
            default: return 0;
        }
    }

    private int[] doubleBpTaskTargets() {
        return new int[] { 5, 3, 2, 10, 500 };
    }

    private int[] doubleBpTaskScores() {
        return new int[] { 150, 200, 250, 300, 350 };
    }

    private String[] doubleBpTaskDescs() {
        return new String[] {
                "使用秘仪齿轮抽取数字 $0 次",
                "累计完成数阵连线 $0 条",
                "参与秘仪千机数阵达到第 $0 轮",
                "累计完成数阵连线 $0 条",
                "秘仪手册累计获得积分 $0"
        };
    }

    public List<ViewDoubleBpTask> toDoubleBpTaskViews(NumberFormationState s) {
        List<ViewDoubleBpTask> list = new ArrayList<ViewDoubleBpTask>();
        int[] targets = doubleBpTaskTargets();
        int[] scores = doubleBpTaskScores();
        String[] descs = doubleBpTaskDescs();
        for (int i = 0; i < targets.length; i++) {
            int tid = i + 1;
            int prog = computeDoubleBpTaskProgress(s, tid);
            int cc = s.bpTaskClaims.containsKey(tid) ? s.bpTaskClaims.get(tid).intValue() : 0;
            int status;
            if (prog < targets[i]) {
                status = 0;
            } else if (cc == 0) {
                status = 1;
            } else if (cc == 1) {
                status = s.bpBought ? 3 : 2;
            } else {
                status = 4;
            }
            ViewDoubleBpTask t = new ViewDoubleBpTask();
            t.taskId = Integer.valueOf(tid);
            t.taskType = Integer.valueOf(1000 + tid);
            t.jumpId = Integer.valueOf(0);
            t.targetCount = Integer.valueOf(targets[i]);
            t.targetLevel = Integer.valueOf(0);
            t.desc = descs[i];
            t.curCount = Integer.valueOf(Math.min(prog, targets[i]));
            t.status = Integer.valueOf(status);
            t.score = Integer.valueOf(scores[i]);
            t.rewards = Collections.singletonList(new Reward(resolveNfGearItemGid(), 0, 1 + (i % 2)));
            list.add(t);
        }
        return list;
    }

    private static class ExchangeShopEntry {
        final int cid;
        final int limitBuy;
        final int priceCount;
        final int rewardGid;
        final int rewardLevel;
        final int rewardCount;

        ExchangeShopEntry(int cid, int limitBuy, int priceCount, int rewardGid, int rewardLevel, int rewardCount) {
            this.cid = cid;
            this.limitBuy = limitBuy;
            this.priceCount = priceCount;
            this.rewardGid = rewardGid;
            this.rewardLevel = rewardLevel;
            this.rewardCount = rewardCount;
        }
    }

    private List<ExchangeShopEntry> exchangeShopCatalog() {
        return Arrays.asList(
                new ExchangeShopEntry(101, 5, 20, ITEM_GOLD_MAGIC_BOX, 0, 1),
                new ExchangeShopEntry(102, 10, 15, ITEM_RECRUIT_HIGH, 0, 1),
                new ExchangeShopEntry(103, 10, 10, ITEM_TITAN_ALLOY, 0, 2),
                new ExchangeShopEntry(104, 15, 8, ITEM_ORE_BOX, 0, 3),
                new ExchangeShopEntry(105, 20, 5, ITEM_SPEEDUP_5M, 1, 2),
                new ExchangeShopEntry(106, 0, 5, ITEM_RESOURCE_BOX, 0, 3));
    }

    public List<Integer> toExchangeShopLimitsFlat(NumberFormationState s) {
        List<Integer> flat = new ArrayList<Integer>();
        for (Map.Entry<Integer, Integer> e : s.shopLimits.entrySet()) {
            flat.add(e.getKey());
            flat.add(e.getValue());
        }
        return flat;
    }

    public List<ViewExchangeShopItem> buildExchangeShopItems() {
        int badgeGid = resolveNfBadgeItemGid();
        List<ViewExchangeShopItem> out = new ArrayList<ViewExchangeShopItem>();
        for (ExchangeShopEntry e : exchangeShopCatalog()) {
            ViewExchangeShopItem item = new ViewExchangeShopItem();
            item.configId = Integer.valueOf(e.cid);
            item.limitBuy = Integer.valueOf(e.limitBuy);
            item.newLabel = "";
            item.price = new Reward(badgeGid, 0, e.priceCount);
            item.rewards = Collections.singletonList(new Reward(e.rewardGid, e.rewardLevel, e.rewardCount));
            out.add(item);
        }
        return out;
    }

    private boolean isLatticeTaskComplete(NumberFormationState s, int idx1Based) {
        int need = idx1Based; // grid 1..16 progressively unlocks with activity participation
        int progress = s.totalLines + s.drawnNumbers.size() + (s.roundCount - 1) * 5 + 1;
        return progress >= need;
    }

    public ViewCombinedLattice toCombinedLatticeView(NumberFormationState s) {
        ViewCombinedLattice v = new ViewCombinedLattice();
        v.icon = "";
        int progress = s.totalLines + s.drawnNumbers.size() + (s.roundCount - 1) * 5 + 1;
        for (int i = 1; i <= 16; i++) {
            ViewLatticeItem t = new ViewLatticeItem();
            t.boxGid = Integer.valueOf(i);
            t.tarCount = Integer.valueOf(i);
            t.curCount = Integer.valueOf(Math.min(progress, i));
            t.tarGid = Integer.valueOf(0);
            t.tarLvl = Integer.valueOf(0);
            t.taskType = Integer.valueOf(1000 + i);
            t.jumpId = Integer.valueOf(0);
            t.desc = "参与秘仪千机活动进度达到 $0";
            t.targetDesc = "";
            t.image = "icon_Vault_" + (((i - 1) % 4) + 1);
            boolean claimed = (s.latticeTaskMask & (1 << (i - 1))) != 0;
            t.state = Integer.valueOf(claimed ? 2 : (isLatticeTaskComplete(s, i) ? 1 : 0));
            t.rewards = Collections.singletonList(new Reward(ITEM_RESOURCE_BOX, 0, 1 + (i % 3)));
            v.taskList.add(t);
        }
        // 9 boxes: 1..4 rows, 5..8 cols, 9=all 16 complete
        int[][] boxTargets = new int[][] {
                { 1, 2, 3, 4 }, { 5, 6, 7, 8 }, { 9, 10, 11, 12 }, { 13, 14, 15, 16 },
                { 1, 5, 9, 13 }, { 2, 6, 10, 14 }, { 3, 7, 11, 15 }, { 4, 8, 12, 16 },
                { 1, 2, 3, 4 }
        };
        for (int b = 1; b <= 9; b++) {
            ViewLatticeItem box = new ViewLatticeItem();
            box.boxGid = Integer.valueOf(b);
            box.tarCount = Integer.valueOf(b == 9 ? 16 : 4);
            box.tarGid = Integer.valueOf(0);
            box.tarLvl = Integer.valueOf(0);
            box.taskType = Integer.valueOf(0);
            box.jumpId = Integer.valueOf(0);
            box.desc = "";
            box.targetDesc = "";
            box.image = "";
            for (int tIdx : boxTargets[b - 1]) {
                box.targets.add(Integer.valueOf(tIdx));
            }
            boolean allDone = true;
            if (b == 9) {
                for (int k = 1; k <= 16; k++) {
                    if (!isLatticeTaskComplete(s, k)) {
                        allDone = false;
                        break;
                    }
                }
                box.curCount = Integer.valueOf(allDone ? 16 : 0);
                box.rewards = Arrays.asList(
                        new Reward(ITEM_GOLD_MAGIC_BOX, 0, 3),
                        new Reward(resolveNfGearItemGid(), 0, 5));
            } else {
                int doneCnt = 0;
                for (int tIdx : boxTargets[b - 1]) {
                    if (isLatticeTaskComplete(s, tIdx)) {
                        doneCnt++;
                    } else {
                        allDone = false;
                    }
                }
                box.curCount = Integer.valueOf(doneCnt);
                box.rewards = Arrays.asList(
                        new Reward(ITEM_RECRUIT_HIGH, 0, 1),
                        new Reward(resolveNfBadgeItemGid(), 0, 10));
            }
            boolean claimed = (s.latticeBoxMask & (1 << (b - 1))) != 0;
            box.state = Integer.valueOf(claimed ? 2 : (allDone ? 1 : 0));
            v.boxList.add(box);
        }
        return v;
    }

    public ViewCombinedBingo toCombinedBingoView(NumberFormationState s) {
        ViewCombinedBingo v = new ViewCombinedBingo();
        v.icon = "";
        v.autoLimit = Integer.valueOf(BINGO_AUTO_LIMIT);
        v.autoRequire = Integer.valueOf(BINGO_AUTO_REQUIRE_ROUNDS);
        v.autoTime = Integer.valueOf(BINGO_AUTO_TIME);
        v.roundOpen = Integer.valueOf(BINGO_ROUND_OPEN_LINES);
        v.ultimateUnlock = Integer.valueOf(BINGO_ULTIMATE_UNLOCK_LINES);
        v.normalMatrixUpgradeProb = Integer.valueOf(BINGO_NORMAL_UPGRADE_PROB);
        v.midMatrixUpgradeProb = Integer.valueOf(BINGO_MID_UPGRADE_PROB);
        v.rankScoreLimit = Integer.valueOf(BINGO_RANK_SCORE_LIMIT);
        v.board = toBingoBoardView(s);
        v.detail = toBingoDetailView(s);
        v.confs = buildBingoRankRewardConfs();
        return v;
    }

    public ViewCombinedDoubleBp toCombinedDoubleBpView(NumberFormationState s) {
        ViewCombinedDoubleBp v = new ViewCombinedDoubleBp();
        v.icon = "";
        v.buy = Integer.valueOf(s.bpBought ? 1 : 0);
        v.specialShowIcon = Arrays.asList(new Reward(ITEM_RECRUIT_HIGH, 0, 5), new Reward(ITEM_TITAN_ALLOY, 0, 3));
        v.specialShowTop = Collections.singletonList(new Reward(ITEM_GOLD_MAGIC_BOX, 0, 5));
        v.exp = Integer.valueOf(s.score);
        v.confs = toDoubleBpTierViews(s);
        v.scoreGid = Integer.valueOf(resolveNfBpScoreGid());
        v.tasks = toDoubleBpTaskViews(s);
        v.taskEndTime = Long.valueOf(nowSec() + 86400L);
        v.taskDoubleReward = Collections.singletonList(new Reward(resolveNfGearItemGid(), 0, 10));
        v.canDrawRwTime = Integer.valueOf(computeDoubleBpExtraAvailable(s));
        v.drawRwList = Arrays.asList(new Reward(ITEM_LUCKY_CHEST, 0, 1), new Reward(ITEM_SPEEDUP_5M, 1, 1));
        return v;
    }

    public ViewCombinedExchangeShop toCombinedExchangeShopView(NumberFormationState s) {
        ViewCombinedExchangeShop v = new ViewCombinedExchangeShop();
        v.icon = "";
        v.limits = toExchangeShopLimitsFlat(s);
        v.shops = buildExchangeShopItems();
        return v;
    }

    private NumberFormationResult buildNfResult(NumberFormationState s) {
        NumberFormationResult res = new NumberFormationResult();
        res.ok = true;
        res.actId = s.actId;
        res.closeTime = nowSec() + 7L * 86400L;
        res.state = s;
        res.maybeNumbers = computeMaybeNumbers(s);
        return res;
    }

    public NumberFormationResult queryCombinedActPanel(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            return buildNfResult(s);
        }
    }

    public NumberFormationResult bingoDraw(UserInfo user, long actId, int countReq) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            List<Integer> remain = computeMaybeNumbers(s);
            if (remain.isEmpty()) {
                res.ok = false;
                res.message = "本轮号码已全部抽完，请进入下一轮";
                return res;
            }
            int count = Math.max(1, Math.min(5, Math.min(countReq, remain.size())));
            String err = payItemOrMojo(user, resolveNfGearItemGid(), count, count * BINGO_DRAW_MOJO_FALLBACK, "秘仪千机抽奖");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            boolean[] beforeLines = computeBingoLines(s.board, s.litNumbers);
            Set<Integer> boardSet = new HashSet<Integer>(s.board);
            Set<Integer> litSet = new HashSet<Integer>(s.litNumbers);
            List<Integer> onBoardRemain = new ArrayList<Integer>();
            List<Integer> offBoardRemain = new ArrayList<Integer>();
            for (Integer n : remain) {
                if (boardSet.contains(n)) {
                    onBoardRemain.add(n);
                } else {
                    offBoardRemain.add(n);
                }
            }
            Collections.shuffle(onBoardRemain, random);
            Collections.shuffle(offBoardRemain, random);
            List<Integer> drawn = new ArrayList<Integer>(count);
            for (int i = 0; i < count; i++) {
                Integer picked;
                boolean preferBoard = !onBoardRemain.isEmpty() && (offBoardRemain.isEmpty() || random.nextInt(100) < 70);
                if (preferBoard) {
                    picked = onBoardRemain.remove(0);
                } else if (!offBoardRemain.isEmpty()) {
                    picked = offBoardRemain.remove(0);
                } else {
                    picked = onBoardRemain.remove(0);
                }
                drawn.add(picked);
                s.drawnNumbers.add(picked);
                if (boardSet.contains(picked) && !litSet.contains(picked)) {
                    litSet.add(picked);
                    s.litNumbers.add(picked);
                }
            }
            boolean[] afterLines = computeBingoLines(s.board, s.litNumbers);
            int completedAfter = countTrue(afterLines);
            List<Reward> lineRws = bingoLineRewardsForLevel(s.matrixLevel);
            List<Reward> granted = new ArrayList<Reward>();
            int newLineCnt = 0;
            for (int i = 0; i < BINGO_TOTAL_LINES; i++) {
                if (afterLines[i] && !beforeLines[i]) {
                    newLineCnt++;
                    granted.add(lineRws.get(i));
                }
            }
            s.totalLines += newLineCnt;
            s.score += count * 10 + newLineCnt * 50;
            if (completedAfter >= BINGO_ULTIMATE_UNLOCK_LINES && s.ultimateStatus == 0) {
                s.ultimateStatus = 1;
            }
            boolean rolled = false;
            if (completedAfter >= BINGO_TOTAL_LINES) {
                advanceToNextRound(s, user, completedAfter, granted);
                rolled = true;
            }
            saveNfState(s);
            List<Reward> combined = Reward.getCombineRewards(granted);
            safeGiveRewards(user, combined);
            res = buildNfResult(s);
            res.drawnThisCall = drawn;
            res.rolledToNewRound = rolled;
            res.grantedRewards = combined;
            res.message = "秘仪千机抽取 " + count + " 次完成";
            return res;
        }
    }

    public NumberFormationResult bingoNextRound(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            int completed = countTrue(computeBingoLines(s.board, s.litNumbers));
            if (completed < BINGO_ROUND_OPEN_LINES) {
                res.ok = false;
                res.message = "至少完成 " + BINGO_ROUND_OPEN_LINES + " 条连线才可进入下一轮";
                return res;
            }
            List<Reward> granted = new ArrayList<Reward>();
            advanceToNextRound(s, user, completed, granted);
            saveNfState(s);
            List<Reward> combined = Reward.getCombineRewards(granted);
            safeGiveRewards(user, combined);
            res = buildNfResult(s);
            res.rolledToNewRound = true;
            res.grantedRewards = combined;
            res.message = "已进入第 " + s.roundCount + " 轮数阵（等级 " + s.matrixLevel + "）";
            return res;
        }
    }

    public NumberFormationResult bingoReward(UserInfo user, long actId, int op, int gid) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            List<Reward> granted = new ArrayList<Reward>();
            if (op == 1) {
                if (s.ultimateStatus != 1) {
                    res.ok = false;
                    res.message = s.ultimateStatus == 2 ? "本轮终极大奖已领取" : "尚未达到终极大奖解锁条件";
                    return res;
                }
                s.ultimateStatus = 2;
                granted.addAll(bingoUltimateRewardsForLevel(s.matrixLevel));
            } else if (op == 2) {
                int idx = -1;
                for (int i = 0; i < BINGO_LINE_STAGE_THRESHOLDS.length; i++) {
                    if (BINGO_LINE_STAGE_THRESHOLDS[i] == gid) {
                        idx = i;
                        break;
                    }
                }
                if (idx < 0) {
                    res.ok = false;
                    res.message = "无效的累计连线阶段: " + gid;
                    return res;
                }
                if (s.totalLines < gid) {
                    res.ok = false;
                    res.message = "累计连线数不足 " + gid;
                    return res;
                }
                if ((s.stageRewardMask & (1 << idx)) != 0) {
                    res.ok = false;
                    res.message = "该累计连线阶段奖励已领取";
                    return res;
                }
                s.stageRewardMask |= (1 << idx);
                granted.addAll(bingoStageRewards(idx));
            } else {
                res.ok = false;
                res.message = "未知的领奖操作类型: " + op;
                return res;
            }
            saveNfState(s);
            List<Reward> combined = Reward.getCombineRewards(granted);
            safeGiveRewards(user, combined);
            res = buildNfResult(s);
            res.grantedRewards = combined;
            res.message = "领取秘仪千机奖励成功";
            return res;
        }
    }

    public NumberFormationResult bingoRank(UserInfo user, long actId) {
        long aid = resolveNfActId(actId);
        NumberFormationState s = loadOrCreateNfState(user.getId(), aid);
        NumberFormationResult res = buildNfResult(s);
        List<RankRow> list = new ArrayList<RankRow>();
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT user_id, total_lines FROM doomsday_game1.user_number_formation "
                            + "WHERE act_id=? AND total_lines >= ? ORDER BY total_lines DESC, updated_at ASC LIMIT 100",
                    aid, BINGO_RANK_SCORE_LIMIT);
            int rank = 1;
            for (Map<String, Object> r : rows) {
                RankRow rr = new RankRow();
                rr.uid = ((Number) r.get("user_id")).longValue();
                rr.name = lookupUserName(rr.uid, null);
                rr.serverId = serverId();
                rr.rank = rank++;
                rr.score = ((Number) r.get("total_lines")).longValue();
                list.add(rr);
                if (rr.uid == user.getId()) {
                    res.selfRank = rr;
                }
            }
        } catch (Throwable ignored) {
        }
        if (res.selfRank == null) {
            RankRow self = new RankRow();
            self.uid = user.getId();
            self.name = user.getName();
            self.serverId = serverId();
            self.rank = 0;
            self.score = s.totalLines;
            res.selfRank = self;
        }
        res.ranks = list;
        return res;
    }

    public NumberFormationResult bingoKingdomRecord(UserInfo user, long actId) {
        long aid = resolveNfActId(actId);
        NumberFormationState s = loadOrCreateNfState(user.getId(), aid);
        NumberFormationResult res = buildNfResult(s);
        List<BingoRecordRow> all = new ArrayList<BingoRecordRow>();
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT user_id, records_json FROM doomsday_game1.user_number_formation "
                            + "WHERE act_id=? ORDER BY updated_at DESC LIMIT 30",
                    aid);
            for (Map<String, Object> r : rows) {
                long uid = ((Number) r.get("user_id")).longValue();
                List<BingoRecordRow> parsed = parseBingoRecordsJson((String) r.get("records_json"), uid);
                for (BingoRecordRow rr : parsed) {
                    if (rr.rewards != null && !rr.rewards.isEmpty()) {
                        if (rr.userName == null || rr.userName.isEmpty()) {
                            rr.userName = lookupUserName(rr.userId, null);
                        }
                        all.add(rr);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        Collections.sort(all, (a, b) -> Long.compare(b.id, a.id));
        if (all.size() > 20) {
            all = new ArrayList<BingoRecordRow>(all.subList(0, 20));
        }
        res.kingdomRecords = all;
        return res;
    }

    public NumberFormationResult bingoPersonalRecord(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            res.personalRecords = new ArrayList<BingoRecordRow>(s.records);
            return res;
        }
    }

    public NumberFormationResult bingoAuto(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            int drawsToRun = 10;
            String err = payItemOrMojo(user, resolveNfGearItemGid(), drawsToRun,
                    drawsToRun * BINGO_DRAW_MOJO_FALLBACK, "秘仪千机一键使用");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            Map<Integer, BingoAutoBucket> buckets = new LinkedHashMap<Integer, BingoAutoBucket>();
            List<Reward> allGranted = new ArrayList<Reward>();
            for (int step = 0; step < drawsToRun; step++) {
                int lv = s.matrixLevel;
                BingoAutoBucket bucket = buckets.get(lv);
                if (bucket == null) {
                    bucket = new BingoAutoBucket();
                    bucket.matrixLevel = lv;
                    bucket.count = 1;
                    buckets.put(lv, bucket);
                }
                List<Integer> remain = computeMaybeNumbers(s);
                if (remain.isEmpty()) {
                    advanceToNextRound(s, user, BINGO_TOTAL_LINES, allGranted);
                    remain = computeMaybeNumbers(s);
                }
                boolean[] beforeLines = computeBingoLines(s.board, s.litNumbers);
                Set<Integer> boardSet = new HashSet<Integer>(s.board);
                Set<Integer> litSet = new HashSet<Integer>(s.litNumbers);
                Integer picked = remain.get(random.nextInt(remain.size()));
                s.drawnNumbers.add(picked);
                if (boardSet.contains(picked) && !litSet.contains(picked)) {
                    s.litNumbers.add(picked);
                }
                boolean[] afterLines = computeBingoLines(s.board, s.litNumbers);
                int completed = countTrue(afterLines);
                List<Reward> lineRws = bingoLineRewardsForLevel(s.matrixLevel);
                for (int i = 0; i < BINGO_TOTAL_LINES; i++) {
                    if (afterLines[i] && !beforeLines[i]) {
                        s.totalLines += 1;
                        s.score += 50;
                        allGranted.add(lineRws.get(i));
                        bucket.rewards.add(lineRws.get(i));
                    }
                }
                s.score += 10;
                if (completed >= BINGO_ULTIMATE_UNLOCK_LINES && s.ultimateStatus == 0) {
                    s.ultimateStatus = 1;
                }
                if (completed >= BINGO_TOTAL_LINES) {
                    List<Reward> roundExtra = new ArrayList<Reward>();
                    advanceToNextRound(s, user, completed, roundExtra);
                    allGranted.addAll(roundExtra);
                    bucket.rewards.addAll(roundExtra);
                    BingoAutoBucket nextB = buckets.get(s.matrixLevel);
                    if (nextB != null) {
                        nextB.count += 1;
                    }
                }
            }
            if (allGranted.isEmpty()) {
                Reward fallback = new Reward(resolveNfBadgeItemGid(), 0, 10);
                allGranted.add(fallback);
                BingoAutoBucket b = buckets.values().iterator().next();
                b.rewards.add(fallback);
            }
            for (BingoAutoBucket b : buckets.values()) {
                b.rewards = Reward.getCombineRewards(b.rewards);
            }
            saveNfState(s);
            List<Reward> combined = Reward.getCombineRewards(allGranted);
            safeGiveRewards(user, combined);
            res = buildNfResult(s);
            res.autoItemUsed = drawsToRun;
            res.autoResults = new ArrayList<BingoAutoBucket>(buckets.values());
            res.grantedRewards = combined;
            res.message = "一键使用 " + drawsToRun + " 次完成";
            return res;
        }
    }

    public NumberFormationResult bingoMaybeNumbers(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            return buildNfResult(s);
        }
    }

    public NumberFormationResult bingoTutorialRewards(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            if (s.tutorialClaimed) {
                res.ok = true;
                res.message = "引导奖励已领取";
                return res;
            }
            s.tutorialClaimed = true;
            saveNfState(s);
            List<Reward> rewards = Arrays.asList(
                    new Reward(resolveNfGearItemGid(), 0, 5),
                    new Reward(ITEM_RESOURCE_BOX, 0, 2));
            safeGiveRewards(user, rewards);
            res = buildNfResult(s);
            res.grantedRewards = rewards;
            res.message = "领取秘仪千机引导奖励成功";
            return res;
        }
    }

    public NumberFormationResult bingoActivateUpgradeCard(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            if (s.matrixLevel >= 3) {
                res.ok = false;
                res.message = "当前已是最高等级幻王数阵";
                return res;
            }
            if (s.upgradeCardActive) {
                res.ok = false;
                res.message = "升阶奇遇卡已激活";
                return res;
            }
            String err = payItemOrMojo(user, resolveNfUpgradeCardGid(), 1, BINGO_UPGRADE_CARD_MOJO_FALLBACK, "激活升阶奇遇卡");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            s.upgradeCardActive = true;
            saveNfState(s);
            res = buildNfResult(s);
            res.message = "升阶奇遇卡激活成功，下一轮必定升阶";
            return res;
        }
    }

    public NumberFormationResult doubleBpReward(UserInfo user, long actId, int opType, int gid) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            List<Reward> granted = new ArrayList<Reward>();
            if (opType == 1) {
                for (int i = 0; i < DOUBLE_BP_TIER_EXPS.length; i++) {
                    if (gid > 0 && DOUBLE_BP_TIER_EXPS[i] != gid) {
                        continue;
                    }
                    if (s.score < DOUBLE_BP_TIER_EXPS[i]) {
                        continue;
                    }
                    long bit = 1L << i;
                    if ((s.bpFreeMask & bit) == 0L) {
                        s.bpFreeMask |= bit;
                        granted.add(new Reward(ITEM_RESOURCE_BOX, 0, i + 2));
                    }
                    if (s.bpBought && (s.bpPaidMask & bit) == 0L) {
                        s.bpPaidMask |= bit;
                        granted.add(new Reward(resolveNfGearItemGid(), 0, 2));
                        granted.add(new Reward(ITEM_RECRUIT_HIGH, 0, (i % 2 == 0) ? 1 : 2));
                    }
                }
                if (granted.isEmpty()) {
                    res.ok = false;
                    res.message = "没有可领取的秘仪手册等级奖励";
                    return res;
                }
            } else if (opType == 2) {
                int[] targets = doubleBpTaskTargets();
                int[] scores = doubleBpTaskScores();
                if (gid < 1 || gid > targets.length) {
                    res.ok = false;
                    res.message = "无效的手册任务ID: " + gid;
                    return res;
                }
                int idx = gid - 1;
                int prog = computeDoubleBpTaskProgress(s, gid);
                if (prog < targets[idx]) {
                    res.ok = false;
                    res.message = "手册任务尚未完成";
                    return res;
                }
                int cc = s.bpTaskClaims.containsKey(gid) ? s.bpTaskClaims.get(gid).intValue() : 0;
                if (cc == 0) {
                    s.bpTaskClaims.put(gid, 1);
                    s.score += scores[idx];
                    granted.add(new Reward(resolveNfGearItemGid(), 0, 1 + (idx % 2)));
                } else if (cc == 1 && s.bpBought) {
                    s.bpTaskClaims.put(gid, 2);
                    s.score += scores[idx];
                    granted.add(new Reward(resolveNfGearItemGid(), 0, 1 + (idx % 2)));
                } else {
                    res.ok = false;
                    res.message = (cc == 1) ? "需解锁高级秘仪手册方可领取双倍奖励" : "该任务奖励已全部领取";
                    return res;
                }
            } else if (opType == 3) {
                int avail = computeDoubleBpExtraAvailable(s);
                if (avail <= 0) {
                    res.ok = false;
                    res.message = "暂无可领取的满级循环宝箱";
                    return res;
                }
                s.bpExtraClaimed += avail;
                granted.add(new Reward(ITEM_LUCKY_CHEST, 0, avail));
                granted.add(new Reward(ITEM_SPEEDUP_5M, 1, avail));
            } else {
                res.ok = false;
                res.message = "未知的 DoubleBp 操作类型: " + opType;
                return res;
            }
            saveNfState(s);
            List<Reward> combined = Reward.getCombineRewards(granted);
            safeGiveRewards(user, combined);
            res = buildNfResult(s);
            res.grantedRewards = combined;
            res.message = "领取秘仪手册奖励成功";
            return res;
        }
    }

    public NumberFormationResult exchangeShopBuy(UserInfo user, long actId, int configId, int num) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            int buyNum = Math.max(1, Math.min(99, num));
            ExchangeShopEntry target = null;
            for (ExchangeShopEntry e : exchangeShopCatalog()) {
                if (e.cid == configId) {
                    target = e;
                    break;
                }
            }
            if (target == null) {
                res.ok = false;
                res.message = "无效的兑换商品ID: " + configId;
                return res;
            }
            int bought = s.shopLimits.containsKey(configId) ? s.shopLimits.get(configId).intValue() : 0;
            if (target.limitBuy > 0 && bought + buyNum > target.limitBuy) {
                res.ok = false;
                res.message = "超出商品限购次数";
                return res;
            }
            int totalCost = target.priceCount * buyNum;
            String err = payItemOrMojo(user, resolveNfBadgeItemGid(), totalCost, totalCost * 10, "秘仪遗珍兑换");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            s.shopLimits.put(configId, bought + buyNum);
            saveNfState(s);
            List<Reward> rewards = Collections.singletonList(
                    new Reward(target.rewardGid, target.rewardLevel, target.rewardCount * buyNum));
            safeGiveRewards(user, rewards);
            res = buildNfResult(s);
            res.grantedRewards = rewards;
            res.message = "秘仪遗珍兑换成功";
            return res;
        }
    }

    public NumberFormationResult takeLatticeRewards(UserInfo user, long actId, Integer gridIndex, Integer boxGid) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            List<Reward> granted = new ArrayList<Reward>();
            if (gridIndex != null && gridIndex.intValue() >= 1 && gridIndex.intValue() <= 16) {
                int idx = gridIndex.intValue();
                if (!isLatticeTaskComplete(s, idx)) {
                    res.ok = false;
                    res.message = "九宫格任务 #" + idx + " 尚未完成";
                    return res;
                }
                int bit = 1 << (idx - 1);
                if ((s.latticeTaskMask & bit) != 0) {
                    res.ok = false;
                    res.message = "九宫格任务 #" + idx + " 奖励已领取";
                    return res;
                }
                s.latticeTaskMask |= bit;
                granted.add(new Reward(ITEM_RESOURCE_BOX, 0, 1 + (idx % 3)));
            } else if (boxGid != null && boxGid.intValue() >= 1 && boxGid.intValue() <= 9) {
                int b = boxGid.intValue();
                int bit = 1 << (b - 1);
                if ((s.latticeBoxMask & bit) != 0) {
                    res.ok = false;
                    res.message = "九宫格连线宝箱 #" + b + " 已领取";
                    return res;
                }
                ViewCombinedLattice lat = toCombinedLatticeView(s);
                ViewLatticeItem targetBox = lat.boxList.get(b - 1);
                if (targetBox.state == null || targetBox.state.intValue() != 1) {
                    res.ok = false;
                    res.message = "九宫格连线宝箱 #" + b + " 尚未解锁";
                    return res;
                }
                s.latticeBoxMask |= bit;
                granted.addAll(targetBox.rewards);
            } else {
                res.ok = false;
                res.message = "缺少有效的格子或宝箱编号";
                return res;
            }
            saveNfState(s);
            List<Reward> combined = Reward.getCombineRewards(granted);
            safeGiveRewards(user, combined);
            res = buildNfResult(s);
            res.grantedRewards = combined;
            res.message = "领取九宫格奖励成功";
            return res;
        }
    }

    public NumberFormationResult unlockNumberFormationBp(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            NumberFormationState s = loadOrCreateNfState(user.getId(), actId);
            NumberFormationResult res = buildNfResult(s);
            if (s.bpBought) {
                res.ok = false;
                res.message = "秘仪高级手册已解锁";
                return res;
            }
            String err = payItemOrMojo(user, 0, 1, BINGO_DOUBLE_BP_UNLOCK_MOJO, "解锁秘仪高级手册");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            s.bpBought = true;
            saveNfState(s);
            res = buildNfResult(s);
            res.message = "解锁秘仪高级手册成功";
            return res;
        }
    }

    public List<ViewBingoPersonalRecord> toPersonalRecordViews(List<BingoRecordRow> rows) {
        List<ViewBingoPersonalRecord> out = new ArrayList<ViewBingoPersonalRecord>();
        if (rows != null) {
            for (BingoRecordRow rr : rows) {
                ViewBingoPersonalRecord v = new ViewBingoPersonalRecord();
                v.matrixLevel = Integer.valueOf(rr.matrixLevel);
                v.rewards = new ArrayList<Reward>(rr.rewards);
                out.add(v);
            }
        }
        return out;
    }

    public List<ViewBingoKingdomRecord> toKingdomRecordViews(List<BingoRecordRow> rows) {
        List<ViewBingoKingdomRecord> out = new ArrayList<ViewBingoKingdomRecord>();
        if (rows != null) {
            for (BingoRecordRow rr : rows) {
                ViewBingoKingdomRecord v = new ViewBingoKingdomRecord();
                v.id = Long.valueOf(rr.id);
                v.matrixLevel = Integer.valueOf(rr.matrixLevel);
                v.userName = rr.userName != null ? rr.userName : ("Commander#" + rr.userId);
                v.userId = Long.valueOf(rr.userId);
                v.rewards = new ArrayList<Reward>(rr.rewards);
                out.add(v);
            }
        }
        return out;
    }

    public List<ViewBingoAutoResult> toAutoResultViews(List<BingoAutoBucket> buckets) {
        List<ViewBingoAutoResult> out = new ArrayList<ViewBingoAutoResult>();
        if (buckets != null) {
            for (BingoAutoBucket b : buckets) {
                ViewBingoAutoResult v = new ViewBingoAutoResult();
                v.matrixLevel = Integer.valueOf(b.matrixLevel);
                v.count = Integer.valueOf(b.count);
                v.rewards = new ArrayList<Reward>(b.rewards);
                out.add(v);
            }
        }
        return out;
    }

    public Map<String, Object> packNumberFormation(NumberFormationResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("closeTime", r.closeTime);
        m.put("rolledToNewRound", r.rolledToNewRound);
        m.put("drawnThisCall", new ArrayList<Integer>(r.drawnThisCall));
        m.put("maybeNumbers", new ArrayList<Integer>(r.maybeNumbers));
        m.put("grantedRewards", packRewards(r.grantedRewards));
        m.put("autoItemUsed", r.autoItemUsed);
        if (r.state != null) {
            NumberFormationState s = r.state;
            m.put("roundCount", s.roundCount);
            m.put("matrixLevel", s.matrixLevel);
            m.put("board", new ArrayList<Integer>(s.board));
            m.put("drawnNumbers", new ArrayList<Integer>(s.drawnNumbers));
            m.put("litNumbers", new ArrayList<Integer>(s.litNumbers));
            m.put("completedLines", countTrue(computeBingoLines(s.board, s.litNumbers)));
            m.put("totalLines", s.totalLines);
            m.put("score", s.score);
            m.put("ultimateStatus", s.ultimateStatus);
            m.put("stageRewardMask", s.stageRewardMask);
            m.put("tutorialClaimed", s.tutorialClaimed);
            m.put("upgradeCardActive", s.upgradeCardActive);
            m.put("bpBought", s.bpBought);
            m.put("bpExtraAvailable", computeDoubleBpExtraAvailable(s));
            m.put("latticeTaskMask", s.latticeTaskMask);
            m.put("latticeBoxMask", s.latticeBoxMask);
            Map<String, Integer> shopLimitsOut = new LinkedHashMap<String, Integer>();
            for (Map.Entry<Integer, Integer> e : s.shopLimits.entrySet()) {
                shopLimitsOut.put(String.valueOf(e.getKey()), e.getValue());
            }
            m.put("shopLimits", shopLimitsOut);
        }
        List<Map<String, Object>> autoList = new ArrayList<Map<String, Object>>();
        for (BingoAutoBucket b : r.autoResults) {
            Map<String, Object> bm = new LinkedHashMap<String, Object>();
            bm.put("matrixLevel", b.matrixLevel);
            bm.put("count", b.count);
            bm.put("rewards", packRewards(b.rewards));
            autoList.add(bm);
        }
        m.put("autoResults", autoList);
        m.put("ranks", packRankRows(r.ranks));
        if (r.selfRank != null) {
            m.put("selfRank", packRankRow(r.selfRank));
        }
        List<Map<String, Object>> pRecs = new ArrayList<Map<String, Object>>();
        for (BingoRecordRow rr : r.personalRecords) {
            Map<String, Object> rm = new LinkedHashMap<String, Object>();
            rm.put("matrixLevel", rr.matrixLevel);
            rm.put("rewards", packRewards(rr.rewards));
            pRecs.add(rm);
        }
        m.put("personalRecords", pRecs);
        List<Map<String, Object>> kRecs = new ArrayList<Map<String, Object>>();
        for (BingoRecordRow rr : r.kingdomRecords) {
            Map<String, Object> rm = new LinkedHashMap<String, Object>();
            rm.put("id", rr.id);
            rm.put("userId", rr.userId);
            rm.put("userName", rr.userName);
            rm.put("matrixLevel", rr.matrixLevel);
            rm.put("rewards", packRewards(rr.rewards));
            kRecs.add(rm);
        }
        m.put("kingdomRecords", kRecs);
        return m;
    }

    // =========================================================================
    // 4. 3105 TDArena (塔防争霸, 830416 - 830431)
    // =========================================================================

    public static class OrdnanceShopSlot {
        public int index;
        public int id;
        public int gid;
        public int level;
        public int leftCount;
        public int price;
        public int discount;
    }

    public static class OrdnanceUserItem {
        public int id;
        public int gid;
        public int level;
        public int count;
    }

    public static class TDArenaTaskEntry {
        public int prog;
        public int cc;
    }

    public static class TDArenaState {
        public long userId;
        public long actId;
        public int bestScore = 0;
        public int weekMaxScore = 0;
        public int lastWeekRank = 0;
        public int lastWeekScore = 0;
        public int currentWave = 0;
        public int currentScore = 0;
        public int currentHp = TD_ARENA_INIT_HP;
        public int currentMoney = TD_ARENA_INIT_MONEY;
        public String currentKey = "";
        public boolean revivedInRun = false;
        public int reviveCoins = 1;
        public int leftChallenges = TD_ARENA_DAILY_CHALLENGES;
        public int buyCursor = 0;
        public String challengeDate = "";
        public int totalRuns = 0;
        public String sbClaimedDate = "";
        public int sbWave = 3;
        public boolean sbKilled = false;
        public JSONObject runState = new JSONObject();
        public boolean bpBought = false;
        public int bpScore = 0;
        public long bpFreeMask = 0L;
        public long bpPaidMask = 0L;
        public int bpExtraClaimed = 0;
        public Map<Integer, TDArenaTaskEntry> taskProgress = new LinkedHashMap<Integer, TDArenaTaskEntry>();
        public int shopRefreshCount = 0;
        public int shopNextRefreshTime = 0;
        public List<OrdnanceShopSlot> shopItems = new ArrayList<OrdnanceShopSlot>();
        public List<OrdnanceUserItem> userItems = new ArrayList<OrdnanceUserItem>();
        public List<Map<String, Object>> towerSkins = new ArrayList<Map<String, Object>>();
    }

    public static class TDArenaResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId = DEFAULT_TD_ARENA_ACT_ID;
        public TDArenaState state;
        public int weekRank = 0;
        public int predictRank = -1;
        public boolean finished = false;
        public int coinEarned = 0;
        public int finalScore = 0;
        public int addedBpScore = 0;
        public int claimedTaskId = 0;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<RankRow> ranks = new ArrayList<RankRow>();
        public RankRow selfRank;
        public List<RankRow> top3 = new ArrayList<RankRow>();
    }

    private long resolveTdArenaActId(long actId) {
        return actId > 0L ? actId : DEFAULT_TD_ARENA_ACT_ID;
    }

    private Map<Integer, TDArenaTaskEntry> parseTdTaskProgressJson(String json) {
        Map<Integer, TDArenaTaskEntry> out = new LinkedHashMap<Integer, TDArenaTaskEntry>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONObject obj = JSON.parseObject(json);
            if (obj != null) {
                for (String k : obj.keySet()) {
                    JSONObject item = obj.getJSONObject(k);
                    if (item == null) continue;
                    TDArenaTaskEntry e = new TDArenaTaskEntry();
                    e.prog = item.getIntValue("prog");
                    e.cc = item.getIntValue("cc");
                    out.put(Integer.parseInt(k), e);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private String toTdTaskProgressJson(Map<Integer, TDArenaTaskEntry> map) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        if (map != null) {
            for (Map.Entry<Integer, TDArenaTaskEntry> e : map.entrySet()) {
                Map<String, Object> entry = new LinkedHashMap<String, Object>();
                entry.put("prog", e.getValue().prog);
                entry.put("cc", e.getValue().cc);
                out.put(String.valueOf(e.getKey()), entry);
            }
        }
        return JSON.toJSONString(out);
    }

    private List<OrdnanceShopSlot> generateDefaultOrdnanceShopSlots() {
        List<OrdnanceShopSlot> list = new ArrayList<OrdnanceShopSlot>();
        int[] discounts = new int[] { 0, 0, 25, 0, 25, 50, 0, 25 };
        for (int i = 0; i < TD_ORDNANCE_GIDS.length; i++) {
            OrdnanceShopSlot slot = new OrdnanceShopSlot();
            slot.index = i;
            slot.id = i + 1;
            slot.gid = TD_ORDNANCE_GIDS[i];
            slot.level = 1 + (random.nextInt(2));
            slot.leftCount = 1;
            slot.discount = discounts[random.nextInt(discounts.length)];
            int base = TD_ORDNANCE_BASE_PRICES[i] * slot.level;
            slot.price = Math.max(10, base * (100 - slot.discount) / 100);
            list.add(slot);
        }
        return list;
    }

    private void parseOrdnanceShopJson(TDArenaState s, String json) {
        s.shopRefreshCount = 0;
        s.shopNextRefreshTime = (int) (nowSec() + 86400L);
        s.shopItems = new ArrayList<OrdnanceShopSlot>();
        s.userItems = new ArrayList<OrdnanceUserItem>();
        if (json != null && !json.trim().isEmpty()) {
            try {
                JSONObject o = JSON.parseObject(json);
                if (o != null) {
                    s.shopRefreshCount = o.getIntValue("r_c");
                    s.shopNextRefreshTime = o.getIntValue("l_r_t");
                    JSONArray sArr = o.getJSONArray("shop");
                    if (sArr != null) {
                        for (int i = 0; i < sArr.size(); i++) {
                            JSONObject so = sArr.getJSONObject(i);
                            if (so == null) continue;
                            OrdnanceShopSlot slot = new OrdnanceShopSlot();
                            slot.index = so.getIntValue("index");
                            slot.id = so.getIntValue("id");
                            slot.gid = so.getIntValue("gid");
                            slot.level = so.getIntValue("lvl");
                            slot.leftCount = so.getIntValue("l_c");
                            slot.price = so.getIntValue("p");
                            slot.discount = so.getIntValue("d");
                            s.shopItems.add(slot);
                        }
                    }
                    JSONArray uArr = o.getJSONArray("user");
                    if (uArr != null) {
                        for (int i = 0; i < uArr.size(); i++) {
                            JSONObject uo = uArr.getJSONObject(i);
                            if (uo == null) continue;
                            OrdnanceUserItem ui = new OrdnanceUserItem();
                            ui.id = uo.getIntValue("id");
                            ui.gid = uo.getIntValue("gid");
                            ui.level = uo.getIntValue("lvl");
                            ui.count = uo.getIntValue("c");
                            s.userItems.add(ui);
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        if (s.shopItems.isEmpty() || s.shopNextRefreshTime <= nowSec()) {
            s.shopItems = generateDefaultOrdnanceShopSlots();
            s.shopRefreshCount = 0;
            s.shopNextRefreshTime = (int) (nowSec() + 86400L);
        }
    }

    private String toOrdnanceShopJson(TDArenaState s) {
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("r_c", s.shopRefreshCount);
        root.put("l_r_t", s.shopNextRefreshTime);
        List<Map<String, Object>> sList = new ArrayList<Map<String, Object>>();
        for (OrdnanceShopSlot slot : s.shopItems) {
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("index", slot.index);
            m.put("id", slot.id);
            m.put("gid", slot.gid);
            m.put("lvl", slot.level);
            m.put("l_c", slot.leftCount);
            m.put("p", slot.price);
            m.put("d", slot.discount);
            sList.add(m);
        }
        root.put("shop", sList);
        List<Map<String, Object>> uList = new ArrayList<Map<String, Object>>();
        for (OrdnanceUserItem ui : s.userItems) {
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("id", ui.id);
            m.put("gid", ui.gid);
            m.put("lvl", ui.level);
            m.put("c", ui.count);
            uList.add(m);
        }
        root.put("user", uList);
        return JSON.toJSONString(root);
    }

    private List<Map<String, Object>> parseTowerSkinsJson(String json) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (o == null) continue;
                    Map<String, Object> m = new LinkedHashMap<String, Object>();
                    m.put("gid", o.getIntValue("gid"));
                    m.put("e", o.getLongValue("e"));
                    list.add(m);
                }
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private TDArenaState loadOrCreateTdArenaState(long userId, long actId) {
        long aid = resolveTdArenaActId(actId);
        String today = todayUtc();
        List<Map<String, Object>> rows = queryRows(
                "SELECT best_score, week_max_score, last_week_rank, last_week_score, current_wave, "
                        + "current_score, current_hp, current_money, current_key, revived_in_run, "
                        + "revive_coins, left_challenges, buy_cursor, challenge_date, total_runs, "
                        + "sb_claimed_date, sb_wave, sb_killed, run_state_json, bp_bought, bp_score, "
                        + "bp_free_mask, bp_paid_mask, bp_extra_claimed, task_progress_json, "
                        + "ordnance_shop_json, tower_skins_json "
                        + "FROM doomsday_game1.user_td_arena WHERE user_id=? AND act_id=?",
                userId, aid);
        TDArenaState s = new TDArenaState();
        s.userId = userId;
        s.actId = aid;
        if (rows == null || rows.isEmpty()) {
            s.challengeDate = today;
            s.leftChallenges = TD_ARENA_DAILY_CHALLENGES;
            s.reviveCoins = 1;
            parseOrdnanceShopJson(s, null);
            saveTdArenaState(s);
            return s;
        }
        Map<String, Object> r = rows.get(0);
        s.bestScore = ((Number) r.get("best_score")).intValue();
        s.weekMaxScore = ((Number) r.get("week_max_score")).intValue();
        s.lastWeekRank = ((Number) r.get("last_week_rank")).intValue();
        s.lastWeekScore = ((Number) r.get("last_week_score")).intValue();
        s.currentWave = ((Number) r.get("current_wave")).intValue();
        s.currentScore = ((Number) r.get("current_score")).intValue();
        s.currentHp = ((Number) r.get("current_hp")).intValue();
        s.currentMoney = ((Number) r.get("current_money")).intValue();
        s.currentKey = r.get("current_key") != null ? String.valueOf(r.get("current_key")) : "";
        s.revivedInRun = asBool(r.get("revived_in_run"));
        s.reviveCoins = ((Number) r.get("revive_coins")).intValue();
        s.leftChallenges = ((Number) r.get("left_challenges")).intValue();
        s.buyCursor = ((Number) r.get("buy_cursor")).intValue();
        s.challengeDate = r.get("challenge_date") != null ? String.valueOf(r.get("challenge_date")) : "";
        s.totalRuns = ((Number) r.get("total_runs")).intValue();
        s.sbClaimedDate = r.get("sb_claimed_date") != null ? String.valueOf(r.get("sb_claimed_date")) : "";
        s.sbWave = Math.max(1, ((Number) r.get("sb_wave")).intValue());
        s.sbKilled = asBool(r.get("sb_killed"));
        String rsJson = (String) r.get("run_state_json");
        try {
            s.runState = (rsJson != null && !rsJson.trim().isEmpty()) ? JSON.parseObject(rsJson) : new JSONObject();
        } catch (Exception ignored) {
            s.runState = new JSONObject();
        }
        if (s.runState == null) {
            s.runState = new JSONObject();
        }
        s.bpBought = asBool(r.get("bp_bought"));
        s.bpScore = ((Number) r.get("bp_score")).intValue();
        s.bpFreeMask = ((Number) r.get("bp_free_mask")).longValue();
        s.bpPaidMask = ((Number) r.get("bp_paid_mask")).longValue();
        s.bpExtraClaimed = ((Number) r.get("bp_extra_claimed")).intValue();
        s.taskProgress = parseTdTaskProgressJson((String) r.get("task_progress_json"));
        parseOrdnanceShopJson(s, (String) r.get("ordnance_shop_json"));
        s.towerSkins = parseTowerSkinsJson((String) r.get("tower_skins_json"));
        if (!today.equals(s.challengeDate)) {
            s.challengeDate = today;
            s.leftChallenges = Math.max(s.leftChallenges, TD_ARENA_DAILY_CHALLENGES);
            s.buyCursor = 0;
            saveTdArenaState(s);
        }
        return s;
    }

    private void saveTdArenaState(TDArenaState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_td_arena "
                        + "(user_id, act_id, best_score, week_max_score, last_week_rank, last_week_score, "
                        + "current_wave, current_score, current_hp, current_money, current_key, "
                        + "revived_in_run, revive_coins, left_challenges, buy_cursor, challenge_date, "
                        + "total_runs, sb_claimed_date, sb_wave, sb_killed, run_state_json, bp_bought, "
                        + "bp_score, bp_free_mask, bp_paid_mask, bp_extra_claimed, task_progress_json, "
                        + "ordnance_shop_json, tower_skins_json) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "best_score=VALUES(best_score), week_max_score=VALUES(week_max_score), "
                        + "last_week_rank=VALUES(last_week_rank), last_week_score=VALUES(last_week_score), "
                        + "current_wave=VALUES(current_wave), current_score=VALUES(current_score), "
                        + "current_hp=VALUES(current_hp), current_money=VALUES(current_money), "
                        + "current_key=VALUES(current_key), revived_in_run=VALUES(revived_in_run), "
                        + "revive_coins=VALUES(revive_coins), left_challenges=VALUES(left_challenges), "
                        + "buy_cursor=VALUES(buy_cursor), challenge_date=VALUES(challenge_date), "
                        + "total_runs=VALUES(total_runs), sb_claimed_date=VALUES(sb_claimed_date), "
                        + "sb_wave=VALUES(sb_wave), sb_killed=VALUES(sb_killed), "
                        + "run_state_json=VALUES(run_state_json), bp_bought=VALUES(bp_bought), "
                        + "bp_score=VALUES(bp_score), bp_free_mask=VALUES(bp_free_mask), "
                        + "bp_paid_mask=VALUES(bp_paid_mask), bp_extra_claimed=VALUES(bp_extra_claimed), "
                        + "task_progress_json=VALUES(task_progress_json), "
                        + "ordnance_shop_json=VALUES(ordnance_shop_json), tower_skins_json=VALUES(tower_skins_json)",
                s.userId, s.actId, s.bestScore, s.weekMaxScore, s.lastWeekRank, s.lastWeekScore,
                s.currentWave, s.currentScore, s.currentHp, s.currentMoney, s.currentKey,
                s.revivedInRun ? 1 : 0, s.reviveCoins, s.leftChallenges, s.buyCursor, s.challengeDate,
                s.totalRuns, s.sbClaimedDate, s.sbWave, s.sbKilled ? 1 : 0,
                s.runState != null ? s.runState.toJSONString() : "{}", s.bpBought ? 1 : 0,
                s.bpScore, s.bpFreeMask, s.bpPaidMask, s.bpExtraClaimed,
                toTdTaskProgressJson(s.taskProgress), toOrdnanceShopJson(s), JSON.toJSONString(s.towerSkins));
    }

    private List<ViewInfTDWave> buildTdArenaWaves(int wave) {
        List<ViewInfTDWave> waves = new ArrayList<ViewInfTDWave>();
        try {
            if (ConfigManager.getInstance() != null
                    && ConfigManager.getInstance().getTowerDefenceEndlessWaveConfMap() != null) {
                List<TowerDefenceEndlessWaveConf> confs =
                        ConfigManager.getInstance().getTowerDefenceEndlessWaveConfMap().get(wave);
                if (confs != null && !confs.isEmpty()) {
                    for (TowerDefenceEndlessWaveConf c : confs) {
                        ViewInfTDWave wv = new ViewInfTDWave();
                        wv.time = c.getTime();
                        wv.group = c.getGroup();
                        wv.bloodAdd = c.getBloodAdd();
                        wv.monsters = new ArrayList<Integer>(c.getMonsterInfo(0));
                        waves.add(wv);
                    }
                    return waves;
                }
            }
        } catch (Throwable ignored) {
        }
        // Safe deterministic fallback matching td_endless_wave.xml schema
        ViewInfTDWave w1 = new ViewInfTDWave();
        w1.time = 10;
        w1.group = 1;
        w1.bloodAdd = 4.0f + (wave - 1) * 0.5f;
        w1.monsters = Arrays.asList(268500994, 3 + wave, 1);
        waves.add(w1);
        ViewInfTDWave w2 = new ViewInfTDWave();
        w2.time = 16;
        w2.group = 1;
        w2.bloodAdd = 4.0f + (wave - 1) * 0.5f;
        w2.monsters = Arrays.asList(268500995, 2 + wave, 1);
        waves.add(w2);
        return waves;
    }

    private List<Reward> generateTdWaveLootChoices() {
        List<Reward> out = new ArrayList<Reward>(3);
        for (int i = 0; i < 3; i++) {
            int gid = TD_ORDNANCE_GIDS[random.nextInt(TD_ORDNANCE_GIDS.length)];
            out.add(new Reward(gid, 1, 1));
        }
        return out;
    }

    private int computeTdArenaBpExtraAvailable(TDArenaState s) {
        int maxP = TD_ARENA_BP_POINTS[TD_ARENA_BP_POINTS.length - 1];
        if (s.bpScore <= maxP) {
            return 0;
        }
        int earned = (s.bpScore - maxP) / TD_ARENA_BP_EXTRA_STEP;
        return Math.max(0, earned - s.bpExtraClaimed);
    }

    public List<ViewTDArenaStageReward> toTdArenaBpStageViews(TDArenaState s) {
        List<ViewTDArenaStageReward> list = new ArrayList<ViewTDArenaStageReward>();
        for (int i = 0; i < TD_ARENA_BP_POINTS.length; i++) {
            ViewTDArenaStageReward st = new ViewTDArenaStageReward();
            st.stageId = Integer.valueOf(i + 1);
            st.point = Integer.valueOf(TD_ARENA_BP_POINTS[i]);
            st.rewards = Collections.singletonList(new Reward(ITEM_RESOURCE_BOX, 0, i + 2));
            st.advancedRewards = Arrays.asList(
                    new Reward(ITEM_RECRUIT_HIGH, 0, 1 + (i / 3)),
                    new Reward(ITEM_ORE_BOX, 0, 2));
            long bit = 1L << i;
            boolean unlocked = s.bpScore >= TD_ARENA_BP_POINTS[i];
            boolean fClaimed = (s.bpFreeMask & bit) != 0L;
            boolean pClaimed = (s.bpPaidMask & bit) != 0L;
            st.status = Integer.valueOf(fClaimed ? 2 : (unlocked ? 1 : 0));
            st.advancedStatus = Integer.valueOf(pClaimed ? 2 : (unlocked ? 1 : 0));
            st.rewardType = Integer.valueOf(0);
            st.unlock = Boolean.valueOf(s.bpBought);
            st.newTip = Boolean.FALSE;
            st.shineTip = Boolean.valueOf(i == TD_ARENA_BP_POINTS.length - 1);
            list.add(st);
        }
        return list;
    }

    public int countTdArenaBpTip(TDArenaState s) {
        int tip = 0;
        for (int i = 0; i < TD_ARENA_BP_POINTS.length; i++) {
            long bit = 1L << i;
            if (s.bpScore >= TD_ARENA_BP_POINTS[i]) {
                if ((s.bpFreeMask & bit) == 0L) tip++;
                if (s.bpBought && (s.bpPaidMask & bit) == 0L) tip++;
            }
        }
        tip += computeTdArenaBpExtraAvailable(s);
        return tip;
    }

    private int[] tdTaskTargets() {
        return new int[] { 1, 3, 5, 500, 1500 };
    }

    private int[] tdTaskScores() {
        return new int[] { 100, 150, 200, 200, 300 };
    }

    private String[] tdTaskDescs() {
        return new String[] {
                "参与塔防争霸挑战 $0 次",
                "单局塔防争霸通关第 $0 波",
                "单局塔防争霸通关第 $0 波",
                "单局塔防争霸积分达到 $0",
                "单局塔防争霸积分达到 $0"
        };
    }

    private int[] tdTaskJumpIds() {
        // Valid TaskGidToGuideType IDs from GlobalType.txt:
        // 117440646 = TaskGuideType.TDGuide, 117440670 = TaskGuideType.TDEndless_Fight
        return new int[] { 117440646, 117440670, 117440670, 117440670, 117440670 };
    }

    public List<ViewTDArenaCommonTask> toTdArenaTaskViews(TDArenaState s) {
        List<ViewTDArenaCommonTask> list = new ArrayList<ViewTDArenaCommonTask>();
        int[] targets = tdTaskTargets();
        int[] scores = tdTaskScores();
        String[] descs = tdTaskDescs();
        int[] jumpIds = tdTaskJumpIds();
        for (int i = 0; i < targets.length; i++) {
            int tid = i + 1;
            TDArenaTaskEntry entry = s.taskProgress.get(tid);
            int prog = (entry != null) ? entry.prog : 0;
            if (tid == 1) prog = Math.max(prog, s.totalRuns);
            if (tid == 4 || tid == 5) prog = Math.max(prog, s.weekMaxScore);
            int cc = (entry != null) ? entry.cc : 0;
            int maxClaim = s.bpBought ? 2 : 1;
            int status;
            if (prog < targets[i]) {
                status = 0;
            } else if (cc == 0) {
                status = 1;
            } else if (cc == 1) {
                status = s.bpBought ? 5 : 4;
            } else {
                status = 2;
            }
            ViewTDArenaCommonTask t = new ViewTDArenaCommonTask();
            t.id = Integer.valueOf(tid);
            t.type = Integer.valueOf(31050 + tid);
            t.target = Integer.valueOf(targets[i]);
            t.progress = Integer.valueOf(Math.min(prog, targets[i]));
            t.status = Integer.valueOf(status);
            t.jumpId = Integer.valueOf(jumpIds[i]);
            t.claimedCount = Integer.valueOf(cc);
            t.maxClaim = Integer.valueOf(maxClaim);
            t.desc = descs[i];
            t.score = Integer.valueOf(scores[i]);
            t.rewards = Collections.singletonList(new Reward(ITEM_SPEEDUP_5M, 0, 2 + i));
            list.add(t);
        }
        return list;
    }

    public int countTdArenaTaskTip(TDArenaState s) {
        int tip = 0;
        for (ViewTDArenaCommonTask t : toTdArenaTaskViews(s)) {
            if (t.status != null && (t.status.intValue() == 1 || t.status.intValue() == 5)) {
                tip++;
            }
        }
        return tip;
    }

    public List<ViewTDArenaTowerSkin> toTdArenaTowerSkinViews(TDArenaState s) {
        List<ViewTDArenaTowerSkin> out = new ArrayList<ViewTDArenaTowerSkin>();
        for (Map<String, Object> m : s.towerSkins) {
            ViewTDArenaTowerSkin sk = new ViewTDArenaTowerSkin();
            sk.gid = Integer.valueOf(((Number) m.get("gid")).intValue());
            sk.expireTime = Long.valueOf(((Number) m.get("e")).longValue());
            out.add(sk);
        }
        return out;
    }

    public List<ActivityRankReward> buildTdArenaRankRewards() {
        List<ActivityRankReward> list = new ArrayList<ActivityRankReward>();
        int[][] brackets = new int[][] { { 1, 1 }, { 2, 3 }, { 4, 10 }, { 11, 50 }, { 51, 100 } };
        for (int i = 0; i < brackets.length; i++) {
            ActivityRankReward rr = new ActivityRankReward();
            rr.startIndex = brackets[i][0];
            rr.endIndex = brackets[i][1];
            int scale = 5 - i;
            rr.rewards = Arrays.asList(
                    new Reward(ITEM_GOLD_MAGIC_BOX, 0, scale * 2),
                    new Reward(ITEM_RECRUIT_HIGH, 0, scale * 2),
                    new Reward(GlobalType.endlessCoin.id(), 0, scale * 200));
            list.add(rr);
        }
        return list;
    }

    public List<ViewEndlessOrdnanceShopItem> toTdOrdnanceShopItemViews(TDArenaState s) {
        List<ViewEndlessOrdnanceShopItem> out = new ArrayList<ViewEndlessOrdnanceShopItem>();
        for (OrdnanceShopSlot slot : s.shopItems) {
            ViewEndlessOrdnanceShopItem v = new ViewEndlessOrdnanceShopItem();
            v.index = Integer.valueOf(slot.index);
            v.id = Integer.valueOf(slot.id);
            v.gid = Integer.valueOf(slot.gid);
            v.level = Integer.valueOf(slot.level);
            v.leftCount = Integer.valueOf(slot.leftCount);
            v.price = Integer.valueOf(slot.price);
            v.discount = Integer.valueOf(slot.discount);
            out.add(v);
        }
        return out;
    }

    public List<ViewEndlessOrdnanceUserItem> toTdOrdnanceUserItemViews(TDArenaState s) {
        List<ViewEndlessOrdnanceUserItem> out = new ArrayList<ViewEndlessOrdnanceUserItem>();
        for (OrdnanceUserItem ui : s.userItems) {
            ViewEndlessOrdnanceUserItem v = new ViewEndlessOrdnanceUserItem();
            v.id = Integer.valueOf(ui.id);
            v.gid = Integer.valueOf(ui.gid);
            v.level = Integer.valueOf(ui.level);
            v.count = Integer.valueOf(ui.count);
            out.add(v);
        }
        return out;
    }

    public ViewTDArenaGame toTdArenaGameView(TDArenaState s) {
        ViewTDArenaGame v = new ViewTDArenaGame();
        v.wave = Integer.valueOf(Math.max(1, s.currentWave));
        v.waveDatas = buildTdArenaWaves(v.wave.intValue());
        v.entranceIndex = Arrays.asList(1, 2);
        v.money = Integer.valueOf(s.currentMoney);
        v.hp = Integer.valueOf(s.currentHp);
        v.score = Integer.valueOf(s.currentScore);
        v.towerData = parseIntListJson(s.runState.getString("t_d"));
        v.items = parseRewardTriplets(parseIntListJson(s.runState.getString("items")));
        v.bornItems = parseRewardTriplets(parseIntListJson(s.runState.getString("born_items")));
        v.rewards = generateTdWaveLootChoices();
        v.refreshRewards = generateTdWaveLootChoices();
        v.refreshRewardCost = Integer.valueOf(50);
        v.powers = Arrays.asList(1000, 1000, 1000, 1000);
        v.revived = Integer.valueOf(s.revivedInRun ? 1 : 0);
        v.reviveCount = Integer.valueOf(s.reviveCoins);
        v.sampled = Integer.valueOf(1);
        boolean claimedToday = todayUtc().equals(s.sbClaimedDate);
        v.surpriseBossHas = Integer.valueOf(claimedToday ? 0 : 1);
        v.surpriseBossWave = Integer.valueOf(s.sbWave);
        v.surpriseBossKilled = Integer.valueOf(s.sbKilled ? 1 : 0);
        v.surpriseBossClaimed = Integer.valueOf(claimedToday ? 1 : 0);
        v.towerSkins = toTdArenaTowerSkinViews(s);
        return v;
    }

    private List<Reward> parseRewardTriplets(List<Integer> triplets) {
        List<Reward> out = new ArrayList<Reward>();
        if (triplets != null) {
            for (int i = 0; i + 2 < triplets.size(); i += 3) {
                out.add(new Reward(triplets.get(i), triplets.get(i + 1), triplets.get(i + 2)));
            }
        }
        return out;
    }

    private void bumpTdTaskProgress(TDArenaState s, int taskId, int newProg, boolean accumulate) {
        TDArenaTaskEntry e = s.taskProgress.get(taskId);
        if (e == null) {
            e = new TDArenaTaskEntry();
            s.taskProgress.put(taskId, e);
        }
        if (accumulate) {
            e.prog += newProg;
        } else if (newProg > e.prog) {
            e.prog = newProg;
        }
    }

    private int computeTdArenaRankForScore(long actId, int score) {
        if (score < TD_ARENA_RANK_SCORE_LIMIT) {
            return -1;
        }
        try {
            int higher = queryInt(
                    "SELECT COUNT(*) FROM doomsday_game1.user_td_arena WHERE act_id=? AND week_max_score > ?",
                    actId, score);
            return higher + 1;
        } catch (Throwable ignored) {
            return 1;
        }
    }

    public TDArenaResult queryTdArenaUserData(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.ok = true;
            res.actId = s.actId;
            res.state = s;
            TDArenaResult rankRes = queryTdArenaRank(user, s.actId);
            res.ranks = rankRes.ranks;
            res.selfRank = rankRes.selfRank;
            res.weekRank = (rankRes.selfRank != null) ? rankRes.selfRank.rank : 0;
            res.top3 = (rankRes.ranks.size() > 3)
                    ? new ArrayList<RankRow>(rankRes.ranks.subList(0, 3))
                    : new ArrayList<RankRow>(rankRes.ranks);
            return res;
        }
    }

    public TDArenaResult startTdArenaWave(UserInfo user, long actId, boolean continueGame, List<Integer> bornItemData) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            if (continueGame && s.currentWave > 0) {
                s.currentKey = UUID.randomUUID().toString().replace("-", "");
                saveTdArenaState(s);
                res.state = s;
                res.message = "继续塔防争霸第 " + s.currentWave + " 波";
                return res;
            }
            if (s.leftChallenges <= 0) {
                res.ok = false;
                res.state = s;
                res.message = "今日塔防争霸挑战次数已用完，请先购买挑战次数";
                return res;
            }
            s.leftChallenges -= 1;
            s.currentWave = 1;
            s.currentScore = 0;
            s.currentHp = TD_ARENA_INIT_HP;
            s.currentMoney = TD_ARENA_INIT_MONEY;
            s.revivedInRun = false;
            s.sbKilled = false;
            s.sbWave = 3;
            s.currentKey = UUID.randomUUID().toString().replace("-", "");
            s.runState = new JSONObject();
            s.runState.put("t_d", "[]");
            s.runState.put("items", "[]");
            s.runState.put("born_items", bornItemData != null ? JSON.toJSONString(bornItemData) : "[]");
            s.runState.put("frameCount", 0);
            s.runState.put("opCount", 0);
            saveTdArenaState(s);
            res.state = s;
            res.message = "开启新一轮塔防争霸挑战";
            return res;
        }
    }

    public TDArenaResult finishTdArenaWave(UserInfo user, long actId, String key, String summary,
                                           boolean win, boolean hasRefresh, String checksum) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            if (s.currentWave <= 0) {
                res.ok = false;
                res.state = s;
                res.message = "当前没有进行中的塔防争霸对局";
                return res;
            }
            int waveScoreGain = s.currentWave * 150;
            int newHp = s.currentHp;
            int newMoney = s.currentMoney + 120;
            if (summary != null && !summary.trim().isEmpty()) {
                try {
                    JSONObject sum = JSON.parseObject(summary);
                    if (sum != null) {
                        if (sum.containsKey("hp")) {
                            newHp = Math.max(0, Math.min(100, sum.getIntValue("hp")));
                        }
                        if (sum.containsKey("money")) {
                            newMoney = Math.max(0, sum.getIntValue("money"));
                        }
                        if (sum.containsKey("t_d")) {
                            s.runState.put("t_d", sum.getString("t_d"));
                        }
                        if (sum.containsKey("k_d")) {
                            JSONArray kd = sum.getJSONArray("k_d");
                            int computed = 0;
                            if (kd != null) {
                                for (int i = 0; i + 1 < kd.size(); i += 2) {
                                    int mgid = kd.getIntValue(i);
                                    int mcnt = Math.max(0, kd.getIntValue(i + 1));
                                    int unit = 10;
                                    try {
                                        if (ConfigManager.getInstance() != null
                                                && ConfigManager.getInstance().getTowerDefenceMonsterConfMap() != null) {
                                            TowerDefenceMonsterConf mc = ConfigManager.getInstance()
                                                    .getTowerDefenceMonsterConfMap().get(mgid);
                                            if (mc != null && mc.getPoint() > 0) {
                                                unit = mc.getPoint();
                                            }
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                    computed += mcnt * unit;
                                }
                            }
                            if (computed > 0) {
                                waveScoreGain = Math.min(50000, computed);
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            if (hasRefresh) {
                payItemOrMojo(user, 0, 1, 50, "刷新塔防争霸波次奖励");
            }
            s.currentScore += waveScoreGain;
            if (win && s.currentWave == s.sbWave && !todayUtc().equals(s.sbClaimedDate)) {
                s.sbKilled = true;
            }
            int passedWave = win ? s.currentWave : Math.max(0, s.currentWave - 1);
            bumpTdTaskProgress(s, 2, passedWave, false);
            bumpTdTaskProgress(s, 3, passedWave, false);

            boolean isFinished = !win || s.currentWave >= TD_ARENA_MAX_WAVES;
            if (!isFinished) {
                s.currentWave += 1;
                s.currentHp = Math.max(1, newHp);
                s.currentMoney = newMoney;
                s.currentKey = UUID.randomUUID().toString().replace("-", "");
                saveTdArenaState(s);
                res.finished = false;
                res.state = s;
                res.message = "通关波次，进入第 " + s.currentWave + " 波";
                return res;
            }

            // Finalize run
            int finalScore = s.currentScore;
            int coin = Math.max(20, finalScore / 10);
            s.totalRuns += 1;
            if (finalScore > s.bestScore) s.bestScore = finalScore;
            if (finalScore > s.weekMaxScore) s.weekMaxScore = finalScore;
            bumpTdTaskProgress(s, 1, 1, true);
            bumpTdTaskProgress(s, 4, finalScore, false);
            bumpTdTaskProgress(s, 5, finalScore, false);
            s.bpScore += Math.max(20, finalScore / 20);

            List<Reward> granted = new ArrayList<Reward>();
            granted.add(new Reward(GlobalType.endlessCoin.id(), 0, coin));
            if (s.sbKilled && !todayUtc().equals(s.sbClaimedDate)) {
                s.sbClaimedDate = todayUtc();
                granted.add(new Reward(ITEM_GOLD_MAGIC_BOX, 0, 1));
            }
            s.currentWave = 0;
            s.currentScore = 0;
            s.currentKey = "";
            s.revivedInRun = false;
            saveTdArenaState(s);
            safeGiveRewards(user, granted);
            res.finished = true;
            res.coinEarned = coin;
            res.finalScore = finalScore;
            res.grantedRewards = granted;
            res.state = s;
            res.message = "塔防争霸结算完成，最终积分 " + finalScore;
            return res;
        }
    }

    public TDArenaResult reviveTdArena(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            if (s.currentWave <= 0) {
                res.ok = false;
                res.state = s;
                res.message = "本局已结束，无法复活";
                return res;
            }
            if (s.revivedInRun) {
                res.ok = false;
                res.state = s;
                res.message = "每局仅可复活 1 次";
                return res;
            }
            if (s.reviveCoins > 0) {
                s.reviveCoins -= 1;
            } else {
                String err = payItemOrMojo(user, OFFICIAL_TD_REVIVE_COIN, 1, TD_ARENA_REVIVE_MOJO_FALLBACK, "塔防争霸复活");
                if (err != null) {
                    res.ok = false;
                    res.state = s;
                    res.message = err;
                    return res;
                }
            }
            s.revivedInRun = true;
            s.currentHp = TD_ARENA_INIT_HP;
            s.currentMoney += TD_ARENA_REVIVE_BONUS_MONEY;
            s.currentKey = UUID.randomUUID().toString().replace("-", "");
            saveTdArenaState(s);
            res.state = s;
            res.message = "复活成功，已恢复满血并获得 +" + TD_ARENA_REVIVE_BONUS_MONEY + " 战斗金币";
            return res;
        }
    }

    public TDArenaResult queryTdArenaBp(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            res.state = s;
            return res;
        }
    }

    public TDArenaResult claimTdArenaBpReward(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            List<Reward> granted = new ArrayList<Reward>();
            for (int i = 0; i < TD_ARENA_BP_POINTS.length; i++) {
                if (s.bpScore < TD_ARENA_BP_POINTS[i]) {
                    continue;
                }
                long bit = 1L << i;
                if ((s.bpFreeMask & bit) == 0L) {
                    s.bpFreeMask |= bit;
                    granted.add(new Reward(ITEM_RESOURCE_BOX, 0, i + 2));
                }
                if (s.bpBought && (s.bpPaidMask & bit) == 0L) {
                    s.bpPaidMask |= bit;
                    granted.add(new Reward(ITEM_RECRUIT_HIGH, 0, 1 + (i / 3)));
                    granted.add(new Reward(ITEM_ORE_BOX, 0, 2));
                }
            }
            int extra = computeTdArenaBpExtraAvailable(s);
            if (extra > 0) {
                s.bpExtraClaimed += extra;
                granted.add(new Reward(ITEM_LUCKY_CHEST, 0, extra));
            }
            if (granted.isEmpty()) {
                res.ok = false;
                res.state = s;
                res.message = "当前没有可领取的塔防战令奖励";
                return res;
            }
            saveTdArenaState(s);
            List<Reward> combined = Reward.getCombineRewards(granted);
            safeGiveRewards(user, combined);
            res.state = s;
            res.grantedRewards = combined;
            res.message = "一键领取塔防争霸战令奖励成功";
            return res;
        }
    }

    public TDArenaResult queryTdArenaTask(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            res.state = s;
            return res;
        }
    }

    public TDArenaResult claimTdArenaTaskReward(UserInfo user, long actId, int taskId) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            int[] targets = tdTaskTargets();
            int[] scores = tdTaskScores();
            if (taskId < 1 || taskId > targets.length) {
                res.ok = false;
                res.state = s;
                res.message = "无效的塔防任务ID: " + taskId;
                return res;
            }
            int idx = taskId - 1;
            List<ViewTDArenaCommonTask> views = toTdArenaTaskViews(s);
            ViewTDArenaCommonTask tv = views.get(idx);
            int st = (tv.status != null) ? tv.status.intValue() : 0;
            if (st != 1 && st != 5) {
                res.ok = false;
                res.state = s;
                res.message = (st == 4) ? "需解锁塔防争霸高级战令后继续领取" : "该任务暂不可领取";
                return res;
            }
            TDArenaTaskEntry entry = s.taskProgress.get(taskId);
            if (entry == null) {
                entry = new TDArenaTaskEntry();
                entry.prog = targets[idx];
                s.taskProgress.put(taskId, entry);
            }
            entry.cc += 1;
            int bonus = scores[idx];
            s.bpScore += bonus;
            List<Reward> rewards = Collections.singletonList(new Reward(ITEM_SPEEDUP_5M, 0, 2 + idx));
            saveTdArenaState(s);
            safeGiveRewards(user, rewards);
            res.state = s;
            res.claimedTaskId = taskId;
            res.addedBpScore = bonus;
            res.grantedRewards = rewards;
            res.message = "领取塔防争霸任务奖励成功，战令积分 +" + bonus;
            return res;
        }
    }

    public TDArenaResult queryTdArenaOrdnanceShop(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            res.state = s;
            return res;
        }
    }

    public TDArenaResult refreshTdArenaOrdnanceShop(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            int cost = Math.min(200, 50 + s.shopRefreshCount * 25);
            String err = payItemOrMojo(user, 0, 1, cost, "刷新塔防争霸军械库");
            if (err != null) {
                res.ok = false;
                res.state = s;
                res.message = err;
                return res;
            }
            s.shopRefreshCount += 1;
            s.shopItems = generateDefaultOrdnanceShopSlots();
            saveTdArenaState(s);
            res.state = s;
            res.message = "刷新军械库成功";
            return res;
        }
    }

    public TDArenaResult buyTdArenaOrdnanceShop(UserInfo user, long actId, int index) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            OrdnanceShopSlot target = null;
            for (OrdnanceShopSlot slot : s.shopItems) {
                if (slot.index == index) {
                    target = slot;
                    break;
                }
            }
            if (target == null) {
                res.ok = false;
                res.state = s;
                res.message = "无效的军械库商品槽位: " + index;
                return res;
            }
            if (target.leftCount <= 0) {
                res.ok = false;
                res.state = s;
                res.message = "该军械商品已售罄";
                return res;
            }
            String err = payItemOrMojo(user, 0, 1, target.price, "购买塔防军械库道具");
            if (err != null) {
                res.ok = false;
                res.state = s;
                res.message = err;
                return res;
            }
            target.leftCount -= 1;
            OrdnanceUserItem owned = null;
            for (OrdnanceUserItem ui : s.userItems) {
                if (ui.gid == target.gid && ui.level == target.level) {
                    owned = ui;
                    break;
                }
            }
            if (owned == null) {
                owned = new OrdnanceUserItem();
                owned.id = target.id;
                owned.gid = target.gid;
                owned.level = target.level;
                owned.count = 1;
                s.userItems.add(owned);
            } else {
                owned.count += 1;
            }
            saveTdArenaState(s);
            res.state = s;
            res.message = "购买军械库道具成功";
            return res;
        }
    }

    public TDArenaResult buyTdArenaChallenge(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            int idx = Math.min(s.buyCursor, TD_ARENA_CHALLENGE_COST_TYPES.length - 1);
            int type = TD_ARENA_CHALLENGE_COST_TYPES[idx];
            int amount = TD_ARENA_CHALLENGE_COST_AMOUNTS[idx];
            if (type == 2 && amount > 0) {
                String err = payItemOrMojo(user, 0, 1, amount, "购买塔防争霸挑战次数");
                if (err != null) {
                    res.ok = false;
                    res.state = s;
                    res.message = err;
                    return res;
                }
            }
            s.leftChallenges += 1;
            s.buyCursor += 1;
            saveTdArenaState(s);
            res.state = s;
            res.message = "购买塔防争霸挑战次数成功";
            return res;
        }
    }

    public TDArenaResult queryTdArenaRank(UserInfo user, long actId) {
        long aid = resolveTdArenaActId(actId);
        TDArenaState s = loadOrCreateTdArenaState(user.getId(), aid);
        TDArenaResult res = new TDArenaResult();
        res.actId = aid;
        res.state = s;
        List<RankRow> list = new ArrayList<RankRow>();
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT user_id, week_max_score FROM doomsday_game1.user_td_arena "
                            + "WHERE act_id=? AND week_max_score >= ? ORDER BY week_max_score DESC, updated_at ASC LIMIT 100",
                    aid, TD_ARENA_RANK_SCORE_LIMIT);
            int rank = 1;
            for (Map<String, Object> r : rows) {
                RankRow rr = new RankRow();
                rr.uid = ((Number) r.get("user_id")).longValue();
                rr.name = lookupUserName(rr.uid, null);
                rr.serverId = serverId();
                rr.rank = rank++;
                rr.score = ((Number) r.get("week_max_score")).longValue();
                list.add(rr);
                if (rr.uid == user.getId()) {
                    res.selfRank = rr;
                }
            }
        } catch (Throwable ignored) {
        }
        if (res.selfRank == null) {
            RankRow self = new RankRow();
            self.uid = user.getId();
            self.name = user.getName();
            self.serverId = serverId();
            self.rank = 0;
            self.score = s.weekMaxScore;
            res.selfRank = self;
        }
        res.ranks = list;
        return res;
    }

    public TDArenaResult uploadTdArenaFrame(UserInfo user, long actId, int wave, int hp, int money,
                                            int killTotal, int bombUsed, int score) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            int prev = s.runState.getIntValue("frameCount");
            s.runState.put("frameCount", prev + 1);
            s.runState.put("lastFrameWave", wave);
            s.runState.put("lastFrameScore", score);
            s.runState.put("lastBombUsed", bombUsed);
            saveTdArenaState(s);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            res.state = s;
            res.message = "战帧已记录";
            return res;
        }
    }

    public TDArenaResult uploadTdArenaOp(UserInfo user, long actId, int wave, String op, int towerType, int level) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            int prev = s.runState.getIntValue("opCount");
            s.runState.put("opCount", prev + 1);
            s.runState.put("lastOp", op != null ? op : "");
            s.runState.put("lastOpWave", wave);
            saveTdArenaState(s);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            res.state = s;
            res.message = "操作日志已记录";
            return res;
        }
    }

    public TDArenaResult queryTdArenaPredictRank(UserInfo user, long actId, int score) {
        long aid = resolveTdArenaActId(actId);
        TDArenaState s = loadOrCreateTdArenaState(user.getId(), aid);
        TDArenaResult res = new TDArenaResult();
        res.actId = aid;
        res.state = s;
        res.predictRank = computeTdArenaRankForScore(aid, score);
        return res;
    }

    public TDArenaResult unlockTdArenaBp(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            TDArenaState s = loadOrCreateTdArenaState(user.getId(), actId);
            TDArenaResult res = new TDArenaResult();
            res.actId = s.actId;
            if (s.bpBought) {
                res.ok = false;
                res.state = s;
                res.message = "塔防争霸高级战令已解锁";
                return res;
            }
            String err = payItemOrMojo(user, 0, 1, TD_ARENA_BP_UNLOCK_MOJO, "解锁塔防争霸高级战令");
            if (err != null) {
                res.ok = false;
                res.state = s;
                res.message = err;
                return res;
            }
            s.bpBought = true;
            saveTdArenaState(s);
            res.state = s;
            res.message = "成功解锁塔防争霸高级战令";
            return res;
        }
    }

    public int getTdArenaBpUnclaimedGachaCount(TDArenaState s) {
        return computeTdArenaBpExtraAvailable(s);
    }

    public List<Reward> buildTdArenaBpGachaRewards() {
        return Arrays.asList(new Reward(ITEM_LUCKY_CHEST, 0, 1), new Reward(ITEM_SPEEDUP_5M, 1, 1));
    }

    public List<Reward> buildTdArenaBpSpecialTop() {
        return Collections.singletonList(new Reward(ITEM_GOLD_MAGIC_BOX, 0, 5));
    }

    public List<Reward> buildTdArenaBpSpecialIcon() {
        return Arrays.asList(new Reward(ITEM_RECRUIT_HIGH, 0, 5), new Reward(ITEM_TITAN_ALLOY, 0, 3));
    }

    public List<Reward> buildTdArenaBpTaskDouble() {
        return Collections.singletonList(new Reward(ITEM_SPEEDUP_5M, 1, 5));
    }

    public Map<String, Object> packTDArena(TDArenaResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("weekRank", r.weekRank);
        m.put("predictRank", r.predictRank);
        m.put("finished", r.finished);
        m.put("coinEarned", r.coinEarned);
        m.put("finalScore", r.finalScore);
        m.put("addedBpScore", r.addedBpScore);
        m.put("claimedTaskId", r.claimedTaskId);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        m.put("ranks", packRankRows(r.ranks));
        if (r.selfRank != null) {
            m.put("selfRank", packRankRow(r.selfRank));
        }
        m.put("top3", packRankRows(r.top3));
        if (r.state != null) {
            TDArenaState s = r.state;
            m.put("bestScore", s.bestScore);
            m.put("weekMaxScore", s.weekMaxScore);
            m.put("lastWeekRank", s.lastWeekRank);
            m.put("lastWeekScore", s.lastWeekScore);
            m.put("currentWave", s.currentWave);
            m.put("currentScore", s.currentScore);
            m.put("currentHp", s.currentHp);
            m.put("currentMoney", s.currentMoney);
            m.put("currentKey", s.currentKey);
            m.put("revivedInRun", s.revivedInRun);
            m.put("reviveCoins", s.reviveCoins);
            m.put("leftChallenges", s.leftChallenges);
            m.put("buyCursor", s.buyCursor);
            m.put("totalRuns", s.totalRuns);
            m.put("sbClaimedToday", todayUtc().equals(s.sbClaimedDate));
            m.put("sbKilled", s.sbKilled);
            m.put("bpBought", s.bpBought);
            m.put("bpScore", s.bpScore);
            m.put("bpTip", countTdArenaBpTip(s));
            m.put("taskTip", countTdArenaTaskTip(s));
            m.put("bpExtraAvailable", computeTdArenaBpExtraAvailable(s));
            m.put("shopRefreshCount", s.shopRefreshCount);
            m.put("shopNextRefreshTime", s.shopNextRefreshTime);
            List<Map<String, Object>> sItems = new ArrayList<Map<String, Object>>();
            for (OrdnanceShopSlot slot : s.shopItems) {
                Map<String, Object> sm = new LinkedHashMap<String, Object>();
                sm.put("index", slot.index);
                sm.put("id", slot.id);
                sm.put("gid", slot.gid);
                sm.put("level", slot.level);
                sm.put("leftCount", slot.leftCount);
                sm.put("price", slot.price);
                sm.put("discount", slot.discount);
                sItems.add(sm);
            }
            m.put("shopItems", sItems);
            List<Map<String, Object>> uItems = new ArrayList<Map<String, Object>>();
            for (OrdnanceUserItem ui : s.userItems) {
                Map<String, Object> um = new LinkedHashMap<String, Object>();
                um.put("id", ui.id);
                um.put("gid", ui.gid);
                um.put("level", ui.level);
                um.put("count", ui.count);
                uItems.add(um);
            }
            m.put("userItems", uItems);
            m.put("frameCount", s.runState != null ? s.runState.getIntValue("frameCount") : 0);
            m.put("opCount", s.runState != null ? s.runState.getIntValue("opCount") : 0);
        }
        return m;
    }
}
