package com.camelgames.doomsdayserver.gameplay13885;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentModels.HeroEquipLevelConf;
import com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentModels.HeroEquipMasteryLevelConf;
import com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentModels.ViewHeroEquipment;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Hero Exclusive Equipment & Mastery Service (RPC 10080-10083).
 *
 * Loads verbatim official e_l_c.json (40 equipments x 30 levels) & e_m_l_c.json (18 masteries x 15 levels),
 * enforces castle level / hero star / mastery cap / reset rules matching client Lua 100%,
 * deducts/refunds real bag items via RewardService, and persists state in MySQL:
 *   - doomsday_game1.user_hero_equip
 *   - doomsday_game1.user_hero_equip_mastery
 */
public class HeroEquipmentService {

    public static final HeroEquipmentService instance = new HeroEquipmentService();

    /** Global config constants matching official global.json (h_e_l_l, h_e_a, h_e_re, h_e_a_s). */
    public static final int HERO_EQUIP_NEED_CITY_LEVEL = 19; // 0-based Castle Lv20 (h_e_l_l)
    public static final List<Integer> HERO_EQUIP_LIMIT_STAR = Collections.unmodifiableList(Arrays.asList(3, 4)); // Weapon=3*, Accessory=4* (h_e_a)
    public static final int HERO_EQUIP_RESET_PERCENT = 90; // 90% refund on reset (h_e_re)
    public static final List<Integer> HERO_EQUIP_PRE_SHOW = Collections.unmodifiableList(Arrays.asList(3, 8, 13)); // (h_e_a_s)

    public static final int EQUIP_TYPE_WEAPON = 1;
    public static final int EQUIP_TYPE_ACCESSORY = 2;

    /**
     * Authoritative mapping of the 20 gold heroes with eq_ul=true -> [weaponGid, accessoryGid]
     * extracted verbatim from official heros.json (40 exclusive equipments total).
     */
    private static final Map<Integer, List<Integer>> HERO_EQUIP_GIDS;
    static {
        Map<Integer, List<Integer>> m = new LinkedHashMap<Integer, List<Integer>>();
        m.put(218103810, Collections.unmodifiableList(Arrays.asList(68681756, 68681757))); // 博士
        m.put(218103811, Collections.unmodifiableList(Arrays.asList(68681758, 68681759))); // F·美第奇
        m.put(218103812, Collections.unmodifiableList(Arrays.asList(68681760, 68681761))); // I·美第奇
        m.put(218103819, Collections.unmodifiableList(Arrays.asList(68681762, 68681763))); // 瑞克警长
        m.put(218103820, Collections.unmodifiableList(Arrays.asList(68681764, 68681765))); // 摩根少将
        m.put(218103821, Collections.unmodifiableList(Arrays.asList(68681766, 68681767))); // 洛瑞琳·V
        m.put(218103828, Collections.unmodifiableList(Arrays.asList(68681730, 68681731))); // ZT·蒂法
        m.put(218103829, Collections.unmodifiableList(Arrays.asList(68681732, 68681733))); // 飓风弩
        m.put(218103830, Collections.unmodifiableList(Arrays.asList(68681734, 68681735))); // 兵王
        m.put(218103837, Collections.unmodifiableList(Arrays.asList(68681736, 68681737))); // 依恩
        m.put(218103838, Collections.unmodifiableList(Arrays.asList(68681738, 68681739))); // 熊猫杰克
        m.put(218103840, Collections.unmodifiableList(Arrays.asList(68681740, 68681741))); // 宙斯
        m.put(218103841, Collections.unmodifiableList(Arrays.asList(68681742, 68681743))); // 亚历山卓
        m.put(218103842, Collections.unmodifiableList(Arrays.asList(68681768, 68681769))); // 纱希
        m.put(218103843, Collections.unmodifiableList(Arrays.asList(68681744, 68681745))); // 凯蒂
        m.put(218103846, Collections.unmodifiableList(Arrays.asList(68681746, 68681747))); // 西蒙
        m.put(218103848, Collections.unmodifiableList(Arrays.asList(68681748, 68681749))); // 玛丽亚
        m.put(218103849, Collections.unmodifiableList(Arrays.asList(68681750, 68681751))); // 埃里克
        m.put(218103850, Collections.unmodifiableList(Arrays.asList(68681752, 68681753))); // 赛琳娜
        m.put(218103851, Collections.unmodifiableList(Arrays.asList(68681754, 68681755))); // 芙蕾雅
        HERO_EQUIP_GIDS = Collections.unmodifiableMap(m);
    }

    private volatile boolean confLoaded = false;
    private volatile boolean dbReadWarned = false;

    private final Map<Integer, List<HeroEquipLevelConf>> equipLevelConfMap = new LinkedHashMap<Integer, List<HeroEquipLevelConf>>();
    private final Map<Integer, Map<Integer, HeroEquipLevelConf>> equipLevelByGidAndLv = new HashMap<Integer, Map<Integer, HeroEquipLevelConf>>();
    private final Map<Integer, HeroEquipLevelConf> equipMaxLevelConfMap = new HashMap<Integer, HeroEquipLevelConf>();

    private final Map<Integer, List<HeroEquipMasteryLevelConf>> masteryLevelConfMap = new LinkedHashMap<Integer, List<HeroEquipMasteryLevelConf>>();
    private final Map<Integer, Map<Integer, HeroEquipMasteryLevelConf>> masteryLevelByGidAndLv = new HashMap<Integer, Map<Integer, HeroEquipMasteryLevelConf>>();

    private final ConcurrentHashMap<Long, Object> userLocks = new ConcurrentHashMap<Long, Object>();
    private final ConcurrentHashMap<Long, UserEquipState> userStateCache = new ConcurrentHashMap<Long, UserEquipState>();

    private static class UserEquipState {
        /** key = heroGid + ":" + equipGid -> equip level (0..30) */
        final Map<String, Integer> equipLevels = new HashMap<String, Integer>();
        /** key = heroGid + ":" + equipGid + ":" + masteryGid -> mastery level (0..15) */
        final Map<String, Integer> masteryLevels = new HashMap<String, Integer>();
    }

    public static class EquipOpResult {
        public boolean ok = true;
        public String message = "OK";
        public int heroGid;
        public int equipGid;
        public int slotType;
        public int equipLevel;
        public int masteryGid;
        public int masteryLevel;
        public int equipPower;
        public ViewHeroEquipment equipView;
        public List<Reward> refundRewards = new ArrayList<Reward>();
    }

    // ==================== Hero Equipment Mapping Helpers (for HeroConf / Conf) ====================

    public static boolean isHeroEquipmentUnlocked(int heroGid) {
        return HERO_EQUIP_GIDS.containsKey(heroGid);
    }

    public static List<Integer> getHeroEquipmentGids(int heroGid) {
        List<Integer> gids = HERO_EQUIP_GIDS.get(heroGid);
        return gids != null ? gids : Collections.<Integer> emptyList();
    }

    public static int getEquipSlotType(int heroGid, int equipGid) {
        List<Integer> gids = HERO_EQUIP_GIDS.get(heroGid);
        if (gids == null) {
            return 0;
        }
        for (int i = 0; i < gids.size(); i++) {
            if (gids.get(i).intValue() == equipGid) {
                return i + 1; // 1=Weapon, 2=Accessory
            }
        }
        return 0;
    }

    public static int getRequiredStar(int slotType) {
        if (slotType >= 1 && slotType <= HERO_EQUIP_LIMIT_STAR.size()) {
            return HERO_EQUIP_LIMIT_STAR.get(slotType - 1).intValue();
        }
        return 99;
    }

    // ==================== Locking & JDBC ====================

    public Object lockFor(long userId) {
        Object lock = userLocks.get(userId);
        if (lock == null) {
            Object created = new Object();
            Object prev = userLocks.putIfAbsent(userId, created);
            lock = (prev != null) ? prev : created;
        }
        return lock;
    }

    public void invalidateUserCache(long userId) {
        userStateCache.remove(userId);
    }

    private JdbcTemplate jdbc() {
        JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        if (tpl == null) {
            throw new IllegalStateException("Spring bean 'jdbcTemplate' is not initialized");
        }
        return tpl;
    }

    private static String equipKey(int heroGid, int equipGid) {
        return heroGid + ":" + equipGid;
    }

    private static String masteryKey(int heroGid, int equipGid, int masteryGid) {
        return heroGid + ":" + equipGid + ":" + masteryGid;
    }

    // ==================== JSON Config Loading ====================

    private static String readFileUtf8(File f) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (InputStreamReader r = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
            char[] buf = new char[8192];
            int n;
            while ((n = r.read(buf)) > 0) {
                sb.append(buf, 0, n);
            }
        }
        return sb.toString();
    }

    private static File resolveConfigFile(String fileName, String customDir) {
        if (customDir != null && !customDir.isEmpty()) {
            File f = new File(customDir, fileName);
            if (f.exists()) return f;
        }
        if (XMLConfigLoader.path != null && !XMLConfigLoader.path.isEmpty()) {
            File f = new File(XMLConfigLoader.path + fileName);
            if (f.exists()) return f;
        }
        File f = new File("conf/" + fileName);
        if (f.exists()) return f;
        return new File(fileName);
    }

    private static List<Reward> parseCostRewards(JSONArray arr) {
        List<Reward> out = new ArrayList<Reward>();
        if (arr == null) return out;
        for (int i = 0; i < arr.size(); i++) {
            JSONObject o = arr.getJSONObject(i);
            if (o != null) {
                out.add(new Reward(o.getIntValue("t"), o.getIntValue("l"), o.getIntValue("c")));
            }
        }
        return out;
    }

    private static List<Integer> parseIntList(JSONArray arr) {
        List<Integer> out = new ArrayList<Integer>();
        if (arr == null) return out;
        for (int i = 0; i < arr.size(); i++) {
            out.add(Integer.valueOf(arr.getIntValue(i)));
        }
        return out;
    }

    private static List<String> parseStringList(JSONArray arr) {
        List<String> out = new ArrayList<String>();
        if (arr == null) return out;
        for (int i = 0; i < arr.size(); i++) {
            String s = arr.getString(i);
            out.add(s != null ? s : "");
        }
        return out;
    }

    private static List<List<Integer>> parseNestedIntList(JSONArray arr) {
        List<List<Integer>> out = new ArrayList<List<Integer>>();
        if (arr == null) return out;
        for (int i = 0; i < arr.size(); i++) {
            JSONArray inner = arr.getJSONArray(i);
            out.add(parseIntList(inner));
        }
        return out;
    }

    public synchronized void ensureConfsLoaded() {
        if (confLoaded) return;
        loadFromDir(null);
    }

    public synchronized void reloadConfs() {
        confLoaded = false;
        loadFromDir(null);
    }

    public synchronized void loadFromDir(String customDir) {
        equipLevelConfMap.clear();
        equipLevelByGidAndLv.clear();
        equipMaxLevelConfMap.clear();
        masteryLevelConfMap.clear();
        masteryLevelByGidAndLv.clear();

        try {
            File elcFile = resolveConfigFile("e_l_c.json", customDir);
            if (elcFile.exists()) {
                JSONObject root = JSON.parseObject(readFileUtf8(elcFile));
                if (root != null) {
                    List<Integer> sortedGids = new ArrayList<Integer>();
                    for (String k : root.keySet()) {
                        sortedGids.add(Integer.valueOf(Integer.parseInt(k)));
                    }
                    Collections.sort(sortedGids);
                    for (Integer gid : sortedGids) {
                        JSONArray arr = root.getJSONArray(String.valueOf(gid));
                        if (arr == null) continue;
                        List<HeroEquipLevelConf> list = new ArrayList<HeroEquipLevelConf>(arr.size());
                        Map<Integer, HeroEquipLevelConf> byLv = new HashMap<Integer, HeroEquipLevelConf>();
                        HeroEquipLevelConf maxConf = null;
                        for (int i = 0; i < arr.size(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            if (o == null) continue;
                            HeroEquipLevelConf c = new HeroEquipLevelConf();
                            c.gid = Integer.valueOf(o.getIntValue("gid"));
                            c.level = Integer.valueOf(o.getIntValue("lv"));
                            c.rank = Integer.valueOf(o.getIntValue("r"));
                            c.power = Integer.valueOf(o.getIntValue("po"));
                            c.icon = o.getString("ic") != null ? o.getString("ic") : "";
                            c.cost = parseCostRewards(o.getJSONArray("co"));
                            c.effects = parseNestedIntList(o.getJSONArray("eff1"));
                            c.text = parseStringList(o.getJSONArray("text"));
                            c.mastery = parseIntList(o.getJSONArray("ma"));
                            c.masteryLevelMax = Integer.valueOf(o.getIntValue("ma_lm"));
                            list.add(c);
                            byLv.put(c.level, c);
                            if (maxConf == null || c.level.intValue() > maxConf.level.intValue()) {
                                maxConf = c;
                            }
                        }
                        Collections.sort(list, new Comparator<HeroEquipLevelConf>() {
                            @Override
                            public int compare(HeroEquipLevelConf a, HeroEquipLevelConf b) {
                                return Integer.compare(a.level.intValue(), b.level.intValue());
                            }
                        });
                        equipLevelConfMap.put(gid, list);
                        equipLevelByGidAndLv.put(gid, byLv);
                        if (maxConf != null) {
                            equipMaxLevelConfMap.put(gid, maxConf);
                        }
                    }
                }
            } else {
                LoggerService.error("[HeroEquipmentService] e_l_c.json not found at {}", elcFile.getAbsolutePath());
            }

            File emlcFile = resolveConfigFile("e_m_l_c.json", customDir);
            if (emlcFile.exists()) {
                JSONObject root = JSON.parseObject(readFileUtf8(emlcFile));
                if (root != null) {
                    List<Integer> sortedGids = new ArrayList<Integer>();
                    for (String k : root.keySet()) {
                        sortedGids.add(Integer.valueOf(Integer.parseInt(k)));
                    }
                    Collections.sort(sortedGids);
                    for (Integer gid : sortedGids) {
                        JSONArray arr = root.getJSONArray(String.valueOf(gid));
                        if (arr == null) continue;
                        List<HeroEquipMasteryLevelConf> list = new ArrayList<HeroEquipMasteryLevelConf>(arr.size());
                        Map<Integer, HeroEquipMasteryLevelConf> byLv = new HashMap<Integer, HeroEquipMasteryLevelConf>();
                        for (int i = 0; i < arr.size(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            if (o == null) continue;
                            HeroEquipMasteryLevelConf c = new HeroEquipMasteryLevelConf();
                            c.gid = Integer.valueOf(o.getIntValue("gid"));
                            c.level = Integer.valueOf(o.getIntValue("lv"));
                            c.power = Integer.valueOf(o.getIntValue("po"));
                            c.cost = parseCostRewards(o.getJSONArray("co"));
                            c.effects = parseIntList(o.getJSONArray("eff"));
                            list.add(c);
                            byLv.put(c.level, c);
                        }
                        Collections.sort(list, new Comparator<HeroEquipMasteryLevelConf>() {
                            @Override
                            public int compare(HeroEquipMasteryLevelConf a, HeroEquipMasteryLevelConf b) {
                                return Integer.compare(a.level.intValue(), b.level.intValue());
                            }
                        });
                        masteryLevelConfMap.put(gid, list);
                        masteryLevelByGidAndLv.put(gid, byLv);
                    }
                }
            } else {
                LoggerService.error("[HeroEquipmentService] e_m_l_c.json not found at {}", emlcFile.getAbsolutePath());
            }

            confLoaded = true;
            LoggerService.info("[HeroEquipmentService] Loaded e_l_c={} equipments, e_m_l_c={} masteries",
                    equipLevelConfMap.size(), masteryLevelConfMap.size());
        } catch (Exception e) {
            LoggerService.error("[HeroEquipmentService] Failed to load hero equipment JSON configs", e);
        }
    }

    public Map<Integer, List<HeroEquipLevelConf>> getEquipLevelConfMap() {
        ensureConfsLoaded();
        return equipLevelConfMap;
    }

    public Map<Integer, List<HeroEquipMasteryLevelConf>> getMasteryLevelConfMap() {
        ensureConfsLoaded();
        return masteryLevelConfMap;
    }

    public HeroEquipLevelConf getEquipLevelConf(int equipGid, int level) {
        ensureConfsLoaded();
        Map<Integer, HeroEquipLevelConf> byLv = equipLevelByGidAndLv.get(equipGid);
        return byLv != null ? byLv.get(level) : null;
    }

    public HeroEquipMasteryLevelConf getMasteryLevelConf(int masteryGid, int level) {
        ensureConfsLoaded();
        Map<Integer, HeroEquipMasteryLevelConf> byLv = masteryLevelByGidAndLv.get(masteryGid);
        return byLv != null ? byLv.get(level) : null;
    }

    private List<Integer> getMasteryGidsForEquip(int equipGid) {
        ensureConfsLoaded();
        HeroEquipLevelConf maxConf = equipMaxLevelConfMap.get(equipGid);
        if (maxConf != null && maxConf.mastery != null) {
            return maxConf.mastery;
        }
        return Collections.emptyList();
    }

    // ==================== DB Load / Save ====================

    @SuppressWarnings("unchecked")
    private UserEquipState loadUserStateFromDb(long userId, boolean swallowMissingTable) {
        UserEquipState state = new UserEquipState();
        try {
            JdbcTemplate tpl = jdbc();
            List<Map<String, Object>> eqRows = tpl.queryForList(
                    "SELECT hero_gid, equip_gid, level FROM doomsday_game1.user_hero_equip WHERE user_id = ?",
                    new Object[] { userId });
            if (eqRows != null) {
                for (Map<String, Object> r : eqRows) {
                    int hGid = ((Number) r.get("hero_gid")).intValue();
                    int eGid = ((Number) r.get("equip_gid")).intValue();
                    int lv = ((Number) r.get("level")).intValue();
                    if (lv > 0) {
                        state.equipLevels.put(equipKey(hGid, eGid), Integer.valueOf(lv));
                    }
                }
            }
            List<Map<String, Object>> maRows = tpl.queryForList(
                    "SELECT hero_gid, equip_gid, mastery_gid, level FROM doomsday_game1.user_hero_equip_mastery WHERE user_id = ?",
                    new Object[] { userId });
            if (maRows != null) {
                for (Map<String, Object> r : maRows) {
                    int hGid = ((Number) r.get("hero_gid")).intValue();
                    int eGid = ((Number) r.get("equip_gid")).intValue();
                    int mGid = ((Number) r.get("mastery_gid")).intValue();
                    int lv = ((Number) r.get("level")).intValue();
                    if (lv > 0) {
                        state.masteryLevels.put(masteryKey(hGid, eGid, mGid), Integer.valueOf(lv));
                    }
                }
            }
            userStateCache.put(userId, state);
            return state;
        } catch (Exception e) {
            if (swallowMissingTable) {
                if (!dbReadWarned) {
                    dbReadWarned = true;
                    LoggerService.error("[HeroEquipmentService] DB read warning (ensure V012 migration applied)", e);
                }
                return state;
            }
            throw new RuntimeException("Failed to load hero equipment state for user " + userId, e);
        }
    }

    private UserEquipState getOrLoadState(long userId, boolean forceReloadFromDb, boolean swallowMissingTable) {
        if (!forceReloadFromDb) {
            UserEquipState cached = userStateCache.get(userId);
            if (cached != null) {
                return cached;
            }
        }
        return loadUserStateFromDb(userId, swallowMissingTable);
    }

    private void upsertEquipLevel(long userId, int heroGid, int equipGid, int slotType, int level) {
        long now = System.currentTimeMillis();
        jdbc().update(
                "INSERT INTO doomsday_game1.user_hero_equip (user_id, hero_gid, equip_gid, slot_type, level, updated_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE slot_type = VALUES(slot_type), level = VALUES(level), updated_at = VALUES(updated_at)",
                new Object[] { userId, heroGid, equipGid, slotType, level, now });
    }

    private void upsertMasteryLevel(long userId, int heroGid, int equipGid, int masteryGid, int level) {
        long now = System.currentTimeMillis();
        jdbc().update(
                "INSERT INTO doomsday_game1.user_hero_equip_mastery (user_id, hero_gid, equip_gid, mastery_gid, level, updated_at) "
                        + "VALUES (?, ?, ?, ?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE level = VALUES(level), updated_at = VALUES(updated_at)",
                new Object[] { userId, heroGid, equipGid, masteryGid, level, now });
    }

    // ==================== Power & Effect Computation ====================

    private int calcSingleEquipPower(int equipGid, int equipLevel, int m1Gid, int m1Lv, int m2Gid, int m2Lv) {
        if (equipLevel <= 0) {
            return 0;
        }
        int power = 0;
        HeroEquipLevelConf eqConf = getEquipLevelConf(equipGid, equipLevel);
        if (eqConf != null && eqConf.power != null) {
            power += eqConf.power.intValue();
        }
        if (m1Gid > 0 && m1Lv > 0) {
            HeroEquipMasteryLevelConf mc = getMasteryLevelConf(m1Gid, m1Lv);
            if (mc != null && mc.power != null) {
                power += mc.power.intValue();
            }
        }
        if (m2Gid > 0 && m2Lv > 0) {
            HeroEquipMasteryLevelConf mc = getMasteryLevelConf(m2Gid, m2Lv);
            if (mc != null && mc.power != null) {
                power += mc.power.intValue();
            }
        }
        return power;
    }

    private ViewHeroEquipment buildSingleEquipView(UserEquipState state, int heroGid, int heroStar, int slotType, int equipGid) {
        int eqLv = getIntOrZero(state.equipLevels, equipKey(heroGid, equipGid));
        List<Integer> mGids = getMasteryGidsForEquip(equipGid);
        int m1Gid = mGids.size() >= 1 ? mGids.get(0).intValue() : 0;
        int m2Gid = mGids.size() >= 2 ? mGids.get(1).intValue() : 0;
        int m1Lv = m1Gid > 0 ? getIntOrZero(state.masteryLevels, masteryKey(heroGid, equipGid, m1Gid)) : 0;
        int m2Lv = m2Gid > 0 ? getIntOrZero(state.masteryLevels, masteryKey(heroGid, equipGid, m2Gid)) : 0;

        ViewHeroEquipment v = new ViewHeroEquipment();
        v.gid = Integer.valueOf(equipGid);
        v.type = Integer.valueOf(slotType);
        v.locked = Boolean.valueOf(heroStar < getRequiredStar(slotType));
        v.level = Integer.valueOf(eqLv);
        v.mastery1Gid = Integer.valueOf(m1Gid);
        v.mastery1Level = Integer.valueOf(m1Lv);
        v.mastery2Gid = Integer.valueOf(m2Gid);
        v.mastery2Level = Integer.valueOf(m2Lv);
        v.power = Integer.valueOf(calcSingleEquipPower(equipGid, eqLv, m1Gid, m1Lv, m2Gid, m2Lv));
        return v;
    }

    private static int getIntOrZero(Map<String, Integer> map, String key) {
        Integer v = map.get(key);
        return v != null ? v.intValue() : 0;
    }

    /**
     * Builds ViewHero.eq list for ViewService.createHeroView(HeroInfo).
     * Returns null for heroes that do not have exclusive equipment unlocked.
     */
    public List<ViewHeroEquipment> buildViewHeroEquipments(long userId, HeroInfo hero) {
        if (hero == null || !isHeroEquipmentUnlocked(hero.getGid())) {
            return null;
        }
        ensureConfsLoaded();
        List<Integer> eqGids = HERO_EQUIP_GIDS.get(hero.getGid());
        if (eqGids == null || eqGids.isEmpty()) {
            return null;
        }
        UserEquipState state = getOrLoadState(userId, false, true);
        List<ViewHeroEquipment> views = new ArrayList<ViewHeroEquipment>(eqGids.size());
        for (int i = 0; i < eqGids.size(); i++) {
            views.add(buildSingleEquipView(state, hero.getGid(), hero.getStar(), i + 1, eqGids.get(i).intValue()));
        }
        return views;
    }

    /**
     * Total fight power contributed by hero exclusive equipment + masteries for a user.
     */
    public int getHeroEquipmentPower(long userId) {
        ensureConfsLoaded();
        UserEquipState state = getOrLoadState(userId, false, true);
        int totalPower = 0;
        for (Map.Entry<Integer, List<Integer>> entry : HERO_EQUIP_GIDS.entrySet()) {
            int heroGid = entry.getKey().intValue();
            for (Integer eqGidObj : entry.getValue()) {
                int eqGid = eqGidObj.intValue();
                int eqLv = getIntOrZero(state.equipLevels, equipKey(heroGid, eqGid));
                if (eqLv <= 0) continue;
                List<Integer> mGids = getMasteryGidsForEquip(eqGid);
                int m1Gid = mGids.size() >= 1 ? mGids.get(0).intValue() : 0;
                int m2Gid = mGids.size() >= 2 ? mGids.get(1).intValue() : 0;
                int m1Lv = m1Gid > 0 ? getIntOrZero(state.masteryLevels, masteryKey(heroGid, eqGid, m1Gid)) : 0;
                int m2Lv = m2Gid > 0 ? getIntOrZero(state.masteryLevels, masteryKey(heroGid, eqGid, m2Gid)) : 0;
                totalPower += calcSingleEquipPower(eqGid, eqLv, m1Gid, m1Lv, m2Gid, m2Lv);
            }
        }
        return totalPower;
    }

    /**
     * Aggregated battle/city effect bonuses from all active hero exclusive equipments & masteries.
     */
    public Map<Integer, Integer> getHeroEquipmentEffects(long userId) {
        ensureConfsLoaded();
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
        UserEquipState state = getOrLoadState(userId, false, true);
        for (Map.Entry<Integer, List<Integer>> entry : HERO_EQUIP_GIDS.entrySet()) {
            int heroGid = entry.getKey().intValue();
            for (Integer eqGidObj : entry.getValue()) {
                int eqGid = eqGidObj.intValue();
                int eqLv = getIntOrZero(state.equipLevels, equipKey(heroGid, eqGid));
                if (eqLv <= 0) continue;

                HeroEquipLevelConf eqConf = getEquipLevelConf(eqGid, eqLv);
                if (eqConf != null && eqConf.effects != null) {
                    for (List<Integer> pairList : eqConf.effects) {
                        addEffectPairs(effects, pairList);
                    }
                }
                List<Integer> mGids = getMasteryGidsForEquip(eqGid);
                for (Integer mGidObj : mGids) {
                    int mGid = mGidObj.intValue();
                    int mLv = getIntOrZero(state.masteryLevels, masteryKey(heroGid, eqGid, mGid));
                    if (mLv <= 0) continue;
                    HeroEquipMasteryLevelConf mConf = getMasteryLevelConf(mGid, mLv);
                    if (mConf != null && mConf.effects != null) {
                        addEffectPairs(effects, mConf.effects);
                    }
                }
            }
        }
        return effects;
    }

    private static void addEffectPairs(Map<Integer, Integer> target, List<Integer> pairs) {
        if (pairs == null) return;
        for (int i = 0; i + 1 < pairs.size(); i += 2) {
            int effGid = pairs.get(i).intValue();
            int effVal = pairs.get(i + 1).intValue();
            Integer prev = target.get(effGid);
            target.put(effGid, Integer.valueOf((prev != null ? prev.intValue() : 0) + effVal));
        }
    }

    private void syncHeroAfterChange(UserInfo user, HeroInfo hero) {
        if (CommonResponse.get(user.getId()) != null) {
            CommonResponse.addUpdateView(user.getId(), ViewService.instance.createHeroView(hero));
        }
        try {
            CityService.instance.refreshUserEffects(user);
        } catch (Exception e) {
            LoggerService.error("[HeroEquipmentService] refreshUserEffects error uid={}", user.getId(), e);
        }
        try {
            UserStatisticService.instance.refreshHero(user);
        } catch (Exception e) {
            LoggerService.error("[HeroEquipmentService] refreshHero stats error uid={}", user.getId(), e);
        }
    }

    private static List<Reward> computeRefundRewards(Map<String, int[]> totalCostByKey) {
        List<Reward> refunds = new ArrayList<Reward>();
        for (int[] item : totalCostByKey.values()) {
            int gid = item[0];
            int lv = item[1];
            int totalCount = item[2];
            int refundCount = (int) (((long) totalCount * HERO_EQUIP_RESET_PERCENT) / 100L);
            if (refundCount > 0) {
                refunds.add(new Reward(gid, lv, refundCount));
            }
        }
        return refunds;
    }

    private static void accumulateCost(Map<String, int[]> totalCostByKey, List<Reward> costs) {
        if (costs == null) return;
        for (Reward r : costs) {
            if (r == null || r.getCount() <= 0) continue;
            String k = r.getId() + ":" + r.getLevel();
            int[] entry = totalCostByKey.get(k);
            if (entry == null) {
                totalCostByKey.put(k, new int[] { r.getId(), r.getLevel(), r.getCount() });
            } else {
                entry[2] += r.getCount();
            }
        }
    }

    // ==================== RPC 10080: LevelUpHeroEquipment ====================

    public EquipOpResult levelUpEquipment(UserInfo user, int heroGid, int equipGid) {
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user is null");
        ensureConfsLoaded();

        int slotType = getEquipSlotType(heroGid, equipGid);
        Assertion.isTrue(slotType > 0, RPCErrorType.ErrorDataError,
                "invalid hero equipment heroGid=%d equipGid=%d", heroGid, equipGid);

        HeroInfo hero = HeroService.instance.getUserHero(user.getId(), heroGid);
        Assertion.notNull(hero, RPCErrorType.ErrorDataError, "hero not owned heroGid=%d", heroGid);

        int cityLv = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLv >= HERO_EQUIP_NEED_CITY_LEVEL, RPCErrorType.ErrorDataError,
                "city level too low for hero equipment: cur=%d need=%d", cityLv, HERO_EQUIP_NEED_CITY_LEVEL);

        int reqStar = getRequiredStar(slotType);
        Assertion.isTrue(hero.getStar() >= reqStar, RPCErrorType.ErrorDataError,
                "hero star too low for equipment slot=%d: cur=%d need=%d", slotType, hero.getStar(), reqStar);

        synchronized (lockFor(user.getId())) {
            UserEquipState state = getOrLoadState(user.getId(), true, false);
            int curLv = getIntOrZero(state.equipLevels, equipKey(heroGid, equipGid));
            int nextLv = curLv + 1;

            HeroEquipLevelConf nextConf = getEquipLevelConf(equipGid, nextLv);
            Assertion.notNull(nextConf, RPCErrorType.ErrorDataError,
                    "hero equipment already max level: equipGid=%d curLv=%d", equipGid, curLv);

            if (nextConf.cost != null && !nextConf.cost.isEmpty()) {
                RewardService.getInstance().pay(user, nextConf.cost);
            }

            upsertEquipLevel(user.getId(), heroGid, equipGid, slotType, nextLv);
            state.equipLevels.put(equipKey(heroGid, equipGid), Integer.valueOf(nextLv));

            ViewHeroEquipment view = buildSingleEquipView(state, heroGid, hero.getStar(), slotType, equipGid);
            syncHeroAfterChange(user, hero);

            EquipOpResult res = new EquipOpResult();
            res.heroGid = heroGid;
            res.equipGid = equipGid;
            res.slotType = slotType;
            res.equipLevel = nextLv;
            res.equipPower = view.power != null ? view.power.intValue() : 0;
            res.equipView = view;
            return res;
        }
    }

    // ==================== RPC 10081: LevelUpHeroEquipmentMastery ====================

    public EquipOpResult levelUpMastery(UserInfo user, int heroGid, int equipGid, int masteryGid) {
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user is null");
        ensureConfsLoaded();

        int slotType = getEquipSlotType(heroGid, equipGid);
        Assertion.isTrue(slotType > 0, RPCErrorType.ErrorDataError,
                "invalid hero equipment heroGid=%d equipGid=%d", heroGid, equipGid);

        HeroInfo hero = HeroService.instance.getUserHero(user.getId(), heroGid);
        Assertion.notNull(hero, RPCErrorType.ErrorDataError, "hero not owned heroGid=%d", heroGid);

        int cityLv = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLv >= HERO_EQUIP_NEED_CITY_LEVEL, RPCErrorType.ErrorDataError,
                "city level too low for hero equipment mastery: cur=%d need=%d", cityLv, HERO_EQUIP_NEED_CITY_LEVEL);

        synchronized (lockFor(user.getId())) {
            UserEquipState state = getOrLoadState(user.getId(), true, false);
            int eqLv = getIntOrZero(state.equipLevels, equipKey(heroGid, equipGid));
            Assertion.isTrue(eqLv > 0, RPCErrorType.ErrorDataError,
                    "hero equipment not activated: heroGid=%d equipGid=%d", heroGid, equipGid);

            HeroEquipLevelConf curEqConf = getEquipLevelConf(equipGid, eqLv);
            Assertion.notNull(curEqConf, RPCErrorType.ErrorDataError,
                    "missing equip level conf equipGid=%d lv=%d", equipGid, eqLv);
            Assertion.isTrue(curEqConf.mastery != null && curEqConf.mastery.contains(Integer.valueOf(masteryGid)),
                    RPCErrorType.ErrorDataError,
                    "mastery %d not unlocked at equipGid=%d lv=%d", masteryGid, equipGid, eqLv);

            int curMasteryLv = getIntOrZero(state.masteryLevels, masteryKey(heroGid, equipGid, masteryGid));
            int nextMasteryLv = curMasteryLv + 1;

            int cap = curEqConf.masteryLevelMax != null ? curEqConf.masteryLevelMax.intValue() : 0;
            Assertion.isTrue(nextMasteryLv <= cap, RPCErrorType.ErrorDataError,
                    "mastery level cap exceeded: next=%d cap=%d equipLv=%d", nextMasteryLv, cap, eqLv);

            HeroEquipMasteryLevelConf nextConf = getMasteryLevelConf(masteryGid, nextMasteryLv);
            Assertion.notNull(nextConf, RPCErrorType.ErrorDataError,
                    "mastery already max level: masteryGid=%d curLv=%d", masteryGid, curMasteryLv);

            if (nextConf.cost != null && !nextConf.cost.isEmpty()) {
                RewardService.getInstance().pay(user, nextConf.cost);
            }

            upsertMasteryLevel(user.getId(), heroGid, equipGid, masteryGid, nextMasteryLv);
            state.masteryLevels.put(masteryKey(heroGid, equipGid, masteryGid), Integer.valueOf(nextMasteryLv));

            ViewHeroEquipment view = buildSingleEquipView(state, heroGid, hero.getStar(), slotType, equipGid);
            syncHeroAfterChange(user, hero);

            EquipOpResult res = new EquipOpResult();
            res.heroGid = heroGid;
            res.equipGid = equipGid;
            res.slotType = slotType;
            res.equipLevel = eqLv;
            res.masteryGid = masteryGid;
            res.masteryLevel = nextMasteryLv;
            res.equipPower = view.power != null ? view.power.intValue() : 0;
            res.equipView = view;
            return res;
        }
    }

    // ==================== RPC 10082: ResetHeroEquipment ====================

    public EquipOpResult resetEquipment(UserInfo user, int heroGid, int equipGid) {
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user is null");
        ensureConfsLoaded();

        int slotType = getEquipSlotType(heroGid, equipGid);
        Assertion.isTrue(slotType > 0, RPCErrorType.ErrorDataError,
                "invalid hero equipment heroGid=%d equipGid=%d", heroGid, equipGid);

        HeroInfo hero = HeroService.instance.getUserHero(user.getId(), heroGid);
        Assertion.notNull(hero, RPCErrorType.ErrorDataError, "hero not owned heroGid=%d", heroGid);

        synchronized (lockFor(user.getId())) {
            UserEquipState state = getOrLoadState(user.getId(), true, false);
            int curLv = getIntOrZero(state.equipLevels, equipKey(heroGid, equipGid));
            Assertion.isTrue(curLv > 0, RPCErrorType.ErrorDataError,
                    "hero equipment not active, cannot reset: heroGid=%d equipGid=%d", heroGid, equipGid);

            // Client rule (dd_mb_heroequipdetail.txt:344): must reset all masteries first
            List<Integer> mGids = getMasteryGidsForEquip(equipGid);
            for (Integer mGidObj : mGids) {
                int mLv = getIntOrZero(state.masteryLevels, masteryKey(heroGid, equipGid, mGidObj.intValue()));
                Assertion.isTrue(mLv == 0, RPCErrorType.ErrorDataError,
                        "must reset mastery %d (lv=%d) before resetting equipment %d", mGidObj.intValue(), mLv, equipGid);
            }

            Map<String, int[]> totalCostByKey = new LinkedHashMap<String, int[]>();
            for (int lv = 1; lv <= curLv; lv++) {
                HeroEquipLevelConf c = getEquipLevelConf(equipGid, lv);
                if (c != null) {
                    accumulateCost(totalCostByKey, c.cost);
                }
            }
            List<Reward> refundRewards = computeRefundRewards(totalCostByKey);

            upsertEquipLevel(user.getId(), heroGid, equipGid, slotType, 0);
            state.equipLevels.remove(equipKey(heroGid, equipGid));

            for (Reward r : refundRewards) {
                RewardService.getInstance().giveReward(user, r);
            }

            ViewHeroEquipment view = buildSingleEquipView(state, heroGid, hero.getStar(), slotType, equipGid);
            syncHeroAfterChange(user, hero);

            EquipOpResult res = new EquipOpResult();
            res.heroGid = heroGid;
            res.equipGid = equipGid;
            res.slotType = slotType;
            res.equipLevel = 0;
            res.equipPower = 0;
            res.equipView = view;
            res.refundRewards = refundRewards;
            return res;
        }
    }

    // ==================== RPC 10083: ResetHeroEquipmentMastery ====================

    public EquipOpResult resetMastery(UserInfo user, int heroGid, int equipGid, int masteryGid) {
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user is null");
        ensureConfsLoaded();

        int slotType = getEquipSlotType(heroGid, equipGid);
        Assertion.isTrue(slotType > 0, RPCErrorType.ErrorDataError,
                "invalid hero equipment heroGid=%d equipGid=%d", heroGid, equipGid);

        List<Integer> mGids = getMasteryGidsForEquip(equipGid);
        Assertion.isTrue(mGids.contains(Integer.valueOf(masteryGid)), RPCErrorType.ErrorDataError,
                "mastery %d does not belong to equipGid=%d", masteryGid, equipGid);

        HeroInfo hero = HeroService.instance.getUserHero(user.getId(), heroGid);
        Assertion.notNull(hero, RPCErrorType.ErrorDataError, "hero not owned heroGid=%d", heroGid);

        synchronized (lockFor(user.getId())) {
            UserEquipState state = getOrLoadState(user.getId(), true, false);
            int eqLv = getIntOrZero(state.equipLevels, equipKey(heroGid, equipGid));
            int curMasteryLv = getIntOrZero(state.masteryLevels, masteryKey(heroGid, equipGid, masteryGid));
            Assertion.isTrue(curMasteryLv > 0, RPCErrorType.ErrorDataError,
                    "mastery not active, cannot reset: masteryGid=%d", masteryGid);

            Map<String, int[]> totalCostByKey = new LinkedHashMap<String, int[]>();
            for (int lv = 1; lv <= curMasteryLv; lv++) {
                HeroEquipMasteryLevelConf c = getMasteryLevelConf(masteryGid, lv);
                if (c != null) {
                    accumulateCost(totalCostByKey, c.cost);
                }
            }
            List<Reward> refundRewards = computeRefundRewards(totalCostByKey);

            upsertMasteryLevel(user.getId(), heroGid, equipGid, masteryGid, 0);
            state.masteryLevels.remove(masteryKey(heroGid, equipGid, masteryGid));

            for (Reward r : refundRewards) {
                RewardService.getInstance().giveReward(user, r);
            }

            ViewHeroEquipment view = buildSingleEquipView(state, heroGid, hero.getStar(), slotType, equipGid);
            syncHeroAfterChange(user, hero);

            EquipOpResult res = new EquipOpResult();
            res.heroGid = heroGid;
            res.equipGid = equipGid;
            res.slotType = slotType;
            res.equipLevel = eqLv;
            res.masteryGid = masteryGid;
            res.masteryLevel = 0;
            res.equipPower = view.power != null ? view.power.intValue() : 0;
            res.equipView = view;
            res.refundRewards = refundRewards;
            return res;
        }
    }
}
