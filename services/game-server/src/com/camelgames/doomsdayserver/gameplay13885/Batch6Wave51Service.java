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
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewAWHistoryEntry;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewAWStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewAWTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewAllianceDuelAlliBrief;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewAllianceDuelAllianceEntry;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewAllianceDuelBox;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewAllianceDuelDayInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewAllianceDuelPair;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewAllianceDuelTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewAllianceDuelWeekDay;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ViewCAWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWAirdrop;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.1 Service.
 * Single source of truth shared by:
 *   - Official MessagePack RPC Handler: Batch6Wave51Handler (32 actions, 0 duplicates)
 *   - HybridCLR / HTTP JSON Bridge Servlet: Gameplay13885Servlet
 *
 * Modules (3 cross-server / GVG activities with full single-server closed loop):
 *   1. 3085 AllianceDuel (联盟对决, 971150-971163)              -> doomsday_game1.user_alliance_duel
 *   2. 3057 OccupiedWar (地格争夺, 930145/930169/930174 + HTTP) -> doomsday_game1.user_occupied_war
 *   3. 3071 CarnivalAncientWar (远古大陆狂欢, 500002-500034)     -> doomsday_game1.user_carnival_ancient_war
 *
 * Strict Engineering Rules:
 *   - TINYINT(1) safety: ALL JDBC row reads go through asBool/asInt/asLong/asStr.
 *   - Static init order: `instance` is declared BELOW ALL `static final` constants.
 *   - FastJSON safety: ZERO raw `MessageBase` or `Reward` objects inside any `pack*` Map/List.
 *   - Every Reward item GID + 0-based data level is verified in conf/item.xml.
 */
public class Batch6Wave51Service {

    // ==================== Default Activity IDs ====================
    public static final long DEFAULT_ALLIANCE_DUEL_ACT_ID = 3085001L;
    public static final long DEFAULT_OCCUPIED_WAR_ACT_ID = 3057001L;
    public static final long DEFAULT_ANCIENT_WAR_ACT_ID = 3071001L;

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
    public static final int ITEM_OCCUPIED_COIN = 67240408;     // xml level 1 -> dl 0
    public static final int ITEM_CAW_FOG = 67240433;           // xml level 1 -> dl 0
    public static final int ITEM_CAW_PROTECT = 67240434;       // xml level 1 -> dl 0
    public static final int ITEM_CAW_HEAL_SPEEDUP = 67240435;  // xml level 1..4 -> dl 0..3

    // Verified conf/warrior.xml GIDs
    public static final int WARRIOR_BRAVE_LV1 = 33619971;
    public static final int WARRIOR_GUNNER_LV1 = 33619982;
    public static final int WARRIOR_BRAVE_LV3 = 33619972;
    public static final int WARRIOR_GUNNER_LV3 = 33619983;

    // ==================== 1. 3085 AllianceDuel Constants ====================
    public static final int AD_TOTAL_THEME_DAYS = 7; // Day 1..6 preparation themes + Day 7 cross-server duel, 0=settlement
    public static final long AD_DEFAULT_ENEMY_ALLI_ID = 990001L;
    public static final String AD_DEFAULT_ENEMY_NAME = "Iron Vanguard";
    public static final String AD_DEFAULT_ENEMY_SHORT = "IVG";
    public static final int AD_DEFAULT_ENEMY_SERVER_ID = 9002;
    public static final int AD_DEFAULT_ENEMY_X = 520;
    public static final int AD_DEFAULT_ENEMY_Y = 520;
    public static final long AD_WEEK_REWARD_MIN_SCORE = 1000L;
    public static final int AD_HEAL_DIRECT_MOJO = 50;
    public static final int AD_SPEEDUP_MOJO = 30;
    public static final int AD_CURE_DURATION_SEC = 60;
    public static final int[] AD_BOX_THRESHOLDS = new int[] {
            500, 1200, 2500, 4500, 7500, 12000, 18000, 26000, 36000
    };
    public static final int[] AD_BOX_GOLD_VALUES = new int[] {
            200, 400, 700, 1200, 2000, 3200, 4800, 7000, 10000
    };
    private static final long[] AD_SIM_ENEMY_DAY_SCORES = new long[] {
            1500L, 2000L, 2500L, 3000L, 3500L, 4000L, 5000L
    };
    private static final String[] AD_DAY_THEMES = new String[] {
            "资源采集竞速", "城建科技发展", "部队训练动员", "英雄副官养成",
            "装备泰坦进阶", "决战备战冲刺", "跨服联盟对决"
    };

    // ==================== 2. 3057 OccupiedWar Constants ====================
    public static final int OW_MAX_ROUNDS = 4;
    public static final int OW_MAX_INSPIRE = 10;
    public static final int OW_INSPIRE_COUPON_COST = 50;
    public static final int OW_INSPIRE_MOJO_FALLBACK = 30;
    public static final int OW_INSPIRE_TROOP_STEP = 1500;
    public static final int OW_CURE_DURATION_SEC = 45;
    public static final int OW_MAX_RECORDS = 20;
    public static final int[] OW_STAGE_THRESHOLDS = new int[] { 300, 800, 1500, 2500, 4000, 6000 };
    public static final int[] OW_PAY_THRESHOLDS = new int[] { 0, 100, 300, 600, 1000 };
    private static final long[] OW_SIM_RIVAL_ALLI_IDS = new long[] { 980101L, 980102L, 980103L, 980104L, 980105L };
    private static final String[] OW_SIM_RIVAL_NAMES = new String[] {
            "Crimson Legion", "Storm Breakers", "Apex Guard", "Solar Dominion", "Phantom Corps"
    };
    private static final String[] OW_SIM_RIVAL_SHORTS = new String[] { "CRM", "STB", "APX", "SLR", "PHM" };
    private static final long[] OW_SIM_RIVAL_BASE_SCORES = new long[] { 1800L, 1450L, 1100L, 850L, 600L };

    // ==================== 3. 3071 CarnivalAncientWar Constants ====================
    public static final int CAW_CITY_LV_LIMIT = 1; // Single-server friendly so all commanders can enter
    public static final int CAW_TOTAL_TASK_STEPS = 5;
    public static final int CAW_DEFAULT_WALL_MAX_HP = 10000;
    public static final int CAW_WALL_REPAIR_DELTA = 2500;
    public static final int CAW_WALL_REPAIR_MOJO = 50;
    public static final int CAW_HEAL_DIRECT_MOJO = 50;
    public static final int CAW_SPEEDUP_MOJO = 30;
    public static final int CAW_CURE_DURATION_SEC = 45;
    public static final int CAW_MAX_HISTORY = 20;
    public static final long[] CAW_TASK_THRESHOLDS = new long[] { 500L, 1500L, 3000L, 5000L, 8000L };

    // CRITICAL STATIC INIT ORDER: `instance` MUST stay below all static final constants!
    public static final Batch6Wave51Service instance = new Batch6Wave51Service();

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

    public static int asInt(Object v) {
        if (v == null) {
            return 0;
        }
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        if (v instanceof Boolean) {
            return ((Boolean) v).booleanValue() ? 1 : 0;
        }
        try {
            return Integer.parseInt(String.valueOf(v).trim());
        } catch (Exception ignored) {
            return 0;
        }
    }

    public static long asLong(Object v) {
        if (v == null) {
            return 0L;
        }
        if (v instanceof Number) {
            return ((Number) v).longValue();
        }
        if (v instanceof Boolean) {
            return ((Boolean) v).booleanValue() ? 1L : 0L;
        }
        try {
            return Long.parseLong(String.valueOf(v).trim());
        } catch (Exception ignored) {
            return 0L;
        }
    }

    public static String asStr(Object v, String defVal) {
        if (v == null) {
            return defVal;
        }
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

    private String payItemOrMojo(UserInfo user, int itemGid, int needCount, int mojoFallback, String sceneLabel) {
        if (needCount <= 0 && mojoFallback <= 0) {
            return null;
        }
        if (itemGid > 0 && needCount > 0 && isItemRegistered(itemGid)) {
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
        if (mojoFallback <= 0) {
            return null;
        }
        if (user.getMojoAndFreeMojo() < mojoFallback) {
            return sceneLabel + " 金币不足（需要 " + mojoFallback + " 金币）";
        }
        if (RewardService.getInstance() != null) {
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojoFallback);
        }
        return null;
    }

    public String rewardDisplayName(int gid) {
        if (gid == GlobalType.mojo.id() || gid == GlobalType.freeMojo.id()) return "金币";
        if (gid == ITEM_RESOURCE_BOX) return "资源宝箱";
        if (gid == ITEM_SPEEDUP_5M) return "通用加速";
        if (gid == ITEM_HEAL_SPEEDUP) return "治疗加速";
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
        if (gid == ITEM_COLLECTION_NORMAL) return "藏品普通探索券";
        if (gid == ITEM_COLLECTION_HIGH) return "藏品高级探索券";
        if (gid == ITEM_OCCUPIED_COIN) return "地格争夺活动币";
        if (gid == ITEM_CAW_FOG) return "远古战场迷雾";
        if (gid == ITEM_CAW_PROTECT) return "远古战场保护";
        if (gid == ITEM_CAW_HEAL_SPEEDUP) return "激战治疗加速";
        return "道具#" + gid;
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

    public static class AllianceIdentity {
        public long allianceId;
        public String name;
        public String shortName;
        public String flag;
        public int serverId;
        public long power;
        public int memberCount;
    }

    private AllianceIdentity resolveUserAlliance(UserInfo user) {
        AllianceIdentity id = new AllianceIdentity();
        id.serverId = serverId();
        id.flag = "1,1,1";
        id.power = 500000L;
        id.memberCount = 25;
        long realAid = (user != null && user.hasAlliance()) ? user.getAllianceId() : 0L;
        if (realAid > 0L) {
            id.allianceId = realAid;
            try {
                if (WorldAllianceManager.getInstance() != null) {
                    WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(realAid);
                    if (wa != null) {
                        id.name = (wa.getName() != null && !wa.getName().isEmpty()) ? wa.getName() : ("Alliance#" + realAid);
                        id.shortName = (wa.getShortName() != null && !wa.getShortName().isEmpty()) ? wa.getShortName() : "ALY";
                        id.flag = (wa.getFlag() != null && !wa.getFlag().isEmpty()) ? wa.getFlag() : "1,1,1";
                        id.power = wa.getPower() > 0L ? wa.getPower() : 500000L;
                        id.memberCount = wa.getMemberCount() > 0 ? wa.getMemberCount() : 25;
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
        id.allianceId = 800000L + (uid % 100000L);
        id.name = "Commander Vanguard";
        id.shortName = "CMD";
        return id;
    }

    // ==================== JSON & Soldier Map Helpers ====================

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

    private static Map<Long, Long> parseLongLongMapJson(String json) {
        Map<Long, Long> out = new LinkedHashMap<Long, Long>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONObject obj = JSON.parseObject(json);
            if (obj != null) {
                for (String key : obj.keySet()) {
                    try {
                        out.put(Long.parseLong(key), obj.getLongValue(key));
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

    private static String toKeyMapJson(Map<?, ?> map) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        if (map != null) {
            for (Map.Entry<?, ?> e : map.entrySet()) {
                out.put(String.valueOf(e.getKey()), e.getValue());
            }
        }
        return JSON.toJSONString(out);
    }

    private static List<Integer> soldierMapToFlatList(Map<Integer, Integer> map) {
        List<Integer> list = new ArrayList<Integer>();
        if (map != null) {
            for (Map.Entry<Integer, Integer> e : map.entrySet()) {
                if (e.getKey() != null && e.getValue() != null && e.getValue().intValue() > 0) {
                    list.add(e.getKey());
                    list.add(e.getValue());
                }
            }
        }
        return list;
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

    private static Map<Integer, Integer> mergeSoldierMaps(Map<Integer, Integer> a, Map<Integer, Integer> b) {
        Map<Integer, Integer> out = new LinkedHashMap<Integer, Integer>();
        if (a != null) {
            for (Map.Entry<Integer, Integer> e : a.entrySet()) {
                if (e.getValue() != null && e.getValue().intValue() > 0) {
                    out.put(e.getKey(), e.getValue());
                }
            }
        }
        if (b != null) {
            for (Map.Entry<Integer, Integer> e : b.entrySet()) {
                if (e.getValue() != null && e.getValue().intValue() > 0) {
                    int prev = out.containsKey(e.getKey()) ? out.get(e.getKey()).intValue() : 0;
                    out.put(e.getKey(), prev + e.getValue().intValue());
                }
            }
        }
        return out;
    }

    private static int sumSoldierCount(Map<Integer, Integer> map) {
        int total = 0;
        if (map != null) {
            for (Integer v : map.values()) {
                if (v != null && v.intValue() > 0) {
                    total += v.intValue();
                }
            }
        }
        return total;
    }

    private static Map<Integer, Integer> defaultBattleArmy() {
        Map<Integer, Integer> m = new LinkedHashMap<Integer, Integer>();
        m.put(WARRIOR_BRAVE_LV1, 600);
        m.put(WARRIOR_GUNNER_LV1, 400);
        return m;
    }

    // ==================== FastJSON-Safe Plain Map Packers ====================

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

    public static List<Integer> flattenRewards(List<Reward> rewards) {
        List<Integer> flat = new ArrayList<Integer>();
        if (rewards != null) {
            for (Reward r : rewards) {
                if (r != null && r.getId() > 0 && r.getCount() > 0) {
                    flat.add(Integer.valueOf(r.getId()));
                    flat.add(Integer.valueOf(r.getLevel()));
                    flat.add(Integer.valueOf(r.getCount()));
                }
            }
        }
        return flat;
    }

    public static class RankRow {
        public long uid;
        public String name;
        public int serverId;
        public long allianceId;
        public String allianceShortName;
        public String allianceFullName;
        public int rank;
        public long score;
    }

    private static Map<String, Object> packRankRow(RankRow r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("uid", r.uid);
        m.put("name", r.name != null ? r.name : "");
        m.put("serverId", r.serverId);
        m.put("allianceId", r.allianceId);
        m.put("allianceShortName", r.allianceShortName != null ? r.allianceShortName : "");
        m.put("allianceFullName", r.allianceFullName != null ? r.allianceFullName : "");
        m.put("rank", r.rank);
        m.put("score", r.score);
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

    // =========================================================================
    // MODULE 1: 3085 AllianceDuel (联盟对决, RPC 971150-971163)
    // =========================================================================

    public static class AllianceDuelState {
        public long userId;
        public long actId;
        public long allianceId;
        public int currentDay = 1; // 1..7 active, 0=weekly settlement show
        public long userScore;
        public long allianceScore;
        public long enemyAllianceId = AD_DEFAULT_ENEMY_ALLI_ID;
        public String enemyAllianceName = AD_DEFAULT_ENEMY_NAME;
        public String enemyAllianceShort = AD_DEFAULT_ENEMY_SHORT;
        public int enemyServerId = AD_DEFAULT_ENEMY_SERVER_ID;
        public long enemyScore = 12000L;
        public Map<Integer, Long> dayScores = new LinkedHashMap<Integer, Long>();
        public Map<Integer, Long> dayAllianceScores = new LinkedHashMap<Integer, Long>();
        public Map<Integer, Long> dayEnemyScores = new LinkedHashMap<Integer, Long>();
        public Map<Integer, Long> dayWinners = new LinkedHashMap<Integer, Long>();
        public Map<Integer, Integer> dayBoxMasks = new LinkedHashMap<Integer, Integer>();
        public long lastMilestoneScore;
        public boolean crossJoined;
        public int crossX = AD_DEFAULT_ENEMY_X;
        public int crossY = AD_DEFAULT_ENEMY_Y;
        public int crossServerId = AD_DEFAULT_ENEMY_SERVER_ID;
        public long freeMoveTime;
        public Map<Integer, Integer> woundMap = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> cureMap = new LinkedHashMap<Integer, Integer>();
        public long cureFinishTime;
        public boolean weekRewardClaimed;
    }

    public static class AllianceDuelResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId = DEFAULT_ALLIANCE_DUEL_ACT_ID;
        public AllianceDuelState state;
        public AllianceIdentity myAlliance;
        public long oldMilestoneScore;
        public long newMilestoneScore;
        public int queryRankType;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<RankRow> ranks = new ArrayList<RankRow>();
        public RankRow selfRank;
    }

    private long resolveAllianceDuelActId(long actId) {
        return actId > 0L ? actId : DEFAULT_ALLIANCE_DUEL_ACT_ID;
    }

    private AllianceDuelState loadOrCreateAllianceDuelState(UserInfo user, long actId) {
        long aid = resolveAllianceDuelActId(actId);
        long uid = user.getId();
        AllianceIdentity myAlli = resolveUserAlliance(user);
        List<Map<String, Object>> rows = queryRows(
                "SELECT * FROM doomsday_game1.user_alliance_duel WHERE user_id=? AND act_id=? LIMIT 1",
                uid, aid);
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            AllianceDuelState s = new AllianceDuelState();
            s.userId = uid;
            s.actId = aid;
            s.allianceId = asLong(r.get("alliance_id"));
            if (s.allianceId <= 0L) {
                s.allianceId = myAlli.allianceId;
            }
            s.currentDay = asInt(r.get("current_day"));
            s.userScore = asLong(r.get("user_score"));
            s.allianceScore = asLong(r.get("alliance_score"));
            s.enemyAllianceId = asLong(r.get("enemy_alliance_id"));
            if (s.enemyAllianceId <= 0L) s.enemyAllianceId = AD_DEFAULT_ENEMY_ALLI_ID;
            s.enemyAllianceName = asStr(r.get("enemy_alliance_name"), AD_DEFAULT_ENEMY_NAME);
            s.enemyAllianceShort = asStr(r.get("enemy_alliance_short"), AD_DEFAULT_ENEMY_SHORT);
            s.enemyServerId = asInt(r.get("enemy_server_id"));
            if (s.enemyServerId <= 0) s.enemyServerId = AD_DEFAULT_ENEMY_SERVER_ID;
            s.enemyScore = asLong(r.get("enemy_score"));
            s.dayScores = parseIntLongMapJson(asStr(r.get("day_scores_json"), "{}"));
            s.dayAllianceScores = parseIntLongMapJson(asStr(r.get("day_alliance_scores_json"), "{}"));
            s.dayEnemyScores = parseIntLongMapJson(asStr(r.get("day_enemy_scores_json"), "{}"));
            s.dayWinners = parseIntLongMapJson(asStr(r.get("day_winners_json"), "{}"));
            s.dayBoxMasks = parseIntIntMapJson(asStr(r.get("day_box_masks_json"), "{}"));
            s.lastMilestoneScore = asLong(r.get("last_milestone_score"));
            s.crossJoined = asBool(r.get("cross_joined"));
            s.crossX = asInt(r.get("cross_x"));
            s.crossY = asInt(r.get("cross_y"));
            s.crossServerId = asInt(r.get("cross_server_id"));
            s.freeMoveTime = asLong(r.get("free_move_time"));
            s.woundMap = parseIntIntMapJson(asStr(r.get("wound_json"), "{}"));
            s.cureMap = parseIntIntMapJson(asStr(r.get("cure_json"), "{}"));
            s.cureFinishTime = asLong(r.get("cure_finish_time"));
            s.weekRewardClaimed = asBool(r.get("week_reward_claimed"));
            ensureAllianceDuelDayDefaults(s);
            return s;
        }
        AllianceDuelState s = new AllianceDuelState();
        s.userId = uid;
        s.actId = aid;
        s.allianceId = myAlli.allianceId;
        s.currentDay = 1;
        s.userScore = 0L;
        s.allianceScore = 2000L;
        s.enemyAllianceId = AD_DEFAULT_ENEMY_ALLI_ID;
        s.enemyAllianceName = AD_DEFAULT_ENEMY_NAME;
        s.enemyAllianceShort = AD_DEFAULT_ENEMY_SHORT;
        s.enemyServerId = AD_DEFAULT_ENEMY_SERVER_ID;
        s.enemyScore = AD_SIM_ENEMY_DAY_SCORES[0];
        s.crossX = AD_DEFAULT_ENEMY_X;
        s.crossY = AD_DEFAULT_ENEMY_Y;
        s.crossServerId = AD_DEFAULT_ENEMY_SERVER_ID;
        // Seed initial modest wounds so hospital UI is immediately playable
        s.woundMap.put(WARRIOR_BRAVE_LV1, 100);
        s.woundMap.put(WARRIOR_GUNNER_LV1, 60);
        ensureAllianceDuelDayDefaults(s);
        saveAllianceDuelState(s);
        return s;
    }

    private void ensureAllianceDuelDayDefaults(AllianceDuelState s) {
        for (int d = 1; d <= AD_TOTAL_THEME_DAYS; d++) {
            if (!s.dayScores.containsKey(d)) {
                s.dayScores.put(d, 0L);
            }
            if (!s.dayAllianceScores.containsKey(d)) {
                s.dayAllianceScores.put(d, d == 1 ? 2000L : 0L);
            }
            if (!s.dayEnemyScores.containsKey(d)) {
                s.dayEnemyScores.put(d, d == 1 ? AD_SIM_ENEMY_DAY_SCORES[0] : 0L);
            }
            if (!s.dayBoxMasks.containsKey(d)) {
                s.dayBoxMasks.put(d, 0);
            }
        }
    }

    private void saveAllianceDuelState(AllianceDuelState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_alliance_duel ("
                        + "user_id, act_id, alliance_id, current_day, user_score, alliance_score, "
                        + "enemy_alliance_id, enemy_alliance_name, enemy_alliance_short, enemy_server_id, enemy_score, "
                        + "day_scores_json, day_alliance_scores_json, day_enemy_scores_json, day_winners_json, day_box_masks_json, "
                        + "last_milestone_score, cross_joined, cross_x, cross_y, cross_server_id, free_move_time, "
                        + "wound_json, cure_json, cure_finish_time, week_reward_claimed"
                        + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "alliance_id=VALUES(alliance_id), current_day=VALUES(current_day), "
                        + "user_score=VALUES(user_score), alliance_score=VALUES(alliance_score), "
                        + "enemy_alliance_id=VALUES(enemy_alliance_id), enemy_alliance_name=VALUES(enemy_alliance_name), "
                        + "enemy_alliance_short=VALUES(enemy_alliance_short), enemy_server_id=VALUES(enemy_server_id), "
                        + "enemy_score=VALUES(enemy_score), day_scores_json=VALUES(day_scores_json), "
                        + "day_alliance_scores_json=VALUES(day_alliance_scores_json), day_enemy_scores_json=VALUES(day_enemy_scores_json), "
                        + "day_winners_json=VALUES(day_winners_json), day_box_masks_json=VALUES(day_box_masks_json), "
                        + "last_milestone_score=VALUES(last_milestone_score), cross_joined=VALUES(cross_joined), "
                        + "cross_x=VALUES(cross_x), cross_y=VALUES(cross_y), cross_server_id=VALUES(cross_server_id), "
                        + "free_move_time=VALUES(free_move_time), wound_json=VALUES(wound_json), cure_json=VALUES(cure_json), "
                        + "cure_finish_time=VALUES(cure_finish_time), week_reward_claimed=VALUES(week_reward_claimed)",
                s.userId, s.actId, s.allianceId, s.currentDay, s.userScore, s.allianceScore,
                s.enemyAllianceId, s.enemyAllianceName, s.enemyAllianceShort, s.enemyServerId, s.enemyScore,
                toKeyMapJson(s.dayScores), toKeyMapJson(s.dayAllianceScores), toKeyMapJson(s.dayEnemyScores),
                toKeyMapJson(s.dayWinners), toKeyMapJson(s.dayBoxMasks),
                s.lastMilestoneScore, s.crossJoined ? 1 : 0, s.crossX, s.crossY, s.crossServerId, s.freeMoveTime,
                toKeyMapJson(s.woundMap), toKeyMapJson(s.cureMap), s.cureFinishTime, s.weekRewardClaimed ? 1 : 0);
    }

    public int getAllianceDuelActiveBoxDay(AllianceDuelState s) {
        if (s == null) return 1;
        return (s.currentDay >= 1 && s.currentDay <= AD_TOTAL_THEME_DAYS) ? s.currentDay : AD_TOTAL_THEME_DAYS;
    }

    public long getAllianceDuelDayUserScore(AllianceDuelState s, int day) {
        if (s == null) return 0L;
        Long v = s.dayScores.get(day);
        return v != null ? v.longValue() : 0L;
    }

    public int countAllianceDuelWins(AllianceDuelState s, long targetAlliId) {
        int wins = 0;
        for (int d = 1; d <= AD_TOTAL_THEME_DAYS; d++) {
            Long w = s.dayWinners.get(d);
            if (w != null && w.longValue() == targetAlliId) {
                wins++;
            }
        }
        return wins;
    }

    public long resolveAllianceDuelOverallWinner(AllianceDuelState s) {
        int myWins = countAllianceDuelWins(s, s.allianceId);
        int enemyWins = countAllianceDuelWins(s, s.enemyAllianceId);
        if (myWins > enemyWins) return s.allianceId;
        if (enemyWins > myWins) return s.enemyAllianceId;
        return (s.allianceScore >= s.enemyScore) ? s.allianceId : s.enemyAllianceId;
    }

    public int computeAllianceDuelFinalRewardStatus(AllianceDuelState s) {
        if (s.weekRewardClaimed) {
            return 3; // AD_Global.FinalRewardState.hasGet
        }
        // Claimable when in weekly settlement show stage (currentDay==0) OR user reached minimum score threshold
        if (s.currentDay == 0 || s.userScore >= AD_WEEK_REWARD_MIN_SCORE) {
            long winner = resolveAllianceDuelOverallWinner(s);
            return (winner == s.allianceId) ? 1 : 2; // 1=CanGetWin, 2=CanGetFail
        }
        return 0; // CantGet
    }

    public List<Reward> buildAllianceDuelBoxRewards(int boxId) {
        int idx = Math.max(1, Math.min(AD_BOX_THRESHOLDS.length, boxId));
        switch (idx) {
            case 1: return Arrays.asList(new Reward(ITEM_RESOURCE_BOX, 0, 2), new Reward(ITEM_SPEEDUP_5M, 0, 3));
            case 2: return Arrays.asList(new Reward(ITEM_RESOURCE_BOX, 1, 2), new Reward(ITEM_HERO_EXP, 0, 3));
            case 3: return Arrays.asList(new Reward(ITEM_RECRUIT_NORMAL, 0, 2), new Reward(ITEM_SPEEDUP_5M, 1, 2));
            case 4: return Arrays.asList(new Reward(ITEM_ORE_BOX, 1, 2), new Reward(ITEM_HEAL_SPEEDUP, 1, 2));
            case 5: return Arrays.asList(new Reward(ITEM_PERIPHERAL_BOX, 1, 2), new Reward(ITEM_MAT_CHEST, 0, 2));
            case 6: return Arrays.asList(new Reward(ITEM_RECRUIT_HIGH, 0, 2), new Reward(ITEM_GOLD_MAGIC_BOX, 0, 1));
            case 7: return Arrays.asList(new Reward(ITEM_TITAN_ALLOY, 0, 2), new Reward(ITEM_BLUEPRINT_A, 0, 2));
            case 8: return Arrays.asList(new Reward(ITEM_COLLECTION_NORMAL, 0, 2), new Reward(ITEM_GOLD_MAGIC_BOX, 1, 2));
            default: return Arrays.asList(new Reward(ITEM_BLUEPRINT_S, 0, 2), new Reward(ITEM_COLLECTION_HIGH, 0, 2));
        }
    }

    public List<Reward> buildAllianceDuelWeekRewards(boolean win) {
        if (win) {
            return Arrays.asList(
                    new Reward(ITEM_GOLD_MAGIC_BOX, 2, 2),
                    new Reward(ITEM_RECRUIT_HIGH, 0, 5),
                    new Reward(ITEM_TITAN_ALLOY, 0, 4),
                    new Reward(ITEM_BLUEPRINT_S, 0, 2));
        }
        return Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, 0, 2),
                new Reward(ITEM_RECRUIT_HIGH, 0, 2),
                new Reward(ITEM_RESOURCE_BOX, 2, 3));
    }

    public List<ViewAllianceDuelBox> buildAllianceDuelBoxes(AllianceDuelState s, int day) {
        List<ViewAllianceDuelBox> list = new ArrayList<ViewAllianceDuelBox>();
        long dayScore = getAllianceDuelDayUserScore(s, day);
        int mask = s.dayBoxMasks.containsKey(day) ? s.dayBoxMasks.get(day).intValue() : 0;
        for (int i = 0; i < AD_BOX_THRESHOLDS.length; i++) {
            int boxId = i + 1;
            int threshold = AD_BOX_THRESHOLDS[i];
            ViewAllianceDuelBox box = new ViewAllianceDuelBox();
            box.id = Integer.valueOf(boxId);
            box.score = Integer.valueOf(threshold);
            box.goldValue = Integer.valueOf(AD_BOX_GOLD_VALUES[i]);
            box.rewards = buildAllianceDuelBoxRewards(boxId);
            boolean claimed = (mask & (1 << i)) != 0;
            if (claimed) {
                box.status = Integer.valueOf(2);
            } else if (dayScore >= threshold) {
                box.status = Integer.valueOf(1);
            } else {
                box.status = Integer.valueOf(0);
            }
            list.add(box);
        }
        return list;
    }

    public List<ViewAllianceDuelTask> buildAllianceDuelTasks(int day) {
        int d = (day >= 1 && day <= AD_TOTAL_THEME_DAYS) ? day : 1;
        List<ViewAllianceDuelTask> tasks = new ArrayList<ViewAllianceDuelTask>();
        String theme = AD_DAY_THEMES[d - 1];
        ViewAllianceDuelTask t1 = new ViewAllianceDuelTask();
        t1.id = Integer.valueOf(d * 10 + 1);
        t1.type = Integer.valueOf(1000 + d);
        t1.desc = theme + "：完成日常行动获得积分";
        t1.icon = "icon_AllianceDuel1";
        t1.jumpId = Integer.valueOf(d == 7 ? 114514 : 101);
        t1.score = Integer.valueOf(500);
        t1.target = Integer.valueOf(1);
        tasks.add(t1);

        ViewAllianceDuelTask t2 = new ViewAllianceDuelTask();
        t2.id = Integer.valueOf(d * 10 + 2);
        t2.type = Integer.valueOf(1010 + d);
        t2.desc = theme + "：消耗加速或进阶道具获得积分";
        t2.icon = "icon_AllianceDuel2";
        t2.jumpId = Integer.valueOf(d == 7 ? 114515 : 102);
        t2.score = Integer.valueOf(1200);
        t2.target = Integer.valueOf(1);
        tasks.add(t2);

        ViewAllianceDuelTask t3 = new ViewAllianceDuelTask();
        t3.id = Integer.valueOf(d * 10 + 3);
        t3.type = Integer.valueOf(1020 + d);
        t3.desc = theme + "：联盟协同作战与对战得分";
        t3.icon = "icon_AllianceDuel3";
        t3.jumpId = Integer.valueOf(114514);
        t3.score = Integer.valueOf(2500);
        t3.target = Integer.valueOf(1);
        tasks.add(t3);
        return tasks;
    }

    public ViewSuperCarnivalWarHospital toAllianceDuelHospitalView(AllianceDuelState s) {
        ViewSuperCarnivalWarHospital h = new ViewSuperCarnivalWarHospital();
        h.woundList = soldierMapToFlatList(s.woundMap);
        h.cureList = soldierMapToFlatList(s.cureMap);
        if (s.cureMap.isEmpty()) {
            h.timeLeft = 0L;
        } else {
            long rem = s.cureFinishTime - nowSec();
            h.timeLeft = rem > 0L ? rem : 0L;
        }
        return h;
    }

    public AllianceDuelResult queryAllianceDuelInfo(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            return res;
        }
    }

    public AllianceDuelResult queryAllianceDuelRank(UserInfo user, long actId, int type) {
        long aid = resolveAllianceDuelActId(actId);
        AllianceDuelState s;
        synchronized (lockFor(user.getId())) {
            s = loadOrCreateAllianceDuelState(user, aid);
        }
        AllianceIdentity myAlli = resolveUserAlliance(user);
        AllianceDuelResult res = new AllianceDuelResult();
        res.actId = aid;
        res.state = s;
        res.myAlliance = myAlli;
        res.queryRankType = type;

        List<RankRow> rows = new ArrayList<RankRow>();
        Set<Long> seenUids = new LinkedHashSet<Long>();
        try {
            List<Map<String, Object>> dbRows = queryRows(
                    "SELECT user_id, alliance_id, user_score, day_scores_json "
                            + "FROM doomsday_game1.user_alliance_duel WHERE act_id=? ORDER BY user_score DESC LIMIT 50",
                    aid);
            if (dbRows != null) {
                for (Map<String, Object> r : dbRows) {
                    long rUid = asLong(r.get("user_id"));
                    long sc;
                    if (type <= 0) {
                        sc = asLong(r.get("user_score"));
                    } else {
                        Map<Integer, Long> dm = parseIntLongMapJson(asStr(r.get("day_scores_json"), "{}"));
                        sc = dm.containsKey(type) ? dm.get(type).longValue() : 0L;
                    }
                    RankRow rr = new RankRow();
                    rr.uid = rUid;
                    rr.name = lookupUserName(rUid, rUid == user.getId() ? user.getName() : null);
                    rr.serverId = serverId();
                    rr.allianceId = asLong(r.get("alliance_id"));
                    rr.allianceShortName = (rr.allianceId == myAlli.allianceId) ? myAlli.shortName : "ALY";
                    rr.allianceFullName = (rr.allianceId == myAlli.allianceId) ? myAlli.name : ("Alliance#" + rr.allianceId);
                    rr.score = sc;
                    rows.add(rr);
                    seenUids.add(rUid);
                }
            }
        } catch (Throwable ignored) {
        }
        // Add simulated single-server rival/ally leaderboard competitors for rich UI display
        long[][] simBots = new long[][] {
                { 9901001L, s.enemyAllianceId, s.enemyServerId, type <= 0 ? 14500L : 2800L },
                { 9901002L, s.enemyAllianceId, s.enemyServerId, type <= 0 ? 10200L : 1900L },
                { 9901003L, myAlli.allianceId, serverId(), type <= 0 ? 8400L : 1400L },
                { 9901004L, s.enemyAllianceId, s.enemyServerId, type <= 0 ? 5600L : 900L }
        };
        String[] simNames = new String[] { "Vanguard_Prime", "Iron_Tactician", "Ally_Striker", "Shadow_Scout" };
        for (int i = 0; i < simBots.length; i++) {
            long botUid = simBots[i][0];
            if (!seenUids.contains(botUid)) {
                RankRow br = new RankRow();
                br.uid = botUid;
                br.name = simNames[i];
                br.allianceId = simBots[i][1];
                br.serverId = (int) simBots[i][2];
                boolean isEnemy = (br.allianceId == s.enemyAllianceId);
                br.allianceShortName = isEnemy ? s.enemyAllianceShort : myAlli.shortName;
                br.allianceFullName = isEnemy ? s.enemyAllianceName : myAlli.name;
                br.score = simBots[i][3];
                rows.add(br);
            }
        }
        Collections.sort(rows, new Comparator<RankRow>() {
            @Override
            public int compare(RankRow a, RankRow b) {
                if (b.score != a.score) return b.score > a.score ? 1 : -1;
                return Long.compare(a.uid, b.uid);
            }
        });
        int rankIdx = 1;
        for (RankRow rr : rows) {
            rr.rank = rankIdx++;
            if (rr.uid == user.getId()) {
                res.selfRank = rr;
            }
        }
        if (res.selfRank == null) {
            RankRow self = new RankRow();
            self.uid = user.getId();
            self.name = user.getName() != null ? user.getName() : ("Commander#" + user.getId());
            self.serverId = serverId();
            self.allianceId = myAlli.allianceId;
            self.allianceShortName = myAlli.shortName;
            self.allianceFullName = myAlli.name;
            self.rank = rows.size() + 1;
            self.score = type <= 0 ? s.userScore : getAllianceDuelDayUserScore(s, type);
            res.selfRank = self;
        }
        res.ranks = rows;
        return res;
    }

    public AllianceDuelResult claimAllianceDuelBox(UserInfo user, long actId, int stageType, int boxId) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (boxId < 1 || boxId > AD_BOX_THRESHOLDS.length) {
                res.ok = false;
                res.message = "无效的联盟对决宝箱 ID: " + boxId;
                return res;
            }
            int day = (stageType >= 1 && stageType <= AD_TOTAL_THEME_DAYS) ? stageType : getAllianceDuelActiveBoxDay(s);
            int bit = 1 << (boxId - 1);
            int mask = s.dayBoxMasks.containsKey(day) ? s.dayBoxMasks.get(day).intValue() : 0;
            if ((mask & bit) != 0) {
                res.ok = false;
                res.message = "该档宝箱已领取";
                return res;
            }
            long dayScore = getAllianceDuelDayUserScore(s, day);
            int threshold = AD_BOX_THRESHOLDS[boxId - 1];
            if (dayScore < threshold) {
                res.ok = false;
                res.message = "当日个人积分不足（需要 " + threshold + "，当前 " + dayScore + "）";
                return res;
            }
            List<Reward> rewards = buildAllianceDuelBoxRewards(boxId);
            safeGiveRewards(user, rewards);
            s.dayBoxMasks.put(day, Integer.valueOf(mask | bit));
            saveAllianceDuelState(s);
            res.grantedRewards = rewards;
            res.message = "成功领取联盟对决第 " + boxId + " 档宝箱";
            return res;
        }
    }

    public AllianceDuelResult adWarCrossJoin(UserInfo user, long actId, int x, int y, int targetServerId, boolean useMojo) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (useMojo) {
                String err = payItemOrMojo(user, 0, 0, 100, "联盟对决跨服迁城");
                if (err != null) {
                    res.ok = false;
                    res.message = err;
                    return res;
                }
            }
            s.crossJoined = true;
            s.crossX = x > 0 ? x : AD_DEFAULT_ENEMY_X;
            s.crossY = y > 0 ? y : AD_DEFAULT_ENEMY_Y;
            s.crossServerId = targetServerId > 0 ? targetServerId : s.enemyServerId;
            s.freeMoveTime = nowSec();
            // Grant cross-server battle participation score and generate realistic wounded soldiers for hospital loop
            int activeDay = getAllianceDuelActiveBoxDay(s);
            applyAllianceDuelScoreInternal(s, activeDay, 800L, true);
            saveAllianceDuelState(s);
            res.message = "已跨服进入对手战场并获得 +800 对决积分";
            return res;
        }
    }

    public AllianceDuelResult adWarCrossLeave(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            s.crossJoined = false;
            saveAllianceDuelState(s);
            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.message = "已安全撤回本服";
            return res;
        }
    }

    public AllianceDuelResult adWarHospitalHeal(UserInfo user, long actId, List<Integer> productionsList, boolean directComplete) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (!s.cureMap.isEmpty()) {
                res.ok = false;
                res.message = "跨服医院已有治疗队列，请先加速或收获";
                return res;
            }
            if (s.woundMap.isEmpty()) {
                res.ok = false;
                res.message = "跨服医院暂无伤兵需要治疗";
                return res;
            }
            Map<Integer, Integer> reqHeal = flatListToSoldierMap(productionsList);
            if (reqHeal.isEmpty()) {
                reqHeal = new LinkedHashMap<Integer, Integer>(s.woundMap);
            }
            Map<Integer, Integer> actualHeal = new LinkedHashMap<Integer, Integer>();
            for (Map.Entry<Integer, Integer> e : reqHeal.entrySet()) {
                int gid = e.getKey().intValue();
                int avail = s.woundMap.containsKey(gid) ? s.woundMap.get(gid).intValue() : 0;
                int take = Math.min(avail, e.getValue().intValue());
                if (take > 0) {
                    actualHeal.put(gid, take);
                    int left = avail - take;
                    if (left > 0) {
                        s.woundMap.put(gid, left);
                    } else {
                        s.woundMap.remove(gid);
                    }
                }
            }
            if (actualHeal.isEmpty()) {
                res.ok = false;
                res.message = "未找到对应的伤兵数量";
                return res;
            }
            if (directComplete) {
                String err = payItemOrMojo(user, 0, 0, AD_HEAL_DIRECT_MOJO, "联盟对决医院立即治疗");
                if (err != null) {
                    // Rollback wounds on failure
                    s.woundMap = mergeSoldierMaps(s.woundMap, actualHeal);
                    res.ok = false;
                    res.message = err;
                    return res;
                }
                s.cureMap.clear();
                s.cureFinishTime = 0L;
                applyAllianceDuelScoreInternal(s, getAllianceDuelActiveBoxDay(s), 300L, false);
                saveAllianceDuelState(s);
                res.message = "立即治愈 " + sumSoldierCount(actualHeal) + " 名跨服伤兵，获得 +300 对决积分";
                return res;
            }
            s.cureMap = actualHeal;
            s.cureFinishTime = nowSec() + AD_CURE_DURATION_SEC;
            saveAllianceDuelState(s);
            res.message = "已开始治疗 " + sumSoldierCount(actualHeal) + " 名跨服伤兵";
            return res;
        }
    }

    public AllianceDuelResult adWarHospitalSpeedup(UserInfo user, long actId, boolean useMojo,
                                                   int gid, int level, int count, List<Integer> speedUpItems) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (s.cureMap.isEmpty()) {
                res.ok = false;
                res.message = "当前没有正在治疗中的队列";
                return res;
            }
            int itemToPay = gid > 0 ? gid : ITEM_HEAL_SPEEDUP;
            int needCnt = count > 0 ? count : 1;
            if (speedUpItems != null && speedUpItems.size() >= 3 && speedUpItems.get(0) != null) {
                itemToPay = speedUpItems.get(0).intValue();
                needCnt = speedUpItems.get(2) != null && speedUpItems.get(2).intValue() > 0 ? speedUpItems.get(2).intValue() : 1;
            }
            String err = payItemOrMojo(user, useMojo ? 0 : itemToPay, useMojo ? 0 : needCnt, AD_SPEEDUP_MOJO, "联盟对决治疗加速");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            s.cureFinishTime = nowSec();
            saveAllianceDuelState(s);
            res.message = "治疗加速完成，可立即收获伤兵";
            return res;
        }
    }

    public AllianceDuelResult adWarHospitalHarvest(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (s.cureMap.isEmpty()) {
                res.ok = false;
                res.message = "跨服医院暂无待收获的伤兵";
                return res;
            }
            long remain = s.cureFinishTime - nowSec();
            if (remain > 0L) {
                res.ok = false;
                res.message = "治疗尚未完成，剩余 " + remain + " 秒";
                return res;
            }
            int harvested = sumSoldierCount(s.cureMap);
            s.cureMap.clear();
            s.cureFinishTime = 0L;
            applyAllianceDuelScoreInternal(s, getAllianceDuelActiveBoxDay(s), 200L, false);
            saveAllianceDuelState(s);
            res.message = "成功收获 " + harvested + " 名伤兵，获得 +200 对决积分";
            return res;
        }
    }

    public AllianceDuelResult claimAllianceDuelWeekReward(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            int status = computeAllianceDuelFinalRewardStatus(s);
            if (status == 3) {
                res.ok = false;
                res.message = "本周联盟对决结算奖励已领取";
                return res;
            }
            if (status == 0) {
                res.ok = false;
                res.message = "未达到每周结算奖励领取条件（需个人总积分 >= " + AD_WEEK_REWARD_MIN_SCORE + " 或进入展示期）";
                return res;
            }
            boolean isWin = (status == 1);
            List<Reward> rewards = buildAllianceDuelWeekRewards(isWin);
            safeGiveRewards(user, rewards);
            s.weekRewardClaimed = true;
            saveAllianceDuelState(s);
            res.grantedRewards = rewards;
            res.message = isWin ? "成功领取联盟对决胜利周结算大奖" : "成功领取联盟对决参与周结算奖励";
            return res;
        }
    }

    public AllianceDuelResult queryAllianceDuelMilestone(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            int day = getAllianceDuelActiveBoxDay(s);
            long curDayScore = getAllianceDuelDayUserScore(s, day);
            long prevScore = s.lastMilestoneScore;
            s.lastMilestoneScore = curDayScore;
            saveAllianceDuelState(s);

            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.oldMilestoneScore = prevScore;
            res.newMilestoneScore = curDayScore;
            return res;
        }
    }

    private void applyAllianceDuelScoreInternal(AllianceDuelState s, int day, long delta, boolean addWound) {
        int d = (day >= 1 && day <= AD_TOTAL_THEME_DAYS) ? day : 1;
        long dUser = getAllianceDuelDayUserScore(s, d) + delta;
        s.dayScores.put(d, Long.valueOf(dUser));
        s.userScore += delta;

        long dAlli = (s.dayAllianceScores.containsKey(d) ? s.dayAllianceScores.get(d).longValue() : 0L) + delta;
        s.dayAllianceScores.put(d, Long.valueOf(dAlli));
        s.allianceScore += delta;

        long dEnemy = s.dayEnemyScores.containsKey(d) ? s.dayEnemyScores.get(d).longValue() : AD_SIM_ENEMY_DAY_SCORES[d - 1];
        if (dEnemy <= 0L) {
            dEnemy = AD_SIM_ENEMY_DAY_SCORES[d - 1];
            s.dayEnemyScores.put(d, Long.valueOf(dEnemy));
        }
        if (dAlli >= dEnemy) {
            s.dayWinners.put(d, Long.valueOf(s.allianceId));
        } else {
            s.dayWinners.put(d, Long.valueOf(s.enemyAllianceId));
        }
        if (addWound) {
            int b = s.woundMap.containsKey(WARRIOR_BRAVE_LV1) ? s.woundMap.get(WARRIOR_BRAVE_LV1).intValue() : 0;
            int g = s.woundMap.containsKey(WARRIOR_GUNNER_LV1) ? s.woundMap.get(WARRIOR_GUNNER_LV1).intValue() : 0;
            s.woundMap.put(WARRIOR_BRAVE_LV1, Integer.valueOf(b + 80));
            s.woundMap.put(WARRIOR_GUNNER_LV1, Integer.valueOf(g + 50));
        }
    }

    // HTTP / GM helper: add points (and optional wounds) to AllianceDuel
    public AllianceDuelResult addAllianceDuelScore(UserInfo user, long actId, long delta, boolean addWound) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            if (delta <= 0L) {
                res.ok = false;
                res.message = "delta 必须大于 0";
                return res;
            }
            int day = getAllianceDuelActiveBoxDay(s);
            applyAllianceDuelScoreInternal(s, day, delta, addWound);
            saveAllianceDuelState(s);
            res.message = "联盟对决第 " + day + " 日积分 +" + delta;
            return res;
        }
    }

    // HTTP / GM helper: advance AllianceDuel day (1..7 -> 0 settlement show stage)
    public AllianceDuelResult advanceAllianceDuelDay(UserInfo user, long actId, Integer targetDay) {
        synchronized (lockFor(user.getId())) {
            AllianceDuelState s = loadOrCreateAllianceDuelState(user, actId);
            int cur = s.currentDay;
            if (cur >= 1 && cur <= AD_TOTAL_THEME_DAYS) {
                long myDay = s.dayAllianceScores.containsKey(cur) ? s.dayAllianceScores.get(cur).longValue() : 0L;
                long enDay = s.dayEnemyScores.containsKey(cur) ? s.dayEnemyScores.get(cur).longValue() : AD_SIM_ENEMY_DAY_SCORES[cur - 1];
                s.dayWinners.put(cur, Long.valueOf(myDay >= enDay ? s.allianceId : s.enemyAllianceId));
            }
            int nextDay;
            if (targetDay != null) {
                nextDay = Math.max(0, Math.min(AD_TOTAL_THEME_DAYS, targetDay.intValue()));
            } else {
                if (cur <= 0) {
                    nextDay = 1;
                } else if (cur >= AD_TOTAL_THEME_DAYS) {
                    nextDay = 0; // settlement show stage
                } else {
                    nextDay = cur + 1;
                }
            }
            s.currentDay = nextDay;
            if (nextDay >= 1 && nextDay <= AD_TOTAL_THEME_DAYS) {
                long en = s.dayEnemyScores.containsKey(nextDay) ? s.dayEnemyScores.get(nextDay).longValue() : 0L;
                if (en <= 0L) {
                    long sim = AD_SIM_ENEMY_DAY_SCORES[nextDay - 1];
                    s.dayEnemyScores.put(nextDay, Long.valueOf(sim));
                    s.enemyScore += sim;
                }
            }
            s.lastMilestoneScore = (nextDay >= 1) ? getAllianceDuelDayUserScore(s, nextDay) : s.userScore;
            saveAllianceDuelState(s);

            AllianceDuelResult res = new AllianceDuelResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.message = (nextDay == 0) ? "已进入联盟对决周结算展示期" : ("已推进至联盟对决第 " + nextDay + " 日");
            return res;
        }
    }

    public ViewAllianceDuelAlliBrief buildMyAlliBrief(AllianceIdentity myAlli, long winnerId) {
        ViewAllianceDuelAlliBrief b = new ViewAllianceDuelAlliBrief();
        b.id = Long.valueOf(myAlli.allianceId);
        b.name = myAlli.name;
        b.shortName = myAlli.shortName;
        b.flag = myAlli.flag;
        b.serverId = Integer.valueOf(myAlli.serverId);
        b.winnerAllianceId = Long.valueOf(winnerId);
        b.power = Long.valueOf(myAlli.power);
        b.memberCount = Integer.valueOf(myAlli.memberCount);
        b.rank = Integer.valueOf(1);
        return b;
    }

    public ViewAllianceDuelAlliBrief buildEnemyAlliBrief(AllianceDuelState s, long winnerId) {
        ViewAllianceDuelAlliBrief b = new ViewAllianceDuelAlliBrief();
        b.id = Long.valueOf(s.enemyAllianceId);
        b.name = s.enemyAllianceName;
        b.shortName = s.enemyAllianceShort;
        b.flag = "2,3,1";
        b.serverId = Integer.valueOf(s.enemyServerId);
        b.winnerAllianceId = Long.valueOf(winnerId);
        b.power = Long.valueOf(480000L);
        b.memberCount = Integer.valueOf(28);
        b.rank = Integer.valueOf(2);
        return b;
    }

    public Map<String, Object> packAllianceDuel(AllianceDuelResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) return m;
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        m.put("oldMilestoneScore", r.oldMilestoneScore);
        m.put("newMilestoneScore", r.newMilestoneScore);
        m.put("ranks", packRankRows(r.ranks));
        if (r.selfRank != null) {
            m.put("selfRank", packRankRow(r.selfRank));
        }
        if (r.state != null) {
            AllianceDuelState s = r.state;
            int boxDay = getAllianceDuelActiveBoxDay(s);
            m.put("currentDay", s.currentDay);
            m.put("activeBoxDay", boxDay);
            m.put("userScore", s.userScore);
            m.put("dayUserScore", getAllianceDuelDayUserScore(s, boxDay));
            m.put("allianceId", s.allianceId);
            m.put("allianceScore", s.allianceScore);
            m.put("myWins", countAllianceDuelWins(s, s.allianceId));
            m.put("enemyAllianceId", s.enemyAllianceId);
            m.put("enemyAllianceName", s.enemyAllianceName);
            m.put("enemyAllianceShort", s.enemyAllianceShort);
            m.put("enemyServerId", s.enemyServerId);
            m.put("enemyScore", s.enemyScore);
            m.put("enemyWins", countAllianceDuelWins(s, s.enemyAllianceId));
            m.put("winnerAllianceId", resolveAllianceDuelOverallWinner(s));
            m.put("finalShowRewardStatus", computeAllianceDuelFinalRewardStatus(s));
            m.put("weekRewardClaimed", s.weekRewardClaimed);
            m.put("crossJoined", s.crossJoined);
            m.put("crossX", s.crossX);
            m.put("crossY", s.crossY);
            m.put("crossServerId", s.crossServerId);

            // Hospital summary (pure plain Map, ZERO MessageBase)
            Map<String, Object> hosp = new LinkedHashMap<String, Object>();
            hosp.put("woundList", soldierMapToFlatList(s.woundMap));
            hosp.put("woundTotal", sumSoldierCount(s.woundMap));
            hosp.put("cureList", soldierMapToFlatList(s.cureMap));
            hosp.put("cureTotal", sumSoldierCount(s.cureMap));
            long tl = s.cureMap.isEmpty() ? 0L : Math.max(0L, s.cureFinishTime - nowSec());
            hosp.put("timeLeft", tl);
            m.put("hospital", hosp);

            // 9 boxes summary (pure plain Maps, ZERO MessageBase/Reward)
            List<Map<String, Object>> boxes = new ArrayList<Map<String, Object>>();
            long dayScore = getAllianceDuelDayUserScore(s, boxDay);
            int mask = s.dayBoxMasks.containsKey(boxDay) ? s.dayBoxMasks.get(boxDay).intValue() : 0;
            for (int i = 0; i < AD_BOX_THRESHOLDS.length; i++) {
                int bid = i + 1;
                boolean claimed = (mask & (1 << i)) != 0;
                int st = claimed ? 2 : (dayScore >= AD_BOX_THRESHOLDS[i] ? 1 : 0);
                Map<String, Object> bm = new LinkedHashMap<String, Object>();
                bm.put("id", bid);
                bm.put("score", AD_BOX_THRESHOLDS[i]);
                bm.put("goldValue", AD_BOX_GOLD_VALUES[i]);
                bm.put("status", st);
                bm.put("rewards", packRewards(buildAllianceDuelBoxRewards(bid)));
                boxes.add(bm);
            }
            m.put("boxes", boxes);

            // 7-day schedule summary
            List<Map<String, Object>> schedule = new ArrayList<Map<String, Object>>();
            for (int d = 1; d <= AD_TOTAL_THEME_DAYS; d++) {
                Map<String, Object> dm = new LinkedHashMap<String, Object>();
                dm.put("day", d);
                dm.put("theme", AD_DAY_THEMES[d - 1]);
                dm.put("userScore", getAllianceDuelDayUserScore(s, d));
                dm.put("allianceScore", s.dayAllianceScores.containsKey(d) ? s.dayAllianceScores.get(d).longValue() : 0L);
                dm.put("enemyScore", s.dayEnemyScores.containsKey(d) ? s.dayEnemyScores.get(d).longValue() : 0L);
                dm.put("winnerAllianceId", s.dayWinners.containsKey(d) ? s.dayWinners.get(d).longValue() : 0L);
                schedule.add(dm);
            }
            m.put("schedule", schedule);
        }
        return m;
    }

    // =========================================================================
    // MODULE 2: 3057 OccupiedWar (地格争夺, RPC 930145/930169/930174 + full state machine)
    // =========================================================================

    public static class OccupiedWarState {
        public long userId;
        public long actId;
        public long allianceId;
        public int seasonId = 1;
        public int roundId = 1;
        public int stageStatus = 4; // 4=Battling
        public long warId = 305700101L;
        public List<Integer> chooseTimeIdx = new ArrayList<Integer>(Collections.singletonList(0));
        public boolean chooseTimeSet;
        public boolean joined;
        public long alliNodeId = 9L;
        public int userLadderXp = 100;
        public int alliLadderXp = 100;
        public int prevUserLadderXp = 100;
        public int prevAlliLadderXp = 100;
        public int killScore;
        public int inspireScore;
        public int itemScore;
        public int airdropScore;
        public long terriScore;
        public List<Integer> occupiedNodes = new ArrayList<Integer>(Collections.singletonList(9));
        public Map<Long, Long> enemyScores = new LinkedHashMap<Long, Long>();
        public int inspireCount;
        public long coupons = 500L;
        public int payScore;
        public int stageRewardMask;
        public int payRewardMask;
        public List<Integer> airdropBought = new ArrayList<Integer>();
        public Map<Integer, Integer> shopBought = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> armyMap = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> woundMap = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> cureMap = new LinkedHashMap<Integer, Integer>();
        public long cureFinishTime;
        public JSONArray battleRecords = new JSONArray();
        public boolean settled;
    }

    public static class OccupiedWarResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId = DEFAULT_OCCUPIED_WAR_ACT_ID;
        public OccupiedWarState state;
        public AllianceIdentity myAlliance;
        public int alliRoundRank = 1;
        public int userRoundRank = 1;
        public boolean ladderProtected;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<RankRow> userRanks = new ArrayList<RankRow>();
        public RankRow selfUserRank;
    }

    private long resolveOccupiedWarActId(long actId) {
        return actId > 0L ? actId : DEFAULT_OCCUPIED_WAR_ACT_ID;
    }

    private OccupiedWarState loadOrCreateOccupiedWarState(UserInfo user, long actId) {
        long aid = resolveOccupiedWarActId(actId);
        long uid = user.getId();
        AllianceIdentity myAlli = resolveUserAlliance(user);
        List<Map<String, Object>> rows = queryRows(
                "SELECT * FROM doomsday_game1.user_occupied_war WHERE user_id=? AND act_id=? LIMIT 1",
                uid, aid);
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            OccupiedWarState s = new OccupiedWarState();
            s.userId = uid;
            s.actId = aid;
            s.allianceId = asLong(r.get("alliance_id"));
            if (s.allianceId <= 0L) s.allianceId = myAlli.allianceId;
            s.seasonId = Math.max(1, asInt(r.get("season_id")));
            s.roundId = Math.max(1, asInt(r.get("round_id")));
            s.stageStatus = asInt(r.get("stage_status"));
            if (s.stageStatus <= 0) s.stageStatus = 4;
            s.warId = asLong(r.get("war_id"));
            if (s.warId <= 0L) s.warId = aid * 100L + s.roundId;
            s.chooseTimeIdx = parseIntListJson(asStr(r.get("choose_time_idx"), "[0]"));
            s.chooseTimeSet = asBool(r.get("choose_time_set"));
            s.joined = asBool(r.get("joined"));
            s.alliNodeId = asLong(r.get("alli_node_id"));
            if (s.alliNodeId <= 0L) s.alliNodeId = 9L;
            s.userLadderXp = asInt(r.get("user_ladder_xp"));
            s.alliLadderXp = asInt(r.get("alli_ladder_xp"));
            s.prevUserLadderXp = asInt(r.get("prev_user_ladder_xp"));
            s.prevAlliLadderXp = asInt(r.get("prev_alli_ladder_xp"));
            s.killScore = asInt(r.get("kill_score"));
            s.inspireScore = asInt(r.get("inspire_score"));
            s.itemScore = asInt(r.get("item_score"));
            s.airdropScore = asInt(r.get("airdrop_score"));
            s.terriScore = asLong(r.get("terri_score"));
            s.occupiedNodes = parseIntListJson(asStr(r.get("occupied_nodes_json"), "[9]"));
            s.enemyScores = parseLongLongMapJson(asStr(r.get("enemy_scores_json"), "{}"));
            s.inspireCount = asInt(r.get("inspire_count"));
            s.coupons = asLong(r.get("coupons"));
            s.payScore = asInt(r.get("pay_score"));
            s.stageRewardMask = asInt(r.get("stage_reward_mask"));
            s.payRewardMask = asInt(r.get("pay_reward_mask"));
            s.airdropBought = parseIntListJson(asStr(r.get("airdrop_bought_json"), "[]"));
            s.shopBought = parseIntIntMapJson(asStr(r.get("shop_bought_json"), "{}"));
            s.armyMap = parseIntIntMapJson(asStr(r.get("army_json"), "{}"));
            s.woundMap = parseIntIntMapJson(asStr(r.get("wound_json"), "{}"));
            s.cureMap = parseIntIntMapJson(asStr(r.get("cure_json"), "{}"));
            s.cureFinishTime = asLong(r.get("cure_finish_time"));
            try {
                JSONArray rec = JSON.parseArray(asStr(r.get("battle_records_json"), "[]"));
                s.battleRecords = rec != null ? rec : new JSONArray();
            } catch (Exception ignored) {
                s.battleRecords = new JSONArray();
            }
            s.settled = asBool(r.get("settled"));
            ensureOccupiedWarDefaults(s);
            autoFinishOccupiedCureIfReady(s);
            return s;
        }
        OccupiedWarState s = new OccupiedWarState();
        s.userId = uid;
        s.actId = aid;
        s.allianceId = myAlli.allianceId;
        s.warId = aid * 100L + 1L;
        s.armyMap = defaultBattleArmy();
        ensureOccupiedWarDefaults(s);
        saveOccupiedWarState(s);
        return s;
    }

    private void ensureOccupiedWarDefaults(OccupiedWarState s) {
        if (s.armyMap.isEmpty()) {
            s.armyMap = defaultBattleArmy();
        }
        if (s.occupiedNodes.isEmpty()) {
            s.occupiedNodes.add(Integer.valueOf((int) s.alliNodeId));
        }
        for (int i = 0; i < OW_SIM_RIVAL_ALLI_IDS.length; i++) {
            long rid = OW_SIM_RIVAL_ALLI_IDS[i];
            if (!s.enemyScores.containsKey(rid)) {
                s.enemyScores.put(rid, Long.valueOf(OW_SIM_RIVAL_BASE_SCORES[i]));
            }
        }
    }

    private void autoFinishOccupiedCureIfReady(OccupiedWarState s) {
        if (!s.cureMap.isEmpty() && s.cureFinishTime > 0L && nowSec() >= s.cureFinishTime) {
            s.armyMap = mergeSoldierMaps(s.armyMap, s.cureMap);
            s.cureMap.clear();
            s.cureFinishTime = 0L;
        }
    }

    private void saveOccupiedWarState(OccupiedWarState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_occupied_war ("
                        + "user_id, act_id, alliance_id, season_id, round_id, stage_status, war_id, "
                        + "choose_time_idx, choose_time_set, joined, alli_node_id, "
                        + "user_ladder_xp, alli_ladder_xp, prev_user_ladder_xp, prev_alli_ladder_xp, "
                        + "kill_score, inspire_score, item_score, airdrop_score, terri_score, "
                        + "occupied_nodes_json, enemy_scores_json, inspire_count, coupons, pay_score, "
                        + "stage_reward_mask, pay_reward_mask, airdrop_bought_json, shop_bought_json, "
                        + "army_json, wound_json, cure_json, cure_finish_time, battle_records_json, settled"
                        + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "alliance_id=VALUES(alliance_id), season_id=VALUES(season_id), round_id=VALUES(round_id), "
                        + "stage_status=VALUES(stage_status), war_id=VALUES(war_id), "
                        + "choose_time_idx=VALUES(choose_time_idx), choose_time_set=VALUES(choose_time_set), "
                        + "joined=VALUES(joined), alli_node_id=VALUES(alli_node_id), "
                        + "user_ladder_xp=VALUES(user_ladder_xp), alli_ladder_xp=VALUES(alli_ladder_xp), "
                        + "prev_user_ladder_xp=VALUES(prev_user_ladder_xp), prev_alli_ladder_xp=VALUES(prev_alli_ladder_xp), "
                        + "kill_score=VALUES(kill_score), inspire_score=VALUES(inspire_score), "
                        + "item_score=VALUES(item_score), airdrop_score=VALUES(airdrop_score), "
                        + "terri_score=VALUES(terri_score), occupied_nodes_json=VALUES(occupied_nodes_json), "
                        + "enemy_scores_json=VALUES(enemy_scores_json), inspire_count=VALUES(inspire_count), "
                        + "coupons=VALUES(coupons), pay_score=VALUES(pay_score), "
                        + "stage_reward_mask=VALUES(stage_reward_mask), pay_reward_mask=VALUES(pay_reward_mask), "
                        + "airdrop_bought_json=VALUES(airdrop_bought_json), shop_bought_json=VALUES(shop_bought_json), "
                        + "army_json=VALUES(army_json), wound_json=VALUES(wound_json), cure_json=VALUES(cure_json), "
                        + "cure_finish_time=VALUES(cure_finish_time), battle_records_json=VALUES(battle_records_json), "
                        + "settled=VALUES(settled)",
                s.userId, s.actId, s.allianceId, s.seasonId, s.roundId, s.stageStatus, s.warId,
                JSON.toJSONString(s.chooseTimeIdx), s.chooseTimeSet ? 1 : 0, s.joined ? 1 : 0, s.alliNodeId,
                s.userLadderXp, s.alliLadderXp, s.prevUserLadderXp, s.prevAlliLadderXp,
                s.killScore, s.inspireScore, s.itemScore, s.airdropScore, s.terriScore,
                JSON.toJSONString(s.occupiedNodes), toKeyMapJson(s.enemyScores), s.inspireCount, s.coupons, s.payScore,
                s.stageRewardMask, s.payRewardMask, JSON.toJSONString(s.airdropBought), toKeyMapJson(s.shopBought),
                toKeyMapJson(s.armyMap), toKeyMapJson(s.woundMap), toKeyMapJson(s.cureMap), s.cureFinishTime,
                s.battleRecords != null ? s.battleRecords.toJSONString() : "[]", s.settled ? 1 : 0);
    }

    public int getOccupiedTotalPersonalScore(OccupiedWarState s) {
        return s.killScore + s.inspireScore + s.itemScore + s.airdropScore;
    }

    public List<Reward> buildOccupiedStageRewards(int tierIdx) {
        switch (tierIdx) {
            case 1: return Arrays.asList(new Reward(ITEM_OCCUPIED_COIN, 0, 100), new Reward(ITEM_RESOURCE_BOX, 0, 2));
            case 2: return Arrays.asList(new Reward(ITEM_OCCUPIED_COIN, 0, 150), new Reward(ITEM_SPEEDUP_5M, 1, 2));
            case 3: return Arrays.asList(new Reward(ITEM_OCCUPIED_COIN, 0, 200), new Reward(ITEM_HERO_EXP, 1, 2));
            case 4: return Arrays.asList(new Reward(ITEM_OCCUPIED_COIN, 0, 300), new Reward(ITEM_ORE_BOX, 2, 2));
            case 5: return Arrays.asList(new Reward(ITEM_OCCUPIED_COIN, 0, 400), new Reward(ITEM_RECRUIT_HIGH, 0, 2));
            default: return Arrays.asList(new Reward(ITEM_OCCUPIED_COIN, 0, 600), new Reward(ITEM_GOLD_MAGIC_BOX, 1, 2));
        }
    }

    public List<Reward> buildOccupiedPayRewards(int stage) {
        switch (stage) {
            case 1: return Arrays.asList(new Reward(ITEM_SPEEDUP_5M, 0, 3), new Reward(ITEM_RESOURCE_BOX, 0, 2));
            case 2: return Arrays.asList(new Reward(ITEM_HEAL_SPEEDUP, 1, 2), new Reward(ITEM_OCCUPIED_COIN, 0, 150));
            case 3: return Arrays.asList(new Reward(ITEM_PERIPHERAL_BOX, 1, 2), new Reward(ITEM_RECRUIT_NORMAL, 0, 3));
            case 4: return Arrays.asList(new Reward(ITEM_TITAN_ALLOY, 0, 2), new Reward(ITEM_BLUEPRINT_A, 0, 2));
            default: return Arrays.asList(new Reward(ITEM_GOLD_MAGIC_BOX, 2, 1), new Reward(ITEM_BLUEPRINT_S, 0, 2));
        }
    }

    public List<Reward> buildOccupiedAirdropRewards(int idx) {
        if (idx == 1) {
            return Arrays.asList(new Reward(ITEM_RESOURCE_BOX, 1, 2), new Reward(ITEM_HEAL_SPEEDUP, 0, 3));
        }
        if (idx == 2) {
            return Arrays.asList(new Reward(ITEM_SPEEDUP_5M, 1, 3), new Reward(ITEM_ORE_BOX, 2, 2));
        }
        return Arrays.asList(new Reward(ITEM_TITAN_ALLOY, 0, 2), new Reward(ITEM_RECRUIT_HIGH, 0, 2));
    }

    public List<ViewSWAirdrop> buildOccupiedAirdropViews(OccupiedWarState s) {
        List<ViewSWAirdrop> list = new ArrayList<ViewSWAirdrop>();
        int[] gids = new int[] { 503447554, 503447555, 503447556 };
        int[] origPrices = new int[] { 100, 200, 400 };
        int[] prices = new int[] { 0, 100, 200 };
        int[] discounts = new int[] { 0, 50, 50 };
        for (int i = 0; i < 3; i++) {
            int idx = i + 1;
            ViewSWAirdrop v = new ViewSWAirdrop();
            v.id = Long.valueOf(s.warId * 10L + idx);
            v.gid = Integer.valueOf(gids[i]);
            v.level = Integer.valueOf(0);
            v.originPrice = Integer.valueOf(origPrices[i]);
            v.discount = Integer.valueOf(discounts[i]);
            v.price = Integer.valueOf(prices[i]);
            v.idx = Integer.valueOf(idx);
            v.status = Integer.valueOf(s.airdropBought.contains(Integer.valueOf(idx)) ? 1 : 0);
            v.effect = Arrays.asList(1001, 100 * idx);
            v.stage = Integer.valueOf(idx);
            list.add(v);
        }
        return list;
    }

    public boolean hasOccupiedStageRewardTip(OccupiedWarState s) {
        int total = getOccupiedTotalPersonalScore(s);
        for (int i = 0; i < OW_STAGE_THRESHOLDS.length; i++) {
            if ((s.stageRewardMask & (1 << i)) == 0 && total >= OW_STAGE_THRESHOLDS[i]) {
                return true;
            }
        }
        return false;
    }

    public boolean isOccupiedAllStageRewardsClaimed(OccupiedWarState s) {
        int fullMask = (1 << OW_STAGE_THRESHOLDS.length) - 1;
        return (s.stageRewardMask & fullMask) == fullMask;
    }

    public int computeOccupiedAllianceRoundRank(OccupiedWarState s) {
        int rank = 1;
        for (Long rivalScore : s.enemyScores.values()) {
            if (rivalScore != null && rivalScore.longValue() > s.terriScore) {
                rank++;
            }
        }
        return rank;
    }

    public ViewSWUpdateUserData toOccupiedUpdateUserDataView(OccupiedWarState s, int userRankIdx) {
        ViewSWUpdateUserData v = new ViewSWUpdateUserData();
        Map<Integer, Integer> allArmy = mergeSoldierMaps(mergeSoldierMaps(s.armyMap, s.woundMap), s.cureMap);
        v.allArmy = soldierMapToFlatList(allArmy);
        v.army = soldierMapToFlatList(s.armyMap);
        v.wounded = soldierMapToFlatList(s.woundMap);
        v.treatment = soldierMapToFlatList(s.cureMap);
        long rem = s.cureMap.isEmpty() ? 0L : Math.max(0L, s.cureFinishTime - nowSec());
        v.treatmentTime = Integer.valueOf((int) rem);
        v.battleLeftTime = Integer.valueOf(s.settled ? 0 : 1800);
        int personal = getOccupiedTotalPersonalScore(s);
        v.personalScore = Integer.valueOf(personal);
        v.teamScore = Integer.valueOf((int) Math.min(Integer.MAX_VALUE, s.terriScore));
        v.killScore = Integer.valueOf(s.killScore);
        v.coupons = Long.valueOf(s.coupons);
        v.itemBuffs = new ArrayList<Integer>();
        v.attackBuffs = new ArrayList<Integer>();
        v.taskNum = Integer.valueOf(Integer.bitCount(s.stageRewardMask));
        v.titanStates = new ArrayList<com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitanState>();
        v.fighterStates = new ArrayList<com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterState>();
        v.score = Long.valueOf(s.terriScore);
        v.curValue = Long.valueOf(personal);
        v.targetValue = Long.valueOf(OW_STAGE_THRESHOLDS[OW_STAGE_THRESHOLDS.length - 1]);
        v.airdrops = buildOccupiedAirdropViews(s);
        v.inspireAddTroopLimit = Integer.valueOf(s.inspireCount * OW_INSPIRE_TROOP_STEP);
        v.inspireCount = Integer.valueOf(s.inspireCount);
        v.rankIndex = Integer.valueOf(userRankIdx > 0 ? userRankIdx : 1);
        v.userStageRewardTip = Boolean.valueOf(hasOccupiedStageRewardTip(s));
        v.userStageRewardFinished = Boolean.valueOf(isOccupiedAllStageRewardsClaimed(s));
        return v;
    }

    public List<ViewAlliance> toOccupiedTerriScoreAlliViews(OccupiedWarState s, AllianceIdentity myAlli) {
        List<ViewAlliance> list = new ArrayList<ViewAlliance>();
        ViewAlliance mine = new ViewAlliance();
        mine.id = myAlli.allianceId;
        mine.name = myAlli.name;
        mine.shortName = myAlli.shortName;
        mine.flag = myAlli.flag;
        mine.serverId = Integer.valueOf(myAlli.serverId);
        mine.commnRankScore = Long.valueOf(s.terriScore);
        mine.swLadderXp = Integer.valueOf(s.alliLadderXp);
        list.add(mine);

        for (int i = 0; i < OW_SIM_RIVAL_ALLI_IDS.length; i++) {
            long rid = OW_SIM_RIVAL_ALLI_IDS[i];
            ViewAlliance va = new ViewAlliance();
            va.id = rid;
            va.name = OW_SIM_RIVAL_NAMES[i];
            va.shortName = OW_SIM_RIVAL_SHORTS[i];
            va.flag = ((i % 6) + 1) + "," + (((i + 1) % 6) + 1) + "," + ((i % 8) + 1);
            va.serverId = Integer.valueOf(9002 + i);
            long sc = s.enemyScores.containsKey(rid) ? s.enemyScores.get(rid).longValue() : OW_SIM_RIVAL_BASE_SCORES[i];
            va.commnRankScore = Long.valueOf(sc);
            va.swLadderXp = Integer.valueOf(100 + (5 - i) * 35);
            list.add(va);
        }
        Collections.sort(list, new Comparator<ViewAlliance>() {
            @Override
            public int compare(ViewAlliance a, ViewAlliance b) {
                long sa = a.commnRankScore != null ? a.commnRankScore.longValue() : 0L;
                long sb = b.commnRankScore != null ? b.commnRankScore.longValue() : 0L;
                return Long.compare(sb, sa);
            }
        });
        int rank = 1;
        for (ViewAlliance va : list) {
            va.commonRankIndex = Integer.valueOf(rank++);
        }
        return list;
    }

    public OccupiedWarResult queryOccupiedWarInfo(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.alliRoundRank = computeOccupiedAllianceRoundRank(s);
            res.userRoundRank = 1;
            return res;
        }
    }

    public OccupiedWarResult chooseOccupiedWarTime(UserInfo user, long actId, List<Integer> timeIdx) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            List<Integer> chosen = new ArrayList<Integer>();
            if (timeIdx != null && !timeIdx.isEmpty()) {
                for (Integer idx : timeIdx) {
                    if (idx != null && idx.intValue() >= 0 && idx.intValue() <= 5) {
                        chosen.add(idx);
                    }
                }
            }
            if (chosen.isEmpty()) {
                chosen.add(Integer.valueOf(0));
            }
            s.chooseTimeIdx = chosen;
            s.chooseTimeSet = true;
            saveOccupiedWarState(s);

            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.alliRoundRank = computeOccupiedAllianceRoundRank(s);
            res.message = "已成功报名设置地格争夺战时间段";
            return res;
        }
    }

    public OccupiedWarResult joinOccupiedWar(UserInfo user, long actId, List<Integer> soldiers) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            Map<Integer, Integer> sent = flatListToSoldierMap(soldiers);
            if (!sent.isEmpty()) {
                s.armyMap = sent;
            } else if (s.armyMap.isEmpty()) {
                s.armyMap = defaultBattleArmy();
            }
            s.joined = true;
            s.stageStatus = 4; // Battling
            s.settled = false;
            saveOccupiedWarState(s);

            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.alliRoundRank = computeOccupiedAllianceRoundRank(s);
            res.message = "已进入地格争夺单服模拟战场";
            return res;
        }
    }

    public OccupiedWarResult occupyOccupiedWarNode(UserInfo user, long actId, int nodeId) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            int nid = (nodeId >= 1 && nodeId <= 54) ? nodeId : (10 + (s.occupiedNodes.size() % 40));
            if (!s.joined) {
                s.joined = true;
                s.stageStatus = 4;
                s.settled = false;
            }
            int nodeLevel = 1 + (nid % 5);
            long addTerri = 300L + nodeLevel * 100L;
            int addKill = 250 + nodeLevel * 50;
            if (!s.occupiedNodes.contains(Integer.valueOf(nid))) {
                s.occupiedNodes.add(Integer.valueOf(nid));
            }
            s.terriScore += addTerri;
            s.killScore += addKill;
            s.coupons += 120L;
            s.payScore += 50;
            // Small battle casualties for hospital loop
            int curWound = s.woundMap.containsKey(WARRIOR_BRAVE_LV1) ? s.woundMap.get(WARRIOR_BRAVE_LV1).intValue() : 0;
            s.woundMap.put(WARRIOR_BRAVE_LV1, Integer.valueOf(curWound + 40));
            // Simulate rival alliances slowly competing
            for (int i = 0; i < OW_SIM_RIVAL_ALLI_IDS.length; i++) {
                long rid = OW_SIM_RIVAL_ALLI_IDS[i];
                long prev = s.enemyScores.containsKey(rid) ? s.enemyScores.get(rid).longValue() : OW_SIM_RIVAL_BASE_SCORES[i];
                s.enemyScores.put(rid, Long.valueOf(prev + 40L * (5 - i)));
            }
            saveOccupiedWarState(s);

            res.alliRoundRank = computeOccupiedAllianceRoundRank(s);
            res.message = "成功攻占地格节点 #" + nid + "（领地分 +" + addTerri + "，击杀分 +" + addKill + "，礼券 +120）";
            return res;
        }
    }

    public OccupiedWarResult inspireOccupiedWar(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (s.inspireCount >= OW_MAX_INSPIRE) {
                res.ok = false;
                res.message = "地格鼓舞已达上限（" + OW_MAX_INSPIRE + "级）";
                return res;
            }
            if (s.coupons >= OW_INSPIRE_COUPON_COST) {
                s.coupons -= OW_INSPIRE_COUPON_COST;
            } else {
                String err = payItemOrMojo(user, 0, 0, OW_INSPIRE_MOJO_FALLBACK, "地格争夺战场鼓舞");
                if (err != null) {
                    res.ok = false;
                    res.message = err;
                    return res;
                }
            }
            s.inspireCount++;
            s.inspireScore += 200;
            saveOccupiedWarState(s);

            res.alliRoundRank = computeOccupiedAllianceRoundRank(s);
            res.message = "战场鼓舞成功，当前鼓舞 " + s.inspireCount + " 级，鼓舞分 +200";
            return res;
        }
    }

    public OccupiedWarResult buyOccupiedWarShopItem(UserInfo user, long actId, int gid, int count) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            int cnt = Math.max(1, Math.min(10, count));
            int itemGid = gid > 0 ? gid : ITEM_HEAL_SPEEDUP;
            long couponCost = 60L * cnt;
            if (s.coupons >= couponCost) {
                s.coupons -= couponCost;
            } else {
                String err = payItemOrMojo(user, 0, 0, 20 * cnt, "地格争夺战备商店购买");
                if (err != null) {
                    res.ok = false;
                    res.message = err;
                    return res;
                }
            }
            int prev = s.shopBought.containsKey(itemGid) ? s.shopBought.get(itemGid).intValue() : 0;
            s.shopBought.put(itemGid, Integer.valueOf(prev + cnt));
            s.itemScore += 150 * cnt;
            List<Reward> rewards = Collections.singletonList(new Reward(
                    isItemRegistered(itemGid) ? itemGid : ITEM_HEAL_SPEEDUP, 0, cnt));
            safeGiveRewards(user, rewards);
            saveOccupiedWarState(s);

            res.grantedRewards = rewards;
            res.alliRoundRank = computeOccupiedAllianceRoundRank(s);
            res.message = "成功购买地格战备道具 x" + cnt + "，道具分 +" + (150 * cnt);
            return res;
        }
    }

    public OccupiedWarResult buyOccupiedWarAirdrop(UserInfo user, long actId, int idx) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            int slot = (idx >= 1 && idx <= 3) ? idx : 1;
            if (s.airdropBought.contains(Integer.valueOf(slot))) {
                res.ok = false;
                res.message = "第 " + slot + " 档空投补给已领取/购买";
                return res;
            }
            long cost = (slot == 1) ? 0L : (slot == 2 ? 100L : 200L);
            if (cost > 0L) {
                if (s.coupons >= cost) {
                    s.coupons -= cost;
                } else {
                    String err = payItemOrMojo(user, 0, 0, (int) (cost / 2), "购买地格空投补给");
                    if (err != null) {
                        res.ok = false;
                        res.message = err;
                        return res;
                    }
                }
            }
            s.airdropBought.add(Integer.valueOf(slot));
            s.airdropScore += 300;
            List<Reward> rewards = buildOccupiedAirdropRewards(slot);
            safeGiveRewards(user, rewards);
            saveOccupiedWarState(s);

            res.grantedRewards = rewards;
            res.alliRoundRank = computeOccupiedAllianceRoundRank(s);
            res.message = "成功领取第 " + slot + " 档空投补给，空投分 +300";
            return res;
        }
    }

    public OccupiedWarResult healOccupiedWarHospital(UserInfo user, long actId, List<Integer> soldiers, boolean directComplete) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (s.woundMap.isEmpty()) {
                res.ok = false;
                res.message = "地格战场医院暂无伤兵";
                return res;
            }
            Map<Integer, Integer> req = flatListToSoldierMap(soldiers);
            if (req.isEmpty()) {
                req = new LinkedHashMap<Integer, Integer>(s.woundMap);
            }
            Map<Integer, Integer> healed = new LinkedHashMap<Integer, Integer>();
            for (Map.Entry<Integer, Integer> e : req.entrySet()) {
                int gid = e.getKey().intValue();
                int avail = s.woundMap.containsKey(gid) ? s.woundMap.get(gid).intValue() : 0;
                int take = Math.min(avail, e.getValue().intValue());
                if (take > 0) {
                    healed.put(gid, take);
                    int left = avail - take;
                    if (left > 0) s.woundMap.put(gid, left);
                    else s.woundMap.remove(gid);
                }
            }
            if (healed.isEmpty()) {
                res.ok = false;
                res.message = "未找到待治疗伤兵";
                return res;
            }
            if (directComplete) {
                s.armyMap = mergeSoldierMaps(s.armyMap, healed);
                s.cureMap.clear();
                s.cureFinishTime = 0L;
                saveOccupiedWarState(s);
                res.message = "立即治愈 " + sumSoldierCount(healed) + " 名地格战场伤兵";
                return res;
            }
            s.cureMap = mergeSoldierMaps(s.cureMap, healed);
            s.cureFinishTime = nowSec() + OW_CURE_DURATION_SEC;
            saveOccupiedWarState(s);
            res.message = "已开始治疗 " + sumSoldierCount(healed) + " 名地格战场伤兵";
            return res;
        }
    }

    public OccupiedWarResult claimOccupiedWarStageReward(UserInfo user, long actId, int tierIdx) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (tierIdx < 1 || tierIdx > OW_STAGE_THRESHOLDS.length) {
                res.ok = false;
                res.message = "无效的地格阶段奖励档位: " + tierIdx;
                return res;
            }
            int bit = 1 << (tierIdx - 1);
            if ((s.stageRewardMask & bit) != 0) {
                res.ok = false;
                res.message = "该阶段奖励已领取";
                return res;
            }
            int personal = getOccupiedTotalPersonalScore(s);
            int need = OW_STAGE_THRESHOLDS[tierIdx - 1];
            if (personal < need) {
                res.ok = false;
                res.message = "个人积分不足（需要 " + need + "，当前 " + personal + "）";
                return res;
            }
            List<Reward> rewards = buildOccupiedStageRewards(tierIdx);
            safeGiveRewards(user, rewards);
            s.stageRewardMask |= bit;
            s.coupons += 100L;
            saveOccupiedWarState(s);

            res.grantedRewards = rewards;
            res.alliRoundRank = computeOccupiedAllianceRoundRank(s);
            res.message = "成功领取地格争夺第 " + tierIdx + " 档个人阶段奖励";
            return res;
        }
    }

    public OccupiedWarResult claimOccupiedWarPayReward(UserInfo user, long actId, int stage) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);

            if (stage < 1 || stage > OW_PAY_THRESHOLDS.length) {
                res.ok = false;
                res.message = "无效的战备进度奖励档位: " + stage;
                return res;
            }
            int bit = 1 << (stage - 1);
            if ((s.payRewardMask & bit) != 0) {
                res.ok = false;
                res.message = "该战备进度奖励已领取";
                return res;
            }
            int need = OW_PAY_THRESHOLDS[stage - 1];
            if (s.payScore < need) {
                res.ok = false;
                res.message = "战备进度积分不足（需要 " + need + "，当前 " + s.payScore + "）";
                return res;
            }
            List<Reward> rewards = buildOccupiedPayRewards(stage);
            safeGiveRewards(user, rewards);
            s.payRewardMask |= bit;
            saveOccupiedWarState(s);

            res.grantedRewards = rewards;
            res.alliRoundRank = computeOccupiedAllianceRoundRank(s);
            res.message = "成功领取地格争夺第 " + stage + " 档战备进度奖励";
            return res;
        }
    }

    public OccupiedWarResult settleOccupiedWarRound(UserInfo user, long actId, boolean advanceRound) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            AllianceIdentity myAlli = resolveUserAlliance(user);
            int alliRank = computeOccupiedAllianceRoundRank(s);
            int personal = getOccupiedTotalPersonalScore(s);
            int userRank = personal >= 2000 ? 1 : (personal >= 1000 ? 2 : 3);

            if (!s.settled) {
                s.prevAlliLadderXp = s.alliLadderXp;
                s.prevUserLadderXp = s.userLadderXp;
                int alliGain = Math.max(20, (7 - alliRank) * 25);
                int userGain = Math.max(15, (personal / 40) + (4 - userRank) * 15);
                s.alliLadderXp += alliGain;
                s.userLadderXp += userGain;
                s.settled = true;
                s.stageStatus = 5; // RoundEnd

                JSONObject rec = new JSONObject();
                rec.put("warId", s.warId);
                rec.put("seasonId", s.seasonId);
                rec.put("roundId", s.roundId);
                rec.put("alliRank", alliRank);
                rec.put("terriScore", s.terriScore);
                rec.put("personalScore", personal);
                rec.put("alliLadderXp", s.alliLadderXp);
                rec.put("userLadderXp", s.userLadderXp);
                rec.put("time", nowSec());
                s.battleRecords.add(0, rec);
                while (s.battleRecords.size() > OW_MAX_RECORDS) {
                    s.battleRecords.remove(s.battleRecords.size() - 1);
                }
            }
            if (advanceRound) {
                s.roundId = (s.roundId >= OW_MAX_ROUNDS) ? 1 : (s.roundId + 1);
                if (s.roundId == 1) {
                    s.seasonId++;
                }
                s.warId = s.actId * 100L + s.roundId;
                s.stageStatus = 4;
                s.settled = false;
                s.terriScore = 0L;
                s.occupiedNodes.clear();
                s.occupiedNodes.add(Integer.valueOf((int) s.alliNodeId));
                s.airdropBought.clear();
                for (int i = 0; i < OW_SIM_RIVAL_ALLI_IDS.length; i++) {
                    s.enemyScores.put(OW_SIM_RIVAL_ALLI_IDS[i], Long.valueOf(OW_SIM_RIVAL_BASE_SCORES[i]));
                }
            }
            saveOccupiedWarState(s);

            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = myAlli;
            res.alliRoundRank = alliRank;
            res.userRoundRank = userRank;
            res.ladderProtected = (alliRank > 3);
            res.message = advanceRound ? ("已结算并开启第 " + s.roundId + " 轮地格争夺") : "地格争夺本轮结算完成";
            return res;
        }
    }

    public OccupiedWarResult leaveOccupiedWar(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            OccupiedWarState s = loadOrCreateOccupiedWarState(user, actId);
            s.joined = false;
            saveOccupiedWarState(s);
            OccupiedWarResult res = new OccupiedWarResult();
            res.actId = s.actId;
            res.state = s;
            res.myAlliance = resolveUserAlliance(user);
            res.alliRoundRank = computeOccupiedAllianceRoundRank(s);
            res.message = "已离开地格争夺战场";
            return res;
        }
    }

    public OccupiedWarResult queryOccupiedWarRank(UserInfo user, long actId) {
        long aid = resolveOccupiedWarActId(actId);
        OccupiedWarState s;
        synchronized (lockFor(user.getId())) {
            s = loadOrCreateOccupiedWarState(user, aid);
        }
        AllianceIdentity myAlli = resolveUserAlliance(user);
        OccupiedWarResult res = new OccupiedWarResult();
        res.actId = aid;
        res.state = s;
        res.myAlliance = myAlli;
        res.alliRoundRank = computeOccupiedAllianceRoundRank(s);

        List<RankRow> rows = new ArrayList<RankRow>();
        Set<Long> seen = new LinkedHashSet<Long>();
        try {
            List<Map<String, Object>> dbRows = queryRows(
                    "SELECT user_id, alliance_id, user_ladder_xp, kill_score, inspire_score, item_score, airdrop_score "
                            + "FROM doomsday_game1.user_occupied_war WHERE act_id=? ORDER BY user_ladder_xp DESC LIMIT 50",
                    aid);
            if (dbRows != null) {
                for (Map<String, Object> r : dbRows) {
                    long rUid = asLong(r.get("user_id"));
                    long sc = asLong(r.get("user_ladder_xp"))
                            + asLong(r.get("kill_score")) + asLong(r.get("inspire_score"))
                            + asLong(r.get("item_score")) + asLong(r.get("airdrop_score"));
                    RankRow rr = new RankRow();
                    rr.uid = rUid;
                    rr.name = lookupUserName(rUid, rUid == user.getId() ? user.getName() : null);
                    rr.serverId = serverId();
                    rr.allianceId = asLong(r.get("alliance_id"));
                    rr.allianceShortName = (rr.allianceId == myAlli.allianceId) ? myAlli.shortName : "ALY";
                    rr.allianceFullName = (rr.allianceId == myAlli.allianceId) ? myAlli.name : ("Alliance#" + rr.allianceId);
                    rr.score = sc;
                    rows.add(rr);
                    seen.add(rUid);
                }
            }
        } catch (Throwable ignored) {
        }
        long[] botUids = new long[] { 9802001L, 9802002L, 9802003L };
        String[] botNames = new String[] { "Hex_Commander", "Grid_Marshal", "Bastion_Ace" };
        long[] botScores = new long[] { 2400L, 1750L, 1200L };
        for (int i = 0; i < botUids.length; i++) {
            if (!seen.contains(botUids[i])) {
                RankRow br = new RankRow();
                br.uid = botUids[i];
                br.name = botNames[i];
                br.serverId = 9002 + i;
                br.allianceId = OW_SIM_RIVAL_ALLI_IDS[i];
                br.allianceShortName = OW_SIM_RIVAL_SHORTS[i];
                br.allianceFullName = OW_SIM_RIVAL_NAMES[i];
                br.score = botScores[i];
                rows.add(br);
            }
        }
        Collections.sort(rows, new Comparator<RankRow>() {
            @Override
            public int compare(RankRow a, RankRow b) {
                if (b.score != a.score) return b.score > a.score ? 1 : -1;
                return Long.compare(a.uid, b.uid);
            }
        });
        int rk = 1;
        for (RankRow rr : rows) {
            rr.rank = rk++;
            if (rr.uid == user.getId()) {
                res.selfUserRank = rr;
                res.userRoundRank = rr.rank;
            }
        }
        res.userRanks = rows;
        return res;
    }

    public Map<String, Object> packOccupiedWar(OccupiedWarResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) return m;
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("alliRoundRank", r.alliRoundRank);
        m.put("userRoundRank", r.userRoundRank);
        m.put("ladderProtected", r.ladderProtected);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        m.put("userRanks", packRankRows(r.userRanks));
        if (r.selfUserRank != null) {
            m.put("selfUserRank", packRankRow(r.selfUserRank));
        }
        if (r.state != null) {
            OccupiedWarState s = r.state;
            int personal = getOccupiedTotalPersonalScore(s);
            m.put("seasonId", s.seasonId);
            m.put("roundId", s.roundId);
            m.put("stageStatus", s.stageStatus);
            m.put("warId", s.warId);
            m.put("chooseTimeIdx", new ArrayList<Integer>(s.chooseTimeIdx));
            m.put("chooseTimeSet", s.chooseTimeSet);
            m.put("joined", s.joined);
            m.put("settled", s.settled);
            m.put("alliNodeId", s.alliNodeId);
            m.put("userLadderXp", s.userLadderXp);
            m.put("alliLadderXp", s.alliLadderXp);
            m.put("prevUserLadderXp", s.prevUserLadderXp);
            m.put("prevAlliLadderXp", s.prevAlliLadderXp);
            m.put("killScore", s.killScore);
            m.put("inspireScore", s.inspireScore);
            m.put("itemScore", s.itemScore);
            m.put("airdropScore", s.airdropScore);
            m.put("personalScore", personal);
            m.put("terriScore", s.terriScore);
            m.put("occupiedNodes", new ArrayList<Integer>(s.occupiedNodes));
            m.put("inspireCount", s.inspireCount);
            m.put("inspireAddTroopLimit", s.inspireCount * OW_INSPIRE_TROOP_STEP);
            m.put("coupons", s.coupons);
            m.put("payScore", s.payScore);
            m.put("airdropBought", new ArrayList<Integer>(s.airdropBought));
            m.put("armyTotal", sumSoldierCount(s.armyMap));
            m.put("woundTotal", sumSoldierCount(s.woundMap));
            m.put("cureTotal", sumSoldierCount(s.cureMap));
            m.put("cureTimeLeft", s.cureMap.isEmpty() ? 0L : Math.max(0L, s.cureFinishTime - nowSec()));

            // Plain alliance territory rank list (ZERO ViewAlliance / MessageBase!)
            List<Map<String, Object>> alliList = new ArrayList<Map<String, Object>>();
            AllianceIdentity myAlli = r.myAlliance != null ? r.myAlliance : new AllianceIdentity();
            Map<String, Object> myEntry = new LinkedHashMap<String, Object>();
            myEntry.put("allianceId", s.allianceId);
            myEntry.put("name", myAlli.name != null ? myAlli.name : "Commander Vanguard");
            myEntry.put("shortName", myAlli.shortName != null ? myAlli.shortName : "CMD");
            myEntry.put("terriScore", s.terriScore);
            myEntry.put("ladderXp", s.alliLadderXp);
            myEntry.put("isSelf", true);
            alliList.add(myEntry);
            for (int i = 0; i < OW_SIM_RIVAL_ALLI_IDS.length; i++) {
                long rid = OW_SIM_RIVAL_ALLI_IDS[i];
                Map<String, Object> em = new LinkedHashMap<String, Object>();
                em.put("allianceId", rid);
                em.put("name", OW_SIM_RIVAL_NAMES[i]);
                em.put("shortName", OW_SIM_RIVAL_SHORTS[i]);
                em.put("terriScore", s.enemyScores.containsKey(rid) ? s.enemyScores.get(rid).longValue() : OW_SIM_RIVAL_BASE_SCORES[i]);
                em.put("ladderXp", 100 + (5 - i) * 35);
                em.put("isSelf", false);
                alliList.add(em);
            }
            Collections.sort(alliList, new Comparator<Map<String, Object>>() {
                @Override
                public int compare(Map<String, Object> a, Map<String, Object> b) {
                    return Long.compare(asLong(b.get("terriScore")), asLong(a.get("terriScore")));
                }
            });
            for (int i = 0; i < alliList.size(); i++) {
                alliList.get(i).put("rank", i + 1);
            }
            m.put("allianceRanks", alliList);

            // Stage rewards (pure plain Maps)
            List<Map<String, Object>> stageTiers = new ArrayList<Map<String, Object>>();
            for (int i = 0; i < OW_STAGE_THRESHOLDS.length; i++) {
                int tid = i + 1;
                boolean claimed = (s.stageRewardMask & (1 << i)) != 0;
                int st = claimed ? 2 : (personal >= OW_STAGE_THRESHOLDS[i] ? 1 : 0);
                Map<String, Object> tm = new LinkedHashMap<String, Object>();
                tm.put("tier", tid);
                tm.put("threshold", OW_STAGE_THRESHOLDS[i]);
                tm.put("status", st);
                tm.put("rewards", packRewards(buildOccupiedStageRewards(tid)));
                stageTiers.add(tm);
            }
            m.put("stageRewards", stageTiers);

            // Pay rewards (pure plain Maps)
            List<Map<String, Object>> payTiers = new ArrayList<Map<String, Object>>();
            for (int i = 0; i < OW_PAY_THRESHOLDS.length; i++) {
                int sid = i + 1;
                boolean claimed = (s.payRewardMask & (1 << i)) != 0;
                int st = claimed ? 2 : (s.payScore >= OW_PAY_THRESHOLDS[i] ? 1 : 0);
                Map<String, Object> pm = new LinkedHashMap<String, Object>();
                pm.put("stage", sid);
                pm.put("threshold", OW_PAY_THRESHOLDS[i]);
                pm.put("status", st);
                pm.put("rewards", packRewards(buildOccupiedPayRewards(sid)));
                payTiers.add(pm);
            }
            m.put("payRewards", payTiers);

            // Battle records (pure plain Maps)
            List<Map<String, Object>> recs = new ArrayList<Map<String, Object>>();
            if (s.battleRecords != null) {
                for (int i = 0; i < s.battleRecords.size(); i++) {
                    JSONObject o = s.battleRecords.getJSONObject(i);
                    if (o != null) {
                        Map<String, Object> rm = new LinkedHashMap<String, Object>();
                        rm.put("warId", o.getLongValue("warId"));
                        rm.put("seasonId", o.getIntValue("seasonId"));
                        rm.put("roundId", o.getIntValue("roundId"));
                        rm.put("alliRank", o.getIntValue("alliRank"));
                        rm.put("terriScore", o.getLongValue("terriScore"));
                        rm.put("personalScore", o.getIntValue("personalScore"));
                        rm.put("time", o.getLongValue("time"));
                        recs.add(rm);
                    }
                }
            }
            m.put("battleRecords", recs);
        }
        return m;
    }

    // =========================================================================
    // MODULE 3: 3071 CarnivalAncientWar (远古大陆狂欢, RPC 500002-500034)
    // =========================================================================

    public static class AncientWarState {
        public long userId;
        public long actId;
        public int awStatus = 1; // 1,3,5=fighting; 0,2,4=preparing; 6=all end
        public boolean joined;
        public int joinNum;
        public long killScore;
        public long personalScore;
        public long woundTaskScore;
        public int taskStep = 1; // 1..5
        public int taskClaimedMask;
        public long coupons = 300L;
        public int wallHp = CAW_DEFAULT_WALL_MAX_HP;
        public int wallMaxHp = CAW_DEFAULT_WALL_MAX_HP;
        public Map<Integer, Integer> armyMap = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> woundMap = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Integer> cureMap = new LinkedHashMap<Integer, Integer>();
        public long cureFinishTime;
        public Map<Integer, Integer> itemBuyMap = new LinkedHashMap<Integer, Integer>();
        public Map<Integer, Long> itemBuffMap = new LinkedHashMap<Integer, Long>();
        public int marchCount;
        public JSONArray history = new JSONArray();
    }

    public static class AncientWarResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId = DEFAULT_ANCIENT_WAR_ACT_ID;
        public AncientWarState state;
        public int personalRank = 1;
        public int endedStage = 1;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<RankRow> ranks = new ArrayList<RankRow>();
        public RankRow selfRank;
    }

    private long resolveAncientWarActId(long actId) {
        return actId > 0L ? actId : DEFAULT_ANCIENT_WAR_ACT_ID;
    }

    private AncientWarState loadOrCreateAncientWarState(UserInfo user, long actId) {
        long aid = resolveAncientWarActId(actId);
        long uid = user.getId();
        List<Map<String, Object>> rows = queryRows(
                "SELECT * FROM doomsday_game1.user_carnival_ancient_war WHERE user_id=? AND act_id=? LIMIT 1",
                uid, aid);
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            AncientWarState s = new AncientWarState();
            s.userId = uid;
            s.actId = aid;
            s.awStatus = asInt(r.get("aw_status"));
            s.joined = asBool(r.get("joined"));
            s.joinNum = asInt(r.get("join_num"));
            s.killScore = asLong(r.get("kill_score"));
            s.personalScore = asLong(r.get("personal_score"));
            s.woundTaskScore = asLong(r.get("wound_task_score"));
            s.taskStep = Math.max(1, Math.min(CAW_TOTAL_TASK_STEPS, asInt(r.get("task_step"))));
            s.taskClaimedMask = asInt(r.get("task_claimed_mask"));
            s.coupons = asLong(r.get("coupons"));
            s.wallHp = asInt(r.get("wall_hp"));
            s.wallMaxHp = Math.max(1000, asInt(r.get("wall_max_hp")));
            s.armyMap = parseIntIntMapJson(asStr(r.get("army_json"), "{}"));
            s.woundMap = parseIntIntMapJson(asStr(r.get("wound_json"), "{}"));
            s.cureMap = parseIntIntMapJson(asStr(r.get("cure_json"), "{}"));
            s.cureFinishTime = asLong(r.get("cure_finish_time"));
            s.itemBuyMap = parseIntIntMapJson(asStr(r.get("item_buy_json"), "{}"));
            s.itemBuffMap = parseIntLongMapJson(asStr(r.get("item_buffs_json"), "{}"));
            s.marchCount = asInt(r.get("march_count"));
            try {
                JSONArray arr = JSON.parseArray(asStr(r.get("history_json"), "[]"));
                s.history = arr != null ? arr : new JSONArray();
            } catch (Exception ignored) {
                s.history = new JSONArray();
            }
            if (s.armyMap.isEmpty()) {
                s.armyMap = defaultBattleArmy();
            }
            autoFinishAncientCureIfReady(s);
            return s;
        }
        AncientWarState s = new AncientWarState();
        s.userId = uid;
        s.actId = aid;
        s.awStatus = 1; // Fighting stage 1 immediately playable
        s.armyMap = defaultBattleArmy();
        saveAncientWarState(s);
        return s;
    }

    private void autoFinishAncientCureIfReady(AncientWarState s) {
        if (!s.cureMap.isEmpty() && s.cureFinishTime > 0L && nowSec() >= s.cureFinishTime) {
            s.armyMap = mergeSoldierMaps(s.armyMap, s.cureMap);
            s.cureMap.clear();
            s.cureFinishTime = 0L;
        }
    }

    private void saveAncientWarState(AncientWarState s) {
        execUpdate(
                "INSERT INTO doomsday_game1.user_carnival_ancient_war ("
                        + "user_id, act_id, aw_status, joined, join_num, kill_score, personal_score, "
                        + "wound_task_score, task_step, task_claimed_mask, coupons, wall_hp, wall_max_hp, "
                        + "army_json, wound_json, cure_json, cure_finish_time, item_buy_json, item_buffs_json, "
                        + "march_count, history_json"
                        + ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "aw_status=VALUES(aw_status), joined=VALUES(joined), join_num=VALUES(join_num), "
                        + "kill_score=VALUES(kill_score), personal_score=VALUES(personal_score), "
                        + "wound_task_score=VALUES(wound_task_score), task_step=VALUES(task_step), "
                        + "task_claimed_mask=VALUES(task_claimed_mask), coupons=VALUES(coupons), "
                        + "wall_hp=VALUES(wall_hp), wall_max_hp=VALUES(wall_max_hp), "
                        + "army_json=VALUES(army_json), wound_json=VALUES(wound_json), cure_json=VALUES(cure_json), "
                        + "cure_finish_time=VALUES(cure_finish_time), item_buy_json=VALUES(item_buy_json), "
                        + "item_buffs_json=VALUES(item_buffs_json), march_count=VALUES(march_count), "
                        + "history_json=VALUES(history_json)",
                s.userId, s.actId, s.awStatus, s.joined ? 1 : 0, s.joinNum, s.killScore, s.personalScore,
                s.woundTaskScore, s.taskStep, s.taskClaimedMask, s.coupons, s.wallHp, s.wallMaxHp,
                toKeyMapJson(s.armyMap), toKeyMapJson(s.woundMap), toKeyMapJson(s.cureMap), s.cureFinishTime,
                toKeyMapJson(s.itemBuyMap), toKeyMapJson(s.itemBuffMap),
                s.marchCount, s.history != null ? s.history.toJSONString() : "[]");
    }

    public List<Reward> buildAncientWarTaskRewards(int step) {
        switch (step) {
            case 1: return Arrays.asList(new Reward(ITEM_RESOURCE_BOX, 1, 2), new Reward(ITEM_CAW_HEAL_SPEEDUP, 0, 3));
            case 2: return Arrays.asList(new Reward(ITEM_SPEEDUP_5M, 1, 3), new Reward(ITEM_HERO_EXP, 1, 2));
            case 3: return Arrays.asList(new Reward(ITEM_RECRUIT_HIGH, 0, 2), new Reward(ITEM_ORE_BOX, 2, 2));
            case 4: return Arrays.asList(new Reward(ITEM_TITAN_ALLOY, 0, 2), new Reward(ITEM_BLUEPRINT_A, 0, 2));
            default: return Arrays.asList(new Reward(ITEM_GOLD_MAGIC_BOX, 2, 2), new Reward(ITEM_BLUEPRINT_S, 0, 2));
        }
    }

    public int computeAncientWarStage(int awStatus) {
        if (awStatus >= 6) return 3;
        if (awStatus % 2 == 0) return (awStatus / 2) + 1;
        return (awStatus + 1) / 2;
    }

    public ViewAWStatus toAncientWarStatusView(AncientWarState s) {
        ViewAWStatus st = new ViewAWStatus();
        st.status = Integer.valueOf(s.awStatus);
        int leftSec = (s.awStatus >= 6) ? 0 : 3600;
        st.timeLeft = Integer.valueOf(leftSec);
        st.endTime = Long.valueOf(nowSec() + leftSec);
        st.firstJoin = Integer.valueOf(s.joinNum < 1 ? 1 : 0);
        st.joinNum = Integer.valueOf(s.joinNum);
        return st;
    }

    public ViewAWTask toAncientWarTaskView(AncientWarState s) {
        int curStep = 1;
        for (int i = 1; i <= CAW_TOTAL_TASK_STEPS; i++) {
            if ((s.taskClaimedMask & (1 << (i - 1))) == 0) {
                curStep = i;
                break;
            }
            curStep = CAW_TOTAL_TASK_STEPS;
        }
        s.taskStep = curStep;
        long target = CAW_TASK_THRESHOLDS[curStep - 1];
        boolean curClaimed = (s.taskClaimedMask & (1 << (curStep - 1))) != 0;
        int status;
        if (curClaimed) {
            status = 2; // all claimed
        } else if (s.woundTaskScore >= target) {
            status = 1; // claimable (red dot)
        } else {
            status = 0; // in progress
        }
        ViewAWTask t = new ViewAWTask();
        t.score = Long.valueOf(s.woundTaskScore);
        t.totalScore = Long.valueOf(target);
        t.rewards = buildAncientWarTaskRewards(curStep);
        t.status = Integer.valueOf(status);
        t.step = Integer.valueOf(curStep);
        t.totalStep = Integer.valueOf(CAW_TOTAL_TASK_STEPS);
        return t;
    }

    public List<ViewAWTask> toAncientWarAllTiersView(AncientWarState s) {
        List<ViewAWTask> tiers = new ArrayList<ViewAWTask>();
        for (int i = 1; i <= CAW_TOTAL_TASK_STEPS; i++) {
            long target = CAW_TASK_THRESHOLDS[i - 1];
            boolean claimed = (s.taskClaimedMask & (1 << (i - 1))) != 0;
            ViewAWTask t = new ViewAWTask();
            t.score = Long.valueOf(s.woundTaskScore);
            t.totalScore = Long.valueOf(target);
            t.rewards = buildAncientWarTaskRewards(i);
            t.status = Integer.valueOf(claimed ? 2 : (s.woundTaskScore >= target ? 1 : 0));
            t.step = Integer.valueOf(i);
            t.totalStep = Integer.valueOf(CAW_TOTAL_TASK_STEPS);
            tiers.add(t);
        }
        return tiers;
    }

    public ViewCAWUpdateUserData toAncientWarUserDataView(AncientWarState s, int rankIdx) {
        ViewCAWUpdateUserData v = new ViewCAWUpdateUserData();
        Map<Integer, Integer> allArmy = mergeSoldierMaps(mergeSoldierMaps(s.armyMap, s.woundMap), s.cureMap);
        v.army = soldierMapToFlatList(s.armyMap);
        v.wounded = soldierMapToFlatList(s.woundMap);
        v.allArmy = soldierMapToFlatList(allArmy);
        v.treatment = soldierMapToFlatList(s.cureMap);
        long rem = s.cureMap.isEmpty() ? 0L : Math.max(0L, s.cureFinishTime - nowSec());
        v.treatTime = Integer.valueOf((int) rem);
        v.puppet = new ArrayList<Integer>();
        // Active item buffs [gid, lv, leftSec, ...]
        List<Integer> ib = new ArrayList<Integer>();
        long now = nowSec();
        for (Map.Entry<Integer, Long> e : s.itemBuffMap.entrySet()) {
            long left = e.getValue().longValue() - now;
            if (left > 0L) {
                ib.add(e.getKey());
                ib.add(Integer.valueOf(0));
                ib.add(Integer.valueOf((int) left));
            }
        }
        v.itemBuffs = ib;
        v.attackBuffs = new ArrayList<Integer>();
        ViewAWTask task = toAncientWarTaskView(s);
        v.woundNum = Integer.valueOf(task.status.intValue() == 1 ? 1 : 0);
        v.coupons = Long.valueOf(s.coupons);
        v.maxHp = Integer.valueOf(s.wallMaxHp);
        v.curHp = Integer.valueOf(s.wallHp);
        v.petIdle = Integer.valueOf(1);
        v.petIdle2 = Integer.valueOf(1);
        v.itemBuyTimes = soldierMapToFlatList(s.itemBuyMap);
        v.backHomeMojo = Integer.valueOf(0);
        v.battleLeftTime = Integer.valueOf(s.awStatus >= 6 ? 0 : 3600);
        v.killScore = Long.valueOf(s.killScore);
        v.personalScore = Long.valueOf(s.personalScore);
        v.personalScoreRank = Integer.valueOf(rankIdx > 0 ? rankIdx : 1);
        return v;
    }

    public List<ViewAWHistoryEntry> toAncientWarHistoryViews(AncientWarState s) {
        List<ViewAWHistoryEntry> out = new ArrayList<ViewAWHistoryEntry>();
        if (s.history != null) {
            for (int i = 0; i < s.history.size(); i++) {
                JSONObject o = s.history.getJSONObject(i);
                if (o != null) {
                    ViewAWHistoryEntry e = new ViewAWHistoryEntry();
                    e.stage = Integer.valueOf(o.getIntValue("stage"));
                    e.timestamp = Long.valueOf(o.getLongValue("time"));
                    e.score = Long.valueOf(o.getLongValue("score"));
                    e.killScore = Long.valueOf(o.getLongValue("killScore"));
                    e.rank = Integer.valueOf(o.getIntValue("rank"));
                    out.add(e);
                }
            }
        }
        return out;
    }

    public AncientWarResult queryAncientWar(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;
            res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
            return res;
        }
    }

    public AncientWarResult joinAncientWar(UserInfo user, long actId, List<Integer> soldiers) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;

            if (s.awStatus >= 6) {
                s.awStatus = 1; // Reopen stage 1 on single-server for replayability
            }
            if (!s.joined) {
                s.joined = true;
                s.joinNum++;
            }
            Map<Integer, Integer> sent = flatListToSoldierMap(soldiers);
            if (!sent.isEmpty()) {
                s.armyMap = sent;
            } else if (s.armyMap.isEmpty()) {
                s.armyMap = defaultBattleArmy();
            }
            saveAncientWarState(s);
            res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
            res.message = "已进入远古大陆狂欢战场（第 " + s.joinNum + " 次参战）";
            return res;
        }
    }

    public AncientWarResult enterAncientWarWildMap(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            if (!s.joined) {
                s.joined = true;
                s.joinNum++;
                saveAncientWarState(s);
            }
            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;
            res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
            res.message = "已同步远古大陆战场地图数据";
            return res;
        }
    }

    public AncientWarResult leaveAncientWar(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            s.joined = false;
            saveAncientWarState(s);
            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;
            res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
            res.message = "已安全撤离远古大陆战场";
            return res;
        }
    }

    public AncientWarResult syncAncientWarBattleField(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            saveAncientWarState(s);
            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;
            res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
            return res;
        }
    }

    public AncientWarResult startAncientWarMarch(UserInfo user, long actId, long bonusScore) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            if (!s.joined) {
                s.joined = true;
                s.joinNum++;
            }
            if (s.awStatus % 2 == 0 || s.awStatus >= 6) {
                s.awStatus = 1;
            }
            long addKill = bonusScore > 0L ? bonusScore : 600L;
            long addPersonal = addKill + 200L;
            long addWoundProg = Math.max(500L, addKill);
            s.killScore += addKill;
            s.personalScore += addPersonal;
            s.woundTaskScore += addWoundProg;
            s.coupons += 100L;
            s.marchCount++;
            s.wallHp = Math.max(1000, s.wallHp - 800);
            int wb = s.woundMap.containsKey(WARRIOR_BRAVE_LV1) ? s.woundMap.get(WARRIOR_BRAVE_LV1).intValue() : 0;
            int wg = s.woundMap.containsKey(WARRIOR_GUNNER_LV1) ? s.woundMap.get(WARRIOR_GUNNER_LV1).intValue() : 0;
            s.woundMap.put(WARRIOR_BRAVE_LV1, Integer.valueOf(wb + 60));
            s.woundMap.put(WARRIOR_GUNNER_LV1, Integer.valueOf(wg + 40));
            saveAncientWarState(s);

            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;
            res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
            res.message = "远古大陆模拟出征胜利：杀敌分 +" + addKill + "，个人分 +" + addPersonal + "，补给进度 +" + addWoundProg;
            return res;
        }
    }

    public AncientWarResult rewardAncientWarTask(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;

            ViewAWTask task = toAncientWarTaskView(s);
            if (task.status.intValue() == 2) {
                res.ok = false;
                res.message = "远古大陆战备补给奖励已全部领取";
                return res;
            }
            if (task.status.intValue() != 1) {
                res.ok = false;
                res.message = "当前补给进度不足（需要 " + task.totalScore + "，当前 " + task.score + "）";
                return res;
            }
            int step = task.step.intValue();
            List<Reward> rewards = buildAncientWarTaskRewards(step);
            safeGiveRewards(user, rewards);
            s.taskClaimedMask |= (1 << (step - 1));
            if (step < CAW_TOTAL_TASK_STEPS) {
                s.taskStep = step + 1;
            }
            saveAncientWarState(s);

            res.grantedRewards = rewards;
            res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
            res.message = "成功领取远古大陆第 " + step + " 档战备补给奖励";
            return res;
        }
    }

    public AncientWarResult healAncientWarHospital(UserInfo user, long actId, List<Integer> soldiers,
                                                   boolean directComplete, boolean useMojo) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;

            if (s.woundMap.isEmpty()) {
                res.ok = false;
                res.message = "远古战场医院暂无伤兵";
                return res;
            }
            Map<Integer, Integer> req = flatListToSoldierMap(soldiers);
            if (req.isEmpty()) {
                req = new LinkedHashMap<Integer, Integer>(s.woundMap);
            }
            Map<Integer, Integer> actual = new LinkedHashMap<Integer, Integer>();
            for (Map.Entry<Integer, Integer> e : req.entrySet()) {
                int gid = e.getKey().intValue();
                int avail = s.woundMap.containsKey(gid) ? s.woundMap.get(gid).intValue() : 0;
                int take = Math.min(avail, e.getValue().intValue());
                if (take > 0) {
                    actual.put(gid, take);
                    int left = avail - take;
                    if (left > 0) s.woundMap.put(gid, left);
                    else s.woundMap.remove(gid);
                }
            }
            if (actual.isEmpty()) {
                res.ok = false;
                res.message = "未找到待治疗伤兵";
                return res;
            }
            if (directComplete || useMojo) {
                String err = payItemOrMojo(user, 0, 0, CAW_HEAL_DIRECT_MOJO, "远古战场立即治疗");
                if (err != null) {
                    s.woundMap = mergeSoldierMaps(s.woundMap, actual);
                    res.ok = false;
                    res.message = err;
                    return res;
                }
                s.armyMap = mergeSoldierMaps(s.armyMap, actual);
                s.cureMap.clear();
                s.cureFinishTime = 0L;
                s.woundTaskScore += 200L;
                saveAncientWarState(s);
                res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
                res.message = "立即治愈 " + sumSoldierCount(actual) + " 名远古战场伤兵，补给进度 +200";
                return res;
            }
            s.cureMap = mergeSoldierMaps(s.cureMap, actual);
            s.cureFinishTime = nowSec() + CAW_CURE_DURATION_SEC;
            saveAncientWarState(s);
            res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
            res.message = "已开始治疗 " + sumSoldierCount(actual) + " 名远古战场伤兵";
            return res;
        }
    }

    public AncientWarResult speedUpAncientWarHospital(UserInfo user, long actId, List<Integer> speedUpItems, boolean useMojo) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;

            if (s.cureMap.isEmpty()) {
                res.ok = false;
                res.message = "远古医院当前无治疗中队列";
                return res;
            }
            int itemGid = ITEM_CAW_HEAL_SPEEDUP;
            int needCnt = 1;
            if (speedUpItems != null && speedUpItems.size() >= 3 && speedUpItems.get(0) != null) {
                itemGid = speedUpItems.get(0).intValue();
                needCnt = speedUpItems.get(2) != null && speedUpItems.get(2).intValue() > 0 ? speedUpItems.get(2).intValue() : 1;
            }
            String err = payItemOrMojo(user, useMojo ? 0 : itemGid, useMojo ? 0 : needCnt, CAW_SPEEDUP_MOJO, "远古医院治疗加速");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            int cured = sumSoldierCount(s.cureMap);
            s.armyMap = mergeSoldierMaps(s.armyMap, s.cureMap);
            s.cureMap.clear();
            s.cureFinishTime = 0L;
            s.woundTaskScore += 200L;
            saveAncientWarState(s);
            res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
            res.message = "治疗加速完成，恢复 " + cured + " 名士兵并获得补给进度 +200";
            return res;
        }
    }

    public AncientWarResult addAncientWarWallHp(UserInfo user, long actId, boolean useMojo, int gid, int level, int count) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;

            if (s.wallHp >= s.wallMaxHp) {
                res.ok = false;
                res.message = "远古城墙耐久已满";
                return res;
            }
            int cnt = Math.max(1, count);
            String err = payItemOrMojo(user, useMojo ? 0 : gid, useMojo ? 0 : cnt, CAW_WALL_REPAIR_MOJO * cnt, "远古战场修复城墙");
            if (err != null) {
                res.ok = false;
                res.message = err;
                return res;
            }
            s.wallHp = Math.min(s.wallMaxHp, s.wallHp + CAW_WALL_REPAIR_DELTA * cnt);
            saveAncientWarState(s);
            res.personalRank = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);
            res.message = "远古城墙耐久已恢复至 " + s.wallHp + "/" + s.wallMaxHp;
            return res;
        }
    }

    public AncientWarResult endAncientWarStage(UserInfo user, long actId, boolean advanceStage) {
        synchronized (lockFor(user.getId())) {
            AncientWarState s = loadOrCreateAncientWarState(user, actId);
            int stage = computeAncientWarStage(s.awStatus);
            int rankIdx = computeAncientWarRankIndex(s.actId, user.getId(), s.personalScore);

            JSONObject entry = new JSONObject();
            entry.put("stage", stage);
            entry.put("time", nowSec());
            entry.put("score", s.personalScore);
            entry.put("killScore", s.killScore);
            entry.put("rank", rankIdx);
            s.history.add(0, entry);
            while (s.history.size() > CAW_MAX_HISTORY) {
                s.history.remove(s.history.size() - 1);
            }
            if (advanceStage) {
                if (s.awStatus < 5) {
                    s.awStatus += 2; // 1 -> 3 -> 5
                } else if (s.awStatus == 5) {
                    s.awStatus = 6; // All end
                } else {
                    s.awStatus = 1; // Loop back for single-server testing
                }
                s.joined = false;
            }
            saveAncientWarState(s);

            AncientWarResult res = new AncientWarResult();
            res.actId = s.actId;
            res.state = s;
            res.endedStage = stage;
            res.personalRank = rankIdx;
            res.message = "远古大陆第 " + stage + " 场结算完成（总积分 " + s.personalScore + "）";
            return res;
        }
    }

    private int computeAncientWarRankIndex(long actId, long userId, long myScore) {
        int rank = 1;
        long[] botScores = new long[] { 6500L, 4200L, 2800L, 1400L };
        for (long bs : botScores) {
            if (bs > myScore) rank++;
        }
        try {
            List<Map<String, Object>> rows = queryRows(
                    "SELECT COUNT(*) AS cnt FROM doomsday_game1.user_carnival_ancient_war "
                            + "WHERE act_id=? AND user_id<>? AND personal_score>?",
                    actId, userId, myScore);
            if (rows != null && !rows.isEmpty()) {
                rank += asInt(rows.get(0).get("cnt"));
            }
        } catch (Throwable ignored) {
        }
        return rank;
    }

    public AncientWarResult queryAncientWarRank(UserInfo user, long actId, int rankType) {
        long aid = resolveAncientWarActId(actId);
        AncientWarState s;
        synchronized (lockFor(user.getId())) {
            s = loadOrCreateAncientWarState(user, aid);
        }
        AllianceIdentity myAlli = resolveUserAlliance(user);
        AncientWarResult res = new AncientWarResult();
        res.actId = aid;
        res.state = s;

        List<RankRow> rows = new ArrayList<RankRow>();
        Set<Long> seen = new LinkedHashSet<Long>();
        try {
            List<Map<String, Object>> dbRows = queryRows(
                    "SELECT user_id, personal_score, kill_score FROM doomsday_game1.user_carnival_ancient_war "
                            + "WHERE act_id=? ORDER BY personal_score DESC LIMIT 50",
                    aid);
            if (dbRows != null) {
                for (Map<String, Object> r : dbRows) {
                    long rUid = asLong(r.get("user_id"));
                    long sc = (rankType == 2) ? asLong(r.get("kill_score")) : asLong(r.get("personal_score"));
                    RankRow rr = new RankRow();
                    rr.uid = rUid;
                    rr.name = lookupUserName(rUid, rUid == user.getId() ? user.getName() : null);
                    rr.serverId = serverId();
                    rr.allianceId = (rUid == user.getId()) ? myAlli.allianceId : 0L;
                    rr.allianceShortName = (rUid == user.getId()) ? myAlli.shortName : "";
                    rr.allianceFullName = (rUid == user.getId()) ? myAlli.name : "";
                    rr.score = sc;
                    rows.add(rr);
                    seen.add(rUid);
                }
            }
        } catch (Throwable ignored) {
        }
        long[] botUids = new long[] { 9703001L, 9703002L, 9703003L, 9703004L };
        String[] botNames = new String[] { "Ancient_Lord", "Relic_Slayer", "Titan_Breaker", "Dune_Raider" };
        long[] botScores = new long[] { 6500L, 4200L, 2800L, 1400L };
        for (int i = 0; i < botUids.length; i++) {
            if (!seen.contains(botUids[i])) {
                RankRow br = new RankRow();
                br.uid = botUids[i];
                br.name = botNames[i];
                br.serverId = 9003 + i;
                br.allianceId = 970001L + i;
                br.allianceShortName = "ANC";
                br.allianceFullName = "Ancient Order";
                br.score = botScores[i];
                rows.add(br);
            }
        }
        Collections.sort(rows, new Comparator<RankRow>() {
            @Override
            public int compare(RankRow a, RankRow b) {
                if (b.score != a.score) return b.score > a.score ? 1 : -1;
                return Long.compare(a.uid, b.uid);
            }
        });
        int rk = 1;
        for (RankRow rr : rows) {
            rr.rank = rk++;
            if (rr.uid == user.getId()) {
                res.selfRank = rr;
                res.personalRank = rr.rank;
            }
        }
        if (res.selfRank == null) {
            RankRow self = new RankRow();
            self.uid = user.getId();
            self.name = user.getName() != null ? user.getName() : ("Commander#" + user.getId());
            self.serverId = serverId();
            self.allianceId = myAlli.allianceId;
            self.allianceShortName = myAlli.shortName;
            self.allianceFullName = myAlli.name;
            self.rank = rows.size() + 1;
            self.score = s.personalScore;
            res.selfRank = self;
            res.personalRank = self.rank;
        }
        res.ranks = rows;
        return res;
    }

    public Map<String, Object> packCarnivalAncientWar(AncientWarResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) return m;
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("personalRank", r.personalRank);
        m.put("endedStage", r.endedStage);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        m.put("ranks", packRankRows(r.ranks));
        if (r.selfRank != null) {
            m.put("selfRank", packRankRow(r.selfRank));
        }
        if (r.state != null) {
            AncientWarState s = r.state;
            m.put("awStatus", s.awStatus);
            m.put("stage", computeAncientWarStage(s.awStatus));
            m.put("isFight", s.awStatus < 6 && (s.awStatus % 2 == 1));
            m.put("isAllFightEnd", s.awStatus >= 6);
            m.put("cityLvLimit", CAW_CITY_LV_LIMIT);
            m.put("joined", s.joined);
            m.put("firstJoin", s.joinNum < 1);
            m.put("joinNum", s.joinNum);
            m.put("killScore", s.killScore);
            m.put("personalScore", s.personalScore);
            m.put("woundTaskScore", s.woundTaskScore);
            m.put("taskStep", s.taskStep);
            m.put("coupons", s.coupons);
            m.put("wallHp", s.wallHp);
            m.put("wallMaxHp", s.wallMaxHp);
            m.put("marchCount", s.marchCount);
            m.put("armyTotal", sumSoldierCount(s.armyMap));
            m.put("woundTotal", sumSoldierCount(s.woundMap));
            m.put("cureTotal", sumSoldierCount(s.cureMap));
            m.put("cureTimeLeft", s.cureMap.isEmpty() ? 0L : Math.max(0L, s.cureFinishTime - nowSec()));

            // Task tiers (pure plain Maps, ZERO MessageBase/Reward)
            List<Map<String, Object>> tiers = new ArrayList<Map<String, Object>>();
            for (int i = 1; i <= CAW_TOTAL_TASK_STEPS; i++) {
                boolean claimed = (s.taskClaimedMask & (1 << (i - 1))) != 0;
                int st = claimed ? 2 : (s.woundTaskScore >= CAW_TASK_THRESHOLDS[i - 1] ? 1 : 0);
                Map<String, Object> tm = new LinkedHashMap<String, Object>();
                tm.put("step", i);
                tm.put("threshold", CAW_TASK_THRESHOLDS[i - 1]);
                tm.put("status", st);
                tm.put("rewards", packRewards(buildAncientWarTaskRewards(i)));
                tiers.add(tm);
            }
            m.put("taskTiers", tiers);

            // History (pure plain Maps)
            List<Map<String, Object>> hist = new ArrayList<Map<String, Object>>();
            if (s.history != null) {
                for (int i = 0; i < s.history.size(); i++) {
                    JSONObject o = s.history.getJSONObject(i);
                    if (o != null) {
                        Map<String, Object> hm = new LinkedHashMap<String, Object>();
                        hm.put("stage", o.getIntValue("stage"));
                        hm.put("time", o.getLongValue("time"));
                        hm.put("score", o.getLongValue("score"));
                        hm.put("killScore", o.getLongValue("killScore"));
                        hm.put("rank", o.getIntValue("rank"));
                        hist.add(hm);
                    }
                }
            }
            m.put("history", hist);
        }
        return m;
    }

    // =========================================================================
    // Static Conf Builders for Conf.java (AllianceDuel + CarnivalAncientWar)
    // =========================================================================

    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTheme> getAllianceDuelThemeConfs() {
        List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTheme> list =
                new ArrayList<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTheme>();
        String[] stageNames = new String[] {
                "allianceDuel_text30", "allianceDuel_text34", "allianceDuel_text36",
                "allianceDuel_text31", "allianceDuel_text32", "allianceDuel_text33", "allianceDuel_text37"
        };
        int[] stageScores = new int[] { 1, 1, 1, 1, 1, 1, 2 };
        for (int i = 1; i <= 7; i++) {
            com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTheme t =
                    new com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTheme();
            t.id = Integer.valueOf(i);
            t.stageType = Integer.valueOf(i);
            t.stageScore = Integer.valueOf(stageScores[i - 1]);
            t.stageName = stageNames[i - 1];
            t.stageIcon = "AllianceDuel_banner" + i;
            t.stageDes = "allianceDuel_text40";
            t.startDay = Integer.valueOf(i);
            t.endDay = Integer.valueOf(i);
            t.bannerName = "AllianceDuel_banner" + i;
            t.tasks = Arrays.asList(Integer.valueOf(1000 + i * 10 + 1), Integer.valueOf(1000 + i * 10 + 2), Integer.valueOf(1000 + i * 10 + 3));
            t.rewards = Arrays.asList(
                    new Reward(ITEM_RESOURCE_BOX, 1, 5),
                    new Reward(ITEM_SPEEDUP_5M, 1, 5),
                    new Reward(ITEM_RECRUIT_HIGH, 0, 1));
            list.add(t);
        }
        return list;
    }

    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTask> getAllianceDuelTaskConfs() {
        List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTask> list =
                new ArrayList<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTask>();
        int idx = 1;
        String[][] taskDefs = new String[][] {
                { "1011", "提升副官经验", "消耗副官经验书或提升副官等级", "100", "1" },
                { "1012", "招募强力副官", "在招募中心进行副官招募", "500", "1" },
                { "1013", "消耗加速道具", "任意建筑/科技/训练加速每1分钟", "20", "1" },
                { "1021", "升级城内建筑", "提升任意城市建筑战力", "300", "1" },
                { "1022", "研究学院科技", "提升科技研究战力", "300", "1" },
                { "1023", "野外采集资源", "采集食物/石油/钢铁/矿物", "50", "1000" },
                { "1031", "训练精锐部队", "训练任意兵种士兵", "150", "100" },
                { "1032", "消灭丧尸部队", "在世界地图击杀丧尸", "200", "1" },
                { "1033", "集结打击母巢", "参与联盟集结摧毁母巢", "400", "1" },
                { "1041", "强化泰坦巨兽", "消耗泰坦合金升级泰坦", "400", "1" },
                { "1042", "精炼指挥官装备", "消耗材料箱升级指挥官装备", "350", "1" },
                { "1043", "完成日常悬赏", "完成每日活跃任务", "250", "1" },
                { "1051", "改装武装战机", "升级战机属性或战机技能", "450", "1" },
                { "1052", "开启珍藏宝箱", "使用珍藏寻宝凭证", "300", "1" },
                { "1053", "参与联盟捐献", "为联盟科技进行捐献", "150", "1" },
                { "1061", "全面战力冲刺", "综合提升指挥官总战力", "500", "1" },
                { "1062", "治疗联盟伤兵", "使用活动医院加速恢复兵力", "200", "1" },
                { "1063", "消耗黄金采购", "活动期间任意消费黄金", "100", "100" },
                { "1071", "击杀敌盟部队", "在杀敌日击败敌对联盟士兵", "800", "1" },
                { "1072", "跨服迁城突袭", "前往敌对服务器参与对决", "600", "1" },
                { "1073", "活动医院治疗", "在活动医院恢复参战部队", "300", "1" }
        };
        for (String[] def : taskDefs) {
            com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTask t =
                    new com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTask();
            t.id = Integer.valueOf(idx++);
            t.type = Integer.valueOf(Integer.parseInt(def[0]));
            t.name = def[1];
            t.desc = def[2];
            t.icon = "icon_67240142";
            t.jumpId = Integer.valueOf(t.type.intValue() == 1072 ? 114514 : (t.type.intValue() == 1073 ? 114515 : 1));
            t.score = Integer.valueOf(Integer.parseInt(def[3]));
            t.targetNum = Integer.valueOf(Integer.parseInt(def[4]));
            t.cond1 = Integer.valueOf(1);
            t.cond2 = Integer.valueOf(1);
            list.add(t);
        }
        return list;
    }

    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelWeekReward> getAllianceDuelWeekRewardConfs() {
        List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelWeekReward> list =
                new ArrayList<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelWeekReward>();
        com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelWeekReward wr =
                new com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelWeekReward();
        wr.id = Integer.valueOf(1);
        wr.scoreLimit = Long.valueOf(AD_WEEK_REWARD_MIN_SCORE);
        wr.winRewards = Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, 1, 3),
                new Reward(ITEM_RECRUIT_HIGH, 0, 5),
                new Reward(ITEM_TITAN_ALLOY, 0, 10),
                new Reward(ITEM_RESOURCE_BOX, 2, 10));
        wr.failRewards = Arrays.asList(
                new Reward(ITEM_GOLD_MAGIC_BOX, 0, 2),
                new Reward(ITEM_RECRUIT_HIGH, 0, 2),
                new Reward(ITEM_TITAN_ALLOY, 0, 5),
                new Reward(ITEM_RESOURCE_BOX, 1, 8));
        list.add(wr);
        return list;
    }

    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelRankReward> getAllianceDuelRankRewardConfs() {
        List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelRankReward> list =
                new ArrayList<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelRankReward>();
        int[][] ranges = new int[][] { { 1, 1 }, { 2, 3 }, { 4, 10 }, { 11, 50 }, { 51, 100 } };
        for (int i = 0; i < ranges.length; i++) {
            com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelRankReward rr =
                    new com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelRankReward();
            rr.id = Integer.valueOf(i + 1);
            rr.min = Integer.valueOf(ranges[i][0]);
            rr.max = Integer.valueOf(ranges[i][1]);
            int mult = Math.max(1, 5 - i);
            rr.dayRewards = Arrays.asList(
                    new Reward(ITEM_RESOURCE_BOX, 1, mult * 2),
                    new Reward(ITEM_SPEEDUP_5M, 1, mult * 3),
                    new Reward(ITEM_RECRUIT_NORMAL, 0, mult));
            rr.weekRewards = Arrays.asList(
                    new Reward(ITEM_GOLD_MAGIC_BOX, 1, mult),
                    new Reward(ITEM_RECRUIT_HIGH, 0, mult * 2),
                    new Reward(ITEM_TITAN_ALLOY, 0, mult * 3));
            list.add(rr);
        }
        return list;
    }

    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelConst getAllianceDuelConstConf() {
        com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelConst c =
                new com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelConst();
        c.cureRate = Integer.valueOf(500);
        c.defencePercent = Integer.valueOf(500);
        c.endHour = Integer.valueOf(24);
        c.alliLevelLimit = Integer.valueOf(1);
        c.alliRankLimit = Integer.valueOf(100);
        c.castleLevelLimit = Integer.valueOf(1);
        c.allianceCrossServerLimit = Integer.valueOf(50);
        c.alliPersonNumberLimit = Integer.valueOf(1);
        c.preTime = Integer.valueOf(1);
        c.startWeek = Integer.valueOf(1);
        c.week = Integer.valueOf(1);
        c.moveCD = Integer.valueOf(30);
        c.themeRankLimit = Integer.valueOf(100);
        c.totalRankLimit = Integer.valueOf(500);
        return c;
    }

    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientWoundReward> getAncientWoundRewardConfs() {
        List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientWoundReward> list =
                new ArrayList<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientWoundReward>();
        for (int i = 1; i <= CAW_TOTAL_TASK_STEPS; i++) {
            com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientWoundReward wr =
                    new com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientWoundReward();
            wr.population = Long.valueOf(CAW_TASK_THRESHOLDS[i - 1]);
            wr.rewards = buildAncientWarTaskRewards(i);
            list.add(wr);
        }
        return list;
    }

    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientConstant getAncientConstantConf() {
        com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientConstant c =
                new com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientConstant();
        c.fogPrice = Arrays.asList(Integer.valueOf(100), Integer.valueOf(200), Integer.valueOf(300));
        c.protectPrice = Arrays.asList(Integer.valueOf(100), Integer.valueOf(200), Integer.valueOf(300));
        c.joinCost = Arrays.asList(Integer.valueOf(0), Integer.valueOf(2000));
        c.joinLv = Arrays.asList(Integer.valueOf(0), Integer.valueOf(CAW_CITY_LV_LIMIT));
        c.joinCount = Integer.valueOf(3);
        c.woundedRewardSoliderLv = Integer.valueOf(1);
        return c;
    }
}
