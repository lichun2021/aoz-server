package com.camelgames.doomsdayserver.gameplay13885;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Stage 3 (Batch 3 P2) Gameplay Service.
 * Single source of truth shared by:
 *   - Official MessagePack/HTTP RPC Handler (Batch3P2Handler)
 *   - HybridCLR JSON Bridge Servlet (Gameplay13885Servlet)
 *
 * Modules:
 *  11. actsheep             (ThreeTiles / Sheep Game,     970100-03, 970105-08, 971009-10)
 *  12. actpinballmachine    (Pinball & CommExchange,      970610-970619)
 *  13. digores / dt         (DigMaster & TreasureDigging, 970001-07, 930200-04, 930210)
 *  14. tlous                (TLOUS / Challenge / GLevel,  940070-73, 940080-84, 940090-93)
 *
 * Strict D2 Transaction Order & Anti-Cheat Validation:
 *   - Per-user lock Batch2GameplayService.instance.lockFor(uid) strictly outside RequestContext.
 *   - Validate bounds, daily limits, sequential unlocks, active stage/mode, anti-re-dig,
 *     3-match slot elimination, shop stock, and bitmask anti-dup BEFORE RewardService.
 *   - Execute RewardService.pay() / giveRewards() BEFORE mutating business tables.
 */
public class Stage3GameplayService {

    public static final Stage3GameplayService instance = new Stage3GameplayService();

    public static final long DEFAULT_SHEEP_ACT_ID = 9701001L;
    public static final long DEFAULT_PINBALL_ACT_ID = 9706101L;
    public static final long DEFAULT_DIG_ACT_ID = 9700001L;

    public static final int ITEM_SHEEP_POP = 67240449;
    public static final int ITEM_SHEEP_UNDO = 67240450;
    public static final int ITEM_SHEEP_SHUFFLE = 67240451;
    public static final int ITEM_PINBALL_BALL = 67502365;
    public static final int ITEM_PINBALL_SCORE = 67502366;
    public static final int ITEM_DIG_AXE = 67502357;
    public static final int ITEM_DIG_NORMAL_SHOVEL = 67240415;

    public static final int SHEEP_MAX_POWER = 20;
    public static final int SHEEP_MAX_DAILY_ATTEMPTS = 10;
    public static final int SHEEP_BUY_POWER_COST_MOJO = 50;
    public static final int SHEEP_BUY_POWER_GAIN = 5;
    public static final int SHEEP_USE_ITEM_COST_MOJO = 20;
    public static final int SHEEP_SLOT_CAPACITY = 7;

    public static final int PINBALL_DRAW_COST_MOJO = 50;
    public static final int PINBALL_BP_UNLOCK_COST_MOJO = 300;
    public static final int[] PINBALL_TIMES_THRESHOLDS = new int[] { 5, 15, 30, 50, 100 };

    public static final int DIG_COST_MOJO = 30;
    public static final int DIG_BP_UNLOCK_COST_MOJO = 300;
    public static final int DIG_GRID_SIZE = 6;
    public static final int DT_GRID_CELLS = 16;

    public static final int TLOUS_MAX_DAILY_ATTEMPTS = 9999;

    // ==================== Config Models ====================

    public static class SheepLevelDef {
        public int levelId;
        public String name;
        public int pairCount;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class SheepQuestDef {
        public int taskId;
        public String name;
        public int target;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ThresholdRewardDef {
        public int key;
        public String name;
        public int threshold;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class PinballShopDef {
        public int id;
        public String name;
        public int costScore;
        public int maxStock;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class TlousStageDef {
        public int stage;
        public String name;
        public int groupId;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class TlousGroupDef {
        public int groupId;
        public String name;
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    private final List<SheepLevelDef> sheepLevels = new ArrayList<SheepLevelDef>();
    private final List<SheepQuestDef> sheepQuests = new ArrayList<SheepQuestDef>();
    private final List<ThresholdRewardDef> pinballScoreRewards = new ArrayList<ThresholdRewardDef>();
    private final List<ThresholdRewardDef> pinballBpRewards = new ArrayList<ThresholdRewardDef>();
    private final List<PinballShopDef> pinballShopItems = new ArrayList<PinballShopDef>();
    private final List<ThresholdRewardDef> digDepthRewards = new ArrayList<ThresholdRewardDef>();
    private final List<ThresholdRewardDef> digScoreRewards = new ArrayList<ThresholdRewardDef>();
    private final List<ThresholdRewardDef> digBpRewards = new ArrayList<ThresholdRewardDef>();
    private final List<ThresholdRewardDef> dtStageRewards = new ArrayList<ThresholdRewardDef>();
    private final List<TlousStageDef> tlousMainStages = new ArrayList<TlousStageDef>();
    private final List<TlousStageDef> tlousChallStages = new ArrayList<TlousStageDef>();
    private final List<TlousGroupDef> tlousChallGroups = new ArrayList<TlousGroupDef>();
    private final List<TlousStageDef> tlousGlevelStages = new ArrayList<TlousStageDef>();
    private volatile boolean confLoaded = false;

    private Stage3GameplayService() {
        ensureConfigsLoaded();
    }

    private synchronized void ensureConfigsLoaded() {
        if (confLoaded) return;
        initFallbackConfs();
        loadExternalConfs();
        confLoaded = true;
    }

    private List<Reward> parseRewardArray(JSONArray arr, List<Reward> fallback) {
        if (arr == null || arr.isEmpty()) return fallback;
        List<Reward> out = new ArrayList<Reward>();
        for (int i = 0; i < arr.size(); i++) {
            JSONObject o = arr.getJSONObject(i);
            if (o == null) continue;
            int gid = o.getIntValue("gid");
            int lvl = Math.max(0, o.getIntValue("level"));
            int cnt = Math.max(1, o.getIntValue("count"));
            if (gid > 0) {
                out.add(new Reward(gid, lvl, cnt));
            }
        }
        return out.isEmpty() ? fallback : out;
    }

    private void loadExternalConfs() {
        String[] candidates = new String[] {
            "conf/batch3_p2_confs.json",
            "/opt/aoz-runtime/DoomsdayServer1.0/conf/batch3_p2_confs.json",
            "services/game-server/conf/batch3_p2_confs.json"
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
            LoggerService.error("[Stage3Gameplay] batch3_p2_confs.json not found, using fallback configs");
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

            JSONObject sheepObj = root.getJSONObject("sheep");
            if (sheepObj != null) {
                JSONArray lvArr = sheepObj.getJSONArray("levels");
                if (lvArr != null && !lvArr.isEmpty()) {
                    sheepLevels.clear();
                    for (int i = 0; i < lvArr.size(); i++) {
                        JSONObject lo = lvArr.getJSONObject(i);
                        SheepLevelDef d = new SheepLevelDef();
                        d.levelId = lo.getIntValue("levelId");
                        String rawLvName = lo.getString("name");
                        d.name = (rawLvName != null) ? rawLvName.replace("羊群", "末日消消") : ("第" + d.levelId + "关");
                        d.pairCount = Math.max(2, lo.getIntValue("pairCount"));
                        d.rewards = parseRewardArray(lo.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(GlobalType.freeMojo, 50)));
                        sheepLevels.add(d);
                    }
                }
                JSONArray qArr = sheepObj.getJSONArray("quests");
                if (qArr != null && !qArr.isEmpty()) {
                    sheepQuests.clear();
                    for (int i = 0; i < qArr.size(); i++) {
                        JSONObject qo = qArr.getJSONObject(i);
                        SheepQuestDef d = new SheepQuestDef();
                        d.taskId = qo.getIntValue("taskId");
                        String rawQName = qo.getString("name");
                        d.name = (rawQName != null) ? rawQName.replace("羊群关卡消除", "末日消消关卡挑战").replace("羊群", "末日消消") : ("任务" + d.taskId);
                        d.target = Math.max(1, qo.getIntValue("target"));
                        d.rewards = parseRewardArray(qo.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, 2)));
                        sheepQuests.add(d);
                    }
                }
            }

            JSONObject pbObj = root.getJSONObject("pinball");
            if (pbObj != null) {
                JSONArray srArr = pbObj.getJSONArray("scoreRewards");
                if (srArr != null && !srArr.isEmpty()) {
                    pinballScoreRewards.clear();
                    for (int i = 0; i < srArr.size(); i++) {
                        JSONObject o = srArr.getJSONObject(i);
                        ThresholdRewardDef d = new ThresholdRewardDef();
                        d.key = o.getIntValue("score");
                        d.threshold = o.getIntValue("threshold");
                        d.name = "积分达成 " + d.threshold;
                        d.rewards = parseRewardArray(o.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(GlobalType.freeMojo, 50)));
                        pinballScoreRewards.add(d);
                    }
                }
                JSONArray bpArr = pbObj.getJSONArray("bpRewards");
                if (bpArr != null && !bpArr.isEmpty()) {
                    pinballBpRewards.clear();
                    for (int i = 0; i < bpArr.size(); i++) {
                        JSONObject o = bpArr.getJSONObject(i);
                        ThresholdRewardDef d = new ThresholdRewardDef();
                        d.key = o.getIntValue("gid");
                        d.name = o.getString("name");
                        d.threshold = o.getIntValue("threshold");
                        d.rewards = parseRewardArray(o.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, 2)));
                        pinballBpRewards.add(d);
                    }
                }
                JSONArray shArr = pbObj.getJSONArray("shopItems");
                if (shArr != null && !shArr.isEmpty()) {
                    pinballShopItems.clear();
                    for (int i = 0; i < shArr.size(); i++) {
                        JSONObject o = shArr.getJSONObject(i);
                        PinballShopDef d = new PinballShopDef();
                        d.id = o.getIntValue("id");
                        d.name = o.getString("name");
                        d.costScore = Math.max(1, o.getIntValue("costScore"));
                        d.maxStock = Math.max(1, o.getIntValue("maxStock"));
                        d.rewards = parseRewardArray(o.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, 2)));
                        pinballShopItems.add(d);
                    }
                }
            }

            JSONObject digObj = root.getJSONObject("digOres");
            if (digObj != null) {
                JSONArray drArr = digObj.getJSONArray("depthRewards");
                if (drArr != null && !drArr.isEmpty()) {
                    digDepthRewards.clear();
                    for (int i = 0; i < drArr.size(); i++) {
                        JSONObject o = drArr.getJSONObject(i);
                        ThresholdRewardDef d = new ThresholdRewardDef();
                        d.key = o.getIntValue("depth");
                        d.threshold = o.getIntValue("threshold");
                        d.name = "深度 " + d.threshold + " 米";
                        d.rewards = parseRewardArray(o.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(GlobalType.freeMojo, 60)));
                        digDepthRewards.add(d);
                    }
                }
                JSONArray srArr = digObj.getJSONArray("scoreRewards");
                if (srArr != null && !srArr.isEmpty()) {
                    digScoreRewards.clear();
                    for (int i = 0; i < srArr.size(); i++) {
                        JSONObject o = srArr.getJSONObject(i);
                        ThresholdRewardDef d = new ThresholdRewardDef();
                        d.key = o.getIntValue("score");
                        d.threshold = o.getIntValue("threshold");
                        d.name = "挖矿积分 " + d.threshold;
                        d.rewards = parseRewardArray(o.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(Batch2GameplayService.ITEM_FOOD_PACK_1K, 0, 3)));
                        digScoreRewards.add(d);
                    }
                }
                JSONArray dtArr = digObj.getJSONArray("dtStages");
                if (dtArr != null && !dtArr.isEmpty()) {
                    dtStageRewards.clear();
                    for (int i = 0; i < dtArr.size(); i++) {
                        JSONObject o = dtArr.getJSONObject(i);
                        ThresholdRewardDef d = new ThresholdRewardDef();
                        d.key = o.getIntValue("level");
                        d.threshold = o.getIntValue("threshold");
                        d.name = "寻宝第 " + d.key + " 关";
                        d.rewards = parseRewardArray(o.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, 2)));
                        dtStageRewards.add(d);
                    }
                }
            }

            JSONObject tlObj = root.getJSONObject("tlous");
            if (tlObj != null) {
                JSONArray mainArr = tlObj.getJSONArray("mainStages");
                if (mainArr != null && !mainArr.isEmpty()) {
                    tlousMainStages.clear();
                    for (int i = 0; i < mainArr.size(); i++) {
                        JSONObject o = mainArr.getJSONObject(i);
                        TlousStageDef d = new TlousStageDef();
                        d.stage = o.getIntValue("stage");
                        d.name = o.getString("name");
                        JSONArray rArr = o.getJSONArray("rewards");
                        d.rewards = (rArr != null && rArr.isEmpty())
                                ? Collections.<Reward> emptyList()
                                : parseRewardArray(rArr, Collections.singletonList(new Reward(GlobalType.freeMojo, 40)));
                        tlousMainStages.add(d);
                    }
                }
                JSONArray chArr = tlObj.getJSONArray("challStages");
                if (chArr != null && !chArr.isEmpty()) {
                    tlousChallStages.clear();
                    for (int i = 0; i < chArr.size(); i++) {
                        JSONObject o = chArr.getJSONObject(i);
                        TlousStageDef d = new TlousStageDef();
                        d.stage = o.getIntValue("stage");
                        d.name = o.getString("name");
                        d.groupId = o.getIntValue("groupId");
                        d.rewards = parseRewardArray(o.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, 3)));
                        tlousChallStages.add(d);
                    }
                }
                JSONArray cgArr = tlObj.getJSONArray("challGroups");
                if (cgArr != null && !cgArr.isEmpty()) {
                    tlousChallGroups.clear();
                    for (int i = 0; i < cgArr.size(); i++) {
                        JSONObject o = cgArr.getJSONObject(i);
                        TlousGroupDef d = new TlousGroupDef();
                        d.groupId = o.getIntValue("groupId");
                        d.name = o.getString("name");
                        d.rewards = parseRewardArray(o.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(GlobalType.freeMojo, 100)));
                        tlousChallGroups.add(d);
                    }
                }
                JSONArray glArr = tlObj.getJSONArray("glevelStages");
                if (glArr != null && !glArr.isEmpty()) {
                    tlousGlevelStages.clear();
                    for (int i = 0; i < glArr.size(); i++) {
                        JSONObject o = glArr.getJSONObject(i);
                        TlousStageDef d = new TlousStageDef();
                        d.stage = o.getIntValue("stage");
                        d.name = o.getString("name");
                        d.groupId = o.getIntValue("groupId");
                        d.rewards = parseRewardArray(o.getJSONArray("rewards"),
                                Collections.singletonList(new Reward(Batch2GameplayService.ITEM_RECRUIT_SPEED_5M, 0, 2)));
                        tlousGlevelStages.add(d);
                    }
                }
            }
            LoggerService.info("[Stage3Gameplay] Loaded conf from {}", found.getAbsolutePath());
        } catch (Exception e) {
            LoggerService.error("[Stage3Gameplay] Failed to parse batch3_p2_confs.json", e);
        }
    }

    private void initFallbackConfs() {
        sheepLevels.clear();
        sheepQuests.clear();
        String[] lvNames = new String[] { "第一关·破晓试炼", "第二关·废墟迷局", "第三关·末日决战" };
        for (int i = 1; i <= 3; i++) {
            SheepLevelDef d = new SheepLevelDef();
            d.levelId = i;
            d.name = lvNames[i - 1];
            d.pairCount = i + 2;
            d.rewards = Arrays.asList(
                    new Reward(GlobalType.freeMojo, 30 + i * 30),
                    new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, i));
            sheepLevels.add(d);
        }
        String[] qNames = new String[] { "完成1次末日消消关卡挑战", "累计通关1个关卡", "累计通关3个关卡" };
        int[] qTargets = new int[] { 1, 1, 3 };
        for (int i = 1; i <= 3; i++) {
            SheepQuestDef q = new SheepQuestDef();
            q.taskId = i;
            q.name = qNames[i - 1];
            q.target = qTargets[i - 1];
            q.rewards = Collections.singletonList(
                    new Reward(i == 2 ? GlobalType.freeMojo.id() : Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, i == 2 ? 40 : 2));
            sheepQuests.add(q);
        }

        pinballScoreRewards.clear();
        int[] pbScores = new int[] { 100, 300, 600, 1000 };
        for (int i = 0; i < pbScores.length; i++) {
            ThresholdRewardDef d = new ThresholdRewardDef();
            d.key = pbScores[i];
            d.threshold = pbScores[i];
            d.name = "积分达成 " + pbScores[i];
            d.rewards = Collections.singletonList(new Reward(
                    i == 2 ? GlobalType.freeMojo.id() : Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, i == 2 ? 80 : 2 + i));
            pinballScoreRewards.add(d);
        }

        pinballBpRewards.clear();
        for (int i = 1; i <= 4; i++) {
            ThresholdRewardDef d = new ThresholdRewardDef();
            d.key = i;
            d.name = "弹珠战令" + i + "阶";
            d.threshold = pbScores[i - 1];
            d.rewards = Collections.singletonList(new Reward(
                    i == 2 ? GlobalType.freeMojo.id() : Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, i == 2 ? 60 : 2));
            pinballBpRewards.add(d);
        }

        pinballShopItems.clear();
        int[] shopCosts = new int[] { 50, 60, 80, 150 };
        int[] shopStocks = new int[] { 10, 10, 5, 3 };
        int[] shopGids = new int[] {
            Batch2GameplayService.ITEM_BUILD_SPEED_5M,
            Batch2GameplayService.ITEM_RECRUIT_SPEED_5M,
            Batch2GameplayService.ITEM_COMMON_SPEED_5M,
            Batch2GameplayService.ITEM_SENIOR_RECRUIT
        };
        String[] shopNames = new String[] { "建筑加速5分钟", "招募加速5分钟", "通用加速5分钟", "高级招募令" };
        for (int i = 0; i < 4; i++) {
            PinballShopDef sd = new PinballShopDef();
            sd.id = i + 1;
            sd.name = shopNames[i];
            sd.costScore = shopCosts[i];
            sd.maxStock = shopStocks[i];
            sd.rewards = Collections.singletonList(new Reward(shopGids[i], 0, (i == 3) ? 1 : 2));
            pinballShopItems.add(sd);
        }

        digDepthRewards.clear();
        int[] dThresholds = new int[] { 3, 6, 10, 15 };
        for (int i = 0; i < dThresholds.length; i++) {
            ThresholdRewardDef d = new ThresholdRewardDef();
            d.key = dThresholds[i];
            d.threshold = dThresholds[i];
            d.name = "深度 " + dThresholds[i] + " 米";
            d.rewards = Collections.singletonList(new Reward(
                    i == 2 ? GlobalType.freeMojo.id() : Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, i == 2 ? 100 : 2));
            digDepthRewards.add(d);
        }

        digScoreRewards.clear();
        for (int i = 0; i < pbScores.length; i++) {
            ThresholdRewardDef d = new ThresholdRewardDef();
            d.key = pbScores[i];
            d.threshold = pbScores[i];
            d.name = "挖矿积分 " + pbScores[i];
            d.rewards = Collections.singletonList(new Reward(
                    i == 2 ? GlobalType.freeMojo.id() : Batch2GameplayService.ITEM_FOOD_PACK_1K, 0, i == 2 ? 80 : 3));
            digScoreRewards.add(d);
        }

        digBpRewards.clear();
        for (int i = 1; i <= 4; i++) {
            ThresholdRewardDef d = new ThresholdRewardDef();
            d.key = i;
            d.name = "挖矿战令" + i + "阶";
            d.threshold = pbScores[i - 1];
            d.rewards = Collections.singletonList(new Reward(
                    i == 2 ? GlobalType.freeMojo.id() : Batch2GameplayService.ITEM_OIL_PACK_1K, 0, i == 2 ? 60 : 2));
            digBpRewards.add(d);
        }

        dtStageRewards.clear();
        for (int i = 1; i <= 4; i++) {
            ThresholdRewardDef d = new ThresholdRewardDef();
            d.key = i;
            d.threshold = i;
            d.name = "寻宝第 " + i + " 关";
            d.rewards = Collections.singletonList(new Reward(
                    i == 3 ? GlobalType.freeMojo.id() : Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, i == 3 ? 60 : 2));
            dtStageRewards.add(d);
        }

        tlousMainStages.clear();
        for (int i = 1; i <= 6; i++) {
            TlousStageDef d = new TlousStageDef();
            d.stage = i;
            d.name = "末日求生第" + i + "关";
            d.rewards = Arrays.asList(
                    new Reward(GlobalType.freeMojo, 30 + i * 10),
                    new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, 2));
            tlousMainStages.add(d);
        }

        tlousChallStages.clear();
        for (int i = 1; i <= 4; i++) {
            TlousStageDef d = new TlousStageDef();
            d.stage = i;
            d.name = "极限挑战第" + i + "关";
            d.groupId = (i <= 2) ? 1 : 2;
            d.rewards = Collections.singletonList(new Reward(Batch2GameplayService.ITEM_RECRUIT_SPEED_5M, 0, 2));
            tlousChallStages.add(d);
        }

        tlousChallGroups.clear();
        for (int g = 1; g <= 2; g++) {
            TlousGroupDef gd = new TlousGroupDef();
            gd.groupId = g;
            gd.name = "第" + g + "战区挑战宝箱";
            gd.rewards = Arrays.asList(
                    new Reward(GlobalType.freeMojo, 100 * g),
                    new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, 2));
            tlousChallGroups.add(gd);
        }

        tlousGlevelStages.clear();
        for (int i = 1; i <= 6; i++) {
            TlousStageDef d = new TlousStageDef();
            d.stage = i;
            d.name = "末日试炼第" + i + "关";
            d.groupId = (i <= 3) ? 1 : 2;
            d.rewards = Collections.singletonList(new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, 3));
            tlousGlevelStages.add(d);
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

    private String todayKey() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    private boolean isBitSet(int mask, int bitIdx) {
        return bitIdx >= 0 && bitIdx < 31 && ((mask & (1 << bitIdx)) != 0);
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

    public String rewardDisplayName(int gid) {
        if (gid == ITEM_SHEEP_POP) return "移出道具";
        if (gid == ITEM_SHEEP_UNDO) return "撤回道具";
        if (gid == ITEM_SHEEP_SHUFFLE) return "洗牌道具";
        if (gid == ITEM_PINBALL_BALL) return "弹珠机弹珠";
        if (gid == ITEM_PINBALL_SCORE) return "弹珠机积分";
        if (gid == ITEM_DIG_AXE) return "深渊铁镐";
        if (gid == ITEM_DIG_NORMAL_SHOVEL) return "寻宝普通铲子";
        return Stage2GameplayService.instance.rewardDisplayName(gid);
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

    // ==================== Result Models ====================

    public static class SheepTileView {
        public int tileId;
        public int iconType;
        public boolean removed;
    }

    public static class SheepSlotView {
        public int slotIdx;
        public int tileId;
        public int iconType;
    }

    public static class SheepLevelView {
        public int levelId;
        public String name;
        public boolean unlocked;
        public boolean passed;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class SheepQuestView {
        public int taskId;
        public String name;
        public int progress;
        public int target;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class SheepResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int power;
        public int maxPower;
        public int currentLevel;
        public int dailyAttempts;
        public int maxDailyAttempts;
        public boolean guideDone;
        public int buyPowerCostMojo = SHEEP_BUY_POWER_COST_MOJO;
        public int passedMask;
        public int eliminatedCount;
        public int redCount;
        public List<SheepLevelView> levels = new ArrayList<SheepLevelView>();
        public List<SheepQuestView> quests = new ArrayList<SheepQuestView>();
        public List<SheepTileView> board = new ArrayList<SheepTileView>();
        public List<SheepSlotView> slots = new ArrayList<SheepSlotView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    public static class PinballScoreRewardView {
        public int score;
        public int threshold;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class PinballBpRewardView {
        public int gid;
        public String name;
        public int threshold;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class PinballShopItemView {
        public int id;
        public String name;
        public int costScore;
        public int stock;
        public int maxStock;
        public int bought;
        public List<Reward> rewards;
        public String summary;
    }

    public static class Stage3RankRow {
        public int rank;
        public long uid;
        public String name;
        public int score;
    }

    public static class PinballResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int tickets;
        public int score;
        public int drawCount;
        public int pinballTimesClaimedMask;
        public boolean bpUnlocked;
        public boolean tutorialDone;
        public int drawCostMojo = PINBALL_DRAW_COST_MOJO;
        public int redCount;
        public List<PinballScoreRewardView> scoreRewards = new ArrayList<PinballScoreRewardView>();
        public List<PinballBpRewardView> bpRewards = new ArrayList<PinballBpRewardView>();
        public List<PinballShopItemView> shopItems = new ArrayList<PinballShopItemView>();
        public List<Stage3RankRow> ranks = new ArrayList<Stage3RankRow>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    public static class DigCellView {
        public int x;
        public int y;
        public boolean opened;
        public int oreType;
        public int rewardScore;
    }

    public static class DigDepthRewardView {
        public int depth;
        public int threshold;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class DigScoreRewardView {
        public int score;
        public int threshold;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class DigBpRewardView {
        public int gid;
        public String name;
        public int threshold;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class DtCellView {
        public int idx;
        public boolean opened;
        public int rewardType;
    }

    public static class DtStageView {
        public int level;
        public int threshold;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class DigOresResult {
        public boolean ok = true;
        public String message = "OK";
        public long actId;
        public int pickaxes;
        public int depth;
        public int score;
        public int dtLevel;
        public boolean bpUnlocked;
        public boolean guideDone;
        public int digCostMojo = DIG_COST_MOJO;
        public int redCount;
        public List<DigCellView> grid = new ArrayList<DigCellView>();
        public List<DigDepthRewardView> depthRewards = new ArrayList<DigDepthRewardView>();
        public List<DigScoreRewardView> scoreRewards = new ArrayList<DigScoreRewardView>();
        public List<DigBpRewardView> bpRewards = new ArrayList<DigBpRewardView>();
        public List<DtCellView> dtCells = new ArrayList<DtCellView>();
        public List<DtStageView> dtStages = new ArrayList<DtStageView>();
        public List<Stage3RankRow> ranks = new ArrayList<Stage3RankRow>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    public static class TlousStageView {
        public int stage;
        public String name;
        public int groupId;
        public boolean unlocked;
        public boolean passed;
        public boolean rewarded;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class TlousGroupView {
        public int groupId;
        public String name;
        public boolean claimed;
        public boolean canClaim;
        public List<Reward> rewards;
        public String summary;
    }

    public static class TlousResult {
        public boolean ok = true;
        public String message = "OK";
        public int mainMaxStage;
        public int activeMode;
        public int activeStage;
        public int dailyAttempts;
        public int maxDailyAttempts;
        public int redCount;
        public List<TlousStageView> mainStages = new ArrayList<TlousStageView>();
        public List<TlousStageView> challStages = new ArrayList<TlousStageView>();
        public List<TlousGroupView> challGroups = new ArrayList<TlousGroupView>();
        public List<TlousStageView> glevelStages = new ArrayList<TlousStageView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    // ==================== 11. ActSheep (ThreeTiles) ====================

    private static class SheepState {
        long userId;
        long actId;
        int power = 10;
        int maxPower = SHEEP_MAX_POWER;
        int currentLevel = 0;
        int passedMask = 0;
        int stageClaimedMask = 0;
        int questClaimedMask = 0;
        int dailyAttempts = 0;
        List<SheepTileView> board = new ArrayList<SheepTileView>();
        List<SheepSlotView> slots = new ArrayList<SheepSlotView>();
        boolean guideDone = false;
        String lastResetDate = "";
    }

    private List<SheepTileView> parseSheepBoard(String raw) {
        List<SheepTileView> list = new ArrayList<SheepTileView>();
        if (raw == null || raw.trim().isEmpty()) return list;
        try {
            JSONArray arr = JSON.parseArray(raw);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    SheepTileView t = new SheepTileView();
                    t.tileId = o.getIntValue("tileId");
                    t.iconType = o.getIntValue("iconType");
                    t.removed = o.getBooleanValue("removed");
                    list.add(t);
                }
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private List<SheepSlotView> parseSheepSlots(String raw) {
        List<SheepSlotView> list = new ArrayList<SheepSlotView>();
        if (raw == null || raw.trim().isEmpty()) return list;
        try {
            JSONArray arr = JSON.parseArray(raw);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    SheepSlotView s = new SheepSlotView();
                    s.slotIdx = i;
                    s.tileId = o.getIntValue("tileId");
                    s.iconType = o.getIntValue("iconType");
                    list.add(s);
                }
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private SheepState loadOrCreateSheep(long uid, long actId) {
        long effAid = (actId > 0L) ? actId : DEFAULT_SHEEP_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT power, max_power, current_level, passed_mask, stage_claimed_mask, quest_claimed_mask, "
                        + "daily_attempts, board_json, slot_json, guide_done, last_reset_date "
                        + "FROM user_sheep_game WHERE user_id = ? AND act_id = ?",
                new Object[] { uid, effAid });
        SheepState st = new SheepState();
        st.userId = uid;
        st.actId = effAid;
        String today = todayKey();
        if (rows == null || rows.isEmpty()) {
            st.lastResetDate = today;
            jdbc().update(
                    "INSERT INTO user_sheep_game (user_id, act_id, power, max_power, current_level, passed_mask, "
                            + "stage_claimed_mask, quest_claimed_mask, daily_attempts, board_json, slot_json, guide_done, last_reset_date) "
                            + "VALUES (?, ?, ?, ?, 0, 0, 0, 0, 0, '[]', '[]', 0, ?)",
                    new Object[] { uid, effAid, st.power, st.maxPower, today });
        } else {
            Map<String, Object> r = rows.get(0);
            st.power = ((Number) r.get("power")).intValue();
            st.maxPower = ((Number) r.get("max_power")).intValue();
            st.currentLevel = ((Number) r.get("current_level")).intValue();
            st.passedMask = ((Number) r.get("passed_mask")).intValue();
            st.stageClaimedMask = ((Number) r.get("stage_claimed_mask")).intValue();
            st.questClaimedMask = ((Number) r.get("quest_claimed_mask")).intValue();
            st.dailyAttempts = ((Number) r.get("daily_attempts")).intValue();
            st.board = parseSheepBoard((String) r.get("board_json"));
            st.slots = parseSheepSlots((String) r.get("slot_json"));
            st.guideDone = ((Number) r.get("guide_done")).intValue() != 0;
            st.lastResetDate = r.get("last_reset_date") != null ? String.valueOf(r.get("last_reset_date")) : "";
            if (!today.equals(st.lastResetDate)) {
                st.dailyAttempts = 0;
                st.power = Math.max(st.power, 10);
                st.lastResetDate = today;
                saveSheep(st);
            }
        }
        return st;
    }

    private void saveSheep(SheepState st) {
        jdbc().update(
                "UPDATE user_sheep_game SET power = ?, max_power = ?, current_level = ?, passed_mask = ?, "
                        + "stage_claimed_mask = ?, quest_claimed_mask = ?, daily_attempts = ?, board_json = ?, "
                        + "slot_json = ?, guide_done = ?, last_reset_date = ? WHERE user_id = ? AND act_id = ?",
                new Object[] {
                    st.power, st.maxPower, st.currentLevel, st.passedMask,
                    st.stageClaimedMask, st.questClaimedMask, st.dailyAttempts,
                    JSON.toJSONString(st.board), JSON.toJSONString(st.slots),
                    st.guideDone ? 1 : 0, st.lastResetDate, st.userId, st.actId
                });
    }

    private List<SheepTileView> generateSheepBoard(int pairCount) {
        List<SheepTileView> tiles = new ArrayList<SheepTileView>();
        int total = pairCount * 3;
        for (int i = 0; i < total; i++) {
            SheepTileView t = new SheepTileView();
            t.tileId = i + 1;
            t.iconType = (i % pairCount) + 1;
            t.removed = false;
            tiles.add(t);
        }
        return tiles;
    }

    private SheepResult buildSheepResult(SheepState st, boolean ok, List<Reward> granted, String msg) {
        SheepResult res = new SheepResult();
        res.ok = ok;
        res.message = (msg != null) ? msg : "OK";
        res.actId = st.actId;
        res.power = st.power;
        res.maxPower = st.maxPower;
        res.currentLevel = st.currentLevel;
        res.dailyAttempts = st.dailyAttempts;
        res.maxDailyAttempts = SHEEP_MAX_DAILY_ATTEMPTS;
        res.guideDone = st.guideDone;
        res.passedMask = st.passedMask;
        res.board = st.board;
        res.slots = st.slots;
        if (granted != null) res.grantedRewards.addAll(granted);

        int removedCnt = 0;
        for (SheepTileView t : st.board) {
            if (t.removed) removedCnt++;
        }
        res.eliminatedCount = Math.max(0, removedCnt - st.slots.size());

        int passedCount = 0;
        int red = 0;
        for (SheepLevelDef def : sheepLevels) {
            SheepLevelView lv = new SheepLevelView();
            lv.levelId = def.levelId;
            lv.name = def.name;
            lv.unlocked = (def.levelId == 1) || isBitSet(st.passedMask, def.levelId - 1);
            lv.passed = isBitSet(st.passedMask, def.levelId);
            lv.claimed = isBitSet(st.stageClaimedMask, def.levelId);
            lv.canClaim = lv.passed && !lv.claimed;
            lv.rewards = def.rewards;
            lv.summary = formatRewardSummary(def.rewards);
            if (lv.passed) passedCount++;
            if (lv.canClaim) red++;
            res.levels.add(lv);
        }

        for (SheepQuestDef qd : sheepQuests) {
            SheepQuestView qv = new SheepQuestView();
            qv.taskId = qd.taskId;
            qv.name = qd.name;
            qv.target = qd.target;
            if (qd.taskId == 1) {
                qv.progress = (passedCount >= 1 || res.eliminatedCount >= 3) ? 1 : 0;
            } else {
                qv.progress = Math.min(qd.target, passedCount);
            }
            qv.claimed = isBitSet(st.questClaimedMask, qd.taskId);
            qv.canClaim = (qv.progress >= qv.target) && !qv.claimed;
            qv.rewards = qd.rewards;
            qv.summary = formatRewardSummary(qd.rewards);
            if (qv.canClaim) red++;
            res.quests.add(qv);
        }
        res.redCount = red;
        return res;
    }

    public SheepResult querySheep(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            SheepState st = loadOrCreateSheep(user.getId(), actId);
            return buildSheepResult(st, true, null, "OK");
        }
    }

    public SheepResult startSheepLevel(UserInfo user, long actId, int levelId) {
        synchronized (lockFor(user.getId())) {
            SheepState st = loadOrCreateSheep(user.getId(), actId);
            SheepLevelDef def = null;
            for (SheepLevelDef d : sheepLevels) {
                if (d.levelId == levelId) { def = d; break; }
            }
            if (def == null) {
                return buildSheepResult(st, false, null, "非法的羊了个羊关卡 levelId=" + levelId);
            }
            boolean unlocked = (levelId == 1) || isBitSet(st.passedMask, levelId - 1);
            if (!unlocked) {
                return buildSheepResult(st, false, null, "请先通关前置关卡 level " + (levelId - 1));
            }
            if (st.dailyAttempts >= SHEEP_MAX_DAILY_ATTEMPTS) {
                return buildSheepResult(st, false, null, "今日挑战次数已达上限 (" + SHEEP_MAX_DAILY_ATTEMPTS + ")");
            }
            if (st.power < 1) {
                return buildSheepResult(st, false, null, "体力不足，请先购买体力");
            }

            st.power -= 1;
            st.dailyAttempts += 1;
            st.currentLevel = levelId;
            st.board = generateSheepBoard(def.pairCount);
            st.slots = new ArrayList<SheepSlotView>();
            saveSheep(st);

            LoggerService.info("[Stage3Gameplay] SheepStart uid={} levelId={} power={} attempts={}",
                    user.getId(), levelId, st.power, st.dailyAttempts);
            return buildSheepResult(st, true, null, "已开启 " + def.name + "（剩余体力 " + st.power + "）");
        }
    }

    public SheepResult operateSheep(UserInfo user, long actId, Integer tileId, int passFlag) {
        synchronized (lockFor(user.getId())) {
            SheepState st = loadOrCreateSheep(user.getId(), actId);
            if (st.currentLevel <= 0) {
                return buildSheepResult(st, false, null, "当前没有进行中的关卡，请先开始挑战");
            }
            if (passFlag == 1) {
                boolean hasRemaining = false;
                for (SheepTileView t : st.board) {
                    if (!t.removed) { hasRemaining = true; break; }
                }
                if (!hasRemaining && st.slots.isEmpty()) {
                    return buildSheepResult(st, false, null, "关卡已清空");
                }
                for (SheepTileView t : st.board) {
                    t.removed = true;
                }
                st.slots.clear();
                int clearedLv = st.currentLevel;
                st.passedMask |= (1 << clearedLv);
                st.currentLevel = 0;
                saveSheep(st);
                LoggerService.info("[Stage3Gameplay] SheepPass uid={} levelId={}", user.getId(), clearedLv);
                return buildSheepResult(st, true, null, "第 " + clearedLv + " 关消除通关！");
            }

            if (tileId == null || tileId.intValue() <= 0) {
                return buildSheepResult(st, false, null, "缺少有效的 tileId 参数");
            }
            SheepTileView target = null;
            for (SheepTileView t : st.board) {
                if (t.tileId == tileId.intValue()) {
                    target = t;
                    break;
                }
            }
            if (target == null || target.removed) {
                return buildSheepResult(st, false, null, "方块不存在或已被移除 tileId=" + tileId);
            }
            if (st.slots.size() >= SHEEP_SLOT_CAPACITY) {
                return buildSheepResult(st, false, null, "卡槽已满");
            }

            target.removed = true;
            SheepSlotView sv = new SheepSlotView();
            sv.slotIdx = st.slots.size();
            sv.tileId = target.tileId;
            sv.iconType = target.iconType;
            st.slots.add(sv);

            // Server-side 3-match elimination check
            int sameCount = 0;
            for (SheepSlotView s : st.slots) {
                if (s.iconType == target.iconType) sameCount++;
            }
            boolean eliminated = false;
            if (sameCount >= 3) {
                eliminated = true;
                int toRemove = 3;
                List<SheepSlotView> nextSlots = new ArrayList<SheepSlotView>();
                for (SheepSlotView s : st.slots) {
                    if (s.iconType == target.iconType && toRemove > 0) {
                        toRemove--;
                    } else {
                        nextSlots.add(s);
                    }
                }
                for (int i = 0; i < nextSlots.size(); i++) {
                    nextSlots.get(i).slotIdx = i;
                }
                st.slots = nextSlots;
            }

            boolean allCleared = true;
            for (SheepTileView t : st.board) {
                if (!t.removed) { allCleared = false; break; }
            }
            String msg;
            if (allCleared && st.slots.isEmpty()) {
                int clearedLv = st.currentLevel;
                st.passedMask |= (1 << clearedLv);
                st.currentLevel = 0;
                msg = "恭喜通关第 " + clearedLv + " 关！";
            } else if (st.slots.size() >= SHEEP_SLOT_CAPACITY) {
                st.currentLevel = 0;
                msg = "卡槽已满（7/7），本局挑战结束";
            } else if (eliminated) {
                msg = "三连消除成功！";
            } else {
                msg = "已放入卡槽（当前 " + st.slots.size() + "/" + SHEEP_SLOT_CAPACITY + "）";
            }
            saveSheep(st);
            return buildSheepResult(st, true, null, msg);
        }
    }

    public SheepResult useSheepItem(UserInfo user, long actId, int itemType) {
        synchronized (lockFor(user.getId())) {
            SheepState st = loadOrCreateSheep(user.getId(), actId);
            if (st.currentLevel <= 0) {
                return buildSheepResult(st, false, null, "当前没有进行中的关卡");
            }
            if (itemType < 1 || itemType > 3) {
                return buildSheepResult(st, false, null, "非法的道具类型 itemType=" + itemType);
            }
            if ((itemType == 1 || itemType == 3) && st.slots.isEmpty()) {
                return buildSheepResult(st, false, null, "卡槽为空，无需使用该道具");
            }

            int bagGid = (itemType == 1) ? ITEM_SHEEP_UNDO : (itemType == 2 ? ITEM_SHEEP_SHUFFLE : ITEM_SHEEP_POP);
            int owned = getItemCountSafe(user.getId(), bagGid);
            if (owned >= 1) {
                RewardService.getInstance().pay(user, bagGid, 1, 0);
            } else {
                if (user.getMojoAndFreeMojo() < SHEEP_USE_ITEM_COST_MOJO) {
                    return buildSheepResult(st, false, null,
                            "金币不足（需要 " + SHEEP_USE_ITEM_COST_MOJO + "，当前 " + user.getMojoAndFreeMojo() + "）");
                }
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), SHEEP_USE_ITEM_COST_MOJO);
            }

            String msg;
            if (itemType == 1) {
                SheepSlotView last = st.slots.remove(st.slots.size() - 1);
                for (SheepTileView t : st.board) {
                    if (t.tileId == last.tileId) {
                        t.removed = false;
                        break;
                    }
                }
                msg = "撤回成功，方块已放回棋盘";
            } else if (itemType == 2) {
                List<Integer> icons = new ArrayList<Integer>();
                for (SheepTileView t : st.board) {
                    if (!t.removed) icons.add(t.iconType);
                }
                if (icons.size() > 1) {
                    Collections.rotate(icons, 1);
                    int idx = 0;
                    for (SheepTileView t : st.board) {
                        if (!t.removed) {
                            t.iconType = icons.get(idx++);
                        }
                    }
                }
                msg = "洗牌重排成功";
            } else {
                int moved = 0;
                while (!st.slots.isEmpty() && moved < 3) {
                    SheepSlotView first = st.slots.remove(0);
                    for (SheepTileView t : st.board) {
                        if (t.tileId == first.tileId) {
                            t.removed = false;
                            break;
                        }
                    }
                    moved++;
                }
                for (int i = 0; i < st.slots.size(); i++) {
                    st.slots.get(i).slotIdx = i;
                }
                msg = "已移出 " + moved + " 个卡槽方块";
            }
            saveSheep(st);
            return buildSheepResult(st, true, null, msg);
        }
    }

    public SheepResult claimSheepQuest(UserInfo user, long actId, int taskId) {
        synchronized (lockFor(user.getId())) {
            SheepState st = loadOrCreateSheep(user.getId(), actId);
            SheepQuestDef def = null;
            for (SheepQuestDef q : sheepQuests) {
                if (q.taskId == taskId) { def = q; break; }
            }
            if (def == null) {
                return buildSheepResult(st, false, null, "不存在的任务 taskId=" + taskId);
            }
            if (isBitSet(st.questClaimedMask, taskId)) {
                return buildSheepResult(st, false, null, "该任务奖励已领取");
            }
            SheepResult cur = buildSheepResult(st, true, null, "OK");
            SheepQuestView qv = null;
            for (SheepQuestView v : cur.quests) {
                if (v.taskId == taskId) { qv = v; break; }
            }
            if (qv == null || qv.progress < qv.target) {
                return buildSheepResult(st, false, null, "任务尚未达成");
            }

            RewardService.getInstance().giveRewards(user, def.rewards);

            st.questClaimedMask |= (1 << taskId);
            saveSheep(st);
            LoggerService.info("[Stage3Gameplay] SheepQuest uid={} taskId={}", user.getId(), taskId);
            return buildSheepResult(st, true, def.rewards, "领取任务奖励成功");
        }
    }

    public SheepResult claimSheepStageReward(UserInfo user, long actId, int levelId) {
        synchronized (lockFor(user.getId())) {
            SheepState st = loadOrCreateSheep(user.getId(), actId);
            SheepLevelDef def = null;
            for (SheepLevelDef d : sheepLevels) {
                if (d.levelId == levelId) { def = d; break; }
            }
            if (def == null) {
                return buildSheepResult(st, false, null, "不存在的关卡奖励 levelId=" + levelId);
            }
            if (!isBitSet(st.passedMask, levelId)) {
                return buildSheepResult(st, false, null, "请先通关第 " + levelId + " 关");
            }
            if (isBitSet(st.stageClaimedMask, levelId)) {
                return buildSheepResult(st, false, null, "第 " + levelId + " 关奖励已领取");
            }

            RewardService.getInstance().giveRewards(user, def.rewards);

            st.stageClaimedMask |= (1 << levelId);
            saveSheep(st);
            LoggerService.info("[Stage3Gameplay] SheepStageReward uid={} levelId={}", user.getId(), levelId);
            return buildSheepResult(st, true, def.rewards, "领取第 " + levelId + " 关通关奖励成功");
        }
    }

    public SheepResult buySheepPower(UserInfo user, long actId, int count) {
        synchronized (lockFor(user.getId())) {
            SheepState st = loadOrCreateSheep(user.getId(), actId);
            if (count < 1 || count > 10) {
                return buildSheepResult(st, false, null, "非法的购买次数 count=" + count);
            }
            if (st.power >= st.maxPower) {
                return buildSheepResult(st, false, null, "体力已满 (" + st.power + "/" + st.maxPower + ")");
            }
            int cost = SHEEP_BUY_POWER_COST_MOJO * count;
            if (user.getMojoAndFreeMojo() < cost) {
                return buildSheepResult(st, false, null,
                        "金币不足（需要 " + cost + "，当前 " + user.getMojoAndFreeMojo() + "）");
            }
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), cost);

            st.power = Math.min(st.maxPower, st.power + SHEEP_BUY_POWER_GAIN * count);
            saveSheep(st);
            LoggerService.info("[Stage3Gameplay] SheepBuyPower uid={} count={} newPower={}",
                    user.getId(), count, st.power);
            return buildSheepResult(st, true, null, "购买体力成功，当前体力 " + st.power + "/" + st.maxPower);
        }
    }

    public SheepResult finishSheepGuide(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            SheepState st = loadOrCreateSheep(user.getId(), actId);
            st.guideDone = true;
            saveSheep(st);
            return buildSheepResult(st, true, null, "引导已完成");
        }
    }

    public SheepResult exitSheepLevel(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            SheepState st = loadOrCreateSheep(user.getId(), actId);
            st.currentLevel = 0;
            st.slots.clear();
            saveSheep(st);
            return buildSheepResult(st, true, null, "已退出当前关卡");
        }
    }

    // ==================== 12. ActPinballMachine ====================

    private static class PinballState {
        long userId;
        long actId;
        int tickets = 10;
        int score = 0;
        int drawCount = 0;
        boolean bpUnlocked = false;
        int bpClaimedMask = 0;
        int scoreClaimedMask = 0;
        Map<Integer, Integer> shopBought = new LinkedHashMap<Integer, Integer>();
        boolean tutorialDone = false;
    }

    private Map<Integer, Integer> parseIntMap(String raw) {
        Map<Integer, Integer> map = new LinkedHashMap<Integer, Integer>();
        if (raw == null || raw.trim().isEmpty()) return map;
        try {
            JSONObject obj = JSON.parseObject(raw);
            if (obj != null) {
                for (String k : obj.keySet()) {
                    map.put(Integer.parseInt(k), obj.getIntValue(k));
                }
            }
        } catch (Exception ignored) {
        }
        return map;
    }

    private PinballState loadOrCreatePinball(long uid, long actId) {
        long effAid = (actId > 0L) ? actId : DEFAULT_PINBALL_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT tickets, score, draw_count, bp_unlocked, bp_claimed_mask, score_claimed_mask, "
                        + "shop_bought_json, tutorial_done FROM user_pinball WHERE user_id = ? AND act_id = ?",
                new Object[] { uid, effAid });
        PinballState st = new PinballState();
        st.userId = uid;
        st.actId = effAid;
        if (rows == null || rows.isEmpty()) {
            jdbc().update(
                    "INSERT INTO user_pinball (user_id, act_id, tickets, score, draw_count, bp_unlocked, "
                            + "bp_claimed_mask, score_claimed_mask, shop_bought_json, tutorial_done) "
                            + "VALUES (?, ?, ?, 0, 0, 0, 0, 0, '{}', 0)",
                    new Object[] { uid, effAid, st.tickets });
        } else {
            Map<String, Object> r = rows.get(0);
            st.tickets = ((Number) r.get("tickets")).intValue();
            st.score = ((Number) r.get("score")).intValue();
            st.drawCount = ((Number) r.get("draw_count")).intValue();
            st.bpUnlocked = ((Number) r.get("bp_unlocked")).intValue() != 0;
            st.bpClaimedMask = ((Number) r.get("bp_claimed_mask")).intValue();
            st.scoreClaimedMask = ((Number) r.get("score_claimed_mask")).intValue();
            st.shopBought = parseIntMap((String) r.get("shop_bought_json"));
            st.tutorialDone = ((Number) r.get("tutorial_done")).intValue() != 0;
        }
        return st;
    }

    private void savePinball(PinballState st) {
        Map<String, Integer> strMap = new LinkedHashMap<String, Integer>();
        for (Map.Entry<Integer, Integer> e : st.shopBought.entrySet()) {
            strMap.put(String.valueOf(e.getKey()), e.getValue());
        }
        jdbc().update(
                "UPDATE user_pinball SET tickets = ?, score = ?, draw_count = ?, bp_unlocked = ?, "
                        + "bp_claimed_mask = ?, score_claimed_mask = ?, shop_bought_json = ?, tutorial_done = ? "
                        + "WHERE user_id = ? AND act_id = ?",
                new Object[] {
                    st.tickets, st.score, st.drawCount, st.bpUnlocked ? 1 : 0,
                    st.bpClaimedMask, st.scoreClaimedMask, JSON.toJSONString(strMap),
                    st.tutorialDone ? 1 : 0, st.userId, st.actId
                });
    }

    private List<Stage3RankRow> queryPinballRanks(long actId) {
        List<Stage3RankRow> ranks = new ArrayList<Stage3RankRow>();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT p.user_id, p.score, COALESCE(u.name, CONCAT('Commander#', p.user_id)) AS uname "
                            + "FROM user_pinball p LEFT JOIN user_info u ON p.user_id = u.id "
                            + "WHERE p.act_id = ? ORDER BY p.score DESC, p.user_id ASC LIMIT 20",
                    new Object[] { actId });
            int idx = 1;
            for (Map<String, Object> r : rows) {
                Stage3RankRow rr = new Stage3RankRow();
                rr.rank = idx++;
                rr.uid = ((Number) r.get("user_id")).longValue();
                rr.name = String.valueOf(r.get("uname"));
                rr.score = ((Number) r.get("score")).intValue();
                ranks.add(rr);
            }
        } catch (Exception e) {
            LoggerService.error("[Stage3Gameplay] queryPinballRanks error", e);
        }
        return ranks;
    }

    private PinballResult buildPinballResult(PinballState st, boolean ok, List<Reward> granted, String msg, boolean includeRanks) {
        PinballResult res = new PinballResult();
        res.ok = ok;
        res.message = (msg != null) ? msg : "OK";
        res.actId = st.actId;
        res.tickets = st.tickets;
        res.score = st.score;
        res.drawCount = st.drawCount;
        res.pinballTimesClaimedMask = (st.scoreClaimedMask >>> 16);
        res.bpUnlocked = st.bpUnlocked;
        res.tutorialDone = st.tutorialDone;
        if (granted != null) res.grantedRewards.addAll(granted);

        int red = 0;
        for (int i = 0; i < pinballScoreRewards.size(); i++) {
            ThresholdRewardDef def = pinballScoreRewards.get(i);
            PinballScoreRewardView sv = new PinballScoreRewardView();
            sv.score = def.key;
            sv.threshold = def.threshold;
            sv.claimed = isBitSet(st.scoreClaimedMask, i);
            sv.canClaim = (st.score >= def.threshold) && !sv.claimed;
            sv.rewards = def.rewards;
            sv.summary = formatRewardSummary(def.rewards);
            if (sv.canClaim) red++;
            res.scoreRewards.add(sv);
        }

        for (int i = 0; i < pinballBpRewards.size(); i++) {
            ThresholdRewardDef def = pinballBpRewards.get(i);
            PinballBpRewardView bv = new PinballBpRewardView();
            bv.gid = def.key;
            bv.name = def.name;
            bv.threshold = def.threshold;
            bv.claimed = isBitSet(st.bpClaimedMask, i);
            bv.canClaim = st.bpUnlocked && (st.score >= def.threshold) && !bv.claimed;
            bv.rewards = def.rewards;
            bv.summary = formatRewardSummary(def.rewards);
            if (bv.canClaim) red++;
            res.bpRewards.add(bv);
        }

        for (PinballShopDef sd : pinballShopItems) {
            PinballShopItemView iv = new PinballShopItemView();
            iv.id = sd.id;
            iv.name = sd.name;
            iv.costScore = sd.costScore;
            iv.maxStock = sd.maxStock;
            iv.bought = st.shopBought.getOrDefault(sd.id, 0);
            iv.stock = Math.max(0, sd.maxStock - iv.bought);
            iv.rewards = sd.rewards;
            iv.summary = formatRewardSummary(sd.rewards);
            res.shopItems.add(iv);
        }

        if (includeRanks) {
            res.ranks = queryPinballRanks(st.actId);
        }
        res.redCount = red;
        return res;
    }

    public PinballResult queryPinball(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            PinballState st = loadOrCreatePinball(user.getId(), actId);
            return buildPinballResult(st, true, null, "OK", true);
        }
    }

    public PinballResult drawPinball(UserInfo user, long actId, int count) {
        synchronized (lockFor(user.getId())) {
            PinballState st = loadOrCreatePinball(user.getId(), actId);
            if (count != 1 && count != 10) {
                return buildPinballResult(st, false, null, "count 必须为 1 或 10: count=" + count, false);
            }

            boolean usedTicket = false;
            if (st.tickets >= count) {
                usedTicket = true;
            } else {
                int bagTickets = getItemCountSafe(user.getId(), ITEM_PINBALL_BALL);
                if (bagTickets >= count) {
                    RewardService.getInstance().pay(user, ITEM_PINBALL_BALL, count, 0);
                } else {
                    int costMojo = PINBALL_DRAW_COST_MOJO * count;
                    if (user.getMojoAndFreeMojo() < costMojo) {
                        return buildPinballResult(st, false, null,
                                "金币不足（需要 " + costMojo + "，当前 " + user.getMojoAndFreeMojo() + "）", false);
                    }
                    RewardService.getInstance().pay(user, GlobalType.mojo.id(), costMojo);
                }
            }

            int[] pegScores = new int[] { 20, 30, 40, 50 };
            int gainedScore = 0;
            for (int i = 0; i < count; i++) {
                gainedScore += pegScores[(st.drawCount + i) % pegScores.length];
            }

            List<Reward> granted = Arrays.asList(
                    new Reward(GlobalType.food, 2500 * count),
                    new Reward(GlobalType.freeMojo, 10 * count));
            RewardService.getInstance().giveRewards(user, granted);
            // Sync bag item ITEM_PINBALL_SCORE (67502366) so client Pinball UI/Mall counters match st.score
            try {
                RewardService.getInstance().giveRewards(user,
                        Collections.singletonList(new Reward(ITEM_PINBALL_SCORE, 0, gainedScore)));
            } catch (Exception ignored) {
            }

            if (usedTicket) {
                st.tickets -= count;
            }
            st.score += gainedScore;
            st.drawCount += count;
            savePinball(st);

            LoggerService.info("[Stage3Gameplay] PinballDraw uid={} count={} gainedScore={} totalScore={}",
                    user.getId(), count, gainedScore, st.score);
            return buildPinballResult(st, true, granted,
                    "弹珠发射 x" + count + " 成功，获得积分 +" + gainedScore, false);
        }
    }

    public PinballResult claimPinballScoreReward(UserInfo user, long actId, int score, int opType) {
        synchronized (lockFor(user.getId())) {
            PinballState st = loadOrCreatePinball(user.getId(), actId);
            if (opType != 1 && opType != 2) {
                return buildPinballResult(st, false, null, "非法的 opType=" + opType, false);
            }
            int idx = -1;
            ThresholdRewardDef def = null;
            for (int i = 0; i < pinballScoreRewards.size(); i++) {
                if (pinballScoreRewards.get(i).key == score || pinballScoreRewards.get(i).threshold == score) {
                    idx = i;
                    def = pinballScoreRewards.get(i);
                    break;
                }
            }
            if (def == null && opType == 1) {
                int timeIdx = -1;
                for (int i = 0; i < PINBALL_TIMES_THRESHOLDS.length; i++) {
                    if (PINBALL_TIMES_THRESHOLDS[i] == score) {
                        timeIdx = i;
                        break;
                    }
                }
                if (timeIdx >= 0) {
                    int bitIdx = 16 + timeIdx;
                    if (isBitSet(st.scoreClaimedMask, bitIdx)) {
                        return buildPinballResult(st, false, null, "该次数里程碑奖励已领取", false);
                    }
                    int needTimes = PINBALL_TIMES_THRESHOLDS[timeIdx];
                    if (st.drawCount < needTimes) {
                        return buildPinballResult(st, false, null,
                                "累计发射次数不足（当前 " + st.drawCount + "，需要 " + needTimes + "）", false);
                    }
                    List<Reward> timeRewards = Arrays.asList(
                            new Reward(GlobalType.freeMojo, 50 + timeIdx * 40),
                            new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, 2 + timeIdx));
                    RewardService.getInstance().giveRewards(user, timeRewards);
                    st.scoreClaimedMask |= (1 << bitIdx);
                    savePinball(st);
                    return buildPinballResult(st, true, timeRewards, "领取弹珠次数里程碑奖励成功", false);
                }
            }
            if (def == null) {
                return buildPinballResult(st, false, null, "不存在的弹珠积分档位 score=" + score, false);
            }
            if (isBitSet(st.scoreClaimedMask, idx)) {
                return buildPinballResult(st, false, null, "该积分档位奖励已领取", false);
            }
            if (st.score < def.threshold) {
                return buildPinballResult(st, false, null,
                        "弹珠积分不足（当前 " + st.score + "，需要 " + def.threshold + "）", false);
            }

            RewardService.getInstance().giveRewards(user, def.rewards);

            st.scoreClaimedMask |= (1 << idx);
            savePinball(st);
            return buildPinballResult(st, true, def.rewards, "领取弹珠积分奖励成功", false);
        }
    }

    public PinballResult operatePinballBp(UserInfo user, long actId, int opType, int gid) {
        synchronized (lockFor(user.getId())) {
            PinballState st = loadOrCreatePinball(user.getId(), actId);
            if (opType == 0) {
                return buildPinballResult(st, true, null, "OK", false);
            }
            if (opType == 2) {
                if (st.bpUnlocked) {
                    return buildPinballResult(st, false, null, "弹珠战令已解锁", false);
                }
                if (user.getMojoAndFreeMojo() < PINBALL_BP_UNLOCK_COST_MOJO) {
                    return buildPinballResult(st, false, null,
                            "金币不足（需要 " + PINBALL_BP_UNLOCK_COST_MOJO + "，当前 " + user.getMojoAndFreeMojo() + "）", false);
                }
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), PINBALL_BP_UNLOCK_COST_MOJO);
                st.bpUnlocked = true;
                savePinball(st);
                LoggerService.info("[Stage3Gameplay] PinballBpUnlock uid={}", user.getId());
                return buildPinballResult(st, true, null, "弹珠战令已解锁！", false);
            }
            if (opType == 1) {
                if (!st.bpUnlocked) {
                    return buildPinballResult(st, false, null, "请先解锁弹珠战令", false);
                }
                int idx = -1;
                ThresholdRewardDef def = null;
                for (int i = 0; i < pinballBpRewards.size(); i++) {
                    if (pinballBpRewards.get(i).key == gid) {
                        idx = i;
                        def = pinballBpRewards.get(i);
                        break;
                    }
                }
                if (def == null) {
                    return buildPinballResult(st, false, null, "不存在的战令档位 gid=" + gid, false);
                }
                if (isBitSet(st.bpClaimedMask, idx)) {
                    return buildPinballResult(st, false, null, "该战令档位奖励已领取", false);
                }
                if (st.score < def.threshold) {
                    return buildPinballResult(st, false, null,
                            "弹珠积分不足（当前 " + st.score + "，需要 " + def.threshold + "）", false);
                }

                RewardService.getInstance().giveRewards(user, def.rewards);

                st.bpClaimedMask |= (1 << idx);
                savePinball(st);
                return buildPinballResult(st, true, def.rewards, "领取弹珠战令奖励成功", false);
            }
            return buildPinballResult(st, false, null, "非法的战令操作 opType=" + opType, false);
        }
    }

    public PinballResult buyPinballShopItem(UserInfo user, long actId, int id, int num) {
        synchronized (lockFor(user.getId())) {
            PinballState st = loadOrCreatePinball(user.getId(), actId);
            if (num <= 0 || num > 100) {
                return buildPinballResult(st, false, null, "非法的购买数量 num=" + num, false);
            }
            PinballShopDef def = null;
            for (PinballShopDef d : pinballShopItems) {
                if (d.id == id) { def = d; break; }
            }
            if (def == null) {
                return buildPinballResult(st, false, null, "不存在的商品 id=" + id, false);
            }
            int bought = st.shopBought.getOrDefault(id, 0);
            if (bought + num > def.maxStock) {
                return buildPinballResult(st, false, null,
                        def.name + " 库存不足（剩余 " + Math.max(0, def.maxStock - bought) + "）", false);
            }
            int totalCost = def.costScore * num;
            if (st.score < totalCost) {
                return buildPinballResult(st, false, null,
                        "弹珠积分不足（需要 " + totalCost + "，当前 " + st.score + "）", false);
            }

            List<Reward> rewards = new ArrayList<Reward>();
            for (Reward r : def.rewards) {
                rewards.add(new Reward(r.getId(), r.getLevel(), r.getCount() * num));
            }
            RewardService.getInstance().giveRewards(user, rewards);

            st.score -= totalCost;
            st.shopBought.put(id, bought + num);
            savePinball(st);
            // Keep bag item ITEM_PINBALL_SCORE (67502366) in sync if player holds any
            try {
                int bagScore = getItemCountSafe(user.getId(), ITEM_PINBALL_SCORE);
                int toPay = Math.min(bagScore, totalCost);
                if (toPay > 0) {
                    RewardService.getInstance().pay(user, ITEM_PINBALL_SCORE, toPay, 0);
                }
            } catch (Exception ignored) {
            }
            LoggerService.info("[Stage3Gameplay] PinballBuy uid={} id={} num={} costScore={}",
                    user.getId(), id, num, totalCost);
            return buildPinballResult(st, true, rewards, "兑换 " + def.name + " x" + num + " 成功", false);
        }
    }

    public PinballResult claimPinballTutorial(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            PinballState st = loadOrCreatePinball(user.getId(), actId);
            if (st.tutorialDone) {
                return buildPinballResult(st, false, null, "新手引导奖励已领取", false);
            }
            List<Reward> rewards = Arrays.asList(
                    new Reward(GlobalType.freeMojo, 20),
                    new Reward(Batch2GameplayService.ITEM_BUILD_SPEED_5M, 0, 1));
            RewardService.getInstance().giveRewards(user, rewards);

            st.tutorialDone = true;
            st.tickets += 2;
            savePinball(st);
            return buildPinballResult(st, true, rewards, "弹珠机引导完成，获赠弹珠 +2", false);
        }
    }

    public PinballResult queryPinballRank(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            PinballState st = loadOrCreatePinball(user.getId(), actId);
            return buildPinballResult(st, true, null, "OK", true);
        }
    }

    // ==================== 13. DigOres / TreasureDiggingGame ====================

    private static class DigState {
        long userId;
        long actId;
        int pickaxes = 15;
        int depth = 0;
        int score = 0;
        List<DigCellView> grid = new ArrayList<DigCellView>();
        boolean bpUnlocked = false;
        int bpClaimedMask = 0;
        int scoreClaimedMask = 0;
        int depthClaimedMask = 0;
        int dtLevel = 1;
        int dtGridMask = 0;
        int dtStageClaimedMask = 0;
        int dtTaskClaimedMask = 0;
        boolean guideDone = false;
    }

    private List<DigCellView> createFreshDigGrid(int layerSeed) {
        List<DigCellView> list = new ArrayList<DigCellView>();
        int[] ores = new int[] { 1, 2, 1, 3, 4 };
        int[] scores = new int[] { 20, 35, 20, 50, 80 };
        for (int y = 1; y <= DIG_GRID_SIZE; y++) {
            for (int x = 1; x <= DIG_GRID_SIZE; x++) {
                int idx = ((x - 1) + (y - 1) + layerSeed) % ores.length;
                DigCellView c = new DigCellView();
                c.x = x;
                c.y = y;
                c.opened = false;
                c.oreType = ores[idx];
                c.rewardScore = scores[idx];
                list.add(c);
            }
        }
        return list;
    }

    private List<DigCellView> parseDigGrid(String raw) {
        List<DigCellView> list = new ArrayList<DigCellView>();
        if (raw == null || raw.trim().isEmpty()) return list;
        try {
            JSONArray arr = JSON.parseArray(raw);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    DigCellView c = new DigCellView();
                    c.x = o.getIntValue("x");
                    c.y = o.getIntValue("y");
                    c.opened = o.getBooleanValue("opened");
                    c.oreType = o.getIntValue("oreType");
                    c.rewardScore = o.getIntValue("rewardScore");
                    list.add(c);
                }
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private DigState loadOrCreateDig(long uid, long actId) {
        long effAid = (actId > 0L) ? actId : DEFAULT_DIG_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT pickaxes, depth, score, grid_json, bp_unlocked, bp_claimed_mask, score_claimed_mask, "
                        + "depth_claimed_mask, dt_level, dt_grid_mask, dt_stage_claimed_mask, dt_task_claimed_mask, guide_done "
                        + "FROM user_dig_ores WHERE user_id = ? AND act_id = ?",
                new Object[] { uid, effAid });
        DigState st = new DigState();
        st.userId = uid;
        st.actId = effAid;
        if (rows == null || rows.isEmpty()) {
            st.grid = createFreshDigGrid(0);
            jdbc().update(
                    "INSERT INTO user_dig_ores (user_id, act_id, pickaxes, depth, score, grid_json, bp_unlocked, "
                            + "bp_claimed_mask, score_claimed_mask, depth_claimed_mask, dt_level, dt_grid_mask, "
                            + "dt_stage_claimed_mask, dt_task_claimed_mask, guide_done) "
                            + "VALUES (?, ?, ?, 0, 0, ?, 0, 0, 0, 0, 1, 0, 0, 0, 0)",
                    new Object[] { uid, effAid, st.pickaxes, JSON.toJSONString(st.grid) });
        } else {
            Map<String, Object> r = rows.get(0);
            st.pickaxes = ((Number) r.get("pickaxes")).intValue();
            st.depth = ((Number) r.get("depth")).intValue();
            st.score = ((Number) r.get("score")).intValue();
            st.grid = parseDigGrid((String) r.get("grid_json"));
            boolean needRegen = (st.grid.size() != DIG_GRID_SIZE * DIG_GRID_SIZE);
            if (!needRegen) {
                for (DigCellView c : st.grid) {
                    if (c.x < 1 || c.x > DIG_GRID_SIZE || c.y < 1 || c.y > DIG_GRID_SIZE) {
                        needRegen = true;
                        break;
                    }
                }
            }
            if (needRegen) {
                st.grid = createFreshDigGrid(st.depth);
                jdbc().update("UPDATE user_dig_ores SET grid_json = ? WHERE user_id = ? AND act_id = ?",
                        new Object[] { JSON.toJSONString(st.grid), uid, effAid });
            }
            st.bpUnlocked = ((Number) r.get("bp_unlocked")).intValue() != 0;
            st.bpClaimedMask = ((Number) r.get("bp_claimed_mask")).intValue();
            st.scoreClaimedMask = ((Number) r.get("score_claimed_mask")).intValue();
            st.depthClaimedMask = ((Number) r.get("depth_claimed_mask")).intValue();
            st.dtLevel = ((Number) r.get("dt_level")).intValue();
            st.dtGridMask = ((Number) r.get("dt_grid_mask")).intValue();
            st.dtStageClaimedMask = ((Number) r.get("dt_stage_claimed_mask")).intValue();
            st.dtTaskClaimedMask = ((Number) r.get("dt_task_claimed_mask")).intValue();
            st.guideDone = ((Number) r.get("guide_done")).intValue() != 0;
        }
        return st;
    }

    private void saveDig(DigState st) {
        jdbc().update(
                "UPDATE user_dig_ores SET pickaxes = ?, depth = ?, score = ?, grid_json = ?, bp_unlocked = ?, "
                        + "bp_claimed_mask = ?, score_claimed_mask = ?, depth_claimed_mask = ?, dt_level = ?, "
                        + "dt_grid_mask = ?, dt_stage_claimed_mask = ?, dt_task_claimed_mask = ?, guide_done = ? "
                        + "WHERE user_id = ? AND act_id = ?",
                new Object[] {
                    st.pickaxes, st.depth, st.score, JSON.toJSONString(st.grid), st.bpUnlocked ? 1 : 0,
                    st.bpClaimedMask, st.scoreClaimedMask, st.depthClaimedMask, st.dtLevel,
                    st.dtGridMask, st.dtStageClaimedMask, st.dtTaskClaimedMask, st.guideDone ? 1 : 0,
                    st.userId, st.actId
                });
    }

    private List<Stage3RankRow> queryDigRanks(long actId) {
        List<Stage3RankRow> ranks = new ArrayList<Stage3RankRow>();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT d.user_id, d.score, COALESCE(u.name, CONCAT('Commander#', d.user_id)) AS uname "
                            + "FROM user_dig_ores d LEFT JOIN user_info u ON d.user_id = u.id "
                            + "WHERE d.act_id = ? ORDER BY d.score DESC, d.user_id ASC LIMIT 20",
                    new Object[] { actId });
            int idx = 1;
            for (Map<String, Object> r : rows) {
                Stage3RankRow rr = new Stage3RankRow();
                rr.rank = idx++;
                rr.uid = ((Number) r.get("user_id")).longValue();
                rr.name = String.valueOf(r.get("uname"));
                rr.score = ((Number) r.get("score")).intValue();
                ranks.add(rr);
            }
        } catch (Exception e) {
            LoggerService.error("[Stage3Gameplay] queryDigRanks error", e);
        }
        return ranks;
    }

    private DigOresResult buildDigResult(DigState st, boolean ok, List<Reward> granted, String msg, boolean includeRanks) {
        DigOresResult res = new DigOresResult();
        res.ok = ok;
        res.message = (msg != null) ? msg : "OK";
        res.actId = st.actId;
        res.pickaxes = st.pickaxes;
        res.depth = st.depth;
        res.score = st.score;
        res.dtLevel = st.dtLevel;
        res.bpUnlocked = st.bpUnlocked;
        res.guideDone = st.guideDone;
        res.grid = st.grid;
        if (granted != null) res.grantedRewards.addAll(granted);

        int red = 0;
        for (int i = 0; i < digDepthRewards.size(); i++) {
            ThresholdRewardDef def = digDepthRewards.get(i);
            DigDepthRewardView dv = new DigDepthRewardView();
            dv.depth = def.key;
            dv.threshold = def.threshold;
            dv.claimed = isBitSet(st.depthClaimedMask, i);
            dv.canClaim = (st.depth >= def.threshold) && !dv.claimed;
            dv.rewards = def.rewards;
            dv.summary = formatRewardSummary(def.rewards);
            if (dv.canClaim) red++;
            res.depthRewards.add(dv);
        }

        for (int i = 0; i < digScoreRewards.size(); i++) {
            ThresholdRewardDef def = digScoreRewards.get(i);
            DigScoreRewardView sv = new DigScoreRewardView();
            sv.score = def.key;
            sv.threshold = def.threshold;
            sv.claimed = isBitSet(st.scoreClaimedMask, i);
            sv.canClaim = (st.score >= def.threshold) && !sv.claimed;
            sv.rewards = def.rewards;
            sv.summary = formatRewardSummary(def.rewards);
            if (sv.canClaim) red++;
            res.scoreRewards.add(sv);
        }

        for (int i = 0; i < digBpRewards.size(); i++) {
            ThresholdRewardDef def = digBpRewards.get(i);
            DigBpRewardView bv = new DigBpRewardView();
            bv.gid = def.key;
            bv.name = def.name;
            bv.threshold = def.threshold;
            bv.claimed = isBitSet(st.bpClaimedMask, i);
            bv.canClaim = st.bpUnlocked && (st.score >= def.threshold) && !bv.claimed;
            bv.rewards = def.rewards;
            bv.summary = formatRewardSummary(def.rewards);
            if (bv.canClaim) red++;
            res.bpRewards.add(bv);
        }

        for (int i = 0; i < DT_GRID_CELLS; i++) {
            DtCellView cv = new DtCellView();
            cv.idx = i;
            cv.opened = isBitSet(st.dtGridMask, i);
            cv.rewardType = (i % 4 == 3) ? 2 : 1;
            res.dtCells.add(cv);
        }

        for (int i = 0; i < dtStageRewards.size(); i++) {
            ThresholdRewardDef def = dtStageRewards.get(i);
            DtStageView sv = new DtStageView();
            sv.level = def.key;
            sv.threshold = def.threshold;
            sv.claimed = isBitSet(st.dtStageClaimedMask, i);
            sv.canClaim = ((st.dtLevel > def.threshold)
                    || (st.dtLevel == def.threshold && Integer.bitCount(st.dtGridMask) >= DT_GRID_CELLS))
                    && !sv.claimed;
            sv.rewards = def.rewards;
            sv.summary = formatRewardSummary(def.rewards);
            if (sv.canClaim) red++;
            res.dtStages.add(sv);
        }

        if (includeRanks) {
            res.ranks = queryDigRanks(st.actId);
        }
        res.redCount = red;
        return res;
    }

    public DigOresResult queryDigOres(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            DigState st = loadOrCreateDig(user.getId(), actId);
            return buildDigResult(st, true, null, "OK", true);
        }
    }

    public DigOresResult clickDigCell(UserInfo user, long actId, int x, int y, int mode) {
        synchronized (lockFor(user.getId())) {
            DigState st = loadOrCreateDig(user.getId(), actId);
            int effX = x;
            int effY = y;
            // Backward compatibility for legacy 0-based callers (e.g. y=0, x=0..4 -> x=1..5, y=1)
            if (effY == 0 && effX >= 0 && effX < DIG_GRID_SIZE) {
                effX = effX + 1;
                effY = 1;
            }
            if (effX < 1 || effX > DIG_GRID_SIZE || effY < 1 || effY > DIG_GRID_SIZE) {
                return buildDigResult(st, false, null, "非法的坐标 x=" + x + " y=" + y, false);
            }
            if (mode < 1 || mode > 3) {
                return buildDigResult(st, false, null, "非法的挖掘模式 mode=" + mode, false);
            }
            DigCellView target = null;
            for (DigCellView c : st.grid) {
                if (c.x == effX && c.y == effY) {
                    target = c;
                    break;
                }
            }
            if (target == null) {
                return buildDigResult(st, false, null, "地块不存在", false);
            }
            if (target.opened) {
                return buildDigResult(st, false, null, "该地块已挖掘，禁止重复挖掘", false);
            }

            boolean usedPickaxe = false;
            if (st.pickaxes >= 1) {
                usedPickaxe = true;
            } else {
                int bagAxe = getItemCountSafe(user.getId(), ITEM_DIG_AXE);
                if (bagAxe >= 1) {
                    RewardService.getInstance().pay(user, ITEM_DIG_AXE, 1, 0);
                } else {
                    if (user.getMojoAndFreeMojo() < DIG_COST_MOJO) {
                        return buildDigResult(st, false, null,
                                "金币不足（需要 " + DIG_COST_MOJO + "，当前 " + user.getMojoAndFreeMojo() + "）", false);
                    }
                    RewardService.getInstance().pay(user, GlobalType.mojo.id(), DIG_COST_MOJO);
                }
            }

            List<Reward> granted = Arrays.asList(
                    new Reward(GlobalType.iron, 1500),
                    new Reward(GlobalType.freeMojo, target.oreType >= 3 ? 15 : 5));
            RewardService.getInstance().giveRewards(user, granted);

            if (usedPickaxe) {
                st.pickaxes -= 1;
            }
            target.opened = true;
            st.depth += 1;
            st.score += target.rewardScore;

            boolean allOpened = true;
            for (DigCellView c : st.grid) {
                if (!c.opened) { allOpened = false; break; }
            }
            if (allOpened) {
                st.grid = createFreshDigGrid(st.depth);
            }
            saveDig(st);

            LoggerService.info("[Stage3Gameplay] DigClick uid={} x={} y={} depth={} score={}",
                    user.getId(), x, y, st.depth, st.score);
            return buildDigResult(st, true, granted,
                    "挖掘 (" + x + "," + y + ") 成功！深度 " + st.depth + "m，积分 +" + target.rewardScore, false);
        }
    }

    public DigOresResult claimDigDepthReward(UserInfo user, long actId, int depth) {
        synchronized (lockFor(user.getId())) {
            DigState st = loadOrCreateDig(user.getId(), actId);
            int idx = -1;
            ThresholdRewardDef def = null;
            for (int i = 0; i < digDepthRewards.size(); i++) {
                if (digDepthRewards.get(i).key == depth || digDepthRewards.get(i).threshold == depth) {
                    idx = i;
                    def = digDepthRewards.get(i);
                    break;
                }
            }
            if (def == null) {
                return buildDigResult(st, false, null, "不存在的深度奖励 depth=" + depth, false);
            }
            if (isBitSet(st.depthClaimedMask, idx)) {
                return buildDigResult(st, false, null, "该深度奖励已领取", false);
            }
            if (st.depth < def.threshold) {
                return buildDigResult(st, false, null,
                        "挖掘深度不足（当前 " + st.depth + "m，需要 " + def.threshold + "m）", false);
            }

            RewardService.getInstance().giveRewards(user, def.rewards);

            st.depthClaimedMask |= (1 << idx);
            saveDig(st);
            return buildDigResult(st, true, def.rewards, "领取深度 " + def.threshold + "m 奖励成功", false);
        }
    }

    public DigOresResult claimDigScoreReward(UserInfo user, long actId, int score) {
        synchronized (lockFor(user.getId())) {
            DigState st = loadOrCreateDig(user.getId(), actId);
            int idx = -1;
            ThresholdRewardDef def = null;
            for (int i = 0; i < digScoreRewards.size(); i++) {
                if (digScoreRewards.get(i).key == score || digScoreRewards.get(i).threshold == score) {
                    idx = i;
                    def = digScoreRewards.get(i);
                    break;
                }
            }
            if (def == null) {
                return buildDigResult(st, false, null, "不存在的积分奖励 score=" + score, false);
            }
            if (isBitSet(st.scoreClaimedMask, idx)) {
                return buildDigResult(st, false, null, "该积分奖励已领取", false);
            }
            if (st.score < def.threshold) {
                return buildDigResult(st, false, null,
                        "挖矿积分不足（当前 " + st.score + "，需要 " + def.threshold + "）", false);
            }

            RewardService.getInstance().giveRewards(user, def.rewards);

            st.scoreClaimedMask |= (1 << idx);
            saveDig(st);
            return buildDigResult(st, true, def.rewards, "领取挖矿积分奖励成功", false);
        }
    }

    public DigOresResult operateDigBp(UserInfo user, long actId, int opType, int gid) {
        synchronized (lockFor(user.getId())) {
            DigState st = loadOrCreateDig(user.getId(), actId);
            if (opType == 0) {
                return buildDigResult(st, true, null, "OK", false);
            }
            if (opType == 2) {
                if (st.bpUnlocked) {
                    return buildDigResult(st, false, null, "挖矿战令已解锁", false);
                }
                if (user.getMojoAndFreeMojo() < DIG_BP_UNLOCK_COST_MOJO) {
                    return buildDigResult(st, false, null,
                            "金币不足（需要 " + DIG_BP_UNLOCK_COST_MOJO + "，当前 " + user.getMojoAndFreeMojo() + "）", false);
                }
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), DIG_BP_UNLOCK_COST_MOJO);
                st.bpUnlocked = true;
                saveDig(st);
                return buildDigResult(st, true, null, "挖矿战令已解锁！", false);
            }
            if (opType == 1) {
                if (!st.bpUnlocked) {
                    return buildDigResult(st, false, null, "请先解锁挖矿战令", false);
                }
                int idx = -1;
                ThresholdRewardDef def = null;
                for (int i = 0; i < digBpRewards.size(); i++) {
                    if (digBpRewards.get(i).key == gid) {
                        idx = i;
                        def = digBpRewards.get(i);
                        break;
                    }
                }
                if (def == null) {
                    return buildDigResult(st, false, null, "不存在的战令档位 gid=" + gid, false);
                }
                if (isBitSet(st.bpClaimedMask, idx)) {
                    return buildDigResult(st, false, null, "该战令档位已领取", false);
                }
                if (st.score < def.threshold) {
                    return buildDigResult(st, false, null,
                            "挖矿积分不足（当前 " + st.score + "，需要 " + def.threshold + "）", false);
                }

                RewardService.getInstance().giveRewards(user, def.rewards);

                st.bpClaimedMask |= (1 << idx);
                saveDig(st);
                return buildDigResult(st, true, def.rewards, "领取挖矿战令奖励成功", false);
            }
            return buildDigResult(st, false, null, "非法的战令操作 opType=" + opType, false);
        }
    }

    public DigOresResult digDtCell(UserInfo user, long actId, int idx) {
        synchronized (lockFor(user.getId())) {
            DigState st = loadOrCreateDig(user.getId(), actId);
            if (idx < 0 || idx >= DT_GRID_CELLS) {
                return buildDigResult(st, false, null, "非法的寻宝格 idx=" + idx, false);
            }
            if (isBitSet(st.dtGridMask, idx)) {
                return buildDigResult(st, false, null, "该寻宝格已挖掘，禁止重复挖掘", false);
            }

            boolean usedPickaxe = false;
            if (st.pickaxes >= 1) {
                usedPickaxe = true;
            } else {
                int bagShovel = getItemCountSafe(user.getId(), ITEM_DIG_NORMAL_SHOVEL);
                if (bagShovel >= 1) {
                    RewardService.getInstance().pay(user, ITEM_DIG_NORMAL_SHOVEL, 1, 0);
                } else {
                    if (user.getMojoAndFreeMojo() < DIG_COST_MOJO) {
                        return buildDigResult(st, false, null,
                                "金币不足（需要 " + DIG_COST_MOJO + "，当前 " + user.getMojoAndFreeMojo() + "）", false);
                    }
                    RewardService.getInstance().pay(user, GlobalType.mojo.id(), DIG_COST_MOJO);
                }
            }

            boolean isTreasure = (idx % 4 == 3);
            List<Reward> granted = Arrays.asList(
                    new Reward(GlobalType.oil, isTreasure ? 3000 : 1200),
                    new Reward(GlobalType.freeMojo, isTreasure ? 20 : 5));
            RewardService.getInstance().giveRewards(user, granted);

            if (usedPickaxe) {
                st.pickaxes -= 1;
            }
            st.dtGridMask |= (1 << idx);
            st.score += isTreasure ? 60 : 30;
            if (Integer.bitCount(st.dtGridMask) >= DT_GRID_CELLS) {
                st.dtLevel += 1;
                st.dtGridMask = 0;
            }
            saveDig(st);
            LoggerService.info("[Stage3Gameplay] DtDig uid={} idx={} dtLevel={} mask={}",
                    user.getId(), idx, st.dtLevel, st.dtGridMask);
            return buildDigResult(st, true, granted,
                    isTreasure ? "发现隐藏宝藏！" : "寻宝挖掘成功", false);
        }
    }

    public DigOresResult claimDtStageReward(UserInfo user, long actId, int level) {
        synchronized (lockFor(user.getId())) {
            DigState st = loadOrCreateDig(user.getId(), actId);
            int idx = -1;
            ThresholdRewardDef def = null;
            for (int i = 0; i < dtStageRewards.size(); i++) {
                if (dtStageRewards.get(i).key == level) {
                    idx = i;
                    def = dtStageRewards.get(i);
                    break;
                }
            }
            if (def == null) {
                return buildDigResult(st, false, null, "不存在的寻宝关卡奖励 level=" + level, false);
            }
            if (isBitSet(st.dtStageClaimedMask, idx)) {
                return buildDigResult(st, false, null, "该寻宝关卡奖励已领取", false);
            }
            boolean eligible = (st.dtLevel > def.threshold)
                    || (st.dtLevel == def.threshold && Integer.bitCount(st.dtGridMask) >= DT_GRID_CELLS);
            if (!eligible) {
                return buildDigResult(st, false, null, "请先完成寻宝第 " + level + " 关探索", false);
            }

            RewardService.getInstance().giveRewards(user, def.rewards);

            st.dtStageClaimedMask |= (1 << idx);
            if (st.dtLevel == level) {
                st.dtLevel += 1;
                st.dtGridMask = 0;
            }
            saveDig(st);
            return buildDigResult(st, true, def.rewards, "领取寻宝第 " + level + " 关奖励成功", false);
        }
    }

    public DigOresResult finishDigGuide(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            DigState st = loadOrCreateDig(user.getId(), actId);
            st.guideDone = true;
            saveDig(st);
            return buildDigResult(st, true, null, "挖矿引导已完成", false);
        }
    }

    public DigOresResult queryDigRank(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            DigState st = loadOrCreateDig(user.getId(), actId);
            return buildDigResult(st, true, null, "OK", true);
        }
    }

    // ==================== 14. TLOUS / Challenge / GLevel ====================

    private static class TlousState {
        long userId;
        int mainMaxStage = 0;
        int mainPassedMask = 0;
        int mainRewardedMask = 0;
        int challPassedMask = 0;
        int challRewardedMask = 0;
        int challGroupMask = 0;
        int glevelPassedMask = 0;
        int glevelRewardedMask = 0;
        int activeMode = -1;
        int activeStage = 0;
        int dailyAttempts = 0;
        String lastResetDate = "";
    }

    private TlousState loadOrCreateTlous(long uid) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT main_max_stage, main_passed_mask, main_rewarded_mask, chall_passed_mask, chall_rewarded_mask, "
                        + "chall_group_mask, glevel_passed_mask, glevel_rewarded_mask, active_mode, active_stage, "
                        + "daily_attempts, last_reset_date FROM user_tlous WHERE user_id = ?",
                new Object[] { uid });
        TlousState st = new TlousState();
        st.userId = uid;
        String today = todayKey();
        if (rows == null || rows.isEmpty()) {
            st.lastResetDate = today;
            jdbc().update(
                    "INSERT INTO user_tlous (user_id, main_max_stage, main_passed_mask, main_rewarded_mask, "
                            + "chall_passed_mask, chall_rewarded_mask, chall_group_mask, glevel_passed_mask, "
                            + "glevel_rewarded_mask, active_mode, active_stage, daily_attempts, last_reset_date) "
                            + "VALUES (?, 0, 0, 0, 0, 0, 0, 0, 0, -1, 0, 0, ?)",
                    new Object[] { uid, today });
        } else {
            Map<String, Object> r = rows.get(0);
            st.mainMaxStage = ((Number) r.get("main_max_stage")).intValue();
            st.mainPassedMask = ((Number) r.get("main_passed_mask")).intValue();
            st.mainRewardedMask = ((Number) r.get("main_rewarded_mask")).intValue();
            st.challPassedMask = ((Number) r.get("chall_passed_mask")).intValue();
            st.challRewardedMask = ((Number) r.get("chall_rewarded_mask")).intValue();
            st.challGroupMask = ((Number) r.get("chall_group_mask")).intValue();
            st.glevelPassedMask = ((Number) r.get("glevel_passed_mask")).intValue();
            st.glevelRewardedMask = ((Number) r.get("glevel_rewarded_mask")).intValue();
            st.activeMode = ((Number) r.get("active_mode")).intValue();
            st.activeStage = ((Number) r.get("active_stage")).intValue();
            st.dailyAttempts = ((Number) r.get("daily_attempts")).intValue();
            st.lastResetDate = r.get("last_reset_date") != null ? String.valueOf(r.get("last_reset_date")) : "";
            if (!today.equals(st.lastResetDate)) {
                st.dailyAttempts = 0;
                st.lastResetDate = today;
                saveTlous(st);
            }
        }
        return st;
    }

    private void saveTlous(TlousState st) {
        jdbc().update(
                "UPDATE user_tlous SET main_max_stage = ?, main_passed_mask = ?, main_rewarded_mask = ?, "
                        + "chall_passed_mask = ?, chall_rewarded_mask = ?, chall_group_mask = ?, "
                        + "glevel_passed_mask = ?, glevel_rewarded_mask = ?, active_mode = ?, active_stage = ?, "
                        + "daily_attempts = ?, last_reset_date = ? WHERE user_id = ?",
                new Object[] {
                    st.mainMaxStage, st.mainPassedMask, st.mainRewardedMask,
                    st.challPassedMask, st.challRewardedMask, st.challGroupMask,
                    st.glevelPassedMask, st.glevelRewardedMask, st.activeMode, st.activeStage,
                    st.dailyAttempts, st.lastResetDate, st.userId
                });
    }

    private List<TlousStageDef> stageListForMode(int mode) {
        if (mode == 0) return tlousMainStages;
        if (mode == 1) return tlousChallStages;
        if (mode == 2) return tlousGlevelStages;
        return null;
    }

    private int passedMaskForMode(TlousState st, int mode) {
        if (mode == 0) return st.mainPassedMask;
        if (mode == 1) return st.challPassedMask;
        return st.glevelPassedMask;
    }

    private int rewardedMaskForMode(TlousState st, int mode) {
        if (mode == 0) return st.mainRewardedMask;
        if (mode == 1) return st.challRewardedMask;
        return st.glevelRewardedMask;
    }

    private TlousResult buildTlousResult(TlousState st, boolean ok, List<Reward> granted, String msg) {
        TlousResult res = new TlousResult();
        res.ok = ok;
        res.message = (msg != null) ? msg : "OK";
        res.mainMaxStage = st.mainMaxStage;
        res.activeMode = st.activeMode;
        res.activeStage = st.activeStage;
        res.dailyAttempts = st.dailyAttempts;
        res.maxDailyAttempts = TLOUS_MAX_DAILY_ATTEMPTS;
        if (granted != null) res.grantedRewards.addAll(granted);

        int red = 0;
        for (TlousStageDef d : tlousMainStages) {
            TlousStageView v = new TlousStageView();
            v.stage = d.stage;
            v.name = d.name;
            v.groupId = d.groupId;
            v.unlocked = (d.stage == 1) || isBitSet(st.mainPassedMask, d.stage - 1);
            v.passed = isBitSet(st.mainPassedMask, d.stage);
            v.rewarded = isBitSet(st.mainRewardedMask, d.stage);
            v.canClaim = v.passed && !v.rewarded;
            v.rewards = d.rewards;
            v.summary = formatRewardSummary(d.rewards);
            if (v.canClaim) red++;
            res.mainStages.add(v);
        }

        for (TlousStageDef d : tlousChallStages) {
            TlousStageView v = new TlousStageView();
            v.stage = d.stage;
            v.name = d.name;
            v.groupId = d.groupId;
            v.unlocked = (d.stage == 1) || isBitSet(st.challPassedMask, d.stage - 1);
            v.passed = isBitSet(st.challPassedMask, d.stage);
            v.rewarded = isBitSet(st.challRewardedMask, d.stage);
            v.canClaim = v.passed && !v.rewarded;
            v.rewards = d.rewards;
            v.summary = formatRewardSummary(d.rewards);
            if (v.canClaim) red++;
            res.challStages.add(v);
        }

        for (TlousGroupDef gd : tlousChallGroups) {
            TlousGroupView gv = new TlousGroupView();
            gv.groupId = gd.groupId;
            gv.name = gd.name;
            gv.claimed = isBitSet(st.challGroupMask, gd.groupId);
            boolean allPassed = true;
            for (TlousStageDef cs : tlousChallStages) {
                if (cs.groupId == gd.groupId && !isBitSet(st.challPassedMask, cs.stage)) {
                    allPassed = false;
                    break;
                }
            }
            gv.canClaim = allPassed && !gv.claimed;
            gv.rewards = gd.rewards;
            gv.summary = formatRewardSummary(gd.rewards);
            if (gv.canClaim) red++;
            res.challGroups.add(gv);
        }

        for (TlousStageDef d : tlousGlevelStages) {
            TlousStageView v = new TlousStageView();
            v.stage = d.stage;
            v.name = d.name;
            v.groupId = d.groupId;
            v.unlocked = (d.stage == 1) || isBitSet(st.glevelPassedMask, d.stage - 1);
            v.passed = isBitSet(st.glevelPassedMask, d.stage);
            v.rewarded = isBitSet(st.glevelRewardedMask, d.stage);
            v.canClaim = v.passed && !v.rewarded;
            v.rewards = d.rewards;
            v.summary = formatRewardSummary(d.rewards);
            if (v.canClaim) red++;
            res.glevelStages.add(v);
        }

        res.redCount = red;
        return res;
    }

    public int getTlousMainMaxStage(long userId) {
        synchronized (lockFor(userId)) {
            TlousState st = loadOrCreateTlous(userId);
            return st != null ? st.mainMaxStage : 0;
        }
    }

    public TlousResult queryTlous(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            TlousState st = loadOrCreateTlous(user.getId());
            return buildTlousResult(st, true, null, "OK");
        }
    }

    public TlousResult startTlous(UserInfo user, int mode, int stage) {
        synchronized (lockFor(user.getId())) {
            TlousState st = loadOrCreateTlous(user.getId());
            if (mode == 0 && stage == -1) {
                return buildTlousResult(st, true, null, "已进入开场关卡");
            }
            List<TlousStageDef> list = stageListForMode(mode);
            if (list == null) {
                return buildTlousResult(st, false, null, "非法的关卡模式 mode=" + mode);
            }
            TlousStageDef def = null;
            for (TlousStageDef d : list) {
                if (d.stage == stage) { def = d; break; }
            }
            if (def == null && mode == 0 && stage >= 1 && stage <= 106) {
                def = new TlousStageDef();
                def.stage = stage;
                def.name = "第" + stage + "关";
            }
            if (def == null) {
                return buildTlousResult(st, false, null, "不存在的关卡 stage=" + stage);
            }
            int passedMask = passedMaskForMode(st, mode);
            boolean unlocked = (stage == 1) || (stage <= 30 && isBitSet(passedMask, stage - 1)) || (mode == 0 && stage <= st.mainMaxStage + 1);
            if (!unlocked) {
                return buildTlousResult(st, false, null, "关卡尚未解锁，请先通关第 " + (stage - 1) + " 关");
            }
            if (st.dailyAttempts >= TLOUS_MAX_DAILY_ATTEMPTS) {
                return buildTlousResult(st, false, null, "今日求生挑战次数已达上限 (" + TLOUS_MAX_DAILY_ATTEMPTS + ")");
            }

            st.activeMode = mode;
            st.activeStage = stage;
            st.dailyAttempts += 1;
            saveTlous(st);
            LoggerService.info("[Stage3Gameplay] TlousStart uid={} mode={} stage={} attempts={}",
                    user.getId(), mode, stage, st.dailyAttempts);
            return buildTlousResult(st, true, null, "已进入 " + def.name);
        }
    }

    public TlousResult passTlous(UserInfo user, int mode, int stage) {
        synchronized (lockFor(user.getId())) {
            TlousState st = loadOrCreateTlous(user.getId());
            if (mode == 0 && stage == -1) {
                st.mainPassedMask |= 1; // bit 0 marks tutorial level -1 cleared
                if (st.mainMaxStage < 0) st.mainMaxStage = 0;
                st.activeMode = -1;
                st.activeStage = 0;
                saveTlous(st);
                LoggerService.info("[Stage3Gameplay] TlousPass uid={} mode=0 stage=-1 (opening)", user.getId());
                return buildTlousResult(st, true, null, "通关开场关卡！");
            }
            if (st.activeMode != mode || st.activeStage != stage) {
                return buildTlousResult(st, false, null,
                        "当前未开始对应关卡（activeMode=" + st.activeMode + ", activeStage=" + st.activeStage + "）");
            }
            List<TlousStageDef> list = stageListForMode(mode);
            if (list == null) {
                return buildTlousResult(st, false, null, "非法的关卡模式 mode=" + mode);
            }

            if (mode == 0) {
                if (stage >= 1 && stage <= 30) st.mainPassedMask |= (1 << stage);
                if (stage > st.mainMaxStage) st.mainMaxStage = stage;
            } else if (mode == 1) {
                if (stage >= 1 && stage <= 30) st.challPassedMask |= (1 << stage);
            } else {
                if (stage >= 1 && stage <= 30) st.glevelPassedMask |= (1 << stage);
            }
            st.activeMode = -1;
            st.activeStage = 0;
            saveTlous(st);
            if (mode == 0 && stage >= 1 && com.camelgames.doomsdayserver.service.UserStageTaskService.instance != null) {
                com.camelgames.doomsdayserver.service.UserStageTaskService.instance.recordStageTask(
                        user.getId(), com.camelgames.doomsdayserver.GameEnums.StageTaskType.TLOZBlock, stage);
                com.camelgames.doomsdayserver.service.UserStageTaskService.instance.recordStageTask(
                        user.getId(), com.camelgames.doomsdayserver.GameEnums.StageTaskType.TLOUSLevel, stage);
                if (stage >= 7) {
                    TimeLimitTaskService.instance.onMiniGameLevelPassed(user, stage);
                }
                if (stage >= 13 && com.camelgames.doomsdayserver.service.ZombiePetService.instance != null) {
                    com.camelgames.doomsdayserver.service.ZombiePetService.instance.processLogin(user);
                }
            }
            LoggerService.info("[Stage3Gameplay] TlousPass uid={} mode={} stage={}", user.getId(), mode, stage);
            return buildTlousResult(st, true, null, "通关第 " + stage + " 关！");
        }
    }

    public TlousResult rewardTlous(UserInfo user, int mode, int stage) {
        synchronized (lockFor(user.getId())) {
            TlousState st = loadOrCreateTlous(user.getId());
            List<TlousStageDef> list = stageListForMode(mode);
            if (list == null) {
                return buildTlousResult(st, false, null, "非法的关卡模式 mode=" + mode);
            }
            TlousStageDef def = null;
            for (TlousStageDef d : list) {
                if (d.stage == stage) { def = d; break; }
            }
            if (def == null && mode == 0 && stage >= 1) {
                def = new TlousStageDef();
                def.stage = stage;
                def.name = "末日求生第" + stage + "关";
                def.rewards = Collections.<Reward> emptyList();
            }
            if (def == null) {
                return buildTlousResult(st, false, null, "不存在的关卡 stage=" + stage);
            }
            int passedMask = passedMaskForMode(st, mode);
            int rewardedMask = rewardedMaskForMode(st, mode);
            boolean hasPassed = (stage <= 30 && isBitSet(passedMask, stage))
                    || (mode == 0 && stage >= 1 && stage <= st.mainMaxStage);
            if (!hasPassed) {
                return buildTlousResult(st, false, null, "请先通关第 " + stage + " 关");
            }
            if (stage <= 30 && isBitSet(rewardedMask, stage)) {
                return buildTlousResult(st, false, null, "第 " + stage + " 关奖励已领取");
            }

            if (def.rewards != null && !def.rewards.isEmpty()) {
                RewardService.getInstance().giveRewards(user, def.rewards);
            }

            if (stage >= 1 && stage <= 30) {
                if (mode == 0) {
                    st.mainRewardedMask |= (1 << stage);
                } else if (mode == 1) {
                    st.challRewardedMask |= (1 << stage);
                } else {
                    st.glevelRewardedMask |= (1 << stage);
                }
            }
            saveTlous(st);
            LoggerService.info("[Stage3Gameplay] TlousReward uid={} mode={} stage={}", user.getId(), mode, stage);
            return buildTlousResult(st, true, def.rewards, "领取 " + def.name + " 奖励成功");
        }
    }

    public TlousResult rewardTlousChallengeGroup(UserInfo user, int groupId) {
        synchronized (lockFor(user.getId())) {
            TlousState st = loadOrCreateTlous(user.getId());
            TlousGroupDef def = null;
            for (TlousGroupDef gd : tlousChallGroups) {
                if (gd.groupId == groupId) { def = gd; break; }
            }
            if (def == null) {
                return buildTlousResult(st, false, null, "不存在的挑战战区 groupId=" + groupId);
            }
            if (isBitSet(st.challGroupMask, groupId)) {
                return buildTlousResult(st, false, null, "该战区宝箱已领取");
            }
            for (TlousStageDef cs : tlousChallStages) {
                if (cs.groupId == groupId && !isBitSet(st.challPassedMask, cs.stage)) {
                    return buildTlousResult(st, false, null, "请先通关第 " + groupId + " 战区全部挑战关卡");
                }
            }

            RewardService.getInstance().giveRewards(user, def.rewards);

            st.challGroupMask |= (1 << groupId);
            saveTlous(st);
            LoggerService.info("[Stage3Gameplay] TlousGroupReward uid={} groupId={}", user.getId(), groupId);
            return buildTlousResult(st, true, def.rewards, "领取 " + def.name + " 成功");
        }
    }

    // ==================== EntryHub Red-Dot Merge ====================

    public Map<String, Object> buildStage3RedCounts(UserInfo user, SheepResult sh, PinballResult pb,
            DigOresResult dg, TlousResult tl) {
        SheepResult effSh = (sh != null) ? sh : querySheep(user, 0L);
        PinballResult effPb = (pb != null) ? pb : queryPinball(user, 0L);
        DigOresResult effDg = (dg != null) ? dg : queryDigOres(user, 0L);
        TlousResult effTl = (tl != null) ? tl : queryTlous(user);

        Map<String, Object> m = new LinkedHashMap<String, Object>();
        int total = effSh.redCount + effPb.redCount + effDg.redCount + effTl.redCount;
        m.put("redStage3", total);
        m.put("redSheep", effSh.redCount);
        m.put("redPinball", effPb.redCount);
        m.put("redDigOres", effDg.redCount);
        m.put("redTlous", effTl.redCount);
        return m;
    }

    // ==================== JSON Serialization Packs ====================

    public Map<String, Object> packSheep(SheepResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("power", r.power);
        m.put("maxPower", r.maxPower);
        m.put("currentLevel", r.currentLevel);
        m.put("dailyAttempts", r.dailyAttempts);
        m.put("maxDailyAttempts", r.maxDailyAttempts);
        m.put("guideDone", r.guideDone);
        m.put("buyPowerCostMojo", r.buyPowerCostMojo);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> llist = new ArrayList<Map<String, Object>>();
        for (SheepLevelView lv : r.levels) {
            Map<String, Object> lm = new LinkedHashMap<String, Object>();
            lm.put("levelId", lv.levelId);
            lm.put("name", lv.name);
            lm.put("unlocked", lv.unlocked);
            lm.put("passed", lv.passed);
            lm.put("claimed", lv.claimed);
            lm.put("canClaim", lv.canClaim);
            lm.put("summary", lv.summary);
            llist.add(lm);
        }
        m.put("levels", llist);

        List<Map<String, Object>> qlist = new ArrayList<Map<String, Object>>();
        for (SheepQuestView qv : r.quests) {
            Map<String, Object> qm = new LinkedHashMap<String, Object>();
            qm.put("taskId", qv.taskId);
            qm.put("name", qv.name);
            qm.put("progress", qv.progress);
            qm.put("target", qv.target);
            qm.put("claimed", qv.claimed);
            qm.put("canClaim", qv.canClaim);
            qm.put("summary", qv.summary);
            qlist.add(qm);
        }
        m.put("quests", qlist);

        List<Map<String, Object>> blist = new ArrayList<Map<String, Object>>();
        for (SheepTileView tv : r.board) {
            Map<String, Object> tm = new LinkedHashMap<String, Object>();
            tm.put("tileId", tv.tileId);
            tm.put("iconType", tv.iconType);
            tm.put("removed", tv.removed);
            blist.add(tm);
        }
        m.put("board", blist);

        List<Map<String, Object>> slist = new ArrayList<Map<String, Object>>();
        for (SheepSlotView sv : r.slots) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("slotIdx", sv.slotIdx);
            sm.put("tileId", sv.tileId);
            sm.put("iconType", sv.iconType);
            slist.add(sm);
        }
        m.put("slots", slist);
        return m;
    }

    public Map<String, Object> packPinball(PinballResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("tickets", r.tickets);
        m.put("score", r.score);
        m.put("drawCount", r.drawCount);
        m.put("bpUnlocked", r.bpUnlocked);
        m.put("tutorialDone", r.tutorialDone);
        m.put("drawCostMojo", r.drawCostMojo);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> srlist = new ArrayList<Map<String, Object>>();
        for (PinballScoreRewardView sv : r.scoreRewards) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("score", sv.score);
            sm.put("threshold", sv.threshold);
            sm.put("claimed", sv.claimed);
            sm.put("canClaim", sv.canClaim);
            sm.put("summary", sv.summary);
            srlist.add(sm);
        }
        m.put("scoreRewards", srlist);

        List<Map<String, Object>> bplist = new ArrayList<Map<String, Object>>();
        for (PinballBpRewardView bv : r.bpRewards) {
            Map<String, Object> bm = new LinkedHashMap<String, Object>();
            bm.put("gid", bv.gid);
            bm.put("name", bv.name);
            bm.put("threshold", bv.threshold);
            bm.put("claimed", bv.claimed);
            bm.put("canClaim", bv.canClaim);
            bm.put("summary", bv.summary);
            bplist.add(bm);
        }
        m.put("bpRewards", bplist);

        List<Map<String, Object>> shlist = new ArrayList<Map<String, Object>>();
        for (PinballShopItemView iv : r.shopItems) {
            Map<String, Object> im = new LinkedHashMap<String, Object>();
            im.put("id", iv.id);
            im.put("name", iv.name);
            im.put("costScore", iv.costScore);
            im.put("stock", iv.stock);
            im.put("maxStock", iv.maxStock);
            im.put("bought", iv.bought);
            im.put("summary", iv.summary);
            shlist.add(im);
        }
        m.put("shopItems", shlist);

        List<Map<String, Object>> rklist = new ArrayList<Map<String, Object>>();
        for (Stage3RankRow rr : r.ranks) {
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

    public Map<String, Object> packDigOres(DigOresResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("pickaxes", r.pickaxes);
        m.put("depth", r.depth);
        m.put("score", r.score);
        m.put("dtLevel", r.dtLevel);
        m.put("bpUnlocked", r.bpUnlocked);
        m.put("guideDone", r.guideDone);
        m.put("digCostMojo", r.digCostMojo);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> glist = new ArrayList<Map<String, Object>>();
        for (DigCellView cv : r.grid) {
            Map<String, Object> cm = new LinkedHashMap<String, Object>();
            cm.put("x", cv.x);
            cm.put("y", cv.y);
            cm.put("opened", cv.opened);
            cm.put("oreType", cv.oreType);
            cm.put("rewardScore", cv.rewardScore);
            glist.add(cm);
        }
        m.put("grid", glist);

        List<Map<String, Object>> drlist = new ArrayList<Map<String, Object>>();
        for (DigDepthRewardView dv : r.depthRewards) {
            Map<String, Object> dm = new LinkedHashMap<String, Object>();
            dm.put("depth", dv.depth);
            dm.put("threshold", dv.threshold);
            dm.put("claimed", dv.claimed);
            dm.put("canClaim", dv.canClaim);
            dm.put("summary", dv.summary);
            drlist.add(dm);
        }
        m.put("depthRewards", drlist);

        List<Map<String, Object>> srlist = new ArrayList<Map<String, Object>>();
        for (DigScoreRewardView sv : r.scoreRewards) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("score", sv.score);
            sm.put("threshold", sv.threshold);
            sm.put("claimed", sv.claimed);
            sm.put("canClaim", sv.canClaim);
            sm.put("summary", sv.summary);
            srlist.add(sm);
        }
        m.put("scoreRewards", srlist);

        List<Map<String, Object>> bplist = new ArrayList<Map<String, Object>>();
        for (DigBpRewardView bv : r.bpRewards) {
            Map<String, Object> bm = new LinkedHashMap<String, Object>();
            bm.put("gid", bv.gid);
            bm.put("name", bv.name);
            bm.put("threshold", bv.threshold);
            bm.put("claimed", bv.claimed);
            bm.put("canClaim", bv.canClaim);
            bm.put("summary", bv.summary);
            bplist.add(bm);
        }
        m.put("bpRewards", bplist);

        List<Map<String, Object>> dtclist = new ArrayList<Map<String, Object>>();
        for (DtCellView cv : r.dtCells) {
            Map<String, Object> cm = new LinkedHashMap<String, Object>();
            cm.put("idx", cv.idx);
            cm.put("opened", cv.opened);
            cm.put("rewardType", cv.rewardType);
            dtclist.add(cm);
        }
        m.put("dtCells", dtclist);

        List<Map<String, Object>> dtslist = new ArrayList<Map<String, Object>>();
        for (DtStageView sv : r.dtStages) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("level", sv.level);
            sm.put("threshold", sv.threshold);
            sm.put("claimed", sv.claimed);
            sm.put("canClaim", sv.canClaim);
            sm.put("summary", sv.summary);
            dtslist.add(sm);
        }
        m.put("dtStages", dtslist);

        List<Map<String, Object>> rklist = new ArrayList<Map<String, Object>>();
        for (Stage3RankRow rr : r.ranks) {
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

    public Map<String, Object> packTlous(TlousResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("mainMaxStage", r.mainMaxStage);
        m.put("activeMode", r.activeMode);
        m.put("activeStage", r.activeStage);
        m.put("dailyAttempts", r.dailyAttempts);
        m.put("maxDailyAttempts", r.maxDailyAttempts);
        m.put("redCount", r.redCount);
        m.put("rwSummary", formatRewardSummary(r.grantedRewards));

        List<Map<String, Object>> mlist = new ArrayList<Map<String, Object>>();
        for (TlousStageView sv : r.mainStages) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("stage", sv.stage);
            sm.put("name", sv.name);
            sm.put("unlocked", sv.unlocked);
            sm.put("passed", sv.passed);
            sm.put("rewarded", sv.rewarded);
            sm.put("canClaim", sv.canClaim);
            sm.put("summary", sv.summary);
            mlist.add(sm);
        }
        m.put("mainStages", mlist);

        List<Map<String, Object>> clist = new ArrayList<Map<String, Object>>();
        for (TlousStageView sv : r.challStages) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("stage", sv.stage);
            sm.put("name", sv.name);
            sm.put("groupId", sv.groupId);
            sm.put("unlocked", sv.unlocked);
            sm.put("passed", sv.passed);
            sm.put("rewarded", sv.rewarded);
            sm.put("canClaim", sv.canClaim);
            sm.put("summary", sv.summary);
            clist.add(sm);
        }
        m.put("challStages", clist);

        List<Map<String, Object>> cglist = new ArrayList<Map<String, Object>>();
        for (TlousGroupView gv : r.challGroups) {
            Map<String, Object> gm = new LinkedHashMap<String, Object>();
            gm.put("groupId", gv.groupId);
            gm.put("name", gv.name);
            gm.put("claimed", gv.claimed);
            gm.put("canClaim", gv.canClaim);
            gm.put("summary", gv.summary);
            cglist.add(gm);
        }
        m.put("challGroups", cglist);

        List<Map<String, Object>> glist = new ArrayList<Map<String, Object>>();
        for (TlousStageView sv : r.glevelStages) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("stage", sv.stage);
            sm.put("name", sv.name);
            sm.put("unlocked", sv.unlocked);
            sm.put("passed", sv.passed);
            sm.put("rewarded", sv.rewarded);
            sm.put("canClaim", sv.canClaim);
            sm.put("summary", sv.summary);
            glist.add(sm);
        }
        m.put("glevelStages", glist);
        return m;
    }
}
