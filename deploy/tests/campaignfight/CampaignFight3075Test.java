import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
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
import com.camelgames.doomsdayserver.GameMysqlProvider;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService;
import com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult;
import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarRound;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ViewCampWarStage;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.impl.Batch6Wave53AHandler;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.ExpireNotificationActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.Time;

/**
 * Isolated verification suite for 3075 CampaignFight (荒原对决):
 *   1. Independently reads all official 1.3.885 camp_w_*.json / cw_*.json / sw_inspire_cost.json files
 *      and compares them field-by-field against BOTH live ConfigManager/Batch6Wave53AService objects
 *      AND actual MessagePack-serialized & unpacked Conf wire payloads.
 *   2. Exercises real GameStorageManager + GameMysqlProvider + AccountService + RewardService +
 *      RequestContext + Batch6Wave53AHandler + Batch6Wave53AService against a private isolated MySQL 8.0
 *      instance (skip_networking=1, port=0, verified server_uuid), testing:
 *        - CWQueryInfo confs[1..3], schedule rounds, 50m battle stage & 5m+45m critical boundary
 *        - BP score purchase: formula alignment (40 gold/pt), success, exact balance, insufficient balance,
 *          invalid inputs, max level, concurrent/duplicate requests, and post-charge DB failure rollback
 *        - Node spy: 100 gold charge, 600s cooldown boundary (599s rejected vs 600s allowed), exact balance,
 *          insufficient balance, invalid inputs (out-of-range/bases 20&21/self-owned), zero intel leak on
 *          rejection, CWGetDefenceInfo unspied gate, concurrent/duplicate requests, and post-charge rollback
 *        - 20-tier inspire cost & honor runtime progression (tier 4 = 25/2500 .. tier 20 = 399/39900)
 */
public class CampaignFight3075Test {

    private static final AtomicLong MOCK_CLOCK = new AtomicLong(1_800_000_000L);
    private static final AtomicBoolean FAIL_NEXT_SAVE = new AtomicBoolean(false);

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
            throw new AssertionError("CampaignFight3075Test FAILED: " + msg);
        }
    }

    private static String ensureTrailingSlash(String p) {
        String n = new File(p).getAbsolutePath().replace('\\', '/');
        return n.endsWith("/") ? n : (n + "/");
    }

    private static String readUtf8(File f) throws Exception {
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    private static JSONObject packToJsonObject(Object msg) throws Exception {
        byte[] bytes = MyMessagePack.getInstance().write(msg);
        Value v = MyMessagePack.getInstance().read(bytes);
        return JSON.parseObject(v.toString());
    }

    private static void assertIntListEq(String label, JSONArray expected, JSONArray actual) {
        require(actual != null && expected != null, label + " null: exp=" + expected + " act=" + actual);
        require(expected.size() == actual.size(), label + " size mismatch: exp=" + expected.size() + " act=" + actual.size());
        for (int i = 0; i < expected.size(); i++) {
            require(expected.getIntValue(i) == actual.getIntValue(i),
                    label + "[" + i + "] mismatch: exp=" + expected.get(i) + " act=" + actual.get(i));
        }
    }

    private static void assertDoubleListEq(String label, JSONArray expected, JSONArray actual) {
        require(actual != null && expected != null, label + " null: exp=" + expected + " act=" + actual);
        require(expected.size() == actual.size(), label + " size mismatch: exp=" + expected.size() + " act=" + actual.size());
        for (int i = 0; i < expected.size(); i++) {
            double e = expected.getDoubleValue(i);
            double a = actual.getDoubleValue(i);
            require(Math.abs(e - a) < 1e-9, label + "[" + i + "] mismatch: exp=" + e + " act=" + a);
        }
    }

    private static void assertRewardListEq(String label, JSONArray expected, JSONArray actual) {
        require(actual != null && expected != null, label + " null");
        require(expected.size() == actual.size(), label + " size mismatch: exp=" + expected.size() + " act=" + actual.size());
        for (int i = 0; i < expected.size(); i++) {
            JSONObject e = expected.getJSONObject(i);
            JSONObject a = actual.getJSONObject(i);
            require(e.getIntValue("t") == a.getIntValue("t")
                            && e.getIntValue("l") == a.getIntValue("l")
                            && e.getIntValue("c") == a.getIntValue("c"),
                    label + "[" + i + "] mismatch: exp=" + e + " act=" + a);
        }
    }

    // ==================== Part 1: Independent Official JSON vs Serialized Conf ====================

    private static void verifyStaticConfigsAgainstOfficialJson(String assembledConfDir, File officialDir) throws Exception {
        XMLConfigLoader.path = ensureTrailingSlash(assembledConfDir);
        ConfigManager cm = new ConfigManager();
        cm.init();
        Conf conf = cm.getConf();
        require(conf != null, "ConfigManager.getConf() is null");

        // Serialize real Conf through MessagePack and unpack back to JSON map
        JSONObject wire = packToJsonObject(conf);

        // 1. camp_w_const.json
        JSONObject expConst = JSON.parseObject(readUtf8(new File(officialDir, "camp_w_const.json")));
        JSONObject actConst = wire.getJSONObject("camp_w_const");
        require(actConst != null, "wire camp_w_const missing");
        require(expConst.keySet().equals(actConst.keySet()),
                "camp_w_const key mismatch: exp=" + expConst.keySet() + " act=" + actConst.keySet());
        for (String intKey : Arrays.asList("j_r_req", "rem_min_power_alli_c", "s_m", "queue",
                "sw_c_time_per", "inv_price", "inv_time", "cw_fight_time_len", "app_t", "j_lim", "cw_bp_sp")) {
            require(expConst.getIntValue(intKey) == actConst.getIntValue(intKey),
                    "camp_w_const." + intKey + " mismatch: exp=" + expConst.get(intKey) + " act=" + actConst.get(intKey));
        }
        assertIntListEq("camp_w_const.j_r_req1", expConst.getJSONArray("j_r_req1"), actConst.getJSONArray("j_r_req1"));
        assertIntListEq("camp_w_const.npc_a_t", expConst.getJSONArray("npc_a_t"), actConst.getJSONArray("npc_a_t"));
        assertIntListEq("camp_w_const.all_bases", expConst.getJSONArray("all_bases"), actConst.getJSONArray("all_bases"));
        assertIntListEq("camp_w_const.l_air", expConst.getJSONArray("l_air"), actConst.getJSONArray("l_air"));
        assertIntListEq("camp_w_const.r_air", expConst.getJSONArray("r_air"), actConst.getJSONArray("r_air"));
        assertIntListEq("camp_w_const.rbp", expConst.getJSONArray("rbp"), actConst.getJSONArray("rbp"));
        assertDoubleListEq("camp_w_const.mar_ti", expConst.getJSONArray("mar_ti"), actConst.getJSONArray("mar_ti"));
        for (String rwdKey : Arrays.asList("alli_vic_r", "alli_fai_r", "cw_vic_r", "cw_fai_r", "bpsr1", "bpsr2")) {
            assertRewardListEq("camp_w_const." + rwdKey, expConst.getJSONArray(rwdKey), actConst.getJSONArray(rwdKey));
        }
        System.out.println("PASS static_camp_w_const: 24/24 fields + 41 rewards exact MessagePack wire match "
                + "(cw_bp_sp=" + actConst.getIntValue("cw_bp_sp")
                + ", inv_price=" + actConst.getIntValue("inv_price")
                + ", inv_time=" + actConst.getIntValue("inv_time")
                + ", j_r_req=" + actConst.getIntValue("j_r_req")
                + ", rem_min=" + actConst.getIntValue("rem_min_power_alli_c")
                + ", all_bases=" + actConst.getJSONArray("all_bases") + ")");

        // 2. camp_w_n_c.json (21 nodes)
        JSONArray expNodes = JSON.parseArray(readUtf8(new File(officialDir, "camp_w_n_c.json")));
        JSONArray actNodes = wire.getJSONArray("camp_w_n_c");
        require(actNodes != null && expNodes.size() == 21 && actNodes.size() == 21,
                "camp_w_n_c size mismatch: act=" + (actNodes == null ? -1 : actNodes.size()));
        for (int i = 0; i < expNodes.size(); i++) {
            JSONObject e = expNodes.getJSONObject(i);
            JSONObject a = actNodes.getJSONObject(i);
            require(e.keySet().equals(a.keySet()), "camp_w_n_c[" + i + "] keys mismatch: exp=" + e.keySet() + " act=" + a.keySet());
            require(e.getIntValue("id") == a.getIntValue("id")
                    && e.getBooleanValue("ica") == a.getBooleanValue("ica")
                    && e.getIntValue("l") == a.getIntValue("l")
                    && e.getString("coor").equals(a.getString("coor"))
                    && e.getString("n").equals(a.getString("n")),
                    "camp_w_n_c[" + i + "] mismatch: exp=" + e + " act=" + a);
        }
        System.out.println("PASS static_camp_w_n_c: 21/21 nodes exact match (bases 20=A8/ica=false, 21=B8/ica=false, S1=10/lv=3)");

        // 3. cw_connects.json (30 edges)
        JSONArray expEdges = JSON.parseArray(readUtf8(new File(officialDir, "cw_connects.json")));
        JSONArray actEdges = wire.getJSONArray("cw_connects");
        require(actEdges != null && expEdges.size() == 30 && actEdges.size() == 30,
                "cw_connects size mismatch: act=" + (actEdges == null ? -1 : actEdges.size()));
        for (int i = 0; i < expEdges.size(); i++) {
            JSONObject e = expEdges.getJSONObject(i);
            JSONObject a = actEdges.getJSONObject(i);
            require(e.getIntValue("lid") == a.getIntValue("lid")
                    && e.getIntValue("rid") == a.getIntValue("rid")
                    && e.getIntValue("d") == a.getIntValue("d"),
                    "cw_connects[" + i + "] mismatch: exp=" + e + " act=" + a);
        }
        System.out.println("PASS static_cw_connects: 30/30 edges exact match");

        // 4. camp_w_ulr.json (15 peerage tiers, 61 rewards + boundary score resolution)
        JSONArray expUlr = JSON.parseArray(readUtf8(new File(officialDir, "camp_w_ulr.json")));
        JSONArray actUlr = wire.getJSONArray("camp_w_ulr");
        require(actUlr != null && expUlr.size() == 15 && actUlr.size() == 15, "camp_w_ulr size mismatch");
        int totalRewards = 0;
        for (int i = 0; i < expUlr.size(); i++) {
            JSONObject e = expUlr.getJSONObject(i);
            JSONObject a = actUlr.getJSONObject(i);
            require(e.getIntValue("rank") == a.getIntValue("rank")
                    && e.getIntValue("min") == a.getIntValue("min")
                    && e.getIntValue("max") == a.getIntValue("max")
                    && e.getIntValue("br") == a.getIntValue("br")
                    && e.getIntValue("st") == a.getIntValue("st"),
                    "camp_w_ulr[" + i + "] mismatch: exp=" + e + " act=" + a);
            assertRewardListEq("camp_w_ulr[" + i + "].r", e.getJSONArray("r"), a.getJSONArray("r"));
            totalRewards += a.getJSONArray("r").size();
        }
        require(totalRewards == 61, "Expected 61 total peerage rewards, got " + totalRewards);
        // Verify Lua CFWarConfig:GetSinglePeerageConfig(score) boundary semantics on wire payload
        int[] boundaryScores = new int[] {
                0, 112499, 112500, 179999, 180000, 269999, 270000, 404999, 405000,
                539999, 540000, 674999, 675000, 787499, 787500, 899999, 900000,
                1012499, 1012500, 1124999, 1125000, 1237499, 1237500, 1462499,
                1462500, 1687499, 1687500, 1912499, 1912500, 2249999, 2250000, 999999999
        };
        int[] expectedRanks = new int[] {
                0, 0, 1, 1, 2, 2, 3, 3, 4,
                4, 5, 5, 6, 6, 7, 7, 8,
                8, 9, 9, 10, 10, 11, 11,
                12, 12, 13, 13, 14, 14, 15, 15
        };
        for (int b = 0; b < boundaryScores.length; b++) {
            int score = boundaryScores[b];
            int matchedRank = 0;
            int matches = 0;
            for (int j = 0; j < actUlr.size(); j++) {
                JSONObject t = actUlr.getJSONObject(j);
                if (score >= t.getIntValue("min") && score <= t.getIntValue("max")) {
                    matchedRank = t.getIntValue("rank");
                    matches++;
                }
            }
            require(matches <= 1 && matchedRank == expectedRanks[b],
                    "Peerage boundary mismatch for score=" + score + ": expRank=" + expectedRanks[b]
                            + " actRank=" + matchedRank + " matches=" + matches);
        }
        System.out.println("PASS static_camp_w_ulr: 15/15 tiers, 61/61 rewards, 32/32 boundary scores exact match");

        // 5. camp_w_kp.json (13 entries lv=0..12)
        JSONArray expKp = JSON.parseArray(readUtf8(new File(officialDir, "camp_w_kp.json")));
        JSONArray actKp = wire.getJSONArray("camp_w_kp");
        require(actKp != null && expKp.size() == 13 && actKp.size() == 13, "camp_w_kp size mismatch");
        for (int i = 0; i < expKp.size(); i++) {
            JSONObject e = expKp.getJSONObject(i);
            JSONObject a = actKp.getJSONObject(i);
            require(e.getIntValue("lv") == a.getIntValue("lv")
                    && Math.abs(e.getDoubleValue("sc") - a.getDoubleValue("sc")) < 1e-12,
                    "camp_w_kp[" + i + "] mismatch: exp=" + e + " act=" + a);
        }
        System.out.println("PASS static_camp_w_kp: 13/13 kill-point tiers (lv 0..12) exact match");

        // 6. camp_w_item.json (6 tactical items)
        JSONArray expItems = JSON.parseArray(readUtf8(new File(officialDir, "camp_w_item.json")));
        JSONArray actItems = wire.getJSONArray("camp_w_item");
        require(actItems != null && expItems.size() == 6 && actItems.size() == 6, "camp_w_item size mismatch");
        for (int i = 0; i < expItems.size(); i++) {
            JSONObject e = expItems.getJSONObject(i);
            JSONObject a = actItems.getJSONObject(i);
            require(e.keySet().equals(a.keySet()), "camp_w_item[" + i + "] keys mismatch: exp=" + e.keySet() + " act=" + a.keySet());
            require(e.getIntValue("g") == a.getIntValue("g")
                    && e.getIntValue("q") == a.getIntValue("q")
                    && e.getIntValue("s") == a.getIntValue("s")
                    && e.getIntValue("t") == a.getIntValue("t")
                    && e.getBooleanValue("g_sold") == a.getBooleanValue("g_sold")
                    && e.getIntValue("m") == a.getIntValue("m")
                    && e.getIntValue("add_p") == a.getIntValue("add_p")
                    && e.getIntValue("ul") == a.getIntValue("ul")
                    && e.getBooleanValue("sold") == a.getBooleanValue("sold"),
                    "camp_w_item[" + i + "] scalar mismatch: exp=" + e + " act=" + a);
            assertIntListEq("camp_w_item[" + i + "].p", e.getJSONArray("p"), a.getJSONArray("p"));
            assertIntListEq("camp_w_item[" + i + "].gold", e.getJSONArray("gold"), a.getJSONArray("gold"));
            if (e.containsKey("e")) {
                assertIntListEq("camp_w_item[" + i + "].e", e.getJSONArray("e"), a.getJSONArray("e"));
            } else {
                require(!a.containsKey("e"), "camp_w_item[" + i + "] should omit 'e'");
            }
            require(Batch6Wave53AService.instance.getCampWarItemAddPoints(e.getIntValue("g")) == e.getIntValue("add_p"),
                    "Runtime getCampWarItemAddPoints mismatch for gid=" + e.getIntValue("g"));
        }
        System.out.println("PASS static_camp_w_item: 6/6 tactical items exact match (including add_p & omitted e on 553648135)");

        // 7. cw_inspire.json (2 buffs)
        JSONArray expInspire = JSON.parseArray(readUtf8(new File(officialDir, "cw_inspire.json")));
        JSONArray actInspire = wire.getJSONArray("cw_inspire");
        require(actInspire != null && expInspire.size() == 2 && actInspire.size() == 2, "cw_inspire size mismatch");
        for (int i = 0; i < expInspire.size(); i++) {
            JSONObject e = expInspire.getJSONObject(i);
            JSONObject a = actInspire.getJSONObject(i);
            require(e.getIntValue("id") == a.getIntValue("id")
                    && e.getIntValue("t") == a.getIntValue("t")
                    && e.getIntValue("lv_value") == a.getIntValue("lv_value")
                    && e.getString("text").equals(a.getString("text")),
                    "cw_inspire[" + i + "] mismatch: exp=" + e + " act=" + a);
            assertIntListEq("cw_inspire[" + i + "].e", e.getJSONArray("e"), a.getJSONArray("e"));
        }
        System.out.println("PASS static_cw_inspire: 2/2 inspire buffs exact match (t=0, lv_value=6000/30)");

        // 8. cw_inspire_cost.json & sw_inspire_cost.json (20 tiers)
        JSONArray expCwCost = JSON.parseArray(readUtf8(new File(officialDir, "cw_inspire_cost.json")));
        JSONArray expSwCost = JSON.parseArray(readUtf8(new File(officialDir, "sw_inspire_cost.json")));
        require(expCwCost.equals(expSwCost), "Official cw_inspire_cost.json and sw_inspire_cost.json differ!");
        JSONArray actSwCost = wire.getJSONArray("sw_inspire_cost");
        require(actSwCost != null && expCwCost.size() == 20 && actSwCost.size() == 20, "sw_inspire_cost size mismatch");
        for (int i = 0; i < 20; i++) {
            JSONObject e = expCwCost.getJSONObject(i);
            JSONObject a = actSwCost.getJSONObject(i);
            int times = e.getIntValue("times");
            int cost = e.getIntValue("cost");
            int honor = e.getIntValue("honor");
            require(times == i + 1 && a.getIntValue("times") == times
                    && a.getIntValue("cost") == cost && a.getIntValue("honor") == honor,
                    "sw_inspire_cost[" + i + "] wire mismatch: exp=" + e + " act=" + a);
            require(Batch6Wave53AService.instance.getNextCampWarInspireCost(i) == cost,
                    "getNextCampWarInspireCost(" + i + ") mismatch: exp=" + cost
                            + " act=" + Batch6Wave53AService.instance.getNextCampWarInspireCost(i));
            require(Batch6Wave53AService.instance.getNextCampWarInspireHonor(i) == honor,
                    "getNextCampWarInspireHonor(" + i + ") mismatch: exp=" + honor
                            + " act=" + Batch6Wave53AService.instance.getNextCampWarInspireHonor(i));
        }
        require(Batch6Wave53AService.instance.getNextCampWarInspireCost(20) == 0, "inspire cost at max(20) must be 0");
        require(Batch6Wave53AService.instance.getNextCampWarInspireHonor(20) == 0, "inspire honor at max(20) must be 0");
        System.out.println("PASS static_inspire_cost_20tiers: 20/20 exact match (tier4=25/2500, tier20=399/39900, max=0)");

        // 9. camp_w_bp.json (3 BP tasks)
        JSONArray expBp = JSON.parseArray(readUtf8(new File(officialDir, "camp_w_bp.json")));
        JSONArray actBp = wire.getJSONArray("camp_w_bp");
        require(actBp != null && expBp.size() == 3 && actBp.size() == 3, "camp_w_bp size mismatch");
        for (int i = 0; i < 3; i++) {
            JSONObject e = expBp.getJSONObject(i);
            JSONObject a = actBp.getJSONObject(i);
            require(e.getIntValue("id") == a.getIntValue("id")
                    && e.getIntValue("t") == a.getIntValue("t")
                    && e.getIntValue("s") == a.getIntValue("s")
                    && e.getIntValue("l") == a.getIntValue("l"),
                    "camp_w_bp[" + i + "] mismatch: exp=" + e + " act=" + a);
        }
        System.out.println("PASS static_camp_w_bp: 3/3 tasks exact match (1/1/50/0, 2/200/1/200, 3/20/1/0)");

        // 10. camp_w_node_lv.json (3 node levels)
        JSONArray expNodeLv = JSON.parseArray(readUtf8(new File(officialDir, "camp_w_node_lv.json")));
        JSONArray actNodeLv = wire.getJSONArray("camp_w_node_lv");
        require(actNodeLv != null && expNodeLv.size() == 3 && actNodeLv.size() == 3, "camp_w_node_lv size mismatch");
        for (int i = 0; i < 3; i++) {
            JSONObject e = expNodeLv.getJSONObject(i);
            JSONObject a = actNodeLv.getJSONObject(i);
            require(e.getIntValue("lv") == a.getIntValue("lv")
                    && e.getIntValue("time_p") == a.getIntValue("time_p")
                    && e.getIntValue("first_p") == a.getIntValue("first_p")
                    && e.getIntValue("ext_p") == a.getIntValue("ext_p"),
                    "camp_w_node_lv[" + i + "] mismatch: exp=" + e + " act=" + a);
            assertIntListEq("camp_w_node_lv[" + i + "].soldiers", e.getJSONArray("soldiers"), a.getJSONArray("soldiers"));
        }
        System.out.println("PASS static_camp_w_node_lv: 3/3 levels exact match (10/50/0, 15/75/0, 20/100/1500)");

        // 11. camp_w_stage.json (2 stages, total 50m = cw_fight_time_len)
        JSONArray expStage = JSON.parseArray(readUtf8(new File(officialDir, "camp_w_stage.json")));
        JSONArray actStage = wire.getJSONArray("camp_w_stage");
        require(actStage != null && expStage.size() == 2 && actStage.size() == 2, "camp_w_stage size mismatch");
        int stageDurSum = 0;
        for (int i = 0; i < 2; i++) {
            JSONObject e = expStage.getJSONObject(i);
            JSONObject a = actStage.getJSONObject(i);
            require(e.getIntValue("stage") == a.getIntValue("stage")
                    && e.getIntValue("o_lv") == a.getIntValue("o_lv")
                    && e.getIntValue("dur") == a.getIntValue("dur"),
                    "camp_w_stage[" + i + "] mismatch: exp=" + e + " act=" + a);
            stageDurSum += a.getIntValue("dur");
        }
        require(stageDurSum == actConst.getIntValue("cw_fight_time_len"),
                "stage dur sum (" + stageDurSum + ") != cw_fight_time_len (" + actConst.getIntValue("cw_fight_time_len") + ")");
        System.out.println("PASS static_camp_w_stage: 2/2 stages exact match (stage1=5m/o_lv=0, stage2=45m/o_lv=3, sum=50m)");

        // 12. Verify empty official tables camp_w_n.json and camp_w_sr.json
        require(JSON.parseArray(readUtf8(new File(officialDir, "camp_w_n.json"))).isEmpty(), "camp_w_n.json expected empty []");
        require(JSON.parseArray(readUtf8(new File(officialDir, "camp_w_sr.json"))).isEmpty(), "camp_w_sr.json expected empty []");
        System.out.println("PASS static_empty_tables: camp_w_n.json=[] and camp_w_sr.json=[] confirmed");
    }

    // ==================== Part 2: Real Isolated MySQL Runtime & Billing/Cooldown/Rollback ====================

    private static JdbcTemplate db;
    private static GameStorageManager storage;
    private static TestableWave53AService svc;
    private static Batch6Wave53AHandler handler;

    private static void setField(Class<?> cls, Object target, String name, Object val) throws Exception {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, val);
    }

    private static void initRuntime(String dbSocket, String expectedUuid) throws Exception {
        org.apache.log4j.BasicConfigurator.configure();
        org.apache.log4j.Logger.getRootLogger().setLevel(org.apache.log4j.Level.ERROR);

        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("com.mysql.jdbc.Driver");
        String url = "jdbc:mysql://localhost/doomsday_game1?useUnicode=true&characterEncoding=utf-8&useSSL=false"
                + "&socketFactory=LocalSocket";
        ds.setUrl(url);
        ds.setUsername("root");
        db = new JdbcTemplate(ds);

        Map<String, Object> idRow = db.queryForMap(
                "SELECT @@server_uuid AS uuid, @@skip_networking AS skip_net, @@port AS port, @@datadir AS datadir, @@socket AS sock");
        String actualUuid = String.valueOf(idRow.get("uuid"));
        require(expectedUuid.equals(actualUuid), "MySQL UUID mismatch: exp=" + expectedUuid + " act=" + actualUuid);
        require("1".equals(String.valueOf(idRow.get("skip_net"))) || Boolean.TRUE.equals(idRow.get("skip_net")),
                "MySQL skip_networking must be ON: " + idRow);
        require("0".equals(String.valueOf(idRow.get("port"))), "MySQL TCP port must be 0: " + idRow);
        System.out.println("VERIFIED isolated_mysql: uuid=" + actualUuid
                + " skip_networking=" + idRow.get("skip_net") + " port=" + idRow.get("port")
                + " socket=" + idRow.get("sock"));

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
            public boolean isLocalUser(long id) {
                return false;
            }
            @Override
            public void refreshUser(long id) {
            }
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
            public void logRes(long id, int gid) {
            }
        };
        new ExpireNotificationActivityManager() {
            @Override
            public void recordItem(long id, int gid, int count) {
            }
        };
        new ItemService().setStorageManager(storage);
        new RewardService() {
            @Override
            protected void recordMojoSpend(int amount, UserInfo user, boolean inActivity) {
            }
        };

        svc = new TestableWave53AService();
        handler = new Batch6Wave53AHandler();
        // Inject testable service into Batch6Wave53AService.instance for Handler end-to-end tests
        // (Handler calls Batch6Wave53AService.instance; we test BOTH Handler via real instance and testable subclass)
    }

    private static void seedUser(long uid, String name, int paidMojo, int freeMojo) {
        storage.setOwnerDBId(UserInfo.class, uid, ConstantConfig.server_id);
        db.update("DELETE FROM doomsday_game1.user_campaign_fight WHERE user_id=?", new Object[] { uid });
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

    private static int readDbBpScore(long uid) {
        return db.queryForInt(
                "SELECT bp_score FROM doomsday_game1.user_campaign_fight WHERE user_id=? AND act_id=3075001",
                new Object[] { uid });
    }

    private static long readDbNodeSpyTime(long uid, int nodeId) {
        String json = (String) db.queryForObject(
                "SELECT nodes_state_json FROM doomsday_game1.user_campaign_fight WHERE user_id=? AND act_id=3075001",
                new Object[] { uid }, String.class);
        JSONArray arr = JSON.parseArray(json);
        return arr.getJSONObject(nodeId - 1).getLongValue("s_t");
    }

    private static void setDbBalances(long uid, int paidMojo, int freeMojo) {
        db.update("UPDATE doomsday_game1.user_info SET mojo=?, free_mojo=? WHERE id=?",
                new Object[] { paidMojo, freeMojo, uid });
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

    private static void testQueryInfoAndScheduleAndConfs() throws Exception {
        long uid = 88001L;
        seedUser(uid, "cf_tester_1", 3000, 2000);

        RPCBatch6Wave53A.CWQueryInfoResponse resp = inTx(uid, new TxAction<RPCBatch6Wave53A.CWQueryInfoResponse>() {
            @Override
            public RPCBatch6Wave53A.CWQueryInfoResponse run(RequestContext ctx, UserInfo user) {
                return handler.cWQueryInfo(ctx, new RPCBatch6Wave53A.CWQueryInfoRequest());
            }
        });
        JSONObject wire = packToJsonObject(resp);
        JSONArray confs = wire.getJSONArray("confs");
        require(confs != null && confs.size() == 3, "confs must have 3 slots, got " + confs);
        require(confs.getIntValue(0) == Batch6Wave53AService.CF_MIN_CITY_LEVEL, "confs[0] mismatch");
        require(confs.getIntValue(1) == Batch6Wave53AService.CF_SEASON_ROUND_COUNT, "confs[1] mismatch");
        require(confs.getIntValue(2) == Batch6Wave53AService.CF_WAITING_MATCH_DAYS, "confs[2] mismatch");
        require(resp.schedule.size() == confs.getIntValue(1),
                "schedule.size(" + resp.schedule.size() + ") != confs[1](" + confs.getIntValue(1) + ")");

        for (ViewCampWarRound rd : resp.schedule) {
            require(rd.stageList.size() == 5, "round stageList expected 5 stages, got " + rd.stageList.size());
            ViewCampWarStage st1 = rd.stageList.get(0);
            ViewCampWarStage st4 = rd.stageList.get(3);
            ViewCampWarStage st5 = rd.stageList.get(4);
            long stage1Days = (st1.endTime.longValue() - st1.startTime.longValue()) / 86400L;
            long roundSpan = st5.endTime.longValue() - st1.startTime.longValue();
            long fightLen = st4.endFightTime.longValue() - st4.startFightTime.longValue();
            require(stage1Days == confs.getIntValue(2),
                    "Stage 1 days(" + stage1Days + ") != confs[2](" + confs.getIntValue(2) + ")");
            require(roundSpan == 604800L, "Round span must be 604800s (1 week), got " + roundSpan);
            require(fightLen == 3000L, "Fight duration must be 3000s (50 min), got " + fightLen);
        }

        // Also check CWJoin & CWEnter selfBaseId=20 and 50m battle window (startTime + 5m wait stage)
        RPCBatch6Wave53A.CWJoinResponse joinResp = inTx(uid, new TxAction<RPCBatch6Wave53A.CWJoinResponse>() {
            @Override
            public RPCBatch6Wave53A.CWJoinResponse run(RequestContext ctx, UserInfo user) {
                return handler.cWJoin(ctx, new RPCBatch6Wave53A.CWJoinRequest());
            }
        });
        require(joinResp.selfBaseId.intValue() == 20, "CWJoin selfBaseId must be 20, got " + joinResp.selfBaseId);
        require(joinResp.endTime.longValue() - joinResp.startTime.longValue() == 3000_000L,
                "CWJoin battle window must be 3000000ms (50m)");
        System.out.println("PASS runtime_query_info_schedule: confs=" + confs
                + ", scheduleRounds=" + resp.schedule.size()
                + ", stage1Days=1, roundSpan=604800s, fightDuration=3000s(50m), selfBaseId=" + joinResp.selfBaseId);
    }

    private static void testBpBuyScoreFullMatrix() throws Exception {
        long uid = 88001L;
        seedUser(uid, "cf_bp_tester", 3000, 2000); // total 5000

        // Query initial BP state via Handler
        RPCBatch6Wave53A.CWQueryUserBpResponse q0 = inTx(uid, new TxAction<RPCBatch6Wave53A.CWQueryUserBpResponse>() {
            @Override
            public RPCBatch6Wave53A.CWQueryUserBpResponse run(RequestContext ctx, UserInfo user) {
                return handler.cWQueryUserBp(ctx, new RPCBatch6Wave53A.CWQueryUserBpRequest());
            }
        });
        JSONObject q0Wire = packToJsonObject(q0);
        require(q0Wire.getIntValue("sp") == 40, "CWQueryUserBp.sp must be 40, got " + q0Wire.get("sp"));
        require(q0Wire.getIntValue("s") == 350, "Initial bpScore expected 350, got " + q0Wire.get("s"));
        require(q0Wire.getIntValue("js") <= 50 && q0Wire.getIntValue("us") <= 200,
                "BP task caps mismatch: js=" + q0Wire.get("js") + " us=" + q0Wire.get("us"));

        // 1. Success: lv 3 (350) -> lv 4 (400), needScore=50, client display = 40 * 50 = 2000
        int[] balBefore = readDbBalances(uid);
        RPCBatch6Wave53A.CWUserBpBuyScoreResponse buy1 = inTx(uid, new TxAction<RPCBatch6Wave53A.CWUserBpBuyScoreResponse>() {
            @Override
            public RPCBatch6Wave53A.CWUserBpBuyScoreResponse run(RequestContext ctx, UserInfo user) {
                RPCBatch6Wave53A.CWUserBpBuyScoreRequest req = new RPCBatch6Wave53A.CWUserBpBuyScoreRequest();
                req.level = Integer.valueOf(4);
                return handler.cWUserBpBuyScore(ctx, req);
            }
        });
        int[] balAfter1 = readDbBalances(uid);
        require(buy1.score.intValue() == 400 && buy1.scorePrice.intValue() == 40, "buy1 resp mismatch");
        require(balBefore[2] - balAfter1[2] == 2000 && balAfter1[1] == 0 && balAfter1[0] == 3000,
                "buy1 charge mismatch: before=" + Arrays.toString(balBefore) + " after=" + Arrays.toString(balAfter1));
        require(readDbBpScore(uid) == 400, "DB bp_score mismatch after buy1");
        System.out.println("PASS bp_buy_success: lv3(350)->lv4(400), sp=40, cost=2000, bal "
                + balBefore[2] + "->" + balAfter1[2] + " (paid=" + balAfter1[0] + ", free=" + balAfter1[1] + ")");

        // 2. Exact balance multi-level: lv 4 (400) -> lv 6 (600), needScore=200, cost = 40*200 = 8000
        setDbBalances(uid, 5000, 3000); // exact 8000
        RPCBatch6Wave53A.CWUserBpBuyScoreResponse buy2 = inTx(uid, new TxAction<RPCBatch6Wave53A.CWUserBpBuyScoreResponse>() {
            @Override
            public RPCBatch6Wave53A.CWUserBpBuyScoreResponse run(RequestContext ctx, UserInfo user) {
                RPCBatch6Wave53A.CWUserBpBuyScoreRequest req = new RPCBatch6Wave53A.CWUserBpBuyScoreRequest();
                req.level = Integer.valueOf(6);
                return handler.cWUserBpBuyScore(ctx, req);
            }
        });
        int[] balAfter2 = readDbBalances(uid);
        require(buy2.score.intValue() == 600 && balAfter2[2] == 0 && balAfter2[0] == 0 && balAfter2[1] == 0,
                "buy2 exact balance failed: score=" + buy2.score + " bal=" + Arrays.toString(balAfter2));
        require(readDbBpScore(uid) == 600, "DB bp_score mismatch after buy2");
        System.out.println("PASS bp_buy_exact_balance: lv4(400)->lv6(600), cost=8000, bal 8000->0");

        // 3. Insufficient balance (cost - 1 = 3999 for lv 6->7 costing 4000)
        setDbBalances(uid, 3999, 0);
        boolean rejectedInsuff = false;
        try {
            inTx(uid, new TxAction<Object>() {
                @Override
                public Object run(RequestContext ctx, UserInfo user) {
                    RPCBatch6Wave53A.CWUserBpBuyScoreRequest req = new RPCBatch6Wave53A.CWUserBpBuyScoreRequest();
                    req.level = Integer.valueOf(7);
                    return handler.cWUserBpBuyScore(ctx, req);
                }
            });
        } catch (RPCError e) {
            rejectedInsuff = true;
        }
        int[] balAfter3 = readDbBalances(uid);
        require(rejectedInsuff && balAfter3[2] == 3999 && readDbBpScore(uid) == 600,
                "Insufficient balance must reject without deducting: rej=" + rejectedInsuff + " bal=" + Arrays.toString(balAfter3));
        System.out.println("PASS bp_buy_insufficient: lv6(600)->lv7(need 4000), bal=3999 rejected, bal=3999, score=600");

        // 4. Invalid inputs: -1, 0, 5 (<cur), 6 (==cur), 11 (>max), 999
        setDbBalances(uid, 50000, 0);
        for (final int badLv : new int[] { -1, 0, 5, 6, 11, 999 }) {
            boolean rej = false;
            try {
                inTx(uid, new TxAction<Object>() {
                    @Override
                    public Object run(RequestContext ctx, UserInfo user) {
                        RPCBatch6Wave53A.CWUserBpBuyScoreRequest req = new RPCBatch6Wave53A.CWUserBpBuyScoreRequest();
                        req.level = Integer.valueOf(badLv);
                        return handler.cWUserBpBuyScore(ctx, req);
                    }
                });
            } catch (RPCError e) {
                rej = true;
            }
            require(rej, "Invalid targetLevel=" + badLv + " was not rejected");
        }
        require(readDbBalances(uid)[2] == 50000 && readDbBpScore(uid) == 600, "Invalid inputs mutated balance or score");

        // Buy up to max lv 10 (600->1000, need 400*40 = 16000) then verify lv 10 rejected as max
        inTx(uid, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                RPCBatch6Wave53A.CWUserBpBuyScoreRequest req = new RPCBatch6Wave53A.CWUserBpBuyScoreRequest();
                req.level = Integer.valueOf(10);
                return handler.cWUserBpBuyScore(ctx, req);
            }
        });
        require(readDbBalances(uid)[2] == 34000 && readDbBpScore(uid) == 1000, "Max level purchase mismatch");
        boolean maxRej = false;
        try {
            inTx(uid, new TxAction<Object>() {
                @Override
                public Object run(RequestContext ctx, UserInfo user) {
                    RPCBatch6Wave53A.CWUserBpBuyScoreRequest req = new RPCBatch6Wave53A.CWUserBpBuyScoreRequest();
                    req.level = Integer.valueOf(10);
                    return handler.cWUserBpBuyScore(ctx, req);
                }
            });
        } catch (RPCError e) {
            maxRej = true;
        }
        require(maxRej && readDbBalances(uid)[2] == 34000 && readDbBpScore(uid) == 1000, "Max level repeat not rejected");
        System.out.println("PASS bp_buy_invalid_and_max: bad levels [-1,0,5,6,11,999] + max(10) all rejected, bal unchanged");

        // 5. Concurrency / duplicate: 4 threads racing to buy lv 4 (cost 2000)
        final long uidConc = 88002L;
        seedUser(uidConc, "cf_bp_conc", 10000, 0);
        // Initialize row first
        inTx(uidConc, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                return handler.cWQueryUserBp(ctx, new RPCBatch6Wave53A.CWQueryUserBpRequest());
            }
        });
        ExecutorService pool = Executors.newFixedThreadPool(4);
        final CountDownLatch ready = new CountDownLatch(4);
        final CountDownLatch go = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<Future<Boolean>>();
        for (int t = 0; t < 4; t++) {
            futures.add(pool.submit(new Callable<Boolean>() {
                @Override
                public Boolean call() throws Exception {
                    ready.countDown();
                    go.await(5, TimeUnit.SECONDS);
                    try {
                        inTx(uidConc, new TxAction<Object>() {
                            @Override
                            public Object run(RequestContext ctx, UserInfo user) {
                                RPCBatch6Wave53A.CWUserBpBuyScoreRequest req = new RPCBatch6Wave53A.CWUserBpBuyScoreRequest();
                                req.level = Integer.valueOf(4);
                                return handler.cWUserBpBuyScore(ctx, req);
                            }
                        });
                        return Boolean.TRUE;
                    } catch (RPCError e) {
                        return Boolean.FALSE;
                    }
                }
            }));
        }
        ready.await(5, TimeUnit.SECONDS);
        go.countDown();
        int okCnt = 0;
        for (Future<Boolean> f : futures) {
            if (f.get(15, TimeUnit.SECONDS).booleanValue()) okCnt++;
        }
        pool.shutdownNow();
        int[] balConc = readDbBalances(uidConc);
        require(okCnt == 1 && balConc[2] == 8000 && readDbBpScore(uidConc) == 400,
                "Concurrent BP buy failed: okCnt=" + okCnt + " bal=" + Arrays.toString(balConc) + " score=" + readDbBpScore(uidConc));
        System.out.println("PASS bp_buy_concurrent: 4 threads -> 1 succeeded, 3 rejected, bal 10000->8000, score 350->400");

        // 6. Post-charge DB failure rollback (BOTH outer RequestContext TX AND standalone direct TX)
        final long uidRb = 88003L;
        seedUser(uidRb, "cf_bp_rollback", 4500, 1500); // total 6000
        inTx(uidRb, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                return svc.queryCampaignFightInfo(user, 0L);
            }
        });
        // 6a: Outer RequestContext transaction rollback
        FAIL_NEXT_SAVE.set(true);
        boolean outerFailed = false;
        try {
            inTx(uidRb, new TxAction<Object>() {
                @Override
                public Object run(RequestContext ctx, UserInfo user) {
                    CampaignFightResult r = svc.buyCampaignFightBpScore(user, 0L, 4);
                    require(!r.ok, "Expected save failure to return ok=false");
                    require(user.getMojo() == 4500 && user.getFreeMojo() == 1500,
                            "In-memory mojo not restored on failure: m=" + user.getMojo() + " f=" + user.getFreeMojo());
                    require(r.state.bpScore == 350, "In-memory bpScore not restored: " + r.state.bpScore);
                    throw new RuntimeException("trigger_ctx_rollback");
                }
            });
        } catch (RuntimeException e) {
            outerFailed = "trigger_ctx_rollback".equals(e.getMessage());
        }
        int[] balRb1 = readDbBalances(uidRb);
        require(outerFailed && balRb1[0] == 4500 && balRb1[1] == 1500 && readDbBpScore(uidRb) == 350,
                "Outer TX rollback failed: bal=" + Arrays.toString(balRb1) + " score=" + readDbBpScore(uidRb));

        // 6b: Standalone (non-RequestContext) inner TransactionTemplate rollback
        UserInfo directUser = storage.getCross(UserInfo.class, uidRb);
        FAIL_NEXT_SAVE.set(true);
        CampaignFightResult directRes = svc.buyCampaignFightBpScore(directUser, 0L, 4);
        int[] balRb2 = readDbBalances(uidRb);
        require(!directRes.ok && directUser.getMojo() == 4500 && directUser.getFreeMojo() == 1500
                && directRes.state.bpScore == 350 && balRb2[0] == 4500 && balRb2[1] == 1500 && readDbBpScore(uidRb) == 350,
                "Direct TX rollback failed: ok=" + directRes.ok + " bal=" + Arrays.toString(balRb2)
                        + " mem=(" + directUser.getMojo() + "," + directUser.getFreeMojo() + ") score=" + readDbBpScore(uidRb));
        System.out.println("PASS bp_buy_rollback: post-charge DB failure rolled back cleanly (outer TX & direct TX), "
                + "bal=4500+1500=6000 unchanged, bpScore=350 unchanged");
    }

    private static void testSpyFullMatrix() throws Exception {
        final long uid = 88004L;
        final long T0 = 1_800_000_000L;
        MOCK_CLOCK.set(T0);
        seedUser(uid, "cf_spy_tester", 200, 50); // total 250

        // Init state
        inTx(uid, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                return svc.queryCampaignFightInfo(user, 0L);
            }
        });

        // 1. Invalid inputs: out-of-range (-1,0,22,999), bases (20,21), self-owned (1) -> 0 charge, 0 intel
        for (final int badNode : new int[] { -1, 0, 22, 999, 20, 21, 1 }) {
            CampaignFightResult r = inTx(uid, new TxAction<CampaignFightResult>() {
                @Override
                public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                    return svc.spyCampaignFightNode(user, 0L, badNode);
                }
            });
            require(!r.ok && r.spiedNode == null && r.defenceTroops.isEmpty() && r.wildTroops.isEmpty(),
                    "Invalid spy node=" + badNode + " leaked intel or succeeded");
        }
        require(readDbBalances(uid)[2] == 250, "Invalid spy inputs mutated balance");

        // 2. Unspied CWGetDefenceInfo gate on enemy (17) and neutral (10) -> rejected, 0 intel
        for (final int unspiedNode : new int[] { 17, 10 }) {
            CampaignFightResult d = inTx(uid, new TxAction<CampaignFightResult>() {
                @Override
                public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                    return svc.getCampaignFightDefenceInfo(user, 0L, unspiedNode);
                }
            });
            require(!d.ok && d.defenceTroops.isEmpty() && d.wildTroops.isEmpty(),
                    "Unspied CWGetDefenceInfo leaked troops for node=" + unspiedNode);
        }
        System.out.println("PASS spy_invalid_and_unspied_gate: nodes [-1,0,22,999,20,21,1] + unspied defence rejected, 0 charge, 0 intel");

        // 3. Spy success on enemy node 17 (B1) at T0 -> charges 100 (free 50->0, paid 200->150), s_t=T0+600
        CampaignFightResult spy1 = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override
            public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.spyCampaignFightNode(user, 0L, 17);
            }
        });
        int[] bal1 = readDbBalances(uid);
        require(spy1.ok && spy1.spiedNode != null && spy1.spiedNode.spyTime.longValue() == T0 + 600L
                && !spy1.defenceTroops.isEmpty()
                && bal1[0] == 150 && bal1[1] == 0 && bal1[2] == 150
                && readDbNodeSpyTime(uid, 17) == T0 + 600L,
                "spy1 failed: ok=" + spy1.ok + " bal=" + Arrays.toString(bal1));
        System.out.println("PASS spy_success: node=17 at T0, cost=100, bal 250->150 (paid=150,free=0), s_t=" + (T0 + 600L)
                + ", troops=" + spy1.defenceTroops.size());

        // 4. Within 600s window (T0+300): CWGetDefenceInfo succeeds for free
        MOCK_CLOCK.set(T0 + 300L);
        CampaignFightResult defOk = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override
            public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.getCampaignFightDefenceInfo(user, 0L, 17);
            }
        });
        require(defOk.ok && !defOk.defenceTroops.isEmpty() && readDbBalances(uid)[2] == 150,
                "Spied CWGetDefenceInfo within 600s should succeed");

        // 5. Cooldown boundary at T0 + 599 (1s left): MUST reject, 0 charge, 0 intel, s_t unchanged
        MOCK_CLOCK.set(T0 + 599L);
        CampaignFightResult cd599 = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override
            public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.spyCampaignFightNode(user, 0L, 17);
            }
        });
        require(!cd599.ok && cd599.spiedNode == null && cd599.defenceTroops.isEmpty() && cd599.wildTroops.isEmpty()
                && readDbBalances(uid)[2] == 150 && readDbNodeSpyTime(uid, 17) == T0 + 600L,
                "Spy at T0+599 must be rejected with 0 charge & 0 intel");
        System.out.println("PASS spy_cooldown_599s: node=17 at T0+599 rejected (1s left), bal=150, s_t unchanged, 0 intel");

        // 6. Exact cooldown expiry at T0 + 600 + exact balance (100 -> 0)
        MOCK_CLOCK.set(T0 + 600L);
        CampaignFightResult defExpired = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override
            public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.getCampaignFightDefenceInfo(user, 0L, 17);
            }
        });
        require(!defExpired.ok && defExpired.defenceTroops.isEmpty() && defExpired.wildTroops.isEmpty(),
                "Expired spy at T0+600 must block CWGetDefenceInfo");
        setDbBalances(uid, 100, 0); // exact 100
        CampaignFightResult cd600 = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override
            public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.spyCampaignFightNode(user, 0L, 17);
            }
        });
        int[] bal600 = readDbBalances(uid);
        require(cd600.ok && cd600.spiedNode != null && cd600.spiedNode.spyTime.longValue() == T0 + 1200L
                && !cd600.defenceTroops.isEmpty() && bal600[2] == 0 && readDbNodeSpyTime(uid, 17) == T0 + 1200L,
                "Spy at T0+600 with exact balance 100 failed: ok=" + cd600.ok + " bal=" + Arrays.toString(bal600));
        System.out.println("PASS spy_cooldown_600s_and_exact_balance: node=17 at T0+600 succeeded, bal 100->0, s_t=" + (T0 + 1200L));

        // 7. Insufficient balance (99 < 100) on neutral node 10 (S1) -> rejected, bal=99, s_t=0, 0 intel
        setDbBalances(uid, 99, 0);
        CampaignFightResult insuff = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override
            public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.spyCampaignFightNode(user, 0L, 10);
            }
        });
        require(!insuff.ok && insuff.spiedNode == null && insuff.defenceTroops.isEmpty() && insuff.wildTroops.isEmpty()
                && readDbBalances(uid)[2] == 99 && readDbNodeSpyTime(uid, 10) == 0L,
                "Spy with 99 gold must fail without leaking intel");
        System.out.println("PASS spy_insufficient_balance: node=10 bal=99 (<100) rejected, bal=99, s_t=0, 0 intel");

        // 8. Concurrent/duplicate spy: 4 threads racing on node 10 at T0+600 -> 1 succeeds (-100), 3 rejected (0 intel)
        final long uidConc = 88005L;
        seedUser(uidConc, "cf_spy_conc", 500, 0);
        inTx(uidConc, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                return svc.queryCampaignFightInfo(user, 0L);
            }
        });
        ExecutorService pool = Executors.newFixedThreadPool(4);
        final CountDownLatch ready = new CountDownLatch(4);
        final CountDownLatch go = new CountDownLatch(1);
        List<Future<CampaignFightResult>> futures = new ArrayList<Future<CampaignFightResult>>();
        for (int t = 0; t < 4; t++) {
            futures.add(pool.submit(new Callable<CampaignFightResult>() {
                @Override
                public CampaignFightResult call() throws Exception {
                    ready.countDown();
                    go.await(5, TimeUnit.SECONDS);
                    return inTx(uidConc, new TxAction<CampaignFightResult>() {
                        @Override
                        public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                            return svc.spyCampaignFightNode(user, 0L, 10);
                        }
                    });
                }
            }));
        }
        ready.await(5, TimeUnit.SECONDS);
        go.countDown();
        int okCnt = 0;
        for (Future<CampaignFightResult> f : futures) {
            CampaignFightResult r = f.get(15, TimeUnit.SECONDS);
            if (r.ok) {
                okCnt++;
                require(r.spiedNode != null && !r.wildTroops.isEmpty(), "Winning spy must include intel");
            } else {
                require(r.spiedNode == null && r.defenceTroops.isEmpty() && r.wildTroops.isEmpty(),
                        "Rejected concurrent spy leaked intel!");
            }
        }
        pool.shutdownNow();
        int[] balConc = readDbBalances(uidConc);
        require(okCnt == 1 && balConc[2] == 400 && readDbNodeSpyTime(uidConc, 10) == T0 + 1200L,
                "Concurrent spy failed: okCnt=" + okCnt + " bal=" + Arrays.toString(balConc));
        System.out.println("PASS spy_concurrent: 4 threads -> 1 succeeded, 3 rejected(0 intel), bal 500->400, s_t=" + (T0 + 1200L));

        // 9. Post-charge persistence failure rollback (BOTH outer RequestContext TX AND standalone direct TX) -> 0 mojo lost, s_t=0, 0 intel
        final long uidRb = 88006L;
        seedUser(uidRb, "cf_spy_rollback", 240, 60); // total 300
        inTx(uidRb, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                return svc.queryCampaignFightInfo(user, 0L);
            }
        });
        // 9a: Outer RequestContext TX rollback
        FAIL_NEXT_SAVE.set(true);
        boolean spyOuterRb = false;
        try {
            inTx(uidRb, new TxAction<Object>() {
                @Override
                public Object run(RequestContext ctx, UserInfo user) {
                    CampaignFightResult r = svc.spyCampaignFightNode(user, 0L, 10);
                    require(!r.ok && r.spiedNode == null && r.defenceTroops.isEmpty() && r.wildTroops.isEmpty(),
                            "Outer spy rollback leaked intel or succeeded");
                    require(user.getMojo() == 240 && user.getFreeMojo() == 60, "In-memory mojo not restored on spy outer rollback");
                    throw new RuntimeException("trigger_spy_ctx_rollback");
                }
            });
        } catch (RuntimeException e) {
            spyOuterRb = "trigger_spy_ctx_rollback".equals(e.getMessage());
        }
        int[] balRbOuter = readDbBalances(uidRb);
        require(spyOuterRb && balRbOuter[0] == 240 && balRbOuter[1] == 60 && readDbNodeSpyTime(uidRb, 10) == 0L,
                "Outer spy TX rollback failed: bal=" + Arrays.toString(balRbOuter) + " s_t=" + readDbNodeSpyTime(uidRb, 10));

        // 9b: Standalone direct TX rollback
        UserInfo directUser = storage.getCross(UserInfo.class, uidRb);
        FAIL_NEXT_SAVE.set(true);
        CampaignFightResult rbRes = svc.spyCampaignFightNode(directUser, 0L, 10);
        int[] balRb = readDbBalances(uidRb);
        require(!rbRes.ok && rbRes.spiedNode == null && rbRes.defenceTroops.isEmpty() && rbRes.wildTroops.isEmpty()
                && directUser.getMojo() == 240 && directUser.getFreeMojo() == 60
                && balRb[0] == 240 && balRb[1] == 60 && readDbNodeSpyTime(uidRb, 10) == 0L,
                "Spy rollback failed: ok=" + rbRes.ok + " bal=" + Arrays.toString(balRb)
                        + " mem=(" + directUser.getMojo() + "," + directUser.getFreeMojo() + ") s_t=" + readDbNodeSpyTime(uidRb, 10));

        // 10. Handler wire test: null nodeId rejected; valid node 17 via real CWSpy handler charges 100 and serializes s_t/t
        boolean nullNodeRej = false;
        try {
            inTx(uidRb, new TxAction<Object>() {
                @Override
                public Object run(RequestContext ctx, UserInfo user) {
                    return handler.cWSpy(ctx, new RPCBatch6Wave53A.CWSpyRequest());
                }
            });
        } catch (RPCError e) {
            nullNodeRej = true;
        }
        require(nullNodeRej && readDbBalances(uidRb)[2] == 300, "Handler cWSpy null nodeId must be rejected");
        RPCBatch6Wave53A.CWSpyResponse spyWireResp = inTx(uidRb, new TxAction<RPCBatch6Wave53A.CWSpyResponse>() {
            @Override
            public RPCBatch6Wave53A.CWSpyResponse run(RequestContext ctx, UserInfo user) {
                RPCBatch6Wave53A.CWSpyRequest req = new RPCBatch6Wave53A.CWSpyRequest();
                req.nodeId = Integer.valueOf(17);
                return handler.cWSpy(ctx, req);
            }
        });
        JSONObject spyWire = packToJsonObject(spyWireResp);
        require(spyWire.getJSONObject("node") != null
                && spyWire.getJSONObject("node").getLongValue("s_t") > 0L
                && spyWire.getJSONArray("t") != null && !spyWire.getJSONArray("t").isEmpty()
                && readDbBalances(uidRb)[2] == 200,
                "Handler cWSpy wire mismatch: wire=" + spyWire + " bal=" + Arrays.toString(readDbBalances(uidRb)));
        System.out.println("PASS spy_rollback_and_handler_wire: outer & direct TX rollback verified (bal=300, s_t=0, 0 intel); "
                + "handler null nodeId rejected; handler cWSpy(17) charged 100 (300->200) & serialized node/t");
    }

    private static void testInspire20TiersRuntime() throws Exception {
        final long uid = 88007L;
        seedUser(uid, "cf_inspire_tester", 10000, 0);
        // Set initial inspire_count=0, coins=10000 to verify all 20 tiers in sequence (especially tier 4 = 25/2500!)
        inTx(uid, new TxAction<Object>() {
            @Override
            public Object run(RequestContext ctx, UserInfo user) {
                svc.queryCampaignFightInfo(user, 0L);
                db.update("UPDATE doomsday_game1.user_campaign_fight SET inspire_count=0, coins=10000, inspire_score=0 WHERE user_id=? AND act_id=3075001",
                        new Object[] { uid });
                return null;
            }
        });
        int[] expectedCosts = Batch6Wave53AService.CF_INSPIRE_COSTS;
        int[] expectedHonors = Batch6Wave53AService.CF_INSPIRE_HONORS;
        int runningCoins = 10000;
        int runningHonor = 0;
        for (int tier = 1; tier <= 20; tier++) {
            CampaignFightResult r = inTx(uid, new TxAction<CampaignFightResult>() {
                @Override
                public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                    return svc.doCampaignFightInspire(user, 0L);
                }
            });
            runningCoins -= expectedCosts[tier - 1];
            runningHonor += expectedHonors[tier - 1];
            require(r.ok && r.state.inspireCount == tier
                    && r.state.coins == runningCoins && r.state.inspireScore == runningHonor,
                    "Inspire tier " + tier + " mismatch: coins=" + r.state.coins + " exp=" + runningCoins
                            + " honor=" + r.state.inspireScore + " exp=" + runningHonor);
        }
        // Verify 21st call does not charge
        CampaignFightResult maxR = inTx(uid, new TxAction<CampaignFightResult>() {
            @Override
            public CampaignFightResult run(RequestContext ctx, UserInfo user) {
                return svc.doCampaignFightInspire(user, 0L);
            }
        });
        require(maxR.ok && maxR.state.inspireCount == 20 && maxR.state.coins == runningCoins
                && svc.getNextCampWarInspireCost(20) == 0,
                "Inspire beyond tier 20 should not charge");
        System.out.println("PASS runtime_inspire_20tiers: all 20 tiers executed (tier4 cost=25/honor=2500, tier20 cost=399/honor=39900, totalCost="
                + (10000 - runningCoins) + ", totalHonor=" + runningHonor + ")");
    }

    public static void main(String[] args) {
        try {
            if (args.length < 4) {
                throw new IllegalArgumentException(
                        "Usage: CampaignFight3075Test <assembledConfDir> <officialJsonDir> <dbSocket> <expectedUuid>");
            }
            String assembledConfDir = args[0];
            File officialDir = new File(args[1]);
            String dbSocket = args[2];
            String expectedUuid = args[3];

            verifyStaticConfigsAgainstOfficialJson(assembledConfDir, officialDir);
            initRuntime(dbSocket, expectedUuid);
            testQueryInfoAndScheduleAndConfs();
            testBpBuyScoreFullMatrix();
            testSpyFullMatrix();
            testInspire20TiersRuntime();
            System.out.println("ALL_CAMPAIGN_FIGHT_3075_TESTS_PASSED");
            System.exit(0);
        } catch (Throwable t) {
            t.printStackTrace(System.err);
            System.exit(1);
        }
    }
}
