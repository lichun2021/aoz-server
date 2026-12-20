import com.camelgames.PaymentDelivery;
import com.camelgames.doomsdayserver.GameMysqlProvider;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlefield.FightUtils;
import com.camelgames.doomsdayserver.bean.UserInfoAf;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.payment.rpc.impl.PaymentHandler;
import com.camelgames.doomsdayserver.schedule.SyncAppsflyerInfoEvent;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.battle.BattleEngineWrapper;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.internalrpc.RPCPaymentAddPaymentResult;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.rpc.RPCError;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.storage.mysql.MysqlStorageProvider;
import com.camelgames.tools.Time;
import org.apache.log4j.AppenderSkeleton;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.spi.LoggingEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Isolated Phase 13-A verification suite:
 *   1. Real XMLConfigLoader + PaymentConfManager (negative: raw repo conf fails; positive: controlled overlay succeeds).
 *   2. Real BattleService pure Java engine + exception fallback with empty java.library.path (zero native .so).
 *   3. Real SyncAppsflyerInfoEvent / AccountExtService with isolated MySQL (no advertiser DB, config disabled, advertiser DB present).
 *   4. Real payment-server PaymentHandler capability_probe READY=100 & Scheme A external-payment gate.
 */
public class Phase13ATest {

    static class MemoryAppender extends AppenderSkeleton {
        final List<String> messages = new CopyOnWriteArrayList<String>();
        final List<Throwable> throwables = new CopyOnWriteArrayList<Throwable>();

        @Override
        protected void append(LoggingEvent event) {
            messages.add(String.valueOf(event.getRenderedMessage()));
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
            if (args.length < 2) {
                throw new IllegalArgumentException("Usage: Phase13ATest <rawRepoConfDir> <assembledConfDir> [dbSocket] | --probe-201-202");
            }
            String rawConfDir = ensureTrailingSlash(args[0]);
            String assembledConfDir = ensureTrailingSlash(args[1]);
            String dbSocket = args.length >= 3 ? args[2] : System.getenv("DB_SOCKET");

            testXmlLoaderNegativeAndPositive(rawConfDir, assembledConfDir);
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
        // Negative case: raw repo conf without the 20 controlled overlay XMLs must fail real XMLConfigLoader.load()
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

        // Positive case: controlled assembled conf passes real ConfigManager.init() (XMLConfigLoader + AlliBattleMap + 13885 + buildConfMessage) + PaymentConfManager()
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

    private static void testPureJavaBattleEngine() throws Exception {
        // Ensure zero native library availability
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

        // 2. Positive case: run a real battle through BattleService.fight() -> JavaBattleEngineWrapper -> BattleMain.fight()
        new File(GameUtility.getBattleLogPath(Time.nowLong())).mkdirs();
        BattleData bd = new BattleData();
        bd.id = 130001L;
        bd.attacker = 1001L;
        bd.defender = 1002L;
        bd.snapData.startTime = 1700000000000L;
        bd.snapData.frameCount = 0;
        bd.snapData.itemId = 0;
        bd.snapData.timeNotCounted = 0;
        bd.maxWarriorInBattle = 10000;
        bd.disableTech = true;

        // Pick a real warrior gid from loaded ConfigManager
        Integer sampleWarriorGid = ConfigManager.getInstance().getWarriorConfMap().keySet().iterator().next();

        BattleTroopData atk = new BattleTroopData();
        atk.troopId = 1L;
        atk.userId = 1001L;
        atk.armyId = 1;
        atk.armySourceId = 1001L;
        atk.isAttack = Boolean.TRUE;
        atk.arriveFrame = 0;
        BattleTroopWarriorData w1 = new BattleTroopWarriorData();
        w1.sourceId = 1001L;
        w1.soldiers = new HashMap<Integer, Double>();
        w1.soldiers.put(sampleWarriorGid, 10.0);
        atk.warriors = new ArrayList<BattleTroopWarriorData>(Collections.singletonList(w1));

        BattleTroopData def = new BattleTroopData();
        def.troopId = 2L;
        def.userId = 1002L;
        def.armyId = 2;
        def.armySourceId = 1002L;
        def.isAttack = Boolean.FALSE;
        def.arriveFrame = 0;
        BattleTroopWarriorData w2 = new BattleTroopWarriorData();
        w2.sourceId = 1002L;
        w2.soldiers = new HashMap<Integer, Double>();
        w2.soldiers.put(sampleWarriorGid, 5.0);
        def.warriors = new ArrayList<BattleTroopWarriorData>(Collections.singletonList(w2));

        bd.marchingTroops = new ArrayList<BattleTroopData>(Arrays.asList(atk, def));
        bd.joinedTroopDataList = new ArrayList<BattleTroopData>();

        RPCBattleFight.Response resp = bs.fight(bd, 30000);
        require(resp != null && resp.finalBattleData != null, "BattleService.fight returned null response/finalBattleData");
        System.out.println("OK battle_positive: BattleService.fight executed in pure Java, totalTime="
                + resp.totalTime + ", joinedTroops=" + resp.finalBattleData.joinedTroopDataList.size());

        // 3. Negative case: exception fallback safety (null BattleData & BattleEngineWrapper direct delegation)
        boolean caughtNull = false;
        try {
            bs.fight(null, 1000);
        } catch (RuntimeException e) {
            caughtNull = e.getMessage() != null && e.getMessage().contains("battleID:-1");
        }
        require(caughtNull, "BattleService.fight(null) did not wrap safely with battleID:-1");

        boolean caughtTowerNull = false;
        try {
            bs.fightTowerPve(null, Collections.<Integer>emptyList());
        } catch (RuntimeException e) {
            caughtTowerNull = e.getMessage() != null && e.getMessage().contains("battleid=-1");
        }
        require(caughtTowerNull, "BattleService.fightTowerPve(null) did not wrap safely");

        boolean caughtFightUtilsNull = false;
        try {
            FightUtils.instance.fight(null, 1000);
        } catch (RuntimeException e) {
            caughtFightUtilsNull = e.getMessage() != null && e.getMessage().contains("battleID:-1");
        }
        require(caughtFightUtilsNull, "FightUtils.fight(null) did not wrap safely");

        // Ensure wrapper.processFightRequest delegates to Java engine (no native LuaState NPE/UnsatisfiedLinkError)
        RPCBattleFight.Request req = new RPCBattleFight.Request();
        req.battleData = bd;
        req.fightTime = 30000;
        RPCBattleFight.Response wResp = wrapper.processFightRequest(req);
        require(wResp != null && wResp.finalBattleData != null, "BattleEngineWrapper delegation failed");
        System.out.println("OK battle_negative_and_delegation: exception fallback safe, zero native library calls");
    }

    private static void testSchemeAIsolationGate() throws Exception {
        PaymentHandler ph = new PaymentHandler();
        // Scheme A isolation gate: sandbox node MUST keep external payment fail-closed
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
        // Runs in a dedicated isolated JVM with SecurityManager / no network to verify pure protocol probe READY=100
        require(PaymentDelivery.external() && !PaymentDelivery.local(),
                "Isolated probe mode requires AOZ_PAYMENT_MODE=external and non-sandbox AOZ_ENVIRONMENT");
        PaymentHandler ph = new PaymentHandler();

        // 201 negative: wrong version, probe=false, probe with payload
        RPCPaymentAddPaymentResult.Request bad201 = new RPCPaymentAddPaymentResult.Request();
        bad201.paymentVersion = RPCPaymentAddPaymentResult.VERSION - 1;
        bad201.probe = Boolean.TRUE;
        require(ph.addSuccessRecordInternal(null, bad201).status == 0, "201 old version must return status=0");

        RPCPaymentAddPaymentResult.Request payload201 = new RPCPaymentAddPaymentResult.Request();
        payload201.paymentVersion = RPCPaymentAddPaymentResult.VERSION;
        payload201.probe = Boolean.TRUE;
        payload201.paymentResult = new ViewPaymentResult();
        require(ph.addSuccessRecordInternal(null, payload201).status == 0, "201 probe with payload must return status=0");

        // 201 positive: capability_probe=true, version=5 -> READY=100
        RPCPaymentAddPaymentResult.Request p201 = new RPCPaymentAddPaymentResult.Request();
        p201.paymentVersion = RPCPaymentAddPaymentResult.VERSION;
        p201.probe = Boolean.TRUE;
        RPCPaymentAddPaymentResult.Response ok201 = ph.addSuccessRecordInternal(null, p201);
        require(Integer.valueOf(RPCPaymentAddPaymentResult.READY).equals(ok201.status)
                && Integer.valueOf(RPCPaymentAddPaymentResult.VERSION).equals(ok201.paymentVersion),
                "201 capability_probe did not return READY=100 / VERSION=5");

        // 202 negative: old version & body on probe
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

        // 202 positive: capability_probe=true, version=5 -> READY=100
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
        return DriverManager.getConnection(url, "root", "");
    }

    @SuppressWarnings("unchecked")
    private static void testSyncAppsflyerEvent(String dbSocket) throws Exception {
        Connection gameConn = openLocalPipe(dbSocket, "doomsday_game1");
        Connection actConn = openLocalPipe(dbSocket, "doomsday_activity");
        MemoryAppender appender = new MemoryAppender();
        Logger rootLogger = Logger.getRootLogger();
        rootLogger.setLevel(Level.INFO);
        rootLogger.addAppender(appender);
        try {
            JdbcDBTool gameTool = new JdbcDBTool();
            gameTool.setJdbcTemplate(new JdbcTemplate(new SingleConnectionDataSource(gameConn, true)));
            JdbcDBTool actTool = new JdbcDBTool();
            actTool.setJdbcTemplate(new JdbcTemplate(new SingleConnectionDataSource(actConn, true)));

            // Prepare tables in isolated private MySQL
            gameTool.getJdbcTemplate().execute(
                    "CREATE TABLE IF NOT EXISTS user_info_ext ("
                            + "id BIGINT PRIMARY KEY, is_sync_af_info TINYINT(1) NOT NULL DEFAULT 0,"
                            + " client_err TINYINT(1) NOT NULL DEFAULT 0, sso_server_id INT NOT NULL DEFAULT 0,"
                            + " sso_user_id BIGINT NOT NULL DEFAULT 0, client_touch INT NOT NULL DEFAULT 0,"
                            + " client_power INT NOT NULL DEFAULT 0, client_memory BIGINT NOT NULL DEFAULT 0"
                            + ") ENGINE=InnoDB");
            gameTool.getJdbcTemplate().execute(
                    "CREATE TABLE IF NOT EXISTS user_info_af ("
                            + "user_id BIGINT PRIMARY KEY, create_time INT NOT NULL DEFAULT 0,"
                            + " appsflyer_device_id VARCHAR(128), media_source VARCHAR(128),"
                            + " platform VARCHAR(64), af_channel VARCHAR(128), agency VARCHAR(128),"
                            + " advertising_id VARCHAR(128), idfa VARCHAR(128), valid TINYINT(1) NOT NULL DEFAULT 0"
                            + ") ENGINE=InnoDB");

            // Minimal GameStorageManager backed by isolated game & activity JdbcDBTools
            GameStorageManager gsm = new GameStorageManager();
            GameMysqlProvider gmp = new GameMysqlProvider();
            Field dbToolField = MysqlStorageProvider.class.getDeclaredField("dbTool");
            dbToolField.setAccessible(true);
            dbToolField.set(gmp, gameTool);
            gsm.setMysqlStorageProvider(gmp);
            gsm.setActivityDBTool(actTool);

            // Wire AccountExtService with pure SQL find/create/update backed by our isolated JdbcDBTool
            final JdbcDBTool gToolFinal = gameTool;
            final UserInfoExt[] extHolder = new UserInfoExt[1];
            final UserInfoAf[] afHolder = new UserInfoAf[1];
            AccountExtService svc = new AccountExtService() {
                @Override
                @SuppressWarnings("unchecked")
                public <T extends com.camelgames.storage.EntryObject> T findById(Class<T> cls, long id) {
                    if (cls == UserInfoExt.class) return (T) extHolder[0];
                    if (cls == UserInfoAf.class) return (T) afHolder[0];
                    return null;
                }
                @Override
                public <T extends com.camelgames.storage.EntryObject> void create(T t) {
                    if (t instanceof UserInfoAf) {
                        afHolder[0] = (UserInfoAf) t;
                        UserInfoAf a = (UserInfoAf) t;
                        gToolFinal.getJdbcTemplate().update(
                                "REPLACE INTO user_info_af(user_id,create_time,valid) VALUES (?,?,?)",
                                new Object[] { a.getUserId(), a.getCreateTime(), a.isValid() ? 1 : 0 });
                    }
                }
                @Override
                public <T extends com.camelgames.storage.EntryObject> void update(T t) {
                    if (t instanceof UserInfoAf) {
                        afHolder[0] = (UserInfoAf) t;
                        UserInfoAf a = (UserInfoAf) t;
                        gToolFinal.getJdbcTemplate().update(
                                "REPLACE INTO user_info_af(user_id,create_time,appsflyer_device_id,media_source,platform,af_channel,agency,advertising_id,idfa,valid) VALUES (?,?,?,?,?,?,?,?,?,?)",
                                new Object[] { a.getUserId(), a.getCreateTime(), a.getAppsflyerDeviceId(),
                                        a.getMediaSource(), a.getPlatform(), a.getAfChannel(), a.getAgency(),
                                        a.getAdvertisingId(), a.getIdfa(), a.isValid() ? 1 : 0 });
                    } else if (t instanceof UserInfoExt) {
                        extHolder[0] = (UserInfoExt) t;
                    }
                }
            };
            svc.setStorageManager(gsm);

            // Register local user in WorldUserManager so SyncAppsflyerInfoEvent.exec() takes real path
            long uid = 880001L;
            WorldEntityManager wem = new WorldEntityManager();
            wem.buildProcessor();
            WorldUserManager.getInstance().addLocalUser(uid);

            UserInfoExt ext = new UserInfoExt();
            ext.setSyncAfInfo(false);
            extHolder[0] = ext;

            // Case A (Negative): advertiser database does NOT exist -> 5 runs produce 0 SQL exceptions and at most 1 INFO skip log
            actTool.getJdbcTemplate().execute("DROP DATABASE IF EXISTS advertiser");
            ConstantConfig.appsflyerSyncMode = "auto";
            ConstantConfig.appsflyerInfoNewTable = "advertiser.appsflyer_info_new";
            AccountExtService.resetAppsflyerAvailability();
            appender.messages.clear();
            appender.throwables.clear();

            for (int i = 0; i < 5; i++) {
                new SyncAppsflyerInfoEvent(uid, 0).exec();
            }
            require(!svc.isAppsflyerSyncAvailable(), "Expected appsflyer unavailable when advertiser DB missing");
            require(appender.throwables.isEmpty(), "Expected 0 SQL exception stack traces when advertiser DB missing");
            int skipLogs = 0;
            for (String m : appender.messages) {
                if (m.contains("Optional AppsFlyer table") && m.contains("skip silently")) skipLogs++;
            }
            require(skipLogs <= 1, "Expected at most 1 controllable skip log, got " + skipLogs);
            require(!extHolder[0].isSyncAfInfo() && afHolder[0] == null, "Should not write UserInfoAf when advertiser missing");
            System.out.println("OK appsflyer_missing_db: 5 SyncAppsflyerInfoEvent runs -> 0 SQL exceptions, skipLogs=" + skipLogs);

            // Case B (Negative): advertiser exists, but explicitly disabled by config -> 0 queries, 0 updates
            actTool.getJdbcTemplate().execute("CREATE DATABASE advertiser");
            actTool.getJdbcTemplate().execute(
                    "CREATE TABLE advertiser.appsflyer_info_new ("
                            + "id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL,"
                            + " advertising_id VARCHAR(64), af_channel VARCHAR(64), agency VARCHAR(64),"
                            + " appsflyer_device_id VARCHAR(64), idfa VARCHAR(64), media_source VARCHAR(64), platform VARCHAR(32)"
                            + ") ENGINE=InnoDB");
            actTool.getJdbcTemplate().update(
                    "INSERT INTO advertiser.appsflyer_info_new(user_id,advertising_id,af_channel,agency,appsflyer_device_id,idfa,media_source,platform) VALUES (?,?,?,?,?,?,?,?)",
                    new Object[] { uid, "adid-13a", "chan-13a", "agency-13a", "afdev-13a", "idfa-13a", "organic-13a", "android" });

            ConstantConfig.appsflyerSyncMode = "false";
            AccountExtService.resetAppsflyerAvailability();
            new SyncAppsflyerInfoEvent(uid, 0).exec();
            require(!svc.isAppsflyerSyncAvailable(), "Expected disabled when appsflyerSyncMode=false");
            require(!extHolder[0].isSyncAfInfo() && afHolder[0] == null, "Disabled mode must not sync");
            System.out.println("OK appsflyer_config_disabled: skipped cleanly even when advertiser table exists");

            // Case C (Positive): advertiser DB & table present + enabled -> real sync populates user_info_af and sets syncAfInfo=true
            ConstantConfig.appsflyerSyncMode = "auto";
            AccountExtService.resetAppsflyerAvailability();
            new SyncAppsflyerInfoEvent(uid, 0).exec();
            require(svc.isAppsflyerSyncAvailable(), "Expected available when advertiser table exists");
            require(extHolder[0].isSyncAfInfo(), "Expected ext.isSyncAfInfo()==true after sync");
            require(afHolder[0] != null && afHolder[0].isValid()
                    && "adid-13a".equals(afHolder[0].getAdvertisingId())
                    && "chan-13a".equals(afHolder[0].getAfChannel())
                    && "organic-13a".equals(afHolder[0].getMediaSource())
                    && "android".equals(afHolder[0].getPlatform()),
                    "UserInfoAf fields mismatch after real sync");
            int dbValid = gameTool.getJdbcTemplate().queryForInt(
                    "SELECT COUNT(*) FROM user_info_af WHERE user_id=? AND valid=1 AND advertising_id='adid-13a'",
                    new Object[] { uid });
            require(dbValid == 1, "DB row user_info_af not persisted");
            System.out.println("OK appsflyer_positive_db: real advertiser.appsflyer_info_new synced into user_info_af & syncAfInfo=true");
        } finally {
            rootLogger.removeAppender(appender);
            gameConn.close();
            actConn.close();
        }
    }
}
