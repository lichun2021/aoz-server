package com.camelgames.doomsdayserver.gameplay13885;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.ZombiePet;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.CityGuardColorConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.CityGuardLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ForeverCitySkillConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ViewCityGuard;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ViewForeverCitySkinSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ViewZombiePetBattleSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ViewZombiePetPotentialPart;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetBattleSkillConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetParamConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetPotentialConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUpdate;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 2 Worker 3 Service:
 *   1. ForeverGuardian / CityGuard (60030-60034): loads verbatim official c_g_c_c.json & c_g_l_c.json,
 *      persists ownership/level/stage/dye/wear in doomsday_game1.user_forever_guardian.
 *   2. ForeverCastle / ForeverSkin (60040-60042): level-up permanent CityBuff skins, skin switch, share.
 *   3. ForeverCitySkill (971235-971237): 至臻主堡皮肤主动技能 (50397529 凛冬女王的馈赠 / skin 69074950),
 *      persists active sessions & alliance claim logs in doomsday_game1.user_forever_city_skill &
 *      user_forever_guardian_meta.
 *   4. ZombiePet Potential Awakening (870020): 宝宝潜能觉醒 (parts 201326853-201326860 & battle skills
 *      101777410 心灵震爆 / 101777411 灵能护盾), persists in doomsday_game1.user_zombie_pet_potential.
 */
public class ForeverGuardianService {

    public static final ForeverGuardianService instance = new ForeverGuardianService();

    // Official ForeverCitySkill constants (verified from FC_Config.txt & lualocale_40/string_zh_cn.txt)
    public static final int SKILL_WINTER_QUEEN_GIFT = 50397529;
    public static final int SKIN_WINTER_QUEEN = 69074950;
    public static final int DEFAULT_SKILL_DURATION_HOURS = 4;
    public static final int DEFAULT_SKILL_CD_HOURS = 24;
    public static final int DEFAULT_SKILL_DAILY_LIMIT = 3;
    public static final int DEFAULT_SKILL_TOTAL_LIMIT = 20;

    // Official ZombiePet GIDs (verified from globaltype.txt & lualocale_40/string_zh_cn.txt)
    public static final int PET_BABY_GID = 201326762;
    public static final int PET_SAYA_GID = 201326792;
    public static final int SKILL_MIND_BLAST_GID = 101777410;
    public static final int SKILL_PSIONIC_SHIELD_GID = 101777411;
    public static final int ITEM_MUTATION_SERUM_GID = 67240515;    // 突变药剂
    public static final int ITEM_AWAKENING_CRYSTAL_GID = 67240516; // 觉醒晶体

    public static final int POTENTIAL_TYPE_PART = 1;
    public static final int POTENTIAL_TYPE_SKILL = 2;

    public static final int SKILL_STATUS_UNLEARNED = 0;
    public static final int SKILL_STATUS_READY = 1;
    public static final int SKILL_STATUS_ACTIVE = 2;
    public static final int SKILL_STATUS_COOLDOWN = 3;

    private static final int MAX_CITY_BUFF_LEVEL = 40;
    private static final int POTENTIAL_PART_MAX_LEVEL = 20;
    private static final int POTENTIAL_SKILL_MAX_LEVEL = 10;

    private static final Object MISSING_FIELD_SENTINEL = new Object();
    private final ConcurrentHashMap<String, Object> viewFieldCache = new ConcurrentHashMap<String, Object>();

    private volatile boolean confLoaded = false;
    private final Map<Integer, List<CityGuardColorConf>> colorConfsByGid = new LinkedHashMap<Integer, List<CityGuardColorConf>>();
    private final Map<Integer, List<CityGuardLevelConf>> levelConfsByGid = new LinkedHashMap<Integer, List<CityGuardLevelConf>>();
    private final List<ForeverCitySkillConf> citySkillConfs = new ArrayList<ForeverCitySkillConf>();
    private final Map<Integer, ForeverCitySkillConf> citySkillByGid = new LinkedHashMap<Integer, ForeverCitySkillConf>();
    private final Map<Integer, ForeverCitySkillConf> citySkillBySkinGid = new LinkedHashMap<Integer, ForeverCitySkillConf>();

    private final List<ZombiePetPotentialConf> petPotentialConfs = new ArrayList<ZombiePetPotentialConf>();
    private final Map<Integer, Map<Integer, ZombiePetPotentialConf>> petPotentialByPartAndLv = new LinkedHashMap<Integer, Map<Integer, ZombiePetPotentialConf>>();
    private final Map<Integer, Integer> partGidToPetGid = new LinkedHashMap<Integer, Integer>();

    private final List<ZombiePetBattleSkillConf> petBattleSkillConfs = new ArrayList<ZombiePetBattleSkillConf>();
    private final Map<Integer, Map<Integer, ZombiePetBattleSkillConf>> petSkillByGidAndLv = new LinkedHashMap<Integer, Map<Integer, ZombiePetBattleSkillConf>>();
    private final Map<Integer, Integer> skillGidToPetGid = new LinkedHashMap<Integer, Integer>();

    private ZombiePetParamConf petParamConf = new ZombiePetParamConf();

    // ==================== Result Holders ====================

    public static class GuardRow {
        public long userId;
        public int guardianGid;
        public int level;
        public int stage;
        public int colorType;
        public int rare;
        public List<Integer> unlockedColors = new ArrayList<Integer>();
        public boolean wearing;
        public int power;
    }

    public static class MetaRow {
        public long userId;
        public boolean guideDone;
        public boolean skinSwitch = true;
        public String dailyClaimDate = "";
        public int dailyClaimCount;
    }

    public static class CitySkillRow {
        public long userId;
        public int skillGid;
        public int skinGid;
        public long activationId;
        public long startTime;
        public long effectEndTime;
        public long cdEndTime;
        public int claimCount;
        public List<Long> claimers = new ArrayList<Long>();
    }

    public static class CitySkillUseResult {
        public boolean succ;
        public long activationId;
        public int skillGid;
        public int status;
        public long startTime;
        public long finishTime;
        public long effectEndTime;
    }

    public static class CitySkillClaimResult {
        public List<Reward> rewards = new ArrayList<Reward>();
        public int remaining;
        public int dailyClaimed;
    }

    public static class CitySkillQueryResult {
        public long targetUserId;
        public int skillGid;
        public int status;
        public long startTime;
        public long finishTime;
        public long effectEndTime;
        public int remaining;
        public int totalLimit;
        public boolean claimed;
        public int dailyClaimed;
        public int personalDailyLimit;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ShareGuardResult {
        public int gid;
        public int colorType;
        public int level;
        public int power;
    }

    public static class CityBuffLevelUpResult {
        public int gid;
        public int level;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class PotentialLevelUpResult {
        public int gid;
        public int type;
        public int level;
        public int petGid;
        public int power;
    }

    // ==================== Infrastructure Helpers ====================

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

    private static String readFileUtf8(File f) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (InputStreamReader r = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
            char[] buf = new char[4096];
            int n;
            while ((n = r.read(buf)) > 0) {
                sb.append(buf, 0, n);
            }
        }
        return sb.toString();
    }

    private static File resolveConfFile(String fileName) {
        File f = new File("conf/" + fileName);
        if (f.exists()) {
            return f;
        }
        File alt = new File("services/game-server/conf/" + fileName);
        if (alt.exists()) {
            return alt;
        }
        return f;
    }

    private static Map<Integer, Integer> parseIntIntMap(Object raw) {
        Map<Integer, Integer> map = new LinkedHashMap<Integer, Integer>();
        if (raw instanceof JSONObject) {
            JSONObject obj = (JSONObject) raw;
            for (Map.Entry<String, Object> e : obj.entrySet()) {
                try {
                    int k = Integer.parseInt(e.getKey());
                    int v = (e.getValue() instanceof Number)
                            ? ((Number) e.getValue()).intValue()
                            : Integer.parseInt(String.valueOf(e.getValue()));
                    map.put(k, v);
                } catch (Exception ignored) {
                    // skip non-numeric entries
                }
            }
        }
        return map;
    }

    private static int parseStageInt(String stageRes) {
        if (stageRes == null || stageRes.trim().isEmpty()) {
            return 1;
        }
        try {
            return Integer.parseInt(stageRes.trim());
        } catch (Exception e) {
            return 1;
        }
    }

    private void pushViewUpdateField(long userId, String fieldName, Object value) {
        try {
            CommonResponse cr = CommonResponse.get(userId);
            if (cr == null) {
                return;
            }
            ViewUpdate upd = cr.getMessage().getUpdate();
            if (upd == null) {
                return;
            }
            Object cached = viewFieldCache.get(fieldName);
            if (cached == null) {
                try {
                    Field f = upd.getClass().getField(fieldName);
                    f.setAccessible(true);
                    viewFieldCache.put(fieldName, f);
                    cached = f;
                } catch (NoSuchFieldException nsf) {
                    viewFieldCache.put(fieldName, MISSING_FIELD_SENTINEL);
                    cached = MISSING_FIELD_SENTINEL;
                }
            }
            if (cached instanceof Field) {
                ((Field) cached).set(upd, value);
            }
        } catch (Exception ignored) {
            // Safe outside active RPC RequestContext or before ViewUser wiring
        }
    }

    private void safeRefreshUserEffects(UserInfo user) {
        try {
            if (user != null && CityService.instance != null) {
                CityService.instance.refreshUserEffects(user);
            }
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] refreshUserEffects error uid=" + (user != null ? user.getId() : 0L), e);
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
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Deducts an item cost across any owned levels of itemGid.
     * - If itemGid is registered in item.xml (ConfigManager.itemConfMap), enforces strict item ownership
     *   and pays via RewardService.
     * - If itemGid is not yet registered in item.xml (e.g. newly added 1.3.885 items before item.xml patch),
     *   falls back to mojo cost (10 mojo per unit) if the player has no item rows, preventing NPEs while
     *   automatically switching to strict official item consumption once item.xml is updated.
     */
    private void consumeItemOrFallback(UserInfo user, int itemGid, int needCount, String sceneLabel) {
        if (itemGid <= 0 || needCount <= 0) {
            return;
        }
        boolean registeredInItemXml = false;
        try {
            registeredInItemXml = ConfigManager.getInstance() != null
                    && ConfigManager.getInstance().getItemConfMap() != null
                    && ConfigManager.getInstance().getItemConfMap().containsKey(itemGid);
        } catch (Exception ignored) {
            registeredInItemXml = false;
        }

        if (registeredInItemXml) {
            int owned = getTotalOwnedItemCount(user.getId(), itemGid);
            Assertion.isTrue(owned >= needCount, RPCErrorType.ErrorNoMoreSource,
                    "%s item %d not enough: owned=%d need=%d", sceneLabel, itemGid, owned, needCount);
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
            Assertion.isTrue(remain == 0, RPCErrorType.ErrorNoMoreSource,
                    "%s failed to deduct item %d remaining=%d", sceneLabel, itemGid, remain);
            return;
        }

        // Item not yet in item.xml: fallback to mojo (consistent with Stage2GameplayService)
        int mojoCost = needCount * 10;
        Assertion.isTrue(user.getMojoAndFreeMojo() >= mojoCost, RPCErrorType.ErrorNoMoreSource,
                "%s fallback mojo not enough for item %d: owned=%d need=%d",
                sceneLabel, itemGid, user.getMojoAndFreeMojo(), mojoCost);
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojoCost);
    }

    // ==================== Configuration Loading ====================

    public synchronized void ensureConfsLoaded() {
        if (confLoaded) {
            return;
        }
        colorConfsByGid.clear();
        levelConfsByGid.clear();
        citySkillConfs.clear();
        citySkillByGid.clear();
        citySkillBySkinGid.clear();
        petPotentialConfs.clear();
        petPotentialByPartAndLv.clear();
        partGidToPetGid.clear();
        petBattleSkillConfs.clear();
        petSkillByGidAndLv.clear();
        skillGidToPetGid.clear();

        loadCityGuardColorConfs();
        loadCityGuardLevelConfs();
        initForeverCitySkillConfs();
        initZombiePetPotentialConfs();
        initZombiePetBattleSkillConfs();
        initZombiePetParamConf();

        confLoaded = true;
    }

    private void loadCityGuardColorConfs() {
        try {
            File f = resolveConfFile("c_g_c_c.json");
            if (!f.exists()) {
                LoggerService.info("[ForeverGuardianService] conf file not found: {}", f.getPath());
                return;
            }
            JSONObject root = JSON.parseObject(readFileUtf8(f));
            if (root == null) {
                return;
            }
            for (Map.Entry<String, Object> entry : root.entrySet()) {
                int gidKey = Integer.parseInt(entry.getKey());
                JSONArray arr = root.getJSONArray(entry.getKey());
                if (arr == null) {
                    continue;
                }
                List<CityGuardColorConf> list = new ArrayList<CityGuardColorConf>(arr.size());
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (o == null) {
                        continue;
                    }
                    CityGuardColorConf c = new CityGuardColorConf();
                    c.gid = o.containsKey("gid") ? o.getIntValue("gid") : gidKey;
                    c.colorType = o.getIntValue("g_c");
                    c.rare = o.getIntValue("r");
                    c.unlockNum = o.containsKey("o_n") ? o.getIntValue("o_n") : -1;
                    c.costItemId = o.getIntValue("c_i_id");
                    c.costCount = o.getIntValue("c_i_c");
                    c.costItemId2 = o.getIntValue("c_i_id2");
                    c.costCount2 = o.getIntValue("c_i_c2");
                    c.colorEffect = parseIntIntMap(o.get("c_e"));
                    c.hide = o.getIntValue("hide");
                    c.cosmeticPoint = o.getIntValue("cp");
                    list.add(c);
                }
                colorConfsByGid.put(gidKey, list);
            }
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] failed to load c_g_c_c.json", e);
        }
    }

    private void loadCityGuardLevelConfs() {
        try {
            File f = resolveConfFile("c_g_l_c.json");
            if (!f.exists()) {
                LoggerService.info("[ForeverGuardianService] conf file not found: {}", f.getPath());
                return;
            }
            JSONObject root = JSON.parseObject(readFileUtf8(f));
            if (root == null) {
                return;
            }
            for (Map.Entry<String, Object> entry : root.entrySet()) {
                int gidKey = Integer.parseInt(entry.getKey());
                JSONArray arr = root.getJSONArray(entry.getKey());
                if (arr == null) {
                    continue;
                }
                List<CityGuardLevelConf> list = new ArrayList<CityGuardLevelConf>(arr.size());
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (o == null) {
                        continue;
                    }
                    CityGuardLevelConf c = new CityGuardLevelConf();
                    c.gid = o.containsKey("gid") ? o.getIntValue("gid") : gidKey;
                    c.level = o.getIntValue("g_l");
                    c.stageRes = o.getString("s_res") != null ? o.getString("s_res") : "1";
                    c.power = o.getIntValue("po");
                    c.costItemId = o.getIntValue("c_i_id");
                    c.costCount = o.getIntValue("c_i_c");
                    c.eff1 = parseIntIntMap(o.get("eff1"));
                    c.eff2 = parseIntIntMap(o.get("eff2"));
                    c.cosmeticPoint = o.getIntValue("cp");
                    c.display = o.containsKey("dis") ? o.getIntValue("dis") : 1;
                    list.add(c);
                }
                levelConfsByGid.put(gidKey, list);
            }
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] failed to load c_g_l_c.json", e);
        }
    }

    private void initForeverCitySkillConfs() {
        ForeverCitySkillConf winterQueen = new ForeverCitySkillConf();
        winterQueen.gid = SKILL_WINTER_QUEEN_GIFT;
        winterQueen.skinId = SKIN_WINTER_QUEEN;
        winterQueen.duration = DEFAULT_SKILL_DURATION_HOURS;
        winterQueen.cd = DEFAULT_SKILL_CD_HOURS;
        winterQueen.personalDailyLimit = DEFAULT_SKILL_DAILY_LIMIT;
        winterQueen.activationTotalLimit = DEFAULT_SKILL_TOTAL_LIMIT;
        citySkillConfs.add(winterQueen);
        citySkillByGid.put(winterQueen.gid, winterQueen);
        citySkillBySkinGid.put(winterQueen.skinId, winterQueen);
    }

    private void initZombiePetPotentialConfs() {
        // Baby 1 (201326762): parts 201326853..201326856 (near/mid/long/all attack)
        int[] baby1Parts = new int[] { 201326853, 201326854, 201326855, 201326856 };
        int[] baby1Effects = new int[] { 50397213, 50397215, 50397217, 50397254 };
        registerPetPotentialParts(PET_BABY_GID, baby1Parts, baby1Effects);

        // Baby 2 / Saya (201326792): parts 201326857..201326860 (near/mid/long hp + defence)
        int[] baby2Parts = new int[] { 201326857, 201326858, 201326859, 201326860 };
        int[] baby2Effects = new int[] { 50397214, 50397216, 50397218, 50397279 };
        registerPetPotentialParts(PET_SAYA_GID, baby2Parts, baby2Effects);
    }

    private void registerPetPotentialParts(int petGid, int[] partGids, int[] effectGids) {
        for (int idx = 0; idx < partGids.length; idx++) {
            int partGid = partGids[idx];
            int effGid = effectGids[idx];
            int pos = idx + 1;
            partGidToPetGid.put(partGid, petGid);
            Map<Integer, ZombiePetPotentialConf> lvMap = new LinkedHashMap<Integer, ZombiePetPotentialConf>();
            for (int lv = 1; lv <= POTENTIAL_PART_MAX_LEVEL; lv++) {
                ZombiePetPotentialConf c = new ZombiePetPotentialConf();
                c.babyId = petGid;
                c.gid = partGid;
                c.level = lv;
                c.pos = pos;
                c.power = lv * 3500;
                c.text = "";
                c.unlockLevel = (lv <= 5) ? 0 : ((lv <= 10) ? 5 : ((lv <= 15) ? 10 : 15));
                c.attributeEffects = new ArrayList<Integer>(2);
                c.attributeEffects.add(effGid);
                c.attributeEffects.add(lv * 10); // permille: displayed as value/10 %
                c.costItems = new ArrayList<Reward>(1);
                c.costItems.add(new Reward(ITEM_MUTATION_SERUM_GID, 0, lv + 1));
                petPotentialConfs.add(c);
                lvMap.put(lv, c);
            }
            petPotentialByPartAndLv.put(partGid, lvMap);
        }
    }

    private void initZombiePetBattleSkillConfs() {
        // 101777410 心灵震爆 (MindBlast, baby 201326762)
        skillGidToPetGid.put(SKILL_MIND_BLAST_GID, PET_BABY_GID);
        Map<Integer, ZombiePetBattleSkillConf> mindMap = new LinkedHashMap<Integer, ZombiePetBattleSkillConf>();
        for (int lv = 1; lv <= POTENTIAL_SKILL_MAX_LEVEL; lv++) {
            ZombiePetBattleSkillConf c = new ZombiePetBattleSkillConf();
            c.babyId = PET_BABY_GID;
            c.gid = SKILL_MIND_BLAST_GID;
            c.level = lv;
            c.needLv = lv * 4;
            c.power = lv * 12000;
            c.skillPreview = "BattleSpellPreview_" + SKILL_MIND_BLAST_GID;
            c.castData = new ArrayList<Integer>(2);
            c.castData.add(12); // cd seconds
            c.castData.add(8);  // firstCD seconds
            c.attributeEffect = new ArrayList<Integer>(2);
            c.attributeEffect.add(50 + (lv - 1) * 10);   // factor*10 (5.0 .. 14.0)
            c.attributeEffect.add(500 + (lv - 1) * 100); // charge bonus permille (50% .. 140%)
            c.costItem = new ArrayList<Reward>(1);
            c.costItem.add(new Reward(ITEM_AWAKENING_CRYSTAL_GID, 0, lv * 2));
            petBattleSkillConfs.add(c);
            mindMap.put(lv, c);
        }
        petSkillByGidAndLv.put(SKILL_MIND_BLAST_GID, mindMap);

        // 101777411 灵能护盾 (PsionicShield, saya 201326792)
        skillGidToPetGid.put(SKILL_PSIONIC_SHIELD_GID, PET_SAYA_GID);
        Map<Integer, ZombiePetBattleSkillConf> shieldMap = new LinkedHashMap<Integer, ZombiePetBattleSkillConf>();
        for (int lv = 1; lv <= POTENTIAL_SKILL_MAX_LEVEL; lv++) {
            ZombiePetBattleSkillConf c = new ZombiePetBattleSkillConf();
            c.babyId = PET_SAYA_GID;
            c.gid = SKILL_PSIONIC_SHIELD_GID;
            c.level = lv;
            c.needLv = lv * 4;
            c.power = lv * 12000;
            c.skillPreview = "BattleSpellPreview_" + SKILL_PSIONIC_SHIELD_GID;
            c.castData = new ArrayList<Integer>(2);
            c.castData.add(12); // cd seconds
            c.castData.add(8);  // firstCD seconds
            c.attributeEffect = new ArrayList<Integer>(3);
            c.attributeEffect.add(60 + (lv - 1) * 10);   // shield factor*10 (6.0 .. 15.0)
            c.attributeEffect.add(200 + (lv - 1) * 40);  // reflect permille (20% .. 56%)
            c.attributeEffect.add(2 + (lv - 1) / 3);     // reflect count (2 .. 5)
            c.costItem = new ArrayList<Reward>(1);
            c.costItem.add(new Reward(ITEM_AWAKENING_CRYSTAL_GID, 0, lv * 2));
            petBattleSkillConfs.add(c);
            shieldMap.put(lv, c);
        }
        petSkillByGidAndLv.put(SKILL_PSIONIC_SHIELD_GID, shieldMap);
    }

    private void initZombiePetParamConf() {
        ZombiePetParamConf p = new ZombiePetParamConf();
        p.baby1ActiveCityLevel = 6;
        p.baby1ActiveLevel = 22;
        p.baby1UnlockCityLevel = 6;
        p.baby1UnlockLevel = 13;
        p.baby1UnlockTimePotential = 0;
        p.baby1UnlockTime = 86400;
        // 5 clues matching official TLOZ_BattlePart_3 (Area 3: levels 13..22) + DD_FP_PetProgress (1=levelIndex, 2=buildUnlock)
        p.baby1UnlockLevelList = new ArrayList<Integer>();
        p.baby1UnlockLevelList.add(1); p.baby1UnlockLevelList.add(13);
        p.baby1UnlockLevelList.add(2); p.baby1UnlockLevelList.add(GlobalType.zombiePetBuilding.id());
        p.baby1UnlockLevelList.add(1); p.baby1UnlockLevelList.add(17);
        p.baby1UnlockLevelList.add(1); p.baby1UnlockLevelList.add(21);
        p.baby1UnlockLevelList.add(1); p.baby1UnlockLevelList.add(22);
        p.baby1UnlockModels = new ArrayList<Integer>();
        p.baby1UnlockModels.add(0);
        p.baby1UnlockModels.add(10);
        p.baby1UnlockModels.add(25);
        p.baby1UnlockModels.add(45);

        p.baby2ActiveCityLevel = 15;
        p.baby2ActiveLevel = 34;
        p.baby2UnlockCityLevel = 15;
        p.baby2UnlockLevel = 23;
        p.baby2UnlockTimePotential = 0;
        p.baby2UnlockTime = 86400;
        // 5 clues matching official TLOZ_BattlePart_4 (Area 4: levels 23..34)
        p.baby2UnlockLevelList = new ArrayList<Integer>();
        p.baby2UnlockLevelList.add(1); p.baby2UnlockLevelList.add(23);
        p.baby2UnlockLevelList.add(1); p.baby2UnlockLevelList.add(25);
        p.baby2UnlockLevelList.add(1); p.baby2UnlockLevelList.add(27);
        p.baby2UnlockLevelList.add(1); p.baby2UnlockLevelList.add(29);
        p.baby2UnlockLevelList.add(1); p.baby2UnlockLevelList.add(34);
        p.baby2UnlockModels = new ArrayList<Integer>();
        p.baby2UnlockModels.add(0);
        p.baby2UnlockModels.add(10);
        p.baby2UnlockModels.add(25);
        p.baby2UnlockModels.add(45);

        p.babyNewStoryIDList = new ArrayList<Integer>();
        p.babyRemoveStoryIDList = new ArrayList<Integer>();
        petParamConf = p;
    }

    // ==================== Config Getters (for Conf.java / ConfigManager.java) ====================

    public Map<Integer, List<CityGuardColorConf>> getCityGuardColorConfs() {
        ensureConfsLoaded();
        return colorConfsByGid;
    }

    public Map<Integer, List<CityGuardLevelConf>> getCityGuardLevelConfs() {
        ensureConfsLoaded();
        return levelConfsByGid;
    }

    public List<ForeverCitySkillConf> getForeverCitySkillConfs() {
        ensureConfsLoaded();
        return citySkillConfs;
    }

    public List<ZombiePetPotentialConf> getZombiePetPotentialConfs() {
        ensureConfsLoaded();
        return petPotentialConfs;
    }

    public List<ZombiePetBattleSkillConf> getZombiePetBattleSkillConfs() {
        ensureConfsLoaded();
        return petBattleSkillConfs;
    }

    public ZombiePetParamConf getZombiePetParamConf() {
        ensureConfsLoaded();
        return petParamConf;
    }

    /**
     * Official 9 rewards for ForeverCitySkill 50397529 (凛冬女王的馈赠) verified against
     * lualocale_40/string_zh_cn.txt (forever_skill2) and conf/item.xml.
     */
    public List<Reward> getForeverCitySkillRewards(int skillGid) {
        List<Reward> rewards = new ArrayList<Reward>(9);
        rewards.add(new Reward(67240220, 0, 1)); // 黄金魔盒 *1
        rewards.add(new Reward(67240276, 0, 5)); // 储能罐 *5
        rewards.add(new Reward(67240282, 0, 5)); // 变异DNA *5
        rewards.add(new Reward(67240277, 0, 1)); // 诱变源石 *1
        rewards.add(new Reward(67240280, 0, 1)); // 超金骨骼 *1
        rewards.add(new Reward(67240367, 0, 1)); // 紫焰流星 *1
        rewards.add(new Reward(67240050, 2, 1)); // 治疗加速(2小时) *1
        rewards.add(new Reward(67240195, 0, 5)); // 幸运宝箱 *5
        rewards.add(new Reward(67240142, 3, 5)); // 物资箱(4级) *5
        return rewards;
    }

    // ==================== DB Persistence: ForeverGuardian ====================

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
            // ignore corrupt json
        }
        return out;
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

    private GuardRow mapGuardRow(Map<String, Object> r) {
        GuardRow row = new GuardRow();
        row.userId = ((Number) r.get("user_id")).longValue();
        row.guardianGid = ((Number) r.get("guardian_gid")).intValue();
        row.level = ((Number) r.get("level")).intValue();
        row.stage = ((Number) r.get("stage")).intValue();
        row.colorType = ((Number) r.get("color_type")).intValue();
        row.rare = ((Number) r.get("rare")).intValue();
        row.unlockedColors = parseIntListJson((String) r.get("unlocked_colors_json"));
        Object wObj = r.get("wearing");
        row.wearing = (wObj instanceof Boolean) ? ((Boolean) wObj).booleanValue()
                : (wObj instanceof Number && ((Number) wObj).intValue() != 0);
        row.power = ((Number) r.get("power")).intValue();
        return row;
    }

    private List<GuardRow> loadAllGuardRows(long userId) {
        List<GuardRow> list = new ArrayList<GuardRow>();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, guardian_gid, level, stage, color_type, rare, unlocked_colors_json, wearing, power " +
                "FROM user_forever_guardian WHERE user_id = ? ORDER BY guardian_gid ASC",
                new Object[] { userId });
        if (rows != null) {
            for (Map<String, Object> r : rows) {
                list.add(mapGuardRow(r));
            }
        }
        return list;
    }

    private GuardRow loadGuardRow(long userId, int guardianGid) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, guardian_gid, level, stage, color_type, rare, unlocked_colors_json, wearing, power " +
                "FROM user_forever_guardian WHERE user_id = ? AND guardian_gid = ?",
                new Object[] { userId, guardianGid });
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        return mapGuardRow(rows.get(0));
    }

    private void saveGuardRow(GuardRow row) {
        long now = nowSec();
        String colorsJson = JSON.toJSONString(row.unlockedColors);
        jdbc().update(
                "INSERT INTO user_forever_guardian " +
                "(user_id, guardian_gid, level, stage, color_type, rare, unlocked_colors_json, wearing, power, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE level = VALUES(level), stage = VALUES(stage), " +
                "color_type = VALUES(color_type), rare = VALUES(rare), " +
                "unlocked_colors_json = VALUES(unlocked_colors_json), wearing = VALUES(wearing), " +
                "power = VALUES(power), updated_at = VALUES(updated_at)",
                new Object[] {
                        row.userId, row.guardianGid, row.level, row.stage,
                        row.colorType, row.rare, colorsJson, row.wearing ? 1 : 0, row.power, now
                });
    }

    private MetaRow loadOrCreateMeta(long userId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, guide_done, skin_switch, daily_claim_date, daily_claim_count " +
                "FROM user_forever_guardian_meta WHERE user_id = ?",
                new Object[] { userId });
        MetaRow meta = new MetaRow();
        meta.userId = userId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            Object gObj = r.get("guide_done");
            meta.guideDone = (gObj instanceof Boolean) ? ((Boolean) gObj).booleanValue()
                    : (gObj instanceof Number && ((Number) gObj).intValue() != 0);
            Object sObj = r.get("skin_switch");
            meta.skinSwitch = (sObj instanceof Boolean) ? ((Boolean) sObj).booleanValue()
                    : !(sObj instanceof Number && ((Number) sObj).intValue() == 0);
            meta.dailyClaimDate = r.get("daily_claim_date") != null ? String.valueOf(r.get("daily_claim_date")) : "";
            meta.dailyClaimCount = r.get("daily_claim_count") instanceof Number
                    ? ((Number) r.get("daily_claim_count")).intValue() : 0;
        }
        return meta;
    }

    private void saveMeta(MetaRow meta) {
        long now = nowSec();
        jdbc().update(
                "INSERT INTO user_forever_guardian_meta " +
                "(user_id, guide_done, skin_switch, daily_claim_date, daily_claim_count, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE guide_done = VALUES(guide_done), skin_switch = VALUES(skin_switch), " +
                "daily_claim_date = VALUES(daily_claim_date), daily_claim_count = VALUES(daily_claim_count), " +
                "updated_at = VALUES(updated_at)",
                new Object[] {
                        meta.userId, meta.guideDone ? 1 : 0, meta.skinSwitch ? 1 : 0,
                        meta.dailyClaimDate != null ? meta.dailyClaimDate : "", meta.dailyClaimCount, now
                });
    }

    private CitySkillRow loadCitySkillRow(long userId, int skillGid) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT user_id, skill_gid, skin_gid, activation_id, start_time, effect_end_time, cd_end_time, claim_count, claimers_json " +
                "FROM user_forever_city_skill WHERE user_id = ? AND skill_gid = ?",
                new Object[] { userId, skillGid });
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        Map<String, Object> r = rows.get(0);
        CitySkillRow row = new CitySkillRow();
        row.userId = ((Number) r.get("user_id")).longValue();
        row.skillGid = ((Number) r.get("skill_gid")).intValue();
        row.skinGid = ((Number) r.get("skin_gid")).intValue();
        row.activationId = ((Number) r.get("activation_id")).longValue();
        row.startTime = ((Number) r.get("start_time")).longValue();
        row.effectEndTime = ((Number) r.get("effect_end_time")).longValue();
        row.cdEndTime = ((Number) r.get("cd_end_time")).longValue();
        row.claimCount = ((Number) r.get("claim_count")).intValue();
        row.claimers = parseLongListJson((String) r.get("claimers_json"));
        return row;
    }

    private void saveCitySkillRow(CitySkillRow row) {
        long now = nowSec();
        String claimersJson = JSON.toJSONString(row.claimers);
        jdbc().update(
                "INSERT INTO user_forever_city_skill " +
                "(user_id, skill_gid, skin_gid, activation_id, start_time, effect_end_time, cd_end_time, claim_count, claimers_json, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE skin_gid = VALUES(skin_gid), activation_id = VALUES(activation_id), " +
                "start_time = VALUES(start_time), effect_end_time = VALUES(effect_end_time), " +
                "cd_end_time = VALUES(cd_end_time), claim_count = VALUES(claim_count), " +
                "claimers_json = VALUES(claimers_json), updated_at = VALUES(updated_at)",
                new Object[] {
                        row.userId, row.skillGid, row.skinGid, row.activationId,
                        row.startTime, row.effectEndTime, row.cdEndTime, row.claimCount, claimersJson, now
                });
    }

    private ViewCityGuard toViewCityGuard(GuardRow row) {
        ViewCityGuard v = new ViewCityGuard();
        v.gid = row.guardianGid;
        v.level = row.level;
        v.stage = row.stage;
        v.colorType = row.colorType;
        v.rare = row.rare;
        v.hasWear = row.wearing;
        v.unlockColorTypeList = new ArrayList<Integer>(row.unlockedColors);
        return v;
    }

    private boolean hasOwnedForeverSkin(long userId, int skinGid) {
        if (CityBuffService.instance == null) {
            return false;
        }
        try {
            List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
            if (buffs != null) {
                for (CityBuff b : buffs) {
                    if (b != null && b.getGid() == skinGid && b.isTakeEffect()) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore outside runtime
        }
        return false;
    }

    private ViewForeverCitySkinSkill buildSkillView(long userId, ForeverCitySkillConf conf, CitySkillRow row, long now) {
        ViewForeverCitySkinSkill v = new ViewForeverCitySkinSkill();
        v.gid = conf.gid;
        boolean ownsSkin = hasOwnedForeverSkin(userId, conf.skinId) || (row != null);
        if (!ownsSkin) {
            v.id = 0L;
            v.status = SKILL_STATUS_UNLEARNED;
            v.startTime = 0L;
            v.finishTime = 0L;
            return v;
        }
        if (row != null && row.effectEndTime > now) {
            v.id = row.activationId;
            v.status = SKILL_STATUS_ACTIVE;
            v.startTime = row.startTime;
            v.finishTime = row.effectEndTime;
            return v;
        }
        if (row != null && row.cdEndTime > now) {
            v.id = row.activationId;
            v.status = SKILL_STATUS_COOLDOWN;
            v.startTime = row.startTime;
            v.finishTime = row.cdEndTime;
            return v;
        }
        v.id = (row != null) ? row.activationId : 0L;
        v.status = SKILL_STATUS_READY;
        v.startTime = 0L;
        v.finishTime = 0L;
        return v;
    }

    // ==================== Login View Queries (for ViewService.java) ====================

    public List<ViewCityGuard> getUserCityGuards(long userId) {
        ensureConfsLoaded();
        List<ViewCityGuard> out = new ArrayList<ViewCityGuard>();
        try {
            for (GuardRow row : loadAllGuardRows(userId)) {
                out.add(toViewCityGuard(row));
            }
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] getUserCityGuards error uid=" + userId, e);
        }
        return out;
    }

    public Boolean getUserCityGuardGuide(long userId) {
        try {
            return Boolean.valueOf(loadOrCreateMeta(userId).guideDone);
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] getUserCityGuardGuide error uid=" + userId, e);
            return Boolean.FALSE;
        }
    }

    public Boolean getUserCitySkinSwitch(long userId) {
        try {
            return Boolean.valueOf(loadOrCreateMeta(userId).skinSwitch);
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] getUserCitySkinSwitch error uid=" + userId, e);
            return Boolean.TRUE;
        }
    }

    public List<ViewForeverCitySkinSkill> getUserForeverCitySkinSkills(long userId) {
        ensureConfsLoaded();
        List<ViewForeverCitySkinSkill> out = new ArrayList<ViewForeverCitySkinSkill>();
        long now = nowSec();
        try {
            for (ForeverCitySkillConf conf : citySkillConfs) {
                CitySkillRow row = loadCitySkillRow(userId, conf.gid);
                out.add(buildSkillView(userId, conf, row, now));
            }
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] getUserForeverCitySkinSkills error uid=" + userId, e);
        }
        return out;
    }

    public List<ViewZombiePetPotentialPart> getUserZombiePetPotentialParts(long userId) {
        ensureConfsLoaded();
        List<ViewZombiePetPotentialPart> out = new ArrayList<ViewZombiePetPotentialPart>();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT pet_gid, entry_gid, level FROM user_zombie_pet_potential " +
                    "WHERE user_id = ? AND entry_type = ? ORDER BY pet_gid ASC, entry_gid ASC",
                    new Object[] { userId, POTENTIAL_TYPE_PART });
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    ViewZombiePetPotentialPart v = new ViewZombiePetPotentialPart();
                    v.petGid = ((Number) r.get("pet_gid")).intValue();
                    v.gid = ((Number) r.get("entry_gid")).intValue();
                    v.level = ((Number) r.get("level")).intValue();
                    out.add(v);
                }
            }
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] getUserZombiePetPotentialParts error uid=" + userId, e);
        }
        return out;
    }

    public List<ViewZombiePetBattleSkill> getUserZombiePetBattleSkills(long userId) {
        ensureConfsLoaded();
        List<ViewZombiePetBattleSkill> out = new ArrayList<ViewZombiePetBattleSkill>();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT pet_gid, entry_gid, level FROM user_zombie_pet_potential " +
                    "WHERE user_id = ? AND entry_type = ? ORDER BY pet_gid ASC, entry_gid ASC",
                    new Object[] { userId, POTENTIAL_TYPE_SKILL });
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    ViewZombiePetBattleSkill v = new ViewZombiePetBattleSkill();
                    v.petGid = ((Number) r.get("pet_gid")).intValue();
                    v.gid = ((Number) r.get("entry_gid")).intValue();
                    v.level = ((Number) r.get("level")).intValue();
                    out.add(v);
                }
            }
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] getUserZombiePetBattleSkills error uid=" + userId, e);
        }
        return out;
    }

    public int getPetPotentialPower(long userId, int petGid) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT COALESCE(SUM(power), 0) AS total_power FROM user_zombie_pet_potential " +
                    "WHERE user_id = ? AND pet_gid = ?",
                    new Object[] { userId, petGid });
            if (rows == null || rows.isEmpty() || rows.get(0).get("total_power") == null) {
                return 0;
            }
            return ((Number) rows.get(0).get("total_power")).intValue();
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] getPetPotentialPower error uid=" + userId + " petGid=" + petGid, e);
            return 0;
        }
    }

    public Map<Integer, Integer> getUserZombiePetPotentialEffects(long userId) {
        ensureConfsLoaded();
        Map<Integer, Integer> effects = new LinkedHashMap<Integer, Integer>();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT entry_gid, level FROM user_zombie_pet_potential " +
                    "WHERE user_id = ? AND entry_type = ?",
                    new Object[] { userId, POTENTIAL_TYPE_PART });
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    int partGid = ((Number) r.get("entry_gid")).intValue();
                    int lv = ((Number) r.get("level")).intValue();
                    Map<Integer, ZombiePetPotentialConf> lvMap = petPotentialByPartAndLv.get(partGid);
                    ZombiePetPotentialConf conf = (lvMap != null) ? lvMap.get(lv) : null;
                    if (conf != null && conf.attributeEffects != null) {
                        for (int i = 0; i + 1 < conf.attributeEffects.size(); i += 2) {
                            int effGid = conf.attributeEffects.get(i);
                            int effVal = conf.attributeEffects.get(i + 1);
                            Integer old = effects.get(effGid);
                            effects.put(effGid, (old != null ? old.intValue() : 0) + effVal);
                        }
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("[ForeverGuardianService] getUserZombiePetPotentialEffects error uid=" + userId, e);
        }
        return effects;
    }

    public int getUserTlousMainMaxStage(long userId) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT main_max_stage FROM user_tlous WHERE user_id = ?",
                    new Object[] { userId });
            if (rows == null || rows.isEmpty() || rows.get(0).get("main_max_stage") == null) {
                return 0;
            }
            return ((Number) rows.get(0).get("main_max_stage")).intValue();
        } catch (Exception e) {
            return 0;
        }
    }

    private void pushUpdatedZombiePetView(long userId, int petGid) {
        try {
            if (ZombiePetService.instance != null && ViewService.instance != null) {
                ZombiePet pet = ZombiePetService.instance.getZombiePet(userId, petGid);
                if (pet != null) {
                    CommonResponse.addUpdateView(userId, ViewService.instance.createZombiePetView(pet));
                }
            }
        } catch (Exception ignored) {
            // Safe outside active RPC RequestContext
        }
    }

    // ==================== ForeverGuardian / CityGuard Operations (60030-60034) ====================

    private CityGuardLevelConf findLevelConf(int guardianGid, int level) {
        List<CityGuardLevelConf> list = levelConfsByGid.get(guardianGid);
        if (list == null) {
            return null;
        }
        for (CityGuardLevelConf c : list) {
            if (c.level != null && c.level.intValue() == level) {
                return c;
            }
        }
        return null;
    }

    private CityGuardColorConf findColorConf(int guardianGid, int colorType) {
        List<CityGuardColorConf> list = colorConfsByGid.get(guardianGid);
        if (list == null) {
            return null;
        }
        for (CityGuardColorConf c : list) {
            if (c.colorType != null && c.colorType.intValue() == colorType) {
                return c;
            }
        }
        return null;
    }

    public ViewCityGuard levelUpCityGuard(UserInfo user, int guardianGid) {
        ensureConfsLoaded();
        Assertion.isTrue(guardianGid > 0 && levelConfsByGid.containsKey(guardianGid),
                RPCErrorType.ErrorDataError, "invalid cityGuardGid=%d", guardianGid);

        synchronized (lockFor(user.getId())) {
            GuardRow row = loadGuardRow(user.getId(), guardianGid);
            int curLv = (row != null) ? row.level : 0;
            int nextLv = curLv + 1;
            CityGuardLevelConf nextConf = findLevelConf(guardianGid, nextLv);
            Assertion.notNull(nextConf, RPCErrorType.ErrorDataError,
                    "cityGuard %d already at max level %d", guardianGid, curLv);

            consumeItemOrFallback(user,
                    nextConf.costItemId != null ? nextConf.costItemId.intValue() : 0,
                    nextConf.costCount != null ? nextConf.costCount.intValue() : 0,
                    "LevelUpCityGuard");

            if (row == null) {
                row = new GuardRow();
                row.userId = user.getId();
                row.guardianGid = guardianGid;
                row.level = 1;
                row.stage = parseStageInt(nextConf.stageRes);
                row.colorType = 0;
                row.rare = 0;
                row.unlockedColors = new ArrayList<Integer>(Collections.singletonList(0));
                row.wearing = false;
                row.power = (nextConf.power != null) ? nextConf.power.intValue() : 0;
            } else {
                row.level = nextLv;
                row.stage = parseStageInt(nextConf.stageRes);
                row.power = (nextConf.power != null) ? nextConf.power.intValue() : row.power;
            }
            saveGuardRow(row);

            ViewCityGuard view = toViewCityGuard(row);
            pushViewUpdateField(user.getId(), "cityGuards", Collections.singletonList(view));
            safeRefreshUserEffects(user);
            LoggerService.info("[ForeverGuardian] LevelUpCityGuard uid={} gid={} lv={} stage={} power={}",
                    user.getId(), guardianGid, row.level, row.stage, row.power);
            return view;
        }
    }

    public ViewCityGuard shadeCityGuard(UserInfo user, int guardianGid, int colorType) {
        ensureConfsLoaded();
        CityGuardColorConf colorConf = findColorConf(guardianGid, colorType);
        Assertion.notNull(colorConf, RPCErrorType.ErrorDataError,
                "invalid cityGuard color gid=%d colorType=%d", guardianGid, colorType);

        synchronized (lockFor(user.getId())) {
            GuardRow row = loadGuardRow(user.getId(), guardianGid);
            Assertion.notNull(row, RPCErrorType.ErrorDataError,
                    "cityGuard %d not owned by uid=%d", guardianGid, user.getId());

            Set<Integer> unlockedSet = new LinkedHashSet<Integer>(row.unlockedColors);
            unlockedSet.add(0); // default color is always unlocked

            if (!unlockedSet.contains(colorType)) {
                int needUnlockNum = (colorConf.unlockNum != null) ? colorConf.unlockNum.intValue() : -1;
                if (needUnlockNum > 0) {
                    int nonDefaultUnlocked = 0;
                    for (Integer ct : unlockedSet) {
                        if (ct != null && ct.intValue() > 0) {
                            nonDefaultUnlocked++;
                        }
                    }
                    Assertion.isTrue(nonDefaultUnlocked >= needUnlockNum, RPCErrorType.ErrorDataError,
                            "cityGuard %d color %d requires %d unlocked colors, currently %d",
                            guardianGid, colorType, needUnlockNum, nonDefaultUnlocked);
                }
                int c1Id = (colorConf.costItemId != null) ? colorConf.costItemId.intValue() : 0;
                int c1Cnt = (colorConf.costCount != null) ? colorConf.costCount.intValue() : 0;
                int c2Id = (colorConf.costItemId2 != null) ? colorConf.costItemId2.intValue() : 0;
                int c2Cnt = (colorConf.costCount2 != null) ? colorConf.costCount2.intValue() : 0;

                // Validate both items before deducting either to avoid partial deduction
                if (c1Id > 0 && c1Cnt > 0 && ConfigManager.getInstance().getItemConfMap().containsKey(c1Id)) {
                    Assertion.isTrue(getTotalOwnedItemCount(user.getId(), c1Id) >= c1Cnt,
                            RPCErrorType.ErrorNoMoreSource, "ShadeCityGuard item1 %d not enough", c1Id);
                }
                if (c2Id > 0 && c2Cnt > 0 && ConfigManager.getInstance().getItemConfMap().containsKey(c2Id)) {
                    Assertion.isTrue(getTotalOwnedItemCount(user.getId(), c2Id) >= c2Cnt,
                            RPCErrorType.ErrorNoMoreSource, "ShadeCityGuard item2 %d not enough", c2Id);
                }
                if (c1Id > 0 && c1Cnt > 0) {
                    consumeItemOrFallback(user, c1Id, c1Cnt, "ShadeCityGuard-item1");
                }
                if (c2Id > 0 && c2Cnt > 0) {
                    consumeItemOrFallback(user, c2Id, c2Cnt, "ShadeCityGuard-item2");
                }
                unlockedSet.add(colorType);
            }

            row.unlockedColors = new ArrayList<Integer>(unlockedSet);
            row.colorType = colorType;
            row.rare = (colorConf.rare != null) ? colorConf.rare.intValue() : 0;
            saveGuardRow(row);

            ViewCityGuard view = toViewCityGuard(row);
            pushViewUpdateField(user.getId(), "cityGuards", Collections.singletonList(view));
            safeRefreshUserEffects(user);
            LoggerService.info("[ForeverGuardian] ShadeCityGuard uid={} gid={} colorType={} rare={} unlocked={}",
                    user.getId(), guardianGid, colorType, row.rare, row.unlockedColors);
            return view;
        }
    }

    public ViewCityGuard wearCityGuard(UserInfo user, int guardianGid, boolean wear) {
        ensureConfsLoaded();
        synchronized (lockFor(user.getId())) {
            List<GuardRow> all = loadAllGuardRows(user.getId());
            GuardRow target = null;
            for (GuardRow r : all) {
                if (r.guardianGid == guardianGid) {
                    target = r;
                    break;
                }
            }
            Assertion.notNull(target, RPCErrorType.ErrorDataError,
                    "cityGuard %d not owned by uid=%d", guardianGid, user.getId());

            List<ViewCityGuard> changedViews = new ArrayList<ViewCityGuard>();
            if (wear) {
                for (GuardRow r : all) {
                    if (r.guardianGid != guardianGid && r.wearing) {
                        r.wearing = false;
                        saveGuardRow(r);
                        changedViews.add(toViewCityGuard(r));
                    }
                }
                target.wearing = true;
            } else {
                target.wearing = false;
            }
            saveGuardRow(target);
            ViewCityGuard targetView = toViewCityGuard(target);
            changedViews.add(targetView);

            pushViewUpdateField(user.getId(), "cityGuards", changedViews);
            safeRefreshUserEffects(user);
            LoggerService.info("[ForeverGuardian] WearCityGuard uid={} gid={} wear={}",
                    user.getId(), guardianGid, wear);
            return targetView;
        }
    }

    public boolean recordCityGuardGuide(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            MetaRow meta = loadOrCreateMeta(user.getId());
            meta.guideDone = true;
            saveMeta(meta);
            pushViewUpdateField(user.getId(), "cityGuardGuide", Boolean.TRUE);
            LoggerService.info("[ForeverGuardian] RecordCityGuardGuide uid={}", user.getId());
            return true;
        }
    }

    public ShareGuardResult shareCityGuard(UserInfo user, boolean world, int guardianGid, int colorType) {
        ensureConfsLoaded();
        if (!world) {
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user has no alliance");
        }
        synchronized (lockFor(user.getId())) {
            GuardRow row = loadGuardRow(user.getId(), guardianGid);
            Assertion.notNull(row, RPCErrorType.ErrorDataError,
                    "cityGuard %d not owned by uid=%d", guardianGid, user.getId());
            ShareGuardResult res = new ShareGuardResult();
            res.gid = row.guardianGid;
            res.colorType = (colorType >= 0) ? colorType : row.colorType;
            res.level = row.level;
            res.power = row.power;
            LoggerService.info("[ForeverGuardian] ShareCityGuard uid={} world={} gid={} c_t={} lv={}",
                    user.getId(), world, res.gid, res.colorType, res.level);
            return res;
        }
    }

    // ==================== ForeverCastle / ForeverSkins Operations (60040-60042) ====================

    public CityBuffLevelUpResult cityBuffLevelUp(UserInfo user, int gid) {
        ensureConfsLoaded();
        Assertion.isTrue(gid > 0, RPCErrorType.ErrorDataError, "invalid skin/buff gid=%d", gid);

        synchronized (lockFor(user.getId())) {
            CityBuff existing = null;
            if (CityBuffService.instance != null) {
                List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
                if (buffs != null) {
                    for (CityBuff b : buffs) {
                        if (b != null && b.getGid() == gid) {
                            existing = b;
                            break;
                        }
                    }
                }
            }

            int newLevel;
            if (existing == null) {
                newLevel = 1;
                if (CityBuffService.instance != null) {
                    CityBuff created = CityBuffService.instance.createBuff(user.getId(), gid, newLevel, -1L);
                    created.setPermanentSkin(true);
                    CityBuffService.instance.update(created);
                }
            } else {
                Assertion.isTrue(existing.getLevel() < MAX_CITY_BUFF_LEVEL, RPCErrorType.ErrorDataError,
                        "cityBuff %d already at max level %d", gid, existing.getLevel());
                newLevel = existing.getLevel() + 1;
                existing.setLevel(newLevel);
                existing.setPermanentSkin(true);
                existing.setExpireTime(-1L);
                CityBuffService.instance.update(existing);
            }

            // If unlocking/upgrading a skin bound to a ForeverCitySkill (e.g. 69074950 -> 50397529), push fcs_s
            ForeverCitySkillConf boundSkill = citySkillBySkinGid.get(gid);
            if (boundSkill != null) {
                List<ViewForeverCitySkinSkill> skillViews = getUserForeverCitySkinSkills(user.getId());
                pushViewUpdateField(user.getId(), "foreverCitySkinSkills", skillViews);
            }

            safeRefreshUserEffects(user);

            CityBuffLevelUpResult res = new CityBuffLevelUpResult();
            res.gid = gid;
            res.level = newLevel;
            res.rewards = Collections.<Reward> emptyList();
            LoggerService.info("[ForeverGuardian] CityBuffLevelUp uid={} gid={} newLv={}",
                    user.getId(), gid, newLevel);
            return res;
        }
    }

    public int shareCitySkin(UserInfo user, boolean world, int gid) {
        if (!world) {
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user has no alliance");
        }
        int level = 1;
        if (CityBuffService.instance != null) {
            List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
            if (buffs != null) {
                for (CityBuff b : buffs) {
                    if (b != null && b.getGid() == gid) {
                        level = Math.max(1, b.getLevel());
                        break;
                    }
                }
            }
        }
        LoggerService.info("[ForeverGuardian] ShareCitySkin uid={} world={} gid={} lv={}",
                user.getId(), world, gid, level);
        return level;
    }

    public boolean citySkinSwitch(UserInfo user, boolean permanent) {
        synchronized (lockFor(user.getId())) {
            MetaRow meta = loadOrCreateMeta(user.getId());
            meta.skinSwitch = permanent;
            saveMeta(meta);
            pushViewUpdateField(user.getId(), "citySkinSwitch", Boolean.valueOf(permanent));
            LoggerService.info("[ForeverGuardian] CitySkinSwitch uid={} permanent={}", user.getId(), permanent);
            return permanent;
        }
    }

    // ==================== ForeverCitySkill Operations (971235-971237) ====================

    public CitySkillUseResult useForeverCitySkill(UserInfo user, int skillGid) {
        ensureConfsLoaded();
        int resolvedGid = (skillGid > 0) ? skillGid : SKILL_WINTER_QUEEN_GIFT;
        ForeverCitySkillConf conf = citySkillByGid.get(resolvedGid);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "unknown foreverCitySkill gid=%d", resolvedGid);

        synchronized (lockFor(user.getId())) {
            long now = nowSec();
            CitySkillRow row = loadCitySkillRow(user.getId(), conf.gid);
            boolean ownsSkin = hasOwnedForeverSkin(user.getId(), conf.skinId) || (row != null);
            Assertion.isTrue(ownsSkin, RPCErrorType.ErrorDataError,
                    "err_5510: foreverCitySkill %d requires skin %d", conf.gid, conf.skinId);

            if (row != null) {
                Assertion.isTrue(row.effectEndTime <= now, RPCErrorType.ErrorDataError,
                        "foreverCitySkill %d is already active until %d", conf.gid, row.effectEndTime);
                Assertion.isTrue(row.cdEndTime <= now, RPCErrorType.ErrorDataError,
                        "foreverCitySkill %d is in cooldown until %d", conf.gid, row.cdEndTime);
            } else {
                row = new CitySkillRow();
                row.userId = user.getId();
                row.skillGid = conf.gid;
                row.skinGid = conf.skinId;
            }

            long durationSec = (long) Math.max(1, conf.duration) * 3600L;
            long cdSec = (long) Math.max(conf.duration, conf.cd) * 3600L;
            row.activationId = System.currentTimeMillis();
            row.startTime = now;
            row.effectEndTime = now + durationSec;
            row.cdEndTime = now + cdSec;
            row.claimCount = 0;
            row.claimers = new ArrayList<Long>();
            saveCitySkillRow(row);

            List<ViewForeverCitySkinSkill> views = getUserForeverCitySkinSkills(user.getId());
            pushViewUpdateField(user.getId(), "foreverCitySkinSkills", views);

            CitySkillUseResult res = new CitySkillUseResult();
            res.succ = true;
            res.activationId = row.activationId;
            res.skillGid = conf.gid;
            res.status = SKILL_STATUS_ACTIVE;
            res.startTime = row.startTime;
            res.finishTime = row.effectEndTime;
            res.effectEndTime = row.effectEndTime;
            LoggerService.info("[ForeverGuardian] ForeverCitySkillUse uid={} gid={} actId={} et={} cdEnd={}",
                    user.getId(), conf.gid, row.activationId, row.effectEndTime, row.cdEndTime);
            return res;
        }
    }

    public CitySkillQueryResult queryForeverCitySkillInfo(UserInfo caller, long targetUserId) {
        ensureConfsLoaded();
        long tuid = (targetUserId > 0L) ? targetUserId : caller.getId();
        ForeverCitySkillConf conf = citySkillByGid.get(SKILL_WINTER_QUEEN_GIFT);
        long now = nowSec();
        String today = todayUtc();

        CitySkillRow row = loadCitySkillRow(tuid, conf.gid);
        ViewForeverCitySkinSkill view = buildSkillView(tuid, conf, row, now);
        MetaRow callerMeta = loadOrCreateMeta(caller.getId());
        int dailyUsed = today.equals(callerMeta.dailyClaimDate) ? callerMeta.dailyClaimCount : 0;

        CitySkillQueryResult res = new CitySkillQueryResult();
        res.targetUserId = tuid;
        res.skillGid = conf.gid;
        res.status = view.status;
        res.startTime = view.startTime;
        res.finishTime = view.finishTime;
        res.effectEndTime = (row != null && row.effectEndTime > now) ? row.effectEndTime : 0L;
        res.totalLimit = conf.activationTotalLimit;
        res.remaining = (view.status == SKILL_STATUS_ACTIVE && row != null)
                ? Math.max(0, conf.activationTotalLimit - row.claimCount) : 0;
        res.claimed = (view.status == SKILL_STATUS_ACTIVE && row != null && row.claimers.contains(caller.getId()));
        res.dailyClaimed = dailyUsed;
        res.personalDailyLimit = conf.personalDailyLimit;
        res.rewards = getForeverCitySkillRewards(conf.gid);
        return res;
    }

    public CitySkillClaimResult claimForeverCitySkill(UserInfo caller, long targetUserId) {
        ensureConfsLoaded();
        long tuid = (targetUserId > 0L) ? targetUserId : caller.getId();
        ForeverCitySkillConf conf = citySkillByGid.get(SKILL_WINTER_QUEEN_GIFT);

        if (tuid != caller.getId()) {
            UserInfo targetUser = (AccountService.instance != null) ? AccountService.instance.getUserInfo(tuid) : null;
            Assertion.notNull(targetUser, RPCErrorType.ErrorDataError,
                    "err_5510: target user %d not found", tuid);
            Assertion.isTrue(caller.hasAlliance() && targetUser.hasAlliance()
                    && caller.getAllianceId() == targetUser.getAllianceId(),
                    RPCErrorType.ErrorDataError,
                    "err_5514: non-alliance member cannot claim foreverCitySkill reward");
        }

        long firstUid = Math.min(caller.getId(), tuid);
        long secondUid = Math.max(caller.getId(), tuid);

        synchronized (lockFor(firstUid)) {
            synchronized (lockFor(secondUid)) {
                long now = nowSec();
                String today = todayUtc();
                CitySkillRow row = loadCitySkillRow(tuid, conf.gid);
                Assertion.isTrue(row != null && row.effectEndTime > now,
                        RPCErrorType.ErrorDataError,
                        "err_5510: foreverCitySkill is not active for tuid=%d", tuid);
                Assertion.isTrue(!row.claimers.contains(caller.getId()),
                        RPCErrorType.ErrorDataError,
                        "err_5511: already claimed this activation uid=%d tuid=%d", caller.getId(), tuid);
                Assertion.isTrue(row.claimCount < conf.activationTotalLimit,
                        RPCErrorType.ErrorDataError,
                        "err_5512: activation total claim limit reached (%d/%d)",
                        row.claimCount, conf.activationTotalLimit);

                MetaRow callerMeta = loadOrCreateMeta(caller.getId());
                int dailyUsed = today.equals(callerMeta.dailyClaimDate) ? callerMeta.dailyClaimCount : 0;
                Assertion.isTrue(dailyUsed < conf.personalDailyLimit,
                        RPCErrorType.ErrorDataError,
                        "err_5513: personal daily claim limit reached (%d/%d)",
                        dailyUsed, conf.personalDailyLimit);

                List<Reward> rewards = getForeverCitySkillRewards(conf.gid);
                RewardService.getInstance().giveRewards(caller, rewards);

                row.claimCount += 1;
                row.claimers.add(caller.getId());
                saveCitySkillRow(row);

                callerMeta.dailyClaimDate = today;
                callerMeta.dailyClaimCount = dailyUsed + 1;
                saveMeta(callerMeta);

                CitySkillClaimResult res = new CitySkillClaimResult();
                res.rewards = rewards;
                res.remaining = Math.max(0, conf.activationTotalLimit - row.claimCount);
                res.dailyClaimed = callerMeta.dailyClaimCount;
                LoggerService.info("[ForeverGuardian] ForeverCitySkillClaim uid={} tuid={} actId={} rem={} daily={}",
                        caller.getId(), tuid, row.activationId, res.remaining, res.dailyClaimed);
                return res;
            }
        }
    }

    // ==================== ZombiePet Potential Awakening Operations (870020) ====================

    private int loadPotentialEntryLevel(long userId, int petGid, int entryType, int entryGid) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT level FROM user_zombie_pet_potential " +
                "WHERE user_id = ? AND pet_gid = ? AND entry_type = ? AND entry_gid = ?",
                new Object[] { userId, petGid, entryType, entryGid });
        if (rows == null || rows.isEmpty()) {
            return 0;
        }
        return ((Number) rows.get(0).get("level")).intValue();
    }

    private int sumPetPotentialPartLevels(long userId, int petGid) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT COALESCE(SUM(level), 0) AS total_lv FROM user_zombie_pet_potential " +
                "WHERE user_id = ? AND pet_gid = ? AND entry_type = ?",
                new Object[] { userId, petGid, POTENTIAL_TYPE_PART });
        if (rows == null || rows.isEmpty() || rows.get(0).get("total_lv") == null) {
            return 0;
        }
        return ((Number) rows.get(0).get("total_lv")).intValue();
    }

    private void savePotentialEntry(long userId, int petGid, int entryType, int entryGid, int level, int power) {
        long now = nowSec();
        jdbc().update(
                "INSERT INTO user_zombie_pet_potential " +
                "(user_id, pet_gid, entry_type, entry_gid, level, power, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE level = VALUES(level), power = VALUES(power), updated_at = VALUES(updated_at)",
                new Object[] { userId, petGid, entryType, entryGid, level, power, now });
    }

    public PotentialLevelUpResult levelUpZombiePetPotential(UserInfo user, int gid, int type) {
        ensureConfsLoaded();
        Assertion.isTrue(type == POTENTIAL_TYPE_PART || type == POTENTIAL_TYPE_SKILL,
                RPCErrorType.ErrorDataError, "invalid zombiePet potential type=%d", type);

        synchronized (lockFor(user.getId())) {
            if (type == POTENTIAL_TYPE_PART) {
                Integer petGidObj = partGidToPetGid.get(gid);
                Assertion.notNull(petGidObj, RPCErrorType.ErrorDataError,
                        "unknown zombiePet potential part gid=%d", gid);
                int petGid = petGidObj.intValue();
                int curLv = loadPotentialEntryLevel(user.getId(), petGid, POTENTIAL_TYPE_PART, gid);
                int nextLv = curLv + 1;
                Map<Integer, ZombiePetPotentialConf> lvMap = petPotentialByPartAndLv.get(gid);
                ZombiePetPotentialConf nextConf = (lvMap != null) ? lvMap.get(nextLv) : null;
                Assertion.notNull(nextConf, RPCErrorType.ErrorDataError,
                        "zombiePet potential part %d already at max level %d", gid, curLv);

                int needIntimacy = (nextConf.unlockLevel != null) ? nextConf.unlockLevel.intValue() : 0;
                if (needIntimacy > 0 && ZombiePetService.instance != null) {
                    ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), petGid);
                    Assertion.isTrue(pet != null && pet.getIntimacyLevel() >= needIntimacy,
                            RPCErrorType.ErrorDataError,
                            "zombiePet %d intimacyLevel too low: need=%d", petGid, needIntimacy);
                }

                if (nextConf.costItems != null) {
                    for (Reward cost : nextConf.costItems) {
                        consumeItemOrFallback(user, cost.getId(), cost.getCount(), "ZombiePetPotentialPart");
                    }
                }

                int power = (nextConf.power != null) ? nextConf.power.intValue() : 0;
                savePotentialEntry(user.getId(), petGid, POTENTIAL_TYPE_PART, gid, nextLv, power);

                ViewZombiePetPotentialPart view = new ViewZombiePetPotentialPart();
                view.gid = gid;
                view.level = nextLv;
                view.petGid = petGid;
                pushViewUpdateField(user.getId(), "zombiePetPotentialParts", Collections.singletonList(view));
                pushUpdatedZombiePetView(user.getId(), petGid);
                safeRefreshUserEffects(user);

                PotentialLevelUpResult res = new PotentialLevelUpResult();
                res.gid = gid;
                res.type = POTENTIAL_TYPE_PART;
                res.level = nextLv;
                res.petGid = petGid;
                res.power = power;
                LoggerService.info("[ZombiePetPotential] PartLevelUp uid={} pet={} part={} lv={} power={}",
                        user.getId(), petGid, gid, nextLv, power);
                return res;
            } else {
                Integer petGidObj = skillGidToPetGid.get(gid);
                Assertion.notNull(petGidObj, RPCErrorType.ErrorDataError,
                        "unknown zombiePet battle skill gid=%d", gid);
                int petGid = petGidObj.intValue();
                int curLv = loadPotentialEntryLevel(user.getId(), petGid, POTENTIAL_TYPE_SKILL, gid);
                int nextLv = curLv + 1;
                Map<Integer, ZombiePetBattleSkillConf> lvMap = petSkillByGidAndLv.get(gid);
                ZombiePetBattleSkillConf nextConf = (lvMap != null) ? lvMap.get(nextLv) : null;
                Assertion.notNull(nextConf, RPCErrorType.ErrorDataError,
                        "zombiePet battle skill %d already at max level %d", gid, curLv);

                int totalPartLv = sumPetPotentialPartLevels(user.getId(), petGid);
                int needPartLv = (nextConf.needLv != null) ? nextConf.needLv.intValue() : 0;
                Assertion.isTrue(totalPartLv >= needPartLv, RPCErrorType.ErrorDataError,
                        "zombiePet %d total potential part level %d < required %d",
                        petGid, totalPartLv, needPartLv);

                if (nextConf.costItem != null) {
                    for (Reward cost : nextConf.costItem) {
                        consumeItemOrFallback(user, cost.getId(), cost.getCount(), "ZombiePetBattleSkill");
                    }
                }

                int power = (nextConf.power != null) ? nextConf.power.intValue() : 0;
                savePotentialEntry(user.getId(), petGid, POTENTIAL_TYPE_SKILL, gid, nextLv, power);

                ViewZombiePetBattleSkill view = new ViewZombiePetBattleSkill();
                view.gid = gid;
                view.level = nextLv;
                view.petGid = petGid;
                pushViewUpdateField(user.getId(), "zombiePetBattleSkills", Collections.singletonList(view));
                pushUpdatedZombiePetView(user.getId(), petGid);
                safeRefreshUserEffects(user);

                PotentialLevelUpResult res = new PotentialLevelUpResult();
                res.gid = gid;
                res.type = POTENTIAL_TYPE_SKILL;
                res.level = nextLv;
                res.petGid = petGid;
                res.power = power;
                LoggerService.info("[ZombiePetPotential] SkillLevelUp uid={} pet={} skill={} lv={} power={}",
                        user.getId(), petGid, gid, nextLv, power);
                return res;
            }
        }
    }

    // ==================== Debug / Servlet JSON Snapshot Helper ====================

    public Map<String, Object> buildSnapshot(UserInfo user) {
        ensureConfsLoaded();
        Map<String, Object> out = new LinkedHashMap<String, Object>();

        List<Map<String, Object>> guardsOut = new ArrayList<Map<String, Object>>();
        for (ViewCityGuard g : getUserCityGuards(user.getId())) {
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("gid", g.gid);
            m.put("lv", g.level);
            m.put("s_r", g.stage);
            m.put("c_t", g.colorType);
            m.put("r", g.rare);
            m.put("u_c_t", g.unlockColorTypeList);
            m.put("w", g.hasWear);
            guardsOut.add(m);
        }
        out.put("cityGuards", guardsOut);
        out.put("cityGuardGuide", getUserCityGuardGuide(user.getId()));
        out.put("citySkinSwitch", getUserCitySkinSwitch(user.getId()));

        List<Map<String, Object>> skillsOut = new ArrayList<Map<String, Object>>();
        for (ViewForeverCitySkinSkill s : getUserForeverCitySkinSkills(user.getId())) {
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("id", s.id);
            m.put("gid", s.gid);
            m.put("s", s.status);
            m.put("st", s.startTime);
            m.put("ft", s.finishTime);
            skillsOut.add(m);
        }
        out.put("foreverCitySkinSkills", skillsOut);

        List<Map<String, Object>> partsOut = new ArrayList<Map<String, Object>>();
        for (ViewZombiePetPotentialPart p : getUserZombiePetPotentialParts(user.getId())) {
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("gid", p.gid);
            m.put("lv", p.level);
            m.put("p_gid", p.petGid);
            partsOut.add(m);
        }
        out.put("zombiePetPotentialParts", partsOut);

        List<Map<String, Object>> bSkillsOut = new ArrayList<Map<String, Object>>();
        for (ViewZombiePetBattleSkill b : getUserZombiePetBattleSkills(user.getId())) {
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("gid", b.gid);
            m.put("lv", b.level);
            m.put("p_gid", b.petGid);
            bSkillsOut.add(m);
        }
        out.put("zombiePetBattleSkills", bSkillsOut);
        out.put("confSummary", "c_g_c_c=" + colorConfsByGid.size() + ",c_g_l_c=" + levelConfsByGid.size()
                + ",fcs_c=" + citySkillConfs.size() + ",pet_parts=" + petPotentialConfs.size()
                + ",pet_skills=" + petBattleSkillConfs.size());
        return out;
    }

    private static List<Map<String, Object>> packRewards(List<Reward> rewards) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        if (rewards != null) {
            for (Reward r : rewards) {
                if (r == null) continue;
                Map<String, Object> m = new LinkedHashMap<String, Object>();
                m.put("id", r.getId());
                m.put("count", r.getCount());
                list.add(m);
            }
        }
        return list;
    }

    public Map<String, Object> packCitySkillQuery(CitySkillQueryResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) return m;
        m.put("targetUserId", r.targetUserId);
        m.put("skillGid", r.skillGid);
        m.put("status", r.status);
        m.put("startTime", r.startTime);
        m.put("finishTime", r.finishTime);
        m.put("effectEndTime", r.effectEndTime);
        m.put("remaining", r.remaining);
        m.put("totalLimit", r.totalLimit);
        m.put("claimed", r.claimed);
        m.put("dailyClaimed", r.dailyClaimed);
        m.put("personalDailyLimit", r.personalDailyLimit);
        m.put("rewards", packRewards(r.rewards));
        return m;
    }

    public Map<String, Object> packCitySkillClaim(CitySkillClaimResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) return m;
        m.put("remaining", r.remaining);
        m.put("dailyClaimed", r.dailyClaimed);
        m.put("rewards", packRewards(r.rewards));
        return m;
    }
}
