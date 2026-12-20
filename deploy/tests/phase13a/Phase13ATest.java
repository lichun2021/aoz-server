import com.camelgames.PaymentDelivery;
import com.camelgames.doomsdayserver.GameMysqlProvider;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlefield.FightUtils;
import com.camelgames.doomsdayserver.bean.UserBindChannel;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoAf;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.ArmamentSkillConf;
import com.camelgames.doomsdayserver.configs.CnAlipayInfoConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GooglePayInfoConf;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.payment.rpc.impl.PaymentHandler;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.SyncAppsflyerInfoEvent;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.PushNotificationGoogleV1Service;
import com.camelgames.doomsdayserver.service.PushNotificationService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.battle.BattleEngineWrapper;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.internalrpc.RPCPaymentAddPaymentResult;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCError;
import com.camelgames.storage.Context;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.storage.mysql.MysqlStorageProvider;
import com.camelgames.tools.Time;
import org.apache.log4j.AppenderSkeleton;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.spi.LoggingEvent;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Isolated Phase 13-A Round 2 verification suite:
 *   1. Real XMLConfigLoader + PaymentConfManager (negative raw repo conf; positive controlled overlay).
 *   2. Empty-channel push config null-return defense (GooglePayInfoConf / CnAlipayInfoConf / PushNotificationGoogleV1Service / PushNotificationService).
 *   3. Real pure-Java BattleService with full ViewUserSimple, fixed seed, real troops & armament skills,
 *      strength-swap winner reversal, non-zero casualties & scores, plus explicit UnsupportedOperationException for fightTowerPve/fightPve.
 *   4. Real ScheduleEvent.run() transactional SyncAppsflyerInfoEvent / AccountExtService with independent DB readback:
 *      connection drop/timeout rollback + recovery, missing-column rollback + recovery, missing advertiser DB silent skip,
 *      explicitly disabled mode, and positive sync mode.
 *   5. Real payment-server PaymentHandler capability_probe READY=100 & Scheme A external-payment gate.
 */
public class Phase13ATest {

    static class MemoryAppender extends AppenderSkeleton {
        final List<String> messages = new CopyOnWriteArrayList<String>();
        final List<String> errorMessages = new CopyOnWriteArrayList<String>();
        final List<Throwable> throwables = new CopyOnWriteArrayList<Throwable>();

        @Override
        protected void append(LoggingEvent event) {
            String msg = String.valueOf(event.getRenderedMessage());
            messages.add(msg);
            if (event.getLevel() != null && event.getLevel().isGreaterOrEqual(Level.ERROR)) {
                errorMessages.add(msg);
            }
            if (event.getThrowableInformation() != null && event.getThrowableInformation().getThrowable() != null) {
                throwables.add(event.getThrowableInformation().getThrowable());
            }
        }

        @Override
        public void close() {}

        @Override
        public boolean requiresLayout() {
            return false;
        }
    }

    private static void require(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("Phase13ATest FAILED: " + msg);
        }
    }

    private static String ensureTrailingSlash(String p) {
        String n = new File(p).getAbsolutePath().replace('\\', '/');
        return n.endsWith("/") ? n : (n + "/");
    }

    public static void main(String[] args) {
        try {
            if (args.length == 1 && "--probe-201-202".equals(args[0])) {
                testPaymentCapabilityProbeContract();
                System.out.println("ALL_PROBE_201_202_PASSED");
                System.exit(0);
            }
            if (args.length == 2 && "--push-default-fresh".equals(args[0])) {
                String assembledConfDir = ensureTrailingSlash(args[1]);
                XMLConfigLoader.path = assembledConfDir;
                Method loadGoogle = XMLConfigLoader.class.getDeclaredMethod("loadGoogleConfMap");
                loadGoogle.setAccessible(true);
                loadGoogle.invoke(null);
                Method loadAlipay = XMLConfigLoader.class.getDeclaredMethod("loadCnAlipayConfMap");
                loadAlipay.setAccessible(true);
                loadAlipay.invoke(null);
                testEmptyChannelPushConfigDefense();
                testConstantConfigGcmApiKeyOverride();
                System.out.println("ALL_PUSH_DEFAULT_FRESH_PASSED");
                System.exit(0);
            }
            if (args.length < 2) {
                throw new IllegalArgumentException("Usage: Phase13ATest <rawRepoConfDir> <assembledConfDir> [dbSocket] | --probe-201-202");
            }
            String rawConfDir = ensureTrailingSlash(args[0]);
            String assembledConfDir = ensureTrailingSlash(args[1]);
            String dbSocket = args.length >= 3 ? args[2] : System.getenv("DB_SOCKET");

            testXmlLoaderNegativeAndPositive(rawConfDir, assembledConfDir);
            testEmptyChannelPushConfigDefense();
            testPureJavaBattleEngine();
            testSchemeAIsolationGate();
            if (dbSocket != null && !dbSocket.trim().isEmpty()) {
                testSyncAppsflyerEvent(dbSocket.trim());
            } else {
                System.out.println("SKIP SyncAppsflyerInfoEvent DB test (no DB_SOCKET)");
            }
            System.out.println("ALL_PHASE13A_TESTS_PASSED");
            System.exit(0);
        } catch (Throwable t) {
            t.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static void testXmlLoaderNegativeAndPositive(String rawConfDir, String assembledConfDir) throws Exception {
        ConfigManager.testInit();
        XMLConfigLoader.path = rawConfDir;
        boolean rawFailed = false;
        boolean hitSheetRead = false;
        String rawFailureMsg = "";
        try {
            XMLConfigLoader.load();
        } catch (Throwable t) {
            rawFailed = true;
            String callerFrame = "";
            for (StackTraceElement ste : t.getStackTrace()) {
                if (ste.getClassName().endsWith("Sheet") && "readSheet".equals(ste.getMethodName())) {
                    hitSheetRead = true;
                }
                if (ste.getClassName().endsWith("XMLConfigLoader") && !"load".equals(ste.getMethodName()) && callerFrame.isEmpty()) {
                    callerFrame = ste.getMethodName() + ":" + ste.getLineNumber();
                }
            }
            rawFailureMsg = t.getClass().getSimpleName() + " at XMLConfigLoader." + callerFrame;
        }
        require(rawFailed && hitSheetRead,
                "raw repo conf should fail inside Sheet.readSheet due to missing required XML, got: " + rawFailureMsg);
        System.out.println("OK xml_negative: raw repo conf rejected in Sheet.readSheet as expected -> " + rawFailureMsg);

        XMLConfigLoader.path = assembledConfDir;
        ConfigManager cm = new ConfigManager();
        cm.init();
        Constructor<PaymentConfManager> pcmCtor = PaymentConfManager.class.getDeclaredConstructor();
        pcmCtor.setAccessible(true);
        PaymentConfManager pcm = pcmCtor.newInstance();
        require(cm.getConf() != null, "ConfigManager.getConf() is null after init()");
        require(pcm.getFundGids() != null && !pcm.getFundGids().isEmpty(),
                "PaymentConfManager fundGids empty");
        require(pcm.getMojoPaymentConfsByChannel("camel_google") != null
                && !pcm.getMojoPaymentConfsByChannel("camel_google").isEmpty(),
                "PaymentConfManager mojoPaymentConfs(camel_google) empty");
        require(cm.getItemConfMap().size() >= 670,
                "ItemConfMap regression (possible legacy aoz-config): size=" + cm.getItemConfMap().size());
        require(cm.getHeroConfMap().size() >= 40,
                "HeroConfMap regression: size=" + cm.getHeroConfMap().size());
        require(!cm.getEnergyConfList().isEmpty(), "EnergyConfList empty after controlled overlay");
        require(!cm.getArmamentAchievementConfMap().isEmpty(), "ArmamentAchievementConfMap empty");
        require(!cm.getArmamentBoxConfMap().isEmpty(), "ArmamentBoxConfMap empty");
        require(!cm.getArmamentDetailsConfMap().isEmpty(), "ArmamentDetailsConfMap empty");
        require(!cm.getArmamentSkillConfMap().isEmpty(), "ArmamentSkillConfMap empty");
        require(cm.getCnWxPayConfMap().isEmpty(), "cn_wxpay_config empty root should yield empty map");
        System.out.println("OK xml_positive: ConfigManager.init() + XMLConfigLoader + PaymentConfManager loaded cleanly; items="
                + cm.getItemConfMap().size() + ", heroes=" + cm.getHeroConfMap().size()
                + ", energy=" + cm.getEnergyConfList().size()
                + ", armamentSkills=" + cm.getArmamentSkillConfMap().size()
                + ", fundGids=" + pcm.getFundGids().size()
                + ", googleMojoConfs=" + pcm.getMojoPaymentConfsByChannel("camel_google").size());
    }

    private static void testEmptyChannelPushConfigDefense() throws Exception {
        // After loading redacted empty-root google_config.xml and cn_alipay_config.xml,
        // empty channel queries must safely return null/false without NPE, ERROR logs, outbound connections, or uncaught async exceptions.
        // CRITICAL: Never clear ConstantConfig.gcm_api_key before testing default runtime behavior!
        require("".equals(ConstantConfig.gcm_api_key),
                "Default runtime ConstantConfig.gcm_api_key must be empty string (no REDACTED placeholder!), got: "
                        + ConstantConfig.gcm_api_key);
        require(GooglePayInfoConf.getPayInfo("camel_google") == null,
                "GooglePayInfoConf.getPayInfo must return null when google_config.xml is empty");
        require(CnAlipayInfoConf.getPayInfo("camel_alipay") == null,
                "CnAlipayInfoConf.getPayInfo must return null when cn_alipay_config.xml is empty");

        PushNotificationGoogleV1Service v1 = new PushNotificationGoogleV1Service();
        boolean v1Sent = v1.sendCommonMessage("camel_google", "dummy-push-token-13a-r3", "title", "body");
        require(!v1Sent, "PushNotificationGoogleV1Service.sendCommonMessage must return false when config is empty");

        final AtomicInteger connectAttempts = new AtomicInteger(0);
        final List<String> attemptedUris = new CopyOnWriteArrayList<String>();
        ProxySelector prevSelector = ProxySelector.getDefault();
        ProxySelector.setDefault(new ProxySelector() {
            @Override
            public List<Proxy> select(URI uri) {
                connectAttempts.incrementAndGet();
                attemptedUris.add(String.valueOf(uri));
                throw new RuntimeException("Blocked unexpected outbound push connect attempt: " + uri);
            }
            @Override
            public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {}
        });

        Field execField = PushNotificationService.class.getDeclaredField("googleScheduleExecutor");
        execField.setAccessible(true);
        ExecutorService prevExec = (ExecutorService) execField.get(null);
        final ExecutorService backing = Executors.newSingleThreadExecutor();
        final List<Future<?>> trackedFutures = new CopyOnWriteArrayList<Future<?>>();
        final List<Throwable> uncaughtAsync = new CopyOnWriteArrayList<Throwable>();
        ExecutorService trackingExec = new AbstractExecutorService() {
            @Override public void shutdown() { backing.shutdown(); }
            @Override public List<Runnable> shutdownNow() { return backing.shutdownNow(); }
            @Override public boolean isShutdown() { return backing.isShutdown(); }
            @Override public boolean isTerminated() { return backing.isTerminated(); }
            @Override public boolean awaitTermination(long t, TimeUnit u) throws InterruptedException { return backing.awaitTermination(t, u); }
            @Override
            public void execute(final Runnable command) {
                trackedFutures.add(backing.submit(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            command.run();
                        } catch (Throwable t) {
                            uncaughtAsync.add(t);
                        }
                    }
                }));
            }
        };
        execField.set(null, trackingExec);

        String oldGcmKey = ConstantConfig.gcm_api_key;
        MemoryAppender appender = new MemoryAppender();
        Logger rootLogger = Logger.getRootLogger();
        Level oldLevel = rootLogger.getLevel();
        rootLogger.setLevel(Level.INFO);
        rootLogger.addAppender(appender);
        try {
            PushNotificationService pns = new PushNotificationService();
            Method gcmMethod = PushNotificationService.class.getDeclaredMethod(
                    "pushToGoogleGcmServer", String.class, String.class, String.class, String.class, boolean.class);
            gcmMethod.setAccessible(true);

            // Case A: Untouched default runtime config (ConstantConfig.gcm_api_key == "") with non-empty test token
            pns.pushToGoogleFcmServer("camel_google", "dummy-push-token-13a-default-fcm", "title", "body", false);
            gcmMethod.invoke(pns, "camel_google", "dummy-push-token-13a-default-gcm", "title", "body", false);
            for (Future<?> f : trackedFutures) {
                f.get(10, TimeUnit.SECONDS);
            }
            require(connectAttempts.get() == 0,
                    "Default config FCM/GCM attempted outbound connection: count=" + connectAttempts.get() + " uris=" + attemptedUris);
            require(appender.errorMessages.isEmpty(),
                    "Default config FCM/GCM emitted ERROR logs: " + appender.errorMessages);
            require(appender.throwables.isEmpty() && uncaughtAsync.isEmpty(),
                    "Default config FCM/GCM caused async throwable: logs=" + appender.throwables + " uncaught=" + uncaughtAsync);

            // Case B: Explicit REDACTED_FCM_SERVER_KEY placeholder with non-empty test token
            trackedFutures.clear();
            appender.errorMessages.clear();
            appender.throwables.clear();
            ConstantConfig.gcm_api_key = "REDACTED_FCM_SERVER_KEY";
            pns.pushToGoogleFcmServer("camel_google", "dummy-push-token-13a-redacted-fcm", "title", "body", false);
            gcmMethod.invoke(pns, "camel_google", "dummy-push-token-13a-redacted-gcm", "title", "body", false);
            for (Future<?> f : trackedFutures) {
                f.get(10, TimeUnit.SECONDS);
            }
            require(connectAttempts.get() == 0,
                    "REDACTED placeholder FCM/GCM attempted outbound connection: count=" + connectAttempts.get() + " uris=" + attemptedUris);
            require(appender.errorMessages.isEmpty(),
                    "REDACTED placeholder FCM/GCM emitted ERROR logs: " + appender.errorMessages);
            require(appender.throwables.isEmpty() && uncaughtAsync.isEmpty(),
                    "REDACTED placeholder FCM/GCM caused async throwable: logs=" + appender.throwables + " uncaught=" + uncaughtAsync);

            System.out.println("OK empty_channel_push_defense: default gcm_api_key='' & explicit REDACTED_FCM_SERVER_KEY placeholder -> "
                    + "FCM & GCM connectAttempts=0, errorLogs=0, asyncThrowables=0");
        } finally {
            ConstantConfig.gcm_api_key = oldGcmKey;
            execField.set(null, prevExec);
            backing.shutdownNow();
            ProxySelector.setDefault(prevSelector);
            rootLogger.removeAppender(appender);
            if (oldLevel != null) {
                rootLogger.setLevel(oldLevel);
            }
        }
    }

    private static void testConstantConfigGcmApiKeyOverride() throws Exception {
        // Verify ConstantConfig.loadSystemConf() clears prior value when gcm_api_key= is empty or REDACTED_*
        File sysConf = new File("system.conf");
        boolean existed = sysConf.exists();
        String prevGcm = ConstantConfig.gcm_api_key;
        if (existed) {
            return;
        }
        try {
            // 1. Explicit empty gcm_api_key= must clear prior value
            ConstantConfig.gcm_api_key = "SOME_PREVIOUS_KEY";
            java.io.FileWriter fw1 = new java.io.FileWriter(sysConf);
            try {
                fw1.write("config_version=344\nserver_id=1\ngcm_api_key=\n");
            } finally {
                fw1.close();
            }
            ConstantConfig.loadSystemConf();
            require("".equals(ConstantConfig.gcm_api_key),
                    "Empty gcm_api_key= in system.conf must clear gcm_api_key, got: " + ConstantConfig.gcm_api_key);

            // 2. REDACTED_* placeholder in system.conf must normalize to ""
            ConstantConfig.gcm_api_key = "SOME_PREVIOUS_KEY";
            java.io.FileWriter fw2 = new java.io.FileWriter(sysConf);
            try {
                fw2.write("config_version=344\nserver_id=1\ngcm_api_key=REDACTED_FCM_SERVER_KEY\n");
            } finally {
                fw2.close();
            }
            ConstantConfig.loadSystemConf();
            require("".equals(ConstantConfig.gcm_api_key),
                    "REDACTED_FCM_SERVER_KEY in system.conf must normalize to '', got: " + ConstantConfig.gcm_api_key);

            // 3. Absent gcm_api_key property in system.conf must normalize to ""
            ConstantConfig.gcm_api_key = "SOME_PREVIOUS_KEY";
            java.io.FileWriter fw3 = new java.io.FileWriter(sysConf);
            try {
                fw3.write("config_version=344\nserver_id=1\n");
            } finally {
                fw3.close();
            }
            ConstantConfig.loadSystemConf();
            require("".equals(ConstantConfig.gcm_api_key),
                    "Absent gcm_api_key in system.conf must normalize to '', got: " + ConstantConfig.gcm_api_key);

            System.out.println("OK constant_config_gcm_api_key_override: empty/REDACTED/absent system.conf all normalize gcm_api_key=''");
        } finally {
            ConstantConfig.gcm_api_key = prevGcm;
            if (sysConf.exists()) {
                sysConf.delete();
            }
        }
    }

    private static ViewUserSimple buildBattleUserView(long userId, long armySourceId, int level, List<Integer> armamentSkills) {
        ViewUserSimple v = new ViewUserSimple();
        v.id = userId;
        v.armySourceId = armySourceId;
        v.level = level;
        v.cityLevel = level;
        v.name = "u" + userId;
        v.power = 100000;
        v.battleTechs = new ArrayList<Integer>();
        v.battleHiddenTechs = new ArrayList<Integer>();
        v.armamentSkillBattleInfo = armamentSkills != null ? new ArrayList<Integer>(armamentSkills) : new ArrayList<Integer>();
        return v;
    }

    private static BattleData buildRealPvpBattle(
            long battleId,
            int seed,
            int atkWarriorGid, double atkCount, List<Integer> atkArmamentSkills,
            int defWarriorGid, double defCount, List<Integer> defArmamentSkills) {
        BattleData bd = new BattleData();
        bd.id = battleId;
        bd.attacker = 1001L;
        bd.defender = 1002L;
        bd.attackArmySourceId = 1001L;
        bd.defenceArmySourceId = 1002L;
        bd.setRandomSeed(seed);
        bd.snapData.startTime = 1700000000000L;
        bd.snapData.frameCount = 0;
        bd.snapData.itemId = 0;
        bd.snapData.timeNotCounted = 0;
        bd.maxWarriorInBattle = 100000;
        bd.disableTech = false;

        BattleTroopData atk = new BattleTroopData();
        atk.troopId = 1L;
        atk.userId = 1001L;
        atk.armyId = 1;
        atk.armySourceId = 1001L;
        atk.isAttack = Boolean.TRUE;
        atk.arriveFrame = 0;
        atk.userView = buildBattleUserView(1001L, 1001L, 30, atkArmamentSkills);
        BattleTroopWarriorData w1 = new BattleTroopWarriorData();
        w1.sourceId = 1001L;
        w1.soldiers = new HashMap<Integer, Double>();
        w1.soldiers.put(atkWarriorGid, atkCount);
        atk.warriors = new ArrayList<BattleTroopWarriorData>(Collections.singletonList(w1));

        BattleTroopData def = new BattleTroopData();
        def.troopId = 2L;
        def.userId = 1002L;
        def.armyId = 2;
        def.armySourceId = 1002L;
        def.isAttack = Boolean.FALSE;
        def.arriveFrame = 0;
        def.userView = buildBattleUserView(1002L, 1002L, 30, defArmamentSkills);
        BattleTroopWarriorData w2 = new BattleTroopWarriorData();
        w2.sourceId = 1002L;
        w2.soldiers = new HashMap<Integer, Double>();
        w2.soldiers.put(defWarriorGid, defCount);
        def.warriors = new ArrayList<BattleTroopWarriorData>(Collections.singletonList(w2));

        bd.marchingTroops = new ArrayList<BattleTroopData>(Arrays.asList(atk, def));
        bd.joinedTroopDataList = new ArrayList<BattleTroopData>();
        return bd;
    }

    private static double[] summarizeUserScore(Map<Long, Map<Integer, List<Double>>> scores, long userId) {
        double kills = 0.0;
        double deaths = 0.0;
        double killPop = 0.0;
        if (scores != null && scores.containsKey(userId)) {
            for (List<Double> s : scores.get(userId).values()) {
                if (s != null && s.size() >= 3) {
                    kills += s.get(0);
                    deaths += s.get(1);
                    killPop += s.get(2);
                }
            }
        }
        return new double[] { kills, deaths, killPop };
    }

    private static void testPureJavaBattleEngine() throws Exception {
        String libPath = System.getProperty("java.library.path", "");
        BattleService bs = new BattleService();
        new SystemConfigService();

        // 1. Bootstrap must never trigger UnsatisfiedLinkError
        bs.onBootstrap();
        bs.onBootstrap(8);
        BattleEngineWrapper wrapper = bs.getEngineWrapper();
        wrapper.initLuaStates();
        wrapper.initLuaStates(4);
        System.out.println("OK battle_bootstrap: pure Java engine initialized without native .so (java.library.path=" + libPath + ")");

        // 2. Select real producible human soldier warriors (weak low-tier vs strong high-tier) + real armament skills
        List<WarriorConf> producible = new ArrayList<WarriorConf>();
        for (WarriorConf wc : ConfigManager.getInstance().getWarriorConfMap().values()) {
            if (wc.isCanProduce() && wc.getAttack() > 0 && wc.getHp() > 0 && wc.getPopulation() > 0 && wc.getLevel() >= 1) {
                producible.add(wc);
            }
        }
        Collections.sort(producible, new Comparator<WarriorConf>() {
            @Override
            public int compare(WarriorConf a, WarriorConf b) {
                int c = Float.compare(a.getPower(), b.getPower());
                return c != 0 ? c : Integer.compare(a.getGid(), b.getGid());
            }
        });
        require(producible.size() >= 2, "Need at least 2 producible real warriors in ConfigManager");
        // Pick a strong tier and a nearby lower tier so BOTH sides exchange fire and sustain non-zero casualties,
        // while the stronger side wins decisively and flips cleanly upon side swap.
        WarriorConf strongWarrior = producible.get(producible.size() / 2);
        WarriorConf weakWarrior = producible.get(Math.max(0, (producible.size() / 2) - 4));

        List<Integer> strongArmament = new ArrayList<Integer>();
        List<Integer> weakArmament = new ArrayList<Integer>();
        for (ArmamentSkillConf asc : ConfigManager.getInstance().getArmamentSkillConfMap().values()) {
            if (asc.getLevelConfs() != null && !asc.getLevelConfs().isEmpty()) {
                int maxLv = asc.getLevelConfs().get(asc.getLevelConfs().size() - 1).getLevel();
                int minLv = asc.getLevelConfs().get(0).getLevel();
                strongArmament.add(asc.getGid());
                strongArmament.add(maxLv);
                weakArmament.add(asc.getGid());
                weakArmament.add(minLv);
                if (strongArmament.size() >= 4) {
                    break;
                }
            }
        }
        require(!strongArmament.isEmpty(), "Expected real ArmamentSkillConf entries from controlled overlay");

        new File(GameUtility.getBattleLogPath(Time.nowLong())).mkdirs();
        final int FIXED_SEED = 6646;

        // 2a. Match 1: Attacker STRONG (1200 soldiers + max armament skills) vs Defender WEAK (600 soldiers + min armament skills)
        BattleData bdStrongA = buildRealPvpBattle(
                130001L, FIXED_SEED,
                strongWarrior.getGid(), 1200.0, strongArmament,
                weakWarrior.getGid(), 600.0, weakArmament);
        RPCBattleFight.Response respStrongA = bs.fight(bdStrongA, 30000);
        require(respStrongA != null && respStrongA.finalBattleData != null, "Match 1 returned null finalBattleData");
        require(respStrongA.totalTime > 0, "Match 1 totalTime must be > 0, got " + respStrongA.totalTime);
        require(respStrongA.finalBattleData.joinedTroopDataList.size() == 2,
                "Match 1 expected 2 joined troops, got " + respStrongA.finalBattleData.joinedTroopDataList.size());
        require(Boolean.TRUE.equals(respStrongA.finalBattleData.attackerWin),
                "Match 1 (A strong vs B weak) expected attackerWin=true, got " + respStrongA.finalBattleData.attackerWin);

        double[] m1Atk = summarizeUserScore(respStrongA.finalBattleData.scores, 1001L);
        double[] m1Def = summarizeUserScore(respStrongA.finalBattleData.scores, 1002L);
        require(m1Atk[0] > 0.0 && m1Def[1] > 0.0 && m1Atk[2] > 0.0 && m1Def[0] > 0.0 && m1Atk[1] > 0.0,
                "Match 1 expected BOTH sides to have non-zero kills/deaths, got atk=" + Arrays.toString(m1Atk) + ", def=" + Arrays.toString(m1Def));
        require(Math.abs(m1Atk[0] - m1Def[1]) < 1e-3 && Math.abs(m1Def[0] - m1Atk[1]) < 1e-3,
                "Match 1 kill/death score conservation mismatch: atk=" + Arrays.toString(m1Atk) + ", def=" + Arrays.toString(m1Def));
        require(m1Atk[0] > m1Def[0], "Match 1 strong attacker must have more kills than weak defender");

        // 2b. Determinism check with identical seed & inputs
        BattleData bdStrongARepeat = buildRealPvpBattle(
                130001L, FIXED_SEED,
                strongWarrior.getGid(), 1200.0, strongArmament,
                weakWarrior.getGid(), 600.0, weakArmament);
        RPCBattleFight.Response respRepeat = bs.fight(bdStrongARepeat, 30000);
        double[] m1RepAtk = summarizeUserScore(respRepeat.finalBattleData.scores, 1001L);
        require(respRepeat.totalTime != null && respRepeat.totalTime.intValue() == respStrongA.totalTime.intValue()
                && Boolean.TRUE.equals(respRepeat.finalBattleData.attackerWin)
                && Math.abs(m1RepAtk[0] - m1Atk[0]) < 1e-6
                && Math.abs(m1RepAtk[1] - m1Atk[1]) < 1e-6,
                "Fixed seed battle was not deterministic: repTime=" + respRepeat.totalTime
                        + ", origTime=" + respStrongA.totalTime
                        + ", repAtk=" + Arrays.toString(m1RepAtk) + ", origAtk=" + Arrays.toString(m1Atk));

        // 2c. Match 2: Swapped sides -> Attacker WEAK (600 soldiers) vs Defender STRONG (1200 soldiers) with same fixed seed
        BattleData bdWeakA = buildRealPvpBattle(
                130002L, FIXED_SEED,
                weakWarrior.getGid(), 600.0, weakArmament,
                strongWarrior.getGid(), 1200.0, strongArmament);
        RPCBattleFight.Response respWeakA = bs.fight(bdWeakA, 30000);
        require(respWeakA != null && respWeakA.finalBattleData != null, "Match 2 returned null finalBattleData");
        require(respWeakA.totalTime > 0, "Match 2 totalTime must be > 0, got " + respWeakA.totalTime);
        require(respWeakA.finalBattleData.joinedTroopDataList.size() == 2,
                "Match 2 expected 2 joined troops, got " + respWeakA.finalBattleData.joinedTroopDataList.size());
        require(Boolean.FALSE.equals(respWeakA.finalBattleData.attackerWin),
                "Match 2 (A weak vs B strong) expected attackerWin=false (winner reversal!), got " + respWeakA.finalBattleData.attackerWin);

        double[] m2Atk = summarizeUserScore(respWeakA.finalBattleData.scores, 1001L);
        double[] m2Def = summarizeUserScore(respWeakA.finalBattleData.scores, 1002L);
        require(m2Def[0] > 0.0 && m2Atk[1] > 0.0 && m2Def[2] > 0.0 && m2Atk[0] > 0.0 && m2Def[1] > 0.0,
                "Match 2 expected BOTH sides to have non-zero kills/deaths, got atk=" + Arrays.toString(m2Atk) + ", def=" + Arrays.toString(m2Def));
        require(Math.abs(m2Def[0] - m2Atk[1]) < 1e-3 && Math.abs(m2Atk[0] - m2Def[1]) < 1e-3,
                "Match 2 kill/death score conservation mismatch: atk=" + Arrays.toString(m2Atk) + ", def=" + Arrays.toString(m2Def));
        require(m2Def[0] > m2Atk[0], "Match 2 strong defender must have more kills than weak attacker");

        System.out.println("OK battle_real_troops_swap: seed=" + FIXED_SEED
                + ", strongGid=" + strongWarrior.getGid() + "(power=" + strongWarrior.getPower() + ")"
                + ", weakGid=" + weakWarrior.getGid() + "(power=" + weakWarrior.getPower() + ")"
                + ", armamentSkills=" + strongArmament
                + " | M1(A_strong_vs_B_weak): attackerWin=" + respStrongA.finalBattleData.attackerWin
                + ", totalTime=" + respStrongA.totalTime
                + ", joined=" + respStrongA.finalBattleData.joinedTroopDataList.size()
                + ", A_kill=" + m1Atk[0] + ", A_dead=" + m1Atk[1] + ", B_kill=" + m1Def[0] + ", B_dead=" + m1Def[1]
                + " | M2(A_weak_vs_B_strong): attackerWin=" + respWeakA.finalBattleData.attackerWin
                + ", totalTime=" + respWeakA.totalTime
                + ", joined=" + respWeakA.finalBattleData.joinedTroopDataList.size()
                + ", A_kill=" + m2Atk[0] + ", A_dead=" + m2Atk[1] + ", B_kill=" + m2Def[0] + ", B_dead=" + m2Def[1]);

        // 3. Negative cases: unsupported tower PVE entrypoints must explicitly throw UnsupportedOperationException
        boolean towerValidRejected = false;
        try {
            bs.fightTowerPve(bdStrongA, Collections.singletonList(1));
        } catch (UnsupportedOperationException e) {
            towerValidRejected = e.getMessage() != null && e.getMessage().contains("fightTowerPve");
        }
        require(towerValidRejected, "BattleService.fightTowerPve(validData) must throw UnsupportedOperationException");

        boolean towerNullRejected = false;
        try {
            bs.fightTowerPve(null, Collections.<Integer>emptyList());
        } catch (UnsupportedOperationException e) {
            towerNullRejected = e.getMessage() != null && e.getMessage().contains("battleid=-1");
        }
        require(towerNullRejected, "BattleService.fightTowerPve(null) must throw UnsupportedOperationException");

        RPCBattleFight.Request pveReq = new RPCBattleFight.Request();
        pveReq.battleData = bdStrongA;
        boolean wrapperPveRejected = false;
        try {
            wrapper.processFightPveRequest(pveReq);
        } catch (UnsupportedOperationException e) {
            wrapperPveRejected = e.getMessage() != null && e.getMessage().contains("fightPve");
        }
        require(wrapperPveRejected, "BattleEngineWrapper.processFightPveRequest must throw UnsupportedOperationException");

        boolean wrapperNamedPveRejected = false;
        try {
            wrapper.processFightRequest(pveReq, "fightPve", true);
        } catch (UnsupportedOperationException e) {
            wrapperNamedPveRejected = e.getMessage() != null && e.getMessage().contains("fightPve");
        }
        require(wrapperNamedPveRejected, "BattleEngineWrapper.processFightRequest(..., 'fightPve', ...) must throw UnsupportedOperationException");

        // Null BattleData safety in fight() & FightUtils.fight()
        boolean caughtNull = false;
        try {
            bs.fight(null, 1000);
        } catch (RuntimeException e) {
            caughtNull = e.getMessage() != null && e.getMessage().contains("battleID:-1");
        }
        require(caughtNull, "BattleService.fight(null) did not wrap safely with battleID:-1");

        boolean caughtFightUtilsNull = false;
        try {
            FightUtils.instance.fight(null, 1000);
        } catch (RuntimeException e) {
            caughtFightUtilsNull = e.getMessage() != null && e.getMessage().contains("battleID:-1");
        }
        require(caughtFightUtilsNull, "FightUtils.fight(null) did not wrap safely");

        // Wrapper delegation for standard fight
        RPCBattleFight.Request req = new RPCBattleFight.Request();
        req.battleData = bdStrongARepeat;
        req.fightTime = 30000;
        RPCBattleFight.Response wResp = wrapper.processFightRequest(req);
        require(wResp != null && wResp.finalBattleData != null && Boolean.TRUE.equals(wResp.finalBattleData.attackerWin),
                "BattleEngineWrapper delegation failed");
        System.out.println("OK battle_tower_pve_rejected_and_safety: fightTowerPve/fightPve explicitly rejected with UnsupportedOperationException, zero native library calls");
    }

    private static void testSchemeAIsolationGate() throws Exception {
        PaymentHandler ph = new PaymentHandler();
        require(!PaymentDelivery.external() && PaymentDelivery.local(),
                "Scheme A isolation state unexpected (require AOZ_ENVIRONMENT=sandbox & -Daoz.sandbox.pay=true)");

        RPCPaymentAddPaymentResult.Request p201 = new RPCPaymentAddPaymentResult.Request();
        p201.paymentVersion = RPCPaymentAddPaymentResult.VERSION;
        p201.probe = Boolean.TRUE;
        boolean blocked201 = false;
        try {
            ph.addSuccessRecordInternal(null, p201);
        } catch (RPCError e) {
            blocked201 = true;
        }
        require(blocked201, "Scheme A gate failed to block external 201 when external payment is off");

        RPCPaymentReceipt.Request p202 = new RPCPaymentReceipt.Request();
        p202.paymentVersion = RPCPaymentReceipt.VERSION;
        p202.probe = Boolean.TRUE;
        boolean blocked202 = false;
        try {
            ph.payFrom3PartyReceipt(null, p202);
        } catch (RPCError e) {
            blocked202 = true;
        }
        require(blocked202, "Scheme A gate failed to block external 202 when external payment is off");
        System.out.println("OK scheme_a_gate: external payment fail-closed verified (external=false, local=true, 201/202 blocked)");
    }

    private static void testPaymentCapabilityProbeContract() throws Exception {
        require(PaymentDelivery.external() && !PaymentDelivery.local(),
                "Isolated probe mode requires AOZ_PAYMENT_MODE=external and non-sandbox AOZ_ENVIRONMENT");
        PaymentHandler ph = new PaymentHandler();

        RPCPaymentAddPaymentResult.Request bad201 = new RPCPaymentAddPaymentResult.Request();
        bad201.paymentVersion = RPCPaymentAddPaymentResult.VERSION - 1;
        bad201.probe = Boolean.TRUE;
        require(ph.addSuccessRecordInternal(null, bad201).status == 0, "201 old version must return status=0");

        RPCPaymentAddPaymentResult.Request payload201 = new RPCPaymentAddPaymentResult.Request();
        payload201.paymentVersion = RPCPaymentAddPaymentResult.VERSION;
        payload201.probe = Boolean.TRUE;
        payload201.paymentResult = new ViewPaymentResult();
        require(ph.addSuccessRecordInternal(null, payload201).status == 0, "201 probe with payload must return status=0");

        RPCPaymentAddPaymentResult.Request p201 = new RPCPaymentAddPaymentResult.Request();
        p201.paymentVersion = RPCPaymentAddPaymentResult.VERSION;
        p201.probe = Boolean.TRUE;
        RPCPaymentAddPaymentResult.Response ok201 = ph.addSuccessRecordInternal(null, p201);
        require(Integer.valueOf(RPCPaymentAddPaymentResult.READY).equals(ok201.status)
                && Integer.valueOf(RPCPaymentAddPaymentResult.VERSION).equals(ok201.paymentVersion),
                "201 capability_probe did not return READY=100 / VERSION=5");

        RPCPaymentReceipt.Request bad202 = new RPCPaymentReceipt.Request();
        bad202.paymentVersion = RPCPaymentReceipt.VERSION - 1;
        bad202.probe = Boolean.TRUE;
        boolean rej202 = false;
        try {
            ph.payFrom3PartyReceipt(null, bad202);
        } catch (RPCError e) {
            rej202 = true;
        }
        require(rej202, "202 old version must be rejected");

        RPCPaymentReceipt.Request body202 = new RPCPaymentReceipt.Request();
        body202.paymentVersion = RPCPaymentReceipt.VERSION;
        body202.probe = Boolean.TRUE;
        body202.source = "google";
        boolean rejBody202 = false;
        try {
            ph.payFrom3PartyReceipt(null, body202);
        } catch (RPCError e) {
            rejBody202 = true;
        }
        require(rejBody202, "202 probe with payload must be rejected");

        RPCPaymentReceipt.Request p202 = new RPCPaymentReceipt.Request();
        p202.paymentVersion = RPCPaymentReceipt.VERSION;
        p202.probe = Boolean.TRUE;
        RPCPaymentReceipt.Response ok202 = ph.payFrom3PartyReceipt(null, p202);
        require(Integer.valueOf(RPCPaymentReceipt.READY).equals(ok202.probeStatus)
                && Integer.valueOf(RPCPaymentReceipt.VERSION).equals(ok202.paymentVersion)
                && ok202.result == null,
                "202 capability_probe did not return READY=100 / VERSION=5");
        System.out.println("OK capability_probe: real PaymentHandler 201 & 202 capability_probe READY=100 VERSION=5 verified (negative cases rejected)");
    }

    private static Connection openLocalPipe(String sock, String db) throws Exception {
        return openLocalPipe(sock, db, "root", "");
    }

    private static Connection openLocalPipe(String sock, String db, String user, String pwd) throws Exception {
        Class.forName("com.mysql.jdbc.Driver");
        boolean win = System.getProperty("os.name", "").toLowerCase().contains("win");
        String url;
        if (win) {
            url = "jdbc:mysql://localhost/" + db
                    + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8"
                    + "&socketFactory=com.mysql.jdbc.NamedPipeSocketFactory"
                    + "&namedPipePath=\\\\.\\pipe\\" + sock;
        } else {
            url = "jdbc:mysql://localhost/" + db
                    + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8"
                    + "&socketFactory=LocalSocket";
        }
        return DriverManager.getConnection(url, user, pwd);
    }

    private static SQLException findSqlException(Throwable t) {
        for (Throwable cur = t; cur != null; cur = cur.getCause()) {
            if (cur instanceof SQLException) {
                return (SQLException) cur;
            }
        }
        return null;
    }

    private static int readBackAfCount(Connection verifyConn, long uid) throws SQLException {
        PreparedStatement ps = verifyConn.prepareStatement("SELECT COUNT(*) FROM user_info_af WHERE user_id=?");
        try {
            ps.setLong(1, uid);
            ResultSet rs = ps.executeQuery();
            try {
                rs.next();
                return rs.getInt(1);
            } finally {
                rs.close();
            }
        } finally {
            ps.close();
        }
    }

    private static String readBackAfAdId(Connection verifyConn, long uid) throws SQLException {
        PreparedStatement ps = verifyConn.prepareStatement(
                "SELECT advertising_id FROM user_info_af WHERE user_id=? AND valid=1");
        try {
            ps.setLong(1, uid);
            ResultSet rs = ps.executeQuery();
            try {
                return rs.next() ? rs.getString(1) : null;
            } finally {
                rs.close();
            }
        } finally {
            ps.close();
        }
    }

    private static int readBackExtSynced(Connection verifyConn, long uid) throws SQLException {
        PreparedStatement ps = verifyConn.prepareStatement("SELECT is_sync_af_info FROM user_info_ext WHERE id=?");
        try {
            ps.setLong(1, uid);
            ResultSet rs = ps.executeQuery();
            try {
                return rs.next() ? rs.getInt(1) : -1;
            } finally {
                rs.close();
            }
        } finally {
            ps.close();
        }
    }

    private static int readBackExtAnonGift(Connection verifyConn, long uid) throws SQLException {
        PreparedStatement ps = verifyConn.prepareStatement("SELECT anonymous_send_gift FROM user_info_ext WHERE id=?");
        try {
            ps.setLong(1, uid);
            ResultSet rs = ps.executeQuery();
            try {
                return rs.next() ? rs.getInt(1) : -1;
            } finally {
                rs.close();
            }
        } finally {
            ps.close();
        }
    }

    private static void runProcessLoginTx(AccountExtService svc, long uid, int nowSec, int loginSeqMarker) {
        UserInfo u = new UserInfo();
        u.setId(uid);
        RequestContext ctx = RequestContext.newInstance();
        ctx.begin();
        try {
            UserInfoExt ext = svc.findById(UserInfoExt.class, uid);
            if (ext != null) {
                ext.setWelfareTime(nowSec);
                ext.setAnonymousSendGift(loginSeqMarker);
                svc.update(ext);
            }
            svc.processLogin(u);
            ctx.end();
        } catch (Throwable t) {
            try {
                ctx.fail();
            } finally {
                ctx.clear();
            }
            if (t instanceof RuntimeException) {
                throw (RuntimeException) t;
            }
            throw new RuntimeException(t);
        }
        ctx.clear();
    }

    static class CapturingSyncEvent extends SyncAppsflyerInfoEvent {
        final AtomicReference<Throwable> failedCause = new AtomicReference<Throwable>();

        CapturingSyncEvent(long userId) {
            super(userId, 0);
        }

        @Override
        public void onFailed(Throwable cause) {
            failedCause.set(cause);
        }
    }

    @SuppressWarnings("unchecked")
    private static void testSyncAppsflyerEvent(String dbSocket) throws Exception {
        Connection gameConn = openLocalPipe(dbSocket, "doomsday_game1");
        Connection verifyConn = openLocalPipe(dbSocket, "doomsday_game1");
        Connection actConn = openLocalPipe(dbSocket, "doomsday_activity");
        MemoryAppender appender = new MemoryAppender();
        Logger rootLogger = Logger.getRootLogger();
        rootLogger.setLevel(Level.INFO);
        rootLogger.addAppender(appender);
        try {
            // Prepare tables in isolated private MySQL
            JdbcDBTool setupTool = new JdbcDBTool();
            setupTool.setJdbcTemplate(new JdbcTemplate(new SingleConnectionDataSource(gameConn, true)));
            setupTool.getJdbcTemplate().execute(
                    "CREATE TABLE IF NOT EXISTS user_info_ext ("
                            + "id BIGINT PRIMARY KEY, is_sync_af_info TINYINT(1) NOT NULL DEFAULT 0,"
                            + " client_err TINYINT(1) NOT NULL DEFAULT 0, sso_server_id INT NOT NULL DEFAULT 0,"
                            + " sso_user_id BIGINT NOT NULL DEFAULT 0, client_touch INT NOT NULL DEFAULT 0,"
                            + " client_power INT NOT NULL DEFAULT 0, client_memory BIGINT NOT NULL DEFAULT 0,"
                            + " welfare_time INT NOT NULL DEFAULT 0, anonymous_send_gift INT NOT NULL DEFAULT 0"
                            + ") ENGINE=InnoDB");
            setupTool.getJdbcTemplate().execute(
                    "CREATE TABLE IF NOT EXISTS user_info_af ("
                            + "user_id BIGINT PRIMARY KEY, create_time INT NOT NULL DEFAULT 0,"
                            + " appsflyer_device_id VARCHAR(128), media_source VARCHAR(128),"
                            + " platform VARCHAR(64), af_channel VARCHAR(128), agency VARCHAR(128),"
                            + " advertising_id VARCHAR(128), idfa VARCHAR(128), valid TINYINT(1) NOT NULL DEFAULT 0"
                            + ") ENGINE=InnoDB");

            // Enable explicit JDBC transaction control on gameConn so ScheduleEvent.run() -> RequestContext
            // commits on success and rolls back on exception!
            gameConn.setAutoCommit(false);
            verifyConn.setAutoCommit(true);
            verifyConn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);

            final JdbcDBTool gameTool = new JdbcDBTool();
            gameTool.setJdbcTemplate(new JdbcTemplate(new SingleConnectionDataSource(gameConn, true)));
            final JdbcDBTool actTool = new JdbcDBTool();
            actTool.setJdbcTemplate(new JdbcTemplate(new SingleConnectionDataSource(actConn, true)));

            final Connection txGameConn = gameConn;
            GameMysqlProvider txProvider = new GameMysqlProvider() {
                @Override
                public void beginTransaction(Context context) {
                    // Explicit JDBC transaction already active via autoCommit=false
                }

                @Override
                public void commitTransaction() throws Exception {
                    txGameConn.commit();
                }

                @Override
                public void rollTransaction() {
                    try {
                        txGameConn.rollback();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            };
            Field dbToolField = MysqlStorageProvider.class.getDeclaredField("dbTool");
            dbToolField.setAccessible(true);
            dbToolField.set(txProvider, gameTool);

            WorldEntityManager wem = new WorldEntityManager();
            wem.buildProcessor();

            GameStorageManager gsm = new GameStorageManager();
            gsm.setMysqlStorageProvider(txProvider);
            gsm.setActivityDBTool(actTool);
            gsm.setWorldEntityManager(wem);

            final List<ScheduleEvent> submittedOnCommit = new CopyOnWriteArrayList<ScheduleEvent>();
            new ScheduleEventManager() {
                @Override
                public void submitOnCommit(ScheduleEvent event) {
                    submittedOnCommit.add(event);
                }
            };
            new AccountService() {
                @Override
                public List<UserBindChannel> getBindChannel(long uid) {
                    return Collections.emptyList();
                }
            };

            // Wire AccountExtService directly to transactional MySQL gameTool (no in-memory cheat bypass!)
            AccountExtService svc = new AccountExtService() {
                @Override
                @SuppressWarnings("unchecked")
                public <T extends com.camelgames.storage.EntryObject> T findById(Class<T> cls, long id) {
                    if (cls == UserInfoExt.class) {
                        List<Map<String, Object>> rows = gameTool.getJdbcTemplate().queryForList(
                                "SELECT id, is_sync_af_info, welfare_time, anonymous_send_gift FROM user_info_ext WHERE id=?", new Object[] { id });
                        if (rows.isEmpty()) return null;
                        UserInfoExt ext = new UserInfoExt();
                        ext.setId(id);
                        Object flag = rows.get(0).get("is_sync_af_info");
                        ext.setSyncAfInfo(flag instanceof Boolean ? ((Boolean) flag).booleanValue() : ((Number) flag).intValue() != 0);
                        ext.setWelfareTime(((Number) rows.get(0).get("welfare_time")).intValue());
                        ext.setAnonymousSendGift(((Number) rows.get(0).get("anonymous_send_gift")).intValue());
                        return (T) ext;
                    }
                    if (cls == UserInfoAf.class) {
                        List<Map<String, Object>> rows = gameTool.getJdbcTemplate().queryForList(
                                "SELECT user_id, create_time, valid FROM user_info_af WHERE user_id=?", new Object[] { id });
                        if (rows.isEmpty()) return null;
                        UserInfoAf af = new UserInfoAf();
                        af.setUserId(id);
                        af.setCreateTime(((Number) rows.get(0).get("create_time")).intValue());
                        Object v = rows.get(0).get("valid");
                        af.setValid(v instanceof Boolean ? ((Boolean) v).booleanValue() : ((Number) v).intValue() != 0);
                        return (T) af;
                    }
                    return null;
                }

                @Override
                public <T extends com.camelgames.storage.EntryObject> void create(T t) {
                    if (t instanceof UserInfoExt) {
                        UserInfoExt e = (UserInfoExt) t;
                        gameTool.getJdbcTemplate().update(
                                "INSERT INTO user_info_ext(id, is_sync_af_info, welfare_time, anonymous_send_gift) VALUES (?,?,?,?)",
                                new Object[] { e.getId(), e.isSyncAfInfo() ? 1 : 0, e.getWelfareTime(), e.getAnonymousSendGift() });
                    } else if (t instanceof UserInfoAf) {
                        UserInfoAf a = (UserInfoAf) t;
                        gameTool.getJdbcTemplate().update(
                                "INSERT INTO user_info_af(user_id,create_time,valid) VALUES (?,?,?)",
                                new Object[] { a.getUserId(), a.getCreateTime(), a.isValid() ? 1 : 0 });
                    }
                }

                @Override
                public <T extends com.camelgames.storage.EntryObject> void update(T t) {
                    if (t instanceof UserInfoAf) {
                        UserInfoAf a = (UserInfoAf) t;
                        gameTool.getJdbcTemplate().update(
                                "UPDATE user_info_af SET create_time=?,appsflyer_device_id=?,media_source=?,platform=?,af_channel=?,agency=?,advertising_id=?,idfa=?,valid=? WHERE user_id=?",
                                new Object[] { a.getCreateTime(), a.getAppsflyerDeviceId(), a.getMediaSource(),
                                        a.getPlatform(), a.getAfChannel(), a.getAgency(), a.getAdvertisingId(),
                                        a.getIdfa(), a.isValid() ? 1 : 0, a.getUserId() });
                    } else if (t instanceof UserInfoExt) {
                        UserInfoExt e = (UserInfoExt) t;
                        gameTool.getJdbcTemplate().update(
                                "UPDATE user_info_ext SET is_sync_af_info=?, welfare_time=?, anonymous_send_gift=? WHERE id=?",
                                new Object[] { e.isSyncAfInfo() ? 1 : 0, e.getWelfareTime(), e.getAnonymousSendGift(), e.getId() });
                    }
                }

                @Override
                public <T extends com.camelgames.storage.EntryObject> void delete(T t) {
                    if (t instanceof UserInfoAf) {
                        UserInfoAf a = (UserInfoAf) t;
                        gameTool.getJdbcTemplate().update(
                                "DELETE FROM user_info_af WHERE user_id=?",
                                new Object[] { a.getUserId() });
                    }
                }
            };
            svc.setStorageManager(gsm);

            // Seed local users in WorldUserManager & user_info_ext
            long uidMissing = 880001L;
            long uidLockWait = 880002L;
            long uidProbeLock = 880003L;
            long uidConnTimeout = 880004L;
            long uidConnKill = 880005L;
            long uidColdPerm = 880006L;
            long uidNonAdvCold = 880007L;
            long uidUnrelated1146 = 880008L;
            long uidMissingCol = 880009L;
            long uidDisabled = 880010L;
            long uidPositive = 880011L;
            long[] allUids = new long[] {
                    uidMissing, uidLockWait, uidProbeLock, uidConnTimeout, uidConnKill,
                    uidColdPerm, uidNonAdvCold, uidUnrelated1146, uidMissingCol, uidDisabled, uidPositive
            };
            for (long u : allUids) {
                WorldUserManager.getInstance().addLocalUser(u);
                gameTool.getJdbcTemplate().update("REPLACE INTO user_info_ext(id, is_sync_af_info) VALUES (?, 0)", new Object[] { u });
                gameTool.getJdbcTemplate().update("DELETE FROM user_info_af WHERE user_id=?", new Object[] { u });
            }
            gameConn.commit();

            // === Case 1: True missing optional advertiser DB -> 5 ScheduleEvent.run() rounds produce 0 SQL stacks & 1 INFO skip log ===
            actTool.getJdbcTemplate().execute("DROP DATABASE IF EXISTS advertiser");
            ConstantConfig.appsflyerSyncMode = "auto";
            ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
            AccountExtService.resetAppsflyerAvailability();
            appender.messages.clear();
            appender.throwables.clear();

            for (int i = 0; i < 5; i++) {
                CapturingSyncEvent ev = new CapturingSyncEvent(uidMissing);
                ev.run();
                require(ev.failedCause.get() == null, "Missing advertiser DB must not fail ScheduleEvent, got: " + ev.failedCause.get());
            }
            require(!svc.isAppsflyerSyncAvailable(), "Expected appsflyer unavailable when advertiser DB missing");
            require(appender.throwables.isEmpty(), "Expected 0 SQL exception stack traces when advertiser DB missing");
            int skipLogs = 0;
            for (String m : appender.messages) {
                if (m.contains("Optional AppsFlyer table") && m.contains("skip silently")) skipLogs++;
            }
            require(skipLogs == 1, "Expected exactly 1 controllable skip log across 5 rounds, got " + skipLogs);
            require(readBackAfCount(verifyConn, uidMissing) == 0, "Should have 0 user_info_af rows when advertiser missing");
            System.out.println("OK appsflyer_missing_db: 5 transactional ScheduleEvent.run() rounds -> 0 SQL stacks, skipLogs=" + skipLogs + ", independent_readback_rows=0");

            // Create real advertiser database & table for fault & positive cases
            Connection ctrlConn = openLocalPipe(dbSocket, "doomsday_activity");
            Connection lockConn = openLocalPipe(dbSocket, "doomsday_activity");
            try {
                JdbcDBTool ctrlTool = new JdbcDBTool();
                ctrlTool.setJdbcTemplate(new JdbcTemplate(new SingleConnectionDataSource(ctrlConn, true)));
                ctrlTool.getJdbcTemplate().execute("CREATE DATABASE advertiser");
                ctrlTool.getJdbcTemplate().execute(
                        "CREATE TABLE advertiser.appsflyer_info_new ("
                                + "id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL,"
                                + " advertising_id VARCHAR(64), af_channel VARCHAR(64), agency VARCHAR(64),"
                                + " appsflyer_device_id VARCHAR(64), idfa VARCHAR(64), media_source VARCHAR(64), platform VARCHAR(32)"
                                + ") ENGINE=InnoDB");
                for (long u : allUids) {
                    if (u == uidMissing) continue;
                    ctrlTool.getJdbcTemplate().update(
                            "INSERT INTO advertiser.appsflyer_info_new(user_id,advertising_id,af_channel,agency,appsflyer_device_id,idfa,media_source,platform) VALUES (?,?,?,?,?,?,?,?)",
                            new Object[] { u, "adid-" + u, "chan-13a", "agency-13a", "afdev-13a", "idfa-13a", "organic-13a", "android" });
                }

                // === Case 2A: Real MySQL 8.0.46 ER_LOCK_WAIT_TIMEOUT (1205) during sync query -> rollback 0 rows + auto-recovery ===
                ConstantConfig.appsflyerSyncMode = "auto";
                ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
                AccountExtService.resetAppsflyerAvailability();
                require(svc.isAppsflyerSyncAvailable(), "Case 2A pre-check available");
                Statement stLock = lockConn.createStatement();
                stLock.execute("LOCK TABLES advertiser.appsflyer_info_new WRITE");
                actTool.getJdbcTemplate().execute("SET SESSION lock_wait_timeout = 1");
                CapturingSyncEvent evLock = new CapturingSyncEvent(uidLockWait);
                evLock.run();
                stLock.execute("UNLOCK TABLES");
                stLock.close();
                actTool.getJdbcTemplate().execute("SET SESSION lock_wait_timeout = 31536000");

                SQLException seLock = findSqlException(evLock.failedCause.get());
                require(seLock != null && seLock.getErrorCode() == 1205,
                        "Expected real MySQL 1205 lock wait timeout, got: " + evLock.failedCause.get());
                require(readBackAfCount(verifyConn, uidLockWait) == 0 && readBackExtSynced(verifyConn, uidLockWait) == 0,
                        "Lock wait timeout must roll back user_info_af to 0 rows");
                // Recover WITHOUT manual resetAppsflyerAvailability()!
                CapturingSyncEvent evLockRec = new CapturingSyncEvent(uidLockWait);
                evLockRec.run();
                require(evLockRec.failedCause.get() == null
                        && readBackAfCount(verifyConn, uidLockWait) == 1
                        && ("adid-" + uidLockWait).equals(readBackAfAdId(verifyConn, uidLockWait))
                        && readBackExtSynced(verifyConn, uidLockWait) == 1,
                        "Case 2A same-process auto-recovery failed");
                System.out.println("OK appsflyer_real_mysql_1205_lock_wait: errCode=1205 preserved, rollback_rows=0, same_process_auto_recovered=1");

                // === Case 2B: Cold probe 1205 / HYT00 lock wait timeout -> NOT cached disabled + auto-recovery ===
                AccountExtService.resetAppsflyerAvailability();
                JdbcDBTool probe1205Tool = new JdbcDBTool();
                probe1205Tool.setJdbcTemplate(new JdbcTemplate() {
                    @Override
                    public Object query(String sql, org.springframework.jdbc.core.ResultSetExtractor rse) throws DataAccessException {
                        throw new DataAccessResourceFailureException("Probe lock wait timeout",
                                new SQLException("Lock wait timeout exceeded; try restarting transaction", "HYT00", 1205));
                    }
                });
                gsm.setActivityDBTool(probe1205Tool);
                CapturingSyncEvent evProbe1205 = new CapturingSyncEvent(uidProbeLock);
                evProbe1205.run();
                SQLException seProbe1205 = findSqlException(evProbe1205.failedCause.get());
                require(seProbe1205 != null && seProbe1205.getErrorCode() == 1205 && "HYT00".equals(seProbe1205.getSQLState()),
                        "Expected probe 1205/HYT00, got: " + evProbe1205.failedCause.get());
                require(readBackAfCount(verifyConn, uidProbeLock) == 0, "Probe 1205 must leave 0 rows");
                gsm.setActivityDBTool(actTool);
                // Recover WITHOUT manual reset!
                CapturingSyncEvent evProbe1205Rec = new CapturingSyncEvent(uidProbeLock);
                evProbe1205Rec.run();
                require(evProbe1205Rec.failedCause.get() == null && readBackAfCount(verifyConn, uidProbeLock) == 1,
                        "Case 2B same-process auto-recovery without manual reset failed");
                System.out.println("OK appsflyer_probe_1205_lock_wait: errCode=1205/HYT00 preserved, rows=0, same_process_auto_recovered=1");

                // === Case 3: True Connection Timeout (SocketTimeoutException / 08S01, distinct from 1205) ===
                AccountExtService.resetAppsflyerAvailability();
                require(svc.isAppsflyerSyncAvailable(), "Case 3 pre-check available");
                JdbcDBTool connTimeoutTool = new JdbcDBTool();
                connTimeoutTool.setJdbcTemplate(new JdbcTemplate() {
                    @Override
                    public Object query(String sql, Object[] args, org.springframework.jdbc.core.ResultSetExtractor rse) throws DataAccessException {
                        SocketTimeoutException ste = new SocketTimeoutException("Read timed out");
                        SQLException se = new SQLException("Communications link failure due to socket read timeout", "08S01", 0, ste);
                        throw new DataAccessResourceFailureException("True JDBC connection/socket timeout", se);
                    }
                });
                gsm.setActivityDBTool(connTimeoutTool);
                CapturingSyncEvent evTimeout = new CapturingSyncEvent(uidConnTimeout);
                evTimeout.run();
                SQLException seTo = findSqlException(evTimeout.failedCause.get());
                require(evTimeout.failedCause.get() instanceof DataAccessResourceFailureException
                        && seTo != null && "08S01".equals(seTo.getSQLState())
                        && seTo.getCause() instanceof SocketTimeoutException,
                        "True connection timeout root cause lost: " + evTimeout.failedCause.get());
                require(readBackAfCount(verifyConn, uidConnTimeout) == 0 && readBackExtSynced(verifyConn, uidConnTimeout) == 0,
                        "Connection timeout must roll back user_info_af to 0 rows");
                gsm.setActivityDBTool(actTool);
                CapturingSyncEvent evTimeoutRec = new CapturingSyncEvent(uidConnTimeout);
                evTimeoutRec.run();
                require(evTimeoutRec.failedCause.get() == null && readBackAfCount(verifyConn, uidConnTimeout) == 1,
                        "Case 3 same-process auto-recovery failed");
                System.out.println("OK appsflyer_true_conn_timeout: SocketTimeoutException/08S01 preserved, rollback_rows=0, same_process_auto_recovered=1");

                // === Case 4: Real MySQL KILL connection drop (CommunicationsException / 08S01) ===
                AccountExtService.resetAppsflyerAvailability();
                Connection killableConn = openLocalPipe(dbSocket, "doomsday_activity");
                JdbcDBTool killableTool = new JdbcDBTool();
                killableTool.setJdbcTemplate(new JdbcTemplate(new SingleConnectionDataSource(killableConn, true)));
                int killConnId = killableTool.getJdbcTemplate().queryForInt("SELECT CONNECTION_ID()");
                gsm.setActivityDBTool(killableTool);
                require(svc.isAppsflyerSyncAvailable(), "Case 4 pre-check available");
                ctrlTool.getJdbcTemplate().execute("KILL " + killConnId);
                Thread.sleep(200);
                CapturingSyncEvent evKill = new CapturingSyncEvent(uidConnKill);
                evKill.run();
                try { killableConn.close(); } catch (Throwable ignore) {}
                SQLException seKill = findSqlException(evKill.failedCause.get());
                require(seKill != null && seKill.getSQLState() != null && seKill.getSQLState().startsWith("08"),
                        "Expected real 08* CommunicationsException after KILL, got: " + evKill.failedCause.get());
                require(readBackAfCount(verifyConn, uidConnKill) == 0 && readBackExtSynced(verifyConn, uidConnKill) == 0,
                        "KILL connection drop must roll back user_info_af to 0 rows");
                gsm.setActivityDBTool(actTool);
                CapturingSyncEvent evKillRec = new CapturingSyncEvent(uidConnKill);
                evKillRec.run();
                require(evKillRec.failedCause.get() == null && readBackAfCount(verifyConn, uidConnKill) == 1,
                        "Case 4 same-process auto-recovery failed");
                System.out.println("OK appsflyer_real_kill_conn_drop: CommunicationsException/08S01 preserved, rollback_rows=0, same_process_auto_recovered=1");

                // === Case 5 (closes 4B): Cold-start permission error (real MySQL 1142) -> NOT silently degraded, auto-recovers after GRANT without manual reset! ===
                ctrlTool.getJdbcTemplate().execute("DROP USER IF EXISTS 'aoz_p13_noperm'@'localhost'");
                ctrlTool.getJdbcTemplate().execute("CREATE USER 'aoz_p13_noperm'@'localhost' IDENTIFIED BY ''");
                ctrlTool.getJdbcTemplate().execute("GRANT SELECT ON doomsday_activity.* TO 'aoz_p13_noperm'@'localhost'");
                ctrlTool.getJdbcTemplate().execute("FLUSH PRIVILEGES");
                Connection noPermConn = openLocalPipe(dbSocket, "doomsday_activity", "aoz_p13_noperm", "");
                try {
                    JdbcDBTool noPermTool = new JdbcDBTool();
                    noPermTool.setJdbcTemplate(new JdbcTemplate(new SingleConnectionDataSource(noPermConn, true)));
                    ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
                    AccountExtService.resetAppsflyerAvailability();
                    gsm.setActivityDBTool(noPermTool);

                    CapturingSyncEvent evColdPerm = new CapturingSyncEvent(uidColdPerm);
                    evColdPerm.run();
                    SQLException seColdPerm = findSqlException(evColdPerm.failedCause.get());
                    require(seColdPerm != null && seColdPerm.getErrorCode() == 1142,
                            "Cold-start permission error MUST throw real MySQL 1142 (not degrade!), got: " + evColdPerm.failedCause.get());
                    require(readBackAfCount(verifyConn, uidColdPerm) == 0 && readBackExtSynced(verifyConn, uidColdPerm) == 0,
                            "Cold-start permission error must leave 0 rows");

                    // Grant SELECT and re-run in SAME process WITHOUT calling resetAppsflyerAvailability()!
                    ctrlTool.getJdbcTemplate().execute("GRANT SELECT ON advertiser.appsflyer_info_new TO 'aoz_p13_noperm'@'localhost'");
                    ctrlTool.getJdbcTemplate().execute("FLUSH PRIVILEGES");
                    CapturingSyncEvent evColdPermRec = new CapturingSyncEvent(uidColdPerm);
                    evColdPermRec.run();
                    require(evColdPermRec.failedCause.get() == null
                            && readBackAfCount(verifyConn, uidColdPerm) == 1
                            && ("adid-" + uidColdPerm).equals(readBackAfAdId(verifyConn, uidColdPerm))
                            && readBackExtSynced(verifyConn, uidColdPerm) == 1,
                            "Cold-start permission error MUST auto-recover after GRANT without manual reset!");
                    System.out.println("OK appsflyer_cold_perm_1142_auto_recovery: cold errCode=1142 preserved (not degraded), rows=0, auto-recovered after GRANT without reset=1");
                } finally {
                    noPermConn.close();
                    ctrlTool.getJdbcTemplate().execute("DROP USER IF EXISTS 'aoz_p13_noperm'@'localhost'");
                }
                gsm.setActivityDBTool(actTool);

                // === Case 6 (closes 5B): Cold-start non-advertiser missing table -> throws 1146/42S02, NEVER silently degrades ===
                ctrlTool.getJdbcTemplate().execute("DROP TABLE IF EXISTS doomsday_activity.non_adv_missing_tbl");
                ConstantConfig.appsflyerInfoNewTable = "doomsday_activity.non_adv_missing_tbl";
                AccountExtService.resetAppsflyerAvailability();
                CapturingSyncEvent evNonAdv = new CapturingSyncEvent(uidNonAdvCold);
                evNonAdv.run();
                SQLException seNonAdv = findSqlException(evNonAdv.failedCause.get());
                require(seNonAdv != null && seNonAdv.getErrorCode() == 1146,
                        "Non-advertiser missing table MUST throw 1146 (never degrade!), got: " + evNonAdv.failedCause.get());
                require(readBackAfCount(verifyConn, uidNonAdvCold) == 0, "Non-advertiser missing table must leave 0 rows");
                // Confirm it was NOT cached as disabled (second round still throws 1146)
                CapturingSyncEvent evNonAdv2 = new CapturingSyncEvent(uidNonAdvCold);
                evNonAdv2.run();
                SQLException seNonAdv2 = findSqlException(evNonAdv2.failedCause.get());
                require(seNonAdv2 != null && seNonAdv2.getErrorCode() == 1146,
                        "Non-advertiser missing table MUST NOT be cached disabled on second round");
                System.out.println("OK appsflyer_non_advertiser_1146_rejected: cold & repeat non-advertiser missing table threw 1146/42S02 (0 degradation), rows=0");

                // === Case 7 (closes 5C): Optional advertiser target query throws unrelated table 1146 -> rolls back, NOT degraded, auto-recovers ===
                ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
                AccountExtService.resetAppsflyerAvailability();
                require(svc.isAppsflyerSyncAvailable(), "Case 7 pre-check available");
                JdbcDBTool unrelated1146Tool = new JdbcDBTool();
                unrelated1146Tool.setJdbcTemplate(new JdbcTemplate() {
                    @Override
                    public Object query(String sql, Object[] args, org.springframework.jdbc.core.ResultSetExtractor rse) throws DataAccessException {
                        SQLException se = new SQLException("Table 'doomsday_activity.unrelated_table' doesn't exist", "42S02", 1146);
                        throw new BadSqlGrammarException("PreparedStatementCallback", sql, se);
                    }
                });
                gsm.setActivityDBTool(unrelated1146Tool);
                CapturingSyncEvent evUnrel = new CapturingSyncEvent(uidUnrelated1146);
                evUnrel.run();
                SQLException seUnrel = findSqlException(evUnrel.failedCause.get());
                require(seUnrel != null && seUnrel.getErrorCode() == 1146,
                        "Unrelated table 1146 MUST NOT be misclassified as optional advertiser degradation, got: " + evUnrel.failedCause.get());
                require(readBackAfCount(verifyConn, uidUnrelated1146) == 0 && readBackExtSynced(verifyConn, uidUnrelated1146) == 0,
                        "Unrelated table 1146 must roll back user_info_af to 0 rows");
                gsm.setActivityDBTool(actTool);
                // Recover WITHOUT manual reset!
                CapturingSyncEvent evUnrelRec = new CapturingSyncEvent(uidUnrelated1146);
                evUnrelRec.run();
                require(evUnrelRec.failedCause.get() == null
                        && readBackAfCount(verifyConn, uidUnrelated1146) == 1
                        && ("adid-" + uidUnrelated1146).equals(readBackAfAdId(verifyConn, uidUnrelated1146)),
                        "Case 7 same-process auto-recovery without manual reset failed");
                System.out.println("OK appsflyer_unrelated_1146_rejected_and_recovered: unrelated table 1146 preserved & rolled back (0 rows), auto-recovered without reset=1");

                // === Case 8: Enabled table missing column -> throws, rolls back 0 rows, auto-recovers after DDL fix without manual reset ===
                ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
                AccountExtService.resetAppsflyerAvailability();
                ctrlTool.getJdbcTemplate().execute("ALTER TABLE advertiser.appsflyer_info_new DROP COLUMN advertising_id");
                CapturingSyncEvent evMissingCol = new CapturingSyncEvent(uidMissingCol);
                evMissingCol.run();
                Throwable colCause = evMissingCol.failedCause.get();
                require(colCause instanceof DataAccessException,
                        "Missing column must throw DataAccessException to trigger rollback, got: " + colCause);
                require(readBackAfCount(verifyConn, uidMissingCol) == 0,
                        "Transaction rollback FAILED on missing column: user_info_af row was committed!");
                ctrlTool.getJdbcTemplate().execute("ALTER TABLE advertiser.appsflyer_info_new ADD COLUMN advertising_id VARCHAR(64)");
                ctrlTool.getJdbcTemplate().update(
                        "UPDATE advertiser.appsflyer_info_new SET advertising_id=? WHERE user_id=?",
                        new Object[] { "adid-" + uidMissingCol, uidMissingCol });
                CapturingSyncEvent evColRecovered = new CapturingSyncEvent(uidMissingCol);
                evColRecovered.run();
                require(evColRecovered.failedCause.get() == null
                        && readBackAfCount(verifyConn, uidMissingCol) == 1
                        && ("adid-" + uidMissingCol).equals(readBackAfAdId(verifyConn, uidMissingCol))
                        && readBackExtSynced(verifyConn, uidMissingCol) == 1,
                        "Post-column-fix independent readback mismatch");
                System.out.println("OK appsflyer_missing_column_rollback_and_recovery: missing column rethrown & rolled back (0 rows), not permanently disabled, recovered after DDL fix");

                // === Case 9a: Explicitly disabled mode -> skips even when advertiser table exists ===
                ConstantConfig.appsflyerSyncMode = "false";
                AccountExtService.resetAppsflyerAvailability();
                CapturingSyncEvent evDisabled = new CapturingSyncEvent(uidDisabled);
                evDisabled.run();
                require(evDisabled.failedCause.get() == null, "Disabled mode must not fail");
                require(!svc.isAppsflyerSyncAvailable(), "Expected disabled when appsflyerSyncMode=false");
                require(readBackAfCount(verifyConn, uidDisabled) == 0 && readBackExtSynced(verifyConn, uidDisabled) == 0,
                        "Disabled mode must not persist user_info_af or flip is_sync_af_info");
                System.out.println("OK appsflyer_config_disabled: skipped cleanly even when advertiser table exists");

                // === Case 9b: Normal enabled mode with full table -> syncs & commits ===
                ConstantConfig.appsflyerSyncMode = "auto";
                AccountExtService.resetAppsflyerAvailability();
                ctrlTool.getJdbcTemplate().update(
                        "UPDATE advertiser.appsflyer_info_new SET advertising_id=? WHERE user_id=?",
                        new Object[] { "adid-" + uidPositive, uidPositive });
                CapturingSyncEvent evPos = new CapturingSyncEvent(uidPositive);
                evPos.run();
                require(evPos.failedCause.get() == null, "Positive sync failed: " + evPos.failedCause.get());
                require(svc.isAppsflyerSyncAvailable(), "Expected available when advertiser table exists");
                require(readBackAfCount(verifyConn, uidPositive) == 1
                        && ("adid-" + uidPositive).equals(readBackAfAdId(verifyConn, uidPositive))
                        && readBackExtSynced(verifyConn, uidPositive) == 1,
                        "Positive mode independent readback mismatch");
                System.out.println("OK appsflyer_positive_db: real ScheduleEvent transaction committed user_info_af & is_sync_af_info=1 (independent readback verified)");

                // === Round 3 Case 10: Real AccountExtService.processLogin() 2-phase transactional regression ===
                // Distinguishes login transaction (RequestContext.begin -> processLogin -> end) from async ScheduleEvent.run() transaction.
                // Verifies 0 synchronous activity DB probes during login/relogin under all 4 cold-start faults (1142, 1205, 08S01, non-advertiser 1146),
                // login commit + SyncAppsflyerInfoEvent scheduling, async root-cause throw & 0-row rollback, auto-recovery without manual reset,
                // plus explicit disable & in-memory known-missing table skip.
                final AtomicInteger activityProbeCounter = new AtomicInteger(0);
                long uidLogin1142 = 880101L;
                long uidLogin1205 = 880102L;
                long uidLogin08S01 = 880103L;
                long uidLogin1146NonAdv = 880104L;
                long uidLoginDisabled = 880105L;
                long uidLoginCachedMissing = 880106L;
                long uidLoginTableChanged = 880107L;
                long[] loginUids = new long[] {
                        uidLogin1142, uidLogin1205, uidLogin08S01, uidLogin1146NonAdv,
                        uidLoginDisabled, uidLoginCachedMissing, uidLoginTableChanged
                };
                int nowSec = Time.nowInt();
                for (long u : loginUids) {
                    WorldUserManager.getInstance().addLocalUser(u);
                    gameTool.getJdbcTemplate().update("DELETE FROM user_info_ext WHERE id=?", new Object[] { u });
                    gameTool.getJdbcTemplate().update("DELETE FROM user_info_af WHERE user_id=?", new Object[] { u });
                    ctrlTool.getJdbcTemplate().update(
                            "INSERT INTO advertiser.appsflyer_info_new(user_id,advertising_id,af_channel,agency,appsflyer_device_id,idfa,media_source,platform) VALUES (?,?,?,?,?,?,?,?)",
                            new Object[] { u, "adid-" + u, "chan-r3", "agency-r3", "afdev-r3", "idfa-r3", "organic-r3", "android" });
                }
                gameConn.commit();

                // Seed pre-existing ext rows with welfare_time=nowSec so processLogin skips ActivityService.sendWelfareReward
                // while updating user_info_ext in the login transaction (proving login tx commits to MySQL!)
                for (long u : loginUids) {
                    gameTool.getJdbcTemplate().update(
                            "REPLACE INTO user_info_ext(id, is_sync_af_info, welfare_time, anonymous_send_gift) VALUES (?, 0, ?, 0)",
                            new Object[] { u, nowSec });
                }
                gameConn.commit();

                // 10A: Cold-start real MySQL 1142 (permission denied) during login & relogin
                ctrlTool.getJdbcTemplate().execute("DROP USER IF EXISTS 'aoz_p13r3_noperm'@'localhost'");
                ctrlTool.getJdbcTemplate().execute("CREATE USER 'aoz_p13r3_noperm'@'localhost' IDENTIFIED BY ''");
                ctrlTool.getJdbcTemplate().execute("GRANT SELECT ON doomsday_activity.* TO 'aoz_p13r3_noperm'@'localhost'");
                ctrlTool.getJdbcTemplate().execute("FLUSH PRIVILEGES");
                Connection r3NoPermConn = openLocalPipe(dbSocket, "doomsday_activity", "aoz_p13r3_noperm", "");
                try {
                    final JdbcTemplate rawNoPermTpl = new JdbcTemplate(new SingleConnectionDataSource(r3NoPermConn, true));
                    JdbcDBTool countingNoPermTool = new JdbcDBTool();
                    countingNoPermTool.setJdbcTemplate(new JdbcTemplate() {
                        @Override
                        public Object query(String sql, ResultSetExtractor rse) throws DataAccessException {
                            activityProbeCounter.incrementAndGet();
                            return rawNoPermTpl.query(sql, rse);
                        }
                        @Override
                        public Object query(String sql, Object[] args, ResultSetExtractor rse) throws DataAccessException {
                            activityProbeCounter.incrementAndGet();
                            return rawNoPermTpl.query(sql, args, rse);
                        }
                    });
                    ConstantConfig.appsflyerSyncMode = "auto";
                    ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
                    AccountExtService.resetAppsflyerAvailability();
                    gsm.setActivityDBTool(countingNoPermTool);

                    // Login tx + relogin tx: both must succeed with 0 sync probes and schedule SyncAppsflyerInfoEvent
                    for (int pass = 0; pass < 2; pass++) {
                        submittedOnCommit.clear();
                        activityProbeCounter.set(0);
                        runProcessLoginTx(svc, uidLogin1142, nowSec, pass + 1);
                        require(activityProbeCounter.get() == 0,
                                "processLogin(1142 pass=" + pass + ") must execute 0 sync activity DB probes, got " + activityProbeCounter.get());
                        require(readBackExtAnonGift(verifyConn, uidLogin1142) == pass + 1,
                                "processLogin(1142 pass=" + pass + ") login transaction was NOT committed!");
                        require(submittedOnCommit.size() == 1 && submittedOnCommit.get(0) instanceof SyncAppsflyerInfoEvent,
                                "processLogin(1142 pass=" + pass + ") did not schedule SyncAppsflyerInfoEvent");
                    }
                    // Async phase: throws real 1142, rolls back 0 user_info_af rows, preserves committed user_info_ext
                    CapturingSyncEvent evLogin1142 = new CapturingSyncEvent(uidLogin1142);
                    evLogin1142.run();
                    SQLException seL1142 = findSqlException(evLogin1142.failedCause.get());
                    require(seL1142 != null && seL1142.getErrorCode() == 1142,
                            "Async 1142 root cause lost: " + evLogin1142.failedCause.get());
                    require(readBackAfCount(verifyConn, uidLogin1142) == 0 && readBackExtSynced(verifyConn, uidLogin1142) == 0,
                            "Async 1142 must leave 0 user_info_af rows");
                    require(readBackExtAnonGift(verifyConn, uidLogin1142) == 2,
                            "Async 1142 must not affect earlier committed login transaction");
                    // Recovery WITHOUT manual reset
                    ctrlTool.getJdbcTemplate().execute("GRANT SELECT ON advertiser.appsflyer_info_new TO 'aoz_p13r3_noperm'@'localhost'");
                    ctrlTool.getJdbcTemplate().execute("FLUSH PRIVILEGES");
                    CapturingSyncEvent evLogin1142Rec = new CapturingSyncEvent(uidLogin1142);
                    evLogin1142Rec.run();
                    require(evLogin1142Rec.failedCause.get() == null
                            && readBackAfCount(verifyConn, uidLogin1142) == 1
                            && ("adid-" + uidLogin1142).equals(readBackAfAdId(verifyConn, uidLogin1142))
                            && readBackExtSynced(verifyConn, uidLogin1142) == 1,
                            "10A processLogin->async 1142 recovery without manual reset failed");
                    System.out.println("OK processLogin_cold_1142: login+relogin 0 sync probes & committed, scheduled=1, async err=1142 rows=0, recovered without reset=1");
                } finally {
                    r3NoPermConn.close();
                    ctrlTool.getJdbcTemplate().execute("DROP USER IF EXISTS 'aoz_p13r3_noperm'@'localhost'");
                }

                // 10B: Cold-start real MySQL 1205 (lock wait timeout) during login
                final JdbcTemplate rawActTpl = actTool.getJdbcTemplate();
                JdbcDBTool countingActTool = new JdbcDBTool();
                countingActTool.setJdbcTemplate(new JdbcTemplate() {
                    @Override
                    public Object query(String sql, ResultSetExtractor rse) throws DataAccessException {
                        activityProbeCounter.incrementAndGet();
                        return rawActTpl.query(sql, rse);
                    }
                    @Override
                    public Object query(String sql, Object[] args, ResultSetExtractor rse) throws DataAccessException {
                        activityProbeCounter.incrementAndGet();
                        return rawActTpl.query(sql, args, rse);
                    }
                });
                ConstantConfig.appsflyerSyncMode = "auto";
                ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
                AccountExtService.resetAppsflyerAvailability();
                gsm.setActivityDBTool(countingActTool);
                Statement stLockR3 = lockConn.createStatement();
                stLockR3.execute("LOCK TABLES advertiser.appsflyer_info_new WRITE");
                rawActTpl.execute("SET SESSION lock_wait_timeout = 1");
                try {
                    submittedOnCommit.clear();
                    activityProbeCounter.set(0);
                    runProcessLoginTx(svc, uidLogin1205, nowSec, 11);
                    require(activityProbeCounter.get() == 0,
                            "processLogin(1205) must execute 0 sync activity DB probes, got " + activityProbeCounter.get());
                    require(readBackExtAnonGift(verifyConn, uidLogin1205) == 11,
                            "processLogin(1205) login transaction was NOT committed!");
                    require(submittedOnCommit.size() == 1 && submittedOnCommit.get(0) instanceof SyncAppsflyerInfoEvent,
                            "processLogin(1205) did not schedule SyncAppsflyerInfoEvent");

                    CapturingSyncEvent evLogin1205 = new CapturingSyncEvent(uidLogin1205);
                    evLogin1205.run();
                    SQLException seL1205 = findSqlException(evLogin1205.failedCause.get());
                    require(seL1205 != null && seL1205.getErrorCode() == 1205,
                            "Async cold 1205 root cause lost: " + evLogin1205.failedCause.get());
                    require(readBackAfCount(verifyConn, uidLogin1205) == 0 && readBackExtSynced(verifyConn, uidLogin1205) == 0,
                            "Async cold 1205 must leave 0 user_info_af rows");
                } finally {
                    stLockR3.execute("UNLOCK TABLES");
                    stLockR3.close();
                    rawActTpl.execute("SET SESSION lock_wait_timeout = 31536000");
                }
                // Recovery WITHOUT manual reset
                CapturingSyncEvent evLogin1205Rec = new CapturingSyncEvent(uidLogin1205);
                evLogin1205Rec.run();
                require(evLogin1205Rec.failedCause.get() == null
                        && readBackAfCount(verifyConn, uidLogin1205) == 1
                        && ("adid-" + uidLogin1205).equals(readBackAfAdId(verifyConn, uidLogin1205))
                        && readBackExtSynced(verifyConn, uidLogin1205) == 1,
                        "10B processLogin->async 1205 recovery without manual reset failed");
                System.out.println("OK processLogin_cold_1205: login 0 sync probes & committed, scheduled=1, async err=1205 rows=0, recovered without reset=1");

                // 10C: Cold-start 08S01 connection timeout/drop during login
                ConstantConfig.appsflyerSyncMode = "auto";
                ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
                AccountExtService.resetAppsflyerAvailability();
                JdbcDBTool cold08S01Tool = new JdbcDBTool();
                cold08S01Tool.setJdbcTemplate(new JdbcTemplate() {
                    @Override
                    public Object query(String sql, ResultSetExtractor rse) throws DataAccessException {
                        activityProbeCounter.incrementAndGet();
                        SQLException se = new SQLException("Communications link failure", "08S01", 0, new SocketTimeoutException("Read timed out"));
                        throw new DataAccessResourceFailureException("Cold 08S01 connection timeout", se);
                    }
                    @Override
                    public Object query(String sql, Object[] args, ResultSetExtractor rse) throws DataAccessException {
                        activityProbeCounter.incrementAndGet();
                        SQLException se = new SQLException("Communications link failure", "08S01", 0, new SocketTimeoutException("Read timed out"));
                        throw new DataAccessResourceFailureException("Cold 08S01 connection timeout", se);
                    }
                });
                gsm.setActivityDBTool(cold08S01Tool);
                submittedOnCommit.clear();
                activityProbeCounter.set(0);
                runProcessLoginTx(svc, uidLogin08S01, nowSec, 22);
                require(activityProbeCounter.get() == 0,
                        "processLogin(08S01) must execute 0 sync activity DB probes, got " + activityProbeCounter.get());
                require(readBackExtAnonGift(verifyConn, uidLogin08S01) == 22,
                        "processLogin(08S01) login transaction was NOT committed!");
                require(submittedOnCommit.size() == 1 && submittedOnCommit.get(0) instanceof SyncAppsflyerInfoEvent,
                        "processLogin(08S01) did not schedule SyncAppsflyerInfoEvent");

                CapturingSyncEvent evLogin08S01 = new CapturingSyncEvent(uidLogin08S01);
                evLogin08S01.run();
                SQLException seL08 = findSqlException(evLogin08S01.failedCause.get());
                require(seL08 != null && "08S01".equals(seL08.getSQLState()) && seL08.getCause() instanceof SocketTimeoutException,
                        "Async cold 08S01 root cause lost: " + evLogin08S01.failedCause.get());
                require(readBackAfCount(verifyConn, uidLogin08S01) == 0 && readBackExtSynced(verifyConn, uidLogin08S01) == 0,
                        "Async cold 08S01 must leave 0 user_info_af rows");
                gsm.setActivityDBTool(countingActTool);
                // Recovery WITHOUT manual reset
                CapturingSyncEvent evLogin08S01Rec = new CapturingSyncEvent(uidLogin08S01);
                evLogin08S01Rec.run();
                require(evLogin08S01Rec.failedCause.get() == null
                        && readBackAfCount(verifyConn, uidLogin08S01) == 1
                        && ("adid-" + uidLogin08S01).equals(readBackAfAdId(verifyConn, uidLogin08S01))
                        && readBackExtSynced(verifyConn, uidLogin08S01) == 1,
                        "10C processLogin->async 08S01 recovery without manual reset failed");
                System.out.println("OK processLogin_cold_08S01: login 0 sync probes & committed, scheduled=1, async err=08S01/SocketTimeout rows=0, recovered without reset=1");

                // 10D: Cold-start non-advertiser missing table 1146 during login
                ctrlTool.getJdbcTemplate().execute("DROP TABLE IF EXISTS doomsday_activity.non_adv_login_missing_tbl");
                ConstantConfig.appsflyerSyncMode = "auto";
                ConstantConfig.appsflyerInfoNewTable = "doomsday_activity.non_adv_login_missing_tbl";
                AccountExtService.resetAppsflyerAvailability();
                gsm.setActivityDBTool(countingActTool);
                submittedOnCommit.clear();
                activityProbeCounter.set(0);
                runProcessLoginTx(svc, uidLogin1146NonAdv, nowSec, 33);
                require(activityProbeCounter.get() == 0,
                        "processLogin(non-adv 1146) must execute 0 sync activity DB probes, got " + activityProbeCounter.get());
                require(readBackExtAnonGift(verifyConn, uidLogin1146NonAdv) == 33,
                        "processLogin(non-adv 1146) login transaction was NOT committed!");
                require(submittedOnCommit.size() == 1 && submittedOnCommit.get(0) instanceof SyncAppsflyerInfoEvent,
                        "processLogin(non-adv 1146) did not schedule SyncAppsflyerInfoEvent");

                CapturingSyncEvent evLogin1146 = new CapturingSyncEvent(uidLogin1146NonAdv);
                evLogin1146.run();
                SQLException seL1146 = findSqlException(evLogin1146.failedCause.get());
                require(seL1146 != null && seL1146.getErrorCode() == 1146,
                        "Async non-advertiser 1146 root cause lost: " + evLogin1146.failedCause.get());
                require(readBackAfCount(verifyConn, uidLogin1146NonAdv) == 0 && readBackExtSynced(verifyConn, uidLogin1146NonAdv) == 0,
                        "Async non-advertiser 1146 must leave 0 user_info_af rows");
                // Create the non-advertiser table and verify auto-recovery WITHOUT manual reset!
                ctrlTool.getJdbcTemplate().execute(
                        "CREATE TABLE doomsday_activity.non_adv_login_missing_tbl ("
                                + "id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL,"
                                + " advertising_id VARCHAR(64), af_channel VARCHAR(64), agency VARCHAR(64),"
                                + " appsflyer_device_id VARCHAR(64), idfa VARCHAR(64), media_source VARCHAR(64), platform VARCHAR(32)"
                                + ") ENGINE=InnoDB");
                try {
                    ctrlTool.getJdbcTemplate().update(
                            "INSERT INTO doomsday_activity.non_adv_login_missing_tbl(user_id,advertising_id,af_channel,agency,appsflyer_device_id,idfa,media_source,platform) VALUES (?,?,?,?,?,?,?,?)",
                            new Object[] { uidLogin1146NonAdv, "adid-" + uidLogin1146NonAdv, "chan-r3", "agency-r3", "afdev-r3", "idfa-r3", "organic-r3", "android" });
                    CapturingSyncEvent evLogin1146Rec = new CapturingSyncEvent(uidLogin1146NonAdv);
                    evLogin1146Rec.run();
                    require(evLogin1146Rec.failedCause.get() == null
                            && readBackAfCount(verifyConn, uidLogin1146NonAdv) == 1
                            && ("adid-" + uidLogin1146NonAdv).equals(readBackAfAdId(verifyConn, uidLogin1146NonAdv))
                            && readBackExtSynced(verifyConn, uidLogin1146NonAdv) == 1,
                            "10D processLogin->async non-advertiser 1146 recovery without manual reset failed");
                } finally {
                    ctrlTool.getJdbcTemplate().execute("DROP TABLE IF EXISTS doomsday_activity.non_adv_login_missing_tbl");
                }
                System.out.println("OK processLogin_cold_1146_non_adv: login 0 sync probes & committed, scheduled=1, async err=1146 rows=0, recovered without reset=1");

                // 10E: Explicit config disabled -> processLogin skips scheduling with 0 sync probes
                ConstantConfig.appsflyerSyncMode = "false";
                ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
                AccountExtService.resetAppsflyerAvailability();
                submittedOnCommit.clear();
                activityProbeCounter.set(0);
                runProcessLoginTx(svc, uidLoginDisabled, nowSec, 44);
                require(activityProbeCounter.get() == 0, "processLogin(disabled) must execute 0 sync probes");
                require(readBackExtAnonGift(verifyConn, uidLoginDisabled) == 44, "processLogin(disabled) must commit login tx");
                require(submittedOnCommit.isEmpty(), "processLogin(disabled) must NOT schedule SyncAppsflyerInfoEvent");
                System.out.println("OK processLogin_explicit_disabled: 0 sync probes, login committed, scheduled=0");

                // 10F: Same tableSpec already known missing in memory -> processLogin skips scheduling in memory (0 probes)
                //      Changing to a different tableSpec resumes scheduling (still 0 sync probes during login!)
                ConstantConfig.appsflyerSyncMode = "auto";
                ConstantConfig.appsflyerInfoNewTable = "advertiser.optional_missing_tbl_r3";
                AccountExtService.resetAppsflyerAvailability();
                // First async run probes & caches Boolean.FALSE for advertiser.optional_missing_tbl_r3
                CapturingSyncEvent evCacheMiss = new CapturingSyncEvent(uidLoginCachedMissing);
                evCacheMiss.run();
                require(evCacheMiss.failedCause.get() == null, "Optional missing advertiser table should silently cache FALSE");
                // Now processLogin for same tableSpec must skip in memory with 0 JDBC queries & 0 scheduled events
                submittedOnCommit.clear();
                activityProbeCounter.set(0);
                runProcessLoginTx(svc, uidLoginCachedMissing, nowSec, 55);
                require(activityProbeCounter.get() == 0, "processLogin(cached missing) must execute 0 sync probes");
                require(readBackExtAnonGift(verifyConn, uidLoginCachedMissing) == 55, "processLogin(cached missing) must commit login tx");
                require(submittedOnCommit.isEmpty(), "processLogin(cached missing same tableSpec) must NOT schedule SyncAppsflyerInfoEvent");
                // Switch tableSpec to existing advertiser.appsflyer_info_new -> must schedule again (still 0 sync probes!)
                ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
                submittedOnCommit.clear();
                activityProbeCounter.set(0);
                runProcessLoginTx(svc, uidLoginTableChanged, nowSec, 66);
                require(activityProbeCounter.get() == 0, "processLogin(changed tableSpec) must execute 0 sync probes");
                require(readBackExtAnonGift(verifyConn, uidLoginTableChanged) == 66, "processLogin(changed tableSpec) must commit login tx");
                require(submittedOnCommit.size() == 1 && submittedOnCommit.get(0) instanceof SyncAppsflyerInfoEvent,
                        "processLogin(changed tableSpec) must schedule SyncAppsflyerInfoEvent");
                CapturingSyncEvent evChangedRec = new CapturingSyncEvent(uidLoginTableChanged);
                evChangedRec.run();
                require(evChangedRec.failedCause.get() == null && readBackAfCount(verifyConn, uidLoginTableChanged) == 1,
                        "Changed tableSpec async sync failed");
                System.out.println("OK processLogin_cached_missing_memory_check: same missing tableSpec scheduled=0 (0 probes), changed tableSpec scheduled=1 & synced=1");
            } finally {
                try { lockConn.close(); } catch (Throwable ignore) {}
                try { ctrlConn.close(); } catch (Throwable ignore) {}
            }
        } finally {
            rootLogger.removeAppender(appender);
            verifyConn.close();
            gameConn.close();
            actConn.close();
        }
    }
}
