package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLeagueWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLeagueWarConstant;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLeagueWarItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLeagueWarSoldierBuff;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLordWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLordWarBuff;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLordWarConstant;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLordWarMonster;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarAlliBuff;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarGroupRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarKillReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarMatchUpInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarRechargeRankUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarRechargeTier;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarReplay;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarReplayRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarStarRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLeagueWarUserArmy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLordWarAllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLordWarCrownRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLordWarGoldRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLordWarGroupRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLordWarLayerData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLordWarLevelTier;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewLordWarMatchupInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewMailLordWarPve;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewWave52Alliance;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewWave52BpTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewWave52BpTier;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewWave52MailBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewWave52MailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ViewWave52User;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleLocation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSolider;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.2 Service.
 * Single source of truth shared by:
 *   - Official MessagePack RPC Handler: Batch6Wave52Handler (40 actions, 0 duplicates)
 *   - Static Conf Builders for Conf.java / ConfigManager.java: getLordWarConf() & getLeagueWarConf()
 *   - HybridCLR / HTTP JSON Bridge Servlet: Gameplay13885Servlet (packLordWar / packLeagueWar)
 *
 * Modules:
 *   A. 3077 SoloFight / LordWar (领主争霸, 17 RPCs: 970500-970519)          -> doomsday_game1.user_lord_war
 *   B. 3095 AllianceChampion / LeagueWar (联盟争霸赛, 23 RPCs: 971500-971525) -> doomsday_game1.user_alliance_champion
 */
public class Batch6Wave52Service {

    // ==================== Default Activity IDs ====================
    public static final long DEFAULT_LORD_WAR_ACT_ID = 3077001L;
    public static final long DEFAULT_LEAGUE_WAR_ACT_ID = 3095001L;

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

    // Verified SoloFight item.xml GIDs (xml level 1 -> 0-based dl 0)
    public static final int ITEM_SF_KING_STAR = 67240459;      // 王者星章
    public static final int ITEM_SF_TRIAL_KEY = 67240460;      // 试炼秘钥
    public static final int ITEM_SF_MICRO_HEALING = 67240461;  // 微光治疗剂 (50% heal)
    public static final int ITEM_SF_MICRO_REVIVAL = 67240462;  // 微光复苏液 (100% heal)

    // AllianceChampion gameplay item GIDs (tracked in user_alliance_champion.item_bag_json; verified GID fallback for bag grants)
    public static final int AC_COIN_GID = 67240505;
    public static final int AC_ITEM_FROST = 637534210;
    public static final int AC_ITEM_SHIELD = 637534211;
    public static final int AC_ITEM_LIGHTNING = 637534212;
    public static final int AC_ITEM_REFLECT = 637534213;
    public static final int AC_ITEM_VALOR = 637534214;
    public static final int[] AC_ALL_ITEM_GIDS = new int[] {
            AC_ITEM_FROST, AC_ITEM_SHIELD, AC_ITEM_LIGHTNING, AC_ITEM_REFLECT, AC_ITEM_VALOR
    };

    // Verified conf/warrior.xml GIDs
    public static final int WARRIOR_BRAVE_LV1 = 33619971;
    public static final int WARRIOR_GUNNER_LV1 = 33619982;
    public static final int WARRIOR_BRAVE_LV3 = 33619972;
    public static final int WARRIOR_GUNNER_LV3 = 33619983;

    // ==================== Module A: 3077 SoloFight Constants ====================
    public static final int LW_JOIN_CITY_LVL = 1;
    public static final int LW_MAX_LAYER = 6;
    public static final int LW_DEFAULT_STATUS = 4; // Client status = 5 (Top8 bracket + Bet + PVE + YesterdayReport)
    public static final int LW_MAX_HISTORY = 20;
    public static final int LW_BP_LEVEL_COUNT = 10;
    public static final int LW_BP_EXP_STEP = 100;
    public static final int LW_BUFF_REFRESH_COST = 20;
    public static final int LW_CHEAT_PRICE = 50;
    public static final int LW_POTION_PRICE = 30;
    public static final int LW_CHEAT_DAILY_LIMIT = 5;

    // Verified effect GIDs from string_zh_cn.txt (have n<gid> and d<gid> with $0 without trailing %)
    private static final int[] LW_BUFF_EFFECT_GIDS = new int[] {
            50397497, // 全体伤害提升
            50397528, // 全体伤害降低
            50397418, // 钢铁壁垒
            50397421, // 移动优势
            50397448, // 破甲
            50397451, // 守护
            50397458, // 弱点突击
            50397468, // 能量屏障
            50397494, // 高能弹药
            50397506  // 能量护盾
    };
    private static final String[] LW_BUFF_ICONS = new String[] {
            "ac_train_icon2", "ac_train_icon1", "ac_train_icon4", "ac_train_icon3", "ac_train_icon5"
    };
    private static final long[] LW_SIM_UIDS = new long[] {
            9501001L, 9501002L, 9501003L, 9501004L, 9501005L, 9501006L, 9501007L, 9501008L
    };
    private static final String[] LW_SIM_NAMES = new String[] {
            "Ares_Valkyrie", "Crimson_Kaiser", "Titan_Reaper", "Solar_Warden",
            "Frost_Marshal", "Iron_Tempest", "Shadow_Viper", "Nova_Centurion"
    };
    private static final String[] LW_SIM_ALLI_SHORTS = new String[] {
            "VAL", "KSR", "RPR", "SLR", "FRS", "TMP", "VPR", "CNT"
    };
    private static final String[] LW_SIM_ALLI_NAMES = new String[] {
            "Valkyrie Order", "Kaiser Legion", "Reaper Corps", "Solar Guard",
            "Frost Empire", "Tempest Wing", "Viper Syndicate", "Centurion Elite"
    };
    private static final int[] LW_SIM_POWERS = new int[] {
            8600000, 7950000, 7400000, 6850000, 6300000, 5800000, 5200000, 4700000
    };
    private static final String[] LW_SIM_FLAGS = new String[] {
            "2,1,1", "3,2,1", "4,1,2", "5,3,1", "6,2,2", "1,4,1", "2,5,3", "3,4,2"
    };
    private static final int[] LW_BP_TASK_TARGETS = new int[] { 1, 1, 3, 1, 2 };
    private static final int[] LW_BP_TASK_SCORES = new int[] { 100, 120, 150, 120, 110 };
    private static final String[] LW_BP_TASK_DESCS = new String[] {
            "参与领主争霸报名并备战 ($0次)",
            "配置领主争霸出战部队 ($0次)",
            "在指挥官试炼中击败敌人 ($0次)",
            "参与王者竞技场竞猜投票 ($0次)",
            "治疗或同步领主争霸部队 ($0次)"
    };

    // ==================== Module B: 3095 AllianceChampion Constants ====================
    public static final int AC_JOIN_CITY_LVL = 1;
    public static final int AC_DEFAULT_STATUS = 4; // AllianceChampionStage.Star2 (Top8 bracket + 3-lane deploy + replay + bet!)
    public static final int AC_NUM_LIMIT = 15;     // per lane limit
    public static final int AC_ITEM_LIMIT = 3;     // per lane item limit
    public static final int AC_ENTRY_LIMIT = 50;   // total army limit
    public static final int AC_VICTORY_TIMES = 5;  // max streak wins
    public static final int AC_TOP_N = 16;
    public static final int AC_PRE_TOP_N = 4;
    public static final int AC_GROUP_DAILY_FIGHT = 3;
    public static final int AC_CALL_ALLY_CD = 300; // 5 minutes
    public static final int AC_SOLDIER_BUFF_MAX_LVL = 20;
    public static final int AC_BP_LEVEL_COUNT = 10;
    public static final int AC_BP_EXP_STEP = 100;
    public static final int[] AC_RECHARGE_THRESHOLDS = new int[] { 100, 300, 600, 1000, 2000, 5000 };

    // Official 5 training effect GIDs from alliancechampion_trainbuffitem.txt (exact sprite match!)
    public static final int[] AC_TRAIN_EFFECT_GIDS = new int[] {
            50397528, // ac_train_icon1: 全体伤害降低 (permille)
            50397497, // ac_train_icon2: 全体伤害提升 (permille)
            50397254, // ac_train_icon3: 攻击提升 (permille)
            50397255, // ac_train_icon4: 生命提升 (permille)
            50462870  // ac_train_icon5: 部队出征单位额外上限 (integer)
    };
    private static final int[] AC_TRAIN_DELTAS = new int[] { 20, 20, 30, 30, 500 };

    // Official 5 alliance milestone buff defs (alli_FCT_76..80)
    private static final int[] AC_ALLI_BUFF_GIDS = new int[] {
            50397255, 50397254, 50397528, 50397279, 50397497
    };
    private static final int[] AC_ALLI_BUFF_VALUES = new int[] { 50, 50, 30, 50, 50 };
    private static final int[] AC_ALLI_BUFF_POINTS = new int[] { 10, 25, 45, 70, 100 };
    private static final String[] AC_ALLI_BUFF_TEXTS = new String[] {
            "alli_FCT_76", "alli_FCT_77", "alli_FCT_78", "alli_FCT_79", "alli_FCT_80"
    };
    private static final String[] AC_ALLI_BUFF_ICONS = new String[] {
            "ac_train_icon4", "ac_train_icon3", "ac_train_icon1", "ac_train_icon5", "ac_train_icon2"
    };
    private static final int[] AC_ALLI_BUFF_SPECIALS = new int[] { 0, 0, 1, 0, 1 };

    private static final long[] AC_SIM_ALLI_IDS = new long[] {
            9601001L, 9601002L, 9601003L, 9601004L, 9601005L, 9601006L, 9601007L, 9601008L
    };
    private static final String[] AC_SIM_ALLI_NAMES = new String[] {
            "Iron Citadel", "Phoenix Dawn", "Apex Vanguard", "Storm Legion",
            "Obsidian Guard", "Solar Dominion", "Thunder Wing", "Frost Covenant"
    };
    private static final String[] AC_SIM_ALLI_SHORTS = new String[] {
            "ICT", "PHX", "APX", "STM", "OBS", "SLD", "THD", "FRC"
    };
    private static final String[] AC_SIM_ALLI_FLAGS = new String[] {
            "2,1,1", "3,2,1", "4,1,2", "5,3,1", "6,2,2", "1,4,1", "2,5,3", "3,4,2"
    };
    private static final long[] AC_SIM_ALLI_POWERS = new long[] {
            62000000L, 58000000L, 54000000L, 50000000L, 46000000L, 42000000L, 38000000L, 34000000L
    };
    private static final int[] AC_BP_TASK_TARGETS = new int[] { 1, 1, 1, 1, 1 };
    private static final int[] AC_BP_TASK_SCORES = new int[] { 100, 120, 120, 130, 130 };
    private static final String[] AC_BP_TASK_DESCS = new String[] {
            "派遣部队加入联盟争霸赛 ($0次)",
            "调整或换路部署联盟阵型 ($0次)",
            "进行联盟争霸赛部队特训 ($0次)",
            "参与星级赛竞猜投票 ($0次)",
            "购买或使用联盟战场道具 ($0次)"
    };

    private static final Random RNG = new Random();

    // CRITICAL STATIC INIT ORDER: `instance` MUST stay BELOW ALL static final constants!
    public static final Batch6Wave52Service instance = new Batch6Wave52Service();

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

    private static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    private static int serverId() {
        try {
            return ConstantConfig.server_id > 0 ? ConstantConfig.server_id : 1;
        } catch (Throwable ignored) {
            return 1;
        }
    }

    // TINYINT(1)-safe conversion helpers (NEVER raw-cast JDBC columns to Number!)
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

    private String payItemOrMojo(UserInfo user, int itemGid, int needCount, int mojoFallback, String sceneLabel) {
        if (needCount <= 0 && mojoFallback <= 0) return null;
        if (itemGid > 0 && needCount > 0 && isItemRegistered(itemGid)) {
            int owned = getTotalOwnedItemCount(user.getId(), itemGid);
            if (owned >= needCount) {
                List<ItemInfo> items = ItemService.instance.getItems(user.getId(), itemGid);
                int remain = needCount;
                if (items != null) {
                    for (ItemInfo item : items) {
                        if (remain <= 0) break;
                        if (item == null || item.getCount() <= 0 || item.isExpireTime()) continue;
                        int take = Math.min(remain, item.getCount());
                        RewardService.getInstance().pay(user, itemGid, take, item.getLevel());
                        remain -= take;
                    }
                }
                if (remain == 0) return null;
            }
        }
        if (mojoFallback <= 0) return null;
        if (user.getMojoAndFreeMojo() < mojoFallback) {
            return sceneLabel + " 金币不足（需要 " + mojoFallback + " 金币）";
        }
        if (RewardService.getInstance() != null) {
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojoFallback);
        }
        return null;
    }

    private String lookupUserName(long uid, String fallback) {
        if (fallback != null && !fallback.isEmpty()) return fallback;
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT name FROM doomsday_game1.user_info WHERE id=? LIMIT 1", uid);
            if (rows != null && !rows.isEmpty() && rows.get(0).get("name") != null) {
                String n = String.valueOf(rows.get(0).get("name"));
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

    private static String normalizeCommaFlag(String flag) {
        if (flag == null || flag.trim().isEmpty()) return "1,1,1";
        String f = flag.trim().replace('_', ',');
        if (!f.contains(",")) return "1,1,1";
        return f;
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
        id.allianceId = 810000L + (uid % 100000L);
        id.name = "Aegis Vanguard";
        id.shortName = "AEG";
        return id;
    }

    // ==================== Shared View Builders ====================

    public ViewWave52User buildWave52User(long uid, String fallbackName, int srvId,
                                          long alliId, String alliShort, String alliFull,
                                          String alliFlag, int power, int rankIndex,
                                          long rankScore, int betNum) {
        ViewWave52User out = new ViewWave52User();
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
            out.power = Integer.valueOf(power > 0 ? power : 5000000);
        }
        if (out.allianceId == null || out.allianceId.longValue() <= 0L) {
            out.allianceId = Long.valueOf(alliId);
        }
        if (out.allianceShortName == null || out.allianceShortName.isEmpty()) {
            out.allianceShortName = alliShort != null ? alliShort : "";
        }
        if (out.allianceFullName == null || out.allianceFullName.isEmpty()) {
            out.allianceFullName = alliFull != null ? alliFull : "";
        }
        if (out.allianceFlag == null || out.allianceFlag.isEmpty()) {
            out.allianceFlag = normalizeCommaFlag(alliFlag);
        }
        if (out.icon == null) out.icon = Long.valueOf(1L + (Math.abs(uid) % 6L));
        if (out.iconBox == null) out.iconBox = Integer.valueOf(0);
        if (out.vip == null) out.vip = Integer.valueOf(10);
        if (srvId > 0) {
            out.serverId = Integer.valueOf(srvId);
        } else if (out.serverId == null || out.serverId.intValue() <= 0) {
            out.serverId = Integer.valueOf(serverId());
        }
        if (out.x == null) out.x = Integer.valueOf(500);
        if (out.y == null) out.y = Integer.valueOf(500);
        out.commonRankIndex = Integer.valueOf(rankIndex);
        out.commnRankScore = Long.valueOf(rankScore);
        out.rankScore = Integer.valueOf((int) Math.min(Integer.MAX_VALUE, Math.max(0L, rankScore)));
        out.lordWarBetNum = Integer.valueOf(Math.max(0, betNum));
        if (out.battleTechs == null || out.battleTechs.isEmpty()) {
            out.battleTechs = defaultTechAttrs();
        }
        return out;
    }

    public ViewWave52Alliance buildWave52Alliance(long alliId, String shortName, String name, String flag,
                                                  int srvId, long power, int memberCount,
                                                  int rankIndex, long rankScore,
                                                  int star, int betNum, int laneScore) {
        ViewWave52Alliance a = new ViewWave52Alliance();
        a.id = alliId;
        a.shortName = shortName != null ? shortName : "ALY";
        a.name = name != null ? name : ("Alliance#" + alliId);
        a.flag = normalizeCommaFlag(flag);
        a.serverId = Integer.valueOf(srvId > 0 ? srvId : serverId());
        a.power = Long.valueOf(power > 0L ? power : 45000000L);
        a.memberCount = Integer.valueOf(memberCount > 0 ? memberCount : 30);
        a.maxMemberCount = Integer.valueOf(100);
        a.rank = Integer.valueOf(rankIndex > 0 ? rankIndex : 1);
        a.commonRankIndex = Integer.valueOf(rankIndex > 0 ? rankIndex : 1);
        a.commnRankScore = Long.valueOf(Math.max(0L, rankScore));
        a.leagueWarStar = Integer.valueOf(Math.max(0, star));
        a.leagueWarBetNum = Integer.valueOf(Math.max(0, betNum));
        a.leagueWarScore = Integer.valueOf(Math.max(0, laneScore));
        return a;
    }

    public static List<Integer> defaultTechAttrs() {
        return new ArrayList<Integer>(Arrays.asList(
                50397213, 350, 50397214, 320, 50397215, 340,
                50397216, 310, 50397217, 380, 50397218, 300,
                50397254, 420, 50397255, 390, 50397279, 280));
    }

    public static Map<Integer, Integer> defaultMirrorArmy() {
        Map<Integer, Integer> m = new LinkedHashMap<Integer, Integer>();
        m.put(WARRIOR_BRAVE_LV1, 600);
        m.put(WARRIOR_GUNNER_LV1, 600);
        m.put(WARRIOR_BRAVE_LV3, 400);
        m.put(WARRIOR_GUNNER_LV3, 400);
        return m;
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

    private static Map<Integer, Integer> flatListToSoldierMap(List<Integer> flat) {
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

    private static String toKeyMapJson(Map<?, ?> map) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        if (map != null) {
            for (Map.Entry<?, ?> e : map.entrySet()) {
                out.put(String.valueOf(e.getKey()), e.getValue());
            }
        }
        return JSON.toJSONString(out);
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

    public BattleData buildSimulatedBattleData(long battleId, ViewWave52User atk, ViewWave52User def, boolean atkWin) {
        BattleData bd = new BattleData();
        bd.id = battleId > 0L ? battleId : (System.currentTimeMillis() / 10L);
        long atkId = (atk != null && atk.id != null) ? atk.id.longValue() : 1L;
        long defId = (def != null && def.id != null) ? def.id.longValue() : 9501001L;
        long atkSourceId = atkId;
        long defSourceId = (defId != atkId) ? defId : (defId + 1L);

        bd.attacker = atkId;
        bd.defender = defId;
        bd.attackArmySourceId = Long.valueOf(atkSourceId);
        bd.defenceArmySourceId = Long.valueOf(defSourceId);
        bd.attackerWin = Boolean.valueOf(atkWin);
        bd.maxWarriorInBattle = 2000;
        bd.skipFrame = 0;
        bd.randomSeed = Integer.valueOf(2376);

        if (atk != null) {
            atk.armySourceId = Long.valueOf(atkSourceId);
            bd.users.put(Long.valueOf(atkId), atk);
        }
        if (def != null) {
            def.armySourceId = Long.valueOf(defSourceId);
            bd.users.put(Long.valueOf(defId), def);
        }

        if (atk != null && def != null && WarriorConfManager.getInstance() != null) {
            Map<Integer, Integer> validAtk = new LinkedHashMap<Integer, Integer>(defaultMirrorArmy());
            Map<Integer, Integer> validDef = new LinkedHashMap<Integer, Integer>();
            for (Map.Entry<Integer, Integer> e : validAtk.entrySet()) {
                int cnt = e.getValue().intValue();
                int scaled = atkWin ? Math.max(20, (cnt * 35) / 100) : Math.max(80, (cnt * 180) / 100);
                validDef.put(e.getKey(), Math.min(2000, scaled));
            }

            BattleTroopData atkTroop = new BattleTroopData();
            atkTroop.troopId = atkId;
            atkTroop.userId = Long.valueOf(atkId);
            atkTroop.armyId = Integer.valueOf(-1);
            atkTroop.armySourceId = Long.valueOf(atkSourceId);
            atkTroop.arriveTime = 0L;
            atkTroop.arriveFrame = 0;
            atkTroop.isAttack = Boolean.TRUE;
            atkTroop.userView = atk;
            new TroopFormation(atkId, validAtk).buildData(atkTroop, BattleFieldPosition.top);

            BattleTroopData defTroop = new BattleTroopData();
            defTroop.troopId = -Math.abs(defId == 0L ? 9501001L : defId);
            defTroop.userId = Long.valueOf(defId);
            defTroop.armyId = Integer.valueOf(-1);
            defTroop.armySourceId = Long.valueOf(defSourceId);
            defTroop.arriveTime = 0L;
            defTroop.arriveFrame = 0;
            defTroop.isAttack = Boolean.FALSE;
            defTroop.userView = def;
            new TroopFormation(defId, validDef).buildData(defTroop, BattleFieldPosition.bottom);

            bd.marchingTroops.add(atkTroop);
            bd.marchingTroops.add(defTroop);
        }
        return bd;
    }

    private ViewWave52MailBattleUser buildMailBattleUser(ViewWave52User user, Map<Integer, Integer> army,
                                                         boolean winner, List<Integer> lwPveBuffs,
                                                         List<Integer> acUserBuffs) {
        ViewWave52MailBattleUser u = new ViewWave52MailBattleUser();
        u.user = user;
        u.powerLose = Integer.valueOf(winner ? 12000 : 48000);
        u.resource = new ArrayList<Integer>();
        u.soliders = new ArrayList<ViewMailSolider>();
        u.effs = defaultTechAttrs();
        u.petLevel = 0;
        u.titanStaminaCost = new ArrayList<Integer>();
        if (lwPveBuffs != null) u.lordWarBuffFromPve = lwPveBuffs;
        if (acUserBuffs != null) u.leagueWarUserBuff = acUserBuffs;

        Map<Integer, Integer> src = (army != null && !army.isEmpty()) ? army : defaultMirrorArmy();
        for (Map.Entry<Integer, Integer> e : src.entrySet()) {
            int cnt = e.getValue() != null ? e.getValue().intValue() : 0;
            if (cnt <= 0) continue;
            ViewMailSolider ms = new ViewMailSolider(e.getKey().intValue());
            int injury = winner ? Math.max(1, cnt / 12) : Math.max(1, cnt * 2 / 3);
            ms.survival = Integer.valueOf(Math.max(0, cnt - injury));
            ms.injury = Integer.valueOf(injury);
            ms.death = Integer.valueOf(0);
            ms.kill = Integer.valueOf(winner ? Math.max(10, cnt / 2) : Math.max(5, cnt / 5));
            ms.killPop = ms.kill;
            u.soliders.add(ms);
        }
        return u;
    }

    // =========================================================================
    // MODULE A: 3077 SoloFight / LordWar (17 RPCs: 970500-970519)
    // =========================================================================

    public static class LordWarState {
        public long userId;
        public long actId;
        public int status = LW_DEFAULT_STATUS; // 0..7 (client adds +1)
        public boolean signedUp = true;
        public int userStatus = 0; // 0=trial not passed, 1=passed
        public int groupType = 1;  // 1=Crown, 2=Gold
        public int winCount = 2;
        public long rankScore = 1850L;
        public int curPveLayer = 1;
        public int maxLayer = LW_MAX_LAYER;
        public long fighterId = 0L;
        public Map<Integer, Integer> allSoldiers = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> curSoldiers = new LinkedHashMap<Integer, Integer>();
        public JSONArray pveLayers = new JSONArray();
        public List<Integer> pveBuffs = new ArrayList<Integer>();
        public JSONArray pveHistory = new JSONArray();
        public int cheatBuyNum = 0;
        public long betMatchupId = 0L;
        public long betUserId = 0L;
        public int betMojo = 0;
        public int bpExp = 250;
        public boolean bpUnlocked = true;
        public long bpClaimedMask = 0L;
        public Map<Integer, Integer> bpTaskProgress = new LinkedHashMap<Integer, Integer>();
        public int bpTaskClaimedMask = 0;
        public int bpGachaLeft = 2;
        public int levelClaimedMask = 0;
        public boolean techTipAck = false;
        public Map<Integer, Integer> itemBag = new LinkedHashMap<Integer, Integer>();
        public boolean dailyPopShown = true;
    }

    public static class LordWarResult {
        public boolean ok = true;
        public String message = "ok";
        public long actId;
        public LordWarState state;
        public AllianceIdentity myAlliance;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public int attackWin = 1;
        public ViewMailLordWarPve lastPveMail;
        public BattleData lastBattleData;
        public ViewWave52MailPvp pvpMail;
        public List<ViewLordWarMatchupInfo> yesterdayMatches = new ArrayList<ViewLordWarMatchupInfo>();
        public long detailTargetUid;
        public int detailPre;
        public int bpOpType;
    }

    private long resolveLordWarActId(long actId) {
        return actId > 0L ? actId : DEFAULT_LORD_WAR_ACT_ID;
    }

    private JSONArray createDefaultLordWarLayers() {
        // 8-node PVE track: layers 1,2 (enemy), 11 (rest/buff), 3,4 (enemy), 12 (rest/buff), 5 (enemy), 6 (boss) -> 6 combat layers
        JSONArray arr = new JSONArray();
        int[][] defs = new int[][] {
                // {order, layerId, type(0=enemy,1=boss,2=rest), m1, m2, m3}
                { 1, 1, 0, 1001, 1002, 1003 },
                { 2, 2, 0, 1002, 1003, 1004 },
                { 3, 11, 2, 0, 0, 0 },
                { 4, 3, 0, 1003, 1004, 1005 },
                { 5, 4, 0, 1004, 1005, 1006 },
                { 6, 12, 2, 0, 0, 0 },
                { 7, 5, 0, 1005, 1006, 1007 },
                { 8, 6, 1, 1008, 0, 0 }
        };
        for (int[] d : defs) {
            JSONObject o = new JSONObject();
            o.put("order", d[0]);
            o.put("layer", d[1]);
            o.put("ty", d[2]);
            o.put("f", 0);
            o.put("w_m_g", 0);
            o.put("s_bu", 0);
            o.put("cheat", 0);
            JSONArray mg = new JSONArray();
            if (d[3] > 0) mg.add(d[3]);
            if (d[4] > 0) mg.add(d[4]);
            if (d[5] > 0) mg.add(d[5]);
            o.put("m_g", mg);
            o.put("b_l", rollLordWarBuffIds(d[0]));
            o.put("s_b_l", new JSONArray());
            arr.add(o);
        }
        return arr;
    }

    private JSONArray rollLordWarBuffIds(int seedOffset) {
        JSONArray out = new JSONArray();
        int total = LW_BUFF_EFFECT_GIDS.length * 3; // 30 buffs: id 1..30
        Set<Integer> picked = new LinkedHashSet<Integer>();
        int start = Math.abs((seedOffset * 7 + RNG.nextInt(total))) % total;
        for (int i = 0; picked.size() < 3 && i < total; i++) {
            int id = ((start + i * 3) % total) + 1;
            picked.add(id);
        }
        for (Integer id : picked) out.add(id);
        return out;
    }

    private LordWarState loadOrCreateLordWarState(UserInfo user, long actId) {
        long aid = resolveLordWarActId(actId);
        List<Map<String, Object>> rows = queryRows(
                "SELECT * FROM doomsday_game1.user_lord_war WHERE user_id=? AND act_id=? LIMIT 1",
                user.getId(), aid);
        if (rows != null && !rows.isEmpty()) {
            return mapLordWarRow(rows.get(0));
        }
        LordWarState s = new LordWarState();
        s.userId = user.getId();
        s.actId = aid;
        s.status = LW_DEFAULT_STATUS;
        s.signedUp = true;
        s.userStatus = 0;
        s.groupType = 1;
        s.winCount = 2;
        s.rankScore = 1850L;
        s.curPveLayer = 1;
        s.maxLayer = LW_MAX_LAYER;
        s.allSoldiers = defaultMirrorArmy();
        s.curSoldiers = defaultMirrorArmy();
        s.pveLayers = createDefaultLordWarLayers();
        s.pveBuffs = new ArrayList<Integer>(Arrays.asList(1, 5));
        s.pveHistory = new JSONArray();
        s.bpExp = 250;
        s.bpUnlocked = true;
        s.bpGachaLeft = 2;
        s.bpTaskProgress.put(1, 1); // Task 1 claimable immediately for BP red dot
        s.bpTaskProgress.put(2, 1);
        s.bpTaskProgress.put(3, 1);
        s.bpTaskProgress.put(4, 0);
        s.bpTaskProgress.put(5, 0);
        s.itemBag.put(ITEM_SF_KING_STAR, 200);
        s.itemBag.put(ITEM_SF_TRIAL_KEY, 2);
        s.itemBag.put(ITEM_SF_MICRO_HEALING, 3);
        s.itemBag.put(ITEM_SF_MICRO_REVIVAL, 2);
        s.dailyPopShown = true;
        saveLordWarState(s);
        return s;
    }

    private LordWarState mapLordWarRow(Map<String, Object> r) {
        LordWarState s = new LordWarState();
        s.userId = asLong(r.get("user_id"));
        s.actId = asLong(r.get("act_id"));
        s.status = asInt(r.get("status"));
        s.signedUp = asBool(r.get("signed_up"));
        s.userStatus = asInt(r.get("user_status"));
        s.groupType = Math.max(1, asInt(r.get("group_type")));
        s.winCount = asInt(r.get("win_count"));
        s.rankScore = asLong(r.get("rank_score"));
        s.curPveLayer = Math.max(1, asInt(r.get("cur_pve_layer")));
        s.maxLayer = Math.max(1, asInt(r.get("max_layer")));
        s.fighterId = asLong(r.get("fighter_id"));
        s.allSoldiers = parseIntIntMapJson(asStr(r.get("all_soldiers_json"), "{}"));
        if (s.allSoldiers.isEmpty()) s.allSoldiers = defaultMirrorArmy();
        s.curSoldiers = parseIntIntMapJson(asStr(r.get("cur_soldiers_json"), "{}"));
        if (s.curSoldiers.isEmpty()) s.curSoldiers = new LinkedHashMap<Integer, Integer>(s.allSoldiers);
        try {
            JSONArray la = JSON.parseArray(asStr(r.get("pve_layers_json"), "[]"));
            s.pveLayers = (la != null && !la.isEmpty()) ? la : createDefaultLordWarLayers();
        } catch (Exception ignored) {
            s.pveLayers = createDefaultLordWarLayers();
        }
        s.pveBuffs = parseIntListJson(asStr(r.get("pve_buffs_json"), "[]"));
        try {
            JSONArray ha = JSON.parseArray(asStr(r.get("pve_history_json"), "[]"));
            s.pveHistory = (ha != null) ? ha : new JSONArray();
        } catch (Exception ignored) {
            s.pveHistory = new JSONArray();
        }
        s.cheatBuyNum = asInt(r.get("cheat_buy_num"));
        s.betMatchupId = asLong(r.get("bet_matchup_id"));
        s.betUserId = asLong(r.get("bet_user_id"));
        s.betMojo = asInt(r.get("bet_mojo"));
        s.bpExp = asInt(r.get("bp_exp"));
        s.bpUnlocked = asBool(r.get("bp_unlocked"));
        s.bpClaimedMask = asLong(r.get("bp_claimed_mask"));
        s.bpTaskProgress = parseIntIntMapJson(asStr(r.get("bp_task_progress_json"), "{}"));
        s.bpTaskClaimedMask = asInt(r.get("bp_task_claimed_mask"));
        s.bpGachaLeft = asInt(r.get("bp_gacha_left"));
        s.levelClaimedMask = asInt(r.get("level_claimed_mask"));
        s.techTipAck = asBool(r.get("tech_tip_ack"));
        s.itemBag = parseIntIntMapJson(asStr(r.get("item_bag_json"), "{}"));
        s.dailyPopShown = asBool(r.get("daily_pop_shown"));
        return s;
    }

    private void saveLordWarState(LordWarState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_lord_war ("
                        + "user_id, act_id, status, signed_up, user_status, group_type, win_count, rank_score, "
                        + "cur_pve_layer, max_layer, fighter_id, all_soldiers_json, cur_soldiers_json, "
                        + "pve_layers_json, pve_buffs_json, pve_history_json, cheat_buy_num, "
                        + "bet_matchup_id, bet_user_id, bet_mojo, bp_exp, bp_unlocked, bp_claimed_mask, "
                        + "bp_task_progress_json, bp_task_claimed_mask, bp_gacha_left, level_claimed_mask, "
                        + "tech_tip_ack, item_bag_json, daily_pop_shown"
                        + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "status=VALUES(status), signed_up=VALUES(signed_up), user_status=VALUES(user_status), "
                        + "group_type=VALUES(group_type), win_count=VALUES(win_count), rank_score=VALUES(rank_score), "
                        + "cur_pve_layer=VALUES(cur_pve_layer), max_layer=VALUES(max_layer), fighter_id=VALUES(fighter_id), "
                        + "all_soldiers_json=VALUES(all_soldiers_json), cur_soldiers_json=VALUES(cur_soldiers_json), "
                        + "pve_layers_json=VALUES(pve_layers_json), pve_buffs_json=VALUES(pve_buffs_json), "
                        + "pve_history_json=VALUES(pve_history_json), cheat_buy_num=VALUES(cheat_buy_num), "
                        + "bet_matchup_id=VALUES(bet_matchup_id), bet_user_id=VALUES(bet_user_id), bet_mojo=VALUES(bet_mojo), "
                        + "bp_exp=VALUES(bp_exp), bp_unlocked=VALUES(bp_unlocked), bp_claimed_mask=VALUES(bp_claimed_mask), "
                        + "bp_task_progress_json=VALUES(bp_task_progress_json), bp_task_claimed_mask=VALUES(bp_task_claimed_mask), "
                        + "bp_gacha_left=VALUES(bp_gacha_left), level_claimed_mask=VALUES(level_claimed_mask), "
                        + "tech_tip_ack=VALUES(tech_tip_ack), item_bag_json=VALUES(item_bag_json), "
                        + "daily_pop_shown=VALUES(daily_pop_shown)",
                s.userId, s.actId, s.status, s.signedUp ? 1 : 0, s.userStatus, s.groupType, s.winCount, s.rankScore,
                s.curPveLayer, s.maxLayer, s.fighterId, toKeyMapJson(s.allSoldiers), toKeyMapJson(s.curSoldiers),
                s.pveLayers.toJSONString(), JSON.toJSONString(s.pveBuffs), s.pveHistory.toJSONString(), s.cheatBuyNum,
                s.betMatchupId, s.betUserId, s.betMojo, s.bpExp, s.bpUnlocked ? 1 : 0, s.bpClaimedMask,
                toKeyMapJson(s.bpTaskProgress), s.bpTaskClaimedMask, s.bpGachaLeft, s.levelClaimedMask,
                s.techTipAck ? 1 : 0, toKeyMapJson(s.itemBag), s.dailyPopShown ? 1 : 0);
    }

    private void bumpLordWarTask(LordWarState s, int taskId, int delta) {
        int cur = s.bpTaskProgress.containsKey(taskId) ? s.bpTaskProgress.get(taskId).intValue() : 0;
        s.bpTaskProgress.put(taskId, cur + Math.max(1, delta));
    }

    private JSONObject findCurrentLordWarLayer(LordWarState s) {
        if (s.pveLayers == null || s.pveLayers.isEmpty()) {
            s.pveLayers = createDefaultLordWarLayers();
        }
        for (int i = 0; i < s.pveLayers.size(); i++) {
            JSONObject o = s.pveLayers.getJSONObject(i);
            if (o != null && o.getIntValue("f") == 0) {
                return o;
            }
        }
        return null;
    }

    private int countClearedCombatLayers(LordWarState s) {
        int cleared = 0;
        if (s.pveLayers != null) {
            for (int i = 0; i < s.pveLayers.size(); i++) {
                JSONObject o = s.pveLayers.getJSONObject(i);
                if (o != null && o.getIntValue("ty") != 2 && o.getIntValue("f") == 1) {
                    cleared++;
                }
            }
        }
        return cleared;
    }

    public LordWarResult queryLordWarPanel(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public LordWarResult signUpLordWar(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            s.signedUp = true;
            if (s.allSoldiers.isEmpty()) {
                s.allSoldiers = defaultMirrorArmy();
                s.curSoldiers = defaultMirrorArmy();
            }
            bumpLordWarTask(s, 1, 1);
            saveLordWarState(s);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.message = "已成功报名领主争霸赛";
            return res;
        }
    }

    public LordWarResult setLordWarTroops(UserInfo user, long actId, int syncBuff, List<Integer> soldiers, long fighterId) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            Map<Integer, Integer> parsed = flatListToSoldierMap(soldiers);
            if (!parsed.isEmpty()) {
                s.allSoldiers = parsed;
                s.curSoldiers = new LinkedHashMap<Integer, Integer>(parsed);
            } else if (s.allSoldiers.isEmpty()) {
                s.allSoldiers = defaultMirrorArmy();
                s.curSoldiers = defaultMirrorArmy();
            }
            if (fighterId > 0L) s.fighterId = fighterId;
            if (syncBuff > 0) {
                bumpLordWarTask(s, 5, 1);
            } else {
                bumpLordWarTask(s, 2, 1);
            }
            s.bpExp += 20;
            saveLordWarState(s);

            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.message = syncBuff > 0 ? "已将最新属性同步至领主争霸部队" : "领主争霸部队编组已保存";
            return res;
        }
    }

    public LordWarResult queryLordWarTroopDetail(UserInfo user, long actId, long tarUserId, int pre) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.detailTargetUid = (tarUserId > 0L) ? tarUserId : user.getId();
            res.detailPre = pre;
            return res;
        }
    }

    public LordWarResult executeLordWarPve(UserInfo user, long actId, int opType, int gid, int costGid, int costNum) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;

            JSONObject cur = findCurrentLordWarLayer(s);
            if (opType == 0) {
                // Query / enter PVE trials
                res.message = "领主试炼数据已加载";
                return res;
            }
            if (cur == null) {
                s.userStatus = 1;
                saveLordWarState(s);
                res.message = "今日指挥官试炼已全部通关";
                return res;
            }

            if (opType == 1) {
                // Challenge monster OR instant-clear via TrialKey (67240460)
                boolean isCheat = (costGid == ITEM_SF_TRIAL_KEY);
                int monsterGid = gid > 0 ? gid : (cur.getJSONArray("m_g") != null && !cur.getJSONArray("m_g").isEmpty()
                        ? cur.getJSONArray("m_g").getIntValue(0) : 1001);
                if (isCheat) {
                    int need = Math.max(1, costNum);
                    int bagCnt = s.itemBag.containsKey(ITEM_SF_TRIAL_KEY) ? s.itemBag.get(ITEM_SF_TRIAL_KEY).intValue() : 0;
                    if (getTotalOwnedItemCount(user.getId(), ITEM_SF_TRIAL_KEY) >= need) {
                        payItemOrMojo(user, ITEM_SF_TRIAL_KEY, need, 0, "使用试炼秘钥");
                    } else if (bagCnt >= need) {
                        s.itemBag.put(ITEM_SF_TRIAL_KEY, bagCnt - need);
                    } else {
                        String err = payItemOrMojo(user, 0, 0, LW_CHEAT_PRICE * need, "使用试炼秘钥");
                        if (err != null) {
                            res.ok = false;
                            res.message = err;
                            return res;
                        }
                    }
                    cur.put("cheat", 1);
                    cur.put("w_m_g", monsterGid);
                } else {
                    if (sumSoldierCount(s.curSoldiers) <= 0) {
                        res.ok = false;
                        res.message = "当前存活士兵不足，请先治疗伤兵";
                        return res;
                    }
                    // Apply realistic ~8% casualty while ensuring at least 1 soldier survives
                    for (Map.Entry<Integer, Integer> e : s.curSoldiers.entrySet()) {
                        int c = e.getValue().intValue();
                        int loss = Math.max(1, c / 12);
                        e.setValue(Math.max(1, c - loss));
                    }
                    cur.put("w_m_g", monsterGid);
                }
                cur.put("b_l", rollLordWarBuffIds(cur.getIntValue("order") + s.pveBuffs.size()));

                // Build battle report & persist history
                int combatLayer = cur.getIntValue("layer");
                long battleId = (nowSec() * 100L) + (combatLayer % 100);
                ViewWave52User selfU = buildWave52User(user.getId(), user.getName(), myAlli.serverId,
                        myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag, 6500000, 1, s.rankScore, 0);
                ViewWave52User mobU = buildWave52User(9900000L + monsterGid, "试炼守卫 Lv." + combatLayer, 1,
                        0L, "", "", "1,1,1", 4000000 + combatLayer * 350000, 1, 0L, 0);
                ViewMailLordWarPve mail = buildPveMailView(selfU, mobU, s.allSoldiers, combatLayer, monsterGid, battleId, nowSec(), s.pveBuffs);
                res.lastPveMail = mail;
                res.lastBattleData = buildSimulatedBattleData(battleId, selfU, mobU, true);
                res.attackWin = 1;

                JSONObject hist = new JSONObject();
                hist.put("battleId", battleId);
                hist.put("layer", combatLayer);
                hist.put("monsterGid", monsterGid);
                hist.put("atkwin", true);
                hist.put("battleTime", nowSec());
                s.pveHistory.add(0, hist);
                while (s.pveHistory.size() > LW_MAX_HISTORY) {
                    s.pveHistory.remove(s.pveHistory.size() - 1);
                }
                s.rankScore += 120L;
                s.bpExp += 40;
                bumpLordWarTask(s, 3, 1);
                saveLordWarState(s);
                res.message = isCheat ? "使用试炼秘钥直接通过本层，请选择增益" : "试炼战斗胜利！请选择试炼增益";
                return res;
            }

            if (opType == 2) {
                // Select free buff (gid > 0) OR heal on rest/buff layer (gid == 0)
                if (gid > 0) {
                    s.pveBuffs.add(Integer.valueOf(gid));
                    JSONArray sbl = new JSONArray();
                    sbl.add(gid);
                    cur.put("s_b_l", sbl);
                    cur.put("f", 1);
                } else {
                    // Rest layer heal: restore 50% of wounded soldiers
                    healLordWarSoldiersByPermille(s, 500);
                    cur.put("f", 1);
                    bumpLordWarTask(s, 5, 1);
                }
                int cleared = countClearedCombatLayers(s);
                s.curPveLayer = Math.min(s.maxLayer, cleared + 1);
                if (findCurrentLordWarLayer(s) == null) {
                    s.curPveLayer = s.maxLayer;
                    s.userStatus = 1;
                    s.rankScore += 300L;
                    s.bpExp += 100;
                }
                saveLordWarState(s);
                res.message = (gid > 0) ? "已获取试炼增益并进入下一层" : "已在治疗室恢复伤兵并进入下一层";
                return res;
            }

            if (opType == 3) {
                // Refresh buff options
                int payGid = costGid > 0 ? costGid : ITEM_SF_KING_STAR;
                int need = costNum > 0 ? costNum : LW_BUFF_REFRESH_COST;
                int bagCnt = s.itemBag.containsKey(payGid) ? s.itemBag.get(payGid).intValue() : 0;
                if (payGid != GlobalType.mojo.id() && getTotalOwnedItemCount(user.getId(), payGid) >= need) {
                    payItemOrMojo(user, payGid, need, 0, "刷新试炼增益");
                } else if (payGid != GlobalType.mojo.id() && bagCnt >= need) {
                    s.itemBag.put(payGid, bagCnt - need);
                } else {
                    String err = payItemOrMojo(user, 0, 0, Math.min(50, need), "刷新试炼增益");
                    if (err != null) {
                        res.ok = false;
                        res.message = err;
                        return res;
                    }
                }
                cur.put("b_l", rollLordWarBuffIds(cur.getIntValue("order") + RNG.nextInt(50)));
                saveLordWarState(s);
                res.message = "试炼增益选项已刷新";
                return res;
            }

            if (opType == 5) {
                // On type=2 rest/buff layer, player chose buff selection instead of healing
                cur.put("s_bu", 1);
                cur.put("b_l", rollLordWarBuffIds(cur.getIntValue("order") + 13));
                saveLordWarState(s);
                res.message = "已开启增益选择界面";
                return res;
            }

            res.message = "试炼状态已同步";
            return res;
        }
    }

    private void healLordWarSoldiersByPermille(LordWarState s, int permille) {
        for (Map.Entry<Integer, Integer> e : s.allSoldiers.entrySet()) {
            int gid = e.getKey().intValue();
            int maxCnt = e.getValue().intValue();
            int curCnt = s.curSoldiers.containsKey(gid) ? s.curSoldiers.get(gid).intValue() : 0;
            int wounded = Math.max(0, maxCnt - curCnt);
            if (wounded > 0) {
                int heal = (permille >= 1000) ? wounded : Math.max(1, (int) Math.ceil(wounded * (permille / 1000.0)));
                s.curSoldiers.put(gid, Math.min(maxCnt, curCnt + heal));
            }
        }
    }

    public LordWarResult cureLordWarTroops(UserInfo user, long actId, int itemGid) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            int totalAll = sumSoldierCount(s.allSoldiers);
            int totalCur = sumSoldierCount(s.curSoldiers);
            if (totalCur >= totalAll) {
                res.message = "当前部队已满编，无需治疗";
                return res;
            }
            int useGid = (itemGid == ITEM_SF_MICRO_HEALING || itemGid == ITEM_SF_MICRO_REVIVAL)
                    ? itemGid : ITEM_SF_MICRO_HEALING;
            int permille = (useGid == ITEM_SF_MICRO_REVIVAL) ? 1000 : 500;
            int bagCnt = s.itemBag.containsKey(useGid) ? s.itemBag.get(useGid).intValue() : 0;
            if (getTotalOwnedItemCount(user.getId(), useGid) >= 1) {
                payItemOrMojo(user, useGid, 1, 0, "治疗试炼伤兵");
            } else if (bagCnt >= 1) {
                s.itemBag.put(useGid, bagCnt - 1);
            } else {
                String err = payItemOrMojo(user, ITEM_SF_KING_STAR, LW_POTION_PRICE, LW_POTION_PRICE, "购买并使用复苏液");
                if (err != null) {
                    res.ok = false;
                    res.message = err;
                    return res;
                }
            }
            healLordWarSoldiersByPermille(s, permille);
            bumpLordWarTask(s, 5, 1);
            saveLordWarState(s);
            res.message = (permille >= 1000) ? "使用微光复苏液恢复了全部伤兵" : "使用微光治疗剂恢复了50%伤兵";
            return res;
        }
    }

    public LordWarResult queryLordWarPveHistory(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public LordWarResult betLordWar(UserInfo user, long actId, long matchupId, long tarUserId, int mojo) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (s.betMojo > 0) {
                res.ok = false;
                res.message = "本轮领主争霸已参与竞猜";
                return res;
            }
            int amt = (mojo > 0) ? Math.min(mojo, 10000) : 100;
            String err = payItemOrMojo(user, 0, 0, amt, "领主争霸竞猜");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            s.betMatchupId = matchupId > 0L ? matchupId : 1L;
            s.betUserId = tarUserId > 0L ? tarUserId : LW_SIM_UIDS[0];
            s.betMojo = amt;
            s.bpExp += 50;
            bumpLordWarTask(s, 4, 1);
            saveLordWarState(s);
            res.message = "竞猜投票成功，已押注 " + amt + " 金币";
            return res;
        }
    }

    public LordWarResult queryLordWarYesterdayReport(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            res.yesterdayMatches = buildLordWarMatchups(user, s, myAlli, true);
            return res;
        }
    }

    public LordWarResult queryLordWarBattleMailPvp(UserInfo user, long actId, long matchupId) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;

            int idx = (int) (Math.abs(matchupId) % LW_SIM_UIDS.length);
            ViewWave52User atk = buildWave52User(user.getId(), user.getName(), myAlli.serverId,
                    myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.rankScore, 150);
            ViewWave52User def = buildSimLordWarUser(idx, 120);

            ViewWave52MailPvp mail = new ViewWave52MailPvp();
            mail.playBackId = Long.valueOf(matchupId > 0L ? 770000L + matchupId : 770001L);
            mail.atkVictory = Boolean.TRUE;
            mail.lordWarId = Long.valueOf(s.actId);
            mail.lordWarType = Integer.valueOf(s.groupType);
            mail.location = new ViewMailBattleLocation();
            mail.location.x = Integer.valueOf(500);
            mail.location.y = Integer.valueOf(500);
            mail.totalRes = new ArrayList<Integer>();
            mail.attackers = new ArrayList<ViewMailBattleUser>();
            mail.defenders = new ArrayList<ViewMailBattleUser>();
            List<Integer> pveEffs = buildLordWarPveFlatBuffs(s);
            mail.attackers.add(buildMailBattleUser(atk, s.allSoldiers, true, pveEffs, null));
            mail.defenders.add(buildMailBattleUser(def, defaultMirrorArmy(), false, null, null));
            res.pvpMail = mail;
            return res;
        }
    }

    public LordWarResult queryLordWarBattleReport(UserInfo user, long actId, long reportId) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            ViewWave52User atk = buildWave52User(user.getId(), user.getName(), myAlli.serverId,
                    myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.rankScore, 0);
            ViewWave52User def = buildSimLordWarUser(0, 0);
            res.lastBattleData = buildSimulatedBattleData(reportId, atk, def, true);
            return res;
        }
    }

    public LordWarResult handleLordWarBp(UserInfo user, long actId, int opType, int target) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.bpOpType = opType;

            if (opType == 1) {
                // Claim eligible BP tiers
                List<Reward> claimed = new ArrayList<Reward>();
                for (int lv = 1; lv <= LW_BP_LEVEL_COUNT; lv++) {
                    int reqExp = lv * LW_BP_EXP_STEP;
                    boolean already = (s.bpClaimedMask & (1L << (lv - 1))) != 0L;
                    if (!already && s.bpExp >= reqExp && (target <= 0 || reqExp <= target)) {
                        s.bpClaimedMask |= (1L << (lv - 1));
                        claimed.addAll(buildLordWarBpFreeRewards(lv));
                        if (s.bpUnlocked) {
                            claimed.addAll(buildLordWarBpAdvRewards(lv));
                        }
                    }
                }
                if (claimed.isEmpty()) {
                    res.ok = false;
                    res.message = "暂无可领取的战令奖励";
                    return res;
                }
                safeGiveRewards(user, claimed);
                s.rankScore += 50L;
                saveLordWarState(s);
                res.grantedRewards = claimed;
                res.message = "已领取领主争霸战令奖励";
                return res;
            }

            if (opType == 2) {
                // Max-level BP gacha draw
                if (s.bpGachaLeft <= 0) {
                    res.ok = false;
                    res.message = "满级战令宝箱抽奖次数不足";
                    return res;
                }
                s.bpGachaLeft--;
                List<Reward> pool = buildLordWarBpGachaPool();
                Reward hit = pool.get(RNG.nextInt(pool.size()));
                List<Reward> granted = Collections.singletonList(new Reward(hit.getId(), hit.getLevel(), hit.getCount()));
                safeGiveRewards(user, granted);
                saveLordWarState(s);
                res.grantedRewards = granted;
                res.message = "开启满级战令宝箱成功";
                return res;
            }

            if (opType == 3) {
                // Claim BP task reward
                int tid = target;
                if (tid < 1 || tid > LW_BP_TASK_TARGETS.length) {
                    res.ok = false;
                    res.message = "无效的战令任务ID";
                    return res;
                }
                boolean already = (s.bpTaskClaimedMask & (1 << (tid - 1))) != 0;
                int cur = s.bpTaskProgress.containsKey(tid) ? s.bpTaskProgress.get(tid).intValue() : 0;
                if (already || cur < LW_BP_TASK_TARGETS[tid - 1]) {
                    res.ok = false;
                    res.message = already ? "该战令任务已领取" : "该战令任务尚未完成";
                    return res;
                }
                s.bpTaskClaimedMask |= (1 << (tid - 1));
                s.bpExp += LW_BP_TASK_SCORES[tid - 1];
                if (s.bpExp >= LW_BP_LEVEL_COUNT * LW_BP_EXP_STEP) {
                    s.bpGachaLeft++;
                }
                List<Reward> taskRw = buildLordWarBpTaskRewards(tid);
                safeGiveRewards(user, taskRw);
                saveLordWarState(s);
                res.grantedRewards = taskRw;
                res.message = "战令任务领取成功，经验 +" + LW_BP_TASK_SCORES[tid - 1];
                return res;
            }

            // opType == 0: query
            res.message = "战令面板已加载";
            return res;
        }
    }

    public LordWarResult queryLordWarLevelPanel(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public LordWarResult claimLordWarLevelReward(UserInfo user, long actId, int target) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            int t = (target >= 1 && target <= LW_MAX_LAYER) ? target : 1;
            int cleared = Math.max(countClearedCombatLayers(s), s.userStatus > 0 ? LW_MAX_LAYER : (s.curPveLayer - 1));
            boolean already = (s.levelClaimedMask & (1 << (t - 1))) != 0;
            if (already) {
                res.ok = false;
                res.message = "该层关卡奖励已领取";
                return res;
            }
            if (cleared < t && t > 1) {
                res.ok = false;
                res.message = "尚未通关第 " + t + " 层试炼";
                return res;
            }
            s.levelClaimedMask |= (1 << (t - 1));
            List<Reward> rw = buildLordWarLevelRewards(t);
            safeGiveRewards(user, rw);
            saveLordWarState(s);
            res.grantedRewards = rw;
            res.message = "已领取第 " + t + " 层试炼里程碑奖励";
            return res;
        }
    }

    public LordWarResult buyLordWarItem(UserInfo user, long actId, int gid, int count) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            int buyGid = (gid > 0 && isItemRegistered(gid)) ? gid : ITEM_SF_TRIAL_KEY;
            int cnt = Math.max(1, Math.min(count > 0 ? count : 1, LW_CHEAT_DAILY_LIMIT));
            int price = (buyGid == ITEM_SF_TRIAL_KEY) ? LW_CHEAT_PRICE : LW_POTION_PRICE;
            int totalCost = price * cnt;

            int kingStarBag = s.itemBag.containsKey(ITEM_SF_KING_STAR) ? s.itemBag.get(ITEM_SF_KING_STAR).intValue() : 0;
            if (getTotalOwnedItemCount(user.getId(), ITEM_SF_KING_STAR) >= totalCost) {
                payItemOrMojo(user, ITEM_SF_KING_STAR, totalCost, 0, "购买领主争霸道具");
            } else if (kingStarBag >= totalCost) {
                s.itemBag.put(ITEM_SF_KING_STAR, kingStarBag - totalCost);
            } else {
                String err = payItemOrMojo(user, 0, 0, totalCost, "购买领主争霸道具");
                if (err != null) {
                    res.ok = false;
                    res.message = err;
                    return res;
                }
            }
            if (buyGid == ITEM_SF_TRIAL_KEY) {
                s.cheatBuyNum += cnt;
            }
            List<Reward> granted = Collections.singletonList(new Reward(buyGid, 0, cnt));
            safeGiveRewards(user, granted);
            saveLordWarState(s);
            res.grantedRewards = granted;
            res.message = "购买领主争霸道具成功 x" + cnt;
            return res;
        }
    }

    public LordWarResult ackLordWarTechChangeTip(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            s.techTipAck = true;
            saveLordWarState(s);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.message = "科技变更提示已确认";
            return res;
        }
    }

    public LordWarResult advanceLordWarStage(UserInfo user, long actId, Integer targetStage) {
        synchronized (lockFor(user.getId())) {
            LordWarState s = loadOrCreateLordWarState(user, actId);
            if (targetStage != null && targetStage.intValue() >= 0 && targetStage.intValue() <= 7) {
                s.status = targetStage.intValue();
            } else {
                s.status = (s.status + 1) % 8;
            }
            // Reset daily PVE & bet when moving to a new stage for repeatable single-server testing
            s.userStatus = 0;
            s.curPveLayer = 1;
            s.pveLayers = createDefaultLordWarLayers();
            s.curSoldiers = new LinkedHashMap<Integer, Integer>(s.allSoldiers);
            s.betMatchupId = 0L;
            s.betUserId = 0L;
            s.betMojo = 0;
            saveLordWarState(s);
            LordWarResult res = new LordWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.message = "领主争霸已切换至阶段 " + s.status;
            return res;
        }
    }

    // ==================== Module A View Builders (for Handler) ====================

    public ViewWave52User buildSimLordWarUser(int idx, int betNum) {
        int i = Math.abs(idx) % LW_SIM_UIDS.length;
        return buildWave52User(
                LW_SIM_UIDS[i], LW_SIM_NAMES[i], 9001 + (i % 4),
                950000L + i, LW_SIM_ALLI_SHORTS[i], LW_SIM_ALLI_NAMES[i], LW_SIM_FLAGS[i],
                LW_SIM_POWERS[i], i + 1, 2400L - i * 150L, betNum);
    }

    public List<ViewLordWarMatchupInfo> buildLordWarMatchups(UserInfo user, LordWarState s,
                                                             AllianceIdentity myAlli, boolean completed) {
        int pairCount;
        if (s.status >= 6) pairCount = 1;      // Final
        else if (s.status == 5) pairCount = 2; // Top4
        else if (s.status == 4) pairCount = 4; // Top8
        else pairCount = 4;                    // Top64/32/16 (even count required by listView /2)

        List<ViewLordWarMatchupInfo> list = new ArrayList<ViewLordWarMatchupInfo>();
        ViewWave52User selfU = buildWave52User(user.getId(), user.getName(), myAlli.serverId,
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                6800000, 1, s.rankScore, (s.betUserId == user.getId()) ? (160 + s.betMojo) : 160);
        for (int p = 0; p < pairCount; p++) {
            ViewLordWarMatchupInfo mi = new ViewLordWarMatchupInfo();
            mi.id = Long.valueOf(1001L + p);
            mi.groupType = Integer.valueOf(s.groupType);
            mi.battleReportId = Long.valueOf(completed ? (770001L + p) : 0L);
            ViewWave52User u1;
            ViewWave52User u2;
            if (p == 0) {
                u1 = selfU;
                int bet2 = (s.betUserId == LW_SIM_UIDS[0]) ? (140 + s.betMojo) : 140;
                u2 = buildSimLordWarUser(0, bet2);
            } else {
                int idx1 = (p * 2 - 1) % LW_SIM_UIDS.length;
                int idx2 = (p * 2) % LW_SIM_UIDS.length;
                int b1 = (s.betUserId == LW_SIM_UIDS[idx1]) ? (130 + s.betMojo) : 130;
                int b2 = (s.betUserId == LW_SIM_UIDS[idx2]) ? (110 + s.betMojo) : 110;
                u1 = buildSimLordWarUser(idx1, b1);
                u2 = buildSimLordWarUser(idx2, b2);
            }
            mi.users.add(u1);
            mi.users.add(u2);
            mi.winUserId = Long.valueOf(completed ? u1.id.longValue() : 0L);
            list.add(mi);
        }
        return list;
    }

    public List<ViewLordWarAllianceInfo> buildLordWarQualifierAlliances(UserInfo user, LordWarState s, AllianceIdentity myAlli) {
        List<ViewLordWarAllianceInfo> list = new ArrayList<ViewLordWarAllianceInfo>();
        ViewLordWarAllianceInfo own = new ViewLordWarAllianceInfo();
        own.alliance = buildWave52Alliance(myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                myAlli.serverId, myAlli.power, myAlli.memberCount, 1, s.rankScore, 0, 0, 0);
        own.users.add(buildWave52User(user.getId(), user.getName(), myAlli.serverId,
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.rankScore, 0));
        own.users.add(buildSimLordWarUser(1, 0));
        list.add(own);

        for (int i = 0; i < 3; i++) {
            ViewLordWarAllianceInfo ai = new ViewLordWarAllianceInfo();
            ai.alliance = buildWave52Alliance(950000L + i, LW_SIM_ALLI_SHORTS[i], LW_SIM_ALLI_NAMES[i],
                    LW_SIM_FLAGS[i], 9001 + i, 50000000L - i * 4000000L, 30, i + 2, 2000L - i * 200L, 0, 0, 0);
            ai.users.add(buildSimLordWarUser(i * 2, 0));
            ai.users.add(buildSimLordWarUser(i * 2 + 1, 0));
            list.add(ai);
        }
        return list;
    }

    public List<ViewLordWarLayerData> toLordWarLayerViews(LordWarState s) {
        List<ViewLordWarLayerData> list = new ArrayList<ViewLordWarLayerData>();
        if (s.pveLayers == null || s.pveLayers.isEmpty()) {
            s.pveLayers = createDefaultLordWarLayers();
        }
        for (int i = 0; i < s.pveLayers.size(); i++) {
            JSONObject o = s.pveLayers.getJSONObject(i);
            if (o == null) continue;
            ViewLordWarLayerData v = new ViewLordWarLayerData();
            v.order = Integer.valueOf(o.getIntValue("order"));
            v.layer = Integer.valueOf(o.getIntValue("layer"));
            v.type = Integer.valueOf(o.getIntValue("ty"));
            v.finish = Integer.valueOf(o.getIntValue("f"));
            v.winMonsterGid = Integer.valueOf(o.getIntValue("w_m_g"));
            v.selectedBuff = Integer.valueOf(o.getIntValue("s_bu"));
            v.cheat = Integer.valueOf(o.getIntValue("cheat"));
            v.refNeedGid = Integer.valueOf(ITEM_SF_KING_STAR);
            v.refNeedNum = Integer.valueOf(LW_BUFF_REFRESH_COST);
            v.buffAnnounce2 = Integer.valueOf(500);
            v.buffAnnounce3 = Integer.valueOf(350);
            v.buffAnnounce4 = Integer.valueOf(150);
            JSONArray mg = o.getJSONArray("m_g");
            if (mg != null) {
                for (int j = 0; j < mg.size(); j++) v.monsterGids.add(Integer.valueOf(mg.getIntValue(j)));
            }
            JSONArray bl = o.getJSONArray("b_l");
            if (bl != null && !bl.isEmpty()) {
                for (int j = 0; j < bl.size(); j++) v.buffList.add(Integer.valueOf(bl.getIntValue(j)));
            } else {
                v.buffList.addAll(Arrays.asList(Integer.valueOf(1), Integer.valueOf(5), Integer.valueOf(9)));
            }
            JSONArray sbl = o.getJSONArray("s_b_l");
            if (sbl != null) {
                for (int j = 0; j < sbl.size(); j++) v.selectedBuffList.add(Integer.valueOf(sbl.getIntValue(j)));
            }
            // Non-empty guideText required by dd_fp_sf_trials.txt math.random(#texts)!
            if (v.type.intValue() == 1) {
                v.guideText = Arrays.asList("legend_duel34");
            } else if (v.type.intValue() == 2) {
                v.guideText = Arrays.asList("legend_duel36", "legend_duel35");
            } else {
                v.guideText = Arrays.asList("legend_duel32", "legend_duel33");
            }
            list.add(v);
        }
        return list;
    }

    public List<ViewMailLordWarPve> toLordWarPveHistoryViews(UserInfo user, LordWarState s, AllianceIdentity myAlli) {
        List<ViewMailLordWarPve> out = new ArrayList<ViewMailLordWarPve>();
        ViewWave52User selfU = buildWave52User(user.getId(), user.getName(), myAlli.serverId,
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.rankScore, 0);
        if (s.pveHistory != null) {
            for (int i = 0; i < s.pveHistory.size(); i++) {
                JSONObject h = s.pveHistory.getJSONObject(i);
                if (h == null) continue;
                int layer = Math.max(1, h.getIntValue("layer"));
                int mgid = h.getIntValue("monsterGid") > 0 ? h.getIntValue("monsterGid") : 1001;
                long bid = h.getLongValue("battleId") > 0L ? h.getLongValue("battleId") : (780000L + i);
                long bt = h.getLongValue("battleTime") > 0L ? h.getLongValue("battleTime") : nowSec();
                ViewWave52User mobU = buildWave52User(9900000L + mgid, "试炼守卫 Lv." + layer, 1,
                        0L, "", "", "1,1,1", 4000000 + layer * 350000, 1, 0L, 0);
                out.add(buildPveMailView(selfU, mobU, s.allSoldiers, layer, mgid, bid, bt, s.pveBuffs));
            }
        }
        return out;
    }

    private ViewMailLordWarPve buildPveMailView(ViewWave52User selfU, ViewWave52User mobU,
                                                Map<Integer, Integer> army, int layer, int monsterGid,
                                                long battleId, long battleTime, List<Integer> pveBuffs) {
        ViewMailLordWarPve m = new ViewMailLordWarPve();
        m.lordWarId = Long.valueOf(DEFAULT_LORD_WAR_ACT_ID);
        m.atkVictory = Boolean.TRUE;
        m.battleTime = Long.valueOf(battleTime);
        m.layer = Integer.valueOf(layer);
        m.monsterGid = Integer.valueOf(monsterGid);
        m.playBackId = Long.valueOf(battleId);
        List<Integer> effs = new ArrayList<Integer>();
        if (pveBuffs != null) {
            for (Integer id : pveBuffs) {
                int idx = Math.max(0, (id.intValue() - 1) % LW_BUFF_EFFECT_GIDS.length);
                effs.add(Integer.valueOf(LW_BUFF_EFFECT_GIDS[idx]));
                effs.add(Integer.valueOf(80));
            }
        }
        m.attackers.add(buildMailBattleUser(selfU, army, true, effs, null));
        m.defenders.add(buildMailBattleUser(mobU, defaultMirrorArmy(), false, null, null));
        return m;
    }

    public List<Integer> buildLordWarPveFlatBuffs(LordWarState s) {
        List<Integer> out = new ArrayList<Integer>();
        if (s.pveBuffs != null) {
            for (Integer id : s.pveBuffs) {
                int idx = Math.max(0, (id.intValue() - 1) % LW_BUFF_EFFECT_GIDS.length);
                out.add(Integer.valueOf(LW_BUFF_EFFECT_GIDS[idx]));
                out.add(Integer.valueOf(80));
            }
        }
        return out;
    }

    public boolean hasLordWarBpRedDot(LordWarState s) {
        if (s.bpGachaLeft > 0 && s.bpExp >= LW_BP_LEVEL_COUNT * LW_BP_EXP_STEP) return true;
        for (int lv = 1; lv <= LW_BP_LEVEL_COUNT; lv++) {
            boolean claimed = (s.bpClaimedMask & (1L << (lv - 1))) != 0L;
            if (!claimed && s.bpExp >= lv * LW_BP_EXP_STEP) return true;
        }
        for (int tid = 1; tid <= LW_BP_TASK_TARGETS.length; tid++) {
            boolean claimed = (s.bpTaskClaimedMask & (1 << (tid - 1))) != 0;
            int cur = s.bpTaskProgress.containsKey(tid) ? s.bpTaskProgress.get(tid).intValue() : 0;
            if (!claimed && cur >= LW_BP_TASK_TARGETS[tid - 1]) return true;
        }
        return false;
    }

    public boolean hasLordWarLevelRedDot(LordWarState s) {
        int cleared = Math.max(countClearedCombatLayers(s), s.userStatus > 0 ? LW_MAX_LAYER : (s.curPveLayer - 1));
        for (int lv = 1; lv <= LW_MAX_LAYER; lv++) {
            boolean claimed = (s.levelClaimedMask & (1 << (lv - 1))) != 0;
            if (!claimed && cleared >= lv) return true;
        }
        return false;
    }

    public List<ViewWave52BpTier> buildLordWarBpTiers(LordWarState s) {
        List<ViewWave52BpTier> list = new ArrayList<ViewWave52BpTier>();
        for (int lv = 1; lv <= LW_BP_LEVEL_COUNT; lv++) {
            ViewWave52BpTier t = new ViewWave52BpTier();
            int req = lv * LW_BP_EXP_STEP;
            boolean claimed = (s.bpClaimedMask & (1L << (lv - 1))) != 0L;
            t.exp = Integer.valueOf(req);
            t.freeRewards = buildLordWarBpFreeRewards(lv);
            t.advRewards = buildLordWarBpAdvRewards(lv);
            t.status = Integer.valueOf(claimed ? 2 : (s.bpExp >= req ? 1 : 0));
            t.gachaReward = Integer.valueOf(0);
            list.add(t);
        }
        // Final gacha level tier (g_r = 1)
        ViewWave52BpTier g = new ViewWave52BpTier();
        g.exp = Integer.valueOf((LW_BP_LEVEL_COUNT + 1) * LW_BP_EXP_STEP);
        g.freeRewards = buildLordWarBpFreeRewards(LW_BP_LEVEL_COUNT);
        g.advRewards = buildLordWarBpAdvRewards(LW_BP_LEVEL_COUNT);
        g.status = Integer.valueOf(s.bpGachaLeft > 0 ? 1 : 0);
        g.gachaReward = Integer.valueOf(1);
        list.add(g);
        return list;
    }

    public List<ViewWave52BpTask> buildLordWarBpTasks(LordWarState s) {
        List<ViewWave52BpTask> list = new ArrayList<ViewWave52BpTask>();
        for (int i = 1; i <= LW_BP_TASK_TARGETS.length; i++) {
            ViewWave52BpTask t = new ViewWave52BpTask();
            int cur = s.bpTaskProgress.containsKey(i) ? s.bpTaskProgress.get(i).intValue() : 0;
            int target = LW_BP_TASK_TARGETS[i - 1];
            boolean claimed = (s.bpTaskClaimedMask & (1 << (i - 1))) != 0;
            t.taskId = Integer.valueOf(i);
            t.taskType = Integer.valueOf(1000 + i);
            t.targetCount = Integer.valueOf(target);
            t.targetLevel = Integer.valueOf(0);
            t.desc = LW_BP_TASK_DESCS[i - 1];
            t.curCount = Integer.valueOf(Math.min(cur, target));
            t.jumpId = Integer.valueOf(1);
            t.status = Integer.valueOf(claimed ? 2 : (cur >= target ? 1 : 0));
            t.score = Integer.valueOf(LW_BP_TASK_SCORES[i - 1]);
            t.rewards = buildLordWarBpTaskRewards(i);
            list.add(t);
        }
        return list;
    }

    public List<ViewLordWarLevelTier> buildLordWarLevelTiers(LordWarState s) {
        List<ViewLordWarLevelTier> list = new ArrayList<ViewLordWarLevelTier>();
        int cleared = Math.max(countClearedCombatLayers(s), s.userStatus > 0 ? LW_MAX_LAYER : (s.curPveLayer - 1));
        for (int lv = 1; lv <= LW_MAX_LAYER; lv++) {
            ViewLordWarLevelTier t = new ViewLordWarLevelTier();
            boolean claimed = (s.levelClaimedMask & (1 << (lv - 1))) != 0;
            t.target = Integer.valueOf(lv);
            t.status = Integer.valueOf(claimed ? 2 : ((cleared >= lv || lv == 1) ? 1 : 0));
            t.rewards = buildLordWarLevelRewards(lv);
            list.add(t);
        }
        return list;
    }

    public List<Reward> buildLordWarBpFreeRewards(int lv) {
        return Arrays.asList(new Reward(ITEM_SF_KING_STAR, 0, 20 + lv * 5));
    }

    public List<Reward> buildLordWarBpAdvRewards(int lv) {
        return Arrays.asList(
                new Reward(ITEM_SF_MICRO_HEALING, 0, 1),
                new Reward(ITEM_SPEEDUP_5M, 1, 2 + (lv % 3)),
                new Reward(ITEM_TITAN_ALLOY, 0, 2 + lv));
    }

    public List<Reward> buildLordWarBpTaskRewards(int taskId) {
        return Arrays.asList(
                new Reward(ITEM_SF_KING_STAR, 0, 25 + taskId * 5),
                new Reward(ITEM_RESOURCE_BOX, 1, 2));
    }

    public List<Reward> buildLordWarBpGachaPool() {
        return Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, 1, 2),
                new Reward(ITEM_RECRUIT_HIGH, 0, 3),
                new Reward(ITEM_TITAN_ALLOY, 0, 5),
                new Reward(ITEM_SF_TRIAL_KEY, 0, 1),
                new Reward(ITEM_COLLECTION_HIGH, 0, 1));
    }

    public List<Reward> buildLordWarBpSpecialShow() {
        return Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, 2, 1),
                new Reward(ITEM_SF_TRIAL_KEY, 0, 2),
                new Reward(ITEM_COLLECTION_HIGH, 0, 1));
    }

    public List<Reward> buildLordWarLevelRewards(int lv) {
        return Arrays.asList(
                new Reward(ITEM_SF_KING_STAR, 0, 15 * lv),
                new Reward(ITEM_RESOURCE_BOX, 1, lv + 1),
                new Reward(ITEM_SF_MICRO_HEALING, 0, 1));
    }

    public void populateLordWarRankResponse(UserInfo user, LordWarState s, AllianceIdentity myAlli,
                                            RPCBatch6Wave52.LordWarRankResponse resp) {
        ViewWave52User selfU = buildWave52User(user.getId(), user.getName(), myAlli.serverId,
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, s.rankScore, 0);

        // Final Top Ranks (f_t_r)
        List<ViewWave52User> topList = new ArrayList<ViewWave52User>();
        topList.add(selfU);
        for (int i = 0; i < LW_SIM_UIDS.length; i++) {
            topList.add(buildSimLordWarUser(i, 0));
        }
        Collections.sort(topList, new Comparator<ViewWave52User>() {
            @Override
            public int compare(ViewWave52User a, ViewWave52User b) {
                long sa = a.commnRankScore != null ? a.commnRankScore.longValue() : 0L;
                long sb = b.commnRankScore != null ? b.commnRankScore.longValue() : 0L;
                return Long.compare(sb, sa);
            }
        });
        int rk = 1;
        for (ViewWave52User u : topList) {
            u.commonRankIndex = Integer.valueOf(rk++);
        }
        resp.finalTopRanks = topList;

        // Crown group ranks (t_r) — MUST include w_c = 0 so sf_personrank.txt groupItems[1] is non-nil!
        for (int wc = 2; wc >= 0; wc--) {
            ViewLordWarGroupRank g = new ViewLordWarGroupRank();
            g.winCount = Integer.valueOf(wc);
            if (wc == 2) {
                g.rankList.add(selfU);
                g.rankList.add(buildSimLordWarUser(0, 0));
                g.rankList.add(buildSimLordWarUser(1, 0));
                g.selfRank = selfU;
            } else if (wc == 1) {
                g.rankList.add(buildSimLordWarUser(2, 0));
                g.rankList.add(buildSimLordWarUser(3, 0));
                g.rankList.add(buildSimLordWarUser(4, 0));
            } else {
                g.rankList.add(buildSimLordWarUser(5, 0));
                g.rankList.add(buildSimLordWarUser(6, 0));
                g.rankList.add(buildSimLordWarUser(7, 0));
            }
            g.totalCount = Integer.valueOf(g.rankList.size());
            resp.crownGroupRanks.add(g);
        }

        // Gold group ranks (g_r) — MUST include w_c = 0 so goldGroupItems[1] is non-nil!
        for (int wc = 1; wc >= 0; wc--) {
            ViewLordWarGroupRank g = new ViewLordWarGroupRank();
            g.winCount = Integer.valueOf(wc);
            if (wc == 1) {
                g.rankList.add(buildSimLordWarUser(3, 0));
                g.rankList.add(buildSimLordWarUser(4, 0));
            } else {
                g.rankList.add(buildSimLordWarUser(6, 0));
                g.rankList.add(buildSimLordWarUser(7, 0));
            }
            g.totalCount = Integer.valueOf(g.rankList.size());
            resp.goldRanks.add(g);
        }

        // Gold rank rewards (g_r_c)
        for (int wc = 5; wc >= 1; wc--) {
            ViewLordWarGoldRankReward gr = new ViewLordWarGoldRankReward();
            gr.winCount = Integer.valueOf(wc);
            gr.rewards = Arrays.asList(
                    new Reward(ITEM_RESOURCE_BOX, 1, wc * 2),
                    new Reward(ITEM_SPEEDUP_5M, 1, wc * 3),
                    new Reward(ITEM_RECRUIT_HIGH, 0, wc));
            resp.goldRewardConfs.add(gr);
        }

        // Crown rank rewards (t_r_c)
        int[][] ranges = new int[][] { { 1, 1 }, { 2, 3 }, { 4, 8 }, { 9, 16 }, { 17, 64 } };
        for (int i = 0; i < ranges.length; i++) {
            ViewLordWarCrownRankReward cr = new ViewLordWarCrownRankReward();
            cr.startRank = Integer.valueOf(ranges[i][0]);
            cr.endRank = Integer.valueOf(ranges[i][1]);
            cr.hasNew = Boolean.FALSE;
            cr.buffNew = Boolean.FALSE;
            int mult = Math.max(1, 5 - i);
            cr.rewards = Arrays.asList(
                    new Reward(ITEM_GOLD_MAGIC_BOX, 1, mult),
                    new Reward(ITEM_RECRUIT_HIGH, 0, mult * 2),
                    new Reward(ITEM_TITAN_ALLOY, 0, mult * 4));
            cr.buffRewards = Arrays.asList(new Reward(ITEM_SF_KING_STAR, 0, mult * 50));
            resp.crownRewardConfs.add(cr);
        }

        // Alliance ranks (a_r & s_a) — comma-separated flags!
        ViewWave52Alliance ownAlli = buildWave52Alliance(myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                myAlli.serverId, myAlli.power, myAlli.memberCount, 1, s.rankScore + 5000L, 0, 0, 0);
        resp.allianceRanks.add(ownAlli);
        for (int i = 0; i < 5; i++) {
            resp.allianceRanks.add(buildWave52Alliance(
                    950000L + i, LW_SIM_ALLI_SHORTS[i], LW_SIM_ALLI_NAMES[i], LW_SIM_FLAGS[i],
                    9001 + i, 50000000L - i * 3500000L, 30 - i, i + 2, 6500L - i * 600L, 0, 0, 0));
        }
        resp.selfAlliance = ownAlli;
    }

    public Map<String, Object> packLordWar(LordWarResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) return m;
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("attackWin", r.attackWin);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        if (r.state != null) {
            LordWarState s = r.state;
            m.put("status", s.status);
            m.put("clientStatus", s.status + 1);
            m.put("signedUp", s.signedUp);
            m.put("userStatus", s.userStatus);
            m.put("groupType", s.groupType);
            m.put("winCount", s.winCount);
            m.put("rankScore", s.rankScore);
            m.put("curPveLayer", s.curPveLayer);
            m.put("maxLayer", s.maxLayer);
            m.put("clearedCombatLayers", countClearedCombatLayers(s));
            m.put("fighterId", s.fighterId);
            m.put("allSoldierNum", sumSoldierCount(s.allSoldiers));
            m.put("curSoldierNum", sumSoldierCount(s.curSoldiers));
            m.put("pveBuffs", new ArrayList<Integer>(s.pveBuffs));
            m.put("pveHistoryCount", s.pveHistory != null ? s.pveHistory.size() : 0);
            m.put("cheatBuyNum", s.cheatBuyNum);
            m.put("betMatchupId", s.betMatchupId);
            m.put("betUserId", s.betUserId);
            m.put("betMojo", s.betMojo);
            m.put("bpExp", s.bpExp);
            m.put("bpUnlocked", s.bpUnlocked);
            m.put("bpClaimedMask", s.bpClaimedMask);
            m.put("bpGachaLeft", s.bpGachaLeft);
            m.put("bpRedDot", hasLordWarBpRedDot(s));
            m.put("levelClaimedMask", s.levelClaimedMask);
            m.put("levelRedDot", hasLordWarLevelRedDot(s));
            m.put("techTipAck", s.techTipAck);
        }
        return m;
    }

    // =========================================================================
    // MODULE B: 3095 AllianceChampion / LeagueWar (23 RPCs: 971500-971525)
    // =========================================================================

    public static class LeagueWarState {
        public long userId;
        public long actId;
        public long allianceId;
        public int status = AC_DEFAULT_STATUS; // 0..7 (AllianceChampionStage)
        public boolean eligibility = true;
        public int groupRank = 1;
        public int groupWinCount = 3;
        public int starNum = 4;
        public int alliBuffPoint = 45;
        public int personalRechargeScore = 600;
        public int rechargeClaimedMask = 0;
        public int soldierBuffLevel = 0; // 0..20 (level 1 is free unlock!)
        public Map<Integer, Integer> soldierBuffs = new LinkedHashMap<Integer, Integer>();
        public long fighterId = 0L;
        public int fighterAdvLevel = 0;
        public int fighterAdvNum = 0;
        public Map<Integer, Integer> soldiers = new LinkedHashMap<Integer, Integer>();
        public JSONArray lineup = new JSONArray();
        public Map<Integer, Integer> itemBag = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> itemUsedCounts = new LinkedHashMap<Integer, Integer>();
        public int coins = 500;
        public long betMatchupId = 0L;
        public long betAlliId = 0L;
        public int betMojo = 0; // 0=not bet, >0=bet amount
        public int bpExp = 250;
        public boolean bpUnlocked = true;
        public long bpClaimedMask = 0L;
        public Map<Integer, Integer> bpTaskProgress = new LinkedHashMap<Integer, Integer>();
        public int bpTaskClaimedMask = 0;
        public int bpGachaLeft = 2;
        public long lastCallAllyTime = 0L;
    }

    public static class LeagueWarResult {
        public boolean ok = true;
        public String message = "ok";
        public long actId;
        public LeagueWarState state;
        public AllianceIdentity myAlliance;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public ViewLeagueWarUserArmy singleArmyInfo;
        public List<ViewLeagueWarUserArmy> armyInfos = new ArrayList<ViewLeagueWarUserArmy>();
        public List<ViewLeagueWarMatchUpInfo> yesterdayMatches = new ArrayList<ViewLeagueWarMatchUpInfo>();
        public ViewWave52MailPvp battleMail;
        public BattleData battleReport;
        public long replayMatchupId;
        public long replayAlliId;
        public long detailTargetUid;
        public int bpOpType;
    }

    private long resolveLeagueWarActId(long actId) {
        return actId > 0L ? actId : DEFAULT_LEAGUE_WAR_ACT_ID;
    }

    private JSONArray createDefaultLeagueWarLineup(UserInfo user, AllianceIdentity myAlli) {
        JSONArray arr = new JSONArray();
        // Self at lane 1, index 1
        JSONObject selfObj = new JSONObject();
        selfObj.put("uid", user.getId());
        selfObj.put("name", user.getName() != null ? user.getName() : ("Commander#" + user.getId()));
        selfObj.put("lane", 1);
        selfObj.put("idx", 1);
        selfObj.put("power", 6800000L);
        selfObj.put("i_g", 0);
        selfObj.put("item_uid", 0L);
        arr.add(selfObj);

        // 8 simulated teammates distributed across lanes 1, 2, 3
        String[] mateNames = new String[] {
                "Ally_Valkyrie", "Ally_Paladin", "Ally_Sniper", "Ally_Goliath",
                "Ally_Phantom", "Ally_Striker", "Ally_Tempest", "Ally_Sentinel"
        };
        int[] mateLanes = new int[] { 2, 3, 1, 2, 3, 1, 2, 3 };
        int[] mateIdxs = new int[] { 1, 1, 2, 2, 2, 3, 3, 3 };
        for (int i = 0; i < mateNames.length; i++) {
            JSONObject m = new JSONObject();
            m.put("uid", 9610001L + i);
            m.put("name", mateNames[i]);
            m.put("lane", mateLanes[i]);
            m.put("idx", mateIdxs[i]);
            m.put("power", 5600000L - i * 250000L);
            m.put("i_g", (i == 0) ? AC_ITEM_VALOR : 0);
            m.put("item_uid", (i == 0) ? user.getId() : 0L);
            arr.add(m);
        }
        // 2 idle reserve teammates (lane = 0, idx = 0)
        for (int i = 0; i < 2; i++) {
            JSONObject m = new JSONObject();
            m.put("uid", 9610021L + i);
            m.put("name", "Reserve_" + (i + 1));
            m.put("lane", 0);
            m.put("idx", 0);
            m.put("power", 3900000L - i * 200000L);
            m.put("i_g", 0);
            m.put("item_uid", 0L);
            arr.add(m);
        }
        return arr;
    }

    private LeagueWarState loadOrCreateLeagueWarState(UserInfo user, long actId) {
        long aid = resolveLeagueWarActId(actId);
        List<Map<String, Object>> rows = queryRows(
                "SELECT * FROM doomsday_game1.user_alliance_champion WHERE user_id=? AND act_id=? LIMIT 1",
                user.getId(), aid);
        if (rows != null && !rows.isEmpty()) {
            return mapLeagueWarRow(rows.get(0), user);
        }
        AllianceIdentity myAlli = resolveUserAlliance(user);
        LeagueWarState s = new LeagueWarState();
        s.userId = user.getId();
        s.actId = aid;
        s.allianceId = myAlli.allianceId;
        s.status = AC_DEFAULT_STATUS;
        s.eligibility = true;
        s.groupRank = 1;
        s.groupWinCount = 3;
        s.starNum = 4;
        s.alliBuffPoint = 45;
        s.personalRechargeScore = 600;
        s.rechargeClaimedMask = 0;
        s.soldierBuffLevel = 0;
        for (int effGid : AC_TRAIN_EFFECT_GIDS) {
            s.soldierBuffs.put(effGid, 0);
        }
        s.soldiers = defaultMirrorArmy();
        s.lineup = createDefaultLeagueWarLineup(user, myAlli);
        for (int ig : AC_ALL_ITEM_GIDS) {
            s.itemBag.put(ig, 3);
            s.itemUsedCounts.put(ig, ig == AC_ITEM_VALOR ? 1 : 0);
        }
        s.coins = 500;
        s.betMatchupId = 0L;
        s.betAlliId = 0L;
        s.betMojo = 0;
        s.bpExp = 250;
        s.bpUnlocked = true;
        s.bpGachaLeft = 2;
        s.bpTaskProgress.put(1, 1); // Task 1 claimable immediately
        s.bpTaskProgress.put(2, 0);
        s.bpTaskProgress.put(3, 0);
        s.bpTaskProgress.put(4, 0);
        s.bpTaskProgress.put(5, 0);
        saveLeagueWarState(s);
        return s;
    }

    private LeagueWarState mapLeagueWarRow(Map<String, Object> r, UserInfo user) {
        AllianceIdentity myAlli = resolveUserAlliance(user);
        LeagueWarState s = new LeagueWarState();
        s.userId = asLong(r.get("user_id"));
        s.actId = asLong(r.get("act_id"));
        s.allianceId = asLong(r.get("alliance_id"));
        if (s.allianceId <= 0L) s.allianceId = myAlli.allianceId;
        s.status = asInt(r.get("status"));
        s.eligibility = asBool(r.get("eligibility"));
        s.groupRank = Math.max(1, asInt(r.get("group_rank")));
        s.groupWinCount = asInt(r.get("group_win_count"));
        s.starNum = Math.max(1, asInt(r.get("star_num")));
        s.alliBuffPoint = asInt(r.get("alli_buff_point"));
        s.personalRechargeScore = asInt(r.get("personal_recharge_score"));
        s.rechargeClaimedMask = asInt(r.get("recharge_claimed_mask"));
        s.soldierBuffLevel = asInt(r.get("soldier_buff_level"));
        s.soldierBuffs = parseIntIntMapJson(asStr(r.get("soldier_buffs_json"), "{}"));
        for (int effGid : AC_TRAIN_EFFECT_GIDS) {
            if (!s.soldierBuffs.containsKey(effGid)) s.soldierBuffs.put(effGid, 0);
        }
        s.fighterId = asLong(r.get("fighter_id"));
        s.fighterAdvLevel = asInt(r.get("fighter_adv_level"));
        s.fighterAdvNum = asInt(r.get("fighter_adv_num"));
        s.soldiers = parseIntIntMapJson(asStr(r.get("soldiers_json"), "{}"));
        if (s.soldiers.isEmpty()) s.soldiers = defaultMirrorArmy();
        try {
            JSONArray la = JSON.parseArray(asStr(r.get("lineup_json"), "[]"));
            s.lineup = (la != null && !la.isEmpty()) ? la : createDefaultLeagueWarLineup(user, myAlli);
        } catch (Exception ignored) {
            s.lineup = createDefaultLeagueWarLineup(user, myAlli);
        }
        s.itemBag = parseIntIntMapJson(asStr(r.get("item_bag_json"), "{}"));
        s.itemUsedCounts = parseIntIntMapJson(asStr(r.get("item_used_count_json"), "{}"));
        s.coins = asInt(r.get("coins"));
        s.betMatchupId = asLong(r.get("bet_matchup_id"));
        s.betAlliId = asLong(r.get("bet_alli_id"));
        s.betMojo = asInt(r.get("bet_mojo"));
        s.bpExp = asInt(r.get("bp_exp"));
        s.bpUnlocked = asBool(r.get("bp_unlocked"));
        s.bpClaimedMask = asLong(r.get("bp_claimed_mask"));
        s.bpTaskProgress = parseIntIntMapJson(asStr(r.get("bp_task_progress_json"), "{}"));
        s.bpTaskClaimedMask = asInt(r.get("bp_task_claimed_mask"));
        s.bpGachaLeft = asInt(r.get("bp_gacha_left"));
        s.lastCallAllyTime = asLong(r.get("last_call_ally_time"));
        return s;
    }

    private void saveLeagueWarState(LeagueWarState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_alliance_champion ("
                        + "user_id, act_id, alliance_id, status, eligibility, group_rank, group_win_count, star_num, "
                        + "alli_buff_point, personal_recharge_score, recharge_claimed_mask, "
                        + "soldier_buff_level, soldier_buffs_json, fighter_id, fighter_adv_level, fighter_adv_num, "
                        + "soldiers_json, lineup_json, item_bag_json, item_used_count_json, coins, "
                        + "bet_matchup_id, bet_alli_id, bet_mojo, bp_exp, bp_unlocked, bp_claimed_mask, "
                        + "bp_task_progress_json, bp_task_claimed_mask, bp_gacha_left, last_call_ally_time"
                        + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "alliance_id=VALUES(alliance_id), status=VALUES(status), eligibility=VALUES(eligibility), "
                        + "group_rank=VALUES(group_rank), group_win_count=VALUES(group_win_count), star_num=VALUES(star_num), "
                        + "alli_buff_point=VALUES(alli_buff_point), personal_recharge_score=VALUES(personal_recharge_score), "
                        + "recharge_claimed_mask=VALUES(recharge_claimed_mask), "
                        + "soldier_buff_level=VALUES(soldier_buff_level), soldier_buffs_json=VALUES(soldier_buffs_json), "
                        + "fighter_id=VALUES(fighter_id), fighter_adv_level=VALUES(fighter_adv_level), "
                        + "fighter_adv_num=VALUES(fighter_adv_num), soldiers_json=VALUES(soldiers_json), "
                        + "lineup_json=VALUES(lineup_json), item_bag_json=VALUES(item_bag_json), "
                        + "item_used_count_json=VALUES(item_used_count_json), coins=VALUES(coins), "
                        + "bet_matchup_id=VALUES(bet_matchup_id), bet_alli_id=VALUES(bet_alli_id), bet_mojo=VALUES(bet_mojo), "
                        + "bp_exp=VALUES(bp_exp), bp_unlocked=VALUES(bp_unlocked), bp_claimed_mask=VALUES(bp_claimed_mask), "
                        + "bp_task_progress_json=VALUES(bp_task_progress_json), bp_task_claimed_mask=VALUES(bp_task_claimed_mask), "
                        + "bp_gacha_left=VALUES(bp_gacha_left), last_call_ally_time=VALUES(last_call_ally_time)",
                s.userId, s.actId, s.allianceId, s.status, s.eligibility ? 1 : 0, s.groupRank, s.groupWinCount, s.starNum,
                s.alliBuffPoint, s.personalRechargeScore, s.rechargeClaimedMask,
                s.soldierBuffLevel, toKeyMapJson(s.soldierBuffs), s.fighterId, s.fighterAdvLevel, s.fighterAdvNum,
                toKeyMapJson(s.soldiers), s.lineup.toJSONString(), toKeyMapJson(s.itemBag), toKeyMapJson(s.itemUsedCounts), s.coins,
                s.betMatchupId, s.betAlliId, s.betMojo, s.bpExp, s.bpUnlocked ? 1 : 0, s.bpClaimedMask,
                toKeyMapJson(s.bpTaskProgress), s.bpTaskClaimedMask, s.bpGachaLeft, s.lastCallAllyTime);
    }

    private void bumpLeagueWarTask(LeagueWarState s, int taskId, int delta) {
        int cur = s.bpTaskProgress.containsKey(taskId) ? s.bpTaskProgress.get(taskId).intValue() : 0;
        s.bpTaskProgress.put(taskId, cur + Math.max(1, delta));
    }

    public LeagueWarResult queryLeagueWarPanel(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            if (s.allianceId != myAlli.allianceId) {
                s.allianceId = myAlli.allianceId;
                saveLeagueWarState(s);
            }
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            return res;
        }
    }

    public LeagueWarResult queryLeagueWarLineup(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            res.armyInfos = toLeagueWarArmyViews(user, s, myAlli);
            return res;
        }
    }

    /**
     * Construct and push LeagueWarLineupUpdate (971521) to online alliance members
     * when alliance champion lineup changes (adjust/swap/item/troop setting).
     */
    public RPCBatch6Wave52.LeagueWarLineupUpdateResponse buildLeagueWarLineupUpdatePush(
            List<ViewLeagueWarUserArmy> updatedArmies) {
        RPCBatch6Wave52.LeagueWarLineupUpdateResponse push = new RPCBatch6Wave52.LeagueWarLineupUpdateResponse();
        push.success = true;
        if (updatedArmies != null) {
            for (ViewLeagueWarUserArmy army : updatedArmies) {
                if (army != null) {
                    push.update.add(army);
                }
            }
        }
        return push;
    }

    public void pushLeagueWarLineupUpdate(UserInfo actor, List<ViewLeagueWarUserArmy> updatedArmies) {
        if (actor == null || updatedArmies == null || updatedArmies.isEmpty()) {
            return;
        }
        try {
            RPCBatch6Wave52.LeagueWarLineupUpdateResponse push = buildLeagueWarLineupUpdatePush(updatedArmies);
            if (push.update.isEmpty()) {
                return;
            }
            if (!actor.hasAlliance() || actor.getAllianceId() <= 0L) {
                return;
            }
            List<Long> targetUserIds = new ArrayList<Long>();
            List<Map<String, Object>> rows = queryRows(
                    "SELECT user_id FROM doomsday_game1.alliance_member WHERE alliance_id=?",
                    actor.getAllianceId());
            if (rows != null) {
                for (Map<String, Object> row : rows) {
                    Object uidObj = row.get("user_id");
                    if (uidObj instanceof Number) {
                        long memberUid = ((Number) uidObj).longValue();
                        if (memberUid > 0L && memberUid != actor.getId()
                                && com.camelgames.doomsdayserver.world.WorldUserManager.getInstance().isOnline(memberUid)) {
                            targetUserIds.add(Long.valueOf(memberUid));
                        }
                    }
                }
            }
            if (!targetUserIds.isEmpty() && com.camelgames.doomsdayserver.world.WorldMessageManager.instance != null) {
                com.camelgames.doomsdayserver.world.WorldMessageManager.instance.send(targetUserIds, push);
            }
        } catch (Throwable e) {
            com.camelgames.doomsdayserver.service.LoggerService.error("[LeagueWarLineupUpdate] push failed uid={}", actor.getId(), e);
        }
    }

    public LeagueWarResult adjustLeagueWarLineup(UserInfo user, long actId, long tarUserId,
                                                 int srcLane, int srcIdx, int tgtLane, int tgtIdx) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;

            long uid = tarUserId > 0L ? tarUserId : user.getId();
            int safeTgtLane = Math.max(0, Math.min(3, tgtLane));
            int safeTgtIdx = (safeTgtLane == 0) ? 0 : Math.max(1, Math.min(AC_NUM_LIMIT, tgtIdx));

            JSONObject moving = null;
            JSONObject occupant = null;
            for (int i = 0; i < s.lineup.size(); i++) {
                JSONObject o = s.lineup.getJSONObject(i);
                if (o == null) continue;
                if (o.getLongValue("uid") == uid) {
                    moving = o;
                } else if (safeTgtLane > 0 && o.getIntValue("lane") == safeTgtLane && o.getIntValue("idx") == safeTgtIdx) {
                    occupant = o;
                }
            }
            if (moving == null) {
                moving = new JSONObject();
                moving.put("uid", uid);
                moving.put("name", lookupUserName(uid, uid == user.getId() ? user.getName() : null));
                moving.put("power", 5000000L);
                moving.put("i_g", 0);
                moving.put("item_uid", 0L);
                s.lineup.add(moving);
            }
            int oldLane = moving.getIntValue("lane");
            int oldIdx = moving.getIntValue("idx");
            moving.put("lane", safeTgtLane);
            moving.put("idx", safeTgtIdx);
            if (occupant != null) {
                occupant.put("lane", oldLane);
                occupant.put("idx", oldIdx);
            }
            bumpLeagueWarTask(s, 2, 1);
            s.bpExp += 15;
            saveLeagueWarState(s);
            res.armyInfos = toLeagueWarArmyViews(user, s, myAlli);
            res.message = "阵容位置已调整";
            return res;
        }
    }

    public LeagueWarResult swapLeagueWarLanes(UserInfo user, long actId, int lane1, int lane2) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;

            if (lane1 < 1 || lane1 > 3 || lane2 < 1 || lane2 > 3 || lane1 == lane2) {
                res.ok = false;
                res.message = "无效的交换分路参数";
                return res;
            }
            for (int i = 0; i < s.lineup.size(); i++) {
                JSONObject o = s.lineup.getJSONObject(i);
                if (o == null) continue;
                int ln = o.getIntValue("lane");
                if (ln == lane1) o.put("lane", lane2);
                else if (ln == lane2) o.put("lane", lane1);
            }
            bumpLeagueWarTask(s, 2, 1);
            s.bpExp += 20;
            saveLeagueWarState(s);
            res.armyInfos = toLeagueWarArmyViews(user, s, myAlli);
            res.message = "已交换分路 " + lane1 + " 与分路 " + lane2 + " 的部队阵容";
            return res;
        }
    }

    public LeagueWarResult operateLeagueWarItem(UserInfo user, long actId, int opType, int itemGid, long tarUserId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;

            long uid = tarUserId > 0L ? tarUserId : user.getId();
            JSONObject target = null;
            for (int i = 0; i < s.lineup.size(); i++) {
                JSONObject o = s.lineup.getJSONObject(i);
                if (o != null && o.getLongValue("uid") == uid) {
                    target = o;
                    break;
                }
            }
            if (target == null) {
                res.ok = false;
                res.message = "未找到目标出战成员";
                return res;
            }
            int ig = itemGid > 0 ? itemGid : AC_ITEM_FROST;

            if (opType == 2) {
                // Retreat item
                int prevGid = target.getIntValue("i_g");
                if (prevGid > 0) {
                    int bag = s.itemBag.containsKey(prevGid) ? s.itemBag.get(prevGid).intValue() : 0;
                    s.itemBag.put(prevGid, bag + 1);
                    int used = s.itemUsedCounts.containsKey(prevGid) ? s.itemUsedCounts.get(prevGid).intValue() : 0;
                    s.itemUsedCounts.put(prevGid, Math.max(0, used - 1));
                }
                target.put("i_g", 0);
                target.put("item_uid", 0L);
                saveLeagueWarState(s);
                res.singleArmyInfo = toSingleArmyView(user, target, myAlli);
                res.message = "已撤回战场道具";
                return res;
            }

            // opType == 1: use item on target
            int lane = target.getIntValue("lane");
            int prevGid = target.getIntValue("i_g");
            if (lane > 0 && prevGid == 0) {
                int laneItems = 0;
                for (int i = 0; i < s.lineup.size(); i++) {
                    JSONObject o = s.lineup.getJSONObject(i);
                    if (o != null && o.getIntValue("lane") == lane && o.getIntValue("i_g") > 0) {
                        laneItems++;
                    }
                }
                if (laneItems >= AC_ITEM_LIMIT) {
                    res.ok = false;
                    res.message = "该分路已达到道具上限 (" + AC_ITEM_LIMIT + ")";
                    return res;
                }
            }
            int used = s.itemUsedCounts.containsKey(ig) ? s.itemUsedCounts.get(ig).intValue() : 0;
            if (used >= 3) {
                res.ok = false;
                res.message = "该战场道具本场使用次数已达上限";
                return res;
            }
            int bag = s.itemBag.containsKey(ig) ? s.itemBag.get(ig).intValue() : 0;
            if (bag > 0) {
                s.itemBag.put(ig, bag - 1);
            } else if (s.coins >= 30) {
                s.coins -= 30;
            } else {
                String err = payItemOrMojo(user, 0, 0, 30, "使用联盟战场道具");
                if (err != null) {
                    res.ok = false;
                    res.message = err;
                    return res;
                }
            }
            if (prevGid > 0 && prevGid != ig) {
                int pBag = s.itemBag.containsKey(prevGid) ? s.itemBag.get(prevGid).intValue() : 0;
                s.itemBag.put(prevGid, pBag + 1);
                int pUsed = s.itemUsedCounts.containsKey(prevGid) ? s.itemUsedCounts.get(prevGid).intValue() : 0;
                s.itemUsedCounts.put(prevGid, Math.max(0, pUsed - 1));
            }
            target.put("i_g", ig);
            target.put("item_uid", user.getId());
            s.itemUsedCounts.put(ig, used + 1);
            bumpLeagueWarTask(s, 5, 1);
            s.bpExp += 25;
            saveLeagueWarState(s);
            res.singleArmyInfo = toSingleArmyView(user, target, myAlli);
            res.message = "已为目标部队装配战场道具";
            return res;
        }
    }

    public LeagueWarResult setLeagueWarTroops(UserInfo user, long actId, int syncBuff, List<Integer> soldiers,
                                              long fighterId, int advLvl, int advNum) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;

            Map<Integer, Integer> parsed = flatListToSoldierMap(soldiers);
            if (!parsed.isEmpty()) {
                s.soldiers = parsed;
            } else if (s.soldiers.isEmpty()) {
                s.soldiers = defaultMirrorArmy();
            }
            if (fighterId > 0L) s.fighterId = fighterId;
            if (advLvl > 0) s.fighterAdvLevel = advLvl;
            if (advNum > 0) s.fighterAdvNum = advNum;

            long power = Math.max(3500000L, sumSoldierCount(s.soldiers) * 3200L + s.soldierBuffLevel * 120000L);
            JSONObject selfObj = null;
            for (int i = 0; i < s.lineup.size(); i++) {
                JSONObject o = s.lineup.getJSONObject(i);
                if (o != null && o.getLongValue("uid") == user.getId()) {
                    selfObj = o;
                    break;
                }
            }
            if (selfObj == null) {
                selfObj = new JSONObject();
                selfObj.put("uid", user.getId());
                selfObj.put("name", user.getName() != null ? user.getName() : ("Commander#" + user.getId()));
                selfObj.put("lane", 1);
                selfObj.put("idx", 1);
                selfObj.put("i_g", 0);
                selfObj.put("item_uid", 0L);
                s.lineup.add(0, selfObj);
            }
            selfObj.put("power", power);
            bumpLeagueWarTask(s, 1, 1);
            s.bpExp += 20;
            saveLeagueWarState(s);
            res.singleArmyInfo = toSingleArmyView(user, selfObj, myAlli);
            res.message = syncBuff > 0 ? "已同步最新属性至联盟争霸部队" : "联盟争霸出战部队已保存";
            return res;
        }
    }

    public LeagueWarResult queryLeagueWarTroopDetail(UserInfo user, long actId, long tarUserId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.detailTargetUid = tarUserId > 0L ? tarUserId : user.getId();
            return res;
        }
    }

    public LeagueWarResult betLeagueWar(UserInfo user, long actId, long matchupId, long tarAlliId, int mojo) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (s.betMojo > 0) {
                res.ok = false;
                res.message = "本轮联盟争霸赛已参与竞猜";
                return res;
            }
            int amt = (mojo > 0) ? Math.min(mojo, 10000) : 100;
            String err = payItemOrMojo(user, 0, 0, amt, "联盟争霸赛竞猜");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            s.betMatchupId = matchupId > 0L ? matchupId : 2001L;
            s.betAlliId = tarAlliId > 0L ? tarAlliId : s.allianceId;
            s.betMojo = amt;
            s.bpExp += 50;
            bumpLeagueWarTask(s, 4, 1);
            saveLeagueWarState(s);
            res.message = "联盟争霸赛竞猜成功，已押注 " + amt + " 金币";
            return res;
        }
    }

    public LeagueWarResult queryLeagueWarYesterdayReport(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            res.yesterdayMatches = buildLeagueWarMatchups(s, myAlli, true);
            return res;
        }
    }

    public LeagueWarResult queryLeagueWarBattleReplay(UserInfo user, long actId, long matchupId, long alliId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.replayMatchupId = matchupId > 0L ? matchupId : 2001L;
            res.replayAlliId = alliId;
            return res;
        }
    }

    public LeagueWarResult queryLeagueWarBattleMail(UserInfo user, long actId, long mailId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;

            ViewWave52User atk = buildWave52User(user.getId(), user.getName(), myAlli.serverId,
                    myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, 0L, 0);
            ViewWave52User def = buildWave52User(9620001L, "Citadel_Commander", 9002,
                    AC_SIM_ALLI_IDS[0], AC_SIM_ALLI_SHORTS[0], AC_SIM_ALLI_NAMES[0], AC_SIM_ALLI_FLAGS[0], 6100000, 2, 0L, 0);

            ViewWave52MailPvp mail = new ViewWave52MailPvp();
            mail.playBackId = Long.valueOf(mailId > 0L ? mailId : 880001L);
            mail.atkVictory = Boolean.TRUE;
            mail.leagueWarId = Long.valueOf(s.actId);
            mail.leagueWarType = Integer.valueOf(s.status >= 3 ? 1 : 0);
            mail.location = new ViewMailBattleLocation();
            mail.location.x = Integer.valueOf(500);
            mail.location.y = Integer.valueOf(500);
            mail.totalRes = new ArrayList<Integer>();
            mail.attackers = new ArrayList<ViewMailBattleUser>();
            mail.defenders = new ArrayList<ViewMailBattleUser>();
            mail.attackers.add(buildMailBattleUser(atk, s.soldiers, true, null, toLeagueWarBuffFlatList(s)));
            mail.defenders.add(buildMailBattleUser(def, defaultMirrorArmy(), false, null, null));
            res.battleMail = mail;
            return res;
        }
    }

    public LeagueWarResult queryLeagueWarBattleReport(UserInfo user, long actId, long reportId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            ViewWave52User atk = buildWave52User(user.getId(), user.getName(), myAlli.serverId,
                    myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag, 6800000, 1, 0L, 0);
            ViewWave52User def = buildWave52User(9620001L, "Citadel_Commander", 9002,
                    AC_SIM_ALLI_IDS[0], AC_SIM_ALLI_SHORTS[0], AC_SIM_ALLI_NAMES[0], AC_SIM_ALLI_FLAGS[0], 6100000, 2, 0L, 0);
            res.battleReport = buildSimulatedBattleData(reportId, atk, def, true);
            return res;
        }
    }

    public LeagueWarResult handleLeagueWarBp(UserInfo user, long actId, int opType, int target) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.bpOpType = opType;

            if (opType == 1) {
                List<Reward> claimed = new ArrayList<Reward>();
                for (int lv = 1; lv <= AC_BP_LEVEL_COUNT; lv++) {
                    int reqExp = lv * AC_BP_EXP_STEP;
                    boolean already = (s.bpClaimedMask & (1L << (lv - 1))) != 0L;
                    if (!already && s.bpExp >= reqExp && (target <= 0 || reqExp <= target)) {
                        s.bpClaimedMask |= (1L << (lv - 1));
                        claimed.addAll(buildLeagueWarBpFreeRewards(lv));
                        if (s.bpUnlocked) {
                            claimed.addAll(buildLeagueWarBpAdvRewards(lv));
                        }
                        s.coins += 20;
                    }
                }
                if (claimed.isEmpty()) {
                    res.ok = false;
                    res.message = "暂无可领取的联盟争霸战令奖励";
                    return res;
                }
                safeGiveRewards(user, claimed);
                saveLeagueWarState(s);
                res.grantedRewards = claimed;
                res.message = "已领取联盟争霸战令奖励";
                return res;
            }

            if (opType == 2) {
                if (s.bpGachaLeft <= 0) {
                    res.ok = false;
                    res.message = "满级战令宝箱抽奖次数不足";
                    return res;
                }
                s.bpGachaLeft--;
                List<Reward> pool = buildLeagueWarBpGachaPool();
                Reward hit = pool.get(RNG.nextInt(pool.size()));
                List<Reward> granted = Collections.singletonList(new Reward(hit.getId(), hit.getLevel(), hit.getCount()));
                safeGiveRewards(user, granted);
                saveLeagueWarState(s);
                res.grantedRewards = granted;
                res.message = "开启联盟争霸满级宝箱成功";
                return res;
            }

            if (opType == 3) {
                int tid = target;
                if (tid < 1 || tid > AC_BP_TASK_TARGETS.length) {
                    res.ok = false;
                    res.message = "无效的联盟争霸任务ID";
                    return res;
                }
                boolean already = (s.bpTaskClaimedMask & (1 << (tid - 1))) != 0;
                int cur = s.bpTaskProgress.containsKey(tid) ? s.bpTaskProgress.get(tid).intValue() : 0;
                if (already || cur < AC_BP_TASK_TARGETS[tid - 1]) {
                    res.ok = false;
                    res.message = already ? "该战令任务已领取" : "该战令任务尚未完成";
                    return res;
                }
                s.bpTaskClaimedMask |= (1 << (tid - 1));
                s.bpExp += AC_BP_TASK_SCORES[tid - 1];
                s.coins += 25;
                if (s.bpExp >= AC_BP_LEVEL_COUNT * AC_BP_EXP_STEP) {
                    s.bpGachaLeft++;
                }
                List<Reward> taskRw = buildLeagueWarBpTaskRewards(tid);
                safeGiveRewards(user, taskRw);
                saveLeagueWarState(s);
                res.grantedRewards = taskRw;
                res.message = "战令任务领取成功，经验 +" + AC_BP_TASK_SCORES[tid - 1];
                return res;
            }

            res.message = "联盟争霸战令已加载";
            return res;
        }
    }

    public LeagueWarResult buyLeagueWarItem(UserInfo user, long actId, int gid, int count) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            int targetGid = gid > 0 ? gid : AC_ITEM_FROST;
            int cnt = Math.max(1, Math.min(count > 0 ? count : 1, 10));
            int unitPrice = getLeagueWarItemPrice(targetGid);
            int totalCost = unitPrice * cnt;

            if (isItemRegistered(AC_COIN_GID) && getTotalOwnedItemCount(user.getId(), AC_COIN_GID) >= totalCost) {
                payItemOrMojo(user, AC_COIN_GID, totalCost, 0, "购买联盟争霸道具");
            } else if (s.coins >= totalCost) {
                s.coins -= totalCost;
            } else {
                String err = payItemOrMojo(user, 0, 0, totalCost, "购买联盟争霸道具");
                if (err != null) {
                    res.ok = false;
                    res.message = err;
                    return res;
                }
            }
            int prev = s.itemBag.containsKey(targetGid) ? s.itemBag.get(targetGid).intValue() : 0;
            s.itemBag.put(targetGid, prev + cnt);
            bumpLeagueWarTask(s, 5, 1);
            s.bpExp += 20;
            saveLeagueWarState(s);

            // Grant verified item.xml GID (or targetGid itself if registered) so RewardService & DD_MB_Rewards never fail
            List<Reward> granted = isItemRegistered(targetGid)
                    ? Collections.singletonList(new Reward(targetGid, 0, cnt))
                    : Collections.singletonList(new Reward(ITEM_RESOURCE_BOX, 1, cnt));
            safeGiveRewards(user, granted);
            res.grantedRewards = granted;
            res.message = "已购买联盟战场道具 x" + cnt;
            return res;
        }
    }

    public LeagueWarResult queryLeagueWarRechargePanel(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public LeagueWarResult claimLeagueWarRechargeReward(UserInfo user, long actId, int mojoThreshold) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            int idx = -1;
            for (int i = 0; i < AC_RECHARGE_THRESHOLDS.length; i++) {
                if (AC_RECHARGE_THRESHOLDS[i] == mojoThreshold) {
                    idx = i;
                    break;
                }
            }
            if (idx < 0) {
                // Default to first claimable tier if threshold omitted
                for (int i = 0; i < AC_RECHARGE_THRESHOLDS.length; i++) {
                    if ((s.rechargeClaimedMask & (1 << i)) == 0 && s.personalRechargeScore >= AC_RECHARGE_THRESHOLDS[i]) {
                        idx = i;
                        break;
                    }
                }
            }
            if (idx < 0) {
                res.ok = false;
                res.message = "暂无可领取的累充档位奖励";
                return res;
            }
            if ((s.rechargeClaimedMask & (1 << idx)) != 0) {
                res.ok = false;
                res.message = "该累充档位已领取";
                return res;
            }
            if (s.personalRechargeScore < AC_RECHARGE_THRESHOLDS[idx]) {
                res.ok = false;
                res.message = "累充备战积分不足，无法领取";
                return res;
            }
            s.rechargeClaimedMask |= (1 << idx);
            s.coins += 30 * (idx + 1);
            List<Reward> rw = buildLeagueWarRechargeTierRewards(idx + 1);
            safeGiveRewards(user, rw);
            saveLeagueWarState(s);
            res.grantedRewards = rw;
            res.message = "已领取累充档位 " + AC_RECHARGE_THRESHOLDS[idx] + " 奖励";
            return res;
        }
    }

    public LeagueWarResult updateLeagueWarAlliBuffPoint(UserInfo user, long actId, long warId, long alliId, int deltaPoint) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            int delta = deltaPoint != 0 ? deltaPoint : 15;
            s.alliBuffPoint = Math.max(0, s.alliBuffPoint + delta);
            if (delta > 0) {
                s.personalRechargeScore += delta * 10;
            }
            saveLeagueWarState(s);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.message = "联盟备战积分已更新为 " + s.alliBuffPoint;
            return res;
        }
    }

    public LeagueWarResult queryLeagueWarSoldierBuffPanel(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public LeagueWarResult upgradeLeagueWarSoldierBuff(UserInfo user, long actId, int requestedLevel) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (s.soldierBuffLevel >= AC_SOLDIER_BUFF_MAX_LVL) {
                res.ok = false;
                res.message = "部队特训已达到满级";
                return res;
            }
            int nextLvl = s.soldierBuffLevel + 1;
            int cost = (nextLvl == 1) ? 0 : (10 * (nextLvl - 1));
            if (cost > 0) {
                if (isItemRegistered(AC_COIN_GID) && getTotalOwnedItemCount(user.getId(), AC_COIN_GID) >= cost) {
                    payItemOrMojo(user, AC_COIN_GID, cost, 0, "部队特训升级");
                } else if (s.coins >= cost) {
                    s.coins -= cost;
                } else {
                    String err = payItemOrMojo(user, 0, 0, cost, "部队特训升级");
                    if (err != null) {
                        res.ok = false;
                        res.message = err;
                        return res;
                    }
                }
            }
            int slot = (nextLvl - 1) % AC_TRAIN_EFFECT_GIDS.length;
            int effGid = AC_TRAIN_EFFECT_GIDS[slot];
            int addVal = AC_TRAIN_DELTAS[slot];
            int prev = s.soldierBuffs.containsKey(effGid) ? s.soldierBuffs.get(effGid).intValue() : 0;
            s.soldierBuffs.put(effGid, prev + addVal);
            s.soldierBuffLevel = nextLvl;
            bumpLeagueWarTask(s, 3, 1);
            s.bpExp += 30;
            saveLeagueWarState(s);
            res.message = "部队特训已升级至 Lv." + nextLvl;
            return res;
        }
    }

    public LeagueWarResult callLeagueWarAlly(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            long now = nowSec();
            if (s.lastCallAllyTime > 0L && (now - s.lastCallAllyTime) < AC_CALL_ALLY_CD) {
                long left = AC_CALL_ALLY_CD - (now - s.lastCallAllyTime);
                res.ok = false;
                res.message = "召唤盟友冷却中，剩余 " + left + " 秒";
                return res;
            }
            s.lastCallAllyTime = now;
            saveLeagueWarState(s);
            res.message = "已向全体盟友发出联盟争霸赛出征集结通知";
            return res;
        }
    }

    public LeagueWarResult advanceLeagueWarStage(UserInfo user, long actId, Integer targetStage) {
        synchronized (lockFor(user.getId())) {
            LeagueWarState s = loadOrCreateLeagueWarState(user, actId);
            if (targetStage != null && targetStage.intValue() >= 0 && targetStage.intValue() <= 7) {
                s.status = targetStage.intValue();
            } else {
                s.status = (s.status + 1) % 8;
            }
            s.betMatchupId = 0L;
            s.betAlliId = 0L;
            s.betMojo = 0;
            saveLeagueWarState(s);
            LeagueWarResult res = new LeagueWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.message = "联盟争霸赛已切换至阶段 " + s.status;
            return res;
        }
    }

    // ==================== Module B View Builders (for Handler) ====================

    private static int getLeagueWarItemPrice(int gid) {
        if (gid == AC_ITEM_FROST) return 30;
        if (gid == AC_ITEM_SHIELD) return 30;
        if (gid == AC_ITEM_LIGHTNING) return 50;
        if (gid == AC_ITEM_REFLECT) return 45;
        if (gid == AC_ITEM_VALOR) return 25;
        return 30;
    }

    public ViewWave52Alliance buildSimLeagueWarAlliance(int idx, int rank, int star, int betNum, int laneScore) {
        int i = Math.abs(idx) % AC_SIM_ALLI_IDS.length;
        return buildWave52Alliance(
                AC_SIM_ALLI_IDS[i], AC_SIM_ALLI_SHORTS[i], AC_SIM_ALLI_NAMES[i], AC_SIM_ALLI_FLAGS[i],
                9001 + (i % 4), AC_SIM_ALLI_POWERS[i], 35 - (i % 10), rank, 3000L - i * 220L,
                star, betNum, laneScore);
    }

    public List<ViewWave52Alliance> buildLeagueWarGroupAlliances(LeagueWarState s, AllianceIdentity myAlli) {
        List<ViewWave52Alliance> list = new ArrayList<ViewWave52Alliance>();
        list.add(buildWave52Alliance(myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                myAlli.serverId, myAlli.power, myAlli.memberCount, 1, 3200L, s.starNum, 160, 2));
        for (int i = 0; i < 3; i++) {
            list.add(buildSimLeagueWarAlliance(i, i + 2, Math.max(1, 4 - i), 120 - i * 15, 1));
        }
        return list;
    }

    public List<ViewLeagueWarMatchUpInfo> buildLeagueWarMatchups(LeagueWarState s, AllianceIdentity myAlli, boolean completed) {
        int count;
        if (s.status == 6) count = 1;      // Star4 Final
        else if (s.status == 5) count = 2; // Star3 Top4
        else if (s.status == 4) count = 4; // Star2 Top8
        else count = 4;                    // Star1 / Group

        List<ViewLeagueWarMatchUpInfo> list = new ArrayList<ViewLeagueWarMatchUpInfo>();
        ViewWave52Alliance own = buildWave52Alliance(myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                myAlli.serverId, myAlli.power, myAlli.memberCount, 1, 3200L, s.starNum,
                (s.betAlliId == myAlli.allianceId) ? (180 + s.betMojo) : 180, completed ? 2 : 0);
        for (int p = 0; p < count; p++) {
            ViewLeagueWarMatchUpInfo mi = new ViewLeagueWarMatchUpInfo();
            mi.id = Long.valueOf(2001L + p);
            mi.top = Integer.valueOf(p == 0 ? 1 : 0);
            ViewWave52Alliance a1;
            ViewWave52Alliance a2;
            if (p == 0) {
                a1 = own;
                int b2 = (s.betAlliId == AC_SIM_ALLI_IDS[0]) ? (150 + s.betMojo) : 150;
                a2 = buildSimLeagueWarAlliance(0, 2, 3, b2, completed ? 1 : 0);
            } else {
                int i1 = (p * 2 - 1) % AC_SIM_ALLI_IDS.length;
                int i2 = (p * 2) % AC_SIM_ALLI_IDS.length;
                int b1 = (s.betAlliId == AC_SIM_ALLI_IDS[i1]) ? (140 + s.betMojo) : 140;
                int b2 = (s.betAlliId == AC_SIM_ALLI_IDS[i2]) ? (120 + s.betMojo) : 120;
                a1 = buildSimLeagueWarAlliance(i1, i1 + 2, 3, b1, completed ? 2 : 0);
                a2 = buildSimLeagueWarAlliance(i2, i2 + 2, 2, b2, completed ? 1 : 0);
            }
            mi.alliances.add(a1);
            mi.alliances.add(a2);
            mi.winAllianceId = Long.valueOf(completed ? a1.id : 0L);
            list.add(mi);
        }
        return list;
    }

    public List<ViewLeagueWarAlliBuff> buildLeagueWarAlliBuffViews() {
        List<ViewLeagueWarAlliBuff> list = new ArrayList<ViewLeagueWarAlliBuff>();
        for (int i = 0; i < AC_ALLI_BUFF_GIDS.length; i++) {
            ViewLeagueWarAlliBuff b = new ViewLeagueWarAlliBuff();
            b.id = Integer.valueOf(i + 1);
            b.gid = Integer.valueOf(AC_ALLI_BUFF_GIDS[i]);
            b.effectValue = Integer.valueOf(AC_ALLI_BUFF_VALUES[i]);
            b.icon = AC_ALLI_BUFF_ICONS[i];
            b.point = Integer.valueOf(AC_ALLI_BUFF_POINTS[i]);
            b.text = AC_ALLI_BUFF_TEXTS[i];
            b.special = Integer.valueOf(AC_ALLI_BUFF_SPECIALS[i]);
            list.add(b);
        }
        return list;
    }

    public List<Integer> toLeagueWarBuffFlatList(LeagueWarState s) {
        List<Integer> out = new ArrayList<Integer>();
        for (int effGid : AC_TRAIN_EFFECT_GIDS) {
            out.add(Integer.valueOf(effGid));
            int val = s.soldierBuffs.containsKey(effGid) ? s.soldierBuffs.get(effGid).intValue() : 0;
            out.add(Integer.valueOf(val));
        }
        return out;
    }

    public List<Integer> toLeagueWarItemUseFlatList(LeagueWarState s) {
        List<Integer> out = new ArrayList<Integer>();
        for (int ig : AC_ALL_ITEM_GIDS) {
            out.add(Integer.valueOf(ig));
            int used = s.itemUsedCounts.containsKey(ig) ? s.itemUsedCounts.get(ig).intValue() : 0;
            out.add(Integer.valueOf(used));
        }
        return out;
    }

    public List<ViewLeagueWarUserArmy> toLeagueWarArmyViews(UserInfo user, LeagueWarState s, AllianceIdentity myAlli) {
        List<ViewLeagueWarUserArmy> list = new ArrayList<ViewLeagueWarUserArmy>();
        if (s.lineup != null) {
            for (int i = 0; i < s.lineup.size(); i++) {
                JSONObject o = s.lineup.getJSONObject(i);
                if (o != null) list.add(toSingleArmyView(user, o, myAlli));
            }
        }
        return list;
    }

    private ViewLeagueWarUserArmy toSingleArmyView(UserInfo user, JSONObject o, AllianceIdentity myAlli) {
        ViewLeagueWarUserArmy v = new ViewLeagueWarUserArmy();
        long uid = o.getLongValue("uid");
        String name = o.getString("name");
        long power = o.getLongValue("power");
        int ig = o.getIntValue("i_g");
        long itemUid = o.getLongValue("item_uid");
        v.lane = Integer.valueOf(o.getIntValue("lane"));
        v.index = Integer.valueOf(o.getIntValue("idx"));
        v.power = Long.valueOf(power > 0L ? power : 5000000L);
        v.itemGid = Integer.valueOf(ig);
        v.user = buildWave52User(uid, name, myAlli.serverId,
                myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                (int) Math.min(Integer.MAX_VALUE, v.power.longValue()), 1, 0L, 0);
        if (ig > 0 && itemUid > 0L) {
            v.itemUser = buildWave52User(itemUid,
                    itemUid == user.getId() ? user.getName() : ("Commander#" + itemUid),
                    myAlli.serverId, myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                    6800000, 1, 0L, 0);
        }
        return v;
    }

    public void populateLeagueWarRankResponse(LeagueWarState s, AllianceIdentity myAlli,
                                              RPCBatch6Wave52.LeagueWarRankResponse resp) {
        ViewWave52Alliance selfAlli = buildWave52Alliance(myAlli.allianceId, myAlli.shortName, myAlli.name, myAlli.flag,
                myAlli.serverId, myAlli.power, myAlli.memberCount, 1, 3200L, s.starNum, 180, 2);

        // 4 group ranks (g_r)
        for (int g = 1; g <= 4; g++) {
            ViewLeagueWarGroupRank gr = new ViewLeagueWarGroupRank();
            gr.groupId = Integer.valueOf(g);
            if (g == 1) {
                gr.ranks.add(selfAlli);
                gr.selfRank = selfAlli;
                for (int i = 0; i < 3; i++) {
                    gr.ranks.add(buildSimLeagueWarAlliance(i, i + 2, 4 - i, 120, 1));
                }
            } else {
                for (int i = 0; i < 4; i++) {
                    gr.ranks.add(buildSimLeagueWarAlliance((g - 1) * 2 + i, i + 1, Math.max(1, 4 - i), 100, 1));
                }
            }
            resp.groupRanks.add(gr);
        }

        // Star ranks (a_r) & selfAlliance (s_a)
        resp.alliRanks.add(selfAlli);
        for (int i = 0; i < AC_SIM_ALLI_IDS.length; i++) {
            resp.alliRanks.add(buildSimLeagueWarAlliance(i, i + 2, Math.max(1, 5 - (i / 2)), 100, 1));
        }
        resp.selfAlliance = selfAlli;

        // Top star rank rewards (t_r_c)
        for (int st = 5; st >= 1; st--) {
            ViewLeagueWarStarRankReward sr = new ViewLeagueWarStarRankReward();
            sr.star = Integer.valueOf(st);
            sr.alliReputation = Integer.valueOf(st * 200);
            sr.rewards = Arrays.asList(
                    new Reward(ITEM_GOLD_MAGIC_BOX, 1, st),
                    new Reward(ITEM_RECRUIT_HIGH, 0, st * 2),
                    new Reward(ITEM_TITAN_ALLOY, 0, st * 3));
            resp.topRewardConfs.add(sr);
        }
    }

    public void populateLeagueWarReplayResponse(UserInfo user, LeagueWarState s, AllianceIdentity myAlli,
                                                long matchupId, RPCBatch6Wave52.LeagueWarBattleReplayResponse resp) {
        List<ViewLeagueWarMatchUpInfo> matches = buildLeagueWarMatchups(s, myAlli, true);
        ViewLeagueWarMatchUpInfo match = matches.get(0);
        for (ViewLeagueWarMatchUpInfo m : matches) {
            if (m.id != null && m.id.longValue() == matchupId) {
                match = m;
                break;
            }
        }
        resp.matchInfo = match;
        resp.status = Integer.valueOf(Math.max(1, s.status));
        resp.victoryTimes = Integer.valueOf(AC_VICTORY_TIMES);

        Map<Long, ViewWave52User> userPool = new LinkedHashMap<Long, ViewWave52User>();
        ViewWave52Alliance a1 = match.alliances.get(0);
        ViewWave52Alliance a2 = match.alliances.get(1);

        // Build ALL 3 lanes (lane 1, 2, 3 MUST exist — dd_fp_alliancechampionreplay.txt indexes replays[1..3]!)
        for (int lane = 1; lane <= 3; lane++) {
            ViewLeagueWarReplay lr = new ViewLeagueWarReplay();
            lr.lane = Integer.valueOf(lane);
            lr.num1 = Integer.valueOf(2);
            lr.num2 = Integer.valueOf(2);
            lr.left1 = Integer.valueOf(lane <= 2 ? 1 : 0);
            lr.left2 = Integer.valueOf(lane <= 2 ? 0 : 1);

            long u1a = (lane == 1) ? user.getId() : (9610000L + lane * 2 - 1);
            long u1b = 9610000L + lane * 2;
            long u2a = 9620000L + lane * 2 - 1;
            long u2b = 9620000L + lane * 2;
            lr.uids1.add(Long.valueOf(u1a));
            lr.uids1.add(Long.valueOf(u1b));
            lr.uids2.add(Long.valueOf(u2a));
            lr.uids2.add(Long.valueOf(u2b));

            if (!userPool.containsKey(u1a)) {
                userPool.put(u1a, buildWave52User(u1a, u1a == user.getId() ? user.getName() : ("Ally_L" + lane + "_1"),
                        a1.serverId.intValue(), a1.id, a1.shortName, a1.name, a1.flag, 6800000, 1, 0L, 0));
            }
            if (!userPool.containsKey(u1b)) {
                userPool.put(u1b, buildWave52User(u1b, "Ally_L" + lane + "_2",
                        a1.serverId.intValue(), a1.id, a1.shortName, a1.name, a1.flag, 5900000, 2, 0L, 0));
            }
            if (!userPool.containsKey(u2a)) {
                userPool.put(u2a, buildWave52User(u2a, "Enemy_L" + lane + "_1",
                        a2.serverId.intValue(), a2.id, a2.shortName, a2.name, a2.flag, 6100000, 1, 0L, 0));
            }
            if (!userPool.containsKey(u2b)) {
                userPool.put(u2b, buildWave52User(u2b, "Enemy_L" + lane + "_2",
                        a2.serverId.intValue(), a2.id, a2.shortName, a2.name, a2.flag, 5400000, 2, 0L, 0));
            }

            // Bout 1: u1a vs u2a
            ViewLeagueWarReplayRecord r1 = new ViewLeagueWarReplayRecord();
            r1.index1 = Integer.valueOf(1);
            r1.index2 = Integer.valueOf(1);
            r1.userId1 = Long.valueOf(u1a);
            r1.userId2 = Long.valueOf(u2a);
            r1.allSoldierCount1 = Integer.valueOf(2000);
            r1.allSoldierCount2 = Integer.valueOf(1800);
            r1.survivalSoldierCount1 = Integer.valueOf(lane <= 2 ? 1200 : 0);
            r1.survivalSoldierCount2 = Integer.valueOf(lane <= 2 ? 0 : 900);
            r1.winCount1 = Integer.valueOf(lane <= 2 ? 1 : 0);
            r1.winCount2 = Integer.valueOf(lane <= 2 ? 0 : 1);
            r1.power1 = Long.valueOf(6800000L);
            r1.power2 = Long.valueOf(6100000L);
            r1.winUserId = Long.valueOf(lane <= 2 ? u1a : u2a);
            r1.mailId = Long.valueOf(880000L + lane * 10L + 1L);
            r1.maxSoldierGid1 = Integer.valueOf(WARRIOR_BRAVE_LV1);
            r1.maxSoldierGid2 = Integer.valueOf(WARRIOR_GUNNER_LV1);
            r1.itemGid1 = (lane == 1) ? Arrays.asList(Integer.valueOf(AC_ITEM_VALOR)) : new ArrayList<Integer>();
            r1.itemGid2 = new ArrayList<Integer>();
            lr.records.add(r1);

            // Bout 2: survivor vs next challenger
            ViewLeagueWarReplayRecord r2 = new ViewLeagueWarReplayRecord();
            r2.index1 = Integer.valueOf(lane <= 2 ? 1 : 2);
            r2.index2 = Integer.valueOf(lane <= 2 ? 2 : 1);
            r2.userId1 = Long.valueOf(lane <= 2 ? u1a : u1b);
            r2.userId2 = Long.valueOf(lane <= 2 ? u2b : u2a);
            r2.allSoldierCount1 = Integer.valueOf(2000);
            r2.allSoldierCount2 = Integer.valueOf(1800);
            r2.survivalSoldierCount1 = Integer.valueOf(lane <= 2 ? 700 : 0);
            r2.survivalSoldierCount2 = Integer.valueOf(lane <= 2 ? 0 : 600);
            r2.winCount1 = Integer.valueOf(lane <= 2 ? 2 : 0);
            r2.winCount2 = Integer.valueOf(lane <= 2 ? 0 : 2);
            r2.power1 = Long.valueOf(5900000L);
            r2.power2 = Long.valueOf(5400000L);
            r2.winUserId = Long.valueOf(lane <= 2 ? u1a : u2a);
            r2.mailId = Long.valueOf(880000L + lane * 10L + 2L);
            r2.maxSoldierGid1 = Integer.valueOf(WARRIOR_BRAVE_LV3);
            r2.maxSoldierGid2 = Integer.valueOf(WARRIOR_GUNNER_LV3);
            r2.itemGid1 = new ArrayList<Integer>();
            r2.itemGid2 = new ArrayList<Integer>();
            lr.records.add(r2);

            resp.replays.add(lr);
        }
        resp.users = new ArrayList<ViewWave52User>(userPool.values());
    }

    public List<ViewLeagueWarKillReward> buildLeagueWarKillRewards() {
        int[] kills = new int[] { 0, 1, 2, 3, 5 };
        List<ViewLeagueWarKillReward> list = new ArrayList<ViewLeagueWarKillReward>();
        for (int i = 0; i < kills.length; i++) {
            ViewLeagueWarKillReward kr = new ViewLeagueWarKillReward();
            kr.count = Integer.valueOf(kills[i]);
            int mult = i + 1;
            kr.rewards = Arrays.asList(
                    new Reward(ITEM_RESOURCE_BOX, 1, mult * 2),
                    new Reward(ITEM_SPEEDUP_5M, 1, mult * 2),
                    new Reward(ITEM_TITAN_ALLOY, 0, mult));
            list.add(kr);
        }
        return list;
    }

    public List<ViewLeagueWarRechargeTier> buildLeagueWarRechargeTiers(LeagueWarState s) {
        List<ViewLeagueWarRechargeTier> list = new ArrayList<ViewLeagueWarRechargeTier>();
        for (int i = 0; i < AC_RECHARGE_THRESHOLDS.length; i++) {
            ViewLeagueWarRechargeTier t = new ViewLeagueWarRechargeTier();
            boolean claimed = (s.rechargeClaimedMask & (1 << i)) != 0;
            t.score = Integer.valueOf(AC_RECHARGE_THRESHOLDS[i]);
            t.status = Integer.valueOf(claimed ? 2 : (s.personalRechargeScore >= AC_RECHARGE_THRESHOLDS[i] ? 1 : 0));
            t.rewards = buildLeagueWarRechargeTierRewards(i + 1);
            t.newStr = ""; // MUST be empty string (never null) for dd_fp_alliancechampionaccumulated.txt:14!
            t.type = Integer.valueOf(1);
            list.add(t);
        }
        return list;
    }

    public boolean hasLeagueWarAccRedDot(LeagueWarState s) {
        for (int i = 0; i < AC_RECHARGE_THRESHOLDS.length; i++) {
            boolean claimed = (s.rechargeClaimedMask & (1 << i)) != 0;
            if (!claimed && s.personalRechargeScore >= AC_RECHARGE_THRESHOLDS[i]) return true;
        }
        return false;
    }

    public boolean hasLeagueWarBpRedDot(LeagueWarState s) {
        if (s.bpGachaLeft > 0 && s.bpExp >= AC_BP_LEVEL_COUNT * AC_BP_EXP_STEP) return true;
        for (int lv = 1; lv <= AC_BP_LEVEL_COUNT; lv++) {
            boolean claimed = (s.bpClaimedMask & (1L << (lv - 1))) != 0L;
            if (!claimed && s.bpExp >= lv * AC_BP_EXP_STEP) return true;
        }
        for (int tid = 1; tid <= AC_BP_TASK_TARGETS.length; tid++) {
            boolean claimed = (s.bpTaskClaimedMask & (1 << (tid - 1))) != 0;
            int cur = s.bpTaskProgress.containsKey(tid) ? s.bpTaskProgress.get(tid).intValue() : 0;
            if (!claimed && cur >= AC_BP_TASK_TARGETS[tid - 1]) return true;
        }
        return false;
    }

    public List<ViewWave52BpTier> buildLeagueWarBpTiers(LeagueWarState s) {
        List<ViewWave52BpTier> list = new ArrayList<ViewWave52BpTier>();
        for (int lv = 1; lv <= AC_BP_LEVEL_COUNT; lv++) {
            ViewWave52BpTier t = new ViewWave52BpTier();
            int req = lv * AC_BP_EXP_STEP;
            boolean claimed = (s.bpClaimedMask & (1L << (lv - 1))) != 0L;
            t.exp = Integer.valueOf(req);
            t.freeRewards = buildLeagueWarBpFreeRewards(lv);
            t.advRewards = buildLeagueWarBpAdvRewards(lv);
            t.status = Integer.valueOf(claimed ? 2 : (s.bpExp >= req ? 1 : 0));
            t.gachaReward = Integer.valueOf(0);
            list.add(t);
        }
        ViewWave52BpTier g = new ViewWave52BpTier();
        g.exp = Integer.valueOf((AC_BP_LEVEL_COUNT + 1) * AC_BP_EXP_STEP);
        g.freeRewards = buildLeagueWarBpFreeRewards(AC_BP_LEVEL_COUNT);
        g.advRewards = buildLeagueWarBpAdvRewards(AC_BP_LEVEL_COUNT);
        g.status = Integer.valueOf(s.bpGachaLeft > 0 ? 1 : 0);
        g.gachaReward = Integer.valueOf(1);
        list.add(g);
        return list;
    }

    public List<ViewWave52BpTask> buildLeagueWarBpTasks(LeagueWarState s) {
        List<ViewWave52BpTask> list = new ArrayList<ViewWave52BpTask>();
        for (int i = 1; i <= AC_BP_TASK_TARGETS.length; i++) {
            ViewWave52BpTask t = new ViewWave52BpTask();
            int cur = s.bpTaskProgress.containsKey(i) ? s.bpTaskProgress.get(i).intValue() : 0;
            int target = AC_BP_TASK_TARGETS[i - 1];
            boolean claimed = (s.bpTaskClaimedMask & (1 << (i - 1))) != 0;
            t.taskId = Integer.valueOf(i);
            t.taskType = Integer.valueOf(1090 + i);
            t.targetCount = Integer.valueOf(target);
            t.targetLevel = Integer.valueOf(0);
            t.desc = AC_BP_TASK_DESCS[i - 1];
            t.curCount = Integer.valueOf(Math.min(cur, target));
            t.jumpId = Integer.valueOf(1);
            t.status = Integer.valueOf(claimed ? 2 : (cur >= target ? 1 : 0));
            t.score = Integer.valueOf(AC_BP_TASK_SCORES[i - 1]);
            t.rewards = buildLeagueWarBpTaskRewards(i);
            list.add(t);
        }
        return list;
    }

    public List<Reward> buildLeagueWarBpFreeRewards(int lv) {
        return Arrays.asList(new Reward(ITEM_RESOURCE_BOX, 1, 2 + lv));
    }

    public List<Reward> buildLeagueWarBpAdvRewards(int lv) {
        return Arrays.asList(
                new Reward(ITEM_SPEEDUP_5M, 1, 3 + (lv % 4)),
                new Reward(ITEM_TITAN_ALLOY, 0, 2 + lv),
                new Reward(ITEM_RECRUIT_HIGH, 0, 1));
    }

    public List<Reward> buildLeagueWarBpTaskRewards(int tid) {
        return Arrays.asList(
                new Reward(ITEM_RESOURCE_BOX, 1, 2 + tid),
                new Reward(ITEM_HERO_EXP, 1, 3));
    }

    public List<Reward> buildLeagueWarBpGachaPool() {
        return Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, 1, 2),
                new Reward(ITEM_RECRUIT_HIGH, 0, 3),
                new Reward(ITEM_TITAN_ALLOY, 0, 6),
                new Reward(ITEM_BLUEPRINT_S, 0, 1),
                new Reward(ITEM_COLLECTION_HIGH, 0, 1));
    }

    public List<Reward> buildLeagueWarBpSpecialShow() {
        return Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, 2, 1),
                new Reward(ITEM_BLUEPRINT_S, 0, 1),
                new Reward(ITEM_COLLECTION_HIGH, 0, 1));
    }

    public List<Integer> toLeagueWarPositiveBuffFlatList(LeagueWarState s) {
        List<Integer> out = new ArrayList<Integer>();
        for (int effGid : AC_TRAIN_EFFECT_GIDS) {
            int val = s.soldierBuffs.containsKey(effGid) ? s.soldierBuffs.get(effGid).intValue() : 0;
            if (val > 0) {
                out.add(Integer.valueOf(effGid));
                out.add(Integer.valueOf(val));
            }
        }
        return out;
    }

    public List<Reward> buildLeagueWarRechargeTierRewards(int tierIndex) {
        return Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, Math.min(2, tierIndex / 2), tierIndex),
                new Reward(ITEM_RECRUIT_HIGH, 0, tierIndex * 2),
                new Reward(ITEM_TITAN_ALLOY, 0, tierIndex * 3));
    }

    public void populateLeagueWarRechargeRankResponse(UserInfo user, LeagueWarState s,
                                                      RPCBatch6Wave52.LeagueWarRechargeRankResponse resp) {
        List<ViewLeagueWarRechargeRankUser> list = new ArrayList<ViewLeagueWarRechargeRankUser>();
        ViewLeagueWarRechargeRankUser self = new ViewLeagueWarRechargeRankUser();
        self.uid = Long.valueOf(user.getId());
        self.name = user.getName() != null ? user.getName() : ("Commander#" + user.getId());
        self.score = Long.valueOf(s.personalRechargeScore);
        self.likesCount = Integer.valueOf(12);
        self.thumbStatus = Integer.valueOf(0);
        self.nicknameEffect = Integer.valueOf(0);
        list.add(self);

        String[] names = new String[] { "Ally_Valkyrie", "Ally_Paladin", "Ally_Sniper", "Ally_Goliath", "Ally_Phantom" };
        long[] scores = new long[] { 1500L, 1100L, 850L, 450L, 250L };
        for (int i = 0; i < names.length; i++) {
            ViewLeagueWarRechargeRankUser u = new ViewLeagueWarRechargeRankUser();
            u.uid = Long.valueOf(9610001L + i);
            u.name = names[i];
            u.score = Long.valueOf(scores[i]);
            u.likesCount = Integer.valueOf(10 - i);
            u.thumbStatus = Integer.valueOf(0);
            u.nicknameEffect = Integer.valueOf(0);
            list.add(u);
        }
        Collections.sort(list, new Comparator<ViewLeagueWarRechargeRankUser>() {
            @Override
            public int compare(ViewLeagueWarRechargeRankUser a, ViewLeagueWarRechargeRankUser b) {
                return Long.compare(b.score.longValue(), a.score.longValue());
            }
        });
        resp.self = self;
        resp.ranks = list;
        resp.bonus = Double.valueOf(0.15);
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

    public Map<String, Object> packLeagueWar(LeagueWarResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) return m;
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        if (r.state != null) {
            LeagueWarState s = r.state;
            m.put("allianceId", s.allianceId);
            m.put("status", s.status);
            m.put("eligibility", s.eligibility);
            m.put("groupRank", s.groupRank);
            m.put("groupWinCount", s.groupWinCount);
            m.put("starNum", s.starNum);
            m.put("alliBuffPoint", s.alliBuffPoint);
            m.put("personalRechargeScore", s.personalRechargeScore);
            m.put("rechargeClaimedMask", s.rechargeClaimedMask);
            m.put("soldierBuffLevel", s.soldierBuffLevel);
            m.put("soldierBuffs", toStringKeyIntMap(s.soldierBuffs));
            m.put("fighterId", s.fighterId);
            m.put("soldiersTotal", sumSoldierCount(s.soldiers));
            m.put("lineupCount", s.lineup != null ? s.lineup.size() : 0);
            m.put("itemBag", toStringKeyIntMap(s.itemBag));
            m.put("itemUsedCounts", toStringKeyIntMap(s.itemUsedCounts));
            m.put("coins", s.coins);
            m.put("betMatchupId", s.betMatchupId);
            m.put("betAlliId", s.betAlliId);
            m.put("betMojo", s.betMojo);
            m.put("bpExp", s.bpExp);
            m.put("bpUnlocked", s.bpUnlocked);
            m.put("bpClaimedMask", s.bpClaimedMask);
            m.put("bpGachaLeft", s.bpGachaLeft);
            m.put("bpRedDot", hasLeagueWarBpRedDot(s));
            m.put("accRedDot", hasLeagueWarAccRedDot(s));
            m.put("lastCallAllyTime", s.lastCallAllyTime);
        }
        return m;
    }

    // =========================================================================
    // Static Conf Builders for Conf.java (lord_w_c & l_w_c)
    // =========================================================================

    /**
     * Static Conf builder for Conf.java field `lord_w_c` (3077 SoloFight / SFWarConfig:FromMp).
     */
    public ConfLordWar getLordWarConf() {
        ConfLordWar conf = new ConfLordWar();

        // 1. Buff list (b_c_l): 30 buffs across 10 official effect GIDs x 3 qualities (2=blue, 3=purple, 4=orange)
        int buffId = 1;
        for (int gIdx = 0; gIdx < LW_BUFF_EFFECT_GIDS.length; gIdx++) {
            int effGid = LW_BUFF_EFFECT_GIDS[gIdx];
            String icon = LW_BUFF_ICONS[gIdx % LW_BUFF_ICONS.length];
            for (int q = 2; q <= 4; q++) { // CRITICAL: qua MUST be 2, 3, or 4 (Lua indexes BGQualityMap[qua - 1])
                ConfLordWarBuff b = new ConfLordWarBuff();
                b.id = Integer.valueOf(buffId++);
                b.gid = Integer.valueOf(effGid);
                b.level = Integer.valueOf(q - 1);
                b.qualify = Integer.valueOf(q);
                b.effect = Arrays.asList(Integer.valueOf(effGid), Integer.valueOf((q - 1) * 50)); // 5%, 10%, 15%
                b.icon = icon;
                conf.buffConfList.add(b);
            }
        }

        // 2. Constants (c)
        ConfLordWarConstant c = new ConfLordWarConstant();
        c.armyLimit = Integer.valueOf(50000);
        c.betList = Arrays.asList(Integer.valueOf(100), Integer.valueOf(300), Integer.valueOf(500), Integer.valueOf(1000));
        c.buffPrice = Integer.valueOf(30);
        c.buffRefreshHigh = Integer.valueOf(50);
        c.buffRefreshLow = Integer.valueOf(20);
        c.pveCure = Integer.valueOf(500);
        c.promotedPlayer = Integer.valueOf(64);
        c.pveTime = Integer.valueOf(60); // last 60 minutes of day
        c.potionCure = Integer.valueOf(1000);
        c.potionPrice = Integer.valueOf(LW_POTION_PRICE);
        c.defenseThreshold = Integer.valueOf(0);
        c.defenseExceed = Integer.valueOf(0);
        c.cheatLimit = Integer.valueOf(LW_CHEAT_DAILY_LIMIT);
        c.cheatLevel = Integer.valueOf(2);
        c.cheatPrice = Integer.valueOf(LW_CHEAT_PRICE);
        c.potionFreeCure = Integer.valueOf(500);
        c.zombieLimit = Integer.valueOf(10000);
        conf.constant = c;

        // 3. Monsters (m_c_l): 8 monsters (1001..1008); im MUST be Integer 1..4!
        String[] mobNames = new String[] {
                "试炼先锋", "重装突击兵", "钢铁狙击手", "狂暴战车",
                "暗影猎手", "烈焰卫士", "雷霆护卫", "试炼主宰"
        };
        for (int i = 0; i < mobNames.length; i++) {
            ConfLordWarMonster m = new ConfLordWarMonster();
            m.gid = Integer.valueOf(1001 + i);
            m.name = mobNames[i];
            m.image = Integer.valueOf((i % 4) + 1); // CRITICAL: Integer 1..4 -> "SoloBattle_monster_" .. im*10
            m.icon = "SoloBattle_monster_" + (((i % 4) + 1) * 10);
            m.power = Long.valueOf(3500000L + i * 450000L);
            int cnt = 400 + i * 120;
            m.soldiers = Arrays.asList(
                    Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(cnt),
                    Integer.valueOf(WARRIOR_GUNNER_LV1), Integer.valueOf(cnt));
            m.titans = new ArrayList<Integer>();
            m.warplane = Integer.valueOf(0);
            conf.monsterConfList.add(m);
        }
        return conf;
    }

    /**
     * Static Conf builder for Conf.java field `l_w_c` (3095 AllianceChampion / AllianceChampionConf + AllianceChampionItemConfs).
     */
    public ConfLeagueWar getLeagueWarConf() {
        ConfLeagueWar conf = new ConfLeagueWar();

        // 1. Constants (c)
        ConfLeagueWarConstant c = new ConfLeagueWarConstant();
        c.adjustTime = Integer.valueOf(60);
        c.betList = Arrays.asList(Integer.valueOf(100), Integer.valueOf(300), Integer.valueOf(500), Integer.valueOf(1000));
        c.betRatio1 = Integer.valueOf(1500);
        c.betRatio2 = Integer.valueOf(1500);
        c.betRatio3 = Integer.valueOf(5000);
        c.groupStageRank1 = Integer.valueOf(1);
        c.groupStageRank2 = Integer.valueOf(2);
        c.groupStageRank3 = Integer.valueOf(4);
        c.groupStageStar1 = Integer.valueOf(3);
        c.groupStageStar2 = Integer.valueOf(2);
        c.groupStageStar3 = Integer.valueOf(1);
        c.starLose = Integer.valueOf(1);
        c.starWin = Integer.valueOf(2);
        c.starWinExtra = Integer.valueOf(1);
        c.pvpLostRate = Integer.valueOf(1000);
        c.victoryTimes = Integer.valueOf(AC_VICTORY_TIMES);
        c.leagueWarCallCd = Integer.valueOf(AC_CALL_ALLY_CD);
        conf.constant = c;

        // 2. Soldier training buffs (soldier_buff): 20 levels across exact 5 official effect GIDs (level 1 is FREE unlock!)
        for (int lv = 1; lv <= AC_SOLDIER_BUFF_MAX_LVL; lv++) {
            ConfLeagueWarSoldierBuff sb = new ConfLeagueWarSoldierBuff();
            int slot = (lv - 1) % AC_TRAIN_EFFECT_GIDS.length;
            sb.level = Integer.valueOf(lv);
            sb.cost = Integer.valueOf(lv == 1 ? 0 : (10 * (lv - 1)));
            sb.buffs = Arrays.asList(
                    Integer.valueOf(AC_TRAIN_EFFECT_GIDS[slot]),
                    Integer.valueOf(AC_TRAIN_DELTAS[slot]));
            conf.soldierBuffs.add(sb);
        }

        // 3. Tactical battle items (i_l): all 5 official items 637534210..637534214
        int[][] itemSpecs = new int[][] {
                // {gid, canBuy, effectType, price, quality, sort, useLimit, show1, show2, effGid1, effVal1, effGid2, effVal2}
                { AC_ITEM_FROST,     1, 1, 30, 4, 1, 3, 250, 150, 50397254, 250, 50397279, -150 },
                { AC_ITEM_SHIELD,    1, 2, 30, 4, 2, 3, 250, 200, 50397528, 250, 50397254, -200 },
                { AC_ITEM_LIGHTNING, 1, 3, 50, 5, 3, 3, 150, 0,   50397497, 150, 0,        0    },
                { AC_ITEM_REFLECT,   1, 4, 45, 5, 4, 3, 100, 0,   50397528, 100, 0,        0    },
                { AC_ITEM_VALOR,     1, 5, 25, 3, 5, 3, 150, 0,   50397254, 150, 50397255, 150  }
        };
        for (int[] sp : itemSpecs) {
            ConfLeagueWarItem it = new ConfLeagueWarItem();
            it.gid = Integer.valueOf(sp[0]);
            it.canBuy = Integer.valueOf(sp[1]);
            it.effectType = Integer.valueOf(sp[2]);
            it.price = Integer.valueOf(sp[3]);
            it.quality = Integer.valueOf(sp[4]);
            it.sort = Integer.valueOf(sp[5]);
            it.useLimit = Integer.valueOf(sp[6]);
            if (sp[8] > 0) {
                it.effectShow = Arrays.asList(Integer.valueOf(sp[7]), Integer.valueOf(sp[8]));
            } else {
                it.effectShow = Arrays.asList(Integer.valueOf(sp[7]));
            }
            if (sp[11] > 0) {
                it.effects = Arrays.asList(
                        Integer.valueOf(sp[9]), Integer.valueOf(sp[10]),
                        Integer.valueOf(sp[11]), Integer.valueOf(sp[12]));
            } else {
                it.effects = Arrays.asList(Integer.valueOf(sp[9]), Integer.valueOf(sp[10]));
            }
            conf.items.add(it);
        }
        return conf;
    }
}
