package com.camelgames.doomsdayserver.gameplay13885;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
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
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.FighterSkin;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.FighterEquipConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.FighterEquipLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.FighterEquipSkillConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.FighterEquipSkillLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.FighterExtSkinConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.FighterExtSkinLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.ViewFighterEquip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWarplaneExt.ViewFighterEquipSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCreate;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUpdate;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Warplane Extended Service:
 *   - Warplane Skin (68616195 幻彩星梭, 16 star levels 0..15 with s_s appearance stages) -> RPC 62010 / 62011
 *   - Warplane Equipment (6 parts 101580802..101580807, 55 levels 0..54 each)           -> RPC 62012
 *   - Warplane Equipment Skills (18 skills: 6 active + 12 passive, 30 levels 0..29)     -> RPC 62013
 *
 * Config source: conf/fighter_ext_confs.json (verbatim extract of official 1.3.885 fighter_confs.json).
 * DB tables (V013):
 *   - user_fighter_skin
 *   - user_fighter_equip
 *   - user_fighter_equip_skill
 */
public class WarplaneExtService {

    public static final WarplaneExtService instance = new WarplaneExtService();

    private volatile boolean confLoaded = false;

    private final Map<Integer, FighterExtSkinConf> skinConfs = new LinkedHashMap<Integer, FighterExtSkinConf>();
    private final Map<Integer, FighterEquipConf> equipConfs = new LinkedHashMap<Integer, FighterEquipConf>();
    private final Map<Integer, FighterEquipSkillConf> equipSkillConfs = new LinkedHashMap<Integer, FighterEquipSkillConf>();
    private final Map<Integer, Map<Integer, Integer>> advanceEquipUnlocks = new LinkedHashMap<Integer, Map<Integer, Integer>>();
    private final Map<Integer, Integer> skillToEquipGid = new HashMap<Integer, Integer>();
    private final Map<Integer, Integer> skillUnlockEquipLv = new HashMap<Integer, Integer>();

    private final ConcurrentHashMap<Long, Object> userLocks = new ConcurrentHashMap<Long, Object>();

    public Object lockFor(long userId) {
        Object lock = userLocks.get(userId);
        if (lock == null) {
            Object created = new Object();
            Object prev = userLocks.putIfAbsent(userId, created);
            lock = (prev != null) ? prev : created;
        }
        return lock;
    }

    private JdbcTemplate jdbc() {
        JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        if (tpl == null) {
            throw new IllegalStateException("Spring bean 'jdbcTemplate' is not initialized");
        }
        return tpl;
    }

    // ==================== Result DTOs ====================

    public static class SkinOpResult {
        public boolean ok;
        public String message;
        public long fighterId;
        public int skinGid;
        public int starLevel;
        public int skinShow;
        public int power;
        public boolean wearing;
    }

    public static class EquipOpResult {
        public boolean ok;
        public String message;
        public long id;
        public long fighterId;
        public int equipGid;
        public int level;
        public int power;
        public int totalPower;
        public List<Integer> newlyUnlockedSkills = new ArrayList<Integer>();
    }

    public static class SkillOpResult {
        public boolean ok;
        public String message;
        public int skillGid;
        public int equipGid;
        public int level;
        public int power;
        public int totalPower;
    }

    private static class EquipRow {
        long id;
        long userId;
        long fighterId;
        int equipGid;
        int level;
        int locked;
    }

    // ==================== Config Loading ====================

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

    private static File resolveConfFile() {
        String propDir = System.getProperty("aoz.conf.dir");
        if (propDir != null && !propDir.trim().isEmpty()) {
            File f = new File(propDir.trim(), "fighter_ext_confs.json");
            if (f.exists()) return f;
        }
        String[] candidates = new String[] {
            "conf/fighter_ext_confs.json",
            "services/game-server/conf/fighter_ext_confs.json",
            "/opt/aoz-runtime/DoomsdayServer1.0/conf/fighter_ext_confs.json"
        };
        for (String p : candidates) {
            File f = new File(p);
            if (f.exists()) return f;
        }
        return new File("conf/fighter_ext_confs.json");
    }

    private static List<Integer> toIntList(JSONArray arr) {
        List<Integer> list = new ArrayList<Integer>();
        if (arr == null) return list;
        for (int i = 0; i < arr.size(); i++) {
            list.add(arr.getIntValue(i));
        }
        return list;
    }

    private static List<Double> toDoubleList(JSONArray arr) {
        List<Double> list = new ArrayList<Double>();
        if (arr == null) return list;
        for (int i = 0; i < arr.size(); i++) {
            list.add(arr.getDoubleValue(i));
        }
        return list;
    }

    private static List<Reward> toRewardList(JSONArray arr) {
        List<Reward> list = new ArrayList<Reward>();
        if (arr == null) return list;
        for (int i = 0; i < arr.size(); i++) {
            JSONObject o = arr.getJSONObject(i);
            if (o != null) {
                list.add(new Reward(o.getIntValue("t"), o.getIntValue("l"), o.getIntValue("c")));
            }
        }
        return list;
    }

    public synchronized void ensureConfsLoaded() {
        if (confLoaded) return;
        loadConfsFromFile(resolveConfFile());
    }

    public synchronized void reloadConfs() {
        confLoaded = false;
        loadConfsFromFile(resolveConfFile());
    }

    public synchronized void loadConfsFromFile(File confFile) {
        skinConfs.clear();
        equipConfs.clear();
        equipSkillConfs.clear();
        advanceEquipUnlocks.clear();
        skillToEquipGid.clear();
        skillUnlockEquipLv.clear();

        try {
            if (confFile == null || !confFile.exists()) {
                LoggerService.error("[WarplaneExt] fighter_ext_confs.json not found: {}",
                        confFile != null ? confFile.getAbsolutePath() : "null");
                confLoaded = true;
                return;
            }
            JSONObject root = JSON.parseObject(readFileUtf8(confFile));
            if (root == null) {
                LoggerService.error("[WarplaneExt] Empty fighter_ext_confs.json");
                confLoaded = true;
                return;
            }

            // 1. skin
            JSONObject skinObj = root.getJSONObject("skin");
            if (skinObj != null) {
                List<Integer> gids = new ArrayList<Integer>();
                for (String k : skinObj.keySet()) {
                    gids.add(Integer.parseInt(k));
                }
                Collections.sort(gids);
                for (Integer gid : gids) {
                    JSONObject so = skinObj.getJSONObject(String.valueOf(gid));
                    if (so == null) continue;
                    FighterExtSkinConf sc = new FighterExtSkinConf();
                    sc.gid = so.containsKey("gid") ? so.getIntValue("gid") : gid.intValue();
                    sc.type = so.getIntValue("ty");
                    JSONArray lvs = so.getJSONArray("lv_conf");
                    if (lvs != null) {
                        for (int i = 0; i < lvs.size(); i++) {
                            JSONObject lo = lvs.getJSONObject(i);
                            if (lo == null) continue;
                            FighterExtSkinLevelConf lc = new FighterExtSkinLevelConf();
                            lc.starLevel = lo.getIntValue("s_l");
                            lc.itemGid = lo.getIntValue("i_g");
                            lc.itemNum = lo.getIntValue("i_n");
                            lc.attributeEffect = toIntList(lo.getJSONArray("at_e"));
                            lc.starEffect = toIntList(lo.getJSONArray("s_e"));
                            lc.text = lo.getString("te") != null ? lo.getString("te") : "";
                            lc.power = lo.getIntValue("po");
                            lc.skinShow = lo.getIntValue("s_s");
                            sc.skinLevelConfs.add(lc);
                        }
                    }
                    skinConfs.put(sc.gid, sc);
                }
            }

            // 2. eqp
            JSONObject eqpObj = root.getJSONObject("eqp");
            if (eqpObj != null) {
                List<Integer> gids = new ArrayList<Integer>();
                for (String k : eqpObj.keySet()) {
                    gids.add(Integer.parseInt(k));
                }
                Collections.sort(gids);
                for (Integer gid : gids) {
                    JSONObject eo = eqpObj.getJSONObject(String.valueOf(gid));
                    if (eo == null) continue;
                    FighterEquipConf ec = new FighterEquipConf();
                    ec.equipGid = eo.containsKey("e_gid") ? eo.getIntValue("e_gid") : gid.intValue();
                    JSONArray lvs = eo.getJSONArray("lv_confs");
                    if (lvs != null) {
                        for (int i = 0; i < lvs.size(); i++) {
                            JSONObject lo = lvs.getJSONObject(i);
                            if (lo == null) continue;
                            FighterEquipLevelConf lc = new FighterEquipLevelConf();
                            lc.level = lo.getIntValue("lv");
                            lc.costs = toRewardList(lo.getJSONArray("cost_i"));
                            lc.power = lo.getIntValue("power");
                            lc.unlockSkills = toIntList(lo.getJSONArray("uls"));
                            lc.skillMaxLevel = lo.getIntValue("smlv");
                            JSONObject efObj = lo.getJSONObject("ef");
                            if (efObj != null) {
                                for (String ek : efObj.keySet()) {
                                    lc.effects.put(Integer.parseInt(ek), efObj.getIntValue(ek));
                                }
                            }
                            ec.levelConfs.add(lc);
                            for (Integer skGid : lc.unlockSkills) {
                                if (!skillToEquipGid.containsKey(skGid)) {
                                    skillToEquipGid.put(skGid, ec.equipGid);
                                }
                                if (!skillUnlockEquipLv.containsKey(skGid) || lc.level < skillUnlockEquipLv.get(skGid)) {
                                    skillUnlockEquipLv.put(skGid, lc.level);
                                }
                            }
                        }
                    }
                    equipConfs.put(ec.equipGid, ec);
                }
            }

            // 3. eqp_sk
            JSONObject skObj = root.getJSONObject("eqp_sk");
            if (skObj != null) {
                List<Integer> gids = new ArrayList<Integer>();
                for (String k : skObj.keySet()) {
                    gids.add(Integer.parseInt(k));
                }
                Collections.sort(gids);
                for (Integer gid : gids) {
                    JSONObject so = skObj.getJSONObject(String.valueOf(gid));
                    if (so == null) continue;
                    FighterEquipSkillConf sc = new FighterEquipSkillConf();
                    sc.gid = so.containsKey("gid") ? so.getIntValue("gid") : gid.intValue();
                    sc.type = so.getIntValue("t");
                    JSONArray lvs = so.getJSONArray("lv_confs");
                    if (lvs != null) {
                        for (int i = 0; i < lvs.size(); i++) {
                            JSONObject lo = lvs.getJSONObject(i);
                            if (lo == null) continue;
                            FighterEquipSkillLevelConf lc = new FighterEquipSkillLevelConf();
                            lc.level = lo.getIntValue("lv");
                            lc.costs = toRewardList(lo.getJSONArray("cost_i"));
                            lc.attributeEffect = toIntList(lo.getJSONArray("att_eff"));
                            lc.attributeEffectShow = toIntList(lo.getJSONArray("att_eff_s"));
                            lc.castData = toDoubleList(lo.getJSONArray("cast_data"));
                            lc.power = lo.getIntValue("power");
                            lc.preview = lo.getString("pr") != null ? lo.getString("pr") : "";
                            lc.text = lo.getString("txt") != null ? lo.getString("txt") : "";
                            sc.levelConfs.add(lc);
                        }
                    }
                    equipSkillConfs.put(sc.gid, sc);
                }
            }

            // 4. adv_eul (advanceLevel -> (stage -> equipGid))
            JSONObject eulRoot = root.getJSONObject("adv_eul");
            if (eulRoot != null) {
                for (String alStr : eulRoot.keySet()) {
                    int al = Integer.parseInt(alStr);
                    JSONObject stageObj = eulRoot.getJSONObject(alStr);
                    if (stageObj == null) continue;
                    Map<Integer, Integer> stageMap = new LinkedHashMap<Integer, Integer>();
                    for (String stStr : stageObj.keySet()) {
                        stageMap.put(Integer.parseInt(stStr), stageObj.getIntValue(stStr));
                    }
                    advanceEquipUnlocks.put(al, stageMap);
                }
            }

            LoggerService.info("[WarplaneExt] Loaded fighter_ext_confs.json: skin={} eqp={} eqp_sk={} adv_eul={}",
                    skinConfs.size(), equipConfs.size(), equipSkillConfs.size(), advanceEquipUnlocks.size());
        } catch (Exception e) {
            LoggerService.error("[WarplaneExt] Failed loading fighter_ext_confs.json", e);
        }
        confLoaded = true;
    }

    // ==================== Config Accessors (for FighterConfs / FighterAdvanceConf) ====================

    public Map<Integer, FighterExtSkinConf> getSkinConfs() {
        ensureConfsLoaded();
        return skinConfs;
    }

    public Map<Integer, FighterEquipConf> getEquipConfs() {
        ensureConfsLoaded();
        return equipConfs;
    }

    public Map<Integer, FighterEquipSkillConf> getEquipSkillConfs() {
        ensureConfsLoaded();
        return equipSkillConfs;
    }

    public Map<Integer, Integer> getAdvanceEquipmentUnlock(int advanceLevel) {
        ensureConfsLoaded();
        Map<Integer, Integer> m = advanceEquipUnlocks.get(advanceLevel);
        return (m != null) ? m : Collections.<Integer, Integer> emptyMap();
    }

    public FighterExtSkinConf getSkinConf(int skinGid) {
        ensureConfsLoaded();
        return skinConfs.get(skinGid);
    }

    public FighterEquipConf getEquipConf(int equipGid) {
        ensureConfsLoaded();
        return equipConfs.get(equipGid);
    }

    public FighterEquipSkillConf getEquipSkillConf(int skillGid) {
        ensureConfsLoaded();
        return equipSkillConfs.get(skillGid);
    }

    // ==================== DB Helpers & Auto-Unlock Sync ====================

    private static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    /**
     * Ensures every fighter that has reached the official advanceLevel/advanceNum threshold
     * has its unlocked equipment rows in user_fighter_equip, and any equipment that has reached
     * a skill-unlock level (e.g. lv 9 / 14 / 19) has its skills unlocked in user_fighter_equip_skill.
     */
    public void syncUnlockedEquipsAndSkills(long userId) {
        ensureConfsLoaded();
        if (FighterService.instance == null) return;
        List<Fighter> fighters = FighterService.instance.getFighters(userId);
        if (fighters == null || fighters.isEmpty()) return;

        long now = nowSec();
        JdbcTemplate tpl = jdbc();

        for (Fighter fighter : fighters) {
            if (fighter == null || !fighter.isActive()) continue;
            int adv = fighter.getAdvance();
            int advNum = fighter.getAdvanceNum();
            for (Map.Entry<Integer, Map<Integer, Integer>> entry : advanceEquipUnlocks.entrySet()) {
                int reqAdv = entry.getKey().intValue();
                for (Map.Entry<Integer, Integer> stEntry : entry.getValue().entrySet()) {
                    int reqStage = stEntry.getKey().intValue();
                    int eqGid = stEntry.getValue().intValue();
                    if (adv > reqAdv || (adv == reqAdv && advNum >= reqStage)) {
                        tpl.update(
                            "INSERT IGNORE INTO user_fighter_equip (user_id, fighter_id, equip_gid, level, locked, updated_at) " +
                            "VALUES (?, ?, ?, 0, 0, ?)",
                            new Object[] { userId, fighter.getId(), eqGid, now }
                        );
                    }
                }
            }
        }

        // Unlock equip skills whenever any equip row has reached the unlock level
        List<EquipRow> equipRows = loadUserEquips(userId);
        for (EquipRow er : equipRows) {
            if (er.locked != 0) continue;
            FighterEquipConf ec = equipConfs.get(er.equipGid);
            if (ec == null) continue;
            FighterEquipLevelConf lc = ec.getLevelConf(er.level);
            if (lc != null && lc.unlockSkills != null) {
                for (Integer skGid : lc.unlockSkills) {
                    tpl.update(
                        "INSERT IGNORE INTO user_fighter_equip_skill (user_id, skill_gid, level, locked, updated_at) " +
                        "VALUES (?, ?, 0, 0, ?)",
                        new Object[] { userId, skGid, now }
                    );
                }
            }
        }
    }

    private List<EquipRow> loadUserEquips(long userId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
            "SELECT id, user_id, fighter_id, equip_gid, level, locked FROM user_fighter_equip " +
            "WHERE user_id = ? ORDER BY fighter_id ASC, equip_gid ASC",
            new Object[] { userId }
        );
        List<EquipRow> out = new ArrayList<EquipRow>();
        if (rows != null) {
            for (Map<String, Object> r : rows) {
                EquipRow er = new EquipRow();
                er.id = ((Number) r.get("id")).longValue();
                er.userId = ((Number) r.get("user_id")).longValue();
                er.fighterId = ((Number) r.get("fighter_id")).longValue();
                er.equipGid = ((Number) r.get("equip_gid")).intValue();
                er.level = ((Number) r.get("level")).intValue();
                er.locked = ((Number) r.get("locked")).intValue();
                out.add(er);
            }
        }
        return out;
    }

    private EquipRow loadEquipById(long userId, long equipId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
            "SELECT id, user_id, fighter_id, equip_gid, level, locked FROM user_fighter_equip " +
            "WHERE id = ? AND user_id = ? AND locked = 0",
            new Object[] { equipId, userId }
        );
        if (rows == null || rows.isEmpty()) return null;
        Map<String, Object> r = rows.get(0);
        EquipRow er = new EquipRow();
        er.id = ((Number) r.get("id")).longValue();
        er.userId = ((Number) r.get("user_id")).longValue();
        er.fighterId = ((Number) r.get("fighter_id")).longValue();
        er.equipGid = ((Number) r.get("equip_gid")).intValue();
        er.level = ((Number) r.get("level")).intValue();
        er.locked = ((Number) r.get("locked")).intValue();
        return er;
    }

    private EquipRow loadEquipByFighterAndGid(long userId, long fighterId, int equipGid) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
            "SELECT id, user_id, fighter_id, equip_gid, level, locked FROM user_fighter_equip " +
            "WHERE user_id = ? AND fighter_id = ? AND equip_gid = ? AND locked = 0",
            new Object[] { userId, fighterId, equipGid }
        );
        if (rows == null || rows.isEmpty()) return null;
        Map<String, Object> r = rows.get(0);
        EquipRow er = new EquipRow();
        er.id = ((Number) r.get("id")).longValue();
        er.userId = ((Number) r.get("user_id")).longValue();
        er.fighterId = ((Number) r.get("fighter_id")).longValue();
        er.equipGid = ((Number) r.get("equip_gid")).intValue();
        er.level = ((Number) r.get("level")).intValue();
        er.locked = ((Number) r.get("locked")).intValue();
        return er;
    }

    private Map<Integer, Integer> loadUserEquipSkills(long userId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
            "SELECT skill_gid, level FROM user_fighter_equip_skill WHERE user_id = ? AND locked = 0 ORDER BY skill_gid ASC",
            new Object[] { userId }
        );
        Map<Integer, Integer> out = new LinkedHashMap<Integer, Integer>();
        if (rows != null) {
            for (Map<String, Object> r : rows) {
                out.put(((Number) r.get("skill_gid")).intValue(), ((Number) r.get("level")).intValue());
            }
        }
        return out;
    }

    // ==================== View Builders (for ViewService / CommonResponse) ====================

    public List<ViewFighterSkin> getAllFighterSkinViews(long userId) {
        ensureConfsLoaded();
        Map<String, ViewFighterSkin> merged = new LinkedHashMap<String, ViewFighterSkin>();
        try {
            if (FighterService.instance != null) {
                List<FighterSkin> legacySkins = FighterService.instance.getFighterSkins(userId);
                if (legacySkins != null) {
                    for (FighterSkin fs : legacySkins) {
                        ViewFighterSkin v = new ViewFighterSkin();
                        v.fighterId = fs.getFighterId();
                        v.skinGid = fs.getSkinGid();
                        v.skinLevel = fs.getLevel();
                        merged.put(v.fighterId + "_" + v.skinGid, v);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("[WarplaneExt] Failed loading legacy fighter skins uid=" + userId, e);
        }

        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT fighter_id, skin_gid, level FROM user_fighter_skin WHERE user_id = ? ORDER BY fighter_id ASC, skin_gid ASC",
                new Object[] { userId }
            );
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    ViewFighterSkin v = new ViewFighterSkin();
                    v.fighterId = ((Number) r.get("fighter_id")).longValue();
                    v.skinGid = ((Number) r.get("skin_gid")).intValue();
                    v.skinLevel = ((Number) r.get("level")).intValue();
                    merged.put(v.fighterId + "_" + v.skinGid, v);
                }
            }
        } catch (Exception e) {
            LoggerService.error("[WarplaneExt] Failed loading user_fighter_skin uid=" + userId, e);
        }
        return new ArrayList<ViewFighterSkin>(merged.values());
    }

    public int getWearingSkinLevel(long userId, long fighterId, int wearSkinGid) {
        if (wearSkinGid <= 0) return -1;
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT level FROM user_fighter_skin WHERE user_id = ? AND fighter_id = ? AND skin_gid = ?",
                new Object[] { userId, fighterId, wearSkinGid }
            );
            if (rows != null && !rows.isEmpty()) {
                return ((Number) rows.get(0).get("level")).intValue();
            }
        } catch (Exception ignored) {
        }
        try {
            if (FighterService.instance != null) {
                FighterSkin fs = FighterService.instance.getFighterSkin(userId, fighterId, wearSkinGid);
                if (fs != null) return fs.getLevel();
            }
        } catch (Exception ignored) {
        }
        return -1;
    }

    public List<ViewFighterEquip> getAllFighterEquipViews(long userId) {
        ensureConfsLoaded();
        List<ViewFighterEquip> out = new ArrayList<ViewFighterEquip>();
        try {
            syncUnlockedEquipsAndSkills(userId);
            for (EquipRow er : loadUserEquips(userId)) {
                if (er.locked != 0) continue;
                ViewFighterEquip v = new ViewFighterEquip();
                v.id = er.id;
                v.fighterId = er.fighterId;
                v.equipGid = er.equipGid;
                v.level = er.level;
                v.locked = Boolean.FALSE;
                out.add(v);
            }
        } catch (Exception e) {
            LoggerService.error("[WarplaneExt] getAllFighterEquipViews error uid=" + userId, e);
        }
        return out;
    }

    public List<ViewFighterEquipSkill> getAllFighterEquipSkillViews(long userId) {
        ensureConfsLoaded();
        List<ViewFighterEquipSkill> out = new ArrayList<ViewFighterEquipSkill>();
        try {
            syncUnlockedEquipsAndSkills(userId);
            Map<Integer, Integer> skills = loadUserEquipSkills(userId);
            for (Map.Entry<Integer, Integer> entry : skills.entrySet()) {
                ViewFighterEquipSkill v = new ViewFighterEquipSkill();
                v.skillGid = entry.getKey().intValue();
                v.level = entry.getValue().intValue();
                v.locked = Boolean.FALSE;
                out.add(v);
            }
        } catch (Exception e) {
            LoggerService.error("[WarplaneExt] getAllFighterEquipSkillViews error uid=" + userId, e);
        }
        return out;
    }

    // ==================== CommonResponse Push Helpers ====================

    private static void setFieldIfPresent(Object target, String fieldName, Object value) {
        if (target == null) return;
        try {
            Field f = target.getClass().getField(fieldName);
            f.set(target, value);
        } catch (NoSuchFieldException ignored) {
            // Activates automatically when Coordinator adds f_e_s / f_es_e to ViewCreate.java or s_l to ViewFighter.java
        } catch (Exception e) {
            LoggerService.error("[WarplaneExt] Failed reflection set " + fieldName, e);
        }
    }

    private void pushFighterViews(long userId, Fighter targetFighter) {
        if (CommonResponse.get(userId) == null || ViewService.instance == null) return;
        if (targetFighter != null) {
            ViewFighter vf = ViewService.instance.createFighterView(targetFighter);
            vf.power = FighterService.instance.getFighterPower(targetFighter)
                    + getFighterExtPower(userId, targetFighter.getId());
            setFieldIfPresent(vf, "skinLevel",
                    getWearingSkinLevel(userId, targetFighter.getId(), targetFighter.getWearSkinGid()));
            CommonResponse.addUpdateView(userId, vf);
        } else if (FighterService.instance != null) {
            List<Fighter> fighters = FighterService.instance.getActiveFighters(userId);
            for (Fighter f : fighters) {
                ViewFighter vf = ViewService.instance.createFighterView(f);
                vf.power = FighterService.instance.getFighterPower(f)
                        + getFighterExtPower(userId, f.getId());
                setFieldIfPresent(vf, "skinLevel",
                        getWearingSkinLevel(userId, f.getId(), f.getWearSkinGid()));
                CommonResponse.addUpdateView(userId, vf);
            }
        }
    }

    private void pushSkinUpdate(long userId, Fighter fighter) {
        if (CommonResponse.get(userId) == null) return;
        ViewUpdate upd = CommonResponse.getUpdate(userId);
        upd.fighterSkins = getAllFighterSkinViews(userId);
        pushFighterViews(userId, fighter);
    }

    private void pushEquipUpdate(long userId, EquipRow changedEquip, boolean pushSkills, Fighter fighter) {
        if (CommonResponse.get(userId) == null) return;
        ViewUpdate upd = CommonResponse.getUpdate(userId);
        if (changedEquip != null) {
            List<ViewFighterEquip> list = new ArrayList<ViewFighterEquip>();
            ViewFighterEquip v = new ViewFighterEquip();
            v.id = changedEquip.id;
            v.fighterId = changedEquip.fighterId;
            v.equipGid = changedEquip.equipGid;
            v.level = changedEquip.level;
            v.locked = (changedEquip.locked != 0) ? Boolean.TRUE : Boolean.FALSE;
            list.add(v);
            setFieldIfPresent(upd, "fighterEquips", list);
        }
        if (pushSkills) {
            setFieldIfPresent(upd, "fighterEquipSkills", getAllFighterEquipSkillViews(userId));
        }
        pushFighterViews(userId, fighter);
    }

    private void pushSkillUpdate(long userId, int skillGid, int newLevel) {
        if (CommonResponse.get(userId) == null) return;
        ViewUpdate upd = CommonResponse.getUpdate(userId);
        List<ViewFighterEquipSkill> list = new ArrayList<ViewFighterEquipSkill>();
        ViewFighterEquipSkill v = new ViewFighterEquipSkill();
        v.skillGid = skillGid;
        v.level = newLevel;
        v.locked = Boolean.FALSE;
        list.add(v);
        setFieldIfPresent(upd, "fighterEquipSkills", list);
        pushFighterViews(userId, null);
    }

    /**
     * Hook for FighterService.advanceFighter: unlocks newly eligible equips and pushes f_e_s update.
     */
    public void onFighterAdvanced(UserInfo user, Fighter fighter) {
        if (user == null || fighter == null) return;
        synchronized (lockFor(user.getId())) {
            List<EquipRow> before = loadUserEquips(user.getId());
            Set<Long> beforeIds = new LinkedHashSet<Long>();
            for (EquipRow r : before) beforeIds.add(r.id);

            syncUnlockedEquipsAndSkills(user.getId());

            List<EquipRow> after = loadUserEquips(user.getId());
            List<ViewFighterEquip> newlyAdded = new ArrayList<ViewFighterEquip>();
            for (EquipRow r : after) {
                if (!beforeIds.contains(r.id) && r.locked == 0) {
                    ViewFighterEquip v = new ViewFighterEquip();
                    v.id = r.id;
                    v.fighterId = r.fighterId;
                    v.equipGid = r.equipGid;
                    v.level = r.level;
                    v.locked = Boolean.FALSE;
                    newlyAdded.add(v);
                }
            }
            if (!newlyAdded.isEmpty() && CommonResponse.get(user.getId()) != null) {
                setFieldIfPresent(CommonResponse.getUpdate(user.getId()), "fighterEquips", newlyAdded);
            }
        }
    }

    // ==================== Core Business Operations (62010 / 62011 / 62012 / 62013) ====================

    private Fighter resolveFighter(long userId, long fighterId) {
        if (FighterService.instance == null) return null;
        if (fighterId > 0L) {
            Fighter f = FighterService.instance.getUserFighterById(userId, fighterId);
            if (f != null) return f;
        }
        Fighter main = FighterService.instance.findHighestAdvanceFighter(userId);
        if (main != null) return main;
        List<Fighter> all = FighterService.instance.getFighters(userId);
        return (all != null && !all.isEmpty()) ? all.get(0) : null;
    }

    /**
     * RPC 62010: FighterSkinLevelUp — Activate (star 0) or Star-Up (star 1..15) warplane skin (e.g. 68616195 幻彩星梭).
     */
    public SkinOpResult skinLevelUp(UserInfo user, long fighterId, int skinGid) {
        ensureConfsLoaded();
        SkinOpResult res = new SkinOpResult();
        res.fighterId = fighterId;
        res.skinGid = skinGid;

        FighterExtSkinConf skinConf = skinConfs.get(skinGid);
        if (skinConf == null) {
            res.ok = false;
            res.message = "战机皮肤配置不存在 skinGid=" + skinGid;
            return res;
        }

        synchronized (lockFor(user.getId())) {
            Fighter fighter = resolveFighter(user.getId(), fighterId);
            if (fighter == null) {
                res.ok = false;
                res.message = "找不到对应战机 fighterId=" + fighterId;
                return res;
            }
            long realFid = fighter.getId();
            res.fighterId = realFid;

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT id, level, wearing FROM user_fighter_skin WHERE user_id = ? AND fighter_id = ? AND skin_gid = ?",
                new Object[] { user.getId(), realFid, skinGid }
            );

            boolean isActivate = (rows == null || rows.isEmpty());
            int curLv = isActivate ? -1 : ((Number) rows.get(0).get("level")).intValue();
            int nextLv = isActivate ? 0 : (curLv + 1);
            int maxLv = skinConf.getMaxStarLevel();

            if (nextLv > maxLv) {
                res.ok = false;
                res.starLevel = curLv;
                res.message = "战机皮肤已达到最高星级 star=" + curLv;
                return res;
            }

            FighterExtSkinLevelConf targetConf = skinConf.getLevelConf(nextLv);
            if (targetConf == null) {
                res.ok = false;
                res.message = "找不到皮肤星级配置 skinGid=" + skinGid + " starLv=" + nextLv;
                return res;
            }

            if (targetConf.itemGid > 0 && targetConf.itemNum > 0) {
                RewardService.getInstance().pay(user, targetConf.itemGid, targetConf.itemNum, 0);
            }

            long now = nowSec();
            if (isActivate) {
                jdbc().update(
                    "UPDATE user_fighter_skin SET wearing = 0, updated_at = ? WHERE user_id = ? AND fighter_id = ?",
                    new Object[] { now, user.getId(), realFid }
                );
                jdbc().update(
                    "INSERT INTO user_fighter_skin (user_id, fighter_id, skin_gid, level, wearing, updated_at) " +
                    "VALUES (?, ?, ?, 0, 1, ?) " +
                    "ON DUPLICATE KEY UPDATE level = VALUES(level), wearing = 1, updated_at = VALUES(updated_at)",
                    new Object[] { user.getId(), realFid, skinGid, now }
                );
                fighter.setWearSkinGid(skinGid);
                FighterService.instance.updateFighter(fighter);
                res.wearing = true;
            } else {
                jdbc().update(
                    "UPDATE user_fighter_skin SET level = ?, updated_at = ? " +
                    "WHERE user_id = ? AND fighter_id = ? AND skin_gid = ?",
                    new Object[] { nextLv, now, user.getId(), realFid, skinGid }
                );
                res.wearing = (fighter.getWearSkinGid() == skinGid);
            }

            CityService.instance.refreshUserEffects(user);
            UserStatisticService.instance.refreshFighter(user);
            if (isActivate) {
                WorldUserManager.getInstance().refreshUser(user.getId());
            }
            pushSkinUpdate(user.getId(), fighter);

            res.ok = true;
            res.starLevel = nextLv;
            res.skinShow = targetConf.skinShow;
            res.power = targetConf.power;
            res.message = isActivate
                    ? ("战机皮肤激活成功 skinGid=" + skinGid)
                    : ("战机皮肤升星成功 star=" + nextLv);
            LoggerService.info("[WarplaneExt] FighterSkinLevelUp uid={} fid={} skinGid={} star={} s_s={} power={}",
                    user.getId(), realFid, skinGid, nextLv, targetConf.skinShow, targetConf.power);
            return res;
        }
    }

    /**
     * RPC 62011: FighterSkinWear — Equip an unlocked skinGid (or 0 to wear default warplane skin).
     */
    public SkinOpResult skinWear(UserInfo user, long fighterId, int skinGid) {
        ensureConfsLoaded();
        SkinOpResult res = new SkinOpResult();
        res.fighterId = fighterId;
        res.skinGid = skinGid;

        synchronized (lockFor(user.getId())) {
            Fighter fighter = resolveFighter(user.getId(), fighterId);
            if (fighter == null) {
                res.ok = false;
                res.message = "找不到对应战机 fighterId=" + fighterId;
                return res;
            }
            long realFid = fighter.getId();
            res.fighterId = realFid;

            int skinLv = -1;
            if (skinGid > 0) {
                skinLv = getWearingSkinLevel(user.getId(), realFid, skinGid);
                if (skinLv < 0) {
                    res.ok = false;
                    res.message = "尚未解锁该战机皮肤 skinGid=" + skinGid;
                    return res;
                }
            }

            long now = nowSec();
            jdbc().update(
                "UPDATE user_fighter_skin SET wearing = 0, updated_at = ? WHERE user_id = ? AND fighter_id = ?",
                new Object[] { now, user.getId(), realFid }
            );
            if (skinGid > 0) {
                jdbc().update(
                    "UPDATE user_fighter_skin SET wearing = 1, updated_at = ? " +
                    "WHERE user_id = ? AND fighter_id = ? AND skin_gid = ?",
                    new Object[] { now, user.getId(), realFid, skinGid }
                );
            }

            fighter.setWearSkinGid(skinGid);
            FighterService.instance.updateFighter(fighter);
            WorldUserManager.getInstance().refreshUser(user.getId());
            pushFighterViews(user.getId(), fighter);

            res.ok = true;
            res.starLevel = skinLv;
            res.wearing = (skinGid > 0);
            res.message = (skinGid > 0) ? ("已穿戴战机皮肤 " + skinGid) : "已恢复默认战机外观";
            LoggerService.info("[WarplaneExt] FighterSkinWear uid={} fid={} skinGid={} star={}",
                    user.getId(), realFid, skinGid, skinLv);
            return res;
        }
    }

    /**
     * RPC 62012: FighterEquipUpgrade — Upgrade a warplane equipment part by DB instance id (official client)
     * or by official equipGid (101580802..101580807) fallback for direct GID callers.
     */
    public EquipOpResult upgradeEquip(UserInfo user, long equipIdOrGid) {
        ensureConfsLoaded();
        EquipOpResult res = new EquipOpResult();

        synchronized (lockFor(user.getId())) {
            syncUnlockedEquipsAndSkills(user.getId());

            EquipRow er = loadEquipById(user.getId(), equipIdOrGid);
            if (er == null && equipConfs.containsKey((int) equipIdOrGid)) {
                int eqGid = (int) equipIdOrGid;
                Fighter targetFighter = resolveFighter(user.getId(), 0L);
                long fid = (targetFighter != null) ? targetFighter.getId() : 1L;
                er = loadEquipByFighterAndGid(user.getId(), fid, eqGid);
                if (er == null) {
                    jdbc().update(
                        "INSERT IGNORE INTO user_fighter_equip (user_id, fighter_id, equip_gid, level, locked, updated_at) " +
                        "VALUES (?, ?, ?, 0, 0, ?)",
                        new Object[] { user.getId(), fid, eqGid, nowSec() }
                    );
                    er = loadEquipByFighterAndGid(user.getId(), fid, eqGid);
                }
            }

            if (er == null) {
                res.ok = false;
                res.message = "战机装备未解锁或不存在 id=" + equipIdOrGid;
                return res;
            }

            FighterEquipConf ec = equipConfs.get(er.equipGid);
            if (ec == null) {
                res.ok = false;
                res.message = "战机装备配置不存在 equipGid=" + er.equipGid;
                return res;
            }

            int maxLv = ec.getMaxLevel();
            if (er.level >= maxLv) {
                res.ok = false;
                res.id = er.id;
                res.fighterId = er.fighterId;
                res.equipGid = er.equipGid;
                res.level = er.level;
                res.message = "战机装备已满级 lv=" + (er.level + 1);
                return res;
            }

            FighterEquipLevelConf curConf = ec.getLevelConf(er.level);
            if (curConf == null) {
                res.ok = false;
                res.message = "找不到战机装备等级配置 equipGid=" + er.equipGid + " lv=" + er.level;
                return res;
            }

            if (curConf.costs != null && !curConf.costs.isEmpty()) {
                RewardService.getInstance().pay(user, curConf.costs);
            }

            int newLv = er.level + 1;
            long now = nowSec();
            jdbc().update(
                "UPDATE user_fighter_equip SET level = ?, updated_at = ? WHERE id = ? AND user_id = ?",
                new Object[] { newLv, now, er.id, user.getId() }
            );
            er.level = newLv;

            // Check newly unlocked equip skills at newLv (e.g. lv 9 / 14 / 19)
            FighterEquipLevelConf nextConf = ec.getLevelConf(newLv);
            if (nextConf != null && nextConf.unlockSkills != null && !nextConf.unlockSkills.isEmpty()) {
                Map<Integer, Integer> existingSkills = loadUserEquipSkills(user.getId());
                for (Integer skGid : nextConf.unlockSkills) {
                    if (!existingSkills.containsKey(skGid)) {
                        jdbc().update(
                            "INSERT IGNORE INTO user_fighter_equip_skill (user_id, skill_gid, level, locked, updated_at) " +
                            "VALUES (?, ?, 0, 0, ?)",
                            new Object[] { user.getId(), skGid, now }
                        );
                        res.newlyUnlockedSkills.add(skGid);
                    }
                }
            }

            CityService.instance.refreshUserEffects(user);
            UserStatisticService.instance.refreshFighter(user);

            Fighter fighter = resolveFighter(user.getId(), er.fighterId);
            pushEquipUpdate(user.getId(), er, !res.newlyUnlockedSkills.isEmpty(), fighter);

            res.ok = true;
            res.id = er.id;
            res.fighterId = er.fighterId;
            res.equipGid = er.equipGid;
            res.level = newLv;
            res.power = (nextConf != null) ? nextConf.power : curConf.power;
            res.totalPower = getTotalEquipAndSkinPower(user.getId());
            res.message = "战机装备升级成功 Lv." + (newLv + 1);
            LoggerService.info("[WarplaneExt] FighterEquipUpgrade uid={} id={} fid={} gid={} lv={} newSkills={}",
                    user.getId(), er.id, er.fighterId, er.equipGid, newLv, res.newlyUnlockedSkills);
            return res;
        }
    }

    /**
     * RPC 62013: FighterEquipSkillUpgrade — Upgrade an unlocked warplane equip skill (18 skills, lv 0..29).
     */
    public SkillOpResult upgradeEquipSkill(UserInfo user, int skillGid) {
        ensureConfsLoaded();
        SkillOpResult res = new SkillOpResult();
        res.skillGid = skillGid;

        FighterEquipSkillConf skConf = equipSkillConfs.get(skillGid);
        if (skConf == null) {
            res.ok = false;
            res.message = "战机装备技能配置不存在 skillGid=" + skillGid;
            return res;
        }

        Integer parentEquipGid = skillToEquipGid.get(skillGid);
        res.equipGid = (parentEquipGid != null) ? parentEquipGid.intValue() : 0;

        synchronized (lockFor(user.getId())) {
            syncUnlockedEquipsAndSkills(user.getId());

            Map<Integer, Integer> skills = loadUserEquipSkills(user.getId());
            if (!skills.containsKey(skillGid)) {
                res.ok = false;
                Integer reqLv = skillUnlockEquipLv.get(skillGid);
                res.message = "战机装备技能尚未解锁 skillGid=" + skillGid
                        + (reqLv != null ? (" (需装备 Lv." + (reqLv.intValue() + 1) + ")") : "");
                return res;
            }

            int curLv = skills.get(skillGid).intValue();
            int maxLv = skConf.getMaxLevel();
            if (curLv >= maxLv) {
                res.ok = false;
                res.level = curLv;
                res.message = "战机装备技能已满级 Lv." + (curLv + 1);
                return res;
            }

            // Enforce official parent-equip smlv cap (DD_MB_WarPlaneEquipSkillUpgrade:84-85)
            if (parentEquipGid != null) {
                int maxParentEquipLv = -1;
                for (EquipRow er : loadUserEquips(user.getId())) {
                    if (er.locked == 0 && er.equipGid == parentEquipGid.intValue() && er.level > maxParentEquipLv) {
                        maxParentEquipLv = er.level;
                    }
                }
                if (maxParentEquipLv >= 0) {
                    FighterEquipConf parentConf = equipConfs.get(parentEquipGid);
                    FighterEquipLevelConf parentLvConf = (parentConf != null) ? parentConf.getLevelConf(maxParentEquipLv) : null;
                    if (parentLvConf != null && curLv >= parentLvConf.skillMaxLevel) {
                        res.ok = false;
                        res.level = curLv;
                        res.message = "已达当前装备等级允许的技能上限 Lv." + (parentLvConf.skillMaxLevel + 1) + "，请先升级装备";
                        return res;
                    }
                }
            }

            FighterEquipSkillLevelConf curConf = skConf.getLevelConf(curLv);
            if (curConf == null) {
                res.ok = false;
                res.message = "找不到战机装备技能等级配置 skillGid=" + skillGid + " lv=" + curLv;
                return res;
            }

            if (curConf.costs != null && !curConf.costs.isEmpty()) {
                RewardService.getInstance().pay(user, curConf.costs);
            }

            int newLv = curLv + 1;
            jdbc().update(
                "UPDATE user_fighter_equip_skill SET level = ?, updated_at = ? WHERE user_id = ? AND skill_gid = ?",
                new Object[] { newLv, nowSec(), user.getId(), skillGid }
            );

            CityService.instance.refreshUserEffects(user);
            UserStatisticService.instance.refreshFighter(user);
            pushSkillUpdate(user.getId(), skillGid, newLv);

            FighterEquipSkillLevelConf nextConf = skConf.getLevelConf(newLv);
            res.ok = true;
            res.level = newLv;
            res.power = (nextConf != null) ? nextConf.power : curConf.power;
            res.totalPower = getTotalEquipAndSkinPower(user.getId());
            res.message = "战机装备技能升级成功 Lv." + (newLv + 1);
            LoggerService.info("[WarplaneExt] FighterEquipSkillUpgrade uid={} skillGid={} lv={} power={}",
                    user.getId(), skillGid, newLv, res.power);
            return res;
        }
    }

    // ==================== Power & Battle Effect Aggregation ====================

    public int getFighterExtPower(long userId, long fighterId) {
        ensureConfsLoaded();
        int total = 0;
        try {
            // 1. Skin power for this fighter
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> skinRows = jdbc().queryForList(
                "SELECT skin_gid, level FROM user_fighter_skin WHERE user_id = ? AND fighter_id = ?",
                new Object[] { userId, fighterId }
            );
            if (skinRows != null) {
                for (Map<String, Object> r : skinRows) {
                    int sGid = ((Number) r.get("skin_gid")).intValue();
                    int sLv = ((Number) r.get("level")).intValue();
                    FighterExtSkinConf sc = skinConfs.get(sGid);
                    FighterExtSkinLevelConf lc = (sc != null) ? sc.getLevelConf(sLv) : null;
                    if (lc != null) total += lc.power;
                }
            }

            // 2. Equip power & unlocked equip skill power for this fighter
            Set<Integer> unlockedSkillGids = new LinkedHashSet<Integer>();
            for (EquipRow er : loadUserEquips(userId)) {
                if (er.locked != 0 || er.fighterId != fighterId) continue;
                FighterEquipConf ec = equipConfs.get(er.equipGid);
                FighterEquipLevelConf lc = (ec != null) ? ec.getLevelConf(er.level) : null;
                if (lc != null) {
                    total += lc.power;
                    if (lc.unlockSkills != null) unlockedSkillGids.addAll(lc.unlockSkills);
                }
            }
            if (!unlockedSkillGids.isEmpty()) {
                Map<Integer, Integer> skills = loadUserEquipSkills(userId);
                for (Integer skGid : unlockedSkillGids) {
                    Integer skLv = skills.get(skGid);
                    if (skLv == null) continue;
                    FighterEquipSkillConf sc = equipSkillConfs.get(skGid);
                    FighterEquipSkillLevelConf lc = (sc != null) ? sc.getLevelConf(skLv.intValue()) : null;
                    if (lc != null) total += lc.power;
                }
            }
        } catch (Exception e) {
            LoggerService.error("[WarplaneExt] getFighterExtPower error uid=" + userId + " fid=" + fighterId, e);
        }
        return total;
    }

    public int getTotalEquipAndSkinPower(long userId) {
        ensureConfsLoaded();
        int total = 0;
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> skinRows = jdbc().queryForList(
                "SELECT skin_gid, level FROM user_fighter_skin WHERE user_id = ?",
                new Object[] { userId }
            );
            if (skinRows != null) {
                for (Map<String, Object> r : skinRows) {
                    FighterExtSkinConf sc = skinConfs.get(((Number) r.get("skin_gid")).intValue());
                    FighterExtSkinLevelConf lc = (sc != null) ? sc.getLevelConf(((Number) r.get("level")).intValue()) : null;
                    if (lc != null) total += lc.power;
                }
            }
            for (EquipRow er : loadUserEquips(userId)) {
                if (er.locked != 0) continue;
                FighterEquipConf ec = equipConfs.get(er.equipGid);
                FighterEquipLevelConf lc = (ec != null) ? ec.getLevelConf(er.level) : null;
                if (lc != null) total += lc.power;
            }
            Map<Integer, Integer> skills = loadUserEquipSkills(userId);
            for (Map.Entry<Integer, Integer> entry : skills.entrySet()) {
                FighterEquipSkillConf sc = equipSkillConfs.get(entry.getKey());
                FighterEquipSkillLevelConf lc = (sc != null) ? sc.getLevelConf(entry.getValue().intValue()) : null;
                if (lc != null) total += lc.power;
            }
        } catch (Exception e) {
            LoggerService.error("[WarplaneExt] getTotalEquipAndSkinPower error uid=" + userId, e);
        }
        return total;
    }

    public Map<Integer, Integer> getFighterExtEffects(long userId, long fighterId) {
        ensureConfsLoaded();
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
        try {
            // 1. Skin attributeEffect (at current star) + cumulative starEffect (0..curStar)
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> skinRows = jdbc().queryForList(
                "SELECT skin_gid, level FROM user_fighter_skin WHERE user_id = ? AND fighter_id = ?",
                new Object[] { userId, fighterId }
            );
            if (skinRows != null) {
                for (Map<String, Object> r : skinRows) {
                    int sGid = ((Number) r.get("skin_gid")).intValue();
                    int sLv = ((Number) r.get("level")).intValue();
                    FighterExtSkinConf sc = skinConfs.get(sGid);
                    if (sc == null) continue;
                    for (FighterExtSkinLevelConf lc : sc.skinLevelConfs) {
                        if (lc.starLevel == sLv) {
                            addEffectPairs(effects, lc.attributeEffect);
                        }
                        if (lc.starLevel <= sLv) {
                            addEffectPairs(effects, lc.starEffect);
                        }
                    }
                }
            }

            // 2. Equip effects & unlocked passive equip skill effects
            Set<Integer> unlockedSkillGids = new LinkedHashSet<Integer>();
            for (EquipRow er : loadUserEquips(userId)) {
                if (er.locked != 0 || er.fighterId != fighterId) continue;
                FighterEquipConf ec = equipConfs.get(er.equipGid);
                FighterEquipLevelConf lc = (ec != null) ? ec.getLevelConf(er.level) : null;
                if (lc == null) continue;
                for (Map.Entry<Integer, Integer> ef : lc.effects.entrySet()) {
                    effects.put(ef.getKey(), effects.getOrDefault(ef.getKey(), 0) + ef.getValue());
                }
                if (lc.unlockSkills != null) unlockedSkillGids.addAll(lc.unlockSkills);
            }
            if (!unlockedSkillGids.isEmpty()) {
                Map<Integer, Integer> skills = loadUserEquipSkills(userId);
                for (Integer skGid : unlockedSkillGids) {
                    Integer skLv = skills.get(skGid);
                    if (skLv == null) continue;
                    FighterEquipSkillConf sc = equipSkillConfs.get(skGid);
                    if (sc == null || sc.type != 2) continue; // passive skills carry [effectId, val, ...] pairs
                    FighterEquipSkillLevelConf lc = sc.getLevelConf(skLv.intValue());
                    if (lc != null) addEffectPairs(effects, lc.attributeEffect);
                }
            }
        } catch (Exception e) {
            LoggerService.error("[WarplaneExt] getFighterExtEffects error uid=" + userId + " fid=" + fighterId, e);
        }
        return effects;
    }

    private static void addEffectPairs(Map<Integer, Integer> out, List<Integer> pairs) {
        if (pairs == null || pairs.size() < 2) return;
        for (int i = 0; i + 1 < pairs.size(); i += 2) {
            int effId = pairs.get(i).intValue();
            int val = pairs.get(i + 1).intValue();
            out.put(effId, out.getOrDefault(effId, 0) + val);
        }
    }

    // ==================== HTTP / Debug Snapshot Helper ====================

    public Map<String, Object> buildStatusSnapshot(UserInfo user) {
        ensureConfsLoaded();
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        long uid = user.getId();
        List<ViewFighterSkin> skins = getAllFighterSkinViews(uid);
        List<ViewFighterEquip> equips = getAllFighterEquipViews(uid);
        List<ViewFighterEquipSkill> skills = getAllFighterEquipSkillViews(uid);

        List<Map<String, Object>> skinList = new ArrayList<Map<String, Object>>();
        for (ViewFighterSkin s : skins) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("f_i", s.fighterId);
            sm.put("s_g", s.skinGid);
            sm.put("s_l", s.skinLevel);
            skinList.add(sm);
        }
        List<Map<String, Object>> eqList = new ArrayList<Map<String, Object>>();
        for (ViewFighterEquip e : equips) {
            Map<String, Object> em = new LinkedHashMap<String, Object>();
            em.put("id", e.id);
            em.put("fid", e.fighterId);
            em.put("gid", e.equipGid);
            em.put("lv", e.level);
            eqList.add(em);
        }
        List<Map<String, Object>> skList = new ArrayList<Map<String, Object>>();
        for (ViewFighterEquipSkill sk : skills) {
            Map<String, Object> km = new LinkedHashMap<String, Object>();
            km.put("gid", sk.skillGid);
            km.put("lv", sk.level);
            skList.add(km);
        }

        m.put("skins", skinList);
        m.put("equips", eqList);
        m.put("equipSkills", skList);
        m.put("totalPower", getTotalEquipAndSkinPower(uid));
        m.put("confSummary", "skin=" + skinConfs.size() + ",eqp=" + equipConfs.size() + ",eqp_sk=" + equipSkillConfs.size());
        return m;
    }
}
