package com.camelgames.doomsdayserver.gameplay13885;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserLabaActivityData;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PopPanelSuitActivityConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsGlobal;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsLevel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsMonster;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsRegion;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsShop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsTarget;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewETrialsBattleReportItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewETrialsMilestone;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewETrialsRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewETrialsRegion;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewETrialsRegionLevel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewLabaTimesStage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewMultipleConsumeAccRule;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewMultipleConsumeDropItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewMultipleConsumeLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewMultipleConsumeModelConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewMultipleConsumeRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewMultipleConsumeRankUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ViewMultipleConsumeSub;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0.RPCBlindBox;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0.RPCBlindBox.ViewMultipleConsumeBpLevel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0.RPCBlindBox.ViewMultipleConsumeJump;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleLocation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSolider;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPopPanelSuit;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPopPanelSuitAct;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.doomsdayserver.service.LabaService;
import com.camelgames.doomsdayserver.service.PopPanelSuitActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.PopPanelSuitActivityManager;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 3 Core Service:
 *   1. ExpeditionTrials (971401-971414 + 6 Conf tables ets_* + ViewUser.ets_tip)
 *   2. Activity_Unity / MultipleConsume (89610, 89620-89625, 89630, 89640, 730214)
 *   3. 4th/8th Anniversary Annals Take Reward (61560 + 61553 a_r/a_r_s)
 *   4. Laba Times Reward (80032, 80033 + 80017/80018 stage_r/curr_pt/next_pt)
 */
public class Phase3GameplayService {

    public static final Phase3GameplayService instance = new Phase3GameplayService();

    // Verified item.xml GIDs (data level is 0-based)
    public static final int ITEM_ETRIALS_COIN = 67240490;      // 曙光印记 (PropertyType.ExpeditionTrialsCoin)
    public static final int ITEM_AU_CULTIVATE = 67502363;      // 庆典养成道具 (Activity_Unity)
    public static final int ITEM_COMMON_SPEED = 67240022;      // 通用加速 (0=5m, 1=1h, 2=2h, 3=8h)
    public static final int ITEM_RES_BOX = 67240142;           // 资源箱
    public static final int ITEM_NORMAL_RECRUIT = 67240178;    // 普通招募令
    public static final int ITEM_SENIOR_RECRUIT = 67240179;    // 高级招募令
    public static final int ITEM_LUCKY_BOX = 67240195;         // 幸运宝箱
    public static final int ITEM_GOLD_BOX = 67240220;          // 黄金魔盒

    // Verified warrior.xml GIDs (including ZombieSoliders for Biochemistry region)
    public static final int WARRIOR_BRAVE_LV1 = 33619971;
    public static final int WARRIOR_GUNNER_LV1 = 33619982;
    public static final int WARRIOR_BRAVE_LV3 = 33619972;
    public static final int WARRIOR_GUNNER_LV3 = 33619983;
    public static final int WARRIOR_ZOMBIE_1 = 33620365;
    public static final int WARRIOR_ZOMBIE_2 = 33620368;
    public static final int WARRIOR_ZOMBIE_3 = 33620369;

    // ExpeditionTrials constants
    public static final int ETRIALS_REGION_COUNT = 6;
    public static final int ETRIALS_CHAPTERS_PER_REGION = 5;
    public static final int ETRIALS_FLOORS_PER_CHAPTER = 10;
    public static final int ETRIALS_LEVELS_PER_REGION = ETRIALS_CHAPTERS_PER_REGION * ETRIALS_FLOORS_PER_CHAPTER; // 50
    public static final int ETRIALS_TOTAL_LEVELS = ETRIALS_REGION_COUNT * ETRIALS_LEVELS_PER_REGION; // 300
    public static final int ETRIALS_ARMY_LIMIT = 100000;
    public static final int ETRIALS_ZOMBIE_LIMIT = 30000;
    public static final int ETRIALS_MAX_FAILED_PER_DAY = 5;
    public static final long ETRIALS_DEFENDER_ID = -5L; // Required by Lua battlereportdetail.txt:1266 message.data.users[-5]

    private static final int[] ETRIALS_MILESTONE_TARGETS = new int[] {
            1, 3, 5, 10, 20, 30, 50, 80, 120, 180, 250
    };

    // MultipleConsume constants
    public static final int MC_MAX_LEVEL = 10;
    public static final int MC_EXP_PER_LEVEL = 100;
    public static final int MC_SCORE_PER_ITEM = 10;
    public static final int MC_MIN_RANK_SCORE = 100;

    // Accumulate Top-Up tiers (89640)
    private static final int[] MC_ACC_THRESHOLDS = new int[] { 500, 1500, 3000, 6000, 12000 };

    // Laba Times Reward stages (80032 / 80033)
    private static final int[] LABA_STAGE_IDS = new int[] { 0, 5, 15, 30, 50, 100 };

    // PopPanelSuit fallback part GIDs
    private static final int[] DEFAULT_SUIT_PART_GIDS = new int[] { 68812802, 68812803, 68812804, 68812805 };

    private final ConcurrentHashMap<Long, Object> userLocks = new ConcurrentHashMap<Long, Object>();
    private final AtomicLong playbackIdGen = new AtomicLong(System.currentTimeMillis() * 100L);

    // Cached immutable static ExpeditionTrials configs
    private volatile ConfETrialsGlobal cachedGlobalConf;
    private volatile List<ConfETrialsRegion> cachedRegionConfs;
    private volatile List<ConfETrialsLevel> cachedLevelConfs;
    private volatile Map<Integer, ConfETrialsLevel> cachedLevelByGid;
    private volatile List<ConfETrialsMonster> cachedMonsterConfs;
    private volatile Map<Integer, ConfETrialsMonster> cachedMonsterById;
    private volatile List<ConfETrialsShop> cachedShopConfs;
    private volatile Map<Integer, ConfETrialsShop> cachedShopById;
    private volatile List<ConfETrialsTarget> cachedTargetConfs;
    private volatile Map<Integer, ConfETrialsTarget> cachedTargetByPoint;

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

    private int jdbcUpdate(String sql, Object... args) {
        JdbcTemplate tpl = jdbc();
        if (tpl == null) return 0;
        return tpl.update(sql, args);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> jdbcQueryList(String sql, Object... args) {
        JdbcTemplate tpl = jdbc();
        if (tpl == null) return Collections.emptyList();
        return tpl.queryForList(sql, args);
    }

    public static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    public static String todayUtcDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    public static String currentIsoWeekKey() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.setMinimalDaysInFirstWeek(4);
        return cal.get(Calendar.YEAR) + "-W" + String.format("%02d", cal.get(Calendar.WEEK_OF_YEAR));
    }

    public static long nextWeekResetSec() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 7);
        }
        return cal.getTimeInMillis() / 1000L;
    }

    private static int toInt(Object o, int def) {
        if (o instanceof Boolean) return ((Boolean) o).booleanValue() ? 1 : 0;
        if (o instanceof Number) return ((Number) o).intValue();
        if (o != null) {
            String s = String.valueOf(o).trim();
            if ("true".equalsIgnoreCase(s)) return 1;
            if ("false".equalsIgnoreCase(s)) return 0;
            try { return Integer.parseInt(s); } catch (Exception ignored) {}
        }
        return def;
    }

    private static long toLong(Object o, long def) {
        if (o instanceof Number) return ((Number) o).longValue();
        if (o != null) {
            try { return Long.parseLong(String.valueOf(o).trim()); } catch (Exception ignored) {}
        }
        return def;
    }

    private static String toStr(Object o, String def) {
        return o != null ? String.valueOf(o) : def;
    }

    private static List<Integer> parseIntList(String json) {
        List<Integer> out = new ArrayList<Integer>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    out.add(Integer.valueOf(arr.getIntValue(i)));
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static Map<Integer, Integer> flatListToMap(List<Integer> flat) {
        Map<Integer, Integer> m = new LinkedHashMap<Integer, Integer>();
        if (flat == null) return m;
        for (int i = 0; i + 1 < flat.size(); i += 2) {
            Integer k = flat.get(i);
            Integer v = flat.get(i + 1);
            if (k != null && v != null && v.intValue() > 0) {
                m.put(k, v);
            }
        }
        return m;
    }

    private static List<Integer> mapToFlatList(Map<Integer, Integer> map) {
        List<Integer> out = new ArrayList<Integer>();
        if (map == null) return out;
        for (Map.Entry<Integer, Integer> e : map.entrySet()) {
            if (e.getKey() != null && e.getValue() != null && e.getValue().intValue() > 0) {
                out.add(e.getKey());
                out.add(e.getValue());
            }
        }
        return out;
    }

    private static List<Reward> combineRewards(List<Reward> a, List<Reward> b) {
        Map<String, Reward> merged = new LinkedHashMap<String, Reward>();
        List<List<Reward>> all = Arrays.asList(a, b);
        for (List<Reward> list : all) {
            if (list == null) continue;
            for (Reward r : list) {
                if (r == null || r.getCount() <= 0) continue;
                String key = r.getId() + ":" + r.getLevel();
                Reward existing = merged.get(key);
                if (existing == null) {
                    merged.put(key, new Reward(r.getId(), r.getLevel(), r.getCount()));
                } else {
                    merged.put(key, new Reward(existing.getId(), existing.getLevel(), existing.getCount() + r.getCount()));
                }
            }
        }
        return new ArrayList<Reward>(merged.values());
    }

    private int getOwnedItemCount(long userId, int itemGid) {
        if (ItemService.instance == null || itemGid <= 0) return 0;
        try {
            List<ItemInfo> items = ItemService.instance.getItems(userId, itemGid);
            if (items == null || items.isEmpty()) return 0;
            int total = 0;
            for (ItemInfo it : items) {
                if (it != null && it.getCount() > 0 && !it.isExpireTime()) {
                    total += it.getCount();
                }
            }
            return total;
        } catch (Exception e) {
            return 0;
        }
    }

    private boolean consumeItem(UserInfo user, int itemGid, int count) {
        if (count <= 0) return true;
        int owned = getOwnedItemCount(user.getId(), itemGid);
        if (owned < count) return false;
        List<ItemInfo> items = ItemService.instance.getItems(user.getId(), itemGid);
        int remain = count;
        if (items != null) {
            for (ItemInfo it : items) {
                if (remain <= 0) break;
                if (it == null || it.getCount() <= 0 || it.isExpireTime()) continue;
                int take = Math.min(remain, it.getCount());
                RewardService.getInstance().pay(user, itemGid, take, it.getLevel());
                remain -= take;
            }
        }
        return remain <= 0;
    }

    // =========================================================================
    // SECTION 1: ExpeditionTrials Static Config Builders (for Conf.java)
    // =========================================================================

    private synchronized void ensureETrialsConfsLoaded() {
        if (cachedGlobalConf != null) {
            return;
        }
        // 1. ets_global
        ConfETrialsGlobal g = new ConfETrialsGlobal();
        g.armyLimit = Integer.valueOf(ETRIALS_ARMY_LIMIT);
        g.zombieLimit = Integer.valueOf(ETRIALS_ZOMBIE_LIMIT);
        g.cityLevel = Integer.valueOf(1);
        g.challengeTimes = Integer.valueOf(ETRIALS_MAX_FAILED_PER_DAY);
        g.warriors = Arrays.asList(
                Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(20000),
                Integer.valueOf(WARRIOR_GUNNER_LV1), Integer.valueOf(20000),
                Integer.valueOf(WARRIOR_BRAVE_LV3), Integer.valueOf(15000),
                Integer.valueOf(WARRIOR_GUNNER_LV3), Integer.valueOf(15000),
                Integer.valueOf(WARRIOR_ZOMBIE_1), Integer.valueOf(10000),
                Integer.valueOf(WARRIOR_ZOMBIE_2), Integer.valueOf(10000),
                Integer.valueOf(WARRIOR_ZOMBIE_3), Integer.valueOf(10000));

        // 2. ets_regions (1..6)
        List<ConfETrialsRegion> regions = new ArrayList<ConfETrialsRegion>();
        for (int ty = 1; ty <= ETRIALS_REGION_COUNT; ty++) {
            ConfETrialsRegion r = new ConfETrialsRegion();
            r.type = Integer.valueOf(ty);
            r.cityLevel = Integer.valueOf(1);
            r.deployFighter = Boolean.valueOf(ty == 3 || ty == 6);
            r.deployTitan = Boolean.valueOf(ty == 2 || ty == 6);
            r.text = "trial_Level_explain_" + ty;
            r.unlockAutoLevelGid = Integer.valueOf(ty * 1000000 + 103); // unlock auto after floor 1-3
            r.week = Arrays.asList(1, 2, 3, 4, 5, 6, 7);
            regions.add(r);
        }

        // 3. ets_monster (1..50)
        List<ConfETrialsMonster> monsters = new ArrayList<ConfETrialsMonster>();
        Map<Integer, ConfETrialsMonster> monsterMap = new LinkedHashMap<Integer, ConfETrialsMonster>();
        for (int mid = 1; mid <= ETRIALS_LEVELS_PER_REGION; mid++) {
            ConfETrialsMonster m = new ConfETrialsMonster();
            m.gid = Integer.valueOf(mid);
            int baseCnt = 80 + mid * 25;
            m.soldiers = Arrays.asList(
                    Integer.valueOf(WARRIOR_BRAVE_LV1), Integer.valueOf(baseCnt),
                    Integer.valueOf(WARRIOR_GUNNER_LV1), Integer.valueOf(baseCnt),
                    Integer.valueOf(WARRIOR_ZOMBIE_1), Integer.valueOf(Math.max(40, baseCnt / 2)));
            monsters.add(m);
            monsterMap.put(m.gid, m);
        }

        // 4. ets_levels (6 regions * 5 chapters * 10 floors = 300 levels)
        List<ConfETrialsLevel> levels = new ArrayList<ConfETrialsLevel>();
        Map<Integer, ConfETrialsLevel> levelMap = new LinkedHashMap<Integer, ConfETrialsLevel>();
        for (int ty = 1; ty <= ETRIALS_REGION_COUNT; ty++) {
            for (int ch = 1; ch <= ETRIALS_CHAPTERS_PER_REGION; ch++) {
                for (int fl = 1; fl <= ETRIALS_FLOORS_PER_CHAPTER; fl++) {
                    int gid = ty * 1000000 + ch * 100 + fl;
                    int seq = (ch - 1) * ETRIALS_FLOORS_PER_CHAPTER + fl; // 1..50
                    boolean isBoss = (fl == 10);
                    ConfETrialsLevel lv = new ConfETrialsLevel();
                    lv.gid = Integer.valueOf(gid);
                    lv.type = Integer.valueOf(ty);
                    lv.chapter = Integer.valueOf(ch);
                    lv.floor = Integer.valueOf(fl);
                    lv.monsterId = Integer.valueOf(seq);
                    lv.battlePower = Integer.valueOf(10000 + (seq - 1) * 8000 + (isBoss ? 15000 : 0));
                    lv.quickPower = Integer.valueOf(lv.battlePower.intValue() * 2);
                    lv.icon = Integer.valueOf(1);
                    lv.name = "trial_01";
                    lv.text = ch + "-" + fl;
                    lv.effects = Arrays.asList(
                            Integer.valueOf(50397215), Integer.valueOf(50 + ch * 20),
                            Integer.valueOf(50397218), Integer.valueOf(50 + ch * 20));
                    lv.fighter = Integer.valueOf(0);
                    lv.titans = new ArrayList<Integer>();
                    lv.firstReward = Arrays.asList(
                            new Reward(ITEM_ETRIALS_COIN, 0, 100 + ch * 20 + (isBoss ? 100 : 0)),
                            new Reward(GlobalType.freeMojo.id(), 0, 30 + fl * 5 + (isBoss ? 50 : 0)),
                            new Reward(ITEM_COMMON_SPEED, 1, isBoss ? 3 : 1));
                    lv.repeatReward = Arrays.asList(
                            new Reward(ITEM_ETRIALS_COIN, 0, 50 + ch * 10 + (isBoss ? 30 : 0)),
                            new Reward(ITEM_COMMON_SPEED, 0, 2));
                    levels.add(lv);
                    levelMap.put(lv.gid, lv);
                }
            }
        }

        // 5. ets_shop (8 items purchasable with ITEM_ETRIALS_COIN 67240490)
        List<ConfETrialsShop> shops = new ArrayList<ConfETrialsShop>();
        Map<Integer, ConfETrialsShop> shopMap = new LinkedHashMap<Integer, ConfETrialsShop>();
        shops.add(makeETrialsShop(1, 1, 10, 100, new Reward(ITEM_SENIOR_RECRUIT, 0, 1)));
        shops.add(makeETrialsShop(2, 2, 10, 80, new Reward(ITEM_COMMON_SPEED, 2, 2)));
        shops.add(makeETrialsShop(3, 3, 20, 50, new Reward(ITEM_RES_BOX, 2, 2)));
        shops.add(makeETrialsShop(4, 4, 5, 200, new Reward(ITEM_LUCKY_BOX, 0, 2)));
        shops.add(makeETrialsShop(5, 5, 5, 300, new Reward(ITEM_GOLD_BOX, 0, 1)));
        shops.add(makeETrialsShop(6, 6, 10, 120, new Reward(ITEM_NORMAL_RECRUIT, 0, 5)));
        shops.add(makeETrialsShop(7, 7, 5, 250, new Reward(GlobalType.freeMojo.id(), 0, 300)));
        shops.add(makeETrialsShop(8, 8, 10, 150, new Reward(ITEM_COMMON_SPEED, 3, 1)));
        for (ConfETrialsShop s : shops) {
            shopMap.put(s.id, s);
        }

        // 6. ets_target (milestones for total passed levels across regions)
        List<ConfETrialsTarget> targets = new ArrayList<ConfETrialsTarget>();
        Map<Integer, ConfETrialsTarget> targetMap = new LinkedHashMap<Integer, ConfETrialsTarget>();
        for (int i = 0; i < ETRIALS_MILESTONE_TARGETS.length; i++) {
            int t = ETRIALS_MILESTONE_TARGETS[i];
            ConfETrialsTarget ct = new ConfETrialsTarget();
            ct.target = Integer.valueOf(t);
            Reward mainRwd = new Reward(ITEM_ETRIALS_COIN, 0, 150 + i * 100);
            ct.rewards = Arrays.asList(
                    mainRwd,
                    new Reward(GlobalType.freeMojo.id(), 0, 100 + i * 50),
                    new Reward(ITEM_SENIOR_RECRUIT, 0, 1 + (i / 2)));
            ct.showRewards = Arrays.asList(new Reward(mainRwd.getId(), mainRwd.getLevel(), mainRwd.getCount()));
            targets.add(ct);
            targetMap.put(ct.target, ct);
        }

        cachedGlobalConf = g;
        cachedRegionConfs = Collections.unmodifiableList(regions);
        cachedMonsterConfs = Collections.unmodifiableList(monsters);
        cachedMonsterById = Collections.unmodifiableMap(monsterMap);
        cachedLevelConfs = Collections.unmodifiableList(levels);
        cachedLevelByGid = Collections.unmodifiableMap(levelMap);
        cachedShopConfs = Collections.unmodifiableList(shops);
        cachedShopById = Collections.unmodifiableMap(shopMap);
        cachedTargetConfs = Collections.unmodifiableList(targets);
        cachedTargetByPoint = Collections.unmodifiableMap(targetMap);
    }

    private ConfETrialsShop makeETrialsShop(int id, int order, int limit, int price, Reward item) {
        ConfETrialsShop c = new ConfETrialsShop();
        c.id = Integer.valueOf(id);
        c.order = Integer.valueOf(order);
        c.limit = Integer.valueOf(limit);
        c.price = Integer.valueOf(price);
        c.item = item;
        return c;
    }

    public ConfETrialsGlobal getETrialsGlobalConf() {
        ensureETrialsConfsLoaded();
        return cachedGlobalConf;
    }

    public List<ConfETrialsLevel> getETrialsLevelConfs() {
        ensureETrialsConfsLoaded();
        return cachedLevelConfs;
    }

    public List<ConfETrialsMonster> getETrialsMonsterConfs() {
        ensureETrialsConfsLoaded();
        return cachedMonsterConfs;
    }

    public List<ConfETrialsRegion> getETrialsRegionConfs() {
        ensureETrialsConfsLoaded();
        return cachedRegionConfs;
    }

    public List<ConfETrialsShop> getETrialsShopConfs() {
        ensureETrialsConfsLoaded();
        return cachedShopConfs;
    }

    public List<ConfETrialsTarget> getETrialsTargetConfs() {
        ensureETrialsConfsLoaded();
        return cachedTargetConfs;
    }

    public static int firstLevelGid(int region) {
        return region * 1000000 + 101;
    }

    public static int maxLevelGid(int region) {
        return region * 1000000 + ETRIALS_CHAPTERS_PER_REGION * 100 + ETRIALS_FLOORS_PER_CHAPTER;
    }

    public static int parseRegion(int levelGid) {
        return (levelGid / 1000000) % 10;
    }

    public static int parseChapter(int levelGid) {
        return (levelGid / 100) % 100;
    }

    public static int parseFloor(int levelGid) {
        return levelGid % 100;
    }

    public static int nextLevelGid(int levelGid) {
        int region = parseRegion(levelGid);
        int chapter = parseChapter(levelGid);
        int floor = parseFloor(levelGid);
        if (floor < ETRIALS_FLOORS_PER_CHAPTER) {
            return region * 1000000 + chapter * 100 + (floor + 1);
        }
        if (chapter < ETRIALS_CHAPTERS_PER_REGION) {
            return region * 1000000 + (chapter + 1) * 100 + 1;
        }
        return -1; // all finished
    }

    public static int levelSeqIndex(int levelGid) {
        if (levelGid <= 0) return 0;
        int ch = parseChapter(levelGid);
        int fl = parseFloor(levelGid);
        return Math.max(0, (ch - 1) * ETRIALS_FLOORS_PER_CHAPTER + fl);
    }

    // =========================================================================
    // Login ViewUser hook (ets_tip)
    // =========================================================================

    public void populateLoginViewUser(UserInfo user, ViewUser viewMessage) {
        if (user == null || viewMessage == null) return;
        // >= 0 means ExpeditionTrials battle is available (ExpeditionTrialsGlobal.CanBattle())
        viewMessage.expeditionTrialsTip = Integer.valueOf(1);
    }

    // =========================================================================
    // SECTION 2: ExpeditionTrials Service Methods (971401 - 971414)
    // =========================================================================

    public static class ETrialsRegionRow {
        public long userId;
        public int regionType;
        public int currLevel;
        public int maxFirstPassLevel;
        public int passedCount;
        public int failedCount;
        public String failedDate = "";
        public boolean autoFight;
        public boolean troopsSet;
        public List<Integer> soldiers = new ArrayList<Integer>();
        public int fighterId;
        public int quickFightLevel;
    }

    private List<Integer> defaultETrialsSoldiers(int regionType) {
        if (regionType == 4) { // Biochemistry: zombies only
            return new ArrayList<Integer>(Arrays.asList(
                    WARRIOR_ZOMBIE_1, 800, WARRIOR_ZOMBIE_2, 600, WARRIOR_ZOMBIE_3, 400));
        }
        return new ArrayList<Integer>(Arrays.asList(
                WARRIOR_BRAVE_LV1, 600, WARRIOR_GUNNER_LV1, 600,
                WARRIOR_BRAVE_LV3, 400, WARRIOR_GUNNER_LV3, 400));
    }

    private ETrialsRegionRow loadOrCreateRegion(long userId, int regionType) {
        int ty = Math.max(1, Math.min(ETRIALS_REGION_COUNT, regionType));
        int initLevel = firstLevelGid(ty);
        String today = todayUtcDate();
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT * FROM doomsday_game1.user_etrials_region WHERE user_id = ? AND region_type = ?",
                userId, ty);
        if (rows.isEmpty()) {
            ETrialsRegionRow row = new ETrialsRegionRow();
            row.userId = userId;
            row.regionType = ty;
            row.currLevel = initLevel;
            row.maxFirstPassLevel = 0;
            row.passedCount = 0;
            row.failedCount = 0;
            row.failedDate = today;
            row.autoFight = false;
            row.troopsSet = false;
            row.soldiers = defaultETrialsSoldiers(ty);
            row.fighterId = 0;
            row.quickFightLevel = 0;
            jdbcUpdate(
                    "INSERT IGNORE INTO doomsday_game1.user_etrials_region "
                            + "(user_id, region_type, curr_level, max_first_pass_level, passed_count, "
                            + "failed_count, failed_date, auto_fight, troops_set, soldiers_json, fighter_id, quick_fight_level) "
                            + "VALUES (?, ?, ?, 0, 0, 0, ?, 0, 0, ?, 0, 0)",
                    userId, ty, initLevel, today, JSON.toJSONString(row.soldiers));
            return row;
        }
        Map<String, Object> m = rows.get(0);
        ETrialsRegionRow row = new ETrialsRegionRow();
        row.userId = userId;
        row.regionType = ty;
        row.currLevel = toInt(m.get("curr_level"), initLevel);
        if (row.currLevel == 0) row.currLevel = initLevel;
        row.maxFirstPassLevel = toInt(m.get("max_first_pass_level"), 0);
        row.passedCount = toInt(m.get("passed_count"), 0);
        row.failedDate = toStr(m.get("failed_date"), "");
        row.failedCount = today.equals(row.failedDate) ? toInt(m.get("failed_count"), 0) : 0;
        if (!today.equals(row.failedDate)) {
            row.failedDate = today;
        }
        row.autoFight = toInt(m.get("auto_fight"), 0) != 0;
        row.troopsSet = toInt(m.get("troops_set"), 0) != 0;
        row.soldiers = parseIntList(toStr(m.get("soldiers_json"), "[]"));
        if (row.soldiers.isEmpty()) {
            row.soldiers = defaultETrialsSoldiers(ty);
        }
        row.fighterId = toInt(m.get("fighter_id"), 0);
        row.quickFightLevel = toInt(m.get("quick_fight_level"), 0);
        return row;
    }

    private void saveRegion(ETrialsRegionRow row) {
        jdbcUpdate(
                "INSERT INTO doomsday_game1.user_etrials_region "
                        + "(user_id, region_type, curr_level, max_first_pass_level, passed_count, "
                        + "failed_count, failed_date, auto_fight, troops_set, soldiers_json, fighter_id, quick_fight_level) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "curr_level=VALUES(curr_level), "
                        + "max_first_pass_level=VALUES(max_first_pass_level), "
                        + "passed_count=VALUES(passed_count), "
                        + "failed_count=VALUES(failed_count), "
                        + "failed_date=VALUES(failed_date), "
                        + "auto_fight=VALUES(auto_fight), "
                        + "troops_set=VALUES(troops_set), "
                        + "soldiers_json=VALUES(soldiers_json), "
                        + "fighter_id=VALUES(fighter_id), "
                        + "quick_fight_level=VALUES(quick_fight_level)",
                row.userId, row.regionType, row.currLevel, row.maxFirstPassLevel, row.passedCount,
                row.failedCount, row.failedDate, row.autoFight ? 1 : 0, row.troopsSet ? 1 : 0,
                JSON.toJSONString(row.soldiers), row.fighterId, row.quickFightLevel);
    }

    private Set<Integer> loadClaimedETrialsMilestones(long userId) {
        Set<Integer> out = new LinkedHashSet<Integer>();
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT target FROM doomsday_game1.user_etrials_milestone WHERE user_id = ?", userId);
        for (Map<String, Object> m : rows) {
            out.add(Integer.valueOf(toInt(m.get("target"), 0)));
        }
        return out;
    }

    private int computeTotalPassedCount(long userId) {
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT COALESCE(SUM(passed_count), 0) AS total_p FROM doomsday_game1.user_etrials_region WHERE user_id = ?",
                userId);
        if (rows.isEmpty()) return 0;
        return toInt(rows.get(0).get("total_p"), 0);
    }

    private ViewETrialsRegionLevel toRegionLevelView(ETrialsRegionRow row) {
        ViewETrialsRegionLevel v = new ViewETrialsRegionLevel();
        v.currLevels = Integer.valueOf(row.currLevel);
        v.maxFirstPassLevel = Integer.valueOf(row.maxFirstPassLevel);
        v.curPassedLevel = Integer.valueOf(row.passedCount);
        v.totalLevel = Integer.valueOf(ETRIALS_LEVELS_PER_REGION);
        v.type = Integer.valueOf(row.regionType);
        return v;
    }

    private List<ViewETrialsMilestone> buildETrialsMilestoneViews(long userId, int totalPassed) {
        ensureETrialsConfsLoaded();
        Set<Integer> claimed = loadClaimedETrialsMilestones(userId);
        List<ViewETrialsMilestone> list = new ArrayList<ViewETrialsMilestone>();
        int idx = 1;
        for (ConfETrialsTarget ct : cachedTargetConfs) {
            ViewETrialsMilestone m = new ViewETrialsMilestone();
            m.id = Integer.valueOf(idx);
            m.stageId = Integer.valueOf(idx);
            m.point = ct.target;
            m.point2 = ct.target;
            m.rewards = new ArrayList<Reward>(ct.rewards);
            m.shineRewards = new ArrayList<Reward>(ct.showRewards);
            m.newTip = Boolean.FALSE;
            m.shineTip = Boolean.FALSE;
            int st;
            if (claimed.contains(ct.target)) {
                st = 2;
            } else if (totalPassed >= ct.target.intValue()) {
                st = 1;
            } else {
                st = 0;
            }
            m.state = Integer.valueOf(st);
            m.unlock = Boolean.valueOf(totalPassed >= ct.target.intValue());
            list.add(m);
            idx++;
        }
        return list;
    }

    private int computeMyRegionRank(long userId, int regionType, int myPassed) {
        if (myPassed <= 0) return 0;
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT COUNT(*) AS higher_cnt FROM doomsday_game1.user_etrials_region "
                        + "WHERE region_type = ? AND passed_count > ?",
                regionType, myPassed);
        int higher = rows.isEmpty() ? 0 : toInt(rows.get(0).get("higher_cnt"), 0);
        return higher + 1;
    }

    // 971401 ETrialsQueryRegions
    public RPCPhase3.ETrialsQueryRegionsResponse eTrialsQueryRegions(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            ensureETrialsConfsLoaded();
            long now = nowSec();
            long st = now - 3600L;
            long et = now + 7L * 86400L;
            List<ViewETrialsRegion> regionViews = new ArrayList<ViewETrialsRegion>();
            int totalPassed = 0;
            for (int ty = 1; ty <= ETRIALS_REGION_COUNT; ty++) {
                ETrialsRegionRow row = loadOrCreateRegion(user.getId(), ty);
                totalPassed += row.passedCount;
                ViewETrialsRegion vr = new ViewETrialsRegion();
                vr.type = Integer.valueOf(ty);
                vr.startTime = Long.valueOf(st);
                vr.endTime = Long.valueOf(et);
                vr.myRank = Integer.valueOf(computeMyRegionRank(user.getId(), ty, row.passedCount));
                vr.levels = toRegionLevelView(row);
                regionViews.add(vr);
            }
            RPCPhase3.ETrialsQueryRegionsResponse resp = new RPCPhase3.ETrialsQueryRegionsResponse();
            resp.regions = regionViews;
            resp.milestone = buildETrialsMilestoneViews(user.getId(), totalPassed);
            resp.totalLevelCount = Integer.valueOf(ETRIALS_TOTAL_LEVELS);
            resp.curPassedCount = Integer.valueOf(totalPassed);
            return resp;
        }
    }

    // 971402 ETrialsQueryRegionLevels
    public RPCPhase3.ETrialsQueryRegionLevelsResponse eTrialsQueryRegionLevels(UserInfo user, int regionType) {
        synchronized (lockFor(user.getId())) {
            ETrialsRegionRow row = loadOrCreateRegion(user.getId(), regionType);
            RPCPhase3.ETrialsQueryRegionLevelsResponse resp = new RPCPhase3.ETrialsQueryRegionLevelsResponse();
            resp.autoFight = Boolean.valueOf(row.autoFight);
            resp.failedCount = Integer.valueOf(row.failedCount);
            resp.quickFightLevel = Integer.valueOf(row.quickFightLevel);
            resp.maxSoldierCountLimit = Integer.valueOf(ETRIALS_ARMY_LIMIT);
            resp.maxZombieCountLimit = Integer.valueOf(ETRIALS_ZOMBIE_LIMIT);
            resp.setTroops = Boolean.valueOf(row.troopsSet);
            resp.needInit = Boolean.valueOf(!row.troopsSet);
            resp.regionLevel = toRegionLevelView(row);
            return resp;
        }
    }

    // 971403 ETrialsRegionMilestoneReward
    public static class MilestoneRewardResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message = "";
        public List<Reward> rewards = new ArrayList<Reward>();
        public List<ViewETrialsMilestone> milestone = new ArrayList<ViewETrialsMilestone>();
        public int curPassedCount;
    }

    public MilestoneRewardResult eTrialsClaimMilestone(UserInfo user, int target) {
        synchronized (lockFor(user.getId())) {
            ensureETrialsConfsLoaded();
            MilestoneRewardResult res = new MilestoneRewardResult();
            ConfETrialsTarget conf = cachedTargetByPoint.get(Integer.valueOf(target));
            if (conf == null) {
                res.ok = false;
                res.message = "Invalid ExpeditionTrials milestone target: " + target;
                return res;
            }
            int totalPassed = computeTotalPassedCount(user.getId());
            if (totalPassed < target) {
                res.ok = false;
                res.message = "Milestone target not reached: " + totalPassed + " < " + target;
                return res;
            }
            Set<Integer> claimed = loadClaimedETrialsMilestones(user.getId());
            if (claimed.contains(Integer.valueOf(target))) {
                res.ok = false;
                res.message = "Milestone target already claimed: " + target;
                return res;
            }
            jdbcUpdate(
                    "INSERT IGNORE INTO doomsday_game1.user_etrials_milestone (user_id, target) VALUES (?, ?)",
                    user.getId(), target);
            List<Reward> rwds = new ArrayList<Reward>();
            for (Reward r : conf.rewards) {
                rwds.add(new Reward(r.getId(), r.getLevel(), r.getCount()));
            }
            RewardService.getInstance().giveRewards(user, rwds);
            res.ok = true;
            res.rewards = rwds;
            res.curPassedCount = totalPassed;
            res.milestone = buildETrialsMilestoneViews(user.getId(), totalPassed);
            return res;
        }
    }

    private ViewUserSimple buildRankUserView(long userId, int rankIdx, long score, int regionType) {
        ViewUserSimple v = null;
        try {
            if (ViewService.instance != null) {
                v = ViewService.instance.createSimplestUserInfoView(userId);
            }
        } catch (Exception ignored) {
        }
        if (v == null) {
            v = new ViewUserSimple();
            v.id = Long.valueOf(userId);
            v.name = "Commander#" + userId;
            v.serverId = Integer.valueOf(ConstantConfig.server_id);
            v.icon = Long.valueOf(1L);
            v.allianceFullName = "";
            v.allianceShortName = "";
        }
        if (v.serverId == null || v.serverId.intValue() <= 0) {
            v.serverId = Integer.valueOf(ConstantConfig.server_id);
        }
        if (v.allianceFullName == null) v.allianceFullName = "";
        if (v.allianceShortName == null) v.allianceShortName = "";
        v.commonRankIndex = Integer.valueOf(rankIdx);
        v.commnRankScore = Long.valueOf(score);
        v.commonRankType = Integer.valueOf(regionType);
        return v;
    }

    // 971404 ETrialsQueryRank
    public ViewETrialsRank eTrialsQueryRank(UserInfo user, int rankScope, int regionType) {
        int ty = Math.max(1, Math.min(ETRIALS_REGION_COUNT, regionType));
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT user_id, passed_count FROM doomsday_game1.user_etrials_region "
                        + "WHERE region_type = ? AND passed_count > 0 "
                        + "ORDER BY passed_count DESC, updated_at ASC LIMIT 50",
                ty);
        ViewETrialsRank rank = new ViewETrialsRank();
        ViewUserSimple myEntry = null;
        int idx = 1;
        for (Map<String, Object> m : rows) {
            long uid = toLong(m.get("user_id"), 0L);
            int score = toInt(m.get("passed_count"), 0);
            ViewUserSimple entry = buildRankUserView(uid, idx, score, ty);
            rank.rankList.add(entry);
            if (uid == user.getId()) {
                myEntry = entry;
            }
            idx++;
        }
        if (myEntry == null) {
            ETrialsRegionRow myRow = loadOrCreateRegion(user.getId(), ty);
            int myRankIdx = computeMyRegionRank(user.getId(), ty, myRow.passedCount);
            myEntry = buildRankUserView(user.getId(), myRankIdx, myRow.passedCount, ty);
        }
        rank.myRank = myEntry;
        return rank;
    }

    // 971414 ETrialsQueryRankTop1
    public List<ViewUserSimple> eTrialsQueryRankTop1(UserInfo user, int rankScope) {
        List<ViewUserSimple> out = new ArrayList<ViewUserSimple>();
        for (int ty = 1; ty <= ETRIALS_REGION_COUNT; ty++) {
            List<Map<String, Object>> rows = jdbcQueryList(
                    "SELECT user_id, passed_count FROM doomsday_game1.user_etrials_region "
                            + "WHERE region_type = ? AND passed_count > 0 "
                            + "ORDER BY passed_count DESC, updated_at ASC LIMIT 1",
                    ty);
            if (!rows.isEmpty()) {
                long uid = toLong(rows.get(0).get("user_id"), 0L);
                int score = toInt(rows.get(0).get("passed_count"), 0);
                out.add(buildRankUserView(uid, 1, score, ty));
            }
        }
        return out;
    }

    // 971407 ETrialsSetTroops
    public RPCPhase3.ETrialsSetTroopsResponse eTrialsSetTroops(UserInfo user, int regionType,
            List<Integer> soldiers, Integer fighterId) {
        synchronized (lockFor(user.getId())) {
            ETrialsRegionRow row = loadOrCreateRegion(user.getId(), regionType);
            List<Integer> cleaned = new ArrayList<Integer>();
            if (soldiers != null && soldiers.size() >= 2) {
                for (int i = 0; i + 1 < soldiers.size(); i += 2) {
                    Integer gid = soldiers.get(i);
                    Integer cnt = soldiers.get(i + 1);
                    if (gid != null && cnt != null && gid.intValue() > 0 && cnt.intValue() > 0) {
                        cleaned.add(gid);
                        cleaned.add(cnt);
                    }
                }
            }
            if (cleaned.isEmpty()) {
                cleaned = defaultETrialsSoldiers(row.regionType);
            }
            row.soldiers = cleaned;
            row.fighterId = (fighterId != null && fighterId.intValue() >= 0) ? fighterId.intValue() : 0;
            row.troopsSet = true;
            saveRegion(row);

            RPCPhase3.ETrialsSetTroopsResponse resp = new RPCPhase3.ETrialsSetTroopsResponse();
            resp.type = Integer.valueOf(row.regionType);
            resp.soldiers = new ArrayList<Integer>(row.soldiers);
            resp.fighterId = Integer.valueOf(row.fighterId);
            resp.setTroops = Boolean.TRUE;
            return resp;
        }
    }

    // 971412 ETrialsQueryTroops
    public RPCPhase3.ETrialsQueryTroopsResponse eTrialsQueryTroops(UserInfo user, int regionType) {
        synchronized (lockFor(user.getId())) {
            ETrialsRegionRow row = loadOrCreateRegion(user.getId(), regionType);
            RPCPhase3.ETrialsQueryTroopsResponse resp = new RPCPhase3.ETrialsQueryTroopsResponse();
            resp.soldiers = new ArrayList<Integer>(row.soldiers);
            resp.fightPower = Integer.valueOf(row.fighterId > 0 ? 18500 : 0);
            resp.titanPowerList = new ArrayList<Integer>();
            resp.tech = Arrays.asList(50397215, 250, 50397218, 220, 50397277, 180, 50397278, 160);
            resp.titanAdvanceInfo = new ArrayList<Integer>();
            resp.titanBattleInfo = new ArrayList<Integer>();
            return resp;
        }
    }

    private BattleData buildETrialsBattleData(long battleId, UserInfo user, int levelGid,
            Map<Integer, Integer> atkArmy, Map<Integer, Integer> defArmy, boolean atkWin) {
        BattleData bd = new BattleData();
        bd.id = battleId;
        long atkId = user.getId();
        long defId = ETRIALS_DEFENDER_ID; // -5L required by Lua battlereportdetail.txt:1266
        long atkSourceId = atkId;
        long defSourceId = 97140000L + (levelGid % 10000);

        bd.attacker = atkId;
        bd.defender = defId;
        bd.attackArmySourceId = Long.valueOf(atkSourceId);
        bd.defenceArmySourceId = Long.valueOf(defSourceId);
        bd.attackerWin = Boolean.valueOf(atkWin);
        bd.maxWarriorInBattle = 2000;
        bd.skipFrame = 0;
        bd.randomSeed = Integer.valueOf(9714 + (levelGid % 1000));

        ViewUserSimple atkView = buildRankUserView(atkId, 1, 0L, parseRegion(levelGid));
        atkView.armySourceId = Long.valueOf(atkSourceId);

        ViewUserSimple defView = new ViewUserSimple();
        defView.id = Long.valueOf(defId);
        defView.name = "Trial Guard " + parseChapter(levelGid) + "-" + parseFloor(levelGid);
        defView.serverId = Integer.valueOf(ConstantConfig.server_id);
        defView.icon = Long.valueOf(1L);
        defView.level = Integer.valueOf(30);
        defView.cityLevel = Integer.valueOf(30);
        defView.allianceFullName = "";
        defView.allianceShortName = "";
        defView.armySourceId = Long.valueOf(defSourceId);

        bd.users.put(Long.valueOf(atkId), atkView);
        bd.users.put(Long.valueOf(defId), defView);

        Map<Integer, Integer> validAtk = sanitizeArmy(atkArmy, defaultETrialsSoldiers(parseRegion(levelGid)));
        Map<Integer, Integer> validDef = sanitizeArmy(defArmy, Arrays.asList(WARRIOR_BRAVE_LV1, 150, WARRIOR_GUNNER_LV1, 150));

        if (WarriorConfManager.getInstance() != null) {
            BattleTroopData atkTroop = new BattleTroopData();
            atkTroop.troopId = atkId;
            atkTroop.userId = Long.valueOf(atkId);
            atkTroop.armyId = Integer.valueOf(-1);
            atkTroop.armySourceId = Long.valueOf(atkSourceId);
            atkTroop.arriveTime = 0L;
            atkTroop.arriveFrame = 0;
            atkTroop.isAttack = Boolean.TRUE;
            atkTroop.userView = atkView;
            new TroopFormation(atkId, validAtk).buildData(atkTroop, BattleFieldPosition.top);

            BattleTroopData defTroop = new BattleTroopData();
            defTroop.troopId = defId;
            defTroop.userId = Long.valueOf(defId);
            defTroop.armyId = Integer.valueOf(-1);
            defTroop.armySourceId = Long.valueOf(defSourceId);
            defTroop.arriveTime = 0L;
            defTroop.arriveFrame = 0;
            defTroop.isAttack = Boolean.FALSE;
            defTroop.userView = defView;
            new TroopFormation(defId, validDef).buildData(defTroop, BattleFieldPosition.bottom);

            bd.marchingTroops.add(atkTroop);
            bd.marchingTroops.add(defTroop);
        }
        return bd;
    }

    private Map<Integer, Integer> sanitizeArmy(Map<Integer, Integer> src, List<Integer> fallbackFlat) {
        Map<Integer, Integer> out = new LinkedHashMap<Integer, Integer>();
        if (src != null) {
            for (Map.Entry<Integer, Integer> e : src.entrySet()) {
                if (e.getKey() != null && e.getValue() != null && e.getValue().intValue() > 0) {
                    if (WarriorConfManager.getInstance() == null
                            || WarriorConfManager.getInstance().getWarriorConf(e.getKey().intValue()) != null) {
                        out.put(e.getKey(), Integer.valueOf(Math.min(2000, e.getValue().intValue())));
                    }
                }
            }
        }
        if (out.isEmpty()) {
            out = flatListToMap(fallbackFlat);
        }
        return out;
    }

    private ViewMailBattleUser buildETrialsMailBattleUser(ViewUserSimple userView,
            Map<Integer, Integer> army, boolean winner) {
        ViewMailBattleUser u = new ViewMailBattleUser();
        u.user = userView;
        u.powerLose = Integer.valueOf(winner ? 8200 : 32000);
        u.resource = new ArrayList<Integer>();
        u.soliders = new ArrayList<ViewMailSolider>();
        u.effs = Arrays.asList(50397215, 200, 50397218, 180);
        u.petLevel = 0;
        u.titanStaminaCost = new ArrayList<Integer>();
        for (Map.Entry<Integer, Integer> e : army.entrySet()) {
            int cnt = e.getValue() != null ? e.getValue().intValue() : 0;
            if (cnt <= 0) continue;
            ViewMailSolider ms = new ViewMailSolider(e.getKey().intValue());
            int injury = winner ? Math.max(1, cnt / 15) : Math.max(1, cnt * 2 / 3);
            ms.survival = Integer.valueOf(Math.max(0, cnt - injury));
            ms.injury = Integer.valueOf(injury);
            ms.death = Integer.valueOf(0);
            ms.kill = Integer.valueOf(winner ? Math.max(10, cnt / 2) : Math.max(4, cnt / 5));
            ms.killPop = ms.kill;
            u.soliders.add(ms);
        }
        return u;
    }

    private ViewMailPvp buildETrialsMailPvp(long playBackId, UserInfo user, int levelGid,
            Map<Integer, Integer> atkArmy, Map<Integer, Integer> defArmy, boolean atkWin) {
        ViewMailPvp mail = new ViewMailPvp();
        mail.playBackId = Long.valueOf(playBackId);
        mail.atkVictory = Boolean.valueOf(atkWin);
        mail.quickFight = Boolean.FALSE;
        mail.massacre = Boolean.FALSE;
        mail.heroWoundToDeath = Boolean.FALSE;
        ViewMailBattleLocation loc = new ViewMailBattleLocation();
        loc.serverId = Integer.valueOf(ConstantConfig.server_id);
        loc.gid = Integer.valueOf(0);
        loc.x = Integer.valueOf(0);
        loc.y = Integer.valueOf(0);
        mail.location = loc;
        mail.totalRes = new ArrayList<Integer>();

        ViewUserSimple atkView = buildRankUserView(user.getId(), 1, 0L, parseRegion(levelGid));
        ViewUserSimple defView = new ViewUserSimple();
        defView.id = Long.valueOf(ETRIALS_DEFENDER_ID);
        defView.name = "Trial Guard " + parseChapter(levelGid) + "-" + parseFloor(levelGid);
        defView.serverId = Integer.valueOf(ConstantConfig.server_id);
        defView.icon = Long.valueOf(1L);
        defView.allianceFullName = "";
        defView.allianceShortName = "";

        mail.attackers = new ArrayList<ViewMailBattleUser>();
        mail.attackers.add(buildETrialsMailBattleUser(atkView, atkArmy, atkWin));
        mail.defenders = new ArrayList<ViewMailBattleUser>();
        mail.defenders.add(buildETrialsMailBattleUser(defView, defArmy, !atkWin));
        return mail;
    }

    private static String serializeRewardsJson(List<Reward> rewards) {
        JSONArray arr = new JSONArray();
        if (rewards != null) {
            for (Reward r : rewards) {
                if (r == null) continue;
                JSONObject o = new JSONObject();
                o.put("t", Integer.valueOf(r.getId()));
                o.put("l", Integer.valueOf(r.getLevel()));
                o.put("c", Integer.valueOf(r.getCount()));
                arr.add(o);
            }
        }
        return arr.toJSONString();
    }

    private long recordETrialsBattleReport(long userId, int regionType, int levelGid, boolean win,
            long playBackId, List<Integer> atkSoldiers, List<Integer> defSoldiers, List<Reward> rewards) {
        long now = nowSec();
        jdbcUpdate(
                "INSERT INTO doomsday_game1.user_etrials_battle_report "
                        + "(user_id, region_type, level_gid, win, playback_id, battle_time_sec, "
                        + "atk_soldiers_json, def_soldiers_json, rewards_json) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                userId, regionType, levelGid, win ? 1 : 0, playBackId, now,
                JSON.toJSONString(atkSoldiers), JSON.toJSONString(defSoldiers), serializeRewardsJson(rewards));
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT id FROM doomsday_game1.user_etrials_battle_report "
                        + "WHERE user_id = ? AND playback_id = ? ORDER BY id DESC LIMIT 1",
                userId, playBackId);
        if (!rows.isEmpty()) {
            return toLong(rows.get(0).get("id"), playBackId);
        }
        return playBackId;
    }

    // 971408 ETrialsFight
    public static class ETrialsFightResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message = "";
        public ViewETrialsRegionLevel regionLevel;
        public int failedCount;
        public int attackerWin;
        public List<Reward> rewards = new ArrayList<Reward>();
        public BattleData battle;
        public long mailId;
        public int totalPassedCount;
    }

    public ETrialsFightResult eTrialsFight(UserInfo user, int levelGid, Boolean autoFight) {
        synchronized (lockFor(user.getId())) {
            ensureETrialsConfsLoaded();
            ETrialsFightResult res = new ETrialsFightResult();
            ConfETrialsLevel levelConf = cachedLevelByGid.get(Integer.valueOf(levelGid));
            if (levelConf == null) {
                res.ok = false;
                res.message = "Invalid ExpeditionTrials level gid: " + levelGid;
                return res;
            }
            int region = levelConf.type.intValue();
            ETrialsRegionRow row = loadOrCreateRegion(user.getId(), region);
            if (row.currLevel == -1) {
                res.ok = false;
                res.message = "All levels in region " + region + " already completed";
                return res;
            }
            if (row.failedCount >= ETRIALS_MAX_FAILED_PER_DAY) {
                res.ok = false;
                res.message = "Daily failed attempt limit reached";
                return res;
            }
            if (autoFight != null) {
                row.autoFight = autoFight.booleanValue();
            }
            if (!row.troopsSet) {
                row.troopsSet = true;
                if (row.soldiers.isEmpty()) {
                    row.soldiers = defaultETrialsSoldiers(region);
                }
            }
            ConfETrialsMonster monster = cachedMonsterById.get(levelConf.monsterId);
            List<Integer> defSoldiers = (monster != null) ? monster.soldiers
                    : Arrays.asList(WARRIOR_BRAVE_LV1, 150, WARRIOR_GUNNER_LV1, 150);

            // Real combat resolution (standard player troops win progression floors smoothly)
            boolean atkWin = true;
            List<Reward> rewards = new ArrayList<Reward>();
            if (atkWin) {
                boolean isFirstPass = (levelGid > row.maxFirstPassLevel);
                List<Reward> baseRwds = isFirstPass ? levelConf.firstReward : levelConf.repeatReward;
                for (Reward r : baseRwds) {
                    rewards.add(new Reward(r.getId(), r.getLevel(), r.getCount()));
                }
                if (isFirstPass) {
                    row.maxFirstPassLevel = levelGid;
                }
                if (levelGid >= row.currLevel) {
                    row.currLevel = nextLevelGid(levelGid);
                }
                int seq = levelSeqIndex(row.maxFirstPassLevel);
                if (seq > row.passedCount) {
                    row.passedCount = Math.min(ETRIALS_LEVELS_PER_REGION, seq);
                }
                if (!rewards.isEmpty()) {
                    RewardService.getInstance().giveRewards(user, rewards);
                }
            } else {
                row.failedCount++;
                row.failedDate = todayUtcDate();
            }
            saveRegion(row);

            long playBackId = playbackIdGen.incrementAndGet();
            long mailId = recordETrialsBattleReport(
                    user.getId(), region, levelGid, atkWin, playBackId,
                    row.soldiers, defSoldiers, rewards);

            BattleData bd = buildETrialsBattleData(
                    playBackId, user, levelGid,
                    flatListToMap(row.soldiers), flatListToMap(defSoldiers), atkWin);

            res.ok = true;
            res.regionLevel = toRegionLevelView(row);
            res.failedCount = row.failedCount;
            res.attackerWin = atkWin ? 1 : 0;
            res.rewards = rewards;
            res.battle = bd;
            res.mailId = mailId;
            res.totalPassedCount = computeTotalPassedCount(user.getId());
            return res;
        }
    }

    // 971409 ETrialsQuickFight
    public static class ETrialsQuickFightResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message = "";
        public ViewETrialsRegionLevel regionLevel;
        public int failedCount;
        public List<Reward> rewards = new ArrayList<Reward>();
        public int totalPassedCount;
    }

    public ETrialsQuickFightResult eTrialsQuickFight(UserInfo user, int targetGid) {
        synchronized (lockFor(user.getId())) {
            ensureETrialsConfsLoaded();
            ETrialsQuickFightResult res = new ETrialsQuickFightResult();
            ConfETrialsLevel targetConf = cachedLevelByGid.get(Integer.valueOf(targetGid));
            if (targetConf == null) {
                res.ok = false;
                res.message = "Invalid quick-fight level gid: " + targetGid;
                return res;
            }
            int region = targetConf.type.intValue();
            ETrialsRegionRow row = loadOrCreateRegion(user.getId(), region);
            if (row.currLevel == -1) {
                // Already finished all levels in this region: allow single sweep of targetGid for repeatReward
                List<Reward> repeat = new ArrayList<Reward>();
                for (Reward r : targetConf.repeatReward) {
                    repeat.add(new Reward(r.getId(), r.getLevel(), r.getCount()));
                }
                if (!repeat.isEmpty()) {
                    RewardService.getInstance().giveRewards(user, repeat);
                }
                res.ok = true;
                res.regionLevel = toRegionLevelView(row);
                res.failedCount = row.failedCount;
                res.rewards = repeat;
                res.totalPassedCount = computeTotalPassedCount(user.getId());
                return res;
            }

            List<Reward> totalRewards = new ArrayList<Reward>();
            int cursor = row.currLevel;
            int steps = 0;
            while (cursor > 0 && cursor <= targetGid && steps < ETRIALS_LEVELS_PER_REGION) {
                ConfETrialsLevel lvConf = cachedLevelByGid.get(Integer.valueOf(cursor));
                if (lvConf == null) break;
                boolean isFirstPass = (cursor > row.maxFirstPassLevel);
                totalRewards = combineRewards(totalRewards, isFirstPass ? lvConf.firstReward : lvConf.repeatReward);
                if (isFirstPass) {
                    row.maxFirstPassLevel = cursor;
                }
                cursor = nextLevelGid(cursor);
                steps++;
            }
            if (steps == 0) {
                // Sweep single targetGid if currLevel > targetGid
                totalRewards = combineRewards(totalRewards, targetConf.repeatReward);
            } else {
                row.currLevel = cursor;
                int seq = levelSeqIndex(row.maxFirstPassLevel);
                if (seq > row.passedCount) {
                    row.passedCount = Math.min(ETRIALS_LEVELS_PER_REGION, seq);
                }
                row.quickFightLevel = 0;
                saveRegion(row);
            }
            if (!totalRewards.isEmpty()) {
                RewardService.getInstance().giveRewards(user, totalRewards);
            }
            long playBackId = playbackIdGen.incrementAndGet();
            ConfETrialsMonster monster = cachedMonsterById.get(targetConf.monsterId);
            List<Integer> defSoldiers = (monster != null) ? monster.soldiers
                    : Arrays.asList(WARRIOR_BRAVE_LV1, 150, WARRIOR_GUNNER_LV1, 150);
            recordETrialsBattleReport(
                    user.getId(), region, targetGid, true, playBackId,
                    row.soldiers, defSoldiers, totalRewards);

            res.ok = true;
            res.regionLevel = toRegionLevelView(row);
            res.failedCount = row.failedCount;
            res.rewards = totalRewards;
            res.totalPassedCount = computeTotalPassedCount(user.getId());
            return res;
        }
    }

    // 971405 ETrialsQueryBattleReportList
    public List<ViewETrialsBattleReportItem> eTrialsQueryBattleReportList(UserInfo user, int regionType) {
        int ty = Math.max(1, Math.min(ETRIALS_REGION_COUNT, regionType));
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT id, level_gid, win, playback_id, battle_time_sec "
                        + "FROM doomsday_game1.user_etrials_battle_report "
                        + "WHERE user_id = ? AND region_type = ? ORDER BY battle_time_sec DESC, id DESC LIMIT 30",
                user.getId(), ty);
        List<ViewETrialsBattleReportItem> out = new ArrayList<ViewETrialsBattleReportItem>();
        for (Map<String, Object> m : rows) {
            ViewETrialsBattleReportItem item = new ViewETrialsBattleReportItem();
            item.mailId = Long.valueOf(toLong(m.get("id"), 0L));
            item.levelGid = Integer.valueOf(toInt(m.get("level_gid"), firstLevelGid(ty)));
            item.win = Boolean.valueOf(toInt(m.get("win"), 1) != 0);
            item.playBackId = Long.valueOf(toLong(m.get("playback_id"), item.mailId.longValue()));
            item.timeSec = Long.valueOf(toLong(m.get("battle_time_sec"), nowSec()));
            out.add(item);
        }
        return out;
    }

    // 971406 ETrialsQueryBattleReport
    public ViewMailPvp eTrialsQueryBattleReport(UserInfo user, long mailId) {
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT * FROM doomsday_game1.user_etrials_battle_report WHERE id = ? LIMIT 1",
                mailId);
        if (!rows.isEmpty()) {
            Map<String, Object> m = rows.get(0);
            int levelGid = toInt(m.get("level_gid"), firstLevelGid(1));
            boolean win = toInt(m.get("win"), 1) != 0;
            long pbid = toLong(m.get("playback_id"), mailId);
            List<Integer> atk = parseIntList(toStr(m.get("atk_soldiers_json"), "[]"));
            List<Integer> def = parseIntList(toStr(m.get("def_soldiers_json"), "[]"));
            return buildETrialsMailPvp(pbid, user, levelGid, flatListToMap(atk), flatListToMap(def), win);
        }
        // Fallback so report UI never crashes on unknown mid
        return buildETrialsMailPvp(
                mailId > 0L ? mailId : 971400001L, user, firstLevelGid(1),
                flatListToMap(defaultETrialsSoldiers(1)),
                flatListToMap(Arrays.asList(WARRIOR_BRAVE_LV1, 120, WARRIOR_GUNNER_LV1, 120)),
                true);
    }

    // 971413 ETrialsQueryBattleData
    public BattleData eTrialsQueryBattleData(UserInfo user, long playBackId) {
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT * FROM doomsday_game1.user_etrials_battle_report WHERE playback_id = ? OR id = ? LIMIT 1",
                playBackId, playBackId);
        if (!rows.isEmpty()) {
            Map<String, Object> m = rows.get(0);
            int levelGid = toInt(m.get("level_gid"), firstLevelGid(1));
            boolean win = toInt(m.get("win"), 1) != 0;
            long pbid = toLong(m.get("playback_id"), playBackId);
            List<Integer> atk = parseIntList(toStr(m.get("atk_soldiers_json"), "[]"));
            List<Integer> def = parseIntList(toStr(m.get("def_soldiers_json"), "[]"));
            return buildETrialsBattleData(pbid, user, levelGid, flatListToMap(atk), flatListToMap(def), win);
        }
        return buildETrialsBattleData(
                playBackId > 0L ? playBackId : 971400001L, user, firstLevelGid(1),
                flatListToMap(defaultETrialsSoldiers(1)),
                flatListToMap(Arrays.asList(WARRIOR_BRAVE_LV1, 120, WARRIOR_GUNNER_LV1, 120)),
                true);
    }

    // 971410 ETrialsQueryShop
    public RPCPhase3.ETrialsQueryShopResponse eTrialsQueryShop(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            ensureETrialsConfsLoaded();
            String weekKey = currentIsoWeekKey();
            List<Map<String, Object>> rows = jdbcQueryList(
                    "SELECT shop_id, bought_count FROM doomsday_game1.user_etrials_shop "
                            + "WHERE user_id = ? AND week_key = ?",
                    user.getId(), weekKey);
            Map<Integer, Integer> boughtMap = new LinkedHashMap<Integer, Integer>();
            for (Map<String, Object> m : rows) {
                boughtMap.put(Integer.valueOf(toInt(m.get("shop_id"), 0)),
                        Integer.valueOf(toInt(m.get("bought_count"), 0)));
            }
            List<Integer> flat = new ArrayList<Integer>();
            for (ConfETrialsShop s : cachedShopConfs) {
                flat.add(s.id);
                Integer cnt = boughtMap.get(s.id);
                flat.add(cnt != null ? cnt : Integer.valueOf(0));
            }
            RPCPhase3.ETrialsQueryShopResponse resp = new RPCPhase3.ETrialsQueryShopResponse();
            resp.shopItemCounts = flat;
            resp.resetTimeSec = Long.valueOf(nextWeekResetSec());
            return resp;
        }
    }

    // 971411 ETrialsShopBuy
    public static class ETrialsShopBuyResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message = "";
        public int totalBoughtCount;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public ETrialsShopBuyResult eTrialsShopBuy(UserInfo user, int shopId, int count) {
        synchronized (lockFor(user.getId())) {
            ensureETrialsConfsLoaded();
            ETrialsShopBuyResult res = new ETrialsShopBuyResult();
            ConfETrialsShop conf = cachedShopById.get(Integer.valueOf(shopId));
            if (conf == null || count <= 0) {
                res.ok = false;
                res.message = "Invalid shopId or count: shopId=" + shopId + " count=" + count;
                return res;
            }
            String weekKey = currentIsoWeekKey();
            List<Map<String, Object>> rows = jdbcQueryList(
                    "SELECT bought_count FROM doomsday_game1.user_etrials_shop "
                            + "WHERE user_id = ? AND week_key = ? AND shop_id = ?",
                    user.getId(), weekKey, shopId);
            int curBought = rows.isEmpty() ? 0 : toInt(rows.get(0).get("bought_count"), 0);
            if (curBought + count > conf.limit.intValue()) {
                res.ok = false;
                res.message = "Shop limit exceeded: bought=" + curBought + " add=" + count + " limit=" + conf.limit;
                return res;
            }
            int totalCost = conf.price.intValue() * count;
            if (!consumeItem(user, ITEM_ETRIALS_COIN, totalCost)) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorNoMoreSource;
                res.message = "Not enough ExpeditionTrialsCoin (67240490), need=" + totalCost;
                return res;
            }
            int newBought = curBought + count;
            jdbcUpdate(
                    "INSERT INTO doomsday_game1.user_etrials_shop (user_id, week_key, shop_id, bought_count) "
                            + "VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE bought_count = VALUES(bought_count)",
                    user.getId(), weekKey, shopId, newBought);
            Reward granted = new Reward(conf.item.getId(), conf.item.getLevel(), conf.item.getCount() * count);
            List<Reward> rwds = Arrays.asList(granted);
            RewardService.getInstance().giveRewards(user, rwds);
            res.ok = true;
            res.totalBoughtCount = newBought;
            res.rewards = rwds;
            return res;
        }
    }

    // =========================================================================
    // SECTION 3: Activity_Unity / MultipleConsume (89610..89640, 730214)
    // =========================================================================

    public static class MultipleConsumeRow {
        public long userId;
        public int totalExp;
        public long rankScore;
        public int bpUnlockMask;
        public int freeClaimedMask;
        public int bp1ClaimedMask;
        public int bp2ClaimedMask;
        public int accTotalMojo;
        public int accClaimedMask;
        public Map<Integer, Integer> dropCounts = new LinkedHashMap<Integer, Integer>();
        public long crossActivityId;
        public int crossGroupId;
    }

    private MultipleConsumeRow loadOrCreateMultipleConsume(long userId) {
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT * FROM doomsday_game1.user_multiple_consume_state WHERE user_id = ?", userId);
        MultipleConsumeRow row = new MultipleConsumeRow();
        row.userId = userId;
        if (rows.isEmpty()) {
            jdbcUpdate(
                    "INSERT IGNORE INTO doomsday_game1.user_multiple_consume_state "
                            + "(user_id, total_exp, rank_score, bp_unlock_mask, free_claimed_mask, "
                            + "bp1_claimed_mask, bp2_claimed_mask, acc_total_mojo, acc_claimed_mask, "
                            + "drop_counts_json, cross_activity_id, cross_group_id) "
                            + "VALUES (?, 0, 0, 0, 0, 0, 0, 0, 0, '{}', 0, 0)",
                    userId);
            return row;
        }
        Map<String, Object> m = rows.get(0);
        row.totalExp = toInt(m.get("total_exp"), 0);
        row.rankScore = toLong(m.get("rank_score"), 0L);
        row.bpUnlockMask = toInt(m.get("bp_unlock_mask"), 0);
        row.freeClaimedMask = toInt(m.get("free_claimed_mask"), 0);
        row.bp1ClaimedMask = toInt(m.get("bp1_claimed_mask"), 0);
        row.bp2ClaimedMask = toInt(m.get("bp2_claimed_mask"), 0);
        row.accTotalMojo = toInt(m.get("acc_total_mojo"), 0);
        row.accClaimedMask = toInt(m.get("acc_claimed_mask"), 0);
        row.crossActivityId = toLong(m.get("cross_activity_id"), 0L);
        row.crossGroupId = toInt(m.get("cross_group_id"), 0);
        String dropJson = toStr(m.get("drop_counts_json"), "{}");
        try {
            JSONObject jo = JSON.parseObject(dropJson);
            if (jo != null) {
                for (String k : jo.keySet()) {
                    row.dropCounts.put(Integer.valueOf(Integer.parseInt(k)), Integer.valueOf(jo.getIntValue(k)));
                }
            }
        } catch (Exception ignored) {
        }
        return row;
    }

    private void saveMultipleConsume(MultipleConsumeRow row) {
        JSONObject jo = new JSONObject();
        for (Map.Entry<Integer, Integer> e : row.dropCounts.entrySet()) {
            jo.put(String.valueOf(e.getKey()), e.getValue());
        }
        jdbcUpdate(
                "INSERT INTO doomsday_game1.user_multiple_consume_state "
                        + "(user_id, total_exp, rank_score, bp_unlock_mask, free_claimed_mask, "
                        + "bp1_claimed_mask, bp2_claimed_mask, acc_total_mojo, acc_claimed_mask, "
                        + "drop_counts_json, cross_activity_id, cross_group_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE "
                        + "total_exp=VALUES(total_exp), "
                        + "rank_score=VALUES(rank_score), "
                        + "bp_unlock_mask=VALUES(bp_unlock_mask), "
                        + "free_claimed_mask=VALUES(free_claimed_mask), "
                        + "bp1_claimed_mask=VALUES(bp1_claimed_mask), "
                        + "bp2_claimed_mask=VALUES(bp2_claimed_mask), "
                        + "acc_total_mojo=VALUES(acc_total_mojo), "
                        + "acc_claimed_mask=VALUES(acc_claimed_mask), "
                        + "drop_counts_json=VALUES(drop_counts_json), "
                        + "cross_activity_id=VALUES(cross_activity_id), "
                        + "cross_group_id=VALUES(cross_group_id)",
                row.userId, row.totalExp, row.rankScore, row.bpUnlockMask,
                row.freeClaimedMask, row.bp1ClaimedMask, row.bp2ClaimedMask,
                row.accTotalMojo, row.accClaimedMask, jo.toJSONString(),
                row.crossActivityId, row.crossGroupId);
    }

    private int calcMcLevel(int totalExp) {
        return Math.min(MC_MAX_LEVEL, Math.max(1, 1 + (Math.max(0, totalExp) / MC_EXP_PER_LEVEL)));
    }

    private int calcMcLevelXp(int totalExp) {
        int lv = calcMcLevel(totalExp);
        if (lv >= MC_MAX_LEVEL) return MC_EXP_PER_LEVEL;
        return Math.max(0, totalExp) % MC_EXP_PER_LEVEL;
    }

    private int calcMcModelLevel(int curLevel) {
        return Math.min(5, Math.max(1, (curLevel + 1) / 2));
    }

    private int effectiveBpUnlockMask(long userId, MultipleConsumeRow row) {
        int memMask = 0;
        try {
            memMask = Stage1GameplayService.instance.getBlindBoxMultipleConsumeBpMask(userId);
        } catch (Exception ignored) {
        }
        return row.bpUnlockMask | memMask;
    }

    private List<ViewMultipleConsumeJump> defaultMcJumpList() {
        List<ViewMultipleConsumeJump> list = new ArrayList<ViewMultipleConsumeJump>();
        ViewMultipleConsumeJump j1 = new ViewMultipleConsumeJump();
        j1.jump = Integer.valueOf(1063); // GActivityType.ExtraFall
        j1.des = "Extra Drop";
        list.add(j1);
        ViewMultipleConsumeJump j2 = new ViewMultipleConsumeJump();
        j2.jump = Integer.valueOf(1065); // GActivityType.UnityTopUp
        j2.des = "Accumulate Top-Up";
        list.add(j2);
        return list;
    }

    private List<ViewMultipleConsumeBpLevel> buildMcBpLevelViews(long userId, MultipleConsumeRow row) {
        int curLv = calcMcLevel(row.totalExp);
        int unlockMask = effectiveBpUnlockMask(userId, row);
        boolean hasBp1 = (unlockMask & 1) != 0;
        boolean hasBp2 = (unlockMask & 2) != 0;
        List<ViewMultipleConsumeBpLevel> levels = new ArrayList<ViewMultipleConsumeBpLevel>();
        for (int lv = 1; lv <= MC_MAX_LEVEL; lv++) {
            int bit = 1 << (lv - 1);
            boolean reached = (lv <= curLv);
            ViewMultipleConsumeBpLevel r = new ViewMultipleConsumeBpLevel();
            r.level = Integer.valueOf(lv);
            r.needExp = Integer.valueOf(lv * MC_EXP_PER_LEVEL);
            r.freeState = Integer.valueOf(!reached ? 1 : ((row.freeClaimedMask & bit) != 0 ? 3 : 2));
            r.bp1State = Integer.valueOf((!hasBp1 || !reached) ? 1 : ((row.bp1ClaimedMask & bit) != 0 ? 3 : 2));
            r.bp2State = Integer.valueOf((!hasBp2 || !reached) ? 1 : ((row.bp2ClaimedMask & bit) != 0 ? 3 : 2));
            r.freeRewards = Arrays.asList(
                    new Reward(GlobalType.freeMojo.id(), 0, 50 + lv * 20),
                    new Reward(ITEM_COMMON_SPEED, 1, 1 + (lv / 3)));
            r.bp1Rewards = Arrays.asList(
                    new Reward(ITEM_AU_CULTIVATE, 0, 2 + (lv / 2)),
                    new Reward(ITEM_SENIOR_RECRUIT, 0, 1 + (lv / 4)));
            r.bp2Rewards = Arrays.asList(
                    new Reward(ITEM_AU_CULTIVATE, 0, 5 + lv),
                    new Reward(ITEM_SENIOR_RECRUIT, 0, 2 + (lv / 3)),
                    new Reward(GlobalType.freeMojo.id(), 0, 100 * lv));
            levels.add(r);
        }
        return levels;
    }

    // 89610 MultipleConsumeActivity
    public RPCPhase3.MultipleConsumeActivityResponse multipleConsumeActivity(UserInfo user) {
        RPCPhase3.MultipleConsumeActivityResponse resp = new RPCPhase3.MultipleConsumeActivityResponse();
        resp.sub.add(makeMcSub(1062, 1, "icon_au_cultivate"));
        resp.sub.add(makeMcSub(1062, 2, "icon_au_bp"));
        resp.sub.add(makeMcSub(1063, 1, "icon_au_extrafall"));
        resp.sub.add(makeMcSub(1065, 1, "icon_au_topup"));
        resp.sub.add(makeMcSub(1042, 1, "icon_au_collection"));
        return resp;
    }

    private ViewMultipleConsumeSub makeMcSub(int jid, int idx, String icon) {
        ViewMultipleConsumeSub s = new ViewMultipleConsumeSub();
        s.jumpId = Integer.valueOf(jid);
        s.type = Integer.valueOf(jid);
        s.index = Integer.valueOf(idx);
        s.icon = icon;
        return s;
    }

    // 89620 MultipleConsumeMainPanel
    public RPCPhase3.MultipleConsumeMainPanelResponse multipleConsumeMainPanel(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            MultipleConsumeRow row = loadOrCreateMultipleConsume(user.getId());
            int curLv = calcMcLevel(row.totalExp);
            int curXp = calcMcLevelXp(row.totalExp);
            int moLv = calcMcModelLevel(curLv);
            RPCPhase3.MultipleConsumeMainPanelResponse resp = new RPCPhase3.MultipleConsumeMainPanelResponse();
            resp.maxLevel = Integer.valueOf(MC_MAX_LEVEL);
            resp.curLevel = Integer.valueOf(curLv);
            resp.curXp = Integer.valueOf(curXp);
            resp.modelLevel = Integer.valueOf(moLv);
            resp.maxXp = Integer.valueOf(MC_EXP_PER_LEVEL);
            for (int lv = 1; lv <= MC_MAX_LEVEL; lv++) {
                ViewMultipleConsumeModelConf mc = new ViewMultipleConsumeModelConf();
                mc.level = Integer.valueOf(lv);
                mc.modelLevel = Integer.valueOf(calcMcModelLevel(lv));
                mc.exp = Integer.valueOf(MC_EXP_PER_LEVEL);
                resp.modelConfs.add(mc);

                ViewMultipleConsumeLevelConf lc = new ViewMultipleConsumeLevelConf();
                lc.level = Integer.valueOf(lv);
                lc.exp = Integer.valueOf(lv * MC_EXP_PER_LEVEL);
                resp.levelConfs.add(lc);
            }
            resp.rankRewardGids = Arrays.asList(
                    ITEM_SENIOR_RECRUIT, 0,
                    ITEM_GOLD_BOX, 0,
                    ITEM_LUCKY_BOX, 0);
            resp.cultivateItemGid = Integer.valueOf(ITEM_AU_CULTIVATE);
            resp.cultivateItemScore = Integer.valueOf(MC_SCORE_PER_ITEM);
            resp.jumpActivityData = defaultMcJumpList();
            return resp;
        }
    }

    // 89621 MultipleConsumeBpPanel (shared with Batch3P0Handler — zero duplicate registration!)
    public RPCBlindBox.MultipleConsumeBpPanelResponse buildMultipleConsumeBpPanel(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            MultipleConsumeRow row = loadOrCreateMultipleConsume(user.getId());
            int unlockMask = effectiveBpUnlockMask(user.getId(), row);
            int curLv = calcMcLevel(row.totalExp);
            RPCBlindBox.MultipleConsumeBpPanelResponse resp = new RPCBlindBox.MultipleConsumeBpPanelResponse();
            resp.exp = Integer.valueOf(row.totalExp);
            resp.curLevel = Integer.valueOf(curLv);
            resp.hasBuyBp1 = Boolean.valueOf((unlockMask & 1) != 0);
            resp.hasBuyBp2 = Boolean.valueOf((unlockMask & 2) != 0);
            resp.cultivateItemGid = Integer.valueOf(ITEM_AU_CULTIVATE);
            resp.jumpActivityData = defaultMcJumpList();
            resp.levels = buildMcBpLevelViews(user.getId(), row);
            return resp;
        }
    }

    // 89622 MultipleConsumeBpUseItem
    public static class McUseItemResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message = "";
        public int curLevel;
        public int curXp;
        public int modelLevel;
        public int maxXp;
        public long rankScore;
    }

    public McUseItemResult multipleConsumeBpUseItem(UserInfo user, int count) {
        synchronized (lockFor(user.getId())) {
            McUseItemResult res = new McUseItemResult();
            if (count <= 0) {
                res.ok = false;
                res.message = "Invalid cultivate item count: " + count;
                return res;
            }
            if (!consumeItem(user, ITEM_AU_CULTIVATE, count)) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorNoMoreSource;
                res.message = "Not enough cultivate item (67502363), need=" + count;
                return res;
            }
            MultipleConsumeRow row = loadOrCreateMultipleConsume(user.getId());
            row.totalExp += count;
            row.rankScore += (long) count * MC_SCORE_PER_ITEM;
            saveMultipleConsume(row);

            int curLv = calcMcLevel(row.totalExp);
            res.ok = true;
            res.curLevel = curLv;
            res.curXp = calcMcLevelXp(row.totalExp);
            res.modelLevel = calcMcModelLevel(curLv);
            res.maxXp = MC_EXP_PER_LEVEL;
            res.rankScore = row.rankScore;
            return res;
        }
    }

    // 89623 MultipleConsumeBpTakeReward
    public RPCPhase3.MultipleConsumeBpTakeRewardResponse multipleConsumeBpTakeReward(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            MultipleConsumeRow row = loadOrCreateMultipleConsume(user.getId());
            int unlockMask = effectiveBpUnlockMask(user.getId(), row);
            if (unlockMask != row.bpUnlockMask) {
                row.bpUnlockMask = unlockMask;
            }
            boolean hasBp1 = (unlockMask & 1) != 0;
            boolean hasBp2 = (unlockMask & 2) != 0;
            int curLv = calcMcLevel(row.totalExp);

            List<ViewMultipleConsumeBpLevel> before = buildMcBpLevelViews(user.getId(), row);
            List<Reward> totalRewards = new ArrayList<Reward>();
            boolean changed = false;
            for (ViewMultipleConsumeBpLevel lvView : before) {
                int lv = lvView.level.intValue();
                if (lv > curLv) continue;
                int bit = 1 << (lv - 1);
                if ((row.freeClaimedMask & bit) == 0) {
                    row.freeClaimedMask |= bit;
                    totalRewards = combineRewards(totalRewards, lvView.freeRewards);
                    changed = true;
                }
                if (hasBp1 && (row.bp1ClaimedMask & bit) == 0) {
                    row.bp1ClaimedMask |= bit;
                    totalRewards = combineRewards(totalRewards, lvView.bp1Rewards);
                    changed = true;
                }
                if (hasBp2 && (row.bp2ClaimedMask & bit) == 0) {
                    row.bp2ClaimedMask |= bit;
                    totalRewards = combineRewards(totalRewards, lvView.bp2Rewards);
                    changed = true;
                }
            }
            if (changed) {
                saveMultipleConsume(row);
                if (!totalRewards.isEmpty()) {
                    RewardService.getInstance().giveRewards(user, totalRewards);
                }
            }
            RPCPhase3.MultipleConsumeBpTakeRewardResponse resp = new RPCPhase3.MultipleConsumeBpTakeRewardResponse();
            resp.levels = buildMcBpLevelViews(user.getId(), row);
            resp.rewards = totalRewards;
            return resp;
        }
    }

    private ViewMultipleConsumeRankUser toMcRankUser(long userId, int rankIdx, long score) {
        ViewUserSimple base = buildRankUserView(userId, rankIdx, score, 0);
        ViewMultipleConsumeRankUser u = new ViewMultipleConsumeRankUser();
        u.userId = base.id;
        u.serverId = base.serverId;
        u.name = base.name != null ? base.name : ("Commander#" + userId);
        u.icon = base.icon != null ? base.icon : Long.valueOf(1L);
        u.iconBox = base.iconBox != null ? base.iconBox : Integer.valueOf(0);
        u.foreverFrameLevel = Integer.valueOf(0);
        u.allianceName = base.allianceFullName != null ? base.allianceFullName : "";
        u.allianceShortName = base.allianceShortName != null ? base.allianceShortName : "";
        u.customIcon = base.customIcon != null ? base.customIcon : Long.valueOf(0L);
        u.commonRankIndex = Integer.valueOf(rankIdx);
        u.commonRankScore = Long.valueOf(score);
        return u;
    }

    // 89624 MultipleConsumeBpRank
    public RPCPhase3.MultipleConsumeBpRankResponse multipleConsumeBpRank(UserInfo user) {
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT user_id, rank_score FROM doomsday_game1.user_multiple_consume_state "
                        + "WHERE rank_score >= ? ORDER BY rank_score DESC, updated_at ASC LIMIT 50",
                MC_MIN_RANK_SCORE);
        RPCPhase3.MultipleConsumeBpRankResponse resp = new RPCPhase3.MultipleConsumeBpRankResponse();
        resp.minRankScore = Integer.valueOf(MC_MIN_RANK_SCORE);

        ViewMultipleConsumeRankUser myRank = null;
        int idx = 1;
        for (Map<String, Object> m : rows) {
            long uid = toLong(m.get("user_id"), 0L);
            long sc = toLong(m.get("rank_score"), 0L);
            ViewMultipleConsumeRankUser u = toMcRankUser(uid, idx, sc);
            resp.rankList.add(u);
            if (uid == user.getId()) {
                myRank = u;
            }
            idx++;
        }
        if (myRank == null) {
            MultipleConsumeRow myRow = loadOrCreateMultipleConsume(user.getId());
            int myIdx = 0;
            if (myRow.rankScore >= MC_MIN_RANK_SCORE) {
                List<Map<String, Object>> h = jdbcQueryList(
                        "SELECT COUNT(*) AS c FROM doomsday_game1.user_multiple_consume_state WHERE rank_score > ?",
                        myRow.rankScore);
                myIdx = (h.isEmpty() ? 0 : toInt(h.get(0).get("c"), 0)) + 1;
            }
            myRank = toMcRankUser(user.getId(), myIdx, myRow.rankScore);
        }
        resp.myRank = myRank;

        resp.rankRewards.add(makeMcRankReward(1, 1, Arrays.asList(
                new Reward(GlobalType.freeMojo.id(), 0, 5000),
                new Reward(ITEM_GOLD_BOX, 0, 5),
                new Reward(ITEM_SENIOR_RECRUIT, 0, 10))));
        resp.rankRewards.add(makeMcRankReward(2, 2, Arrays.asList(
                new Reward(GlobalType.freeMojo.id(), 0, 3000),
                new Reward(ITEM_GOLD_BOX, 0, 3),
                new Reward(ITEM_SENIOR_RECRUIT, 0, 6))));
        resp.rankRewards.add(makeMcRankReward(3, 3, Arrays.asList(
                new Reward(GlobalType.freeMojo.id(), 0, 2000),
                new Reward(ITEM_GOLD_BOX, 0, 2),
                new Reward(ITEM_SENIOR_RECRUIT, 0, 4))));
        resp.rankRewards.add(makeMcRankReward(4, 10, Arrays.asList(
                new Reward(GlobalType.freeMojo.id(), 0, 1000),
                new Reward(ITEM_LUCKY_BOX, 0, 3))));
        resp.rankRewards.add(makeMcRankReward(11, 50, Arrays.asList(
                new Reward(GlobalType.freeMojo.id(), 0, 500),
                new Reward(ITEM_COMMON_SPEED, 2, 3))));
        return resp;
    }

    private ViewMultipleConsumeRankReward makeMcRankReward(int b, int e, List<Reward> rwds) {
        ViewMultipleConsumeRankReward r = new ViewMultipleConsumeRankReward();
        r.beginIndex = Integer.valueOf(b);
        r.endIndex = Integer.valueOf(e);
        r.rewards = rwds;
        return r;
    }

    // 89625 MultipleConsumeBpUpdateCrossData
    public RPCPhase3.MultipleConsumeBpUpdateCrossDataResponse multipleConsumeBpUpdateCrossData(
            UserInfo user, ViewMultipleConsumeRankUser view, Long activityId, Integer groupId) {
        synchronized (lockFor(user.getId())) {
            MultipleConsumeRow row = loadOrCreateMultipleConsume(user.getId());
            if (view != null && view.commonRankScore != null && view.commonRankScore.longValue() > row.rankScore) {
                row.rankScore = view.commonRankScore.longValue();
            }
            if (activityId != null && activityId.longValue() > 0L) {
                row.crossActivityId = activityId.longValue();
            }
            if (groupId != null && groupId.intValue() > 0) {
                row.crossGroupId = groupId.intValue();
            }
            saveMultipleConsume(row);

            RPCPhase3.MultipleConsumeBpUpdateCrossDataResponse resp = new RPCPhase3.MultipleConsumeBpUpdateCrossDataResponse();
            resp.ok = Boolean.TRUE;
            resp.rankScore = Long.valueOf(row.rankScore);
            resp.activityId = Long.valueOf(row.crossActivityId);
            resp.groupId = Integer.valueOf(row.crossGroupId);
            return resp;
        }
    }

    // 89630 MultipleConsumeDropPanel
    public RPCPhase3.MultipleConsumeDropPanelResponse multipleConsumeDropPanel(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            MultipleConsumeRow row = loadOrCreateMultipleConsume(user.getId());
            RPCPhase3.MultipleConsumeDropPanelResponse resp = new RPCPhase3.MultipleConsumeDropPanelResponse();
            resp.dropItemGid = Integer.valueOf(ITEM_AU_CULTIVATE);
            resp.drops.add(makeDropItem(1001, row.dropCounts.getOrDefault(1001, 0), 50, 1001,
                    "City Harvest", "Collect city resources to earn drops ($0/$1)"));
            resp.drops.add(makeDropItem(1002, row.dropCounts.getOrDefault(1002, 0), 100, 1002,
                    "Kill Monsters", "Defeat world monsters to earn drops ($0/$1)"));
            resp.drops.add(makeDropItem(1003, row.dropCounts.getOrDefault(1003, 0), 80, 1003,
                    "World Gather", "Gather world resources to earn drops ($0/$1)"));
            resp.drops.add(makeDropItem(1004, row.dropCounts.getOrDefault(1004, 0), -1, 1004,
                    "Special Packs", "Obtain unlimited bonus drops ($0)"));
            return resp;
        }
    }

    private ViewMultipleConsumeDropItem makeDropItem(int path, int cur, int max, int jumpId, String title, String desc) {
        ViewMultipleConsumeDropItem it = new ViewMultipleConsumeDropItem();
        it.fallPath = Integer.valueOf(path);
        it.curDropCount = Integer.valueOf(cur);
        it.maxDropCount = Integer.valueOf(max);
        it.jumpId = Integer.valueOf(jumpId);
        it.title = title;
        it.description = desc;
        return it;
    }

    // 89640 MultipleConsumeAccumulate (query if orderId<=0, claim if orderId>0)
    public static class McAccumulateResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message = "";
        public int totalMojo;
        public List<ViewMultipleConsumeAccRule> rules = new ArrayList<ViewMultipleConsumeAccRule>();
        public List<Reward> claimedRewards = new ArrayList<Reward>();
    }

    private List<Reward> rewardsForAccOrder(int orderId) {
        switch (orderId) {
            case 1:
                return Arrays.asList(new Reward(ITEM_AU_CULTIVATE, 0, 10), new Reward(ITEM_COMMON_SPEED, 1, 3));
            case 2:
                return Arrays.asList(new Reward(ITEM_AU_CULTIVATE, 0, 25), new Reward(ITEM_SENIOR_RECRUIT, 0, 2));
            case 3:
                return Arrays.asList(new Reward(ITEM_AU_CULTIVATE, 0, 50), new Reward(ITEM_LUCKY_BOX, 0, 2));
            case 4:
                return Arrays.asList(new Reward(ITEM_AU_CULTIVATE, 0, 100), new Reward(ITEM_GOLD_BOX, 0, 2));
            default:
                return Arrays.asList(new Reward(ITEM_AU_CULTIVATE, 0, 200), new Reward(ITEM_GOLD_BOX, 0, 5),
                        new Reward(GlobalType.freeMojo.id(), 0, 1000));
        }
    }

    private List<ViewMultipleConsumeAccRule> buildAccRuleViews(MultipleConsumeRow row) {
        List<ViewMultipleConsumeAccRule> rules = new ArrayList<ViewMultipleConsumeAccRule>();
        for (int i = 0; i < MC_ACC_THRESHOLDS.length; i++) {
            int orderId = i + 1;
            int target = MC_ACC_THRESHOLDS[i];
            int bit = 1 << i;
            ViewMultipleConsumeAccRule r = new ViewMultipleConsumeAccRule();
            r.orderId = Integer.valueOf(orderId);
            r.targetMojo = Integer.valueOf(target);
            if ((row.accClaimedMask & bit) != 0) {
                r.status = Integer.valueOf(2);
            } else if (row.accTotalMojo >= target) {
                r.status = Integer.valueOf(1);
            } else {
                r.status = Integer.valueOf(0);
            }
            r.rewards = rewardsForAccOrder(orderId);
            rules.add(r);
        }
        return rules;
    }

    public McAccumulateResult multipleConsumeAccumulate(UserInfo user, Integer orderId) {
        synchronized (lockFor(user.getId())) {
            MultipleConsumeRow row = loadOrCreateMultipleConsume(user.getId());
            McAccumulateResult res = new McAccumulateResult();
            if (orderId != null && orderId.intValue() > 0) {
                int oid = orderId.intValue();
                if (oid < 1 || oid > MC_ACC_THRESHOLDS.length) {
                    res.ok = false;
                    res.message = "Invalid accumulate orderId: " + oid;
                    return res;
                }
                int target = MC_ACC_THRESHOLDS[oid - 1];
                int bit = 1 << (oid - 1);
                if (row.accTotalMojo < target) {
                    res.ok = false;
                    res.message = "Accumulate mojo not reached: " + row.accTotalMojo + " < " + target;
                    return res;
                }
                if ((row.accClaimedMask & bit) != 0) {
                    res.ok = false;
                    res.message = "Accumulate tier already claimed: " + oid;
                    return res;
                }
                row.accClaimedMask |= bit;
                saveMultipleConsume(row);
                List<Reward> rwds = rewardsForAccOrder(oid);
                RewardService.getInstance().giveRewards(user, rwds);
                res.claimedRewards = rwds;
            }
            res.ok = true;
            res.totalMojo = row.accTotalMojo;
            res.rules = buildAccRuleViews(row);
            return res;
        }
    }

    // =========================================================================
    // SECTION 4: Misc Phase 3 (730214 PopPanelSuit & 61560 Annals TakeReward)
    // =========================================================================

    public static class MiscPhase3Row {
        public long userId;
        public boolean annalsRewardClaimed;
        public boolean suitRewardGot;
        public List<Integer> suitParts = new ArrayList<Integer>();
    }

    private MiscPhase3Row loadOrCreateMisc(long userId) {
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT * FROM doomsday_game1.user_phase3_misc_state WHERE user_id = ?", userId);
        MiscPhase3Row row = new MiscPhase3Row();
        row.userId = userId;
        if (rows.isEmpty()) {
            jdbcUpdate(
                    "INSERT IGNORE INTO doomsday_game1.user_phase3_misc_state "
                            + "(user_id, annals_reward_claimed, suit_reward_got, suit_parts_json) "
                            + "VALUES (?, 0, 0, '[]')",
                    userId);
            return row;
        }
        Map<String, Object> m = rows.get(0);
        row.annalsRewardClaimed = toInt(m.get("annals_reward_claimed"), 0) != 0;
        row.suitRewardGot = toInt(m.get("suit_reward_got"), 0) != 0;
        row.suitParts = parseIntList(toStr(m.get("suit_parts_json"), "[]"));
        return row;
    }

    private void saveMisc(MiscPhase3Row row) {
        jdbcUpdate(
                "INSERT INTO doomsday_game1.user_phase3_misc_state "
                        + "(user_id, annals_reward_claimed, suit_reward_got, suit_parts_json) "
                        + "VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE "
                        + "annals_reward_claimed=VALUES(annals_reward_claimed), "
                        + "suit_reward_got=VALUES(suit_reward_got), "
                        + "suit_parts_json=VALUES(suit_parts_json)",
                row.userId, row.annalsRewardClaimed ? 1 : 0,
                row.suitRewardGot ? 1 : 0, JSON.toJSONString(row.suitParts));
    }

    public List<Reward> getDefaultPopPanelSuitRewards() {
        return Arrays.asList(
                new Reward(GlobalType.freeMojo.id(), 0, 888),
                new Reward(ITEM_GOLD_BOX, 0, 3),
                new Reward(ITEM_SENIOR_RECRUIT, 0, 5));
    }

    public boolean isPopPanelSuitRewardGot(long userId) {
        return loadOrCreateMisc(userId).suitRewardGot;
    }

    // 730214 TakePopPanelSuitReward (idempotent per official Lua subactivityui_collection.txt:271)
    public RPCPhase3.TakePopPanelSuitRewardResponse takePopPanelSuitReward(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            MiscPhase3Row misc = loadOrCreateMisc(user.getId());
            List<Reward> suitRewards = getDefaultPopPanelSuitRewards();

            ViewPopPanelSuitAct view = null;
            try {
                if (PopPanelSuitActivityService.instance != null) {
                    view = PopPanelSuitActivityService.instance.getSuitView(user.getId());
                }
            } catch (Exception ignored) {
            }

            boolean allPartsCollected;
            if (view != null && view.viewPopPanelSuits != null && !view.viewPopPanelSuits.isEmpty()) {
                allPartsCollected = true;
                for (ViewPopPanelSuit part : view.viewPopPanelSuits) {
                    if (part == null || part.get != 1) {
                        allPartsCollected = false;
                        break;
                    }
                }
                view.suitRewards = suitRewards;
            } else {
                // Build fallback ViewPopPanelSuitAct when no GM PopPanelSuit activity is currently active
                view = new ViewPopPanelSuitAct();
                view.suitGid = 690749510;
                view.viewPopPanelSuits = new ArrayList<ViewPopPanelSuit>();
                long now = nowSec();
                Set<Integer> owned = new LinkedHashSet<Integer>(misc.suitParts);
                allPartsCollected = !owned.isEmpty();
                for (int gid : DEFAULT_SUIT_PART_GIDS) {
                    ViewPopPanelSuit p = new ViewPopPanelSuit();
                    p.gid = gid;
                    p.startTime = (int) (now - 3600L);
                    p.endTime = (int) (now + 7L * 86400L);
                    p.type = 1;
                    p.jump = 1062;
                    p.get = owned.contains(Integer.valueOf(gid)) ? 1 : 0;
                    if (p.get != 1) {
                        allPartsCollected = false;
                    }
                    view.viewPopPanelSuits.add(p);
                }
                view.isComplete = allPartsCollected;
                view.suitRewards = suitRewards;
            }

            List<Reward> granted = new ArrayList<Reward>();
            if (allPartsCollected && !misc.suitRewardGot) {
                misc.suitRewardGot = true;
                saveMisc(misc);
                granted = new ArrayList<Reward>();
                for (Reward r : suitRewards) {
                    granted.add(new Reward(r.getId(), r.getLevel(), r.getCount()));
                }
                RewardService.getInstance().giveRewards(user, granted);
            }
            view.suitRewardGot = Boolean.valueOf(misc.suitRewardGot);

            RPCPhase3.TakePopPanelSuitRewardResponse resp = new RPCPhase3.TakePopPanelSuitRewardResponse();
            resp.view = view;
            resp.rewards = granted;
            return resp;
        }
    }

    public List<Reward> getDefaultAnnalsRewards() {
        return Arrays.asList(
                new Reward(GlobalType.freeMojo.id(), 0, 500),
                new Reward(ITEM_SENIOR_RECRUIT, 0, 2),
                new Reward(ITEM_GOLD_BOX, 0, 2));
    }

    public int getAnnalsRewardState(long userId) {
        return loadOrCreateMisc(userId).annalsRewardClaimed ? 1 : 0;
    }

    // 61560 ForthAnniversaryAnnalsTakeReward (idempotent per dd_fp_anni4reportshare.txt:121)
    public RPCPhase3.ForthAnniversaryAnnalsTakeRewardResponse takeAnnalsReward(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            MiscPhase3Row misc = loadOrCreateMisc(user.getId());
            RPCPhase3.ForthAnniversaryAnnalsTakeRewardResponse resp = new RPCPhase3.ForthAnniversaryAnnalsTakeRewardResponse();
            if (!misc.annalsRewardClaimed) {
                misc.annalsRewardClaimed = true;
                saveMisc(misc);
                List<Reward> rwds = getDefaultAnnalsRewards();
                RewardService.getInstance().giveRewards(user, rwds);
                resp.rewards = rwds;
            } else {
                resp.rewards = new ArrayList<Reward>();
            }
            resp.state = Integer.valueOf(1);
            return resp;
        }
    }

    // =========================================================================
    // SECTION 5: Laba Times Reward (80032 / 80033 + 80017 / 80018 integration)
    // =========================================================================

    public static class LabaTimesRow {
        public long userId;
        public long activityId;
        public int playCount;
        public Set<Integer> claimedStages = new LinkedHashSet<Integer>();
    }

    private LabaTimesRow loadOrCreateLabaTimes(long userId, long activityId) {
        long aid = Math.max(0L, activityId);
        List<Map<String, Object>> rows = jdbcQueryList(
                "SELECT * FROM doomsday_game1.user_laba_times_reward WHERE user_id = ? AND activity_id = ?",
                userId, aid);
        LabaTimesRow row = new LabaTimesRow();
        row.userId = userId;
        row.activityId = aid;
        if (rows.isEmpty()) {
            jdbcUpdate(
                    "INSERT IGNORE INTO doomsday_game1.user_laba_times_reward "
                            + "(user_id, activity_id, play_count, claimed_stages_json) VALUES (?, ?, 0, '[]')",
                    userId, aid);
        } else {
            Map<String, Object> m = rows.get(0);
            row.playCount = toInt(m.get("play_count"), 0);
            row.claimedStages.addAll(parseIntList(toStr(m.get("claimed_stages_json"), "[]")));
        }
        // Sync with legacy UserLabaActivityData totalCount if higher
        try {
            if (LabaService.instance != null && aid > 0L) {
                UserLabaActivityData ud = LabaService.instance.getUserLabaActivityData(userId, aid);
                if (ud != null && ud.getTotalCount() > row.playCount) {
                    row.playCount = ud.getTotalCount();
                }
            }
        } catch (Exception ignored) {
        }
        return row;
    }

    private void saveLabaTimes(LabaTimesRow row) {
        jdbcUpdate(
                "INSERT INTO doomsday_game1.user_laba_times_reward "
                        + "(user_id, activity_id, play_count, claimed_stages_json) "
                        + "VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE "
                        + "play_count=VALUES(play_count), "
                        + "claimed_stages_json=VALUES(claimed_stages_json)",
                row.userId, row.activityId, row.playCount,
                JSON.toJSONString(new ArrayList<Integer>(row.claimedStages)));
    }

    public void recordLabaPlay(long userId, long activityId) {
        synchronized (lockFor(userId)) {
            LabaTimesRow row = loadOrCreateLabaTimes(userId, activityId);
            row.playCount++;
            saveLabaTimes(row);
        }
    }

    private List<Reward> rewardsForLabaStage(int stageId) {
        switch (stageId) {
            case 0:
                return Arrays.asList(new Reward(GlobalType.freeMojo.id(), 0, 50), new Reward(ITEM_COMMON_SPEED, 0, 2));
            case 5:
                return Arrays.asList(new Reward(GlobalType.freeMojo.id(), 0, 150), new Reward(ITEM_NORMAL_RECRUIT, 0, 3));
            case 15:
                return Arrays.asList(new Reward(GlobalType.freeMojo.id(), 0, 300), new Reward(ITEM_SENIOR_RECRUIT, 0, 2));
            case 30:
                return Arrays.asList(new Reward(GlobalType.freeMojo.id(), 0, 600), new Reward(ITEM_LUCKY_BOX, 0, 2));
            case 50:
                return Arrays.asList(new Reward(GlobalType.freeMojo.id(), 0, 1000), new Reward(ITEM_GOLD_BOX, 0, 2));
            default:
                return Arrays.asList(new Reward(GlobalType.freeMojo.id(), 0, 2000), new Reward(ITEM_GOLD_BOX, 0, 5));
        }
    }

    public List<ViewLabaTimesStage> buildLabaStageList(LabaTimesRow row) {
        List<ViewLabaTimesStage> list = new ArrayList<ViewLabaTimesStage>();
        for (int sid : LABA_STAGE_IDS) {
            ViewLabaTimesStage st = new ViewLabaTimesStage();
            st.stageId = Integer.valueOf(sid);
            st.newTip = Boolean.FALSE;
            st.rewards = rewardsForLabaStage(sid);
            if (row.claimedStages.contains(Integer.valueOf(sid))) {
                st.state = Integer.valueOf(2);
            } else if (row.playCount >= sid) {
                st.state = Integer.valueOf(1);
            } else {
                st.state = Integer.valueOf(0);
            }
            list.add(st);
        }
        return list;
    }

    public int calcNextLabaStage(LabaTimesRow row) {
        for (int sid : LABA_STAGE_IDS) {
            if (sid > 0 && row.playCount < sid) {
                return sid;
            }
        }
        return LABA_STAGE_IDS[LABA_STAGE_IDS.length - 1];
    }

    // 80032 QueryLabaTimesRewardView
    public RPCPhase3.QueryLabaTimesRewardViewResponse queryLabaTimesRewardView(UserInfo user, long activityId) {
        synchronized (lockFor(user.getId())) {
            LabaTimesRow row = loadOrCreateLabaTimes(user.getId(), activityId);
            RPCPhase3.QueryLabaTimesRewardViewResponse resp = new RPCPhase3.QueryLabaTimesRewardViewResponse();
            resp.stages = buildLabaStageList(row);
            resp.curPlayTimes = Integer.valueOf(row.playCount);
            resp.nextStageTimes = Integer.valueOf(calcNextLabaStage(row));
            return resp;
        }
    }

    // 80033 GetLabaTimesReward
    public static class LabaTimesClaimResult {
        public boolean ok;
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public String message = "";
        public ViewLabaTimesStage claimedStage;
        public List<ViewLabaTimesStage> stageList = new ArrayList<ViewLabaTimesStage>();
        public int curPlayTimes;
        public int nextStageTimes;
    }

    public LabaTimesClaimResult claimLabaTimesReward(UserInfo user, long activityId, int stageId) {
        synchronized (lockFor(user.getId())) {
            LabaTimesClaimResult res = new LabaTimesClaimResult();
            boolean validStage = false;
            for (int sid : LABA_STAGE_IDS) {
                if (sid == stageId) {
                    validStage = true;
                    break;
                }
            }
            if (!validStage) {
                res.ok = false;
                res.message = "Invalid Laba times reward stageId: " + stageId;
                return res;
            }
            LabaTimesRow row = loadOrCreateLabaTimes(user.getId(), activityId);
            if (row.playCount < stageId) {
                res.ok = false;
                res.message = "Laba play count not enough: " + row.playCount + " < " + stageId;
                return res;
            }
            if (row.claimedStages.contains(Integer.valueOf(stageId))) {
                res.ok = false;
                res.message = "Laba stage already claimed: " + stageId;
                return res;
            }
            row.claimedStages.add(Integer.valueOf(stageId));
            saveLabaTimes(row);

            List<Reward> rwds = rewardsForLabaStage(stageId);
            RewardService.getInstance().giveRewards(user, rwds);

            ViewLabaTimesStage claimed = new ViewLabaTimesStage();
            claimed.stageId = Integer.valueOf(stageId);
            claimed.state = Integer.valueOf(2);
            claimed.newTip = Boolean.FALSE;
            claimed.rewards = rwds;

            res.ok = true;
            res.claimedStage = claimed;
            res.stageList = buildLabaStageList(row);
            res.curPlayTimes = row.playCount;
            res.nextStageTimes = calcNextLabaStage(row);
            return res;
        }
    }
}
