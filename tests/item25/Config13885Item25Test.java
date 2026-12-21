import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import org.msgpack.type.Value;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.ServerEnums.TutorialType;
import com.camelgames.doomsdayserver.GameMysqlProvider;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.StageTaskConf;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult;
import com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service;
import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreatePaymentOrder;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPay3PartyReceipt;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TutorialService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpireNotificationActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.items.processor.box.HeroPieceBoxProcessor;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.tools.Time;

/**
 * Isolated verification suite for Item 25:
 *   1. Protected 6-anchor SHA-256 immutability (item.xml, hero.xml, warrior.xml, params.xml, fund_payment.xml, mojo_payment.xml).
 *   2. StageTask Map0 / Map1 separation (209/209 exact official match on stage_task_c & stage_task_c1) + reload() idempotency.
 *   3. Item runtime official patches (67240183 43-entry pool + s_ratio, 67240139 14-entry s_ratio, 16 new GID qualities, 67502365 can_uip).
 *   4. Alliance skill (160 lvls) & Alliance tech (765 lvls) + g_l_c / g_l_c1 (47/47 rows incl. -1 & 35..46).
 *   5. Other P1 static alignments: block (gid=30), deco_block (1224 ints), same_gids (52 official keys, 0 dups),
 *      stage_plot_c (690 rows), mapbuilding (+9 rows), building.preb1 (693 lvls), global (13 missing keys + 6 value fixes),
 *      tutorials / tutorials1 (guide091 & guide116 UI paths).
 *   6. Real isolated MySQL runtime tests:
 *      - Sandbox flower purchase (6310092) grants 67502349/67502354/67502352 at lv0, verifiable via ItemConfManager & consumable via 2-arg Reward;
 *      - HeroPieceBox 67240183 real draws via HeroPieceBoxProcessor hit all 4 newly added fragments (67698804/67698807/67698811/67698813);
 *      - 3075 tactical item shop official pricing (553648130 gold=500 then p=[20,25,30,35,40]; 553648131..135 p=[60/60/30/180/50]),
 *        useLimit enforcement, zero-cost exploit blocking, concurrent buy serialization, and post-charge persistence failure rollback.
 */
public class Config13885Item25Test {

    private static final AtomicLong MOCK_CLOCK = new AtomicLong(1_800_000_000L);
    private static final AtomicBoolean FAIL_NEXT_SAVE = new AtomicBoolean(false);
    private static int PASS_COUNT = 0;

    static class TestableWave53AService extends Batch6Wave53AService {
        @Override
        protected long currentTimeSec() {
            return MOCK_CLOCK.get();
        }

        @Override
        protected void saveCampaignFight(CampaignFightState s) {
            if (FAIL_NEXT_SAVE.compareAndSet(true, false)) {
                throw new DataAccessResourceFailureException("Simulated post-charge DB persistence failure");
            }
            super.saveCampaignFight(s);
        }
    }

    private static void require(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("Config13885Item25Test FAILED: " + msg);
        }
    }

    private static void pass(String name, String detail) {
        PASS_COUNT++;
        System.out.println("PASS [" + PASS_COUNT + "] " + name + ": " + detail);
    }

    private static String ensureTrailingSlash(String p) {
        String n = new File(p).getAbsolutePath().replace('\\', '/');
        return n.endsWith("/") ? n : (n + "/");
    }

    private static String readUtf8(File f) throws Exception {
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    private static String sha256Hex(File f) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] data = Files.readAllBytes(f.toPath());
        byte[] dig = md.digest(data);
        StringBuilder sb = new StringBuilder(dig.length * 2);
        for (byte b : dig) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    private static JSONObject packToJsonObject(Object msg) throws Exception {
        byte[] bytes = MyMessagePack.getInstance().write(msg);
        Value v = MyMessagePack.getInstance().read(bytes);
        return JSON.parseObject(v.toString());
    }

    private static void assertIntListEq(String label, JSONArray expected, JSONArray actual) {
        require(expected != null && actual != null, label + " null: exp=" + expected + " act=" + actual);
        require(expected.size() == actual.size(), label + " size mismatch: exp=" + expected.size() + " act=" + actual.size());
        for (int i = 0; i < expected.size(); i++) {
            require(expected.getIntValue(i) == actual.getIntValue(i),
                    label + "[" + i + "] mismatch: exp=" + expected.get(i) + " act=" + actual.get(i));
        }
    }

    // ==================== Part 1: Controlled Assembly, Anchors & Official JSON Wire Verification ====================

    private static void verifyStaticConfigs(String assembledConfDir, File manifestFile, File officialDir) throws Exception {
        // 1. Verify all 6 protected anchors in assembled conf match manifest.json byte-for-byte
        JSONObject manifest = JSON.parseObject(readUtf8(manifestFile));
        JSONObject anchors = manifest.getJSONObject("protected_repo_anchors");
        require(anchors != null && anchors.size() == 6, "Expected 6 protected_repo_anchors");
        for (String rel : anchors.keySet()) {
            String expSha = anchors.getJSONObject(rel).getString("sha256");
            File fp = new File(assembledConfDir, rel);
            require(fp.isFile(), "Missing anchor file: " + fp);
            String actSha = sha256Hex(fp);
            require(expSha.equals(actSha), "Protected anchor SHA mismatch for " + rel + ": exp=" + expSha + " act=" + actSha);
        }
        pass("protected_6_anchors", "All 6 protected repo anchors (incl. item.xml & params.xml) SHA-256 unchanged");

        // 2. Initialize ConfigManager on assembled conf and serialize Conf wire payload
        XMLConfigLoader.path = ensureTrailingSlash(assembledConfDir);
        ConfigManager cm = new ConfigManager();
        cm.init();
        Conf conf = cm.getConf();
        require(conf != null, "ConfigManager.getConf() is null");
        JSONObject wire = packToJsonObject(conf);

        // 3. StageTask Map0 / Map1 separation & exact match with official stage_task_c / stage_task_c1
        Map<Integer, StageTaskConf> map0 = cm.getStageTaskConfMapForLoad(0);
        Map<Integer, StageTaskConf> map1 = cm.getStageTaskConfMapForLoad(1);
        require(map0.size() == 209 && map1.size() == 209,
                "Expected Map0=209 & Map1=209, got Map0=" + map0.size() + " Map1=" + map1.size());
        int typeCnt0 = 0;
        for (List<StageTaskConf> l : cm.getStageTaskTypetoMapForLoad(0).values()) typeCnt0 += l.size();
        int typeCnt1 = 0;
        for (List<StageTaskConf> l : cm.getStageTaskTypetoMapForLoad(1).values()) typeCnt1 += l.size();
        require(typeCnt0 == 209 && typeCnt1 == 209,
                "Expected typeToMap0=209 & typeToMap1=209, got " + typeCnt0 + " / " + typeCnt1);
        verifyStageTaskTable("stage_task_c", JSON.parseArray(readUtf8(new File(officialDir, "stage_task_c.json"))),
                wire.getJSONArray("stage_task_c"));
        verifyStageTaskTable("stage_task_c1", JSON.parseArray(readUtf8(new File(officialDir, "stage_task_c1.json"))),
                wire.getJSONArray("stage_task_c1"));
        pass("stage_task_map0_map1", "Map0(209) & Map1(209) separated, typeToMaps=209/209, exact match on stage_task_c & stage_task_c1 (incl. 1020/1030/1050/2050/29050)");

        // 4. Items runtime patches: 67240183 (43 entries), 67240139 (14 s_ratio), 16 new GIDs quality, 67502365 can_uip
        JSONArray offItems = JSON.parseArray(readUtf8(new File(officialDir, "items.json")));
        Map<Integer, JSONObject> offItemMap = new HashMap<Integer, JSONObject>();
        for (int i = 0; i < offItems.size(); i++) {
            JSONObject o = offItems.getJSONObject(i);
            offItemMap.put(o.getIntValue("gid"), o);
        }
        JSONArray wireItems = wire.getJSONArray("items");
        Map<Integer, JSONObject> wireItemMap = new HashMap<Integer, JSONObject>();
        for (int i = 0; i < wireItems.size(); i++) {
            JSONObject w = wireItems.getJSONObject(i);
            wireItemMap.put(w.getIntValue("gid"), w);
        }
        // 67240183
        JSONObject off183 = offItemMap.get(67240183).getJSONArray("lvs").getJSONObject(0);
        JSONObject act183 = wireItemMap.get(67240183).getJSONArray("lvs").getJSONObject(0);
        require(off183.getString("ev2").equals(act183.getString("ev2")),
                "67240183 ev2 mismatch with official 43-entry pool");
        JSONArray sr183 = act183.getJSONArray("s_ratio");
        require(sr183 != null && sr183.size() == 43, "67240183 s_ratio expected 43, got " + (sr183 == null ? -1 : sr183.size()));
        Set<Integer> poolGids = new HashSet<Integer>();
        for (int i = 0; i < sr183.size(); i++) {
            poolGids.add(sr183.getJSONObject(i).getJSONObject("r").getIntValue("t"));
        }
        for (int frag : new int[] { 67698804, 67698807, 67698811, 67698813 }) {
            require(poolGids.contains(frag), "67240183 s_ratio missing fragment " + frag);
        }
        ItemConf.ItemLevelConf lv183 = ItemConfManager.getInstance().getItemLevelConf(67240183, 0);
        require(lv183 != null && lv183.getEffects2().size() == 43 * 4, "67240183 effects2 expected 172 ints");
        int weightSum = 0;
        for (int i = 3; i < lv183.getEffects2().size(); i += 4) {
            weightSum += lv183.getEffects2().get(i).intValue();
        }
        require(weightSum == 5065, "67240183 total weight expected 5065, got " + weightSum);
        // 67240139
        JSONArray sr139 = wireItemMap.get(67240139).getJSONArray("lvs").getJSONObject(0).getJSONArray("s_ratio");
        require(sr139 != null && sr139.size() == 14, "67240139 s_ratio expected 14, got " + (sr139 == null ? -1 : sr139.size()));
        // 16 newly added GIDs quality + 67502365 can_uip
        int[] fixed16 = new int[] {
                67240415, 67240416, 67240449, 67240450, 67240451, 67240454, 67240455, 67240456,
                67240457, 67502357, 67502358, 67502359, 67502361, 67502365, 67502366, 67502367
        };
        for (int g : fixed16) {
            int expQ = offItemMap.get(g).getJSONArray("lvs").getJSONObject(0).getIntValue("q");
            int actQ = wireItemMap.get(g).getJSONArray("lvs").getJSONObject(0).getIntValue("q");
            require(expQ == actQ, "Item " + g + " lv0 quality mismatch: exp=" + expQ + " act=" + actQ);
        }
        require(wireItemMap.get(67502365).getBooleanValue("can_uip"), "67502365 can_uip expected true");
        // Verify all 649 official GIDs & 1102 level keys exist in ItemConfManager
        int checkedLevelKeys = 0;
        for (JSONObject offIt : offItemMap.values()) {
            int g = offIt.getIntValue("gid");
            JSONArray lvs = offIt.getJSONArray("lvs");
            for (int j = 0; j < lvs.size(); j++) {
                int lv = lvs.getJSONObject(j).getIntValue("lv");
                require(ItemConfManager.getInstance().getItemLevelConf(g, lv) != null,
                        "ItemConfManager missing official key gid=" + g + " lv=" + lv);
                checkedLevelKeys++;
            }
        }
        require(checkedLevelKeys == 1102, "Expected 1102 official item level keys, checked=" + checkedLevelKeys);
        pass("items_runtime_patches", "67240183(43 entries, weight=5065), 67240139(14 s_ratio), 16 new-GID qualities, 67502365 can_uip=true, 649 GIDs/1102 level keys verified");

        // 5. Alliance skill (160 levels) & Alliance tech (765 levels)
        verifyAllianceSkill(JSON.parseArray(readUtf8(new File(officialDir, "alliance_hieron_skill.json"))),
                wire.getJSONArray("alliance_hieron_skill"));
        verifyAllianceTech(JSON.parseArray(readUtf8(new File(officialDir, "alliance_tech.json"))),
                wire.getJSONArray("alliance_tech"));
        pass("alliance_skill_and_tech", "alliance_hieron_skill=12x/160 lvls & alliance_tech=25x/765 lvls 100% exact official match");

        // 6. g_l_c & g_l_c1 (47/47 rows incl. -1 & 35..46)
        verifyGLevelTable("g_l_c", JSON.parseArray(readUtf8(new File(officialDir, "g_l_c.json"))), wire.getJSONArray("g_l_c"));
        verifyGLevelTable("g_l_c1", JSON.parseArray(readUtf8(new File(officialDir, "g_l_c1.json"))), wire.getJSONArray("g_l_c1"));
        pass("g_l_c_and_g_l_c1", "g_l_c(47) & g_l_c1(47) exact field-by-field match with official 1.3.885 JSON (incl. -1 & 35..46)");

        // 7. block (gid=30), deco_block (1224 ints), same_gids (52 official keys), stage_plot_c (690 rows), mapbuilding (+9 rows)
        JSONArray expBlock = JSON.parseArray(readUtf8(new File(officialDir, "block.json")));
        JSONArray actBlock = wire.getJSONArray("block");
        require(expBlock.size() == 29 && actBlock.size() == 29, "block expected 29, got " + actBlock.size());
        Map<Integer, JSONObject> actBlockByGid = indexByInt(actBlock, "gid");
        JSONObject b30 = actBlockByGid.get(30);
        require(b30 != null && b30.getIntValue("lv") == 12 && b30.getJSONArray("pos").getIntValue(0) == 14
                && b30.getJSONArray("b").getIntValue(0) == 16842797, "block gid=30 mismatch: " + b30);
        assertIntListEq("deco_block", JSON.parseArray(readUtf8(new File(officialDir, "deco_block.json"))),
                wire.getJSONArray("deco_block"));
        JSONArray expSame = JSON.parseArray(readUtf8(new File(officialDir, "same_gids.json")));
        Map<Integer, JSONObject> actSameByGid = indexByInt(wire.getJSONArray("same_gids"), "gid");
        require(actSameByGid.size() == wire.getJSONArray("same_gids").size(), "same_gids has duplicate GIDs");
        for (int i = 0; i < expSame.size(); i++) {
            JSONObject e = expSame.getJSONObject(i);
            JSONObject a = actSameByGid.get(e.getIntValue("gid"));
            require(a != null, "same_gids missing official gid=" + e.getIntValue("gid"));
            assertIntListEq("same_gids." + e.getIntValue("gid"), e.getJSONArray("same_gid"), a.getJSONArray("same_gid"));
        }
        JSONArray expPlot = JSON.parseArray(readUtf8(new File(officialDir, "stage_plot_c.json")));
        JSONArray actPlot = wire.getJSONArray("stage_plot_c");
        require(actPlot.size() == 690, "stage_plot_c expected 690, got " + actPlot.size());
        Map<Integer, JSONObject> actPlotById = indexByInt(actPlot, "id");
        for (int i = 0; i < expPlot.size(); i++) {
            JSONObject e = expPlot.getJSONObject(i);
            JSONObject a = actPlotById.get(e.getIntValue("id"));
            require(a != null && e.getIntValue("gid") == a.getIntValue("gid")
                    && e.getIntValue("s") == a.getIntValue("s")
                    && e.getIntValue("n_s") == a.getIntValue("n_s")
                    && e.getString("text").equals(a.getString("text"))
                    && e.getString("n").equals(a.getString("n"))
                    && e.getIntValue("l") == a.getIntValue("l")
                    && e.getIntValue("m") == a.getIntValue("m")
                    && e.getIntValue("r") == a.getIntValue("r")
                    && e.getIntValue("l_d") == a.getIntValue("l_d")
                    && e.getString("f").equals(a.getString("f"))
                    && e.getString("s_e").equals(a.getString("s_e")),
                    "stage_plot_c mismatch at id=" + e.getIntValue("id"));
        }
        JSONArray actMb = wire.getJSONArray("mapbuilding");
        require(actMb.size() == 319, "mapbuilding expected 319 (310 + 9 official non-NPC rows), got " + actMb.size());
        Set<Integer> mbGids = new HashSet<Integer>();
        for (int i = 0; i < actMb.size(); i++) mbGids.add(actMb.getJSONObject(i).getIntValue("gid"));
        for (int g : new int[] { 17039465, 17039466, 17039467, 17039468 }) {
            require(mbGids.contains(g), "mapbuilding missing gid " + g);
        }
        pass("p1_static_tables", "block(29, +gid30), deco_block(1224), same_gids(52 official + 5 local, 0 dup), stage_plot_c(690), mapbuilding(319) verified");

        // 8. building.preb1 (693/693 exact match)
        JSONArray expBld = JSON.parseArray(readUtf8(new File(officialDir, "building.json")));
        Map<Integer, JSONObject> actBldByGid = indexByInt(wire.getJSONArray("building"), "gid");
        int checkedBldLvs = 0;
        for (int i = 0; i < expBld.size(); i++) {
            JSONObject eb = expBld.getJSONObject(i);
            JSONObject ab = actBldByGid.get(eb.getIntValue("gid"));
            require(ab != null, "building missing gid=" + eb.getIntValue("gid"));
            Map<Integer, JSONObject> actLvByLv = indexByInt(ab.getJSONArray("lvs"), "lv");
            JSONArray elvs = eb.getJSONArray("lvs");
            for (int j = 0; j < elvs.size(); j++) {
                JSONObject elv = elvs.getJSONObject(j);
                JSONObject alv = actLvByLv.get(elv.getIntValue("lv"));
                require(alv != null, "building " + eb.getIntValue("gid") + " missing lv=" + elv.getIntValue("lv"));
                assertIntListEq("building." + eb.getIntValue("gid") + ".lv" + elv.getIntValue("lv") + ".preb1",
                        elv.getJSONArray("preb1"), alv.getJSONArray("preb1"));
                checkedBldLvs++;
            }
        }
        require(checkedBldLvs == 693, "Expected 693 building levels, checked=" + checkedBldLvs);
        pass("building_preb1", "693/693 building levels preb1 exact official match");

        // 9. global (13 missing top-level keys + 6 value fixes)
        JSONObject expGlobal = JSON.parseObject(readUtf8(new File(officialDir, "global.json")));
        JSONObject actGlobal = wire.getJSONObject("global");
        for (String ik : Arrays.asList("ar_t", "hro", "ps_cd", "ps_cll", "ps_d", "s_h_bl", "s_h_ds_l", "spcl")) {
            require(actGlobal.containsKey(ik) && expGlobal.getIntValue(ik) == actGlobal.getIntValue(ik),
                    "global." + ik + " mismatch: exp=" + expGlobal.get(ik) + " act=" + actGlobal.get(ik));
        }
        require(expGlobal.getString("fpp").equals(actGlobal.getString("fpp")), "global.fpp mismatch");
        for (String lk : Arrays.asList("m_wc_e", "ps_e", "sh_o_l", "u_f_s", "t_t_s1")) {
            assertIntListEq("global." + lk, expGlobal.getJSONArray(lk), actGlobal.getJSONArray(lk));
        }
        for (String fk : Arrays.asList("t_h_a", "t_h_a1", "t_h_h", "t_h_h1")) {
            JSONArray ea = expGlobal.getJSONArray(fk);
            JSONArray aa = actGlobal.getJSONArray(fk);
            require(ea.size() == aa.size(), "global." + fk + " size mismatch");
            for (int i = 0; i < ea.size(); i++) {
                require(Math.abs(ea.getDoubleValue(i) - aa.getDoubleValue(i)) < 1e-6,
                        "global." + fk + "[" + i + "] mismatch: exp=" + ea.get(i) + " act=" + aa.get(i));
            }
        }
        JSONArray expWcr = expGlobal.getJSONArray("wc_f_r");
        JSONArray actWcr = actGlobal.getJSONArray("wc_f_r");
        require(expWcr.size() == actWcr.size(), "global.wc_f_r size mismatch");
        for (int i = 0; i < expWcr.size(); i++) {
            JSONObject e = expWcr.getJSONObject(i);
            JSONObject a = actWcr.getJSONObject(i);
            require(e.getIntValue("t") == a.getIntValue("t") && e.getIntValue("l") == a.getIntValue("l")
                    && e.getIntValue("c") == a.getIntValue("c"), "global.wc_f_r[" + i + "] mismatch");
        }
        pass("global_13keys_and_6values", "13 previously missing global keys + 6 value fixes (wc_f_r & TLOZ params) exact official match");

        // 10. tutorials & tutorials1 (guide091 & guide116 semantic alignment)
        verifyTutorialSemantic("tutorials", JSON.parseArray(readUtf8(new File(officialDir, "tutorials.json"))),
                wire.getJSONArray("tutorials"), new int[] { 10000091, 10000115 });
        verifyTutorialSemantic("tutorials1", JSON.parseArray(readUtf8(new File(officialDir, "tutorials1.json"))),
                wire.getJSONArray("tutorials1"), new int[] { 30000091, 30000115 });
        pass("tutorials_guide091_guide116", "tutorials & tutorials1 IDs 10000091/10000115/30000091/30000115 JSON-semantic aligned");

        // 11. ConfigManager.reload() idempotency (no duplicate item levels or stageTask rows)
        cm.reload();
        require(cm.getItemConfMap().size() == 677, "After reload itemConfMap size expected 677, got " + cm.getItemConfMap().size());
        require(cm.getItemConfMap().get(67240183).getLevelConfs().size() == 1, "After reload 67240183 duplicated levelConfs");
        require(cm.getStageTaskConfMapForLoad(0).size() == 209 && cm.getStageTaskConfMapForLoad(1).size() == 209,
                "After reload stageTaskMap0/1 size drifted");
        int reloadType0 = 0;
        for (List<StageTaskConf> l : cm.getStageTaskTypetoMapForLoad(0).values()) reloadType0 += l.size();
        int reloadType1 = 0;
        for (List<StageTaskConf> l : cm.getStageTaskTypetoMapForLoad(1).values()) reloadType1 += l.size();
        require(reloadType0 == 209 && reloadType1 == 209,
                "After reload stageTaskTypetoMap0/1 duplicated: " + reloadType0 + " / " + reloadType1);
        pass("config_reload_idempotency", "reload() keeps itemConfMap(677), 67240183(1 lv), stageTaskMap0/1(209/209), typeToMap0/1(209/209)");
    }

    private static Map<Integer, JSONObject> indexByInt(JSONArray arr, String key) {
        Map<Integer, JSONObject> map = new HashMap<Integer, JSONObject>();
        for (int i = 0; i < arr.size(); i++) {
            JSONObject o = arr.getJSONObject(i);
            map.put(o.getIntValue(key), o);
        }
        return map;
    }

    private static void verifyStageTaskTable(String label, JSONArray exp, JSONArray act) {
        require(act != null && exp.size() == act.size(), label + " size mismatch: exp=" + exp.size() + " act=" + (act == null ? -1 : act.size()));
        Map<Integer, JSONObject> actMap = indexByInt(act, "id");
        for (int i = 0; i < exp.size(); i++) {
            JSONObject e = exp.getJSONObject(i);
            int id = e.getIntValue("id");
            JSONObject a = actMap.get(id);
            require(a != null, label + " missing id=" + id);
            require(e.getIntValue("gr") == a.getIntValue("gr")
                    && e.getIntValue("o") == a.getIntValue("o")
                    && e.getIntValue("e") == a.getIntValue("e")
                    && e.getIntValue("g") == a.getIntValue("g"),
                    label + " mismatch at id=" + id + " exp=" + e + " act=" + a);
        }
    }

    private static void verifyAllianceSkill(JSONArray exp, JSONArray act) {
        require(act != null && exp.size() == act.size(), "alliance_hieron_skill group count mismatch");
        Map<Integer, JSONObject> actMap = indexByInt(act, "gid");
        int totalLvs = 0;
        for (int i = 0; i < exp.size(); i++) {
            JSONObject eg = exp.getJSONObject(i);
            JSONObject ag = actMap.get(eg.getIntValue("gid"));
            require(ag != null && eg.getIntValue("t") == ag.getIntValue("t"), "alliance_hieron_skill mismatch gid=" + eg.getIntValue("gid"));
            JSONArray elcf = eg.getJSONArray("lcf");
            JSONArray alcf = ag.getJSONArray("lcf");
            require(elcf.size() == alcf.size(), "alliance_hieron_skill lcf size mismatch gid=" + eg.getIntValue("gid"));
            for (int j = 0; j < elcf.size(); j++) {
                JSONObject e = elcf.getJSONObject(j);
                JSONObject a = alcf.getJSONObject(j);
                for (String k : Arrays.asList("l", "eid", "ev", "et", "cd", "cp", "xp")) {
                    require(e.getIntValue(k) == a.getIntValue(k),
                            "alliance_hieron_skill gid=" + eg.getIntValue("gid") + " lv=" + j + " field=" + k);
                }
                totalLvs++;
            }
        }
        require(totalLvs == 160, "alliance_hieron_skill expected 160 total levels, got " + totalLvs);
    }

    private static void verifyAllianceTech(JSONArray exp, JSONArray act) {
        require(act != null && exp.size() == act.size(), "alliance_tech group count mismatch");
        Map<Integer, JSONObject> actMap = indexByInt(act, "gid");
        int totalLvs = 0;
        for (int i = 0; i < exp.size(); i++) {
            JSONObject eg = exp.getJSONObject(i);
            JSONObject ag = actMap.get(eg.getIntValue("gid"));
            require(ag != null && eg.getIntValue("bg") == ag.getIntValue("bg")
                    && eg.getString("icon").equals(ag.getString("icon")),
                    "alliance_tech top mismatch gid=" + eg.getIntValue("gid"));
            JSONArray elcf = eg.getJSONArray("lcf");
            JSONArray alcf = ag.getJSONArray("lcf");
            require(elcf.size() == alcf.size(), "alliance_tech lcf size mismatch gid=" + eg.getIntValue("gid"));
            for (int j = 0; j < elcf.size(); j++) {
                JSONObject e = elcf.getJSONObject(j);
                JSONObject a = alcf.getJSONObject(j);
                for (String k : Arrays.asList("lvl", "xp", "nr", "sdr", "sdm", "eg", "ev", "mdl")) {
                    require(e.getIntValue(k) == a.getIntValue(k),
                            "alliance_tech gid=" + eg.getIntValue("gid") + " lv=" + j + " field=" + k);
                }
                totalLvs++;
            }
        }
        require(totalLvs == 765, "alliance_tech expected 765 total levels, got " + totalLvs);
    }

    private static void verifyGLevelTable(String label, JSONArray exp, JSONArray act) {
        require(act != null && exp.size() == 47 && act.size() == 47,
                label + " expected 47 rows, got " + (act == null ? -1 : act.size()));
        for (int i = 0; i < exp.size(); i++) {
            JSONObject e = exp.getJSONObject(i);
            JSONObject a = act.getJSONObject(i);
            for (String k : Arrays.asList("id", "grp", "l_t", "ty", "t_l")) {
                require(e.getIntValue(k) == a.getIntValue(k), label + "[" + i + "]." + k + " mismatch");
            }
            assertIntListEq(label + "[" + i + "].ul", e.getJSONArray("ul"), a.getJSONArray("ul"));
            JSONArray er = e.getJSONArray("re");
            JSONArray ar = a.getJSONArray("re");
            require(er.size() == ar.size(), label + "[" + i + "].re size mismatch");
            for (int j = 0; j < er.size(); j++) {
                JSONObject erj = er.getJSONObject(j);
                JSONObject arj = ar.getJSONObject(j);
                require(erj.getIntValue("t") == arj.getIntValue("t")
                        && erj.getIntValue("l") == arj.getIntValue("l")
                        && erj.getIntValue("c") == arj.getIntValue("c"),
                        label + "[" + i + "].re[" + j + "] mismatch");
            }
        }
    }

    private static void verifyTutorialSemantic(String label, JSONArray exp, JSONArray act, int[] targetIds) {
        Map<Integer, JSONObject> expMap = indexByInt(exp, "id");
        Map<Integer, JSONObject> actMap = indexByInt(act, "id");
        for (int id : targetIds) {
            JSONArray etc = expMap.get(id).getJSONArray("tc");
            JSONArray atc = actMap.get(id).getJSONArray("tc");
            require(etc.size() == atc.size() && etc.size() > 0, label + " id=" + id + " tc size mismatch");
            JSONArray ej = JSON.parseArray(etc.getString(0).trim());
            JSONArray aj = JSON.parseArray(atc.getString(0).trim());
            require(ej.equals(aj), label + " id=" + id + " tc semantic mismatch:\n  exp=" + ej + "\n  act=" + aj);
        }
    }

    // ==================== Part 2: Isolated MySQL Runtime Tests ====================

    private static JdbcTemplate db;
    private static GameStorageManager storage;
    private static TestableWave53AService svc;

    private static void setField(Class<?> cls, Object target, String name, Object val) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, val);
    }

    private static void initRuntime(String expectedUuid) throws Exception {
        org.apache.log4j.BasicConfigurator.configure();
        org.apache.log4j.Logger.getRootLogger().setLevel(org.apache.log4j.Level.ERROR);

        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("com.mysql.jdbc.Driver");
        ds.setUrl("jdbc:mysql://localhost/doomsday_game1?useUnicode=true&characterEncoding=utf-8&useSSL=false&socketFactory=LocalSocket");
        ds.setUsername("root");
        db = new JdbcTemplate(ds);

        Map<String, Object> idRow = db.queryForMap(
                "SELECT @@server_uuid AS uuid, @@skip_networking AS skip_net, @@port AS port, @@socket AS sock");
        String actualUuid = String.valueOf(idRow.get("uuid"));
        require(expectedUuid.equals(actualUuid), "MySQL UUID mismatch: exp=" + expectedUuid + " act=" + actualUuid);
        require("1".equals(String.valueOf(idRow.get("skip_net"))) || Boolean.TRUE.equals(idRow.get("skip_net")),
                "MySQL skip_networking must be ON: " + idRow);
        require("0".equals(String.valueOf(idRow.get("port"))), "MySQL TCP port must be 0: " + idRow);

        ConstantConfig.server_id = 1;
        GameMysqlProvider provider = new GameMysqlProvider();
        provider.setJdbcTemplate(db);
        provider.setDisableMemcache(true);
        storage = new GameStorageManager();
        storage.setMysqlStorageProvider(provider);

        WorldEntityManager world = new WorldEntityManager();
        storage.setWorldEntityManager(world);
        WorldUserManager wm = new WorldUserManager() {
            @Override
            public WorldUser getUserRead(long id) {
                WorldUser x = new WorldUser();
                x.setId(id);
                x.setCityLevel(25);
                x.setLanguage(GameLanguage.zh_CN);
                return x;
            }
            @Override
            public boolean isLocalUser(long id) { return false; }
            @Override
            public void refreshUser(long id) {}
        };
        Field pf = WorldEntityManager.class.getDeclaredField("processors");
        pf.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> procMap = (Map<Class<?>, Object>) pf.get(world);
        procMap.put(WorldUser.class, wm);

        AccountService accSvc = new AccountService();
        setField(AccountService.class, accSvc, "storageManager", storage);
        AccountService.instance = accSvc;
        new OperateLogService() {
            @Override
            public void logRes(long id, int gid) {}
        };
        new ActivityConfManager();
        new HeroService();
        new TutorialService() {
            @Override
            public void recordTutorTask(long userId, TutorialType type, int v1, int v2) {}
            @Override
            public void recordTutorShow(long uid, TutorialType type, int gid, int value) {}
        };
        new ExpireNotificationActivityManager() {
            @Override
            public void recordItem(long id, int gid, int count) {}
        };
        new ItemService().setStorageManager(storage);
        new RewardService() {
            @Override
            protected void recordMojoSpend(int amount, UserInfo user, boolean inActivity) {}
        };
        PaymentService paySvc = new PaymentService();
        paySvc.setStorageManager(storage);
        PaymentService.instance = paySvc;

        svc = new TestableWave53AService();
    }

    private static void seedUser(long uid, String name, int paidMojo, int freeMojo) {
        storage.setOwnerDBId(UserInfo.class, uid, ConstantConfig.server_id);
        db.update("DELETE FROM doomsday_game1.user_campaign_fight WHERE user_id=?", new Object[] { uid });
        db.update("DELETE FROM doomsday_game1.item_info WHERE user_id=?", new Object[] { uid });
        db.update("DELETE FROM doomsday_game1.payment_order WHERE user_id=?", new Object[] { uid });
        db.update("DELETE FROM doomsday_game1.payment_record WHERE user_id=?", new Object[] { uid });
        db.update("DELETE FROM doomsday_game1.user_info WHERE id=?", new Object[] { uid });
        db.update("INSERT INTO doomsday_game1.user_info "
                        + "(id, name, language, stamina, level, mojo, free_mojo, create_time, server_id, login_channel, register_channel) "
                        + "VALUES (?, ?, 1, 100, 30, ?, ?, ?, 1, 'test_iso', 'test_iso')",
                new Object[] { uid, name, paidMojo, freeMojo, Time.nowInt() - 3600 });
    }

    private static int[] readDbBalances(long uid) {
        Map<String, Object> row = db.queryForMap(
                "SELECT mojo, free_mojo FROM doomsday_game1.user_info WHERE id=?", new Object[] { uid });
        int m = ((Number) row.get("mojo")).intValue();
        int f = ((Number) row.get("free_mojo")).intValue();
        return new int[] { m, f, m + f };
    }

    private static int readDbItemCount(long uid, int gid, int level) {
        List<Map<String, Object>> rows = db.queryForList(
                "SELECT count FROM doomsday_game1.item_info WHERE user_id=? AND gid=? AND level=?",
                new Object[] { uid, gid, level });
        int sum = 0;
        for (Map<String, Object> r : rows) {
            sum += ((Number) r.get("count")).intValue();
        }
        return sum;
    }

    private static JSONObject readDbBagEntry(long uid, int gid) {
        String json = (String) db.queryForObject(
                "SELECT item_bag_json FROM doomsday_game1.user_campaign_fight WHERE user_id=? AND act_id=3075001",
                new Object[] { uid }, String.class);
        JSONObject bag = JSON.parseObject(json);
        return bag.getJSONObject(String.valueOf(gid));
    }

    private static int readDbCampCoins(long uid) {
        return db.queryForInt(
                "SELECT coins FROM doomsday_game1.user_campaign_fight WHERE user_id=? AND act_id=3075001",
                new Object[] { uid });
    }

    interface TxAction<T> {
        T run(RequestContext ctx, UserInfo user) throws Exception;
    }

    private static <T> T inTx(long uid, TxAction<T> action) throws Exception {
        RequestContext ctx = RequestContext.newInstance();
        ctx.begin();
        UserInfo u = storage.getCross(UserInfo.class, uid);
        ctx.setCurrentUser(u);
        try {
            T ret = action.run(ctx, u);
            ctx.end();
            return ret;
        } catch (Throwable t) {
            ctx.fail();
            if (t instanceof RuntimeException) throw (RuntimeException) t;
            if (t instanceof Exception) throw (Exception) t;
            throw new AssertionError(t);
        } finally {
            ctx.clear();
        }
    }

    private static void testSandboxFlowerLv0GrantAndConsume() throws Exception {
        System.setProperty("aoz.sandbox.pay", "true");
        final long uid = 91001L;
        seedUser(uid, "flower_lv0_tester", 1000, 0);

        // Purchase 6310092 (flowerCoins=500, loveGifts=5, rockets=1) via real SandboxPayment13885Service
        final String[] orderIdBox = new String[1];
        inTx(uid, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                RPCCreatePaymentOrder.Request req = new RPCCreatePaymentOrder.Request();
                req.gid = 6310092;
                RPCCreatePaymentOrder.Response created = SandboxPayment13885Service.instance.createSandboxOrder(user, req);
                require(created != null && created.gameOrderId != null, "Failed to create sandbox flower order 6310092");
                orderIdBox[0] = created.gameOrderId;
                return null;
            }
        });
        RPCPay3PartyReceipt.Response r1 = inTx(uid, new TxAction<RPCPay3PartyReceipt.Response>() {
            @Override
            public RPCPay3PartyReceipt.Response run(RequestContext ctx, UserInfo user) {
                return SandboxPayment13885Service.instance.tryFulfill13885SandboxOrder(user, orderIdBox[0]);
            }
        });
        require(r1 != null && r1.status == 1, "Sandbox flower fulfill expected status=1, got " + (r1 == null ? null : r1.status));

        // Duplicate receipt must be idempotent (status=4, no double grant)
        RPCPay3PartyReceipt.Response r2 = inTx(uid, new TxAction<RPCPay3PartyReceipt.Response>() {
            @Override
            public RPCPay3PartyReceipt.Response run(RequestContext ctx, UserInfo user) {
                return SandboxPayment13885Service.instance.tryFulfill13885SandboxOrder(user, orderIdBox[0]);
            }
        });
        require(r2 != null && r2.status == 4, "Duplicate sandbox receipt expected status=4");

        // Verify ALL 3 flower items landed at level=0 (and 0 at level=1)
        require(readDbItemCount(uid, 67502349, 0) == 500 && readDbItemCount(uid, 67502349, 1) == 0, "67502349 lv0 mismatch");
        require(readDbItemCount(uid, 67502354, 0) == 5 && readDbItemCount(uid, 67502354, 1) == 0, "67502354 lv0 mismatch");
        require(readDbItemCount(uid, 67502352, 0) == 1 && readDbItemCount(uid, 67502352, 1) == 0, "67502352 lv0 mismatch");
        for (int fg : new int[] { 67502349, 67502354, 67502352 }) {
            require(ItemConfManager.getInstance().getItemLevelConf(fg, 0) != null, "Missing lv0 conf for " + fg);
            require(ItemConfManager.getInstance().getItemLevelConf(fg, 1) == null, "Unexpected lv1 conf for " + fg);
        }

        // Verify consumption via 2-arg Reward(gid, count) (same path as FifthAnniversaryActivityHandler) succeeds
        inTx(uid, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                RewardService.getInstance().pay(user, Arrays.asList(
                        new Reward(67502349, 100),
                        new Reward(67502354, 2),
                        new Reward(67502352, 1)));
                return null;
            }
        });
        require(readDbItemCount(uid, 67502349, 0) == 400
                && readDbItemCount(uid, 67502354, 0) == 3
                && readDbItemCount(uid, 67502352, 0) == 0,
                "Flower lv0 consumption mismatch after 2-arg Reward pay");
        pass("sandbox_flower_lv0_e2e", "Order 6310092 granted 67502349(500)/67502354(5)/67502352(1) at lv0 (0 at lv1), idempotent receipt=4, 2-arg consume succeeded");
    }

    private static void testHeroPieceBox67240183RealDraws() throws Exception {
        final long uid = 91002L;
        seedUser(uid, "box_67240183_tester", 0, 0);
        // Grant 5000 boxes and open via real HeroPieceBoxProcessor (each of the 4 new fragments has p=15/5065 ≈ 0.296%, E[hits] ≈ 14.8, P(miss) < 3.7e-7)
        final HeroPieceBoxProcessor proc = new HeroPieceBoxProcessor();
        inTx(uid, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                RewardService.getInstance().giveReward(user, 67240183, 0, 5000);
                return null;
            }
        });
        @SuppressWarnings("unchecked")
        List<Reward> drawn = inTx(uid, new TxAction<List<Reward>>() {
            @Override
            public List<Reward> run(RequestContext ctx, UserInfo user) {
                return (List<Reward>) proc.use(uid, 67240183, 0, 5000);
            }
        });
        Map<Integer, Integer> hitCounts = new HashMap<Integer, Integer>();
        for (Reward r : drawn) {
            hitCounts.put(r.getId(), hitCounts.getOrDefault(r.getId(), 0) + r.getCount());
        }
        int totalDrawn = 0;
        for (int c : hitCounts.values()) totalDrawn += c;
        require(totalDrawn == 5000, "Expected 5000 drawn fragments, got " + totalDrawn);
        StringBuilder sb = new StringBuilder();
        for (int frag : new int[] { 67698804, 67698807, 67698811, 67698813 }) {
            int cnt = hitCounts.getOrDefault(frag, 0);
            int dbCnt = readDbItemCount(uid, frag, 0);
            require(cnt > 0 && dbCnt == cnt, "Fragment " + frag + " not drawn/persisted: drawn=" + cnt + " db=" + dbCnt);
            sb.append(frag).append("=").append(cnt).append(" ");
        }
        pass("hero_piece_box_67240183_draws", "5000 real draws hit all 4 new fragments at lv0: " + sb.toString().trim());
    }

    private static void testCampWar3075ItemShopPricingTxAndRollback() throws Exception {
        final long uid = 91003L;
        seedUser(uid, "cf_shop_tester", 400, 99); // total 499 (< 500)
        inTx(uid, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                return svc.queryCampaignFightInfo(user, 0L);
            }
        });
        // Set exact initial coins = 500 & explicit zeroed bag entry (non-empty JSON so buildDefaultCampItemBag does not refill)
        db.update("UPDATE doomsday_game1.user_campaign_fight SET coins=500, item_bag_json='{\"553648130\":{\"c\":0,\"b\":0,\"u\":0}}' WHERE user_id=? AND act_id=3075001",
                new Object[] { uid });

        // 1. Invalid gid / count / gold-tier multi-buy / insufficient gold (499 < 500) ALL rejected with 0 mutation
        CampaignFightResult badGid = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, 999999, 1);
            }
        });
        CampaignFightResult badCnt = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_EXPANSION, 0);
            }
        });
        CampaignFightResult multiGold = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_EXPANSION, 2);
            }
        });
        CampaignFightResult lowGold = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_EXPANSION, 1);
            }
        });
        require(!badGid.ok && !badCnt.ok && !multiGold.ok && !lowGold.ok
                && readDbBalances(uid)[2] == 499 && readDbCampCoins(uid) == 500,
                "Invalid/insufficient gold-tier shop buys must reject with 0 charge");

        // 2. 553648130 1st purchase with exact 500 gold (paid=400, free=100) -> charges 500 gold (free first), b:0->1, c:0->1
        db.update("UPDATE doomsday_game1.user_info SET mojo=400, free_mojo=100 WHERE id=?", new Object[] { uid });
        CampaignFightResult buyGold = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_EXPANSION, 1);
            }
        });
        require(buyGold.ok && readDbBalances(uid)[2] == 0 && readDbCampCoins(uid) == 500,
                "553648130 gold tier buy failed: ok=" + buyGold.ok + " bal=" + Arrays.toString(readDbBalances(uid)));
        JSONObject e130 = readDbBagEntry(uid, Batch6Wave53AService.CF_ITEM_EXPANSION);
        require(e130.getIntValue("b") == 1 && e130.getIntValue("c") == 1, "553648130 bag after gold buy: " + e130);

        // 3. 553648130 2nd purchase -> p[0]=20 coins (500->480); then batch 5 -> 25+30+35+40+40=170 coins (480->310)
        CampaignFightResult buyP1 = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_EXPANSION, 1);
            }
        });
        require(buyP1.ok && readDbCampCoins(uid) == 480, "553648130 tier p[0] expected 480 coins, got " + readDbCampCoins(uid));
        CampaignFightResult buyP5 = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_EXPANSION, 5);
            }
        });
        require(buyP5.ok && readDbCampCoins(uid) == 310, "553648130 tiers p[1..5] expected 310 coins, got " + readDbCampCoins(uid));

        // 4. 553648131..553648135 official prices: 60, 60, 30, 180, 50 -> total 380; with 310 coins:
        //    buy 553648134 (180 -> 130), 553648131 (60 -> 70), 553648135 (50 -> 20), then 553648133 (30 > 20) MUST REJECT!
        CampaignFightResult b134 = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_WHALE, 1);
            }
        });
        CampaignFightResult b131 = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_REINFORCE, 1);
            }
        });
        CampaignFightResult b135 = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_AIRBORNE, 1);
            }
        });
        require(b134.ok && b131.ok && b135.ok && readDbCampCoins(uid) == 20,
                "Expected 20 coins left after 180+60+50, got " + readDbCampCoins(uid));
        // Even with 1000 gold, 553648133 (g_sold=false, p=30) MUST reject when coins=20 (never falls back to old price 20 or payMojo!)
        db.update("UPDATE doomsday_game1.user_info SET mojo=1000, free_mojo=0 WHERE id=?", new Object[] { uid });
        CampaignFightResult b133Rej = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_PRISM, 1);
            }
        });
        require(!b133Rej.ok && readDbCampCoins(uid) == 20 && readDbBalances(uid)[2] == 1000,
                "553648133 with coins=20 (<30) must reject without charging gold!");

        // 5. useCampaignFightItem: zero-cost exploit blocked (553648133 has c=0, coins=20 < 30 -> rejected!); useLimit enforced
        CampaignFightResult useFreeExploit = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.useCampaignFightItem(user, 0L, false, Batch6Wave53AService.CF_ITEM_PRISM, 1, 10);
            }
        });
        require(!useFreeExploit.ok && readDbCampCoins(uid) == 20 && readDbBalances(uid)[2] == 1000,
                "useCampaignFightItem must block zero-cost usage when stock=0 and coins insufficient");
        // Set 553648131 used=15 (ul=15) & c=2 -> must reject 16th use
        db.update("UPDATE doomsday_game1.user_campaign_fight SET item_bag_json=? WHERE user_id=? AND act_id=3075001",
                new Object[] { "{\"553648131\":{\"c\":2,\"b\":2,\"u\":15}}", uid });
        CampaignFightResult overLimit = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.useCampaignFightItem(user, 0L, false, Batch6Wave53AService.CF_ITEM_REINFORCE, 1, 10);
            }
        });
        require(!overLimit.ok, "useCampaignFightItem must enforce official ul=15 for 553648131");

        // 6. Post-charge persistence failure rollback (direct TX + outer TX) for gold-tier 553648130 (500 gold)
        final long uidRb = 91004L;
        seedUser(uidRb, "cf_shop_rb", 600, 100); // total 700
        inTx(uidRb, new TxAction<Object>() {
            @Override public Object run(RequestContext ctx, UserInfo user) {
                return svc.queryCampaignFightInfo(user, 0L);
            }
        });
        db.update("UPDATE doomsday_game1.user_campaign_fight SET coins=0, item_bag_json='{\"553648130\":{\"c\":0,\"b\":0,\"u\":0}}' WHERE user_id=? AND act_id=3075001",
                new Object[] { uidRb });
        // 6a: Direct standalone TX rollback
        UserInfo directUser = storage.getCross(UserInfo.class, uidRb);
        FAIL_NEXT_SAVE.set(true);
        CampaignFightResult rbDirect = svc.buyCampaignFightItem(directUser, 0L, Batch6Wave53AService.CF_ITEM_EXPANSION, 1);
        int[] balRb1 = readDbBalances(uidRb);
        JSONObject rbBag1 = readDbBagEntry(uidRb, Batch6Wave53AService.CF_ITEM_EXPANSION);
        require(!rbDirect.ok && directUser.getMojo() == 600 && directUser.getFreeMojo() == 100
                && balRb1[0] == 600 && balRb1[1] == 100
                && rbBag1 != null && rbBag1.getIntValue("b") == 0 && rbBag1.getIntValue("c") == 0,
                "Direct TX shop rollback failed: bal=" + Arrays.toString(balRb1) + " bag=" + rbBag1);
        // 6b: Outer RequestContext TX rollback
        FAIL_NEXT_SAVE.set(true);
        boolean outerRbThrown = false;
        try {
            inTx(uidRb, new TxAction<Object>() {
                @Override public Object run(RequestContext ctx, UserInfo user) {
                    CampaignFightResult r = svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_EXPANSION, 1);
                    require(!r.ok && user.getMojo() == 600 && user.getFreeMojo() == 100, "Outer TX mem not restored");
                    throw new RuntimeException("force_outer_rb");
                }
            });
        } catch (RuntimeException ex) {
            outerRbThrown = "force_outer_rb".equals(ex.getMessage());
        }
        int[] balRb2 = readDbBalances(uidRb);
        require(outerRbThrown && balRb2[0] == 600 && balRb2[1] == 100, "Outer TX shop rollback DB mismatch");

        // 7. Concurrent 4-thread race on 553648130 (600 gold, 0 coins): strictly 1/4 succeeds (-500 gold -> 100 left, b=1)
        final long uidConc = 91005L;
        seedUser(uidConc, "cf_shop_conc", 600, 0);
        inTx(uidConc, new TxAction<Object>() {
            @Override public Object run(RequestContext ctx, UserInfo user) {
                return svc.queryCampaignFightInfo(user, 0L);
            }
        });
        db.update("UPDATE doomsday_game1.user_campaign_fight SET coins=0, item_bag_json='{\"553648130\":{\"c\":0,\"b\":0,\"u\":0}}' WHERE user_id=? AND act_id=3075001",
                new Object[] { uidConc });
        ExecutorService pool = Executors.newFixedThreadPool(4);
        final CountDownLatch ready = new CountDownLatch(4);
        final CountDownLatch go = new CountDownLatch(1);
        List<Future<CampaignFightResult>> futs = new ArrayList<Future<CampaignFightResult>>();
        for (int i = 0; i < 4; i++) {
            futs.add(pool.submit(new Callable<CampaignFightResult>() {
                @Override
                public CampaignFightResult call() throws Exception {
                    ready.countDown();
                    go.await(5, TimeUnit.SECONDS);
                    return inTx(uidConc, new TxAction<CampaignFightResult>() {
                        @Override public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                            return svc.buyCampaignFightItem(user, 0L, Batch6Wave53AService.CF_ITEM_EXPANSION, 1);
                        }
                    });
                }
            }));
        }
        ready.await(5, TimeUnit.SECONDS);
        go.countDown();
        int okCount = 0;
        for (Future<CampaignFightResult> f : futs) {
            if (f.get(15, TimeUnit.SECONDS).ok) okCount++;
        }
        pool.shutdownNow();
        int[] balConc = readDbBalances(uidConc);
        JSONObject concBag = readDbBagEntry(uidConc, Batch6Wave53AService.CF_ITEM_EXPANSION);
        require(okCount == 1 && balConc[2] == 100 && concBag.getIntValue("b") == 1 && concBag.getIntValue("c") == 1,
                "Concurrent 3075 shop buy invariant failed: ok=" + okCount + " bal=" + Arrays.toString(balConc) + " bag=" + concBag);
        pass("campwar_3075_item_shop_tx_rollback_concurrent",
                "gold=500, p=[20,25,30,35,40]/60/30/180/50, ul=15, zero-cost blocked, direct+outer TX rollback & 4-thread race(1/4 ok, bal 600->100) verified");
    }

    public static void main(String[] args) {
        try {
            if (args.length < 4) {
                throw new IllegalArgumentException(
                        "Usage: Config13885Item25Test <assembledConfDir> <manifestJson> <officialJsonDir> <expectedUuid>");
            }
            verifyStaticConfigs(args[0], new File(args[1]), new File(args[2]));
            initRuntime(args[3]);
            testSandboxFlowerLv0GrantAndConsume();
            testHeroPieceBox67240183RealDraws();
            testCampWar3075ItemShopPricingTxAndRollback();
            System.out.println("ALL_CONFIG_13885_ITEM25_TESTS_PASSED (checks=" + PASS_COUNT + ")");
            System.exit(0);
        } catch (Throwable t) {
            t.printStackTrace(System.err);
            System.exit(1);
        }
    }
}
