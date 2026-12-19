package com.camelgames.doomsdayserver.gameplay13885;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Stage 2 (Batch 3 P1) Gameplay Service.
 * Single source of truth shared by:
 *   - Official MessagePack/HTTP RPC Handler (Batch3P1Handler)
 *   - HybridCLR JSON Bridge Servlet (Gameplay13885Servlet)
 *
 * Modules:
 *   6. collection             (Collection System: 971201-971209)
 *   7. warplane               (Warplane Wingman:  62012-62013)
 *   8. activity_herobonds     (Hero Bonds:        970700-970701)
 *   9. adjutantlottery        (Adjutant Lottery:  930133 + rank/draw/stage)
 *  10. activity_magicworkshop (Magic Workshop:    971350-971358)
 *
 * Mandatory Attribute Integration:
 *   - getStage2Effects(UserInfo) computes battleAtt, battleDef, battleHp,
 *     WarPlaneAttack, WarPlaneDefence, WarPlaneHp from all 5 modules.
 *   - CityService.getUserEffectMapBySource registers "batch3P1".
 *   - Every Stage 2 upgrade/unlock/star-up/equip/mastery op refreshes CityService.
 */
public class Stage2GameplayService {

    public static final Stage2GameplayService instance = new Stage2GameplayService();

    public static final long DEFAULT_HERO_BONDS_ACT_ID = 9707001L;
    public static final long DEFAULT_ADJUTANT_LOTTERY_ACT_ID = 9301301L;
    public static final long DEFAULT_MAGIC_WORKSHOP_ACT_ID = 9713501L;

    public static final int ITEM_WARPLANE_EQUIP = 67240456;
    public static final int ITEM_WARPLANE_SKILL = 67240457;
    public static final int ITEM_COLLECTION_NORMAL = 67240466;
    public static final int ITEM_COLLECTION_HIGH = 67240467;
    public static final int ITEM_MAGIC_STAMINA_SMALL = 67502378;
    public static final int ITEM_MAGIC_STAMINA_VAL = 67240495;
    public static final int ITEM_MAGIC_STAMINA_LARGE = 67240503;

    public static final int COLLECTION_MAX_STAR = 5;
    public static final int HERO_BOND_MAX_STAR = 5;
    public static final int MAGIC_BOARD_SIZE = 16;
    public static final int MAGIC_MAX_LEVEL = 5;
    public static final int ADJUTANT_DRAW_COST_MOJO = 80;

    public static final int[] MAGIC_ITEM_GIDS = new int[] { 67240491, 67240492, 67240493, 67240494 };
    private static final int[] MAGIC_SCORE_THRESHOLDS = new int[] { 10, 30, 60, 100 };
    private static final int[] ADJUTANT_STAGE_THRESHOLDS = new int[] { 1, 10, 30, 60 };

    public static int magicMaxLevel(int gid) {
        if (gid == 67240491 || gid == 67240493) return 8;
        return 5;
    }

    private static int migrateMagicGid(int gid) {
        if (gid == 67240703) return 67240491;
        if (gid == 67240704) return 67240492;
        if (gid == 67240705) return 67240493;
        if (gid == 67240706) return 67240494;
        return gid;
    }

    // ==================== Static Configs (loaded from conf/batch3_p1_confs.json) ====================

    public static class CollectionDef {
        public int gid;
        public String name;
        public int attPerStar;
        public int defPerStar;
        public int hpPerStar;
        public int skinGid;
        public String skinName;
    }

    public static class WishTierDef {
        public int gid;
        public String name;
        public int target;
    }

    public static class WarplaneEquipDef {
        public int equipId;
        public String name;
        public int maxLevel;
        public List<Integer> levelPowers = new ArrayList<Integer>();
        public List<Integer> levelCostMojos = new ArrayList<Integer>();
        public List<Integer> levelCostCounts = new ArrayList<Integer>();
    }

    public static class WarplaneSkillDef {
        public int skillGid;
        public int equipId;
        public int type;
        public String name;
        public int unlockEquipLv;
        public int maxLevel;
        public List<Integer> levelPowers = new ArrayList<Integer>();
        public List<Integer> levelCostMojos = new ArrayList<Integer>();
        public List<Integer> levelCostCounts = new ArrayList<Integer>();
    }

    public static class HeroBondDef {
        public int bondId;
        public String name;
        public List<Integer> heroGids = new ArrayList<Integer>();
        public int attPerStar;
        public int hpPerStar;
    }

    public static class HeroShardDef {
        public int gid;
        public String name;
    }

    private final List<CollectionDef> collectionDefs = new ArrayList<CollectionDef>();
    private final List<WishTierDef> wishTierDefs = new ArrayList<WishTierDef>();
    private final List<WarplaneEquipDef> warplaneEquipDefs = new ArrayList<WarplaneEquipDef>();
    private final List<WarplaneSkillDef> warplaneSkillDefs = new ArrayList<WarplaneSkillDef>();
    private final List<HeroBondDef> heroBondDefs = new ArrayList<HeroBondDef>();
    private final List<HeroShardDef> heroShardDefs = new ArrayList<HeroShardDef>();
    private final ConcurrentHashMap<Long, Boolean> magicBpUnlockedMap = new ConcurrentHashMap<Long, Boolean>();
    private volatile boolean confLoaded = false;

    public void unlockMagicBp(UserInfo user, long actId) {
        if (user == null) return;
        magicBpUnlockedMap.put(Long.valueOf(user.getId()), Boolean.TRUE);
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            if (st.bpLevel < 2) {
                st.bpLevel = 2;
                saveMagic(st);
            }
        }
    }

    public boolean isMagicBpUnlocked(long userId, int bpLevel) {
        return Boolean.TRUE.equals(magicBpUnlockedMap.get(Long.valueOf(userId))) || bpLevel >= 2;
    }

    private Stage2GameplayService() {
        ensureConfigsLoaded();
    }

    private synchronized void ensureConfigsLoaded() {
        if (confLoaded) return;
        initDefaultCollections();
        loadExternalConfs();
        if (warplaneEquipDefs.isEmpty() || warplaneSkillDefs.isEmpty()) {
            initFallbackWarplaneConfs();
        }
        initHeroBondsAndShards();
        confLoaded = true;
    }

    private void initDefaultCollections() {
        collectionDefs.clear();
        wishTierDefs.clear();

        int[][] defs = new int[][] {
            { 71001, 12, 6, 35, 81001 },
            { 71002, 14, 7, 40, 0 },
            { 71003, 16, 8, 45, 81002 },
            { 71004, 18, 9, 50, 0 },
            { 71005, 20, 10, 55, 0 },
            { 71006, 25, 12, 70, 81003 }
        };
        String[] names = new String[] { "末日罗盘", "先驱徽记", "星穹核心", "战神勋章", "方舟蓝图", "黎明圣杯" };
        String[] skinNames = new String[] { "铁血先锋涂装", "", "星穹机甲涂装", "", "", "黎明圣卫涂装" };

        for (int i = 0; i < defs.length; i++) {
            CollectionDef d = new CollectionDef();
            d.gid = defs[i][0];
            d.name = names[i];
            d.attPerStar = defs[i][1];
            d.defPerStar = defs[i][2];
            d.hpPerStar = defs[i][3];
            d.skinGid = defs[i][4];
            d.skinName = skinNames[i];
            collectionDefs.add(d);
        }

        WishTierDef w1 = new WishTierDef();
        w1.gid = 71001; w1.name = "末日罗盘心愿礼"; w1.target = 1;
        WishTierDef w2 = new WishTierDef();
        w2.gid = 71003; w2.name = "星穹核心心愿礼"; w2.target = 5;
        WishTierDef w3 = new WishTierDef();
        w3.gid = 71006; w3.name = "黎明圣杯终极礼"; w3.target = 10;
        wishTierDefs.add(w1);
        wishTierDefs.add(w2);
        wishTierDefs.add(w3);
    }

    private void loadExternalConfs() {
        String[] candidates = new String[] {
            "conf/batch3_p1_confs.json",
            "/opt/aoz-runtime/DoomsdayServer1.0/conf/batch3_p1_confs.json",
            "services/game-server/conf/batch3_p1_confs.json"
        };
        File found = null;
        for (String p : candidates) {
            File f = new File(p);
            if (f.isFile() && f.canRead()) {
                found = f;
                break;
            }
        }
        if (found == null) {
            LoggerService.error("[Stage2Gameplay] batch3_p1_confs.json not found, using fallback configs");
            return;
        }
        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(found), StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[4096];
            int n;
            while ((n = reader.read(buf)) >= 0) {
                sb.append(buf, 0, n);
            }
            JSONObject root = JSON.parseObject(sb.toString());
            if (root == null) return;

            JSONArray eqArr = root.getJSONArray("warplaneEquips");
            if (eqArr != null && !eqArr.isEmpty()) {
                warplaneEquipDefs.clear();
                for (int i = 0; i < eqArr.size(); i++) {
                    JSONObject eo = eqArr.getJSONObject(i);
                    WarplaneEquipDef ed = new WarplaneEquipDef();
                    ed.equipId = eo.getIntValue("equipId");
                    ed.name = eo.getString("name");
                    ed.maxLevel = Math.max(1, eo.getIntValue("maxLevel"));
                    JSONArray lvs = eo.getJSONArray("levels");
                    if (lvs != null) {
                        for (int j = 0; j < lvs.size(); j++) {
                            JSONObject lo = lvs.getJSONObject(j);
                            ed.levelPowers.add(lo.getIntValue("power"));
                            ed.levelCostMojos.add(Math.max(40, lo.getIntValue("costMojo")));
                            ed.levelCostCounts.add(Math.max(1, lo.getIntValue("costCount")));
                        }
                    }
                    warplaneEquipDefs.add(ed);
                }
            }

            JSONArray skArr = root.getJSONArray("warplaneSkills");
            if (skArr != null && !skArr.isEmpty()) {
                warplaneSkillDefs.clear();
                for (int i = 0; i < skArr.size(); i++) {
                    JSONObject so = skArr.getJSONObject(i);
                    WarplaneSkillDef sd = new WarplaneSkillDef();
                    sd.skillGid = so.getIntValue("skillGid");
                    sd.equipId = so.getIntValue("equipId");
                    sd.type = so.getIntValue("type");
                    sd.name = so.getString("name");
                    sd.unlockEquipLv = so.getIntValue("unlockEquipLv");
                    sd.maxLevel = Math.max(1, so.getIntValue("maxLevel"));
                    JSONArray lvs = so.getJSONArray("levels");
                    if (lvs != null) {
                        for (int j = 0; j < lvs.size(); j++) {
                            JSONObject lo = lvs.getJSONObject(j);
                            sd.levelPowers.add(lo.getIntValue("power"));
                            sd.levelCostMojos.add(Math.max(50, lo.getIntValue("costMojo")));
                            sd.levelCostCounts.add(Math.max(1, lo.getIntValue("costCount")));
                        }
                    }
                    warplaneSkillDefs.add(sd);
                }
            }
            LoggerService.info("[Stage2Gameplay] Loaded conf from {}: equips={} skills={}",
                    found.getAbsolutePath(), warplaneEquipDefs.size(), warplaneSkillDefs.size());
        } catch (Exception e) {
            LoggerService.error("[Stage2Gameplay] Failed to parse batch3_p1_confs.json", e);
        }
    }

    private void initFallbackWarplaneConfs() {
        warplaneEquipDefs.clear();
        warplaneSkillDefs.clear();
        int[] eids = new int[] { 101580802, 101580803, 101580804, 101580805, 101580806, 101580807 };
        String[] enames = new String[] { "脉冲推进翼", "电磁护盾翼", "光棱瞄准翼", "核能反应翼", "超导拦截翼", "星穹主宰翼" };
        for (int i = 0; i < eids.length; i++) {
            WarplaneEquipDef ed = new WarplaneEquipDef();
            ed.equipId = eids[i];
            ed.name = enames[i];
            ed.maxLevel = 55;
            for (int lv = 0; lv < 55; lv++) {
                ed.levelPowers.add((lv + 1) * (770 + i * 180));
                ed.levelCostMojos.add(40 + lv * 8);
                ed.levelCostCounts.add(40 + lv * 10);
            }
            warplaneEquipDefs.add(ed);
        }
        int[][] sks = new int[][] {
            { 84148231, 101580802, 9 }, { 101646338, 101580802, 14 }, { 84148227, 101580802, 19 },
            { 84148228, 101580803, 9 }, { 101646339, 101580803, 14 }, { 84148229, 101580803, 19 },
            { 84148232, 101580804, 9 }, { 101646340, 101580804, 14 }, { 84148226, 101580804, 19 },
            { 84148233, 101580805, 9 }, { 101646341, 101580805, 14 }, { 84148230, 101580805, 19 },
            { 84148234, 101580806, 9 }, { 101646342, 101580806, 14 }, { 84148235, 101580806, 19 },
            { 84148236, 101580807, 9 }, { 101646343, 101580807, 14 }, { 84148237, 101580807, 19 }
        };
        for (int i = 0; i < sks.length; i++) {
            WarplaneSkillDef sd = new WarplaneSkillDef();
            sd.skillGid = sks[i][0];
            sd.equipId = sks[i][1];
            sd.unlockEquipLv = sks[i][2];
            sd.type = (sd.skillGid > 100000000) ? 1 : 2;
            sd.name = "僚机技能" + sd.skillGid;
            sd.maxLevel = 30;
            for (int lv = 0; lv < 30; lv++) {
                sd.levelPowers.add((lv + 1) * 500);
                sd.levelCostMojos.add(50 + lv * 15);
                sd.levelCostCounts.add(8 + lv * 4);
            }
            warplaneSkillDefs.add(sd);
        }
    }

    private void initHeroBondsAndShards() {
        heroBondDefs.clear();
        HeroBondDef b1 = new HeroBondDef();
        b1.bondId = 1; b1.name = "末日先锋"; b1.attPerStar = 20; b1.hpPerStar = 60;
        b1.heroGids = Arrays.asList(218103810, 218103811);
        HeroBondDef b2 = new HeroBondDef();
        b2.bondId = 2; b2.name = "铁血战线"; b2.attPerStar = 25; b2.hpPerStar = 80;
        b2.heroGids = Arrays.asList(218103812, 218103813);
        HeroBondDef b3 = new HeroBondDef();
        b3.bondId = 3; b3.name = "科研核心"; b3.attPerStar = 30; b3.hpPerStar = 100;
        b3.heroGids = Arrays.asList(218103819, 218103820);
        HeroBondDef b4 = new HeroBondDef();
        b4.bondId = 4; b4.name = "破晓卫队"; b4.attPerStar = 40; b4.hpPerStar = 120;
        b4.heroGids = Arrays.asList(218103810, 218103819, 218103821);
        heroBondDefs.add(b1);
        heroBondDefs.add(b2);
        heroBondDefs.add(b3);
        heroBondDefs.add(b4);

        heroShardDefs.clear();
        int[] shardGids = new int[] { 67698710, 67698711, 67698712, 67698719, 67698720, 67698721 };
        String[] shardNames = new String[] { "摩根碎片", "卡特琳碎片", "爱丽丝碎片", "提法碎片", "雷神碎片", "星辰碎片" };
        for (int i = 0; i < shardGids.length; i++) {
            HeroShardDef sd = new HeroShardDef();
            sd.gid = shardGids[i];
            sd.name = shardNames[i];
            heroShardDefs.add(sd);
        }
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

    private long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    public String rewardDisplayName(int gid) {
        if (gid == ITEM_WARPLANE_EQUIP) return "僚机装备合金";
        if (gid == ITEM_WARPLANE_SKILL) return "僚机技能核心";
        if (gid == ITEM_COLLECTION_NORMAL) return "藏品普通探索券";
        if (gid == ITEM_COLLECTION_HIGH) return "藏品高级探索券";
        if (gid == ITEM_MAGIC_STAMINA_SMALL) return "魔法体力药水";
        if (gid == ITEM_MAGIC_STAMINA_VAL) return "魔法工坊体力";
        if (gid == ITEM_MAGIC_STAMINA_LARGE) return "魔法大型体力药水";
        if (gid == 67240454) return "狮鹫升级道具";
        if (gid == 67240455) return "炫彩道具";
        for (HeroShardDef sd : heroShardDefs) {
            if (sd.gid == gid) return sd.name;
        }
        return Stage1GameplayService.instance.rewardDisplayName(gid);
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

    public static class CollectionItemView {
        public int gid;
        public String name;
        public boolean owned;
        public int count;
        public int star;
        public int maxStar;
        public boolean canStarUp;
        public int attBonus;
        public int defBonus;
        public int hpBonus;
    }

    public static class CollectionWishTierView {
        public int gid;
        public String name;
        public int progress;
        public int target;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class CollectionSkinView {
        public int gid;
        public String name;
        public boolean unlocked;
        public boolean equipped;
        public boolean inBattle;
    }

    public static class CollectionResult {
        public boolean ok = true;
        public String message = "OK";
        public int recruitCount;
        public int wishGid;
        public int wishProgress;
        public boolean freeAvailable;
        public int redCount;
        public List<CollectionItemView> items = new ArrayList<CollectionItemView>();
        public List<CollectionWishTierView> wishTiers = new ArrayList<CollectionWishTierView>();
        public List<CollectionSkinView> skins = new ArrayList<CollectionSkinView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    public static class WarplaneEquipView {
        public int equipId;
        public String name;
        public int level;
        public int maxLevel;
        public int costMojo;
        public int powerAdd;
        public int equippedSlot;
    }

    public static class WarplaneSkillView {
        public int skillGid;
        public int equipId;
        public String name;
        public int level;
        public int maxLevel;
        public int unlockEquipLv;
        public int costMojo;
        public boolean unlocked;
    }

    public static class WarplaneSlotView {
        public int slot;
        public int equipId;
        public String equipName;
        public int level;
    }

    public static class WarplaneResult {
        public boolean ok = true;
        public String message = "OK";
        public int wingmanPower;
        public int redCount;
        public List<WarplaneEquipView> equips = new ArrayList<WarplaneEquipView>();
        public List<WarplaneSkillView> skills = new ArrayList<WarplaneSkillView>();
        public List<WarplaneSlotView> slots = new ArrayList<WarplaneSlotView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    public static class HeroBondView {
        public int bondId;
        public String name;
        public boolean activated;
        public int star;
        public int maxStar;
        public int costMojo;
        public int attBonus;
        public int hpBonus;
        public boolean rewardClaimed;
        public boolean canClaimReward;
        public List<Reward> rewards;
        public String summary;
        public List<Integer> heroGids = new ArrayList<Integer>();
    }

    public static class HeroBondsResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int totalStars;
        public int redCount;
        public List<HeroBondView> bonds = new ArrayList<HeroBondView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    public static class AdjutantStageView {
        public int stage;
        public int threshold;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class AdjutantShardView {
        public int gid;
        public String name;
        public int count;
    }

    public static class AdjutantRankRow {
        public int rank;
        public long uid;
        public String name;
        public int score;
    }

    public static class AdjutantLotteryResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int coinCount;
        public int freeCoinCount;
        public int drawCount;
        public int masteryLevel;
        public int drawCostMojo = ADJUTANT_DRAW_COST_MOJO;
        public int redCount;
        public List<AdjutantStageView> stages = new ArrayList<AdjutantStageView>();
        public List<AdjutantShardView> shards = new ArrayList<AdjutantShardView>();
        public List<AdjutantRankRow> ranks = new ArrayList<AdjutantRankRow>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    public static class MagicBoardCellView {
        public int cell;
        public int gid;
        public int level;
        public String name;
    }

    public static class MagicOrderView {
        public int orderId;
        public int reqGid;
        public int reqLevel;
        public int rewardScore;
        public boolean completed;
        public boolean canDeliver;
        public List<Reward> rewards;
        public String summary;
    }

    public static class MagicScoreRewardView {
        public int score;
        public int threshold;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class MagicHandbookView {
        public int gid;
        public int level;
        public String name;
        public boolean unlocked;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class MagicWorkshopResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int stamina;
        public int staminaMult;
        public int score;
        public int bpLevel;
        public int bpClaimedMask;
        public int masteryLv;
        public boolean guideDone;
        public int redCount;
        public int lastOpCell = -1;
        public int lastOpBeforeGid;
        public int lastOpBeforeLevel;
        public int lastOpAfterGid;
        public int lastOpAfterLevel;
        public List<MagicBoardCellView> board = new ArrayList<MagicBoardCellView>();
        public List<MagicOrderView> orders = new ArrayList<MagicOrderView>();
        public List<MagicScoreRewardView> scoreRewards = new ArrayList<MagicScoreRewardView>();
        public List<MagicHandbookView> handbook = new ArrayList<MagicHandbookView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    // ==================== 6. Collection System ====================

    private static class CollectionState {
        long userId;
        Map<Integer, Integer> ownedCounts = new LinkedHashMap<Integer, Integer>();
        Map<Integer, Integer> stars = new LinkedHashMap<Integer, Integer>();
        int wishGid = 71001;
        int wishProgress = 0;
        int wishClaimedMask = 0;
        int recruitCount = 0;
        long lastFreeTs = 0L;
        Map<Integer, Integer> activeSkins = new LinkedHashMap<Integer, Integer>(); // skinGid -> inBattle(0/1)
    }

    private CollectionState loadOrCreateCollection(long userId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT * FROM user_collection WHERE user_id = ?",
                new Object[] { userId });
        if (rows == null || rows.isEmpty()) {
            CollectionState st = new CollectionState();
            st.userId = userId;
            st.wishGid = 71001;
            jdbc().update(
                    "INSERT IGNORE INTO user_collection (user_id, owned_json, stars_json, wish_gid, wish_progress, wish_claimed_mask, recruit_count, last_free_ts, active_skins_json) " +
                    "VALUES (?, '{}', '{}', ?, 0, 0, 0, 0, '{}')",
                    new Object[] { userId, st.wishGid });
            return st;
        }
        Map<String, Object> r = rows.get(0);
        CollectionState st = new CollectionState();
        st.userId = userId;
        st.wishGid = ((Number) r.get("wish_gid")).intValue();
        if (st.wishGid <= 0) st.wishGid = 71001;
        st.wishProgress = ((Number) r.get("wish_progress")).intValue();
        st.wishClaimedMask = ((Number) r.get("wish_claimed_mask")).intValue();
        st.recruitCount = ((Number) r.get("recruit_count")).intValue();
        st.lastFreeTs = ((Number) r.get("last_free_ts")).longValue();
        parseIntMap((String) r.get("owned_json"), st.ownedCounts);
        parseIntMap((String) r.get("stars_json"), st.stars);
        parseIntMap((String) r.get("active_skins_json"), st.activeSkins);
        return st;
    }

    private void saveCollection(CollectionState st) {
        jdbc().update(
                "UPDATE user_collection SET owned_json = ?, stars_json = ?, wish_gid = ?, wish_progress = ?, " +
                "wish_claimed_mask = ?, recruit_count = ?, last_free_ts = ?, active_skins_json = ? WHERE user_id = ?",
                new Object[] {
                    JSON.toJSONString(st.ownedCounts),
                    JSON.toJSONString(st.stars),
                    st.wishGid,
                    st.wishProgress,
                    st.wishClaimedMask,
                    st.recruitCount,
                    st.lastFreeTs,
                    JSON.toJSONString(st.activeSkins),
                    st.userId
                });
    }

    private void parseIntMap(String json, Map<Integer, Integer> out) {
        if (json == null || json.trim().isEmpty()) return;
        try {
            JSONObject obj = JSON.parseObject(json);
            if (obj != null) {
                for (String k : obj.keySet()) {
                    out.put(Integer.parseInt(k), obj.getIntValue(k));
                }
            }
        } catch (Exception ignored) {
        }
    }

    private int starUpFragCost(int currentStar) {
        if (currentStar <= 0) return 5;
        return currentStar * 5;
    }

    private List<Reward> wishTierRewards(int idx, int gid) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 60 + idx * 40));
        list.add(new Reward(GlobalType.food, 5000 + idx * 3000));
        list.add(new Reward(ITEM_COLLECTION_NORMAL, 0, 1 + idx));
        return list;
    }

    private CollectionResult buildCollectionResult(CollectionState st, boolean ok, List<Reward> granted, String msg) {
        CollectionResult res = new CollectionResult();
        res.ok = ok;
        res.message = msg;
        res.recruitCount = st.recruitCount;
        res.wishGid = st.wishGid;
        res.wishProgress = st.wishProgress;
        res.freeAvailable = (nowSec() - st.lastFreeTs) >= 86400L;
        if (granted != null) res.grantedRewards.addAll(granted);

        int red = res.freeAvailable ? 1 : 0;

        for (CollectionDef def : collectionDefs) {
            int cnt = st.ownedCounts.getOrDefault(def.gid, 0);
            int star = st.stars.getOrDefault(def.gid, 0);
            boolean owned = star > 0;
            int cost = starUpFragCost(star);
            boolean canStar = star < COLLECTION_MAX_STAR && cnt >= cost;
            if (canStar) red++;

            CollectionItemView iv = new CollectionItemView();
            iv.gid = def.gid;
            iv.name = def.name;
            iv.owned = owned;
            iv.count = cnt;
            iv.star = star;
            iv.maxStar = COLLECTION_MAX_STAR;
            iv.canStarUp = canStar;
            iv.attBonus = star * def.attPerStar;
            iv.defBonus = star * def.defPerStar;
            iv.hpBonus = star * def.hpPerStar;
            res.items.add(iv);

            if (def.skinGid > 0) {
                CollectionSkinView sv = new CollectionSkinView();
                sv.gid = def.skinGid;
                sv.name = def.skinName;
                sv.unlocked = owned || st.activeSkins.containsKey(def.skinGid);
                sv.equipped = st.activeSkins.containsKey(def.skinGid);
                sv.inBattle = st.activeSkins.getOrDefault(def.skinGid, 0) != 0;
                res.skins.add(sv);
            }
        }

        for (int i = 0; i < wishTierDefs.size(); i++) {
            WishTierDef wd = wishTierDefs.get(i);
            boolean claimed = (st.wishClaimedMask & (1 << i)) != 0;
            boolean canClaim = !claimed && st.wishProgress >= wd.target;
            if (canClaim) red++;

            CollectionWishTierView wv = new CollectionWishTierView();
            wv.gid = wd.gid;
            wv.name = wd.name;
            wv.progress = Math.min(st.wishProgress, wd.target);
            wv.target = wd.target;
            wv.claimed = claimed;
            wv.canClaim = canClaim;
            wv.rewards = wishTierRewards(i, wd.gid);
            wv.summary = formatRewardSummary(wv.rewards);
            res.wishTiers.add(wv);
        }

        res.redCount = red;
        return res;
    }

    public CollectionResult queryCollection(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            CollectionState st = loadOrCreateCollection(user.getId());
            return buildCollectionResult(st, true, null, "OK");
        }
    }

    public CollectionResult recruitCollection(UserInfo user, int mode, int count) {
        synchronized (lockFor(user.getId())) {
            CollectionState st = loadOrCreateCollection(user.getId());
            if (mode < 1 || mode > 3) {
                return buildCollectionResult(st, false, null, "非法的招募模式 mode=" + mode);
            }
            if (count != 1 && count != 10) {
                return buildCollectionResult(st, false, null, "count 必须为 1 或 10: count=" + count);
            }

            boolean usedFree = false;
            long now = nowSec();
            if (mode == 1 && count == 1 && (now - st.lastFreeTs) >= 86400L) {
                usedFree = true;
            }

            List<Reward> granted = new ArrayList<Reward>();
            if (!usedFree) {
                int ticketGid = (mode == 1) ? ITEM_COLLECTION_NORMAL : (mode == 2 ? ITEM_COLLECTION_HIGH : 0);
                int ownedTicket = (ticketGid > 0) ? getItemCountSafe(user.getId(), ticketGid) : 0;
                if (ticketGid > 0 && ownedTicket >= count) {
                    RewardService.getInstance().pay(user, ticketGid, count, 0);
                } else {
                    int unitMojo = (mode == 1) ? 50 : (mode == 2 ? 100 : 150);
                    int totalMojo = (count == 10) ? (unitMojo * 9) : unitMojo;
                    if (user.getMojoAndFreeMojo() < totalMojo) {
                        return buildCollectionResult(st, false, null, "金币不足，需要 " + totalMojo);
                    }
                    RewardService.getInstance().pay(user, GlobalType.mojo.id(), totalMojo);
                }
            }

            // Grant exact `count` distinct draw rewards (1 for single draw, 10 for 10-draw) so
            // DD_FP_CollectionRecruitResult fills every slot E1..E10 with real icons & zero blank placeholders.
            if (count == 1) {
                if (mode == 2 || mode == 3) {
                    granted.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 1));
                } else {
                    granted.add(new Reward(GlobalType.freeMojo, 20));
                }
            } else {
                int mult = (mode == 2 || mode == 3) ? 2 : 1;
                granted.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, mult));
                granted.add(new Reward(GlobalType.freeMojo, 30 * mult));
                granted.add(new Reward(GlobalType.food, 10000 * mult));
                granted.add(new Reward(GlobalType.oil, 10000 * mult));
                granted.add(new Reward(GlobalType.iron, 5000 * mult));
                granted.add(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, 2 * mult));
                granted.add(new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, 2 * mult));
                granted.add(new Reward(Batch2GameplayService.ITEM_RECRUIT_SPEED_5M, 0, 2 * mult));
                granted.add(new Reward(67240142, 0, 2 * mult)); // 1级资源宝箱
                granted.add(new Reward(67240178, 0, 2 * mult)); // 普通招募令
            }
            RewardService.getInstance().giveRewards(user, granted);

            // Award collection fragments deterministically (wishGid boosted)
            int wishAdd = (mode == 3) ? (count * 6) : (count * 5);
            st.ownedCounts.put(st.wishGid, st.ownedCounts.getOrDefault(st.wishGid, 0) + wishAdd);
            if (st.stars.getOrDefault(st.wishGid, 0) == 0) {
                st.stars.put(st.wishGid, 1);
            }

            for (int i = 0; i < collectionDefs.size(); i++) {
                CollectionDef d = collectionDefs.get(i);
                if (d.gid == st.wishGid) continue;
                int extra = (count == 10 || (st.recruitCount + i) % 2 == 0) ? (count == 10 ? 4 : 2) : 0;
                if (extra > 0) {
                    st.ownedCounts.put(d.gid, st.ownedCounts.getOrDefault(d.gid, 0) + extra);
                    if (st.stars.getOrDefault(d.gid, 0) == 0) {
                        st.stars.put(d.gid, 1);
                    }
                }
            }

            if (usedFree) {
                st.lastFreeTs = now;
            }
            st.recruitCount += count;
            st.wishProgress += count;
            saveCollection(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] CollectionRecruit uid={} mode={} count={} wishGid={}",
                    user.getId(), mode, count, st.wishGid);
            return buildCollectionResult(st, true, granted,
                    "藏品探索 x" + count + " 成功！心愿碎片 +" + wishAdd);
        }
    }

    public CollectionResult starUpCollection(UserInfo user, int gid) {
        synchronized (lockFor(user.getId())) {
            CollectionState st = loadOrCreateCollection(user.getId());
            CollectionDef def = null;
            for (CollectionDef d : collectionDefs) {
                if (d.gid == gid) { def = d; break; }
            }
            if (def == null) {
                return buildCollectionResult(st, false, null, "不存在的藏品 gid=" + gid);
            }
            int curStar = st.stars.getOrDefault(gid, 0);
            if (curStar >= COLLECTION_MAX_STAR) {
                return buildCollectionResult(st, false, null, def.name + " 已达到最高星级 Lv." + COLLECTION_MAX_STAR);
            }
            int needFrag = starUpFragCost(curStar);
            int curFrag = st.ownedCounts.getOrDefault(gid, 0);
            if (curFrag < needFrag) {
                return buildCollectionResult(st, false, null,
                        def.name + " 碎片不足（需要 " + needFrag + "，当前 " + curFrag + "）");
            }
            int costMojo = 50 * (curStar + 1);
            if (user.getMojoAndFreeMojo() < costMojo) {
                return buildCollectionResult(st, false, null, "金币不足，需要 " + costMojo);
            }
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);

            st.ownedCounts.put(gid, curFrag - needFrag);
            st.stars.put(gid, curStar + 1);
            saveCollection(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] CollectionStarUp uid={} gid={} newStar={}",
                    user.getId(), gid, curStar + 1);
            return buildCollectionResult(st, true, null,
                    def.name + " 升至 " + (curStar + 1) + " 星！全兵种属性提升");
        }
    }

    public CollectionResult selectCollectionWish(UserInfo user, int gid) {
        synchronized (lockFor(user.getId())) {
            CollectionState st = loadOrCreateCollection(user.getId());
            CollectionDef def = null;
            for (CollectionDef d : collectionDefs) {
                if (d.gid == gid) { def = d; break; }
            }
            if (def == null) {
                return buildCollectionResult(st, false, null, "无效的心愿藏品 gid=" + gid);
            }
            st.wishGid = gid;
            saveCollection(st);
            return buildCollectionResult(st, true, null, "已设定心愿藏品：" + def.name);
        }
    }

    public CollectionResult claimCollectionWishReward(UserInfo user, int gid) {
        synchronized (lockFor(user.getId())) {
            CollectionState st = loadOrCreateCollection(user.getId());
            int tierIdx = -1;
            WishTierDef tier = null;
            for (int i = 0; i < wishTierDefs.size(); i++) {
                if (wishTierDefs.get(i).gid == gid) {
                    tierIdx = i;
                    tier = wishTierDefs.get(i);
                    break;
                }
            }
            if (tier == null) {
                return buildCollectionResult(st, false, null, "无效的心愿奖励档位 gid=" + gid);
            }
            if ((st.wishClaimedMask & (1 << tierIdx)) != 0) {
                return buildCollectionResult(st, false, null, tier.name + " 已领取");
            }
            if (st.wishProgress < tier.target) {
                return buildCollectionResult(st, false, null,
                        "心愿进度不足（" + st.wishProgress + "/" + tier.target + "）");
            }
            List<Reward> rewards = wishTierRewards(tierIdx, gid);
            RewardService.getInstance().giveRewards(user, rewards);

            st.wishClaimedMask |= (1 << tierIdx);
            st.ownedCounts.put(gid, st.ownedCounts.getOrDefault(gid, 0) + 5);
            if (st.stars.getOrDefault(gid, 0) == 0) {
                st.stars.put(gid, 1);
            }
            saveCollection(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] CollectionWishReward uid={} gid={}", user.getId(), gid);
            return buildCollectionResult(st, true, rewards,
                    "领取 " + tier.name + " 成功！获得 " + formatRewardSummary(rewards));
        }
    }

    public CollectionResult setCollectionSkin(UserInfo user, int gid, int inBattle) {
        synchronized (lockFor(user.getId())) {
            CollectionState st = loadOrCreateCollection(user.getId());
            CollectionDef parent = null;
            for (CollectionDef d : collectionDefs) {
                if (d.skinGid == gid) { parent = d; break; }
            }
            if (parent == null) {
                return buildCollectionResult(st, false, null, "不存在的藏品皮肤 gid=" + gid);
            }
            boolean owned = st.stars.getOrDefault(parent.gid, 0) > 0;
            if (!owned && !st.activeSkins.containsKey(gid)) {
                return buildCollectionResult(st, false, null,
                        "请先解锁藏品 " + parent.name + " 再穿戴皮肤");
            }
            st.activeSkins.put(gid, (inBattle != 0) ? 1 : 0);
            saveCollection(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] CollectionSkin uid={} skinGid={} inBattle={}",
                    user.getId(), gid, inBattle);
            return buildCollectionResult(st, true, null,
                    "已穿戴皮肤 " + parent.skinName + (inBattle != 0 ? "（战斗展示开启）" : "（仅大厅展示）"));
        }
    }

    // ==================== 7. Warplane Wingman ====================

    private static class WarplaneState {
        long userId;
        Map<Integer, Integer> equipLevels = new LinkedHashMap<Integer, Integer>();
        Map<Integer, Integer> skillLevels = new LinkedHashMap<Integer, Integer>();
        Map<Integer, Integer> slots = new LinkedHashMap<Integer, Integer>(); // slot 1..3 -> equipId
        int wingmanPower = 0;
    }

    private WarplaneState loadOrCreateWarplane(long userId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT * FROM user_warplane_wingman WHERE user_id = ?",
                new Object[] { userId });
        if (rows == null || rows.isEmpty()) {
            WarplaneState st = new WarplaneState();
            st.userId = userId;
            st.slots.put(1, 0);
            st.slots.put(2, 0);
            st.slots.put(3, 0);
            jdbc().update(
                    "INSERT IGNORE INTO user_warplane_wingman (user_id, equip_levels_json, skill_levels_json, wingman_slots_json, wingman_power) " +
                    "VALUES (?, '{}', '{}', ?, 0)",
                    new Object[] { userId, JSON.toJSONString(st.slots) });
            return st;
        }
        Map<String, Object> r = rows.get(0);
        WarplaneState st = new WarplaneState();
        st.userId = userId;
        st.wingmanPower = ((Number) r.get("wingman_power")).intValue();
        parseIntMap((String) r.get("equip_levels_json"), st.equipLevels);
        parseIntMap((String) r.get("skill_levels_json"), st.skillLevels);
        parseIntMap((String) r.get("wingman_slots_json"), st.slots);
        for (int s = 1; s <= 3; s++) {
            if (!st.slots.containsKey(s)) st.slots.put(s, 0);
        }
        return st;
    }

    private void saveWarplane(WarplaneState st) {
        jdbc().update(
                "UPDATE user_warplane_wingman SET equip_levels_json = ?, skill_levels_json = ?, " +
                "wingman_slots_json = ?, wingman_power = ? WHERE user_id = ?",
                new Object[] {
                    JSON.toJSONString(st.equipLevels),
                    JSON.toJSONString(st.skillLevels),
                    JSON.toJSONString(st.slots),
                    st.wingmanPower,
                    st.userId
                });
    }

    private WarplaneEquipDef findEquipDef(int equipId) {
        for (WarplaneEquipDef ed : warplaneEquipDefs) {
            if (ed.equipId == equipId) return ed;
        }
        return null;
    }

    private WarplaneSkillDef findSkillDef(int skillGid) {
        for (WarplaneSkillDef sd : warplaneSkillDefs) {
            if (sd.skillGid == skillGid) return sd;
        }
        return null;
    }

    private int equipPowerAt(WarplaneEquipDef ed, int level) {
        if (level <= 0 || ed.levelPowers.isEmpty()) return 0;
        int idx = Math.min(level - 1, ed.levelPowers.size() - 1);
        return ed.levelPowers.get(idx);
    }

    private int skillPowerAt(WarplaneSkillDef sd, int level) {
        if (level <= 0 || sd.levelPowers.isEmpty()) return 0;
        int idx = Math.min(level - 1, sd.levelPowers.size() - 1);
        return sd.levelPowers.get(idx);
    }

    private int equipCostAt(WarplaneEquipDef ed, int nextLevel) {
        if (ed.levelCostMojos.isEmpty()) return 40 + nextLevel * 8;
        int idx = Math.min(Math.max(0, nextLevel), ed.levelCostMojos.size() - 1);
        return ed.levelCostMojos.get(idx);
    }

    private int skillCostAt(WarplaneSkillDef sd, int nextLevel) {
        if (sd.levelCostMojos.isEmpty()) return 50 + nextLevel * 12;
        int idx = Math.min(Math.max(0, nextLevel), sd.levelCostMojos.size() - 1);
        return sd.levelCostMojos.get(idx);
    }

    private int recalcWingmanPower(WarplaneState st) {
        int total = 0;
        for (WarplaneEquipDef ed : warplaneEquipDefs) {
            int lv = st.equipLevels.getOrDefault(ed.equipId, 0);
            int p = equipPowerAt(ed, lv);
            boolean slotted = false;
            for (int s = 1; s <= 3; s++) {
                if (st.slots.getOrDefault(s, 0) == ed.equipId) {
                    slotted = true;
                    break;
                }
            }
            total += slotted ? (p + Math.max(200, p / 5)) : p;
        }
        for (WarplaneSkillDef sd : warplaneSkillDefs) {
            int lv = st.skillLevels.getOrDefault(sd.skillGid, 0);
            total += skillPowerAt(sd, lv);
        }
        st.wingmanPower = total;
        return total;
    }

    private WarplaneResult buildWarplaneResult(WarplaneState st, boolean ok, List<Reward> granted, String msg) {
        recalcWingmanPower(st);
        WarplaneResult res = new WarplaneResult();
        res.ok = ok;
        res.message = msg;
        res.wingmanPower = st.wingmanPower;
        if (granted != null) res.grantedRewards.addAll(granted);

        int red = 0;
        for (WarplaneEquipDef ed : warplaneEquipDefs) {
            int lv = st.equipLevels.getOrDefault(ed.equipId, 0);
            int eqSlot = 0;
            for (int s = 1; s <= 3; s++) {
                if (st.slots.getOrDefault(s, 0) == ed.equipId) { eqSlot = s; break; }
            }
            WarplaneEquipView ev = new WarplaneEquipView();
            ev.equipId = ed.equipId;
            ev.name = ed.name;
            ev.level = lv;
            ev.maxLevel = ed.maxLevel;
            ev.costMojo = equipCostAt(ed, lv);
            ev.powerAdd = equipPowerAt(ed, Math.min(ed.maxLevel, lv + 1)) - equipPowerAt(ed, lv);
            ev.equippedSlot = eqSlot;
            res.equips.add(ev);
        }

        for (WarplaneSkillDef sd : warplaneSkillDefs) {
            int eqLv = st.equipLevels.getOrDefault(sd.equipId, 0);
            int skLv = st.skillLevels.getOrDefault(sd.skillGid, 0);
            boolean unlocked = eqLv >= sd.unlockEquipLv;
            if (unlocked && skLv == 0) red++;

            WarplaneSkillView sv = new WarplaneSkillView();
            sv.skillGid = sd.skillGid;
            sv.equipId = sd.equipId;
            sv.name = sd.name;
            sv.level = skLv;
            sv.maxLevel = sd.maxLevel;
            sv.unlockEquipLv = sd.unlockEquipLv;
            sv.costMojo = skillCostAt(sd, skLv);
            sv.unlocked = unlocked;
            res.skills.add(sv);
        }

        for (int s = 1; s <= 3; s++) {
            int eid = st.slots.getOrDefault(s, 0);
            WarplaneEquipDef ed = (eid > 0) ? findEquipDef(eid) : null;
            WarplaneSlotView slv = new WarplaneSlotView();
            slv.slot = s;
            slv.equipId = eid;
            slv.equipName = (ed != null) ? ed.name : "空槽位";
            slv.level = (ed != null) ? st.equipLevels.getOrDefault(eid, 0) : 0;
            res.slots.add(slv);
            if (eid == 0) red++;
        }

        res.redCount = red;
        return res;
    }

    public WarplaneResult queryWarplane(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            WarplaneState st = loadOrCreateWarplane(user.getId());
            return buildWarplaneResult(st, true, null, "OK");
        }
    }

    public WarplaneResult upgradeWarplaneEquip(UserInfo user, int equipId) {
        synchronized (lockFor(user.getId())) {
            WarplaneState st = loadOrCreateWarplane(user.getId());
            WarplaneEquipDef ed = findEquipDef(equipId);
            if (ed == null) {
                return buildWarplaneResult(st, false, null, "非法的僚机装备 equipId=" + equipId);
            }
            int curLv = st.equipLevels.getOrDefault(equipId, 0);
            if (curLv >= ed.maxLevel) {
                return buildWarplaneResult(st, false, null, ed.name + " 已达到最高等级 Lv." + ed.maxLevel);
            }

            int ownedItem = getItemCountSafe(user.getId(), ITEM_WARPLANE_EQUIP);
            int needItem = ed.levelCostCounts.isEmpty() ? 40 : ed.levelCostCounts.get(Math.min(curLv, ed.levelCostCounts.size() - 1));
            if (ownedItem >= needItem) {
                RewardService.getInstance().pay(user, ITEM_WARPLANE_EQUIP, needItem, 0);
            } else {
                int costMojo = equipCostAt(ed, curLv);
                if (user.getMojoAndFreeMojo() < costMojo) {
                    return buildWarplaneResult(st, false, null, "金币不足，需要 " + costMojo);
                }
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
            }

            st.equipLevels.put(equipId, curLv + 1);
            recalcWingmanPower(st);
            saveWarplane(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] WarplaneEquipUpgrade uid={} equipId={} newLv={} power={}",
                    user.getId(), equipId, curLv + 1, st.wingmanPower);
            return buildWarplaneResult(st, true, null,
                    ed.name + " 升级至 Lv." + (curLv + 1) + "！僚机战力=" + st.wingmanPower);
        }
    }

    public WarplaneResult upgradeWarplaneSkill(UserInfo user, int skillGid) {
        synchronized (lockFor(user.getId())) {
            WarplaneState st = loadOrCreateWarplane(user.getId());
            WarplaneSkillDef sd = findSkillDef(skillGid);
            if (sd == null) {
                return buildWarplaneResult(st, false, null, "非法的僚机技能 skillGid=" + skillGid);
            }
            int parentLv = st.equipLevels.getOrDefault(sd.equipId, 0);
            if (parentLv < sd.unlockEquipLv) {
                return buildWarplaneResult(st, false, null,
                        sd.name + " 尚未解锁，需所属装备达到 Lv." + sd.unlockEquipLv + "（当前 Lv." + parentLv + "）");
            }
            int curLv = st.skillLevels.getOrDefault(skillGid, 0);
            if (curLv >= sd.maxLevel) {
                return buildWarplaneResult(st, false, null, sd.name + " 已达到最高等级 Lv." + sd.maxLevel);
            }

            int ownedItem = getItemCountSafe(user.getId(), ITEM_WARPLANE_SKILL);
            int needItem = sd.levelCostCounts.isEmpty() ? 8 : sd.levelCostCounts.get(Math.min(curLv, sd.levelCostCounts.size() - 1));
            if (ownedItem >= needItem) {
                RewardService.getInstance().pay(user, ITEM_WARPLANE_SKILL, needItem, 0);
            } else {
                int costMojo = skillCostAt(sd, curLv);
                if (user.getMojoAndFreeMojo() < costMojo) {
                    return buildWarplaneResult(st, false, null, "金币不足，需要 " + costMojo);
                }
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
            }

            st.skillLevels.put(skillGid, curLv + 1);
            recalcWingmanPower(st);
            saveWarplane(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] WarplaneSkillUpgrade uid={} skillGid={} newLv={}",
                    user.getId(), skillGid, curLv + 1);
            return buildWarplaneResult(st, true, null,
                    sd.name + " 升级至 Lv." + (curLv + 1) + "！");
        }
    }

    public WarplaneResult equipWingmanSlot(UserInfo user, int slot, int equipId) {
        synchronized (lockFor(user.getId())) {
            WarplaneState st = loadOrCreateWarplane(user.getId());
            if (slot < 1 || slot > 3) {
                return buildWarplaneResult(st, false, null, "非法的僚机槽位 slot=" + slot + "（仅限 1..3）");
            }
            WarplaneEquipDef ed = (equipId == 0) ? null : findEquipDef(equipId);
            if (equipId != 0 && ed == null) {
                return buildWarplaneResult(st, false, null, "非法的僚机装备 equipId=" + equipId);
            }
            if (equipId > 0) {
                for (int s = 1; s <= 3; s++) {
                    if (s != slot && st.slots.getOrDefault(s, 0) == equipId) {
                        st.slots.put(s, 0);
                    }
                }
            }
            st.slots.put(slot, equipId);
            recalcWingmanPower(st);
            saveWarplane(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] WarplaneWingmanSlot uid={} slot={} equipId={}",
                    user.getId(), slot, equipId);
            return buildWarplaneResult(st, true, null,
                    (ed != null) ? ("已将 " + ed.name + " 装配至僚机槽位 #" + slot) : ("已卸下槽位 #" + slot + " 装备"));
        }
    }

    // ==================== 8. Hero Bonds ====================

    private static class HeroBondsState {
        long userId;
        long actId = DEFAULT_HERO_BONDS_ACT_ID;
        Map<Integer, Integer> bondStars = new LinkedHashMap<Integer, Integer>(); // bondId -> star (0=inactive, 1..5=active)
        int totalStars = 0;
        int claimedMask = 0;
    }

    private HeroBondsState loadOrCreateHeroBonds(long userId, long actId) {
        long effActId = (actId > 0L) ? actId : DEFAULT_HERO_BONDS_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT * FROM user_hero_bonds WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effActId });
        if (rows == null || rows.isEmpty()) {
            HeroBondsState st = new HeroBondsState();
            st.userId = userId;
            st.actId = effActId;
            jdbc().update(
                    "INSERT IGNORE INTO user_hero_bonds (user_id, act_id, bonds_json, total_stars, claimed_mask) " +
                    "VALUES (?, ?, '{}', 0, 0)",
                    new Object[] { userId, effActId });
            return st;
        }
        Map<String, Object> r = rows.get(0);
        HeroBondsState st = new HeroBondsState();
        st.userId = userId;
        st.actId = effActId;
        st.totalStars = ((Number) r.get("total_stars")).intValue();
        st.claimedMask = ((Number) r.get("claimed_mask")).intValue();
        parseIntMap((String) r.get("bonds_json"), st.bondStars);
        return st;
    }

    private void saveHeroBonds(HeroBondsState st) {
        jdbc().update(
                "UPDATE user_hero_bonds SET bonds_json = ?, total_stars = ?, claimed_mask = ? WHERE user_id = ? AND act_id = ?",
                new Object[] {
                    JSON.toJSONString(st.bondStars),
                    st.totalStars,
                    st.claimedMask,
                    st.userId,
                    st.actId
                });
    }

    private HeroBondDef findBondDef(int bondId) {
        for (HeroBondDef bd : heroBondDefs) {
            if (bd.bondId == bondId) return bd;
        }
        return null;
    }

    private List<Reward> heroBondRewards(HeroBondDef bd) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 80 + bd.bondId * 40));
        list.add(new Reward(GlobalType.itemHeroXpCard.id(), 0, 5));
        list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 1));
        return list;
    }

    private HeroBondsResult buildHeroBondsResult(HeroBondsState st, boolean ok, List<Reward> granted, String msg) {
        HeroBondsResult res = new HeroBondsResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        if (granted != null) res.grantedRewards.addAll(granted);

        int totalStars = 0;
        int red = 0;
        for (HeroBondDef bd : heroBondDefs) {
            int star = st.bondStars.getOrDefault(bd.bondId, 0);
            boolean activated = star > 0;
            totalStars += star;
            boolean claimed = (st.claimedMask & (1 << (bd.bondId - 1))) != 0;
            boolean canClaim = activated && !claimed;
            if (canClaim) red++;

            HeroBondView bv = new HeroBondView();
            bv.bondId = bd.bondId;
            bv.name = bd.name;
            bv.activated = activated;
            bv.star = star;
            bv.maxStar = HERO_BOND_MAX_STAR;
            bv.costMojo = activated ? (120 + star * 60) : 100;
            bv.attBonus = star * bd.attPerStar;
            bv.hpBonus = star * bd.hpPerStar;
            bv.rewardClaimed = claimed;
            bv.canClaimReward = canClaim;
            bv.rewards = heroBondRewards(bd);
            bv.summary = formatRewardSummary(bv.rewards);
            bv.heroGids.addAll(bd.heroGids);
            res.bonds.add(bv);
        }
        st.totalStars = totalStars;
        res.totalStars = totalStars;
        res.redCount = red;
        return res;
    }

    public HeroBondsResult queryHeroBonds(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            HeroBondsState st = loadOrCreateHeroBonds(user.getId(), actId);
            return buildHeroBondsResult(st, true, null, "OK");
        }
    }

    public HeroBondsResult activateHeroBond(UserInfo user, long actId, int bondId) {
        synchronized (lockFor(user.getId())) {
            HeroBondsState st = loadOrCreateHeroBonds(user.getId(), actId);
            HeroBondDef bd = findBondDef(bondId);
            if (bd == null) {
                return buildHeroBondsResult(st, false, null, "不存在的英雄羁绊 bondId=" + bondId);
            }
            if (st.bondStars.getOrDefault(bondId, 0) > 0) {
                return buildHeroBondsResult(st, false, null, bd.name + " 已激活");
            }
            if (user.getMojoAndFreeMojo() < 100) {
                return buildHeroBondsResult(st, false, null, "金币不足，需要 100");
            }
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), 100);

            st.bondStars.put(bondId, 1);
            int total = 0;
            for (HeroBondDef d : heroBondDefs) total += st.bondStars.getOrDefault(d.bondId, 0);
            st.totalStars = total;
            saveHeroBonds(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] HeroBondActivate uid={} bondId={}", user.getId(), bondId);
            return buildHeroBondsResult(st, true, null,
                    "激活羁绊 " + bd.name + " 成功！攻击 +" + bd.attPerStar + ", 生命 +" + bd.hpPerStar);
        }
    }

    public HeroBondsResult upgradeHeroBond(UserInfo user, long actId, int bondId) {
        synchronized (lockFor(user.getId())) {
            HeroBondsState st = loadOrCreateHeroBonds(user.getId(), actId);
            HeroBondDef bd = findBondDef(bondId);
            if (bd == null) {
                return buildHeroBondsResult(st, false, null, "不存在的英雄羁绊 bondId=" + bondId);
            }
            int curStar = st.bondStars.getOrDefault(bondId, 0);
            if (curStar <= 0) {
                return buildHeroBondsResult(st, false, null, bd.name + " 尚未激活");
            }
            if (curStar >= HERO_BOND_MAX_STAR) {
                return buildHeroBondsResult(st, false, null, bd.name + " 已达最高星级");
            }
            int costMojo = 120 + curStar * 60;
            if (user.getMojoAndFreeMojo() < costMojo) {
                return buildHeroBondsResult(st, false, null, "金币不足，需要 " + costMojo);
            }
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);

            st.bondStars.put(bondId, curStar + 1);
            int total = 0;
            for (HeroBondDef d : heroBondDefs) total += st.bondStars.getOrDefault(d.bondId, 0);
            st.totalStars = total;
            saveHeroBonds(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] HeroBondUpgrade uid={} bondId={} newStar={}",
                    user.getId(), bondId, curStar + 1);
            return buildHeroBondsResult(st, true, null,
                    bd.name + " 升星至 " + (curStar + 1) + " 星！全军战力提升");
        }
    }

    public HeroBondsResult takeHeroBondReward(UserInfo user, long actId, int bondId) {
        synchronized (lockFor(user.getId())) {
            HeroBondsState st = loadOrCreateHeroBonds(user.getId(), actId);
            int targetBondId = bondId;
            if (targetBondId <= 0) {
                for (HeroBondDef bd : heroBondDefs) {
                    int s = st.bondStars.getOrDefault(bd.bondId, 0);
                    boolean claimed = (st.claimedMask & (1 << (bd.bondId - 1))) != 0;
                    if (s > 0 && !claimed) { targetBondId = bd.bondId; break; }
                }
            }
            HeroBondDef bd = findBondDef(targetBondId);
            if (bd == null) {
                return buildHeroBondsResult(st, false, null, "没有可领取的羁绊奖励");
            }
            if (st.bondStars.getOrDefault(targetBondId, 0) <= 0) {
                return buildHeroBondsResult(st, false, null, bd.name + " 尚未激活");
            }
            if ((st.claimedMask & (1 << (targetBondId - 1))) != 0) {
                return buildHeroBondsResult(st, false, null, bd.name + " 羁绊奖励已领取");
            }
            List<Reward> rewards = heroBondRewards(bd);
            RewardService.getInstance().giveRewards(user, rewards);

            st.claimedMask |= (1 << (targetBondId - 1));
            saveHeroBonds(st);

            LoggerService.info("[Stage2Gameplay] HeroBondReward uid={} bondId={}", user.getId(), targetBondId);
            return buildHeroBondsResult(st, true, rewards,
                    "领取 " + bd.name + " 奖励成功！获得 " + formatRewardSummary(rewards));
        }
    }

    // ==================== 9. Adjutant Lottery ====================

    private static class AdjutantLotteryState {
        long userId;
        long actId = DEFAULT_ADJUTANT_LOTTERY_ACT_ID;
        int coinCount = 0;
        int freeCoinCount = 1;
        int drawCount = 0;
        int stageMask = 0;
        Map<Integer, Integer> shards = new LinkedHashMap<Integer, Integer>();
        int masteryLevel = 0;
    }

    private AdjutantLotteryState loadOrCreateAdjutant(long userId, long actId) {
        long effActId = (actId > 0L) ? actId : DEFAULT_ADJUTANT_LOTTERY_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT * FROM user_adjutant_lottery WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effActId });
        if (rows == null || rows.isEmpty()) {
            AdjutantLotteryState st = new AdjutantLotteryState();
            st.userId = userId;
            st.actId = effActId;
            st.freeCoinCount = 1;
            jdbc().update(
                    "INSERT IGNORE INTO user_adjutant_lottery (user_id, act_id, coin_count, free_coin_count, draw_count, stage_mask, shards_json, mastery_level) " +
                    "VALUES (?, ?, 0, 1, 0, 0, '{}', 0)",
                    new Object[] { userId, effActId });
            return st;
        }
        Map<String, Object> r = rows.get(0);
        AdjutantLotteryState st = new AdjutantLotteryState();
        st.userId = userId;
        st.actId = effActId;
        st.coinCount = ((Number) r.get("coin_count")).intValue();
        st.freeCoinCount = ((Number) r.get("free_coin_count")).intValue();
        st.drawCount = ((Number) r.get("draw_count")).intValue();
        st.stageMask = ((Number) r.get("stage_mask")).intValue();
        st.masteryLevel = ((Number) r.get("mastery_level")).intValue();
        parseIntMap((String) r.get("shards_json"), st.shards);
        return st;
    }

    private void saveAdjutant(AdjutantLotteryState st) {
        jdbc().update(
                "UPDATE user_adjutant_lottery SET coin_count = ?, free_coin_count = ?, draw_count = ?, " +
                "stage_mask = ?, shards_json = ?, mastery_level = ? WHERE user_id = ? AND act_id = ?",
                new Object[] {
                    st.coinCount,
                    st.freeCoinCount,
                    st.drawCount,
                    st.stageMask,
                    JSON.toJSONString(st.shards),
                    st.masteryLevel,
                    st.userId,
                    st.actId
                });
    }

    private List<Reward> adjutantStageRewards(int stageIdx) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 60 + stageIdx * 50));
        list.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 1 + stageIdx));
        list.add(new Reward(GlobalType.itemHeroXpCard.id(), 0, 3 + stageIdx * 2));
        return list;
    }

    private List<AdjutantRankRow> queryAdjutantRankRows(long actId) {
        List<AdjutantRankRow> rowsOut = new ArrayList<AdjutantRankRow>();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT a.user_id, a.draw_count, COALESCE(u.name, CONCAT('Commander#', a.user_id)) AS uname " +
                "FROM user_adjutant_lottery a LEFT JOIN user_info u ON a.user_id = u.id " +
                "WHERE a.act_id = ? ORDER BY a.draw_count DESC, a.updated_at ASC LIMIT 20",
                new Object[] { actId });
        if (rows != null) {
            int rank = 1;
            for (Map<String, Object> r : rows) {
                AdjutantRankRow row = new AdjutantRankRow();
                row.rank = rank++;
                row.uid = ((Number) r.get("user_id")).longValue();
                row.name = String.valueOf(r.get("uname"));
                row.score = ((Number) r.get("draw_count")).intValue();
                rowsOut.add(row);
            }
        }
        return rowsOut;
    }

    private AdjutantLotteryResult buildAdjutantResult(AdjutantLotteryState st, boolean includeRanks,
            boolean ok, List<Reward> granted, String msg) {
        AdjutantLotteryResult res = new AdjutantLotteryResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.coinCount = st.coinCount;
        res.freeCoinCount = st.freeCoinCount;
        res.drawCount = st.drawCount;
        res.masteryLevel = st.masteryLevel;
        if (granted != null) res.grantedRewards.addAll(granted);

        int red = (st.freeCoinCount > 0 || st.coinCount > 0) ? 1 : 0;
        for (int i = 0; i < ADJUTANT_STAGE_THRESHOLDS.length; i++) {
            int threshold = ADJUTANT_STAGE_THRESHOLDS[i];
            boolean claimed = (st.stageMask & (1 << i)) != 0;
            boolean canClaim = !claimed && st.drawCount >= threshold;
            if (canClaim) red++;

            AdjutantStageView sv = new AdjutantStageView();
            sv.stage = i + 1;
            sv.threshold = threshold;
            sv.claimed = claimed;
            sv.canClaim = canClaim;
            sv.rewards = adjutantStageRewards(i);
            sv.summary = formatRewardSummary(sv.rewards);
            res.stages.add(sv);
        }

        for (HeroShardDef sd : heroShardDefs) {
            AdjutantShardView sh = new AdjutantShardView();
            sh.gid = sd.gid;
            sh.name = sd.name;
            sh.count = st.shards.getOrDefault(sd.gid, 0);
            res.shards.add(sh);
        }

        if (includeRanks) {
            res.ranks = queryAdjutantRankRows(st.actId);
        }
        res.redCount = red;
        return res;
    }

    public AdjutantLotteryResult addAdjutantCoins(UserInfo user, long actId, int delta) {
        synchronized (lockFor(user.getId())) {
            AdjutantLotteryState st = loadOrCreateAdjutant(user.getId(), actId);
            if (delta > 0) {
                st.coinCount += delta;
                saveAdjutant(st);
                LoggerService.info("[Stage2Gameplay] AddAdjutantCoins uid={} delta={} totalCoins={}",
                        user.getId(), delta, st.coinCount);
            }
            return buildAdjutantResult(st, true, false, null, "OK");
        }
    }

    public AdjutantLotteryResult queryAdjutantLottery(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AdjutantLotteryState st = loadOrCreateAdjutant(user.getId(), actId);
            return buildAdjutantResult(st, true, true, null, "OK");
        }
    }

    public AdjutantLotteryResult drawAdjutantLottery(UserInfo user, long actId, int num) {
        synchronized (lockFor(user.getId())) {
            AdjutantLotteryState st = loadOrCreateAdjutant(user.getId(), actId);
            if (num != 1 && num != 10) {
                return buildAdjutantResult(st, false, false, null, "num 必须为 1 或 10: num=" + num);
            }

            if (num == 1 && st.freeCoinCount >= 1) {
                st.freeCoinCount -= 1;
            } else if (st.coinCount >= num) {
                st.coinCount -= num;
            } else {
                int costMojo = (num == 10) ? (ADJUTANT_DRAW_COST_MOJO * 9) : ADJUTANT_DRAW_COST_MOJO;
                if (user.getMojoAndFreeMojo() < costMojo) {
                    return buildAdjutantResult(st, false, false, null, "金币不足，需要 " + costMojo);
                }
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
            }

            List<Reward> granted = new ArrayList<Reward>();
            granted.add(new Reward(GlobalType.freeMojo, 15 * num));
            granted.add(new Reward(GlobalType.itemHeroXpCard.id(), 0, num));
            RewardService.getInstance().giveRewards(user, granted);

            for (int i = 0; i < num; i++) {
                HeroShardDef sd = heroShardDefs.get((st.drawCount + i) % heroShardDefs.size());
                st.shards.put(sd.gid, st.shards.getOrDefault(sd.gid, 0) + 5);
            }
            st.drawCount += num;
            st.masteryLevel = st.drawCount;
            saveAdjutant(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] AdjutantDraw uid={} num={} drawCount={} mastery={}",
                    user.getId(), num, st.drawCount, st.masteryLevel);
            return buildAdjutantResult(st, true, true, granted,
                    "副官抽取 x" + num + " 成功！专精等级提升至 Lv." + st.masteryLevel);
        }
    }

    public AdjutantLotteryResult claimAdjutantStageReward(UserInfo user, long actId, int stage) {
        synchronized (lockFor(user.getId())) {
            AdjutantLotteryState st = loadOrCreateAdjutant(user.getId(), actId);
            int idx = -1;
            for (int i = 0; i < ADJUTANT_STAGE_THRESHOLDS.length; i++) {
                if (stage == (i + 1) || stage == ADJUTANT_STAGE_THRESHOLDS[i]) {
                    idx = i;
                    break;
                }
            }
            if (idx < 0) {
                return buildAdjutantResult(st, false, false, null, "无效的阶段奖励 stage=" + stage);
            }
            if ((st.stageMask & (1 << idx)) != 0) {
                return buildAdjutantResult(st, false, false, null, "阶段 #" + (idx + 1) + " 奖励已领取");
            }
            int threshold = ADJUTANT_STAGE_THRESHOLDS[idx];
            if (st.drawCount < threshold) {
                return buildAdjutantResult(st, false, false, null,
                        "抽取次数不足（需要 " + threshold + "，当前 " + st.drawCount + "）");
            }
            List<Reward> rewards = adjutantStageRewards(idx);
            RewardService.getInstance().giveRewards(user, rewards);

            st.stageMask |= (1 << idx);
            saveAdjutant(st);

            LoggerService.info("[Stage2Gameplay] AdjutantStageReward uid={} stage={}", user.getId(), idx + 1);
            return buildAdjutantResult(st, false, true, rewards,
                    "领取副官累计抽取 #" + (idx + 1) + " 奖励成功！获得 " + formatRewardSummary(rewards));
        }
    }

    public AdjutantLotteryResult queryAdjutantRank(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            AdjutantLotteryState st = loadOrCreateAdjutant(user.getId(), actId);
            return buildAdjutantResult(st, true, true, null, "OK");
        }
    }

    // ==================== 10. Magic Workshop ====================

    private static class MagicCellData {
        public int cell;
        public int gid;
        public int level;
    }

    private static class MagicOrderData {
        public int orderId;
        public int reqGid;
        public int reqLevel;
        public int rewardScore;
        public boolean completed;
    }

    private static class MagicHandbookData {
        public int gid;
        public int level;
        public boolean unlocked;
        public boolean claimed;
    }

    private static class MagicWorkshopState {
        long userId;
        long actId = DEFAULT_MAGIC_WORKSHOP_ACT_ID;
        int stamina = 100;
        int staminaMult = 1;
        int score = 0;
        int bpLevel = 1;
        int bpClaimedMask = 0;
        int scoreClaimedMask = 0;
        int masteryLv = 0;
        boolean guideDone = false;
        List<MagicCellData> board = new ArrayList<MagicCellData>();
        List<MagicOrderData> orders = new ArrayList<MagicOrderData>();
        List<MagicHandbookData> handbook = new ArrayList<MagicHandbookData>();
    }

    public String magicItemName(int gid, int lvl) {
        int realGid = migrateMagicGid(gid);
        String base;
        if (realGid == 67240491) base = "生命药剂";
        else if (realGid == 67240492) base = "魔能水晶";
        else if (realGid == 67240493) base = "炼金坩埚";
        else if (realGid == 67240494) base = "秘法卷轴";
        else base = "魔法造物";
        return base + "Lv." + lvl;
    }

    private void initDefaultMagicState(MagicWorkshopState st) {
        st.board.clear();
        for (int i = 0; i < MAGIC_BOARD_SIZE; i++) {
            MagicCellData c = new MagicCellData();
            c.cell = i;
            if (i == 0 || i == 1) {
                c.gid = 67240491;
                c.level = 1;
            } else if (i == 2) {
                c.gid = 67240492;
                c.level = 1;
            }
            st.board.add(c);
        }

        st.orders.clear();
        MagicOrderData o1 = new MagicOrderData();
        o1.orderId = 1; o1.reqGid = 67240491; o1.reqLevel = 2; o1.rewardScore = 15;
        MagicOrderData o2 = new MagicOrderData();
        o2.orderId = 2; o2.reqGid = 67240492; o2.reqLevel = 2; o2.rewardScore = 20;
        MagicOrderData o3 = new MagicOrderData();
        o3.orderId = 3; o3.reqGid = 67240491; o3.reqLevel = 3; o3.rewardScore = 35;
        st.orders.add(o1);
        st.orders.add(o2);
        st.orders.add(o3);

        st.handbook.clear();
        for (int gid : MAGIC_ITEM_GIDS) {
            int maxLv = magicMaxLevel(gid);
            for (int lv = 1; lv <= maxLv; lv++) {
                MagicHandbookData h = new MagicHandbookData();
                h.gid = gid;
                h.level = lv;
                h.unlocked = (lv == 1 && (gid == 67240491 || gid == 67240492));
                h.claimed = false;
                st.handbook.add(h);
            }
        }
    }

    private MagicWorkshopState loadOrCreateMagic(long userId, long actId) {
        long effActId = (actId > 0L) ? actId : DEFAULT_MAGIC_WORKSHOP_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT * FROM user_magic_workshop WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effActId });
        if (rows == null || rows.isEmpty()) {
            MagicWorkshopState st = new MagicWorkshopState();
            st.userId = userId;
            st.actId = effActId;
            initDefaultMagicState(st);
            jdbc().update(
                    "INSERT IGNORE INTO user_magic_workshop (user_id, act_id, stamina, stamina_mult, score, bp_level, bp_claimed_mask, score_claimed_mask, handbook_json, board_json, orders_json, mastery_lv, guide_done) " +
                    "VALUES (?, ?, 100, 1, 0, 1, 0, 0, ?, ?, ?, 0, 0)",
                    new Object[] {
                        userId, effActId,
                        JSON.toJSONString(st.handbook),
                        JSON.toJSONString(st.board),
                        JSON.toJSONString(st.orders)
                    });
            return st;
        }
        Map<String, Object> r = rows.get(0);
        MagicWorkshopState st = new MagicWorkshopState();
        st.userId = userId;
        st.actId = effActId;
        st.stamina = ((Number) r.get("stamina")).intValue();
        st.staminaMult = Math.max(1, ((Number) r.get("stamina_mult")).intValue());
        st.score = ((Number) r.get("score")).intValue();
        st.bpLevel = Math.max(1, ((Number) r.get("bp_level")).intValue());
        st.bpClaimedMask = ((Number) r.get("bp_claimed_mask")).intValue();
        st.scoreClaimedMask = ((Number) r.get("score_claimed_mask")).intValue();
        st.masteryLv = ((Number) r.get("mastery_lv")).intValue();
        st.guideDone = ((Number) r.get("guide_done")).intValue() != 0;

        List<MagicCellData> bList = JSON.parseArray((String) r.get("board_json"), MagicCellData.class);
        List<MagicOrderData> oList = JSON.parseArray((String) r.get("orders_json"), MagicOrderData.class);
        List<MagicHandbookData> hList = JSON.parseArray((String) r.get("handbook_json"), MagicHandbookData.class);
        if (bList == null || bList.size() != MAGIC_BOARD_SIZE || oList == null || hList == null) {
            initDefaultMagicState(st);
        } else {
            boolean migrated = false;
            for (MagicCellData c : bList) {
                int ng = migrateMagicGid(c.gid);
                if (ng != c.gid) { c.gid = ng; migrated = true; }
            }
            for (MagicOrderData o : oList) {
                int ng = migrateMagicGid(o.reqGid);
                if (ng != o.reqGid) { o.reqGid = ng; migrated = true; }
            }
            for (MagicHandbookData h : hList) {
                int ng = migrateMagicGid(h.gid);
                if (ng != h.gid) { h.gid = ng; migrated = true; }
            }
            // Ensure handbook covers full maxLevel (8/5/8/5) for all 4 official GIDs
            for (int gid : MAGIC_ITEM_GIDS) {
                int maxLv = magicMaxLevel(gid);
                for (int lv = 1; lv <= maxLv; lv++) {
                    boolean found = false;
                    for (MagicHandbookData h : hList) {
                        if (h.gid == gid && h.level == lv) { found = true; break; }
                    }
                    if (!found) {
                        MagicHandbookData nh = new MagicHandbookData();
                        nh.gid = gid;
                        nh.level = lv;
                        nh.unlocked = (lv == 1 && (gid == 67240491 || gid == 67240492));
                        nh.claimed = false;
                        hList.add(nh);
                        migrated = true;
                    }
                }
            }
            st.board = bList;
            st.orders = oList;
            st.handbook = hList;
            if (migrated) {
                saveMagic(st);
            }
        }
        return st;
    }

    private void saveMagic(MagicWorkshopState st) {
        jdbc().update(
                "UPDATE user_magic_workshop SET stamina = ?, stamina_mult = ?, score = ?, bp_level = ?, " +
                "bp_claimed_mask = ?, score_claimed_mask = ?, handbook_json = ?, board_json = ?, " +
                "orders_json = ?, mastery_lv = ?, guide_done = ? WHERE user_id = ? AND act_id = ?",
                new Object[] {
                    st.stamina,
                    st.staminaMult,
                    st.score,
                    st.bpLevel,
                    st.bpClaimedMask,
                    st.scoreClaimedMask,
                    JSON.toJSONString(st.handbook),
                    JSON.toJSONString(st.board),
                    JSON.toJSONString(st.orders),
                    st.masteryLv,
                    st.guideDone ? 1 : 0,
                    st.userId,
                    st.actId
                });
    }

    private void unlockHandbookItem(MagicWorkshopState st, int gid, int lvl) {
        for (MagicHandbookData h : st.handbook) {
            if (h.gid == gid && h.level == lvl) {
                h.unlocked = true;
                return;
            }
        }
    }

    private List<Reward> magicScoreTierRewards(int idx) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 50 + idx * 40));
        list.add(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, 2 + idx));
        return list;
    }

    private List<Reward> magicHandbookRewards(int lvl) {
        List<Reward> list = new ArrayList<Reward>();
        list.add(new Reward(GlobalType.freeMojo, 20 + lvl * 15));
        list.add(new Reward(GlobalType.food, 1500 * lvl));
        return list;
    }

    private MagicWorkshopResult buildMagicResult(MagicWorkshopState st, boolean ok, List<Reward> granted, String msg) {
        MagicWorkshopResult res = new MagicWorkshopResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.stamina = st.stamina;
        res.staminaMult = st.staminaMult;
        res.score = st.score;
        res.bpLevel = st.bpLevel;
        res.bpClaimedMask = st.bpClaimedMask;
        res.masteryLv = st.masteryLv;
        res.guideDone = st.guideDone;
        if (granted != null) res.grantedRewards.addAll(granted);

        int red = 0;
        for (MagicCellData c : st.board) {
            MagicBoardCellView cv = new MagicBoardCellView();
            cv.cell = c.cell;
            cv.gid = c.gid;
            cv.level = c.level;
            cv.name = (c.gid > 0) ? magicItemName(c.gid, c.level) : "空位";
            res.board.add(cv);
        }

        for (MagicOrderData o : st.orders) {
            boolean hasItem = false;
            if (!o.completed) {
                for (MagicCellData c : st.board) {
                    if (c.gid == o.reqGid && c.level == o.reqLevel) {
                        hasItem = true;
                        break;
                    }
                }
            }
            if (hasItem) red++;

            MagicOrderView ov = new MagicOrderView();
            ov.orderId = o.orderId;
            ov.reqGid = o.reqGid;
            ov.reqLevel = o.reqLevel;
            ov.rewardScore = o.rewardScore;
            ov.completed = o.completed;
            ov.canDeliver = !o.completed && hasItem;
            ov.rewards = Arrays.asList(
                    new Reward(GlobalType.freeMojo, 30 + o.reqLevel * 15),
                    new Reward(GlobalType.food, 2000 * o.reqLevel));
            ov.summary = formatRewardSummary(ov.rewards);
            res.orders.add(ov);
        }

        for (int i = 0; i < MAGIC_SCORE_THRESHOLDS.length; i++) {
            int th = MAGIC_SCORE_THRESHOLDS[i];
            boolean claimed = (st.scoreClaimedMask & (1 << i)) != 0;
            boolean canClaim = !claimed && st.score >= th;
            if (canClaim) red++;

            MagicScoreRewardView sv = new MagicScoreRewardView();
            sv.score = th;
            sv.threshold = th;
            sv.claimed = claimed;
            sv.canClaim = canClaim;
            sv.rewards = magicScoreTierRewards(i);
            sv.summary = formatRewardSummary(sv.rewards);
            res.scoreRewards.add(sv);
        }

        for (MagicHandbookData h : st.handbook) {
            boolean canClaim = h.unlocked && !h.claimed;
            if (canClaim) red++;

            MagicHandbookView hv = new MagicHandbookView();
            hv.gid = h.gid;
            hv.level = h.level;
            hv.name = magicItemName(h.gid, h.level);
            hv.unlocked = h.unlocked;
            hv.claimed = h.claimed;
            hv.canClaim = canClaim;
            hv.rewards = magicHandbookRewards(h.level);
            hv.summary = formatRewardSummary(hv.rewards);
            res.handbook.add(hv);
        }

        res.redCount = red;
        return res;
    }

    public MagicWorkshopResult queryMagicWorkshop(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            return buildMagicResult(st, true, null, "OK");
        }
    }

    public MagicWorkshopResult spawnMagicItem(UserInfo user, long actId) {
        return spawnMagicItem(user, actId, 0);
    }

    public MagicWorkshopResult spawnMagicItem(UserInfo user, long actId, int spawnType) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            if (st.stamina < st.staminaMult) {
                return buildMagicResult(st, false, null,
                        "工坊体力不足（当前 " + st.stamina + "，需要 " + st.staminaMult + "）");
            }
            MagicCellData empty = null;
            for (MagicCellData c : st.board) {
                if (c.gid == 0) { empty = c; break; }
            }
            if (empty == null) {
                return buildMagicResult(st, false, null, "棋盘已满，请先合成或交付订单");
            }

            int spawnGid;
            if (spawnType == 1) {
                spawnGid = (st.stamina % 2 == 0) ? 67240491 : 67240492;
            } else if (spawnType == 2) {
                spawnGid = (st.stamina % 2 == 0) ? 67240493 : 67240494;
            } else {
                // Pick a level-1 item favoring an active uncompleted order's gid
                spawnGid = 67240491;
                for (MagicOrderData o : st.orders) {
                    if (!o.completed) {
                        spawnGid = o.reqGid;
                        break;
                    }
                }
            }
            st.stamina -= st.staminaMult;
            empty.gid = spawnGid;
            empty.level = 1;
            unlockHandbookItem(st, empty.gid, empty.level);
            saveMagic(st);

            LoggerService.info("[Stage2Gameplay] MagicSpawn uid={} cell={} gid={} lv={}",
                    user.getId(), empty.cell, empty.gid, empty.level);
            MagicWorkshopResult res = buildMagicResult(st, true, null,
                    "调配生成 " + magicItemName(empty.gid, empty.level) + "（消耗体力 " + st.staminaMult + "）");
            res.lastOpCell = empty.cell;
            res.lastOpBeforeGid = 0;
            res.lastOpBeforeLevel = 0;
            res.lastOpAfterGid = empty.gid;
            res.lastOpAfterLevel = empty.level;
            return res;
        }
    }

    public MagicWorkshopResult moveOrMergeMagicCells(UserInfo user, long actId, int fromCell, int toCell) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            if (fromCell < 0 || fromCell >= MAGIC_BOARD_SIZE || toCell < 0 || toCell >= MAGIC_BOARD_SIZE) {
                return buildMagicResult(st, false, null, "非法的格子索引 from=" + fromCell + " to=" + toCell);
            }
            if (fromCell == toCell) {
                return buildMagicResult(st, true, null, "OK");
            }
            MagicCellData a = st.board.get(fromCell);
            MagicCellData b = st.board.get(toCell);
            if (a.gid == 0) {
                return buildMagicResult(st, false, null, "起始格子为空");
            }
            if (b.gid == 0) {
                b.gid = a.gid;
                b.level = a.level;
                a.gid = 0;
                a.level = 0;
                saveMagic(st);
                return buildMagicResult(st, true, null, "已移动物品");
            }
            if (a.gid == b.gid && a.level == b.level) {
                int maxLv = magicMaxLevel(b.gid);
                if (b.level >= maxLv) {
                    return buildMagicResult(st, false, null, "已达到最高合成等级 Lv." + maxLv);
                }
                b.level += 1;
                a.gid = 0;
                a.level = 0;
                st.score += b.level * 5;
                st.bpLevel = Math.max(st.bpLevel, Math.min(10, 1 + st.score / 20));
                unlockHandbookItem(st, b.gid, b.level);
                saveMagic(st);
                return buildMagicResult(st, true, null,
                        "合成成功！获得 " + magicItemName(b.gid, b.level) + "，积分 +" + (b.level * 5));
            }
            int tmpGid = a.gid;
            int tmpLv = a.level;
            a.gid = b.gid;
            a.level = b.level;
            b.gid = tmpGid;
            b.level = tmpLv;
            saveMagic(st);
            return buildMagicResult(st, true, null, "已交换位置");
        }
    }

    public MagicWorkshopResult deleteMagicCell(UserInfo user, long actId, int cellIdx) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            if (cellIdx < 0 || cellIdx >= MAGIC_BOARD_SIZE) {
                return buildMagicResult(st, false, null, "非法的格子索引 cell=" + cellIdx);
            }
            MagicCellData c = st.board.get(cellIdx);
            if (c.gid == 0) {
                return buildMagicResult(st, false, null, "该格子为空");
            }
            int prevGid = c.gid;
            int prevLv = c.level;
            c.gid = 0;
            c.level = 0;
            saveMagic(st);
            MagicWorkshopResult res = buildMagicResult(st, true, null, "已移除物品");
            res.lastOpCell = cellIdx;
            res.lastOpBeforeGid = prevGid;
            res.lastOpBeforeLevel = prevLv;
            res.lastOpAfterGid = 0;
            res.lastOpAfterLevel = 0;
            return res;
        }
    }

    public MagicWorkshopResult mergeMagicCells(UserInfo user, long actId, int fromCell, int toCell) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            if (fromCell < 0 || fromCell >= MAGIC_BOARD_SIZE || toCell < 0 || toCell >= MAGIC_BOARD_SIZE) {
                return buildMagicResult(st, false, null, "非法的格子索引 from=" + fromCell + " to=" + toCell);
            }
            if (fromCell == toCell) {
                return buildMagicResult(st, false, null, "不能与自身格子合并");
            }
            MagicCellData a = st.board.get(fromCell);
            MagicCellData b = st.board.get(toCell);
            if (a.gid == 0 || b.gid == 0) {
                return buildMagicResult(st, false, null, "空格子无法合成");
            }
            if (a.gid != b.gid || a.level != b.level) {
                return buildMagicResult(st, false, null,
                        "合成失败：物品类型或等级不匹配 (" + a.gid + " Lv." + a.level + " vs " + b.gid + " Lv." + b.level + ")");
            }
            int maxLv = magicMaxLevel(b.gid);
            if (b.level >= maxLv) {
                return buildMagicResult(st, false, null, "已达到最高合成等级 Lv." + maxLv);
            }

            b.level += 1;
            a.gid = 0;
            a.level = 0;
            st.score += b.level * 5;
            st.bpLevel = Math.max(st.bpLevel, Math.min(10, 1 + st.score / 20));
            unlockHandbookItem(st, b.gid, b.level);
            saveMagic(st);

            LoggerService.info("[Stage2Gameplay] MagicMerge uid={} {}->{} result={}:Lv{}",
                    user.getId(), fromCell, toCell, b.gid, b.level);
            return buildMagicResult(st, true, null,
                    "合成成功！获得 " + magicItemName(b.gid, b.level) + "，积分 +" + (b.level * 5));
        }
    }

    public MagicWorkshopResult deliverMagicOrder(UserInfo user, long actId, int orderId) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            MagicOrderData target = null;
            int maxId = 0;
            for (MagicOrderData o : st.orders) {
                if (o.orderId > maxId) maxId = o.orderId;
                if (o.orderId == orderId) target = o;
            }
            if (target == null) {
                return buildMagicResult(st, false, null, "不存在的订单 orderId=" + orderId);
            }
            if (target.completed) {
                return buildMagicResult(st, false, null, "订单 #" + orderId + " 已交付");
            }
            MagicCellData matchCell = null;
            for (MagicCellData c : st.board) {
                if (c.gid == target.reqGid && c.level == target.reqLevel) {
                    matchCell = c;
                    break;
                }
            }
            if (matchCell == null) {
                return buildMagicResult(st, false, null,
                        "棋盘缺少订单所需物品：" + magicItemName(target.reqGid, target.reqLevel));
            }

            List<Reward> rewards = Arrays.asList(
                    new Reward(GlobalType.freeMojo, 30 + target.reqLevel * 15),
                    new Reward(GlobalType.food, 2000 * target.reqLevel));
            RewardService.getInstance().giveRewards(user, rewards);

            int prevGid = matchCell.gid;
            int prevLv = matchCell.level;
            int matchedIdx = matchCell.cell;
            matchCell.gid = 0;
            matchCell.level = 0;
            target.completed = true;
            st.score += target.rewardScore;
            st.bpLevel = Math.max(st.bpLevel, Math.min(10, 1 + st.score / 20));
            st.masteryLv += 1;

            // Keep fresh orders available when completed count grows
            if (st.orders.size() < 6) {
                MagicOrderData nextOrder = new MagicOrderData();
                nextOrder.orderId = maxId + 1;
                nextOrder.reqGid = MAGIC_ITEM_GIDS[nextOrder.orderId % MAGIC_ITEM_GIDS.length];
                nextOrder.reqLevel = 2 + (nextOrder.orderId % 2);
                nextOrder.rewardScore = 15 + nextOrder.reqLevel * 5;
                st.orders.add(nextOrder);
            }

            saveMagic(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] MagicDeliver uid={} orderId={} masteryLv={}",
                    user.getId(), orderId, st.masteryLv);
            MagicWorkshopResult res = buildMagicResult(st, true, rewards,
                    "交付订单 #" + orderId + " 成功！积分 +" + target.rewardScore + ", 工坊专精 Lv." + st.masteryLv);
            res.lastOpCell = matchedIdx;
            res.lastOpBeforeGid = prevGid;
            res.lastOpBeforeLevel = prevLv;
            res.lastOpAfterGid = 0;
            res.lastOpAfterLevel = 0;
            return res;
        }
    }

    public MagicWorkshopResult adjustMagicStamina(UserInfo user, long actId, int cost) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            if (cost >= 1 && cost <= 5) {
                st.staminaMult = cost;
                saveMagic(st);
                return buildMagicResult(st, true, null, "调配体力倍率已调整为 x" + cost);
            }
            if (cost == 0 || (cost >= 10 && cost <= 100)) {
                int refill = (cost >= 10) ? cost : 50;
                if (user.getMojoAndFreeMojo() < 30) {
                    return buildMagicResult(st, false, null, "金币不足，需要 30");
                }
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), 30);
                st.stamina += refill;
                saveMagic(st);
                return buildMagicResult(st, true, null, "补充体力 +" + refill + "（当前 " + st.stamina + "）");
            }
            return buildMagicResult(st, false, null, "非法的体力参数 cost=" + cost);
        }
    }

    public MagicWorkshopResult useMagicStaminaItem(UserInfo user, int gid, int level, int count) {
        return useMagicStaminaItem(user, 0L, gid, level, count);
    }

    public MagicWorkshopResult useMagicStaminaItem(UserInfo user, long actId, int gid, int level, int count) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            if (count <= 0 || count > 99) {
                return buildMagicResult(st, false, null, "非法的体力道具数量 count=" + count);
            }
            if (gid == GlobalType.mojo.id() || (gid != ITEM_MAGIC_STAMINA_SMALL
                    && gid != ITEM_MAGIC_STAMINA_VAL && gid != ITEM_MAGIC_STAMINA_LARGE)) {
                return buildMagicResult(st, false, null, "非法的魔法工坊体力道具 gid=" + gid);
            }
            int itemLv = Math.max(0, level);
            int owned = 0;
            try {
                if (ItemService.instance != null) {
                    ItemInfo info = ItemService.instance.getItem(user.getId(), gid, itemLv);
                    if (info != null && info.getCount() > 0) {
                        owned = info.getCount();
                    }
                }
            } catch (Exception ignored) {
            }
            if (owned < count) {
                return buildMagicResult(st, false, null,
                        rewardDisplayName(gid) + " 数量不足（需要 " + count + "，当前 " + owned + "）");
            }
            RewardService.getInstance().pay(user, gid, count, itemLv);

            int unitStamina = (gid == ITEM_MAGIC_STAMINA_LARGE) ? 50
                    : (gid == ITEM_MAGIC_STAMINA_SMALL ? 20 : 10);
            try {
                ItemLevelConf lvConf = ItemConfManager.getInstance().getItemLevelConf(gid, itemLv);
                if (lvConf != null && lvConf.getEffectValue1() > 0) {
                    unitStamina = lvConf.getEffectValue1();
                }
            } catch (Exception ignored) {
            }
            int addStamina = unitStamina * count;
            st.stamina += addStamina;
            saveMagic(st);

            LoggerService.info("[Stage2Gameplay] MagicUseStaminaItem uid={} gid={} lv={} cnt={} addStamina={}",
                    user.getId(), gid, itemLv, count, addStamina);
            return buildMagicResult(st, true, null,
                    "使用 " + rewardDisplayName(gid) + " x" + count + "，恢复体力 +" + addStamina + "（当前 " + st.stamina + "）");
        }
    }

    public MagicWorkshopResult claimMagicHandbook(UserInfo user, long actId, int gid, int lvl) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            MagicHandbookData target = null;
            for (MagicHandbookData h : st.handbook) {
                if (h.gid == gid && h.level == lvl) {
                    target = h;
                    break;
                }
            }
            if (target == null) {
                return buildMagicResult(st, false, null, "不存在的图鉴条目 gid=" + gid + " lvl=" + lvl);
            }
            if (!target.unlocked) {
                return buildMagicResult(st, false, null, magicItemName(gid, lvl) + " 尚未解锁");
            }
            if (target.claimed) {
                return buildMagicResult(st, false, null, magicItemName(gid, lvl) + " 图鉴奖励已领取");
            }

            List<Reward> rewards = magicHandbookRewards(lvl);
            RewardService.getInstance().giveRewards(user, rewards);

            target.claimed = true;
            st.masteryLv += 1;
            saveMagic(st);
            CityService.instance.refreshUserEffects(user);

            LoggerService.info("[Stage2Gameplay] MagicHandbook uid={} gid={} lvl={} mastery={}",
                    user.getId(), gid, lvl, st.masteryLv);
            return buildMagicResult(st, true, rewards,
                    "领取图鉴 " + magicItemName(gid, lvl) + " 奖励！工坊专精 Lv." + st.masteryLv);
        }
    }

    public MagicWorkshopResult claimMagicScoreReward(UserInfo user, long actId, int score) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            int idx = -1;
            for (int i = 0; i < MAGIC_SCORE_THRESHOLDS.length; i++) {
                if (MAGIC_SCORE_THRESHOLDS[i] == score) { idx = i; break; }
            }
            if (idx < 0) {
                return buildMagicResult(st, false, null, "无效的积分档位 score=" + score);
            }
            if ((st.scoreClaimedMask & (1 << idx)) != 0) {
                return buildMagicResult(st, false, null, "积分档位 " + score + " 已领取");
            }
            if (st.score < score) {
                return buildMagicResult(st, false, null,
                        "工坊积分不足（当前 " + st.score + "，需要 " + score + "）");
            }
            List<Reward> rewards = magicScoreTierRewards(idx);
            RewardService.getInstance().giveRewards(user, rewards);

            st.scoreClaimedMask |= (1 << idx);
            saveMagic(st);

            LoggerService.info("[Stage2Gameplay] MagicScoreReward uid={} score={}", user.getId(), score);
            return buildMagicResult(st, true, rewards,
                    "领取工坊积分 " + score + " 档奖励！获得 " + formatRewardSummary(rewards));
        }
    }

    public MagicWorkshopResult operateMagicBp(UserInfo user, long actId, int opType, int target) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            if (opType == 0) {
                return buildMagicResult(st, true, null, "OK");
            }
            if (opType == 1) {
                if (target < 1 || target > 10) {
                    return buildMagicResult(st, false, null, "非法的 BP 等级 target=" + target);
                }
                if (st.bpLevel < target) {
                    return buildMagicResult(st, false, null,
                            "BP 等级不足（当前 Lv." + st.bpLevel + "，需要 Lv." + target + "）");
                }
                if ((st.bpClaimedMask & (1 << (target - 1))) != 0) {
                    return buildMagicResult(st, false, null, "BP Lv." + target + " 奖励已领取");
                }
                List<Reward> rewards = Arrays.asList(
                        new Reward(GlobalType.freeMojo, 40 + target * 20),
                        new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 1));
                RewardService.getInstance().giveRewards(user, rewards);

                st.bpClaimedMask |= (1 << (target - 1));
                saveMagic(st);
                return buildMagicResult(st, true, rewards,
                        "领取魔法战令 Lv." + target + " 奖励！获得 " + formatRewardSummary(rewards));
            }
            if (opType == 2) {
                if (st.bpLevel >= 10) {
                    return buildMagicResult(st, false, null, "魔法战令已达最高等级 Lv.10");
                }
                if (user.getMojoAndFreeMojo() < 80) {
                    return buildMagicResult(st, false, null, "金币不足，需要 80");
                }
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), 80);
                st.bpLevel += 1;
                saveMagic(st);
                return buildMagicResult(st, true, null, "魔法战令升至 Lv." + st.bpLevel);
            }
            return buildMagicResult(st, false, null, "非法的 BP opType=" + opType);
        }
    }

    public MagicWorkshopResult skipMagicGuide(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            MagicWorkshopState st = loadOrCreateMagic(user.getId(), actId);
            st.guideDone = true;
            saveMagic(st);
            return buildMagicResult(st, true, null, "已完成魔法工坊引导");
        }
    }

    // ==================== Attribute Aggregation (CityService Integration) ====================

    /**
     * Computes all Stage 2 (Batch 3 P1) attribute bonuses for CityService.getUserEffectMapBySource().
     * Uses ONLY valid TechEffectType IDs verified in TechEffectType.java:
     *   - battleAtt (50397254)
     *   - battleDef (50397279)
     *   - battleHp (50397255)
     *   - WarPlaneAttack (50397462)
     *   - WarPlaneDefence (50397463)
     *   - WarPlaneHp (50397464)
     */
    public Map<Integer, Integer> getStage2Effects(UserInfo user) {
        Map<Integer, Integer> effects = new LinkedHashMap<Integer, Integer>();
        if (user == null || user.getId() <= 0L) {
            return effects;
        }
        long uid = user.getId();
        int battleAtt = 0;
        int battleDef = 0;
        int battleHp = 0;
        int wpAtt = 0;
        int wpDef = 0;
        int wpHp = 0;

        try {
            // 1. Collection bonuses
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> colRows = jdbc().queryForList(
                    "SELECT stars_json, active_skins_json FROM user_collection WHERE user_id = ?",
                    new Object[] { uid });
            if (colRows != null && !colRows.isEmpty()) {
                Map<Integer, Integer> stars = new LinkedHashMap<Integer, Integer>();
                Map<Integer, Integer> skins = new LinkedHashMap<Integer, Integer>();
                parseIntMap((String) colRows.get(0).get("stars_json"), stars);
                parseIntMap((String) colRows.get(0).get("active_skins_json"), skins);
                for (CollectionDef d : collectionDefs) {
                    int s = stars.getOrDefault(d.gid, 0);
                    if (s > 0) {
                        battleAtt += s * d.attPerStar;
                        battleDef += s * d.defPerStar;
                        battleHp += s * d.hpPerStar;
                    }
                }
                for (Map.Entry<Integer, Integer> e : skins.entrySet()) {
                    battleAtt += 15;
                    battleDef += 8;
                    battleHp += 30;
                    if (e.getValue() != null && e.getValue().intValue() != 0) {
                        battleAtt += 10;
                    }
                }
            }

            // 2. Warplane Wingman bonuses
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> wpRows = jdbc().queryForList(
                    "SELECT equip_levels_json, skill_levels_json, wingman_slots_json FROM user_warplane_wingman WHERE user_id = ?",
                    new Object[] { uid });
            if (wpRows != null && !wpRows.isEmpty()) {
                Map<Integer, Integer> eqLvs = new LinkedHashMap<Integer, Integer>();
                Map<Integer, Integer> skLvs = new LinkedHashMap<Integer, Integer>();
                Map<Integer, Integer> slots = new LinkedHashMap<Integer, Integer>();
                parseIntMap((String) wpRows.get(0).get("equip_levels_json"), eqLvs);
                parseIntMap((String) wpRows.get(0).get("skill_levels_json"), skLvs);
                parseIntMap((String) wpRows.get(0).get("wingman_slots_json"), slots);

                for (WarplaneEquipDef ed : warplaneEquipDefs) {
                    int lv = eqLvs.getOrDefault(ed.equipId, 0);
                    if (lv > 0) {
                        boolean slotted = false;
                        for (int s = 1; s <= 3; s++) {
                            if (slots.getOrDefault(s, 0) == ed.equipId) { slotted = true; break; }
                        }
                        int mult = slotted ? 2 : 1;
                        wpAtt += lv * 10 * mult;
                        wpDef += lv * 6 * mult;
                        wpHp += lv * 20 * mult;
                    }
                }
                for (WarplaneSkillDef sd : warplaneSkillDefs) {
                    int lv = skLvs.getOrDefault(sd.skillGid, 0);
                    if (lv > 0) {
                        wpAtt += lv * 15;
                        wpDef += lv * 10;
                        wpHp += lv * 30;
                    }
                }
            }

            // 3. Hero Bonds bonuses
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> hbRows = jdbc().queryForList(
                    "SELECT bonds_json FROM user_hero_bonds WHERE user_id = ? AND act_id = ?",
                    new Object[] { uid, DEFAULT_HERO_BONDS_ACT_ID });
            if (hbRows != null && !hbRows.isEmpty()) {
                Map<Integer, Integer> bStars = new LinkedHashMap<Integer, Integer>();
                parseIntMap((String) hbRows.get(0).get("bonds_json"), bStars);
                for (HeroBondDef bd : heroBondDefs) {
                    int s = bStars.getOrDefault(bd.bondId, 0);
                    if (s > 0) {
                        battleAtt += s * bd.attPerStar;
                        battleDef += s * 8;
                        battleHp += s * bd.hpPerStar;
                    }
                }
            }

            // 4. Adjutant Lottery mastery bonuses
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> adjRows = jdbc().queryForList(
                    "SELECT mastery_level FROM user_adjutant_lottery WHERE user_id = ? AND act_id = ?",
                    new Object[] { uid, DEFAULT_ADJUTANT_LOTTERY_ACT_ID });
            if (adjRows != null && !adjRows.isEmpty()) {
                int mLv = ((Number) adjRows.get(0).get("mastery_level")).intValue();
                if (mLv > 0) {
                    battleAtt += mLv * 3;
                    battleDef += mLv * 2;
                    battleHp += mLv * 8;
                }
            }

            // 5. Magic Workshop mastery bonuses
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> mwRows = jdbc().queryForList(
                    "SELECT mastery_lv FROM user_magic_workshop WHERE user_id = ? AND act_id = ?",
                    new Object[] { uid, DEFAULT_MAGIC_WORKSHOP_ACT_ID });
            if (mwRows != null && !mwRows.isEmpty()) {
                int mLv = ((Number) mwRows.get(0).get("mastery_lv")).intValue();
                if (mLv > 0) {
                    battleAtt += mLv * 12;
                    battleDef += mLv * 6;
                    battleHp += mLv * 30;
                }
            }
        } catch (Exception e) {
            LoggerService.error("[Stage2Gameplay] getStage2Effects error uid=" + uid, e);
        }

        if (battleAtt > 0) effects.put(TechEffectType.battleAtt.id(), battleAtt);
        if (battleDef > 0) effects.put(TechEffectType.battleDef.id(), battleDef);
        if (battleHp > 0) effects.put(TechEffectType.battleHp.id(), battleHp);
        if (wpAtt > 0) effects.put(TechEffectType.WarPlaneAttack.id(), wpAtt);
        if (wpDef > 0) effects.put(TechEffectType.WarPlaneDefence.id(), wpDef);
        if (wpHp > 0) effects.put(TechEffectType.WarPlaneHp.id(), wpHp);
        return effects;
    }

    public Map<String, Object> buildEffectBonus(UserInfo user) {
        Map<Integer, Integer> s2 = getStage2Effects(user);
        Map<Integer, Integer> totalMap = CityService.instance.getUserEffectMapNew(user);

        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("attBonus", s2.getOrDefault(TechEffectType.battleAtt.id(), 0));
        m.put("defBonus", s2.getOrDefault(TechEffectType.battleDef.id(), 0));
        m.put("hpBonus", s2.getOrDefault(TechEffectType.battleHp.id(), 0));
        m.put("warplaneAttBonus", s2.getOrDefault(TechEffectType.WarPlaneAttack.id(), 0));
        m.put("warplaneDefBonus", s2.getOrDefault(TechEffectType.WarPlaneDefence.id(), 0));
        m.put("warplaneHpBonus", s2.getOrDefault(TechEffectType.WarPlaneHp.id(), 0));
        m.put("totalBattleAtt", totalMap.getOrDefault(TechEffectType.battleAtt.id(), 0));
        m.put("totalBattleDef", totalMap.getOrDefault(TechEffectType.battleDef.id(), 0));
        m.put("totalBattleHp", totalMap.getOrDefault(TechEffectType.battleHp.id(), 0));
        m.put("totalWarplaneAtt", totalMap.getOrDefault(TechEffectType.WarPlaneAttack.id(), 0));
        m.put("totalWarplaneDef", totalMap.getOrDefault(TechEffectType.WarPlaneDefence.id(), 0));
        m.put("totalWarplaneHp", totalMap.getOrDefault(TechEffectType.WarPlaneHp.id(), 0));
        return m;
    }

    // ==================== EntryHub Red-Dot Merge ====================

    public Map<String, Object> buildStage2RedCounts(UserInfo user, CollectionResult col, WarplaneResult wp,
            HeroBondsResult hb, AdjutantLotteryResult adj, MagicWorkshopResult mw) {
        CollectionResult effCol = (col != null) ? col : queryCollection(user);
        WarplaneResult effWp = (wp != null) ? wp : queryWarplane(user);
        HeroBondsResult effHb = (hb != null) ? hb : queryHeroBonds(user, 0L);
        AdjutantLotteryResult effAdj = (adj != null) ? adj : queryAdjutantLottery(user, 0L);
        MagicWorkshopResult effMw = (mw != null) ? mw : queryMagicWorkshop(user, 0L);

        Map<String, Object> m = new LinkedHashMap<String, Object>();
        int total = effCol.redCount + effWp.redCount + effHb.redCount + effAdj.redCount + effMw.redCount;
        m.put("redStage2", total);
        m.put("redCollection", effCol.redCount);
        m.put("redWarplane", effWp.redCount);
        m.put("redHeroBonds", effHb.redCount);
        m.put("redAdjutant", effAdj.redCount);
        m.put("redMagicWorkshop", effMw.redCount);
        return m;
    }

    // ==================== JSON Serialization Packs ====================

    public Map<String, Object> packCollection(CollectionResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("recruitCount", r.recruitCount);
        m.put("wishGid", r.wishGid);
        m.put("wishProgress", r.wishProgress);
        m.put("freeAvailable", r.freeAvailable);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> ilist = new ArrayList<Map<String, Object>>();
        for (CollectionItemView iv : r.items) {
            Map<String, Object> im = new LinkedHashMap<String, Object>();
            im.put("gid", iv.gid);
            im.put("name", iv.name);
            im.put("owned", iv.owned);
            im.put("count", iv.count);
            im.put("star", iv.star);
            im.put("maxStar", iv.maxStar);
            im.put("canStarUp", iv.canStarUp);
            im.put("attBonus", iv.attBonus);
            im.put("defBonus", iv.defBonus);
            im.put("hpBonus", iv.hpBonus);
            ilist.add(im);
        }
        m.put("items", ilist);

        List<Map<String, Object>> wlist = new ArrayList<Map<String, Object>>();
        for (CollectionWishTierView wv : r.wishTiers) {
            Map<String, Object> wm = new LinkedHashMap<String, Object>();
            wm.put("gid", wv.gid);
            wm.put("name", wv.name);
            wm.put("progress", wv.progress);
            wm.put("target", wv.target);
            wm.put("claimed", wv.claimed);
            wm.put("canClaim", wv.canClaim);
            wm.put("summary", wv.summary);
            wlist.add(wm);
        }
        m.put("wishTiers", wlist);

        List<Map<String, Object>> slist = new ArrayList<Map<String, Object>>();
        for (CollectionSkinView sv : r.skins) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("gid", sv.gid);
            sm.put("name", sv.name);
            sm.put("unlocked", sv.unlocked);
            sm.put("equipped", sv.equipped);
            sm.put("inBattle", sv.inBattle);
            slist.add(sm);
        }
        m.put("skins", slist);
        return m;
    }

    public Map<String, Object> packWarplane(WarplaneResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("wingmanPower", r.wingmanPower);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> elist = new ArrayList<Map<String, Object>>();
        for (WarplaneEquipView ev : r.equips) {
            Map<String, Object> em = new LinkedHashMap<String, Object>();
            em.put("equipId", ev.equipId);
            em.put("name", ev.name);
            em.put("level", ev.level);
            em.put("maxLevel", ev.maxLevel);
            em.put("costMojo", ev.costMojo);
            em.put("powerAdd", ev.powerAdd);
            em.put("equippedSlot", ev.equippedSlot);
            elist.add(em);
        }
        m.put("equips", elist);

        List<Map<String, Object>> sklist = new ArrayList<Map<String, Object>>();
        for (WarplaneSkillView sv : r.skills) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("skillGid", sv.skillGid);
            sm.put("equipId", sv.equipId);
            sm.put("name", sv.name);
            sm.put("level", sv.level);
            sm.put("maxLevel", sv.maxLevel);
            sm.put("unlockEquipLv", sv.unlockEquipLv);
            sm.put("costMojo", sv.costMojo);
            sm.put("unlocked", sv.unlocked);
            sklist.add(sm);
        }
        m.put("skills", sklist);

        List<Map<String, Object>> slist = new ArrayList<Map<String, Object>>();
        for (WarplaneSlotView slv : r.slots) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("slot", slv.slot);
            sm.put("equipId", slv.equipId);
            sm.put("equipName", slv.equipName);
            sm.put("level", slv.level);
            slist.add(sm);
        }
        m.put("slots", slist);
        return m;
    }

    public Map<String, Object> packHeroBonds(HeroBondsResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("totalStars", r.totalStars);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> blist = new ArrayList<Map<String, Object>>();
        for (HeroBondView bv : r.bonds) {
            Map<String, Object> bm = new LinkedHashMap<String, Object>();
            bm.put("bondId", bv.bondId);
            bm.put("name", bv.name);
            bm.put("activated", bv.activated);
            bm.put("star", bv.star);
            bm.put("maxStar", bv.maxStar);
            bm.put("costMojo", bv.costMojo);
            bm.put("attBonus", bv.attBonus);
            bm.put("hpBonus", bv.hpBonus);
            bm.put("rewardClaimed", bv.rewardClaimed);
            bm.put("canClaimReward", bv.canClaimReward);
            bm.put("summary", bv.summary);
            blist.add(bm);
        }
        m.put("bonds", blist);
        return m;
    }

    public Map<String, Object> packAdjutantLottery(AdjutantLotteryResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("coinCount", r.coinCount);
        m.put("freeCoinCount", r.freeCoinCount);
        m.put("drawCount", r.drawCount);
        m.put("masteryLevel", r.masteryLevel);
        m.put("drawCostMojo", r.drawCostMojo);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> stlist = new ArrayList<Map<String, Object>>();
        for (AdjutantStageView sv : r.stages) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("stage", sv.stage);
            sm.put("threshold", sv.threshold);
            sm.put("claimed", sv.claimed);
            sm.put("canClaim", sv.canClaim);
            sm.put("summary", sv.summary);
            stlist.add(sm);
        }
        m.put("stages", stlist);

        List<Map<String, Object>> shlist = new ArrayList<Map<String, Object>>();
        for (AdjutantShardView sh : r.shards) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("gid", sh.gid);
            sm.put("name", sh.name);
            sm.put("count", sh.count);
            shlist.add(sm);
        }
        m.put("shards", shlist);

        List<Map<String, Object>> rklist = new ArrayList<Map<String, Object>>();
        for (AdjutantRankRow rr : r.ranks) {
            Map<String, Object> rm = new LinkedHashMap<String, Object>();
            rm.put("rank", rr.rank);
            rm.put("uid", rr.uid);
            rm.put("name", rr.name);
            rm.put("score", rr.score);
            rklist.add(rm);
        }
        m.put("ranks", rklist);
        return m;
    }

    public Map<String, Object> packMagicWorkshop(MagicWorkshopResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("stamina", r.stamina);
        m.put("staminaMult", r.staminaMult);
        m.put("score", r.score);
        m.put("bpLevel", r.bpLevel);
        m.put("masteryLv", r.masteryLv);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> blist = new ArrayList<Map<String, Object>>();
        for (MagicBoardCellView cv : r.board) {
            Map<String, Object> cm = new LinkedHashMap<String, Object>();
            cm.put("cell", cv.cell);
            cm.put("gid", cv.gid);
            cm.put("level", cv.level);
            cm.put("name", cv.name);
            blist.add(cm);
        }
        m.put("board", blist);

        List<Map<String, Object>> olist = new ArrayList<Map<String, Object>>();
        for (MagicOrderView ov : r.orders) {
            Map<String, Object> om = new LinkedHashMap<String, Object>();
            om.put("orderId", ov.orderId);
            om.put("reqGid", ov.reqGid);
            om.put("reqLevel", ov.reqLevel);
            om.put("rewardScore", ov.rewardScore);
            om.put("completed", ov.completed);
            om.put("canDeliver", ov.canDeliver);
            om.put("summary", ov.summary);
            olist.add(om);
        }
        m.put("orders", olist);

        List<Map<String, Object>> srlist = new ArrayList<Map<String, Object>>();
        for (MagicScoreRewardView sv : r.scoreRewards) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("score", sv.score);
            sm.put("threshold", sv.threshold);
            sm.put("claimed", sv.claimed);
            sm.put("canClaim", sv.canClaim);
            sm.put("summary", sv.summary);
            srlist.add(sm);
        }
        m.put("scoreRewards", srlist);

        List<Map<String, Object>> hlist = new ArrayList<Map<String, Object>>();
        for (MagicHandbookView hv : r.handbook) {
            Map<String, Object> hm = new LinkedHashMap<String, Object>();
            hm.put("gid", hv.gid);
            hm.put("level", hv.level);
            hm.put("name", hv.name);
            hm.put("unlocked", hv.unlocked);
            hm.put("claimed", hv.claimed);
            hm.put("canClaim", hv.canClaim);
            hm.put("summary", hv.summary);
            hlist.add(hm);
        }
        m.put("handbook", hlist);
        return m;
    }
}
