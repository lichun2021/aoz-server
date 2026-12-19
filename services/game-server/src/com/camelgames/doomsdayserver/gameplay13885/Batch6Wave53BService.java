package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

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
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarBpReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarBpScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarConstant;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarEmoji;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarEvaluate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarKillPoints;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarMapCoordinate;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarMapDomain;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarMapLevel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarMapRoad;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarNeutral;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarPayStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarStage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarUserLadderReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWarUserReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWAward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWCampWarGoal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWChat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWChatSender;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWFighterState;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWInviteRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWMapMarchTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWMapNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWNpcTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWPlayerPower;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWPvpRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWSchedule;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWScheduleSlot;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWTeamMember;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWTitanState;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ViewMWCommonTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankUserInfo;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.3B Service: 3094 MatchWar / MW (绝境战场).
 *
 * Single source of truth shared by:
 *   - Official MessagePack RPC Handler: Batch6Wave53BHandler (all 61 actions: 930500-930570)
 *   - Static Conf Builder for Conf.java / ConfigManager.java: getMatchWarConf() -> Conf.mw_conf
 *   - HybridCLR / HTTP JSON Bridge Servlet: Gameplay13885Servlet (packMatchWar)
 *
 * Persistence table: doomsday_game1.user_match_war (migration V022).
 */
public class Batch6Wave53BService {

    // ==================== Default Activity & Gameplay Constants ====================
    public static final long DEFAULT_MW_ACT_ID = 3094001L;
    public static final int MW_SEASON_ID = 1;
    public static final int MW_ROUND_ID = 1;
    public static final int MW_JOIN_CITY_LV = 1;
    public static final int MW_WARRIOR_MAX = 50000;
    public static final int MW_ZOMBIE_MAX = 10000;
    public static final int MW_TEAM_LIMIT = 3;
    public static final int MW_END_SCORE = 10000;
    public static final int MW_END_SCORE_EFFECT = 8000;
    public static final int MW_FIGHT_MINUTES = 20;
    public static final int MW_PREPARE_SECONDS = 15;
    public static final int MW_CENTER_UNLOCK_SECONDS = 60;
    public static final int MW_MARCH_SECONDS = 4;
    public static final int MW_SPY_PRICE = 20;
    public static final int MW_SPY_DURATION_SEC = 300;
    public static final int MW_BP_MAX_LEVEL = 15;
    public static final int MW_BP_SCORE_STEP = 100;
    public static final int MW_BP_SCORE_PRICE = 1; // 1 Mojo per BP score point
    public static final int MW_MAX_RECORDS = 20;
    public static final int MW_MAX_CHAT_HISTORY = 30;
    public static final long MW_SELF_BASE_NODE_ID = 1L;
    public static final long MW_ENEMY_BASE_NODE_ID = 2L;
    public static final int MW_AUTO_MATCH_DELAY_MS = 3000; // Auto-match into active battle after 3s in queue

    // Troop states matching MW_TroopData.lua
    public static final int TROOP_STATE_NO_ARMY = 0;
    public static final int TROOP_STATE_IN_MARCH = 1;
    public static final int TROOP_STATE_IN_NODE = 2;
    public static final int TROOP_STATE_IN_BATTLE = 3;
    public static final int TROOP_STATE_WAIT_END = 4;
    public static final int TROOP_STATE_WAIT_ATTACK = 5;

    // ==================== Verified conf/item.xml GIDs (0-based data levels) ====================
    public static final int ITEM_RESOURCE_BOX = 67240142;      // xml level 1..4 -> dl 0..3
    public static final int ITEM_SPEEDUP_5M = 67240022;        // xml level 1..4 -> dl 0..3
    public static final int ITEM_HEAL_SPEEDUP = 67240050;      // xml level 1..4 -> dl 0..3
    public static final int ITEM_RECRUIT_NORMAL = 67240178;    // xml level 1 -> dl 0
    public static final int ITEM_RECRUIT_HIGH = 67240179;      // xml level 1 -> dl 0
    public static final int ITEM_LUCKY_CHEST = 67240195;       // xml level 1 -> dl 0
    public static final int ITEM_GOLD_MAGIC_BOX = 67240220;    // xml level 1..3 -> dl 0..2
    public static final int ITEM_HERO_EXP = 67240177;          // xml level 1..3 -> dl 0..2
    public static final int ITEM_ORE_BOX = 67240191;           // xml level 1..7 -> dl 0..6
    public static final int ITEM_PERIPHERAL_BOX = 67240205;    // xml level 1..6 -> dl 0..5
    public static final int ITEM_TITAN_ALLOY = 67240368;       // xml level 1 -> dl 0
    public static final int ITEM_MAT_CHEST = 67436553;         // xml level 1 -> dl 0
    public static final int ITEM_BLUEPRINT_A = 67240211;       // xml level 1 -> dl 0
    public static final int ITEM_BLUEPRINT_S = 67240214;       // xml level 1 -> dl 0
    public static final int ITEM_COLLECTION_NORMAL = 67240466; // xml level 0 -> dl 0
    public static final int ITEM_COLLECTION_HIGH = 67240467;   // xml level 0 -> dl 0

    // Official MatchWar gameplay item GIDs (tracked in user_match_war; NOT granted via RewardService unless in item.xml)
    public static final int MW_COIN_GID = 67240504;
    public static final int MW_ITEM_LINEUP_EXPANSION = 603979778;
    public static final int MW_ITEM_ELECTROMAGNETIC = 603979779;
    public static final int MW_ITEM_ATOMIC_BREATH = 603979780;
    public static final int MW_ITEM_NODE_STRENGTHEN = 603979781;
    public static final int MW_ITEM_NODE_WEAKEN = 603979782;
    public static final int MW_ITEM_DAMAGE_AMP = 603979783;
    public static final int[] MW_ALL_ITEM_GIDS = new int[] {
            MW_ITEM_LINEUP_EXPANSION, MW_ITEM_ELECTROMAGNETIC, MW_ITEM_ATOMIC_BREATH,
            MW_ITEM_NODE_STRENGTHEN, MW_ITEM_NODE_WEAKEN, MW_ITEM_DAMAGE_AMP
    };

    // Verified conf/warrior.xml GIDs
    public static final int WARRIOR_BRAVE_LV1 = 33619971;
    public static final int WARRIOR_GUNNER_LV1 = 33619982;
    public static final int WARRIOR_BRAVE_LV3 = 33619972;
    public static final int WARRIOR_GUNNER_LV3 = 33619983;

    // Official MatchWar personal task GIDs verified from string_zh_cn.txt:16964-16966
    public static final int MW_TASK_GID_SCORE = 117440798; // 本轮战斗累积获得$0战斗积分($1/$0)
    public static final int MW_TASK_GID_JOIN = 117440799;  // 本轮参与$0次绝境战场活动($1/$0)
    public static final int MW_TASK_GID_WIN = 117440800;   // 本轮所在队伍赢得$0次胜利($1/$0)

    // 6 Personal Task Definitions: {id, taskGid, type, target}
    // type: 1=join match, 2=win match, 3=battle score
    private static final int[][] MW_TASK_SPECS = new int[][] {
            { 1, MW_TASK_GID_JOIN,  1, 1    },
            { 2, MW_TASK_GID_JOIN,  1, 3    },
            { 3, MW_TASK_GID_WIN,   2, 1    },
            { 4, MW_TASK_GID_WIN,   2, 3    },
            { 5, MW_TASK_GID_SCORE, 3, 2000 },
            { 6, MW_TASK_GID_SCORE, 3, 6000 }
    };

    // 6 Payment Milestone Thresholds (stageId 1..6; stage 1 is FREE!)
    public static final int[] MW_PAY_MILESTONE_POINTS = new int[] { 0, 100, 300, 600, 1200, 2500 };

    // 5 Battle Stage Goals (goal index 1..5)
    public static final int[] MW_STAGE_GOAL_THRESHOLDS = new int[] { 500, 1500, 3000, 5000, 8000 };

    // 21 Ladder Rank Tiers: {stageId, bigRank(1..7), stars(1..3), minScore, maxScore, emojiReward}
    private static final int[][] MW_LADDER_TIERS = new int[][] {
            {  1, 1, 1,    0,    199, 0 },
            {  2, 1, 2,  200,    399, 0 },
            {  3, 1, 3,  400,    599, 0 },
            {  4, 2, 1,  600,    799, 0 },
            {  5, 2, 2,  800,    999, 0 },
            {  6, 2, 3, 1000,   1199, 3 }, // Unlocks Emoji 3
            {  7, 3, 1, 1200,   1399, 0 },
            {  8, 3, 2, 1400,   1599, 0 },
            {  9, 3, 3, 1600,   1799, 0 },
            { 10, 4, 1, 1800,   1999, 0 },
            { 11, 4, 2, 2000,   2199, 0 },
            { 12, 4, 3, 2200,   2399, 4 }, // Unlocks Emoji 4
            { 13, 5, 1, 2400,   2699, 0 },
            { 14, 5, 2, 2700,   2999, 0 },
            { 15, 5, 3, 3000,   3299, 0 },
            { 16, 6, 1, 3300,   3699, 0 },
            { 17, 6, 2, 3700,   4099, 0 },
            { 18, 6, 3, 4100,   4499, 0 },
            { 19, 7, 1, 4500,   4999, 0 },
            { 20, 7, 2, 5000,   5999, 0 },
            { 21, 7, 3, 6000, 999999, 0 }
    };

    // 9-Node Symmetric Arena Graph: {nodeId, type(1=normal,3=base), level(0..3), x, y, baseScore, defaultOwner(1=blue,2=red,0=neutral)}
    // NOTE: In mapCoordinates list we place node 2 LAST so MW_Data:IsMyCampLeft() (alliNodeId ~= nodeList[#nodeList].id) works accurately!
    private static final int[][] MW_MAP_NODE_SPECS = new int[][] {
            { 1, 3, 0, -6,  0,   0, 1 }, // Blue Base (Self Camp)
            { 3, 1, 1, -3,  2, 100, 1 }, // Blue Outpost North
            { 4, 1, 1, -3, -2, 100, 1 }, // Blue Outpost South
            { 5, 1, 2,  0,  3, 200, 0 }, // Pulse Turret North (ID=5)
            { 6, 1, 2,  0, -3, 200, 0 }, // Pulse Turret South (ID=6)
            { 7, 1, 3,  0,  0, 500, 0 }, // Central Control Tower (Lv.3)
            { 8, 1, 1,  3,  2, 100, 2 }, // Red Outpost North
            { 9, 1, 1,  3, -2, 100, 2 }, // Red Outpost South
            { 2, 3, 0,  6,  0,   0, 2 }  // Red Base (Enemy Camp) - MUST stay last!
    };
    private static final String[] MW_MAP_NODE_NAMES = new String[] {
            "A0", "A1", "A2", "P1", "P2", "C1", "B1", "B2", "B0"
    };
    private static final int[][] MW_MAP_ROAD_SPECS = new int[][] {
            {  1, 1, 3 }, {  2, 1, 4 },
            {  3, 3, 5 }, {  4, 3, 7 },
            {  5, 4, 6 }, {  6, 4, 7 },
            {  7, 5, 7 }, {  8, 6, 7 },
            {  9, 5, 8 }, { 10, 7, 8 },
            { 11, 6, 9 }, { 12, 7, 9 },
            { 13, 8, 2 }, { 14, 9, 2 }
    };

    // Simulated players for teammates, search results, invitations, and rankings (all comma-separated flags!)
    private static final long[] MW_SIM_UIDS = new long[] {
            9701001L, 9701002L, 9701003L, 9701004L, 9701005L, 9701006L, 9701007L, 9701008L
    };
    private static final String[] MW_SIM_NAMES = new String[] {
            "Nova_Striker", "Valkyrie_Zero", "Iron_Warden", "Phantom_Ace",
            "Solar_Knight", "Frost_Sniper", "Crimson_Wolf", "Titan_Forge"
    };
    private static final String[] MW_SIM_ALLI_SHORTS = new String[] {
            "AEG", "VAL", "IRN", "PHT", "SLR", "FRS", "CRM", "TTN"
    };
    private static final String[] MW_SIM_ALLI_NAMES = new String[] {
            "Aegis Vanguard", "Valkyrie Order", "Iron Citadel", "Phantom Corps",
            "Solar Dominion", "Frost Guard", "Crimson Legion", "Titan Syndicate"
    };
    private static final String[] MW_SIM_FLAGS = new String[] {
            "1,1,1", "2,1,1", "3,2,1", "4,1,2", "5,3,1", "6,2,2", "2,4,1", "3,5,2"
    };
    private static final int[] MW_SIM_POWERS = new int[] {
            8800000, 8100000, 7450000, 6900000, 6350000, 5800000, 5300000, 4800000
    };
    private static final int[] MW_SIM_POWER_SCORES = new int[] {
            7200, 6850, 6600, 6400, 6100, 5850, 5600, 5300
    };
    private static final int[] MW_SIM_LADDER_SCORES = new int[] {
            4850, 3920, 3150, 2580, 1940, 1480, 1120, 860
    };
    private static final int[] MW_SIM_BATTLE_SCORES = new int[] {
            5400, 4650, 4100, 3450, 2950, 2400, 1850, 1400
    };

    // CRITICAL STATIC INIT ORDER: `instance` MUST stay BELOW ALL static final constants!
    public static final Batch6Wave53BService instance = new Batch6Wave53BService();

    private final ConcurrentHashMap<Long, Integer> mwInspireCountMap = new ConcurrentHashMap<Long, Integer>();

    public int getMatchWarInspireCount(long userId) {
        Integer v = mwInspireCountMap.get(Long.valueOf(userId));
        return (v != null) ? v.intValue() : 0;
    }

    public int inspireMatchWar(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, actId);
            int cur = getMatchWarInspireCount(user.getId());
            int next = Math.min(10, cur + 1);
            mwInspireCountMap.put(Long.valueOf(user.getId()), Integer.valueOf(next));
            if (next > cur) {
                s.battleScore += 100L;
                saveState(s);
            }
            return next;
        }
    }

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

    private Object lockFor(long userId) {
        return Batch2GameplayService.instance.lockFor(userId);
    }

    public static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    public static long nowMs() {
        return System.currentTimeMillis();
    }

    public static int serverId() {
        try {
            return ConstantConfig.server_id > 0 ? ConstantConfig.server_id : 1;
        } catch (Throwable ignored) {
            return 1;
        }
    }

    // TINYINT(1)-safe JDBC conversion helpers (ZERO raw (Number) casts!)
    public static boolean asBool(Object v) {
        if (v == null) return false;
        if (v instanceof Boolean) return ((Boolean) v).booleanValue();
        if (v instanceof Number) return ((Number) v).intValue() != 0;
        String s = String.valueOf(v).trim();
        return "1".equals(s) || "true".equalsIgnoreCase(s);
    }

    public static int asInt(Object v) {
        if (v == null) return 0;
        if (v instanceof Number) return ((Number) v).intValue();
        if (v instanceof Boolean) return ((Boolean) v).booleanValue() ? 1 : 0;
        try {
            return Integer.parseInt(String.valueOf(v).trim());
        } catch (Exception ignored) {
            return 0;
        }
    }

    public static long asLong(Object v) {
        if (v == null) return 0L;
        if (v instanceof Number) return ((Number) v).longValue();
        if (v instanceof Boolean) return ((Boolean) v).booleanValue() ? 1L : 0L;
        try {
            return Long.parseLong(String.valueOf(v).trim());
        } catch (Exception ignored) {
            return 0L;
        }
    }

    public static String asStr(Object v, String defVal) {
        if (v == null) return defVal;
        String s = String.valueOf(v);
        return s.isEmpty() ? defVal : s;
    }

    public static String normalizeCommaFlag(String flag) {
        if (flag == null || flag.trim().isEmpty()) return "1,1,1";
        String f = flag.trim().replace('_', ',');
        if (!f.contains(",")) return "1,1,1";
        return f;
    }

    private static boolean isCurrencyGid(int gid) {
        return gid == GlobalType.mojo.id()
                || gid == GlobalType.freeMojo.id()
                || gid == GlobalType.food.id()
                || gid == GlobalType.oil.id()
                || gid == GlobalType.iron.id()
                || gid == GlobalType.rareEarth.id();
    }

    private static boolean isItemRegistered(int itemGid) {
        if (itemGid <= 0) return false;
        try {
            return ConfigManager.getInstance() != null
                    && ConfigManager.getInstance().getItemConfMap() != null
                    && ConfigManager.getInstance().getItemConfMap().containsKey(itemGid);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isRewardValidForService(Reward r) {
        if (r == null || r.getId() <= 0 || r.getCount() <= 0) return false;
        if (isCurrencyGid(r.getId())) return true;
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
        if (user == null || rewards == null || rewards.isEmpty()) return;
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

    private int getTotalOwnedItemCount(long userId, int itemGid) {
        if (ItemService.instance == null || itemGid <= 0) return 0;
        try {
            List<ItemInfo> items = ItemService.instance.getItems(userId, itemGid);
            if (items == null || items.isEmpty()) return 0;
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

    private boolean tryPayMojo(UserInfo user, int mojoCost) {
        if (mojoCost <= 0) return true;
        if (user == null) return false;
        if (user.getMojoAndFreeMojo() < mojoCost) return false;
        if (RewardService.getInstance() != null) {
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojoCost);
        }
        return true;
    }

    private String lookupUserName(long uid, String fallback) {
        if (fallback != null && !fallback.isEmpty()) return fallback;
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT name FROM doomsday_game1.user_info WHERE id=? LIMIT 1", uid);
            if (rows != null && !rows.isEmpty() && rows.get(0).get("name") != null) {
                String n = asStr(rows.get(0).get("name"), "");
                if (!n.isEmpty()) return n;
            }
        } catch (Throwable ignored) {
        }
        return "Commander#" + uid;
    }

    public static class AllianceIdentity {
        public long allianceId;
        public String name;
        public String shortName;
        public String flag; // ALWAYS comma-separated e.g. "1,1,1"
        public int serverId;
        public long power;
        public int memberCount;
    }

    public AllianceIdentity resolveUserAlliance(UserInfo user) {
        AllianceIdentity id = new AllianceIdentity();
        id.serverId = serverId();
        id.flag = "1,1,1";
        id.power = 55000000L;
        id.memberCount = 32;
        long realAid = (user != null && user.hasAlliance()) ? user.getAllianceId() : 0L;
        if (realAid > 0L) {
            id.allianceId = realAid;
            try {
                if (WorldAllianceManager.getInstance() != null) {
                    WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(realAid);
                    if (wa != null) {
                        id.name = (wa.getName() != null && !wa.getName().isEmpty()) ? wa.getName() : ("Alliance#" + realAid);
                        id.shortName = (wa.getShortName() != null && !wa.getShortName().isEmpty()) ? wa.getShortName() : "ALY";
                        id.flag = normalizeCommaFlag(wa.getFlag());
                        id.power = wa.getPower() > 0L ? wa.getPower() : 55000000L;
                        id.memberCount = wa.getMemberCount() > 0 ? wa.getMemberCount() : 32;
                        return id;
                    }
                }
            } catch (Throwable ignored) {
            }
            id.name = "Alliance#" + realAid;
            id.shortName = "ALY";
            return id;
        }
        long uid = (user != null) ? user.getId() : 1L;
        id.allianceId = 820000L + (uid % 100000L);
        id.name = "Aegis Vanguard";
        id.shortName = "AEG";
        return id;
    }

    // ==================== Collection & JSON Helpers ====================

    public static Map<Integer, Integer> defaultMirrorArmy() {
        Map<Integer, Integer> m = new LinkedHashMap<Integer, Integer>();
        m.put(WARRIOR_BRAVE_LV1, 800);
        m.put(WARRIOR_GUNNER_LV1, 800);
        m.put(WARRIOR_BRAVE_LV3, 400);
        m.put(WARRIOR_GUNNER_LV3, 400);
        return m;
    }

    public static List<Integer> defaultTechAttrs() {
        return new ArrayList<Integer>(Arrays.asList(
                50397213, 350, 50397214, 320, 50397215, 340,
                50397216, 310, 50397217, 380, 50397218, 300,
                50397254, 420, 50397255, 390, 50397279, 280));
    }

    public static List<Integer> soldierMapToFlatList(Map<Integer, Integer> map) {
        List<Integer> out = new ArrayList<Integer>();
        if (map != null) {
            for (Map.Entry<Integer, Integer> e : map.entrySet()) {
                if (e.getKey() != null && e.getValue() != null && e.getValue().intValue() > 0) {
                    out.add(e.getKey());
                    out.add(e.getValue());
                }
            }
        }
        return out;
    }

    public static Map<Integer, Integer> flatListToSoldierMap(List<Integer> flat) {
        Map<Integer, Integer> map = new LinkedHashMap<Integer, Integer>();
        if (flat != null) {
            for (int i = 0; i + 1 < flat.size(); i += 2) {
                Integer gid = flat.get(i);
                Integer cnt = flat.get(i + 1);
                if (gid != null && cnt != null && gid.intValue() > 0 && cnt.intValue() > 0) {
                    int prev = map.containsKey(gid) ? map.get(gid).intValue() : 0;
                    map.put(gid, prev + cnt.intValue());
                }
            }
        }
        return map;
    }

    public static int sumSoldierCount(Map<Integer, Integer> map) {
        int total = 0;
        if (map != null) {
            for (Integer v : map.values()) {
                if (v != null && v.intValue() > 0) total += v.intValue();
            }
        }
        return total;
    }

    private static Map<Integer, Integer> parseIntIntMapJson(String json) {
        Map<Integer, Integer> out = new LinkedHashMap<Integer, Integer>();
        if (json == null || json.trim().isEmpty()) return out;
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

    private static List<Integer> parseIntListJson(String json) {
        List<Integer> out = new ArrayList<Integer>();
        if (json == null || json.trim().isEmpty()) return out;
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

    private static JSONArray parseJsonArray(String json) {
        if (json == null || json.trim().isEmpty()) return new JSONArray();
        try {
            JSONArray arr = JSON.parseArray(json);
            return arr != null ? arr : new JSONArray();
        } catch (Exception ignored) {
            return new JSONArray();
        }
    }

    private static String toKeyMapJson(Map<?, ?> map) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        if (map != null) {
            for (Map.Entry<?, ?> e : map.entrySet()) {
                out.put(String.valueOf(e.getKey()), e.getValue());
            }
        }
        return JSON.toJSONString(out);
    }

    private static Map<String, Integer> toStringKeyIntMap(Map<Integer, Integer> src) {
        Map<String, Integer> out = new LinkedHashMap<String, Integer>();
        if (src != null) {
            for (Map.Entry<Integer, Integer> e : src.entrySet()) {
                out.put(String.valueOf(e.getKey()), e.getValue());
            }
        }
        return out;
    }

    private static List<Map<String, Object>> packRewards(List<Reward> rewards) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        if (rewards != null) {
            for (Reward r : rewards) {
                if (r == null) continue;
                Map<String, Object> m = new LinkedHashMap<String, Object>();
                m.put("gid", r.getId());
                m.put("level", r.getLevel());
                m.put("count", r.getCount());
                list.add(m);
            }
        }
        return list;
    }

    // ==================== State & Result Containers ====================

    public static class MatchWarState {
        public long userId;
        public long actId;
        public int seasonId = MW_SEASON_ID;
        public int roundId = MW_ROUND_ID;
        public int ladderScore = 1250;
        public int maxLadderScore = 1250;
        public int powerScore = 6500;
        public int winCount = 2;
        public int matchCount = 3;
        public long battleScore = 3600L;
        public Map<Integer, Integer> preSoldiers = new LinkedHashMap<Integer, Integer>();
        public long preFighterId = 0L;
        public Map<Integer, Integer> battleSoldiers = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> battleWounded = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> battleTreatment = new LinkedHashMap<Integer, Integer>();
        public long treatmentEndTime = 0L;
        public long battleFighterId = 0L;
        public long troopNodeId = MW_SELF_BASE_NODE_ID;
        public long troopFromNodeId = MW_SELF_BASE_NODE_ID;
        public int troopState = TROOP_STATE_IN_NODE;
        public long troopMarchEndTime = 0L;
        public int troopMarchTotalSec = 0;
        public boolean troopWithdraw = false;
        public List<Integer> troopItems = new ArrayList<Integer>();
        public int backHomeCount = 0;
        public boolean pvpInQueue = false;
        public long pvpQueueEnterMs = 0L;
        public long pvpTeamId = 0L;
        public boolean pvpIsLeader = false;
        public boolean pvpTeamMatching = false;
        public JSONArray pvpTeamMembers = new JSONArray();
        public boolean hasWar = false;
        public boolean joinedWar = false;
        public long currentWarId = 0L;
        public long warStartTime = 0L;
        public long warEndTime = 0L;
        public boolean autoMarching = false;
        public long autoMarchEnterMs = 0L;
        public long autoMarchTotalMs = 0L;
        public JSONArray invites = new JSONArray();
        public boolean hasUnreadInvite = true;
        public JSONArray pvpRecords = new JSONArray();
        public int bpScore = 450;
        public int bpBuyScore = 0;
        public int bpMatchScore = 200;
        public int bpFightScore = 250;
        public boolean bpUnlocked = true;
        public long bpFreeClaimedMask = 0L;
        public long bpPaidClaimedMask = 0L;
        public long seasonClaimedMask = 0L;
        public Map<Integer, Integer> taskProgress = new LinkedHashMap<Integer, Integer>();
        public int taskClaimedMask = 0;
        public int payMileScore = 300;
        public int payMileClaimedMask = 0;
        public int stageGoalClaimedMask = 0;
        public int coins = 500;
        public Map<Integer, Integer> itemBag = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> itemBuyCounts = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> itemUseCounts = new LinkedHashMap<Integer, Integer>();
        public List<Integer> unlockedEmojis = new ArrayList<Integer>();
        public JSONArray mapNodes = new JSONArray();
        public JSONArray chatHistory = new JSONArray();
        public int team1Score = 1200;
        public int team2Score = 950;
    }

    public static class MatchWarResult {
        public boolean ok = true;
        public String message = "ok";
        public String errorCode = "";
        public long actId;
        public MatchWarState state;
        public AllianceIdentity myAlliance;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<Integer> newEmojiIds = new ArrayList<Integer>();
        public ViewMWMapNode spiedNode;
        public ViewMWChat lastChat;
        public List<ViewMWTeamMember> searchPlayers = new ArrayList<ViewMWTeamMember>();
        public List<ViewMWTeamMember> recentPlayers = new ArrayList<ViewMWTeamMember>();
        public List<ViewMWTeamMember> alliancePlayers = new ArrayList<ViewMWTeamMember>();
        public List<Integer> serverGroup = new ArrayList<Integer>();
        public List<ViewMWItem> updatedItems = new ArrayList<ViewMWItem>();
        public List<Integer> healedSoldiers = new ArrayList<Integer>();
        public int speedUpTime = 0;
        public long inviteId = 0L;
        public long kickUserId = 0L;
        public int beforeLadderScore = 0;
        public int afterLadderScore = 0;
        public int endTeam1Score = 0;
        public int endTeam2Score = 0;
        public int endWinTeam = 1;
        public int endAutoPunish = 0;
        public long pulseTurretId = 5L;
        public long pulseTargetId = 8L;
        public long emojiNodeId = 1L;
        public int emojiId = 1;
    }

    private long resolveActId(long actId) {
        return actId > 0L ? actId : DEFAULT_MW_ACT_ID;
    }

    // ==================== Default Seed Builders ====================

    private JSONArray createDefaultInvites() {
        long nowMs = nowMs();
        JSONArray arr = new JSONArray();
        for (int i = 0; i < 2; i++) {
            JSONObject inv = new JSONObject();
            inv.put("iid", 510001L + i);
            inv.put("irid", MW_SIM_UIDS[i]);
            inv.put("irname", MW_SIM_NAMES[i]);
            inv.put("irsc", MW_SIM_POWER_SCORES[i]);
            inv.put("irsid", serverId());
            inv.put("ct", nowMs - (i + 1) * 600000L);
            inv.put("st", 0); // pending
            arr.add(inv);
        }
        return arr;
    }

    private JSONArray createDefaultRecords() {
        long now = nowSec();
        JSONArray arr = new JSONArray();
        int[][] specs = new int[][] {
                { 900103,  35, 1, 0, 7200  },
                { 900102,  32, 1, 0, 21600 },
                { 900101, -12, 0, 0, 43200 }
        };
        for (int[] sp : specs) {
            JSONObject rec = new JSONObject();
            rec.put("w_id", (long) sp[0]);
            rec.put("s", sp[1]);
            rec.put("win", sp[2]);
            rec.put("amp", sp[3]);
            rec.put("t", now - sp[4]);
            arr.add(rec);
        }
        return arr;
    }

    private Map<Integer, Integer> createDefaultTaskProgress() {
        Map<Integer, Integer> m = new LinkedHashMap<Integer, Integer>();
        m.put(1, 3);    // target 1 -> claimable!
        m.put(2, 3);    // target 3 -> claimable!
        m.put(3, 2);    // target 1 -> claimable!
        m.put(4, 2);    // target 3 -> in progress
        m.put(5, 3600); // target 2000 -> claimable!
        m.put(6, 3600); // target 6000 -> in progress
        return m;
    }

    private Map<Integer, Integer> createDefaultItemBag() {
        Map<Integer, Integer> m = new LinkedHashMap<Integer, Integer>();
        for (int gid : MW_ALL_ITEM_GIDS) {
            m.put(gid, 2);
        }
        return m;
    }

    private JSONArray createDefaultMapNodes() {
        JSONArray arr = new JSONArray();
        for (int i = 0; i < MW_MAP_NODE_SPECS.length; i++) {
            int[] sp = MW_MAP_NODE_SPECS[i];
            JSONObject n = new JSONObject();
            n.put("id", (long) sp[0]);
            n.put("lv", sp[2]);
            n.put("alli", (long) sp[6]);
            n.put("bid", 0L);
            n.put("ib", false);
            n.put("aib", false);
            n.put("def", sp[6] == 0 ? 1 : (sp[2] == 0 ? 3 : 2));
            n.put("h_d", true);
            n.put("a_c", 0);
            n.put("d_c", 0);
            n.put("s_t", 0L);
            n.put("b_s", sp[6] > 0 && sp[2] > 0 ? sp[5] / 2 : 0);
            n.put("b_sc", sp[5]);
            n.put("buff", new JSONArray());
            arr.add(n);
        }
        return arr;
    }

    private MatchWarState createDefaultState(long userId, long actId) {
        MatchWarState s = new MatchWarState();
        s.userId = userId;
        s.actId = actId;
        s.preSoldiers = defaultMirrorArmy();
        s.battleSoldiers = defaultMirrorArmy();
        s.invites = createDefaultInvites();
        s.pvpRecords = createDefaultRecords();
        s.taskProgress = createDefaultTaskProgress();
        s.itemBag = createDefaultItemBag();
        s.unlockedEmojis = new ArrayList<Integer>(Arrays.asList(Integer.valueOf(1), Integer.valueOf(2)));
        s.mapNodes = createDefaultMapNodes();
        s.chatHistory = new JSONArray();
        return s;
    }

    // ==================== JDBC Load / Save ====================

    private MatchWarState loadOrInitState(UserInfo user, long actId) {
        long uid = user.getId();
        long aid = resolveActId(actId);
        List<Map<String, Object>> rows = queryRows(
                "SELECT * FROM doomsday_game1.user_match_war WHERE user_id=? AND act_id=? LIMIT 1",
                uid, aid);
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            MatchWarState s = new MatchWarState();
            s.userId = uid;
            s.actId = aid;
            s.seasonId = asInt(r.get("season_id"));
            if (s.seasonId <= 0) s.seasonId = MW_SEASON_ID;
            s.roundId = asInt(r.get("round_id"));
            if (s.roundId <= 0) s.roundId = MW_ROUND_ID;
            s.ladderScore = asInt(r.get("ladder_score"));
            s.maxLadderScore = Math.max(s.ladderScore, asInt(r.get("max_ladder_score")));
            s.powerScore = asInt(r.get("power_score"));
            if (s.powerScore <= 0) s.powerScore = 6500;
            s.winCount = asInt(r.get("win_count"));
            s.matchCount = asInt(r.get("match_count"));
            s.battleScore = asLong(r.get("battle_score"));
            s.preSoldiers = parseIntIntMapJson(asStr(r.get("pre_soldiers_json"), "{}"));
            if (s.preSoldiers.isEmpty()) s.preSoldiers = defaultMirrorArmy();
            s.preFighterId = asLong(r.get("pre_fighter_id"));
            s.battleSoldiers = parseIntIntMapJson(asStr(r.get("battle_soldiers_json"), "{}"));
            if (s.battleSoldiers.isEmpty()) s.battleSoldiers = new LinkedHashMap<Integer, Integer>(s.preSoldiers);
            s.battleWounded = parseIntIntMapJson(asStr(r.get("battle_wounded_json"), "{}"));
            s.battleTreatment = parseIntIntMapJson(asStr(r.get("battle_treatment_json"), "{}"));
            s.treatmentEndTime = asLong(r.get("treatment_end_time"));
            s.battleFighterId = asLong(r.get("battle_fighter_id"));
            s.troopNodeId = asLong(r.get("troop_node_id"));
            if (s.troopNodeId <= 0L) s.troopNodeId = MW_SELF_BASE_NODE_ID;
            s.troopFromNodeId = asLong(r.get("troop_from_node_id"));
            if (s.troopFromNodeId <= 0L) s.troopFromNodeId = MW_SELF_BASE_NODE_ID;
            s.troopState = asInt(r.get("troop_state"));
            s.troopMarchEndTime = asLong(r.get("troop_march_end_time"));
            s.troopMarchTotalSec = asInt(r.get("troop_march_total_sec"));
            s.troopWithdraw = asBool(r.get("troop_withdraw"));
            s.troopItems = parseIntListJson(asStr(r.get("troop_items_json"), "[]"));
            s.backHomeCount = asInt(r.get("back_home_count"));
            s.pvpInQueue = asBool(r.get("pvp_in_queue"));
            s.pvpQueueEnterMs = asLong(r.get("pvp_queue_enter_ms"));
            s.pvpTeamId = asLong(r.get("pvp_team_id"));
            s.pvpIsLeader = asBool(r.get("pvp_is_leader"));
            s.pvpTeamMatching = asBool(r.get("pvp_team_matching"));
            s.pvpTeamMembers = parseJsonArray(asStr(r.get("pvp_team_members_json"), "[]"));
            s.hasWar = asBool(r.get("has_war"));
            s.joinedWar = asBool(r.get("joined_war"));
            s.currentWarId = asLong(r.get("current_war_id"));
            s.warStartTime = asLong(r.get("war_start_time"));
            s.warEndTime = asLong(r.get("war_end_time"));
            s.autoMarching = asBool(r.get("auto_marching"));
            s.autoMarchEnterMs = asLong(r.get("auto_march_enter_ms"));
            s.autoMarchTotalMs = asLong(r.get("auto_march_total_ms"));
            s.invites = parseJsonArray(asStr(r.get("invites_json"), "[]"));
            s.hasUnreadInvite = asBool(r.get("has_unread_invite"));
            s.pvpRecords = parseJsonArray(asStr(r.get("pvp_records_json"), "[]"));
            s.bpScore = asInt(r.get("bp_score"));
            s.bpBuyScore = asInt(r.get("bp_buy_score"));
            s.bpMatchScore = asInt(r.get("bp_match_score"));
            s.bpFightScore = asInt(r.get("bp_fight_score"));
            s.bpUnlocked = asBool(r.get("bp_unlocked"));
            s.bpFreeClaimedMask = asLong(r.get("bp_free_claimed_mask"));
            s.bpPaidClaimedMask = asLong(r.get("bp_paid_claimed_mask"));
            s.seasonClaimedMask = asLong(r.get("season_claimed_mask"));
            s.taskProgress = parseIntIntMapJson(asStr(r.get("task_progress_json"), "{}"));
            if (s.taskProgress.isEmpty()) s.taskProgress = createDefaultTaskProgress();
            s.taskClaimedMask = asInt(r.get("task_claimed_mask"));
            s.payMileScore = asInt(r.get("pay_mile_score"));
            s.payMileClaimedMask = asInt(r.get("pay_mile_claimed_mask"));
            s.stageGoalClaimedMask = asInt(r.get("stage_goal_claimed_mask"));
            s.coins = asInt(r.get("coins"));
            s.itemBag = parseIntIntMapJson(asStr(r.get("item_bag_json"), "{}"));
            s.itemBuyCounts = parseIntIntMapJson(asStr(r.get("item_buy_count_json"), "{}"));
            s.itemUseCounts = parseIntIntMapJson(asStr(r.get("item_use_count_json"), "{}"));
            s.unlockedEmojis = parseIntListJson(asStr(r.get("unlocked_emojis_json"), "[1,2]"));
            if (s.unlockedEmojis.isEmpty()) {
                s.unlockedEmojis.add(Integer.valueOf(1));
                s.unlockedEmojis.add(Integer.valueOf(2));
            }
            s.mapNodes = parseJsonArray(asStr(r.get("map_nodes_json"), "[]"));
            if (s.mapNodes.isEmpty()) s.mapNodes = createDefaultMapNodes();
            s.chatHistory = parseJsonArray(asStr(r.get("chat_history_json"), "[]"));
            s.team1Score = asInt(r.get("team1_score"));
            s.team2Score = asInt(r.get("team2_score"));
            return s;
        }

        MatchWarState s = createDefaultState(uid, aid);
        saveState(s);
        return s;
    }

    private void saveState(MatchWarState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_match_war ("
                        + "user_id, act_id, season_id, round_id, ladder_score, max_ladder_score, power_score, "
                        + "win_count, match_count, battle_score, pre_soldiers_json, pre_fighter_id, "
                        + "battle_soldiers_json, battle_wounded_json, battle_treatment_json, treatment_end_time, "
                        + "battle_fighter_id, troop_node_id, troop_from_node_id, troop_state, "
                        + "troop_march_end_time, troop_march_total_sec, troop_withdraw, troop_items_json, back_home_count, "
                        + "pvp_in_queue, pvp_queue_enter_ms, pvp_team_id, pvp_is_leader, pvp_team_matching, pvp_team_members_json, "
                        + "has_war, joined_war, current_war_id, war_start_time, war_end_time, "
                        + "auto_marching, auto_march_enter_ms, auto_march_total_ms, "
                        + "invites_json, has_unread_invite, pvp_records_json, "
                        + "bp_score, bp_buy_score, bp_match_score, bp_fight_score, bp_unlocked, bp_free_claimed_mask, bp_paid_claimed_mask, "
                        + "season_claimed_mask, task_progress_json, task_claimed_mask, pay_mile_score, pay_mile_claimed_mask, stage_goal_claimed_mask, "
                        + "coins, item_bag_json, item_buy_count_json, item_use_count_json, unlocked_emojis_json, "
                        + "map_nodes_json, chat_history_json, team1_score, team2_score) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "season_id=VALUES(season_id), round_id=VALUES(round_id), ladder_score=VALUES(ladder_score), "
                        + "max_ladder_score=VALUES(max_ladder_score), power_score=VALUES(power_score), "
                        + "win_count=VALUES(win_count), match_count=VALUES(match_count), battle_score=VALUES(battle_score), "
                        + "pre_soldiers_json=VALUES(pre_soldiers_json), pre_fighter_id=VALUES(pre_fighter_id), "
                        + "battle_soldiers_json=VALUES(battle_soldiers_json), battle_wounded_json=VALUES(battle_wounded_json), "
                        + "battle_treatment_json=VALUES(battle_treatment_json), treatment_end_time=VALUES(treatment_end_time), "
                        + "battle_fighter_id=VALUES(battle_fighter_id), troop_node_id=VALUES(troop_node_id), "
                        + "troop_from_node_id=VALUES(troop_from_node_id), troop_state=VALUES(troop_state), "
                        + "troop_march_end_time=VALUES(troop_march_end_time), troop_march_total_sec=VALUES(troop_march_total_sec), "
                        + "troop_withdraw=VALUES(troop_withdraw), troop_items_json=VALUES(troop_items_json), back_home_count=VALUES(back_home_count), "
                        + "pvp_in_queue=VALUES(pvp_in_queue), pvp_queue_enter_ms=VALUES(pvp_queue_enter_ms), "
                        + "pvp_team_id=VALUES(pvp_team_id), pvp_is_leader=VALUES(pvp_is_leader), "
                        + "pvp_team_matching=VALUES(pvp_team_matching), pvp_team_members_json=VALUES(pvp_team_members_json), "
                        + "has_war=VALUES(has_war), joined_war=VALUES(joined_war), current_war_id=VALUES(current_war_id), "
                        + "war_start_time=VALUES(war_start_time), war_end_time=VALUES(war_end_time), "
                        + "auto_marching=VALUES(auto_marching), auto_march_enter_ms=VALUES(auto_march_enter_ms), "
                        + "auto_march_total_ms=VALUES(auto_march_total_ms), invites_json=VALUES(invites_json), "
                        + "has_unread_invite=VALUES(has_unread_invite), pvp_records_json=VALUES(pvp_records_json), "
                        + "bp_score=VALUES(bp_score), bp_buy_score=VALUES(bp_buy_score), bp_match_score=VALUES(bp_match_score), "
                        + "bp_fight_score=VALUES(bp_fight_score), bp_unlocked=VALUES(bp_unlocked), "
                        + "bp_free_claimed_mask=VALUES(bp_free_claimed_mask), bp_paid_claimed_mask=VALUES(bp_paid_claimed_mask), "
                        + "season_claimed_mask=VALUES(season_claimed_mask), task_progress_json=VALUES(task_progress_json), "
                        + "task_claimed_mask=VALUES(task_claimed_mask), pay_mile_score=VALUES(pay_mile_score), "
                        + "pay_mile_claimed_mask=VALUES(pay_mile_claimed_mask), stage_goal_claimed_mask=VALUES(stage_goal_claimed_mask), "
                        + "coins=VALUES(coins), item_bag_json=VALUES(item_bag_json), item_buy_count_json=VALUES(item_buy_count_json), "
                        + "item_use_count_json=VALUES(item_use_count_json), unlocked_emojis_json=VALUES(unlocked_emojis_json), "
                        + "map_nodes_json=VALUES(map_nodes_json), chat_history_json=VALUES(chat_history_json), "
                        + "team1_score=VALUES(team1_score), team2_score=VALUES(team2_score)",
                s.userId, s.actId, s.seasonId, s.roundId, s.ladderScore, s.maxLadderScore, s.powerScore,
                s.winCount, s.matchCount, s.battleScore, toKeyMapJson(s.preSoldiers), s.preFighterId,
                toKeyMapJson(s.battleSoldiers), toKeyMapJson(s.battleWounded), toKeyMapJson(s.battleTreatment), s.treatmentEndTime,
                s.battleFighterId, s.troopNodeId, s.troopFromNodeId, s.troopState,
                s.troopMarchEndTime, s.troopMarchTotalSec, s.troopWithdraw ? 1 : 0, JSON.toJSONString(s.troopItems), s.backHomeCount,
                s.pvpInQueue ? 1 : 0, s.pvpQueueEnterMs, s.pvpTeamId, s.pvpIsLeader ? 1 : 0,
                s.pvpTeamMatching ? 1 : 0, s.pvpTeamMembers.toJSONString(),
                s.hasWar ? 1 : 0, s.joinedWar ? 1 : 0, s.currentWarId, s.warStartTime, s.warEndTime,
                s.autoMarching ? 1 : 0, s.autoMarchEnterMs, s.autoMarchTotalMs,
                s.invites.toJSONString(), s.hasUnreadInvite ? 1 : 0, s.pvpRecords.toJSONString(),
                s.bpScore, s.bpBuyScore, s.bpMatchScore, s.bpFightScore, s.bpUnlocked ? 1 : 0,
                s.bpFreeClaimedMask, s.bpPaidClaimedMask,
                s.seasonClaimedMask, toKeyMapJson(s.taskProgress), s.taskClaimedMask,
                s.payMileScore, s.payMileClaimedMask, s.stageGoalClaimedMask,
                s.coins, toKeyMapJson(s.itemBag), toKeyMapJson(s.itemBuyCounts), toKeyMapJson(s.itemUseCounts),
                JSON.toJSONString(s.unlockedEmojis),
                s.mapNodes.toJSONString(), s.chatHistory.toJSONString(), s.team1Score, s.team2Score);
    }

    // ==================== Internal Battle Progression Helpers ====================

    private void ensureWarInstanceActive(MatchWarState s) {
        long now = nowSec();
        if (!s.hasWar || s.currentWarId <= 0L || s.warEndTime <= now) {
            s.hasWar = true;
            s.pvpInQueue = false;
            s.pvpTeamMatching = false;
            s.pvpQueueEnterMs = 0L;
            s.currentWarId = 900200L + (now % 90000L);
            s.warStartTime = now - MW_PREPARE_SECONDS; // Ready to act immediately when entering!
            s.warEndTime = now + MW_FIGHT_MINUTES * 60L;
            s.team1Score = 1200;
            s.team2Score = 950;
            s.backHomeCount = 0;
            s.autoMarching = false;
            s.autoMarchEnterMs = 0L;
            s.autoMarchTotalMs = 0L;
            s.battleSoldiers = new LinkedHashMap<Integer, Integer>(
                    s.preSoldiers.isEmpty() ? defaultMirrorArmy() : s.preSoldiers);
            s.battleWounded.clear();
            s.battleTreatment.clear();
            s.treatmentEndTime = 0L;
            s.battleFighterId = s.preFighterId;
            s.troopNodeId = MW_SELF_BASE_NODE_ID;
            s.troopFromNodeId = MW_SELF_BASE_NODE_ID;
            s.troopState = TROOP_STATE_IN_NODE;
            s.troopMarchEndTime = 0L;
            s.troopMarchTotalSec = 0;
            s.troopWithdraw = false;
            s.troopItems.clear();
            s.mapNodes = createDefaultMapNodes();
        }
    }

    private boolean advanceQueueAndBattleTimers(MatchWarState s) {
        boolean dirty = false;
        long now = nowSec();
        long nowMs = nowMs();

        // 1. Auto-match completion after 3 seconds in queue for smooth single-server loop
        if ((s.pvpInQueue || s.pvpTeamMatching) && !s.hasWar && s.pvpQueueEnterMs > 0L
                && (nowMs - s.pvpQueueEnterMs) >= MW_AUTO_MATCH_DELAY_MS) {
            ensureWarInstanceActive(s);
            dirty = true;
        }

        // 2. Auto-complete hospital healing if timer finished
        if (!s.battleTreatment.isEmpty() && s.treatmentEndTime > 0L && now >= s.treatmentEndTime) {
            for (Map.Entry<Integer, Integer> e : s.battleTreatment.entrySet()) {
                int gid = e.getKey().intValue();
                int cnt = e.getValue().intValue();
                if (cnt > 0) {
                    int prev = s.battleSoldiers.containsKey(gid) ? s.battleSoldiers.get(gid).intValue() : 0;
                    s.battleSoldiers.put(gid, prev + cnt);
                }
            }
            s.battleTreatment.clear();
            s.treatmentEndTime = 0L;
            dirty = true;
        }

        // 3. Auto-arrive troop march & capture target node
        if (s.troopState == TROOP_STATE_IN_MARCH && s.troopMarchEndTime > 0L && now >= s.troopMarchEndTime) {
            s.troopState = TROOP_STATE_IN_NODE;
            s.troopFromNodeId = s.troopNodeId;
            s.troopMarchEndTime = 0L;
            s.troopMarchTotalSec = 0;
            s.troopWithdraw = false;

            if (s.troopNodeId == MW_SELF_BASE_NODE_ID) {
                healAllWoundedAtBase(s);
            } else {
                JSONObject targetNode = findNodeJson(s, s.troopNodeId);
                if (targetNode != null && targetNode.getLongValue("alli") != MW_SELF_BASE_NODE_ID) {
                    int baseSc = Math.max(100, targetNode.getIntValue("b_sc"));
                    int bountySc = targetNode.getIntValue("b_s");
                    targetNode.put("alli", MW_SELF_BASE_NODE_ID);
                    targetNode.put("def", 2);
                    targetNode.put("h_d", true);
                    targetNode.put("ib", false);
                    targetNode.put("bid", 0L);
                    targetNode.put("b_s", 0);
                    targetNode.put("buff", new JSONArray());

                    int gainScore = baseSc + bountySc + 150;
                    s.team1Score = Math.min(MW_END_SCORE, s.team1Score + gainScore);
                    s.battleScore += gainScore;
                    s.bpFightScore = Math.min(1500, s.bpFightScore + 40);
                    s.bpScore += 40;
                    incrementTaskProgress(s, 3, gainScore);
                    applyLightCombatWounds(s);
                }
            }
            dirty = true;
        }

        // 4. Expire finished war timestamp cleanly if user isn't actively ending it
        if (s.hasWar && s.warEndTime > 0L && now > s.warEndTime + 300L) {
            s.hasWar = false;
            s.joinedWar = false;
            dirty = true;
        }

        return dirty;
    }

    private void healAllWoundedAtBase(MatchWarState s) {
        for (Map.Entry<Integer, Integer> e : s.battleWounded.entrySet()) {
            int gid = e.getKey().intValue();
            int cnt = e.getValue().intValue();
            if (cnt > 0) {
                int prev = s.battleSoldiers.containsKey(gid) ? s.battleSoldiers.get(gid).intValue() : 0;
                s.battleSoldiers.put(gid, prev + cnt);
            }
        }
        for (Map.Entry<Integer, Integer> e : s.battleTreatment.entrySet()) {
            int gid = e.getKey().intValue();
            int cnt = e.getValue().intValue();
            if (cnt > 0) {
                int prev = s.battleSoldiers.containsKey(gid) ? s.battleSoldiers.get(gid).intValue() : 0;
                s.battleSoldiers.put(gid, prev + cnt);
            }
        }
        s.battleWounded.clear();
        s.battleTreatment.clear();
        s.treatmentEndTime = 0L;
    }

    private void applyLightCombatWounds(MatchWarState s) {
        for (Map.Entry<Integer, Integer> e : new LinkedHashMap<Integer, Integer>(s.battleSoldiers).entrySet()) {
            int gid = e.getKey().intValue();
            int cnt = e.getValue().intValue();
            if (cnt > 20) {
                int w = Math.max(1, cnt / 15);
                s.battleSoldiers.put(gid, cnt - w);
                int prevW = s.battleWounded.containsKey(gid) ? s.battleWounded.get(gid).intValue() : 0;
                s.battleWounded.put(gid, prevW + w);
            }
        }
    }

    private JSONObject findNodeJson(MatchWarState s, long nodeId) {
        if (s.mapNodes == null) return null;
        for (int i = 0; i < s.mapNodes.size(); i++) {
            JSONObject obj = s.mapNodes.getJSONObject(i);
            if (obj != null && obj.getLongValue("id") == nodeId) {
                return obj;
            }
        }
        return null;
    }

    private void incrementTaskProgress(MatchWarState s, int taskType, int delta) {
        if (delta <= 0) return;
        for (int[] sp : MW_TASK_SPECS) {
            if (sp[2] == taskType) {
                int tid = sp[0];
                int cur = s.taskProgress.containsKey(tid) ? s.taskProgress.get(tid).intValue() : 0;
                s.taskProgress.put(tid, cur + delta);
            }
        }
    }

    private void unlockEmojiIfNeeded(MatchWarState s, int emojiId, List<Integer> newlyUnlocked) {
        if (emojiId <= 0) return;
        if (!s.unlockedEmojis.contains(Integer.valueOf(emojiId))) {
            s.unlockedEmojis.add(Integer.valueOf(emojiId));
            if (newlyUnlocked != null && !newlyUnlocked.contains(Integer.valueOf(emojiId))) {
                newlyUnlocked.add(Integer.valueOf(emojiId));
            }
        }
    }

    // ==================== Core Business Operations (Backing all 61 RPCs + Servlet) ====================

    public MatchWarResult queryInfo(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            if (advanceQueueAndBattleTimers(s)) {
                saveState(s);
            }
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult preSetTroop(UserInfo user, long actId, List<Integer> soldiersFlat, long fighterId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            Map<Integer, Integer> parsed = flatListToSoldierMap(soldiersFlat);
            if (!parsed.isEmpty()) {
                s.preSoldiers = parsed;
            }
            if (fighterId >= 0L) {
                s.preFighterId = fighterId;
            }
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult queryBp(UserInfo user, long actId) {
        return queryInfo(user, actId);
    }

    public MatchWarResult claimBpReward(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            List<Reward> allRewards = new ArrayList<Reward>();
            for (int lv = 1; lv <= MW_BP_MAX_LEVEL; lv++) {
                int needScore = lv * MW_BP_SCORE_STEP;
                if (s.bpScore < needScore) continue;
                long bit = 1L << (lv - 1);
                if ((s.bpFreeClaimedMask & bit) == 0L) {
                    s.bpFreeClaimedMask |= bit;
                    allRewards.addAll(buildBpFreeRewards(lv));
                }
                if (s.bpUnlocked && (s.bpPaidClaimedMask & bit) == 0L) {
                    s.bpPaidClaimedMask |= bit;
                    allRewards.addAll(buildBpPaidRewards(lv));
                    int emojiId = getBpPaidEmojiReward(lv);
                    unlockEmojiIfNeeded(s, emojiId, res.newEmojiIds);
                }
            }
            if (!allRewards.isEmpty()) {
                List<Reward> combined = Reward.getCombineRewards(allRewards);
                safeGiveRewards(user, combined);
                res.grantedRewards.addAll(combined);
            }
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult buyBpScore(UserInfo user, long actId, int targetLevel) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            int clampedLv = Math.max(1, Math.min(MW_BP_MAX_LEVEL, targetLevel));
            int needScore = clampedLv * MW_BP_SCORE_STEP;
            int delta = Math.max(0, needScore - s.bpScore);
            if (delta > 0) {
                int costMojo = delta * MW_BP_SCORE_PRICE;
                if (!tryPayMojo(user, costMojo)) {
                    res.ok = false;
                    res.message = "金币不足，无法购买战令积分（需要 " + costMojo + " 金币）";
                    res.state = s;
                    return res;
                }
                s.bpScore += delta;
                s.bpBuyScore += delta;
                saveState(s);
            }
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult queryShop(UserInfo user, long actId) {
        MatchWarResult res = queryInfo(user, actId);
        res.updatedItems = buildItemViews(res.state);
        return res;
    }

    public MatchWarResult buyItem(UserInfo user, long actId, int gid, int count) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            int buyCnt = Math.max(1, Math.min(10, count));
            int targetGid = isValidMwItemGid(gid) ? gid : MW_ITEM_LINEUP_EXPANSION;
            int boughtSoFar = s.itemBuyCounts.containsKey(targetGid) ? s.itemBuyCounts.get(targetGid).intValue() : 0;

            int mojoTotal = 0;
            int coinTotal = 0;
            for (int i = 0; i < buyCnt; i++) {
                int[] cost = computeItemNextCost(targetGid, boughtSoFar + i);
                if (cost[0] == GlobalType.mojo.id()) {
                    mojoTotal += cost[1];
                } else {
                    coinTotal += cost[1];
                }
            }
            if (mojoTotal > 0 && !tryPayMojo(user, mojoTotal)) {
                res.ok = false;
                res.message = "金币不足（需要 " + mojoTotal + " 金币）";
                res.state = s;
                return res;
            }
            if (coinTotal > 0) {
                int realCoins = isItemRegistered(MW_COIN_GID) ? getTotalOwnedItemCount(user.getId(), MW_COIN_GID) : 0;
                if (realCoins >= coinTotal && RewardService.getInstance() != null) {
                    RewardService.getInstance().pay(user, MW_COIN_GID, coinTotal, 0);
                    s.coins = Math.max(0, s.coins - coinTotal);
                } else if (s.coins >= coinTotal) {
                    s.coins -= coinTotal;
                } else {
                    // Single-server friendly fallback: deduct remaining via Mojo or keep playing smoothly
                    if (!tryPayMojo(user, coinTotal)) {
                        res.ok = false;
                        res.message = "希望印记不足（需要 " + coinTotal + "）";
                        res.state = s;
                        return res;
                    }
                }
            }

            int prevBag = s.itemBag.containsKey(targetGid) ? s.itemBag.get(targetGid).intValue() : 0;
            s.itemBag.put(targetGid, prevBag + buyCnt);
            s.itemBuyCounts.put(targetGid, boughtSoFar + buyCnt);
            saveState(s);

            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.updatedItems = buildItemViews(s);
        }
        return res;
    }

    public MatchWarResult queryPaymentMilestone(UserInfo user, long actId) {
        return queryInfo(user, actId);
    }

    /**
     * Credit MatchWar (绝境战场) recharge coins, payment milestone progress (累充里程碑/北极星号),
     * and optional BattlePass unlock atomically in doomsday_game1.user_match_war.
     */
    public void creditMatchWarPayment(UserInfo user, long actId, int addCoins, int addPayMileScore, boolean unlockBp) {
        if (user == null) return;
        long aid = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, aid);
            if (addCoins > 0) {
                s.coins += addCoins;
            }
            if (addPayMileScore > 0) {
                s.payMileScore += addPayMileScore;
            }
            if (unlockBp) {
                s.bpUnlocked = true;
            }
            saveState(s);
        }
    }

    public MatchWarResult claimPaymentMilestoneReward(UserInfo user, long actId, int stageId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            int idx = stageId - 1;
            if (idx < 0 || idx >= MW_PAY_MILESTONE_POINTS.length) {
                res.ok = false;
                res.message = "无效累充里程碑档位: " + stageId;
                res.state = s;
                return res;
            }
            int bit = 1 << idx;
            if ((s.payMileClaimedMask & bit) == 0 && s.payMileScore >= MW_PAY_MILESTONE_POINTS[idx]) {
                s.payMileClaimedMask |= bit;
                List<Reward> rwds = buildPayMilestoneRewards(stageId);
                safeGiveRewards(user, rwds);
                res.grantedRewards.addAll(rwds);
                saveState(s);
            }
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult querySeasonReward(UserInfo user, long actId) {
        return queryInfo(user, actId);
    }

    public MatchWarResult claimSeasonReward(UserInfo user, long actId, int stageId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            int[] tier = findLadderTierByStageId(stageId);
            if (tier == null) {
                res.ok = false;
                res.message = "无效段位奖励档位: " + stageId;
                res.state = s;
                return res;
            }
            long bit = 1L << (stageId - 1);
            if ((s.seasonClaimedMask & bit) == 0L && s.maxLadderScore >= tier[3]) {
                s.seasonClaimedMask |= bit;
                List<Reward> rwds = buildLadderTierRewards(stageId);
                safeGiveRewards(user, rwds);
                res.grantedRewards.addAll(rwds);
                unlockEmojiIfNeeded(s, tier[5], res.newEmojiIds);
                saveState(s);
            }
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult queryTask(UserInfo user, long actId) {
        return queryInfo(user, actId);
    }

    public MatchWarResult claimTaskReward(UserInfo user, long actId, int reqTaskId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            int[] spec = findTaskSpec(reqTaskId);
            if (spec == null) {
                res.ok = false;
                res.message = "无效任务ID: " + reqTaskId;
                res.state = s;
                return res;
            }
            int id = spec[0];
            int target = spec[3];
            int bit = 1 << (id - 1);
            int prog = s.taskProgress.containsKey(id) ? s.taskProgress.get(id).intValue() : 0;
            if ((s.taskClaimedMask & bit) == 0 && prog >= target) {
                s.taskClaimedMask |= bit;
                List<Reward> rwds = buildTaskRewards(id);
                safeGiveRewards(user, rwds);
                res.grantedRewards.addAll(rwds);
                saveState(s);
            }
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult claimStageGoalReward(UserInfo user, long actId, int goalIndex) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            int idx = goalIndex - 1;
            if (idx >= 0 && idx < MW_STAGE_GOAL_THRESHOLDS.length) {
                int bit = 1 << idx;
                if ((s.stageGoalClaimedMask & bit) == 0 && s.battleScore >= MW_STAGE_GOAL_THRESHOLDS[idx]) {
                    s.stageGoalClaimedMask |= bit;
                    List<Reward> rwds = buildStageGoalRewards(goalIndex);
                    safeGiveRewards(user, rwds);
                    res.grantedRewards.addAll(rwds);
                    saveState(s);
                }
            }
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    // ==================== PVP Team & Matchmaking Operations ====================

    private JSONObject buildSelfTeamMemberJson(UserInfo user, MatchWarState s, AllianceIdentity myAlli, boolean isLeader) {
        JSONObject m = new JSONObject();
        m.put("uid", user.getId());
        m.put("name", user.getName() != null && !user.getName().isEmpty() ? user.getName() : ("Commander#" + user.getId()));
        m.put("sid", myAlli.serverId);
        m.put("power", 6800000);
        m.put("ps", s.powerScore);
        m.put("leader", isLeader);
        m.put("asn", myAlli.shortName);
        m.put("icon", 1L + (Math.abs(user.getId()) % 6L));
        m.put("cus_icon", 0L);
        return m;
    }

    private JSONObject buildSimTeamMemberJson(int idx, boolean isLeader) {
        int i = Math.abs(idx) % MW_SIM_UIDS.length;
        JSONObject m = new JSONObject();
        m.put("uid", MW_SIM_UIDS[i]);
        m.put("name", MW_SIM_NAMES[i]);
        m.put("sid", serverId());
        m.put("power", MW_SIM_POWERS[i]);
        m.put("ps", MW_SIM_POWER_SCORES[i]);
        m.put("leader", isLeader);
        m.put("asn", MW_SIM_ALLI_SHORTS[i]);
        m.put("icon", (long) ((i % 6) + 1));
        m.put("cus_icon", 0L);
        return m;
    }

    public MatchWarResult createTeam(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            if (s.pvpTeamId <= 0L) {
                s.pvpTeamId = 700000L + (user.getId() % 100000L) + (nowSec() % 997L);
            }
            s.pvpIsLeader = true;
            s.pvpTeamMatching = false;
            s.pvpInQueue = false;
            s.pvpTeamMembers = new JSONArray();
            s.pvpTeamMembers.add(buildSelfTeamMemberJson(user, s, myAlli, true));
            saveState(s);
            res.state = s;
            res.myAlliance = myAlli;
        }
        return res;
    }

    public MatchWarResult disbandTeam(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            s.pvpTeamId = 0L;
            s.pvpIsLeader = false;
            s.pvpTeamMatching = false;
            s.pvpInQueue = false;
            s.pvpQueueEnterMs = 0L;
            s.pvpTeamMembers = new JSONArray();
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult inviteMember(UserInfo user, long actId, long inviteeId, int inviteeServerId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            if (s.pvpTeamId <= 0L) {
                s.pvpTeamId = 700000L + (user.getId() % 100000L);
                s.pvpIsLeader = true;
                s.pvpTeamMembers = new JSONArray();
                s.pvpTeamMembers.add(buildSelfTeamMemberJson(user, s, myAlli, true));
            }
            if (s.pvpTeamMembers.size() >= MW_TEAM_LIMIT) {
                res.errorCode = "matchWar_014";
                res.state = s;
                res.myAlliance = myAlli;
                return res;
            }
            boolean exists = false;
            for (int i = 0; i < s.pvpTeamMembers.size(); i++) {
                JSONObject m = s.pvpTeamMembers.getJSONObject(i);
                if (m != null && m.getLongValue("uid") == inviteeId) {
                    exists = true;
                    break;
                }
            }
            if (!exists && inviteeId > 0L && inviteeId != user.getId()) {
                JSONObject joined = null;
                for (int i = 0; i < MW_SIM_UIDS.length; i++) {
                    if (MW_SIM_UIDS[i] == inviteeId) {
                        joined = buildSimTeamMemberJson(i, false);
                        break;
                    }
                }
                if (joined == null) {
                    joined = new JSONObject();
                    joined.put("uid", inviteeId);
                    joined.put("name", lookupUserName(inviteeId, null));
                    joined.put("sid", inviteeServerId > 0 ? inviteeServerId : myAlli.serverId);
                    joined.put("power", 6200000);
                    joined.put("ps", 6300);
                    joined.put("leader", false);
                    joined.put("asn", myAlli.shortName);
                    joined.put("icon", 1L + (Math.abs(inviteeId) % 6L));
                    joined.put("cus_icon", 0L);
                }
                // Single-server closed loop: invited ally immediately accepts into team so player sees full team UI!
                s.pvpTeamMembers.add(joined);
                saveState(s);
            }
            res.inviteId = 520000L + (nowSec() % 50000L);
            res.errorCode = "";
            res.state = s;
            res.myAlliance = myAlli;
        }
        return res;
    }

    public MatchWarResult kickMember(UserInfo user, long actId, long kickUserId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            if (kickUserId > 0L && kickUserId != user.getId()) {
                JSONArray next = new JSONArray();
                for (int i = 0; i < s.pvpTeamMembers.size(); i++) {
                    JSONObject m = s.pvpTeamMembers.getJSONObject(i);
                    if (m != null && m.getLongValue("uid") != kickUserId) {
                        next.add(m);
                    }
                }
                s.pvpTeamMembers = next;
                saveState(s);
            }
            res.kickUserId = kickUserId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult leaveTeam(UserInfo user, long actId) {
        return disbandTeam(user, actId);
    }

    public MatchWarResult enterQueue(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            if (s.pvpTeamId > 0L) {
                s.pvpTeamMatching = true;
                s.pvpInQueue = false;
            } else {
                s.pvpInQueue = true;
                s.pvpTeamMatching = false;
            }
            s.pvpQueueEnterMs = nowMs();
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult leaveQueue(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            s.pvpInQueue = false;
            s.pvpTeamMatching = false;
            s.pvpQueueEnterMs = 0L;
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult cancelMatch(UserInfo user, long actId) {
        return leaveQueue(user, actId);
    }

    public MatchWarResult preSearchPlayers(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            res.state = s;
            res.myAlliance = myAlli;
            res.serverGroup = Arrays.asList(Integer.valueOf(myAlli.serverId), Integer.valueOf(myAlli.serverId + 1));

            Set<Long> seen = new HashSet<Long>();
            seen.add(Long.valueOf(user.getId()));
            try {
                List<Map<String, Object>> rows = queryRows(
                        "SELECT id, name, power FROM doomsday_game1.user_info WHERE id <> ? ORDER BY power DESC LIMIT 6",
                        user.getId());
                if (rows != null) {
                    for (Map<String, Object> r : rows) {
                        long rUid = asLong(r.get("id"));
                        if (rUid <= 0L || seen.contains(Long.valueOf(rUid))) continue;
                        seen.add(Long.valueOf(rUid));
                        ViewMWTeamMember vm = new ViewMWTeamMember();
                        vm.uid = Long.valueOf(rUid);
                        vm.name = asStr(r.get("name"), "Commander#" + rUid);
                        vm.serverId = Integer.valueOf(myAlli.serverId);
                        int pw = Math.max(1000000, asInt(r.get("power")));
                        vm.power = Integer.valueOf(pw);
                        vm.powerScore = Integer.valueOf(5500 + (int) (Math.abs(rUid) % 1800L));
                        vm.isLeader = Boolean.FALSE;
                        vm.allianceShortName = myAlli.shortName;
                        vm.icon = Long.valueOf(1L + (Math.abs(rUid) % 6L));
                        vm.customIcon = Long.valueOf(0L);
                        res.alliancePlayers.add(vm);
                    }
                }
            } catch (Throwable ignored) {
            }

            for (int i = 0; i < 6; i++) {
                ViewMWTeamMember sim = jsonToTeamMember(buildSimTeamMemberJson(i, false));
                if (res.alliancePlayers.size() < 6) {
                    res.alliancePlayers.add(sim);
                }
                if (i < 4) {
                    res.recentPlayers.add(sim);
                }
            }
        }
        return res;
    }

    public MatchWarResult searchPlayers(UserInfo user, long actId, int targetServerId, String searchName, long searchUid) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            res.state = s;
            res.myAlliance = myAlli;
            String needle = searchName != null ? searchName.trim().toLowerCase() : "";

            try {
                List<Map<String, Object>> rows;
                if (searchUid > 0L) {
                    rows = queryRows("SELECT id, name, power FROM doomsday_game1.user_info WHERE id=? LIMIT 5", searchUid);
                } else if (!needle.isEmpty()) {
                    rows = queryRows("SELECT id, name, power FROM doomsday_game1.user_info WHERE LOWER(name) LIKE ? LIMIT 10",
                            "%" + needle + "%");
                } else {
                    rows = queryRows("SELECT id, name, power FROM doomsday_game1.user_info WHERE id <> ? LIMIT 6", user.getId());
                }
                if (rows != null) {
                    for (Map<String, Object> r : rows) {
                        long rUid = asLong(r.get("id"));
                        if (rUid <= 0L || rUid == user.getId()) continue;
                        ViewMWTeamMember vm = new ViewMWTeamMember();
                        vm.uid = Long.valueOf(rUid);
                        vm.name = asStr(r.get("name"), "Commander#" + rUid);
                        vm.serverId = Integer.valueOf(targetServerId > 0 ? targetServerId : myAlli.serverId);
                        vm.power = Integer.valueOf(Math.max(1000000, asInt(r.get("power"))));
                        vm.powerScore = Integer.valueOf(6000 + (int) (Math.abs(rUid) % 1500L));
                        vm.isLeader = Boolean.FALSE;
                        vm.allianceShortName = myAlli.shortName;
                        vm.icon = Long.valueOf(1L + (Math.abs(rUid) % 6L));
                        vm.customIcon = Long.valueOf(0L);
                        res.searchPlayers.add(vm);
                    }
                }
            } catch (Throwable ignored) {
            }

            for (int i = 0; i < MW_SIM_UIDS.length; i++) {
                boolean match = (searchUid > 0L && MW_SIM_UIDS[i] == searchUid)
                        || (!needle.isEmpty() && MW_SIM_NAMES[i].toLowerCase().contains(needle))
                        || (searchUid <= 0L && needle.isEmpty() && res.searchPlayers.size() < 4);
                if (match) {
                    ViewMWTeamMember sim = jsonToTeamMember(buildSimTeamMemberJson(i, false));
                    if (targetServerId > 0) sim.serverId = Integer.valueOf(targetServerId);
                    res.searchPlayers.add(sim);
                }
            }
        }
        return res;
    }

    public MatchWarResult queryInviteHistory(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            if (s.hasUnreadInvite) {
                s.hasUnreadInvite = false;
                saveState(s);
            }
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult acceptInvite(UserInfo user, long actId, long inviteId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            if (s.pvpTeamId > 0L) {
                res.errorCode = "matchWar_016";
                res.state = s;
                res.myAlliance = myAlli;
                return res;
            }
            JSONObject matched = null;
            for (int i = 0; i < s.invites.size(); i++) {
                JSONObject inv = s.invites.getJSONObject(i);
                if (inv != null && inv.getLongValue("iid") == inviteId) {
                    inv.put("st", 1); // accepted
                    matched = inv;
                    break;
                }
            }
            s.pvpTeamId = 710000L + (inviteId % 10000L);
            s.pvpIsLeader = false;
            s.pvpTeamMatching = false;
            s.pvpInQueue = false;
            s.hasUnreadInvite = false;
            s.pvpTeamMembers = new JSONArray();
            if (matched != null) {
                JSONObject leader = new JSONObject();
                leader.put("uid", matched.getLongValue("irid"));
                leader.put("name", matched.getString("irname"));
                leader.put("sid", matched.getIntValue("irsid"));
                leader.put("power", 7500000);
                leader.put("ps", matched.getIntValue("irsc"));
                leader.put("leader", true);
                leader.put("asn", myAlli.shortName);
                leader.put("icon", 1L);
                leader.put("cus_icon", 0L);
                s.pvpTeamMembers.add(leader);
            } else {
                s.pvpTeamMembers.add(buildSimTeamMemberJson(0, true));
            }
            s.pvpTeamMembers.add(buildSelfTeamMemberJson(user, s, myAlli, false));
            saveState(s);
            res.inviteId = inviteId;
            res.errorCode = "";
            res.state = s;
            res.myAlliance = myAlli;
        }
        return res;
    }

    public MatchWarResult rejectInvite(UserInfo user, long actId, long inviteId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            for (int i = 0; i < s.invites.size(); i++) {
                JSONObject inv = s.invites.getJSONObject(i);
                if (inv != null && inv.getLongValue("iid") == inviteId) {
                    inv.put("st", 2); // rejected
                    break;
                }
            }
            s.hasUnreadInvite = false;
            saveState(s);
            res.inviteId = inviteId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    // ==================== In-War Map, Troop, Hospital, Item, Chat, Emoji, Settlement ====================

    public MatchWarResult joinOrEnterWar(UserInfo user, long actId, boolean isFirstJoin) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            ensureWarInstanceActive(s);
            if (!s.joinedWar) {
                s.joinedWar = true;
                s.matchCount += 1;
                s.bpMatchScore = Math.min(1000, s.bpMatchScore + 100);
                s.bpScore += 100;
                incrementTaskProgress(s, 1, 1);
            }
            advanceQueueAndBattleTimers(s);
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult syncMapData(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            ensureWarInstanceActive(s);
            advanceQueueAndBattleTimers(s);
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult moveTroop(UserInfo user, long actId, long toNodeId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            ensureWarInstanceActive(s);
            advanceQueueAndBattleTimers(s);
            long validTarget = findNodeJson(s, toNodeId) != null ? toNodeId : 3L;
            if (s.battleSoldiers.isEmpty()) {
                s.battleSoldiers = new LinkedHashMap<Integer, Integer>(
                        s.preSoldiers.isEmpty() ? defaultMirrorArmy() : s.preSoldiers);
            }
            s.troopFromNodeId = s.troopNodeId > 0L ? s.troopNodeId : MW_SELF_BASE_NODE_ID;
            s.troopNodeId = validTarget;
            s.troopState = TROOP_STATE_IN_MARCH;
            s.troopMarchTotalSec = MW_MARCH_SECONDS;
            s.troopMarchEndTime = nowSec() + MW_MARCH_SECONDS;
            s.troopWithdraw = (validTarget == MW_SELF_BASE_NODE_ID);
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult backHome(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            ensureWarInstanceActive(s);
            int cost = getBackHomeCostMojo(s);
            if (cost > 0) {
                tryPayMojo(user, cost);
            }
            s.backHomeCount += 1;
            s.troopFromNodeId = MW_SELF_BASE_NODE_ID;
            s.troopNodeId = MW_SELF_BASE_NODE_ID;
            s.troopState = TROOP_STATE_IN_NODE;
            s.troopMarchEndTime = 0L;
            s.troopMarchTotalSec = 0;
            s.troopWithdraw = false;
            healAllWoundedAtBase(s);
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult spyNode(UserInfo user, long actId, long nodeId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            ensureWarInstanceActive(s);
            tryPayMojo(user, MW_SPY_PRICE);
            JSONObject node = findNodeJson(s, nodeId);
            if (node == null && !s.mapNodes.isEmpty()) {
                node = s.mapNodes.getJSONObject(0);
            }
            if (node != null) {
                node.put("s_t", nowSec() + MW_SPY_DURATION_SEC);
                res.spiedNode = jsonToMapNode(node);
            }
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult setTroop(UserInfo user, long actId, List<Integer> soldiersFlat, long fighterId, List<Integer> itemGids) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            ensureWarInstanceActive(s);
            Map<Integer, Integer> parsed = flatListToSoldierMap(soldiersFlat);
            if (!parsed.isEmpty()) {
                s.battleSoldiers = parsed;
            } else if (s.battleSoldiers.isEmpty()) {
                s.battleSoldiers = new LinkedHashMap<Integer, Integer>(
                        s.preSoldiers.isEmpty() ? defaultMirrorArmy() : s.preSoldiers);
            }
            if (fighterId >= 0L) {
                s.battleFighterId = fighterId;
            }
            if (itemGids != null) {
                for (Integer g : itemGids) {
                    if (g != null && g.intValue() > 0 && !s.troopItems.contains(g)) {
                        s.troopItems.add(g);
                    }
                }
            }
            if (s.troopState == TROOP_STATE_NO_ARMY) {
                s.troopState = TROOP_STATE_IN_NODE;
                s.troopNodeId = MW_SELF_BASE_NODE_ID;
            }
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult useItem(UserInfo user, long actId, int gid, int count, boolean useMojo, long targetNodeId, long troopId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            ensureWarInstanceActive(s);
            int useCnt = Math.max(1, count);

            if (isValidMwItemGid(gid)) {
                int bagCnt = s.itemBag.containsKey(gid) ? s.itemBag.get(gid).intValue() : 0;
                if (bagCnt >= useCnt) {
                    s.itemBag.put(gid, bagCnt - useCnt);
                } else {
                    // buyAndUse fallback
                    int bought = s.itemBuyCounts.containsKey(gid) ? s.itemBuyCounts.get(gid).intValue() : 0;
                    int[] cost = computeItemNextCost(gid, bought);
                    if (cost[0] == GlobalType.mojo.id()) {
                        tryPayMojo(user, cost[1]);
                    } else if (s.coins >= cost[1]) {
                        s.coins -= cost[1];
                    }
                    s.itemBuyCounts.put(gid, bought + 1);
                }
                int used = s.itemUseCounts.containsKey(gid) ? s.itemUseCounts.get(gid).intValue() : 0;
                s.itemUseCounts.put(gid, used + useCnt);

                int pts = getItemPoints(gid);
                s.battleScore += pts;
                s.team1Score = Math.min(MW_END_SCORE, s.team1Score + pts / 2);
                s.bpFightScore = Math.min(1500, s.bpFightScore + 20);
                s.bpScore += 20;
                incrementTaskProgress(s, 3, pts);

                if (gid == MW_ITEM_NODE_STRENGTHEN || gid == MW_ITEM_NODE_WEAKEN) {
                    long nid = targetNodeId > 0L ? targetNodeId : s.troopNodeId;
                    JSONObject node = findNodeJson(s, nid);
                    if (node != null) {
                        JSONArray buffs = node.getJSONArray("buff");
                        if (buffs == null) {
                            buffs = new JSONArray();
                            node.put("buff", buffs);
                        }
                        int expireSec = (int) (nowSec() + 300L);
                        buffs.add(Integer.valueOf(gid));
                        buffs.add(Integer.valueOf(expireSec));
                    }
                } else {
                    if (!s.troopItems.contains(Integer.valueOf(gid))) {
                        s.troopItems.add(Integer.valueOf(gid));
                    }
                }
            } else if (s.troopState == TROOP_STATE_IN_MARCH) {
                // March speed-up item: halve remaining march time or complete immediately
                long now = nowSec();
                long rem = Math.max(0L, s.troopMarchEndTime - now);
                s.troopMarchEndTime = rem <= 2L ? now : (now + rem / 2L);
                advanceQueueAndBattleTimers(s);
            }

            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.updatedItems = buildItemViews(s);
        }
        return res;
    }

    public MatchWarResult healHospital(UserInfo user, long actId, List<Integer> soldiersFlat, boolean directComplete, boolean useMojo) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            Map<Integer, Integer> req = flatListToSoldierMap(soldiersFlat);
            if (req.isEmpty()) {
                req = new LinkedHashMap<Integer, Integer>(s.battleWounded);
            }
            Map<Integer, Integer> moved = new LinkedHashMap<Integer, Integer>();
            for (Map.Entry<Integer, Integer> e : req.entrySet()) {
                int gid = e.getKey().intValue();
                int avail = s.battleWounded.containsKey(gid) ? s.battleWounded.get(gid).intValue() : 0;
                int take = Math.min(avail, Math.max(0, e.getValue().intValue()));
                if (take <= 0) continue;
                s.battleWounded.put(gid, avail - take);
                moved.put(gid, take);
                if (directComplete || useMojo) {
                    int prev = s.battleSoldiers.containsKey(gid) ? s.battleSoldiers.get(gid).intValue() : 0;
                    s.battleSoldiers.put(gid, prev + take);
                } else {
                    int prevT = s.battleTreatment.containsKey(gid) ? s.battleTreatment.get(gid).intValue() : 0;
                    s.battleTreatment.put(gid, prevT + take);
                }
            }
            if (!directComplete && !useMojo && !moved.isEmpty()) {
                s.treatmentEndTime = nowSec() + 30L;
                res.speedUpTime = 30;
            } else {
                res.speedUpTime = 0;
            }
            res.healedSoldiers = soldierMapToFlatList(moved);
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult hospitalHarvest(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            for (Map.Entry<Integer, Integer> e : s.battleTreatment.entrySet()) {
                int gid = e.getKey().intValue();
                int cnt = e.getValue().intValue();
                if (cnt > 0) {
                    int prev = s.battleSoldiers.containsKey(gid) ? s.battleSoldiers.get(gid).intValue() : 0;
                    s.battleSoldiers.put(gid, prev + cnt);
                }
            }
            s.battleTreatment.clear();
            s.treatmentEndTime = 0L;
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult speedUpHospital(UserInfo user, long actId, boolean useMojo) {
        MatchWarResult res = hospitalHarvest(user, actId);
        res.speedUpTime = 0;
        return res;
    }

    public MatchWarResult leaveOrQuitWar(UserInfo user, long actId, boolean isQuit) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            if (isQuit) {
                s.hasWar = false;
                s.joinedWar = false;
                s.pvpInQueue = false;
                s.pvpTeamMatching = false;
            }
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult endWar(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            int before = s.ladderScore;
            int t1 = Math.max(1500, s.team1Score);
            int t2 = Math.max(900, s.team2Score);
            boolean win = t1 >= t2;
            int delta = win ? 35 : -10;
            int after = Math.max(0, before + delta);

            s.ladderScore = after;
            if (after > s.maxLadderScore) s.maxLadderScore = after;
            if (win) {
                s.winCount += 1;
                incrementTaskProgress(s, 2, 1);
            }
            s.bpScore += 80;
            s.bpFightScore = Math.min(1500, s.bpFightScore + 80);

            long wid = s.currentWarId > 0L ? s.currentWarId : (900300L + (nowSec() % 50000L));
            JSONObject rec = new JSONObject();
            rec.put("w_id", wid);
            rec.put("s", delta);
            rec.put("t", nowSec());
            rec.put("win", win ? 1 : 0);
            rec.put("amp", 0);
            JSONArray nextRecs = new JSONArray();
            nextRecs.add(rec);
            for (int i = 0; i < s.pvpRecords.size() && nextRecs.size() < MW_MAX_RECORDS; i++) {
                nextRecs.add(s.pvpRecords.get(i));
            }
            s.pvpRecords = nextRecs;

            s.hasWar = false;
            s.joinedWar = false;
            s.pvpInQueue = false;
            s.pvpTeamMatching = false;
            s.autoMarching = false;
            s.autoMarchEnterMs = 0L;
            s.autoMarchTotalMs = 0L;
            saveState(s);

            res.beforeLadderScore = before;
            res.afterLadderScore = after;
            res.endTeam1Score = t1;
            res.endTeam2Score = t2;
            res.endWinTeam = win ? 1 : 2;
            res.endAutoPunish = 0;
            res.state = s;
            res.myAlliance = myAlli;
        }
        return res;
    }

    public MatchWarResult sendChat(UserInfo user, long actId, int scope, String message, int cmd, long atUid, int gif) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            long chatId = nowMs();
            ViewMWChat vc = new ViewMWChat();
            vc.id = Long.valueOf(chatId);
            vc.msgType = Integer.valueOf(0);
            vc.chatType = Integer.valueOf(0);
            vc.scope = Integer.valueOf(cmd > 0 ? 0 : (scope == 1 ? 1 : 0));
            vc.teamId = Integer.valueOf(1);
            vc.atUid = Long.valueOf(Math.max(0L, atUid));
            vc.gif = Integer.valueOf(Math.max(0, gif));
            vc.time = Long.valueOf(nowSec());
            vc.originalMessage = message != null ? message : "";
            vc.translatedMessage = "";
            vc.commandType = Integer.valueOf(Math.max(0, cmd));
            if (cmd > 0) {
                vc.s1 = message != null ? message : "7";
            }
            ViewMWChatSender sender = new ViewMWChatSender();
            sender.id = Long.valueOf(user.getId());
            sender.nick = user.getName() != null && !user.getName().isEmpty() ? user.getName() : ("Commander#" + user.getId());
            sender.serverId = Integer.valueOf(myAlli.serverId);
            sender.icon = Long.valueOf(1L + (Math.abs(user.getId()) % 6L));
            sender.customIcon = Long.valueOf(0L);
            sender.iconBox = Integer.valueOf(0);
            sender.iconBoxLevel = Integer.valueOf(0);
            sender.allianceRank = Integer.valueOf(4);
            sender.language = Integer.valueOf(1);
            vc.sender = sender;

            JSONObject saved = new JSONObject();
            saved.put("id", chatId);
            saved.put("scope", vc.scope);
            saved.put("om", vc.originalMessage);
            saved.put("cmd", vc.commandType);
            saved.put("t", vc.time);
            saved.put("uid", user.getId());
            saved.put("nick", sender.nick);
            s.chatHistory.add(saved);
            while (s.chatHistory.size() > MW_MAX_CHAT_HISTORY) {
                s.chatHistory.remove(0);
            }
            saveState(s);

            res.lastChat = vc;
            res.state = s;
            res.myAlliance = myAlli;
        }
        return res;
    }

    public MatchWarResult translateChat(UserInfo user, long actId, long chatId, String language) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            String orig = "";
            for (int i = s.chatHistory.size() - 1; i >= 0; i--) {
                JSONObject c = s.chatHistory.getJSONObject(i);
                if (c != null && c.getLongValue("id") == chatId) {
                    orig = c.getString("om");
                    break;
                }
            }
            ViewMWChat vc = new ViewMWChat();
            vc.id = Long.valueOf(chatId);
            vc.msgType = Integer.valueOf(0);
            vc.scope = Integer.valueOf(0);
            vc.teamId = Integer.valueOf(1);
            vc.time = Long.valueOf(nowSec());
            vc.originalMessage = orig;
            vc.translatedMessage = orig.isEmpty() ? "" : orig;
            vc.commandType = Integer.valueOf(0);
            res.lastChat = vc;
            res.state = s;
            res.myAlliance = myAlli;
        }
        return res;
    }

    public MatchWarResult cancelAutoMarch(UserInfo user, long actId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            if (s.autoMarching && s.autoMarchEnterMs > 0L) {
                s.autoMarchTotalMs += Math.max(0L, nowMs() - s.autoMarchEnterMs);
            }
            s.autoMarching = false;
            s.autoMarchEnterMs = 0L;
            saveState(s);
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    public MatchWarResult sendEmoji(UserInfo user, long actId, long nodeId, int emojiId) {
        MatchWarResult res = new MatchWarResult();
        res.actId = resolveActId(actId);
        synchronized (lockFor(user.getId())) {
            MatchWarState s = loadOrInitState(user, res.actId);
            res.emojiNodeId = nodeId > 0L ? nodeId : MW_SELF_BASE_NODE_ID;
            res.emojiId = emojiId > 0 ? emojiId : 1;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
        }
        return res;
    }

    // ==================== View Builders ====================

    public ViewUserSimple buildUserSimple(long uid, String fallbackName, int srvId,
                                          long alliId, String alliShort, String alliFull,
                                          String alliFlag, int power, int rankIndex, long rankScore) {
        ViewUserSimple out = new ViewUserSimple();
        ViewUserSimple base = null;
        try {
            if (ViewService.instance != null && uid > 0L && uid < 9000000L) {
                base = ViewService.instance.createSimplestUserInfoView(uid);
            }
        } catch (Throwable ignored) {
            base = null;
        }
        if (base != null) {
            out.id = base.id;
            out.level = base.level;
            out.cityLevel = base.cityLevel;
            out.name = base.name;
            out.power = base.power;
            out.allianceId = base.allianceId;
            out.allianceFullName = base.allianceFullName;
            out.allianceShortName = base.allianceShortName;
            out.allianceFlag = base.allianceFlag != null ? normalizeCommaFlag(base.allianceFlag) : null;
            out.vip = base.vip;
            out.icon = base.icon;
            out.customIcon = base.customIcon;
            out.serverId = base.serverId;
            out.x = base.x;
            out.y = base.y;
            out.iconBox = base.iconBox;
            out.battleTechs = base.battleTechs;
        }
        if (out.id == null) out.id = Long.valueOf(uid);
        if (out.level == null || out.level.intValue() <= 0) out.level = Integer.valueOf(30);
        if (out.cityLevel == null || out.cityLevel.intValue() <= 0) out.cityLevel = Integer.valueOf(30);
        if (out.name == null || out.name.isEmpty()) {
            out.name = (fallbackName != null && !fallbackName.isEmpty()) ? fallbackName : ("Commander#" + uid);
        }
        if (out.power == null || out.power.intValue() <= 0) {
            out.power = Integer.valueOf(power > 0 ? power : 5500000);
        }
        out.allianceId = Long.valueOf(alliId);
        if (out.allianceShortName == null || out.allianceShortName.isEmpty()) {
            out.allianceShortName = alliShort != null ? alliShort : "";
        }
        if (out.allianceFullName == null || out.allianceFullName.isEmpty()) {
            out.allianceFullName = alliFull != null ? alliFull : "";
        }
        out.allianceFlag = normalizeCommaFlag(out.allianceFlag != null ? out.allianceFlag : alliFlag);
        if (out.icon == null) out.icon = Long.valueOf(1L + (Math.abs(uid) % 6L));
        if (out.iconBox == null) out.iconBox = Integer.valueOf(0);
        if (out.vip == null) out.vip = Integer.valueOf(10);
        out.serverId = Integer.valueOf(srvId > 0 ? srvId : serverId());
        if (out.x == null) out.x = Integer.valueOf(500);
        if (out.y == null) out.y = Integer.valueOf(500);
        out.commonRankIndex = Integer.valueOf(rankIndex);
        out.commnRankScore = Long.valueOf(Math.max(0L, rankScore));
        out.rankScore = Integer.valueOf((int) Math.min(Integer.MAX_VALUE, Math.max(0L, rankScore)));
        if (out.battleTechs == null || out.battleTechs.isEmpty()) {
            out.battleTechs = defaultTechAttrs();
        }
        return out;
    }

    public ViewMWSchedule buildCurrentSchedule(MatchWarState s) {
        long now = nowSec();
        ViewMWSchedule sch = new ViewMWSchedule();
        sch.season = Integer.valueOf(s.seasonId);
        sch.round = Integer.valueOf(s.roundId);

        // Stage 0 = preview (past), Stage 1 = active combat/match (NOW), Stage 2 = display/ended (future)
        ViewMWScheduleSlot st0 = new ViewMWScheduleSlot();
        st0.stage = Integer.valueOf(0);
        st0.startTime = Long.valueOf(now - 86400L * 2L);
        st0.endTime = Long.valueOf(now - 86400L);
        sch.items.add(st0);

        ViewMWScheduleSlot st1 = new ViewMWScheduleSlot();
        st1.stage = Integer.valueOf(1);
        st1.startTime = Long.valueOf(now - 86400L);
        st1.endTime = Long.valueOf(now + 86400L * 6L);
        sch.items.add(st1);

        ViewMWScheduleSlot st2 = new ViewMWScheduleSlot();
        st2.stage = Integer.valueOf(2);
        st2.startTime = Long.valueOf(now + 86400L * 6L);
        st2.endTime = Long.valueOf(now + 86400L * 7L);
        sch.items.add(st2);

        // Active match slot covering NOW so MW_Data:IsWarActive() == true immediately!
        ViewMWScheduleSlot mt1 = new ViewMWScheduleSlot();
        mt1.stage = Integer.valueOf(1);
        mt1.startTime = Long.valueOf(now - 3600L);
        mt1.endTime = Long.valueOf(now + 10800L);
        sch.matchTimes.add(mt1);

        ViewMWScheduleSlot mt2 = new ViewMWScheduleSlot();
        mt2.stage = Integer.valueOf(1);
        mt2.startTime = Long.valueOf(now + 14400L);
        mt2.endTime = Long.valueOf(now + 28800L);
        sch.matchTimes.add(mt2);
        return sch;
    }

    public List<ViewMWSchedule> buildAllSchedules(MatchWarState s) {
        List<ViewMWSchedule> list = new ArrayList<ViewMWSchedule>();
        long now = nowSec();
        for (int round = 1; round <= 3; round++) {
            if (round == s.roundId) {
                list.add(buildCurrentSchedule(s));
            } else {
                long offset = (round - s.roundId) * 86400L * 7L;
                ViewMWSchedule sch = new ViewMWSchedule();
                sch.season = Integer.valueOf(s.seasonId);
                sch.round = Integer.valueOf(round);
                for (int st = 0; st <= 2; st++) {
                    ViewMWScheduleSlot slot = new ViewMWScheduleSlot();
                    slot.stage = Integer.valueOf(st);
                    slot.startTime = Long.valueOf(now + offset + (st - 1) * 86400L);
                    slot.endTime = Long.valueOf(now + offset + (st == 1 ? 86400L * 6L : (st * 86400L)));
                    sch.items.add(slot);
                }
                list.add(sch);
            }
        }
        return list;
    }

    public List<ViewMWTeamMember> buildTeamMembers(MatchWarState s) {
        List<ViewMWTeamMember> list = new ArrayList<ViewMWTeamMember>();
        if (s.pvpTeamMembers != null) {
            for (int i = 0; i < s.pvpTeamMembers.size(); i++) {
                JSONObject obj = s.pvpTeamMembers.getJSONObject(i);
                if (obj != null) {
                    list.add(jsonToTeamMember(obj));
                }
            }
        }
        return list;
    }

    private ViewMWTeamMember jsonToTeamMember(JSONObject obj) {
        ViewMWTeamMember m = new ViewMWTeamMember();
        m.uid = Long.valueOf(obj.getLongValue("uid"));
        m.name = asStr(obj.get("name"), "Commander");
        m.serverId = Integer.valueOf(obj.getIntValue("sid"));
        m.power = Integer.valueOf(obj.getIntValue("power"));
        m.powerScore = Integer.valueOf(obj.getIntValue("ps"));
        m.isLeader = Boolean.valueOf(obj.getBooleanValue("leader"));
        m.allianceShortName = asStr(obj.get("asn"), "");
        m.icon = Long.valueOf(obj.getLongValue("icon"));
        m.customIcon = Long.valueOf(obj.getLongValue("cus_icon"));
        return m;
    }

    public List<ViewMWInviteRecord> buildInviteRecords(MatchWarState s) {
        List<ViewMWInviteRecord> list = new ArrayList<ViewMWInviteRecord>();
        if (s.invites != null) {
            for (int i = 0; i < s.invites.size(); i++) {
                JSONObject o = s.invites.getJSONObject(i);
                if (o == null) continue;
                ViewMWInviteRecord rec = new ViewMWInviteRecord();
                rec.inviteId = Long.valueOf(o.getLongValue("iid"));
                rec.inviterId = Long.valueOf(o.getLongValue("irid"));
                rec.inviterName = asStr(o.get("irname"), "Commander");
                rec.inviterPower = Integer.valueOf(o.getIntValue("irsc"));
                rec.inviterServerId = Integer.valueOf(o.getIntValue("irsid"));
                rec.createTime = Long.valueOf(o.getLongValue("ct"));
                rec.status = Integer.valueOf(o.getIntValue("st"));
                list.add(rec);
            }
        }
        return list;
    }

    public List<ViewMWStageReward> buildBpStages(MatchWarState s) {
        List<ViewMWStageReward> list = new ArrayList<ViewMWStageReward>();
        for (int lv = 1; lv <= MW_BP_MAX_LEVEL; lv++) {
            int reqScore = lv * MW_BP_SCORE_STEP;
            long bit = 1L << (lv - 1);
            boolean reached = s.bpScore >= reqScore;

            // Free tier (rank = 0 -> id = lv * 10)
            ViewMWStageReward freeTier = new ViewMWStageReward();
            freeTier.id = Integer.valueOf(lv * 10);
            freeTier.stageId = Integer.valueOf(lv);
            freeTier.point = Integer.valueOf(reqScore);
            freeTier.point2 = Integer.valueOf(0);
            boolean freeClaimed = (s.bpFreeClaimedMask & bit) != 0L;
            freeTier.state = Integer.valueOf(freeClaimed ? 2 : (reached ? 1 : 0));
            freeTier.rewards = buildBpFreeRewards(lv);
            freeTier.newTip = Boolean.FALSE;
            freeTier.shineTip = Boolean.FALSE;
            freeTier.locked = Integer.valueOf(0);
            list.add(freeTier);

            // Paid tier (rank = 1 -> id = lv * 10 + 1)
            ViewMWStageReward paidTier = new ViewMWStageReward();
            paidTier.id = Integer.valueOf(lv * 10 + 1);
            paidTier.stageId = Integer.valueOf(lv);
            paidTier.point = Integer.valueOf(reqScore);
            paidTier.point2 = Integer.valueOf(0);
            boolean paidClaimed = (s.bpPaidClaimedMask & bit) != 0L;
            paidTier.state = Integer.valueOf(paidClaimed ? 2 : (s.bpUnlocked && reached ? 1 : 0));
            paidTier.rewards = buildBpPaidRewards(lv);
            paidTier.newTip = Boolean.FALSE;
            paidTier.shineTip = Boolean.valueOf(lv % 5 == 0);
            paidTier.locked = Integer.valueOf(s.bpUnlocked ? 0 : 1);
            list.add(paidTier);
        }
        return list;
    }

    public boolean hasBpRedDot(MatchWarState s) {
        for (int lv = 1; lv <= MW_BP_MAX_LEVEL; lv++) {
            if (s.bpScore < lv * MW_BP_SCORE_STEP) break;
            long bit = 1L << (lv - 1);
            if ((s.bpFreeClaimedMask & bit) == 0L) return true;
            if (s.bpUnlocked && (s.bpPaidClaimedMask & bit) == 0L) return true;
        }
        return false;
    }

    public List<ViewMWStageReward> buildPaymentMilestones(MatchWarState s) {
        List<ViewMWStageReward> list = new ArrayList<ViewMWStageReward>();
        for (int i = 0; i < MW_PAY_MILESTONE_POINTS.length; i++) {
            int stageId = i + 1;
            int pts = MW_PAY_MILESTONE_POINTS[i];
            boolean claimed = (s.payMileClaimedMask & (1 << i)) != 0;
            boolean reached = s.payMileScore >= pts;
            ViewMWStageReward sr = new ViewMWStageReward();
            sr.id = Integer.valueOf(stageId);
            sr.stageId = Integer.valueOf(stageId);
            sr.point = Integer.valueOf(pts);
            sr.point2 = Integer.valueOf(0);
            sr.state = Integer.valueOf(claimed ? 2 : (reached ? 1 : 0));
            sr.rewards = buildPayMilestoneRewards(stageId);
            sr.newTip = Boolean.FALSE;
            sr.shineTip = Boolean.valueOf(stageId == MW_PAY_MILESTONE_POINTS.length);
            sr.locked = Integer.valueOf(0);
            list.add(sr);
        }
        return list;
    }

    public List<ViewMWStageReward> buildSeasonRewards(MatchWarState s) {
        List<ViewMWStageReward> list = new ArrayList<ViewMWStageReward>();
        for (int[] tier : MW_LADDER_TIERS) {
            int stageId = tier[0];
            int minScore = tier[3];
            long bit = 1L << (stageId - 1);
            boolean claimed = (s.seasonClaimedMask & bit) != 0L;
            boolean reached = s.maxLadderScore >= minScore;
            ViewMWStageReward sr = new ViewMWStageReward();
            sr.id = Integer.valueOf(stageId);
            sr.stageId = Integer.valueOf(stageId);
            sr.point = Integer.valueOf(minScore);
            sr.point2 = Integer.valueOf(tier[4]);
            sr.state = Integer.valueOf(claimed ? 2 : (reached ? 1 : 0));
            sr.rewards = buildLadderTierRewards(stageId);
            sr.newTip = Boolean.FALSE;
            sr.shineTip = Boolean.valueOf(tier[5] > 0);
            sr.locked = Integer.valueOf(0);
            list.add(sr);
        }
        return list;
    }

    public List<ViewMWCommonTask> buildTasks(MatchWarState s) {
        List<ViewMWCommonTask> list = new ArrayList<ViewMWCommonTask>();
        for (int[] sp : MW_TASK_SPECS) {
            int id = sp[0];
            int type = sp[2];
            int target = sp[3];
            int prog = s.taskProgress.containsKey(id) ? s.taskProgress.get(id).intValue() : 0;
            boolean claimed = (s.taskClaimedMask & (1 << (id - 1))) != 0;
            ViewMWCommonTask t = new ViewMWCommonTask();
            t.id = Integer.valueOf(id);
            t.progress = Integer.valueOf(Math.min(prog, target));
            t.target = Integer.valueOf(target);
            t.type = Integer.valueOf(type);
            t.state = Integer.valueOf(claimed ? 2 : (prog >= target ? 1 : 0));
            list.add(t);
        }
        return list;
    }

    public boolean hasTaskOrSeasonRedDot(MatchWarState s) {
        for (int[] sp : MW_TASK_SPECS) {
            int id = sp[0];
            int target = sp[3];
            int prog = s.taskProgress.containsKey(id) ? s.taskProgress.get(id).intValue() : 0;
            if ((s.taskClaimedMask & (1 << (id - 1))) == 0 && prog >= target) return true;
        }
        for (int[] tier : MW_LADDER_TIERS) {
            long bit = 1L << (tier[0] - 1);
            if ((s.seasonClaimedMask & bit) == 0L && s.maxLadderScore >= tier[3]) return true;
        }
        return false;
    }

    public List<ViewMWCampWarGoal> buildStageGoals(MatchWarState s) {
        List<ViewMWCampWarGoal> list = new ArrayList<ViewMWCampWarGoal>();
        for (int i = 0; i < MW_STAGE_GOAL_THRESHOLDS.length; i++) {
            int idx = i + 1;
            int max = MW_STAGE_GOAL_THRESHOLDS[i];
            boolean claimed = (s.stageGoalClaimedMask & (1 << i)) != 0;
            ViewMWCampWarGoal g = new ViewMWCampWarGoal();
            g.index = Integer.valueOf(idx);
            g.cur = Integer.valueOf((int) Math.min(s.battleScore, (long) max));
            g.max = Integer.valueOf(max);
            g.status = Integer.valueOf(claimed ? 2 : (s.battleScore >= max ? 1 : 0));
            g.rewards = buildStageGoalRewards(idx);
            list.add(g);
        }
        return list;
    }

    public List<ViewMWItem> buildItemViews(MatchWarState s) {
        List<ViewMWItem> list = new ArrayList<ViewMWItem>();
        for (int gid : MW_ALL_ITEM_GIDS) {
            ViewMWItem it = new ViewMWItem();
            it.gid = Integer.valueOf(gid);
            it.count = Integer.valueOf(s.itemBag.containsKey(gid) ? s.itemBag.get(gid).intValue() : 0);
            it.buyCount = Integer.valueOf(s.itemBuyCounts.containsKey(gid) ? s.itemBuyCounts.get(gid).intValue() : 0);
            it.useCount = Integer.valueOf(s.itemUseCounts.containsKey(gid) ? s.itemUseCounts.get(gid).intValue() : 0);
            list.add(it);
        }
        return list;
    }

    public List<ViewMWPvpRecord> buildPvpRecords(MatchWarState s) {
        List<ViewMWPvpRecord> list = new ArrayList<ViewMWPvpRecord>();
        if (s.pvpRecords != null) {
            for (int i = 0; i < s.pvpRecords.size(); i++) {
                JSONObject o = s.pvpRecords.getJSONObject(i);
                if (o == null) continue;
                ViewMWPvpRecord r = new ViewMWPvpRecord();
                r.warId = Long.valueOf(o.getLongValue("w_id"));
                r.scoreDelta = Integer.valueOf(o.getIntValue("s"));
                r.time = Long.valueOf(o.getLongValue("t"));
                r.win = Integer.valueOf(o.getIntValue("win"));
                r.managePunish = Integer.valueOf(o.getIntValue("amp"));
                list.add(r);
            }
        }
        return list;
    }

    public ViewRankUserInfo buildStarRank(UserInfo user, MatchWarState s, AllianceIdentity myAlli) {
        List<ViewUserSimple> list = new ArrayList<ViewUserSimple>();
        Set<Long> seen = new HashSet<Long>();

        // Pull real players from DB first
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT user_id, ladder_score FROM doomsday_game1.user_match_war WHERE act_id=? ORDER BY ladder_score DESC LIMIT 20",
                    s.actId);
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    long rUid = asLong(r.get("user_id"));
                    int sc = asInt(r.get("ladder_score"));
                    if (rUid <= 0L || seen.contains(Long.valueOf(rUid))) continue;
                    seen.add(Long.valueOf(rUid));
                    boolean isSelf = (rUid == user.getId());
                    list.add(buildUserSimple(
                            rUid,
                            isSelf ? user.getName() : lookupUserName(rUid, null),
                            myAlli.serverId,
                            myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                            6800000, 1, isSelf ? s.ladderScore : sc));
                }
            }
        } catch (Throwable ignored) {
        }

        if (!seen.contains(Long.valueOf(user.getId()))) {
            list.add(buildUserSimple(
                    user.getId(), user.getName(), myAlli.serverId,
                    myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                    6800000, 1, s.ladderScore));
            seen.add(Long.valueOf(user.getId()));
        }

        for (int i = 0; i < MW_SIM_UIDS.length; i++) {
            list.add(buildUserSimple(
                    MW_SIM_UIDS[i], MW_SIM_NAMES[i], myAlli.serverId + (i % 2),
                    830001L + i, MW_SIM_ALLI_SHORTS[i], MW_SIM_ALLI_NAMES[i], MW_SIM_FLAGS[i],
                    MW_SIM_POWERS[i], i + 1, MW_SIM_LADDER_SCORES[i]));
        }

        return finalizeRankUserInfo(s.actId, user.getId(), list);
    }

    public ViewRankUserInfo buildBattleScoreRank(UserInfo user, MatchWarState s, AllianceIdentity myAlli, long warId) {
        List<ViewUserSimple> list = new ArrayList<ViewUserSimple>();
        // Note: in-war MW_ScoreRankItem colors allies by user.allianceId == MW_Data.alliNodeId (1 = self camp, 2 = enemy camp)
        list.add(buildUserSimple(
                user.getId(), user.getName(), myAlli.serverId,
                MW_SELF_BASE_NODE_ID, myAlli.shortName, myAlli.name, myAlli.flag,
                6800000, 1, s.battleScore));
        for (int i = 0; i < MW_SIM_UIDS.length; i++) {
            long campId = (i < 4) ? MW_SELF_BASE_NODE_ID : MW_ENEMY_BASE_NODE_ID;
            list.add(buildUserSimple(
                    MW_SIM_UIDS[i], MW_SIM_NAMES[i], myAlli.serverId + (i % 2),
                    campId, MW_SIM_ALLI_SHORTS[i], MW_SIM_ALLI_NAMES[i], MW_SIM_FLAGS[i],
                    MW_SIM_POWERS[i], i + 1, MW_SIM_BATTLE_SCORES[i]));
        }
        return finalizeRankUserInfo(warId > 0L ? warId : s.currentWarId, user.getId(), list);
    }

    private ViewRankUserInfo finalizeRankUserInfo(long id, long selfUid, List<ViewUserSimple> list) {
        Collections.sort(list, new Comparator<ViewUserSimple>() {
            @Override
            public int compare(ViewUserSimple a, ViewUserSimple b) {
                long sa = a.commnRankScore != null ? a.commnRankScore.longValue() : 0L;
                long sb = b.commnRankScore != null ? b.commnRankScore.longValue() : 0L;
                return Long.compare(sb, sa);
            }
        });
        ViewUserSimple self = null;
        for (int i = 0; i < list.size(); i++) {
            ViewUserSimple u = list.get(i);
            u.commonRankIndex = Integer.valueOf(i + 1);
            if (u.id != null && u.id.longValue() == selfUid) {
                self = u;
            }
        }
        ViewRankUserInfo info = new ViewRankUserInfo();
        info.id = id;
        info.timestamp = (int) nowSec();
        info.ranks = list;
        info.info = self != null ? self : (list.isEmpty() ? null : list.get(0));
        return info;
    }

    public List<ViewUserSimple> buildTop3Users(UserInfo user, MatchWarState s, AllianceIdentity myAlli) {
        ViewRankUserInfo rank = buildBattleScoreRank(user, s, myAlli, s.currentWarId);
        List<ViewUserSimple> top3 = new ArrayList<ViewUserSimple>();
        if (rank.ranks != null) {
            for (int i = 0; i < Math.min(3, rank.ranks.size()); i++) {
                top3.add(rank.ranks.get(i));
            }
        }
        return top3;
    }

    public List<ViewAlliance> buildWarAlliances(MatchWarState s, AllianceIdentity myAlli) {
        List<ViewAlliance> list = new ArrayList<ViewAlliance>();
        // CRITICAL: id=1 matches nodes[1].alliance (Blue / Self Camp), id=2 matches nodes[2].alliance (Red / Enemy Camp)
        ViewAlliance blue = new ViewAlliance();
        blue.id = MW_SELF_BASE_NODE_ID;
        blue.shortName = myAlli.shortName;
        blue.name = myAlli.name;
        blue.flag = normalizeCommaFlag(myAlli.flag);
        blue.serverId = Integer.valueOf(myAlli.serverId);
        blue.power = Long.valueOf(myAlli.power);
        blue.memberCount = Integer.valueOf(5);
        blue.maxMemberCount = Integer.valueOf(15);
        blue.rank = Integer.valueOf(1);
        blue.commonRankIndex = Integer.valueOf(1);
        blue.commnRankScore = Long.valueOf(s.team1Score);
        list.add(blue);

        ViewAlliance red = new ViewAlliance();
        red.id = MW_ENEMY_BASE_NODE_ID;
        red.shortName = "CRM";
        red.name = "Crimson Legion";
        red.flag = "2,3,1";
        red.serverId = Integer.valueOf(myAlli.serverId + 1);
        red.power = Long.valueOf(52000000L);
        red.memberCount = Integer.valueOf(5);
        red.maxMemberCount = Integer.valueOf(15);
        red.rank = Integer.valueOf(2);
        red.commonRankIndex = Integer.valueOf(2);
        red.commnRankScore = Long.valueOf(s.team2Score);
        list.add(red);
        return list;
    }

    public ViewMWMapNode jsonToMapNode(JSONObject o) {
        ViewMWMapNode n = new ViewMWMapNode();
        n.id = Long.valueOf(o.getLongValue("id"));
        n.level = Integer.valueOf(o.getIntValue("lv"));
        n.alliance = Long.valueOf(o.getLongValue("alli"));
        n.battleId = Long.valueOf(o.getLongValue("bid"));
        n.inBattle = Boolean.valueOf(o.getBooleanValue("ib"));
        n.allianceInBattle = Boolean.valueOf(o.getBooleanValue("aib"));
        n.hasDefend = Boolean.valueOf(o.getBooleanValue("h_d"));
        n.defenders = Integer.valueOf(o.getIntValue("def"));
        n.attackMarchingCount = Integer.valueOf(o.getIntValue("a_c"));
        n.defenceMarchingCount = Integer.valueOf(o.getIntValue("d_c"));
        n.spyTime = Long.valueOf(o.getLongValue("s_t"));
        n.bountyScore = Integer.valueOf(o.getIntValue("b_s"));
        n.baseScore = Integer.valueOf(o.getIntValue("b_sc"));
        JSONArray buffs = o.getJSONArray("buff");
        if (buffs != null) {
            long now = nowSec();
            for (int i = 0; i + 1 < buffs.size(); i += 2) {
                int gid = buffs.getIntValue(i);
                int exp = buffs.getIntValue(i + 1);
                if (gid > 0 && exp > now) {
                    n.buffs.add(Integer.valueOf(gid));
                    n.buffs.add(Integer.valueOf(exp));
                }
            }
        }
        return n;
    }

    public ViewMWMapData buildMapData(UserInfo user, MatchWarState s, AllianceIdentity myAlli) {
        ViewMWMapData md = new ViewMWMapData();
        md.serverId = Integer.valueOf(myAlli.serverId);
        md.nodeId = Long.valueOf(s.troopNodeId);
        md.additive = Boolean.FALSE;
        if (s.mapNodes == null || s.mapNodes.isEmpty()) {
            s.mapNodes = createDefaultMapNodes();
        }
        for (int i = 0; i < s.mapNodes.size(); i++) {
            JSONObject o = s.mapNodes.getJSONObject(i);
            if (o != null) {
                md.nodes.add(jsonToMapNode(o));
            }
        }
        if (s.troopState == TROOP_STATE_IN_MARCH) {
            int rem = (int) Math.max(1L, s.troopMarchEndTime - nowSec());
            ViewMWMapMarchTroop mt = new ViewMWMapMarchTroop();
            mt.id = Long.valueOf(800000L + user.getId());
            mt.from = Long.valueOf(s.troopFromNodeId);
            mt.to = Long.valueOf(s.troopNodeId);
            mt.fromAllianceId = Long.valueOf(MW_SELF_BASE_NODE_ID);
            mt.fromUserId = Long.valueOf(user.getId());
            mt.fromUserName = user.getName() != null ? user.getName() : ("Commander#" + user.getId());
            JSONObject tgt = findNodeJson(s, s.troopNodeId);
            mt.toAllianceId = Long.valueOf(tgt != null ? tgt.getLongValue("alli") : 0L);
            mt.toUserId = Long.valueOf(0L);
            mt.marchingType = Integer.valueOf(s.troopWithdraw ? 3 : (mt.toAllianceId.longValue() == MW_SELF_BASE_NODE_ID ? 2 : 1));
            mt.totalTime = Integer.valueOf(Math.max(MW_MARCH_SECONDS, s.troopMarchTotalSec));
            mt.timeleft = Integer.valueOf(rem);
            mt.power = Integer.valueOf(sumSoldierCount(s.battleSoldiers) * 120);
            mt.isSpeedup = Integer.valueOf(0);
            mt.withdraw = Boolean.valueOf(s.troopWithdraw);
            mt.itemGids = new ArrayList<Integer>(s.troopItems);
            mt.fighterAdvanceLevel = Integer.valueOf(0);
            mt.fighterSkinGid = Integer.valueOf(0);
            md.troops.add(mt);
        }
        return md;
    }

    public int getBackHomeCostMojo(MatchWarState s) {
        if (s.backHomeCount <= 0) return 0;
        if (s.backHomeCount == 1) return 20;
        return 50;
    }

    public ViewMWUserData buildUserData(UserInfo user, MatchWarState s, AllianceIdentity myAlli) {
        ViewMWUserData ud = new ViewMWUserData();
        ud.allArmy = soldierMapToFlatList(s.preSoldiers);
        ud.army = soldierMapToFlatList(s.battleSoldiers);
        ud.wounded = soldierMapToFlatList(s.battleWounded);
        ud.treatment = soldierMapToFlatList(s.battleTreatment);
        int trLeft = (!s.battleTreatment.isEmpty() && s.treatmentEndTime > nowSec())
                ? (int) (s.treatmentEndTime - nowSec()) : 0;
        ud.treatmentTime = Integer.valueOf(trLeft);
        int insCnt = getMatchWarInspireCount(user.getId());
        ud.inspireAddTroopLimit = Integer.valueOf(insCnt * 5000);
        ud.inspireCount = Integer.valueOf(insCnt);
        ud.rankIndex = Integer.valueOf(1);
        ud.stageRewardTip = Boolean.valueOf(false);
        ud.stageRewardFinished = Boolean.valueOf(false);
        ud.backHomeCostMojo = Integer.valueOf(getBackHomeCostMojo(s));

        ViewMWTroop tr = new ViewMWTroop();
        tr.id = Long.valueOf(800000L + user.getId());
        tr.from = Long.valueOf(s.troopFromNodeId);
        tr.to = Long.valueOf(s.troopNodeId);
        tr.fromX = Integer.valueOf(0);
        tr.fromY = Integer.valueOf(0);
        tr.toX = Integer.valueOf(0);
        tr.toY = Integer.valueOf(0);
        tr.soldiers = soldierMapToFlatList(s.battleSoldiers);
        tr.power = Integer.valueOf(sumSoldierCount(s.battleSoldiers) * 120);
        tr.marchType = Integer.valueOf(s.troopWithdraw ? 3 : 1);
        tr.state = Integer.valueOf(s.troopState);
        int tleft = (s.troopState == TROOP_STATE_IN_MARCH && s.troopMarchEndTime > nowSec())
                ? (int) (s.troopMarchEndTime - nowSec()) : 0;
        tr.timeleft = Integer.valueOf(tleft);
        tr.totalTime = Integer.valueOf(s.troopMarchTotalSec);
        tr.stayTime = Integer.valueOf(0);
        tr.fighterId = Long.valueOf(s.battleFighterId);
        tr.items = new ArrayList<Integer>(s.troopItems);
        tr.withdraw = Boolean.valueOf(s.troopWithdraw);
        tr.targetNodeGid = Integer.valueOf(0);
        tr.leaderTroopId = Long.valueOf(0L);
        tr.nodeSize = Integer.valueOf(1);
        tr.scene = Integer.valueOf(0);
        tr.blackLand = Integer.valueOf(0);
        tr.automaticKillMonsterIndex = Integer.valueOf(0);
        tr.isSpeedup = Integer.valueOf(0);
        tr.fromUser = buildUserSimple(
                user.getId(), user.getName(), myAlli.serverId,
                MW_SELF_BASE_NODE_ID, myAlli.shortName, myAlli.name, myAlli.flag,
                6800000, 1, s.battleScore);
        ud.myTroop = tr;
        return ud;
    }

    public List<ViewMWTroop> buildNodeUserDefence(UserInfo user, MatchWarState s, AllianceIdentity myAlli, long nodeId) {
        List<ViewMWTroop> list = new ArrayList<ViewMWTroop>();
        JSONObject node = findNodeJson(s, nodeId);
        long owner = node != null ? node.getLongValue("alli") : 0L;
        if (owner == MW_SELF_BASE_NODE_ID) {
            if (s.troopState == TROOP_STATE_IN_NODE && s.troopNodeId == nodeId) {
                list.add(buildUserData(user, s, myAlli).myTroop);
            }
            ViewMWTroop ally = new ViewMWTroop();
            ally.id = Long.valueOf(810000L + nodeId);
            ally.from = Long.valueOf(MW_SELF_BASE_NODE_ID);
            ally.to = Long.valueOf(nodeId);
            ally.soldiers = soldierMapToFlatList(defaultMirrorArmy());
            ally.power = Integer.valueOf(280000);
            ally.marchType = Integer.valueOf(2);
            ally.state = Integer.valueOf(TROOP_STATE_IN_NODE);
            ally.timeleft = Integer.valueOf(0);
            ally.totalTime = Integer.valueOf(0);
            ally.stayTime = Integer.valueOf(0);
            ally.fighterId = Long.valueOf(0L);
            ally.withdraw = Boolean.FALSE;
            ally.fromUser = buildUserSimple(
                    MW_SIM_UIDS[0], MW_SIM_NAMES[0], myAlli.serverId,
                    MW_SELF_BASE_NODE_ID, myAlli.shortName, myAlli.name, myAlli.flag,
                    MW_SIM_POWERS[0], 2, MW_SIM_BATTLE_SCORES[0]);
            list.add(ally);
        } else if (owner == MW_ENEMY_BASE_NODE_ID) {
            ViewMWTroop enemy = new ViewMWTroop();
            enemy.id = Long.valueOf(820000L + nodeId);
            enemy.from = Long.valueOf(MW_ENEMY_BASE_NODE_ID);
            enemy.to = Long.valueOf(nodeId);
            enemy.soldiers = soldierMapToFlatList(defaultMirrorArmy());
            enemy.power = Integer.valueOf(260000);
            enemy.marchType = Integer.valueOf(2);
            enemy.state = Integer.valueOf(TROOP_STATE_IN_NODE);
            enemy.timeleft = Integer.valueOf(0);
            enemy.totalTime = Integer.valueOf(0);
            enemy.stayTime = Integer.valueOf(0);
            enemy.fighterId = Long.valueOf(0L);
            enemy.withdraw = Boolean.FALSE;
            enemy.fromUser = buildUserSimple(
                    MW_SIM_UIDS[4], MW_SIM_NAMES[4], myAlli.serverId + 1,
                    MW_ENEMY_BASE_NODE_ID, "CRM", "Crimson Legion", "2,3,1",
                    MW_SIM_POWERS[4], 3, MW_SIM_BATTLE_SCORES[4]);
            list.add(enemy);
        }
        return list;
    }

    public List<ViewMWNpcTroop> buildNodeNpcDefence(MatchWarState s, long nodeId) {
        List<ViewMWNpcTroop> list = new ArrayList<ViewMWNpcTroop>();
        JSONObject node = findNodeJson(s, nodeId);
        long owner = node != null ? node.getLongValue("alli") : 0L;
        if (owner == 0L) {
            ViewMWNpcTroop npc = new ViewMWNpcTroop();
            npc.id = Long.valueOf(9000L + nodeId);
            npc.name = "matchWar_094";
            npc.icon = Integer.valueOf(1);
            npc.soldiers = Arrays.asList(
                    Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(450),
                    Integer.valueOf(WARRIOR_GUNNER_LV1), Integer.valueOf(450));
            npc.warplaneGid = Integer.valueOf(0);
            list.add(npc);
        }
        return list;
    }

    public List<ViewMWAward> buildEndAwards(UserInfo user, MatchWarState s, AllianceIdentity myAlli) {
        List<ViewMWAward> list = new ArrayList<ViewMWAward>();
        int[] lxpBonus = new int[] { 20, 15, 10, 10, 10 };
        for (int awardType = 1; awardType <= 5; awardType++) {
            ViewMWAward aw = new ViewMWAward();
            aw.awardType = Integer.valueOf(awardType);
            aw.ladderXp = Integer.valueOf(lxpBonus[awardType - 1]);
            if (awardType == 1) {
                aw.team = Integer.valueOf(1);
                aw.user = buildUserSimple(
                        user.getId(), user.getName(), myAlli.serverId,
                        MW_SELF_BASE_NODE_ID, myAlli.shortName, myAlli.name, myAlli.flag,
                        6800000, 1, s.battleScore);
            } else {
                int idx = awardType - 2;
                aw.team = Integer.valueOf(awardType == 2 ? 2 : 1);
                aw.user = buildUserSimple(
                        MW_SIM_UIDS[idx], MW_SIM_NAMES[idx], myAlli.serverId + (awardType == 2 ? 1 : 0),
                        awardType == 2 ? MW_ENEMY_BASE_NODE_ID : MW_SELF_BASE_NODE_ID,
                        MW_SIM_ALLI_SHORTS[idx], MW_SIM_ALLI_NAMES[idx], MW_SIM_FLAGS[idx],
                        MW_SIM_POWERS[idx], awardType, MW_SIM_BATTLE_SCORES[idx]);
            }
            list.add(aw);
        }
        return list;
    }

    public ViewMWPlayerPower buildInviterPlayerPower(UserInfo user, MatchWarState s, AllianceIdentity myAlli) {
        ViewMWPlayerPower pp = new ViewMWPlayerPower();
        pp.uid = Long.valueOf(user.getId());
        pp.name = user.getName() != null ? user.getName() : ("Commander#" + user.getId());
        pp.serverId = Integer.valueOf(myAlli.serverId);
        pp.heroPower = Long.valueOf(1600000L);
        pp.titanPower = Long.valueOf(1800000L);
        pp.fighterPower = Long.valueOf(1200000L);
        pp.equipPower = Long.valueOf(1100000L);
        pp.collectionPower = Long.valueOf(1100000L);
        pp.winLoseCoeff = Double.valueOf(1.0);
        pp.powerScore = Integer.valueOf(s.powerScore);
        pp.icon = Long.valueOf(1L + (Math.abs(user.getId()) % 6L));
        pp.customIcon = Long.valueOf(0L);
        pp.allianceShortName = myAlli.shortName;
        return pp;
    }

    // ==================== Reward & Item Helper Tables (100% verified conf/item.xml GIDs + 0-based levels!) ====================

    private static boolean isValidMwItemGid(int gid) {
        for (int g : MW_ALL_ITEM_GIDS) {
            if (g == gid) return true;
        }
        return false;
    }

    private static int getItemPoints(int gid) {
        switch (gid) {
            case MW_ITEM_LINEUP_EXPANSION: return 100;
            case MW_ITEM_ELECTROMAGNETIC:  return 150;
            case MW_ITEM_ATOMIC_BREATH:    return 150;
            case MW_ITEM_NODE_STRENGTHEN:  return 120;
            case MW_ITEM_NODE_WEAKEN:      return 120;
            case MW_ITEM_DAMAGE_AMP:       return 120;
            default: return 100;
        }
    }

    private static int[] computeItemNextCost(int gid, int buyTimes) {
        // First purchase is FREE (0 Mojo), second is 20 Mojo, then MatchWarCoin tier [10, 20, 30]
        if (buyTimes <= 0) return new int[] { GlobalType.mojo.id(), 0 };
        if (buyTimes == 1) return new int[] { GlobalType.mojo.id(), 20 };
        int coinIdx = Math.min(2, buyTimes - 2);
        int[] coinTiers = new int[] { 10, 20, 30 };
        return new int[] { MW_COIN_GID, coinTiers[coinIdx] };
    }

    private static int getBpPaidEmojiReward(int lv) {
        if (lv == 5) return 5;
        if (lv == 10) return 6;
        return 0;
    }

    private static int[] findLadderTierByStageId(int stageId) {
        for (int[] t : MW_LADDER_TIERS) {
            if (t[0] == stageId) return t;
        }
        return null;
    }

    private static int[] findTaskSpec(int idOrGid) {
        for (int[] sp : MW_TASK_SPECS) {
            if (sp[0] == idOrGid || sp[1] == idOrGid) return sp;
        }
        return null;
    }

    public List<Reward> buildBpFreeRewards(int lv) {
        return Arrays.asList(
                new Reward(ITEM_RESOURCE_BOX, Math.min(3, lv / 4), 2 + lv));
    }

    public List<Reward> buildBpPaidRewards(int lv) {
        return Arrays.asList(
                new Reward(ITEM_SPEEDUP_5M, Math.min(3, lv / 5), 3 + (lv % 4)),
                new Reward(ITEM_TITAN_ALLOY, 0, 2 + lv),
                new Reward(lv % 5 == 0 ? ITEM_BLUEPRINT_S : ITEM_RECRUIT_HIGH, 0, 1));
    }

    public List<Reward> buildPayMilestoneRewards(int stageId) {
        int mult = Math.max(1, stageId);
        return Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, Math.min(2, stageId / 3), mult),
                new Reward(ITEM_RECRUIT_HIGH, 0, mult * 2),
                new Reward(ITEM_TITAN_ALLOY, 0, mult * 3));
    }

    public List<Reward> buildLadderTierRewards(int stageId) {
        int bigRank = Math.min(7, ((stageId - 1) / 3) + 1);
        return Arrays.asList(
                new Reward(ITEM_RESOURCE_BOX, Math.min(3, bigRank / 2), bigRank * 2),
                new Reward(ITEM_HERO_EXP, Math.min(2, bigRank / 3), bigRank * 2),
                new Reward(bigRank >= 5 ? ITEM_COLLECTION_HIGH : ITEM_RECRUIT_NORMAL, 0, Math.max(1, bigRank / 2)));
    }

    public List<Reward> buildTaskRewards(int taskConfId) {
        int mult = Math.max(1, taskConfId);
        return Arrays.asList(
                new Reward(ITEM_RESOURCE_BOX, 1, mult + 2),
                new Reward(ITEM_SPEEDUP_5M, 1, mult + 1),
                new Reward(ITEM_TITAN_ALLOY, 0, mult));
    }

    public List<Reward> buildStageGoalRewards(int goalIndex) {
        int mult = Math.max(1, goalIndex);
        return Arrays.asList(
                new Reward(ITEM_RESOURCE_BOX, 1, mult * 2),
                new Reward(ITEM_HEAL_SPEEDUP, 1, mult * 2),
                new Reward(ITEM_MAT_CHEST, 0, mult));
    }

    // ==================== JSON Bridge Packer (Gameplay13885Servlet) ====================

    /**
     * Pure JSON-safe packer for Gameplay13885Servlet:
     *   - ONLY Map<String, Object>, List, and primitive/wrapper types
     *   - ZERO Map<Integer, ...>, ZERO raw MessageBase/Reward objects!
     */
    public Map<String, Object> packMatchWar(MatchWarResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) return m;
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("errorCode", r.errorCode != null ? r.errorCode : "");
        m.put("actId", r.actId);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        m.put("newEmojiIds", new ArrayList<Integer>(r.newEmojiIds));
        if (r.state != null) {
            MatchWarState s = r.state;
            m.put("seasonId", s.seasonId);
            m.put("roundId", s.roundId);
            m.put("ladderScore", s.ladderScore);
            m.put("maxLadderScore", s.maxLadderScore);
            m.put("powerScore", s.powerScore);
            m.put("winCount", s.winCount);
            m.put("matchCount", s.matchCount);
            m.put("battleScore", s.battleScore);
            m.put("preSoldiersTotal", sumSoldierCount(s.preSoldiers));
            m.put("preSoldiers", toStringKeyIntMap(s.preSoldiers));
            m.put("preFighterId", s.preFighterId);
            m.put("battleSoldiersTotal", sumSoldierCount(s.battleSoldiers));
            m.put("woundedTotal", sumSoldierCount(s.battleWounded));
            m.put("troopNodeId", s.troopNodeId);
            m.put("troopState", s.troopState);
            m.put("pvpInQueue", s.pvpInQueue);
            m.put("pvpTeamId", s.pvpTeamId);
            m.put("pvpIsLeader", s.pvpIsLeader);
            m.put("pvpTeamMatching", s.pvpTeamMatching);
            m.put("teamMemberCount", s.pvpTeamMembers != null ? s.pvpTeamMembers.size() : 0);
            m.put("hasWar", s.hasWar);
            m.put("joinedWar", s.joinedWar);
            m.put("currentWarId", s.currentWarId);
            m.put("warEndTime", s.warEndTime);
            m.put("autoMarching", s.autoMarching);
            m.put("hasUnreadInvite", s.hasUnreadInvite);
            m.put("recordCount", s.pvpRecords != null ? s.pvpRecords.size() : 0);
            m.put("bpScore", s.bpScore);
            m.put("bpBuyScore", s.bpBuyScore);
            m.put("bpUnlocked", s.bpUnlocked);
            m.put("bpFreeClaimedMask", s.bpFreeClaimedMask);
            m.put("bpPaidClaimedMask", s.bpPaidClaimedMask);
            m.put("bpRedDot", hasBpRedDot(s));
            m.put("taskRedDot", hasTaskOrSeasonRedDot(s));
            m.put("seasonClaimedMask", s.seasonClaimedMask);
            m.put("taskProgress", toStringKeyIntMap(s.taskProgress));
            m.put("taskClaimedMask", s.taskClaimedMask);
            m.put("payMileScore", s.payMileScore);
            m.put("payMileClaimedMask", s.payMileClaimedMask);
            m.put("stageGoalClaimedMask", s.stageGoalClaimedMask);
            m.put("coins", s.coins);
            m.put("itemBag", toStringKeyIntMap(s.itemBag));
            m.put("itemBuyCounts", toStringKeyIntMap(s.itemBuyCounts));
            m.put("itemUseCounts", toStringKeyIntMap(s.itemUseCounts));
            m.put("unlockedEmojis", new ArrayList<Integer>(s.unlockedEmojis));
            m.put("team1Score", s.team1Score);
            m.put("team2Score", s.team2Score);
        }
        return m;
    }

    // ==================== Static Conf Builder for Conf.java (`mw_conf`) ====================

    /**
     * Static Conf builder for Conf.java field `mw_conf` (3094 MatchWar / MWWarConfig:FromMp + FromMpItems).
     */
    public ConfMatchWar getMatchWarConf() {
        ConfMatchWar conf = new ConfMatchWar();

        // 1. Constants (co)
        ConfMatchWarConstant co = new ConfMatchWarConstant();
        co.alliBase = Arrays.asList(Integer.valueOf(1), Integer.valueOf(2));
        co.appearTime = Integer.valueOf(30);
        co.bountyRate = Integer.valueOf(100);
        co.bpPrice = Integer.valueOf(MW_BP_SCORE_PRICE);
        co.bpSpecialShow1 = "";
        co.domainEffect = new ArrayList<Integer>();
        co.endScore = Integer.valueOf(MW_END_SCORE);
        co.endScoreEffect = Integer.valueOf(MW_END_SCORE_EFFECT);
        co.failureReward = Integer.valueOf(10);
        co.fightTime = Arrays.asList(Integer.valueOf(0), Integer.valueOf(1440));
        co.fightTimeTaiQi = Arrays.asList(Integer.valueOf(0), Integer.valueOf(1440));
        co.investigatePrice = Integer.valueOf(MW_SPY_PRICE);
        co.investigateTime = Integer.valueOf(MW_SPY_DURATION_SEC);
        co.joinLv = Integer.valueOf(MW_JOIN_CITY_LV);
        co.joinMax = Integer.valueOf(15);
        co.joinMin = Integer.valueOf(1);
        co.lostRate = Integer.valueOf(1000);
        co.marchTime = Arrays.asList(Integer.valueOf(4), Integer.valueOf(6), Integer.valueOf(8));
        co.returnBasePrice = Arrays.asList(Integer.valueOf(0), Integer.valueOf(20), Integer.valueOf(50));
        co.royaleCureTimePercent = Integer.valueOf(100);
        co.survivalWarFightTime = Integer.valueOf(MW_FIGHT_MINUTES);
        co.teamNumber = Integer.valueOf(MW_TEAM_LIMIT);
        co.victoryReward = Integer.valueOf(30);
        co.warriors = Arrays.asList(
                Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(25000),
                Integer.valueOf(WARRIOR_GUNNER_LV1), Integer.valueOf(25000),
                Integer.valueOf(WARRIOR_BRAVE_LV3), Integer.valueOf(25000),
                Integer.valueOf(WARRIOR_GUNNER_LV3), Integer.valueOf(25000));
        co.warriorMax = Integer.valueOf(MW_WARRIOR_MAX);
        co.woundRate = Integer.valueOf(500);
        co.zombieLimit = Integer.valueOf(MW_ZOMBIE_MAX);
        co.matchDuration = Integer.valueOf(300);
        co.teamInvitePowerDiffHigh = Double.valueOf(0.2);
        co.teamInvitePowerDiffLow = Double.valueOf(-0.2);
        co.managerPunishRank = Integer.valueOf(15);
        co.managerPunishTime = Integer.valueOf(5);
        conf.constant = co;

        // 2. Emojis (emoji): 6 official emojis (matchwar_emoji01..06)
        int[] emojiSrcs = new int[] { 1, 1, 2, 2, 3, 3 };
        String[] emojiDescs = new String[] { "哭喊求饶", "胜利狂欢", "战意高昂", "耍酷", "爱心", "嘲讽" };
        for (int i = 0; i < 6; i++) {
            ConfMatchWarEmoji em = new ConfMatchWarEmoji();
            em.id = Integer.valueOf(i + 1);
            em.sort = Integer.valueOf(i + 1);
            em.tid = String.format("matchwar_emoji%02d", i + 1);
            em.res = Integer.valueOf(i + 1);
            em.src = Integer.valueOf(emojiSrcs[i]);
            em.desc = emojiDescs[i];
            conf.emoji.add(em);
        }

        // 3. Tactical Items (item): 6 official MatchWar items (603979778..603979783)
        int[][] itemSpecs = new int[][] {
                // {gid, type, quality, sort, useLimit, points, durationMin, eff1, eff2}
                { MW_ITEM_LINEUP_EXPANSION, 1, 4, 1, 5, 100, 0, 200,      0   }, // +20% troop limit
                { MW_ITEM_ELECTROMAGNETIC,  2, 5, 2, 5, 150, 0, 3,        5   }, // 3 targets, 5x dmg
                { MW_ITEM_ATOMIC_BREATH,    2, 5, 3, 5, 150, 0, 3,        4   }, // every 3s, 4x dmg
                { MW_ITEM_NODE_STRENGTHEN,  3, 4, 4, 5, 120, 5, 150,      3   }, // 15% dmg down, 5 min, max 3 stacks
                { MW_ITEM_NODE_WEAKEN,      3, 4, 5, 5, 120, 5, 150,      3   }, // 15% enemy dmg down, 5 min, max 3 stacks
                { MW_ITEM_DAMAGE_AMP,       2, 4, 6, 5, 120, 0, 50397497, 200 }  // BattleEffectGid 50397497, +20% dmg
        };
        for (int[] sp : itemSpecs) {
            ConfMatchWarItem it = new ConfMatchWarItem();
            it.gid = Integer.valueOf(sp[0]);
            it.canBuy = Boolean.TRUE;
            it.type = Integer.valueOf(sp[1]);
            it.quality = Integer.valueOf(sp[2]);
            it.sort = Integer.valueOf(sp[3]);
            it.useLimit = Integer.valueOf(sp[4]);
            it.points = Integer.valueOf(sp[5]);
            it.duration = Integer.valueOf(sp[6]);
            it.goldPrice = Arrays.asList(Integer.valueOf(0), Integer.valueOf(20)); // First purchase FREE!
            it.coinPrice = Arrays.asList(Integer.valueOf(10), Integer.valueOf(20), Integer.valueOf(30));
            if (sp[8] > 0) {
                it.effect = Arrays.asList(Integer.valueOf(sp[7]), Integer.valueOf(sp[8]));
            } else {
                it.effect = Arrays.asList(Integer.valueOf(sp[7]));
            }
            it.effect1 = new ArrayList<Integer>();
            conf.item.add(it);
        }

        // 4. Map Coordinates (map_co), Roads (map_rd), Domains (map_dm), Levels (map)
        for (int i = 0; i < MW_MAP_NODE_SPECS.length; i++) {
            int[] sp = MW_MAP_NODE_SPECS[i];
            ConfMatchWarMapCoordinate mc = new ConfMatchWarMapCoordinate();
            mc.id = Integer.valueOf(sp[0]);
            mc.name = MW_MAP_NODE_NAMES[i];
            mc.type = Integer.valueOf(sp[1]);
            mc.level = Integer.valueOf(sp[2]);
            mc.coordinate = sp[3] + "," + sp[4];
            conf.mapCoordinates.add(mc);
        }
        for (int[] rd : MW_MAP_ROAD_SPECS) {
            ConfMatchWarMapRoad mr = new ConfMatchWarMapRoad();
            mr.id = Integer.valueOf(rd[0]);
            mr.distance = Integer.valueOf(10);
            mr.roadCoordinate = Arrays.asList(Integer.valueOf(rd[1]), Integer.valueOf(rd[2]));
            conf.mapRoads.add(mr);
        }
        int[][] domainSpecs = new int[][] { { 1, 3 }, { 1, 4 }, { 2, 8 }, { 2, 9 } };
        for (int[] dm : domainSpecs) {
            ConfMatchWarMapDomain md = new ConfMatchWarMapDomain();
            md.baseId = Integer.valueOf(dm[0]);
            md.domainId = Integer.valueOf(dm[1]);
            conf.mapDomains.add(md);
        }
        int[] levelTimePoints = new int[] { 20, 40, 80 };
        for (int lv = 1; lv <= 3; lv++) {
            ConfMatchWarMapLevel ml = new ConfMatchWarMapLevel();
            ml.lv = Integer.valueOf(lv);
            ml.soldiers = Arrays.asList(Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(300 * lv));
            ml.timePoint = Integer.valueOf(levelTimePoints[lv - 1]);
            conf.mapLevels.put(Integer.valueOf(lv), ml);
        }

        // 5. Neutral Garrison Configs (neutral)
        for (int id = 1; id <= 3; id++) {
            ConfMatchWarNeutral nc = new ConfMatchWarNeutral();
            nc.id = Integer.valueOf(id);
            nc.name = "守卫部队 Lv." + id;
            nc.count = Integer.valueOf(1);
            nc.monster = WARRIOR_BRAVE_LV1 + "," + (300 * id);
            nc.picture = Integer.valueOf(id);
            nc.titan = new ArrayList<Integer>();
            nc.warPlane = Integer.valueOf(0);
            nc.effect = "";
            nc.effect1 = "";
            nc.effect2 = "";
            nc.effect3 = "";
            conf.neutral.put(Integer.valueOf(id), nc);
        }

        // 6. Battle Stage Timings (stage): 1=prepare (15s), 2=center tower lv3 unlock (60s)
        ConfMatchWarStage st1 = new ConfMatchWarStage();
        st1.stage = Integer.valueOf(1);
        st1.lv = Integer.valueOf(0);
        st1.stageSecond = Integer.valueOf(MW_PREPARE_SECONDS);
        conf.stage.put(Integer.valueOf(1), st1);

        ConfMatchWarStage st2 = new ConfMatchWarStage();
        st2.stage = Integer.valueOf(2);
        st2.lv = Integer.valueOf(3);
        st2.stageSecond = Integer.valueOf(MW_CENTER_UNLOCK_SECONDS);
        conf.stage.put(Integer.valueOf(2), st2);

        // 7. Kill Points (kill_pts): troop levels 1..12
        for (int lv = 1; lv <= 12; lv++) {
            ConfMatchWarKillPoints kp = new ConfMatchWarKillPoints();
            kp.lv = Integer.valueOf(lv);
            kp.points = Double.valueOf(0.1 * lv);
            conf.killPoints.put(Integer.valueOf(lv), kp);
        }

        // 8. Post-battle Evaluations (evaluate): 1..5
        String[] evalNames = new String[] { "MVP", "SVP", "攻坚先锋", "最强守护", "道具专家" };
        int[] evalPoints = new int[] { 20, 15, 10, 10, 10 };
        for (int i = 0; i < evalNames.length; i++) {
            ConfMatchWarEvaluate ev = new ConfMatchWarEvaluate();
            ev.id = Integer.valueOf(i + 1);
            ev.addRankPoint = Integer.valueOf(evalPoints[i]);
            ev.name = evalNames[i];
            conf.evaluate.put(Integer.valueOf(i + 1), ev);
        }

        // 9. BattlePass Rewards (bp_rwd): 15 levels x 2 ranks (rank=0 free, rank=1 paid)
        for (int lv = 1; lv <= MW_BP_MAX_LEVEL; lv++) {
            ConfMatchWarBpReward freeRwd = new ConfMatchWarBpReward();
            freeRwd.id = Integer.valueOf(lv * 10);
            freeRwd.lv = Integer.valueOf(lv);
            freeRwd.rank = Integer.valueOf(0);
            freeRwd.rewards = buildBpFreeRewards(lv);
            freeRwd.score = Integer.valueOf(lv * MW_BP_SCORE_STEP);
            freeRwd.special = Integer.valueOf(lv % 5 == 0 ? 1 : 0);
            freeRwd.emojiReward = Integer.valueOf(0);
            conf.bpRewards.add(freeRwd);

            ConfMatchWarBpReward paidRwd = new ConfMatchWarBpReward();
            paidRwd.id = Integer.valueOf(lv * 10 + 1);
            paidRwd.lv = Integer.valueOf(lv);
            paidRwd.rank = Integer.valueOf(1);
            paidRwd.rewards = buildBpPaidRewards(lv);
            paidRwd.score = Integer.valueOf(lv * MW_BP_SCORE_STEP);
            paidRwd.special = Integer.valueOf(lv % 5 == 0 ? 1 : 0);
            paidRwd.emojiReward = Integer.valueOf(getBpPaidEmojiReward(lv));
            conf.bpRewards.add(paidRwd);
        }

        // 10. BP Score Rules (bp_sc): EXACTLY 2 entries matching DD_MB_MW_BpGetScore.itemContent (length 2)!
        ConfMatchWarBpScore bsc1 = new ConfMatchWarBpScore();
        bsc1.id = Integer.valueOf(1);
        bsc1.score = Integer.valueOf(100);
        bsc1.scoreLimit = Integer.valueOf(1000);
        bsc1.target = Integer.valueOf(1);
        conf.bpScores.put(Integer.valueOf(1), bsc1);

        ConfMatchWarBpScore bsc2 = new ConfMatchWarBpScore();
        bsc2.id = Integer.valueOf(2);
        bsc2.score = Integer.valueOf(50);
        bsc2.scoreLimit = Integer.valueOf(1500);
        bsc2.target = Integer.valueOf(1000);
        conf.bpScores.put(Integer.valueOf(2), bsc2);

        // 11. Payment Milestones (rwd1)
        for (int i = 0; i < MW_PAY_MILESTONE_POINTS.length; i++) {
            int stageId = i + 1;
            ConfMatchWarPayStageReward psr = new ConfMatchWarPayStageReward();
            psr.index = Integer.valueOf(stageId);
            psr.points = Integer.valueOf(MW_PAY_MILESTONE_POINTS[i]);
            psr.rewards = buildPayMilestoneRewards(stageId);
            psr.unlock = Integer.valueOf(0);
            conf.payStageRewards.put(Integer.valueOf(stageId), psr);
        }

        // 12. Personal Participation Tasks (rwd2)
        for (int[] sp : MW_TASK_SPECS) {
            ConfMatchWarUserReward ur = new ConfMatchWarUserReward();
            ur.id = Integer.valueOf(sp[0]);
            ur.taskId = Integer.valueOf(sp[1]);
            ur.type = Integer.valueOf(sp[2]);
            ur.targetCount = Integer.valueOf(sp[3]);
            ur.jumpId = Integer.valueOf(0);
            ur.desc = "";
            ur.rewards = buildTaskRewards(sp[0]);
            conf.userRewards.put(Integer.valueOf(sp[0]), ur);
        }

        // 13. Season Ladder Rank Rewards (rwd3): 1-based contiguous keys 1..21 so BOTH ipairs() and [stageId] work!
        for (int[] tier : MW_LADDER_TIERS) {
            ConfMatchWarUserLadderReward lr = new ConfMatchWarUserLadderReward();
            lr.bigRank = Integer.valueOf(tier[1]);
            lr.stars = Integer.valueOf(tier[2]);
            lr.rank = Integer.valueOf(tier[0]);
            lr.ind = Arrays.asList(Integer.valueOf(tier[3]), Integer.valueOf(tier[4]));
            lr.rewards = buildLadderTierRewards(tier[0]);
            lr.emojiReward = Integer.valueOf(tier[5]);
            conf.userLadderRewards.put(Integer.valueOf(tier[0]), lr);
        }

        // 14. Season Settlement Rank Rewards Preview (rk_rwd)
        int[][] rankRanges = new int[][] {
                { 1, 1 }, { 2, 3 }, { 4, 10 }, { 11, 50 }, { 51, 100 }, { 101, 500 }
        };
        for (int i = 0; i < rankRanges.length; i++) {
            int tier = rankRanges.length - i;
            ConfMatchWarRankReward rr = new ConfMatchWarRankReward();
            rr.ind = Arrays.asList(Integer.valueOf(rankRanges[i][0]), Integer.valueOf(rankRanges[i][1]));
            rr.rewards = Arrays.asList(
                    new Reward(ITEM_GOLD_MAGIC_BOX, Math.min(2, tier / 2), tier),
                    new Reward(ITEM_TITAN_ALLOY, 0, tier * 4),
                    new Reward(tier >= 5 ? ITEM_BLUEPRINT_S : ITEM_RECRUIT_HIGH, 0, Math.max(1, tier / 2)));
            conf.rankRewards.put(Integer.valueOf(i + 1), rr);
        }

        return conf;
    }
}
