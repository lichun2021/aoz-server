package com.camelgames.doomsdayserver.console;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.LoggerClear;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BattleEngineCompareDaemon {
    private static ScheduledExecutorService daemonExecutor;

    /**
     * 去各个游戏服务器抓需要比较的任务线程组
     */
    private static ScheduledExecutorService producerExecutor;

    /**
     * 启动比较进程的线程组，线程组的大小控制并发执行的比较进程数量
     */
    private static ScheduledExecutorService compareExecutor;

    /**
     * 读比较进程输出结果的线程组，防止比较进程因为输出没有处理卡死
     */
    private static ScheduledExecutorService compareProcessStdoutExecutor;

    private static String taskDBUrl;

    private static final int BATCH_COMPARE_COUNT = 2000; //游戏服一般战斗的批量比较战斗场次

    private static final int SPECIAL_BATTLE_BATCH_COMPAREC_OUNT = 100; //特殊战斗的批量比较战斗场次，例如秘境、巅峰等，这些战斗一般数量少，但是单个战斗的数据比较大

    private static final int MAX_COMPARE_COUNT = 10 * BATCH_COMPARE_COUNT;

    private static String dbUrl;

    private static String dbSchema;

    private static String dbUser;

    private static String dbPassword;

    private static String gameInfoUrl;

    private static String alliancePvpDBUrl;

    private static String crossKingdomDBUrl;

    private static int compareProcessCount;

    private static String gameSchemaPrefix;

    public static final String GAME_NORMAL_BATTLE_REPORT = "game_battle_report"; //游戏服battle_report表的类型

    public static final String GAME_ALLIANCE_PVE_BATTLE_REPORT = "game_alliance_pve_battle_report"; //游戏服秘境战斗

    public static final String ALLIANCE_PVP_BATTLE_REPORT = "alliance_pvp_battle_report"; //巅峰战斗

    public static final String CROSS_KINGDOM_BATTLE_REPORT = "cross_kingdom_battle_report"; //蛮荒和远征的战斗

    public static final String VALLEY_BATTLE_REPORT = "valley_battle_report"; //勇者峡谷的战斗

    public static final String THREE_KINGDOM_REPORT = "three_kingdom_battle_report"; //三国活动的战斗

    public static boolean debugMode = false;

    public static String activityDbUrl = null;

    public static Set<Long> runningTaskIdSet = new ConcurrentSkipListSet<>();


    public static String getTableName(String taskType) {
        switch (taskType) {
        case GAME_NORMAL_BATTLE_REPORT:
        case CROSS_KINGDOM_BATTLE_REPORT:
            return "battle_report";
        case ALLIANCE_PVP_BATTLE_REPORT:
            return "alli_battle_report";
        case GAME_ALLIANCE_PVE_BATTLE_REPORT:
            return "alli_pve_battle_reprot";
        case VALLEY_BATTLE_REPORT:
            return "valley_battle_report";
        case THREE_KINGDOM_REPORT:
            return "three_kingdom_battle_report";
        default:
            throw new RuntimeException("unknown tasktype:" + taskType);
        }
    }

    public static int getBatchCompareCount(String taskType) {
        switch (taskType) {
        case GAME_NORMAL_BATTLE_REPORT:
            return BATCH_COMPARE_COUNT;
        case CROSS_KINGDOM_BATTLE_REPORT:
        case ALLIANCE_PVP_BATTLE_REPORT:
        case GAME_ALLIANCE_PVE_BATTLE_REPORT:
        case VALLEY_BATTLE_REPORT:
        case THREE_KINGDOM_REPORT:
            return SPECIAL_BATTLE_BATCH_COMPAREC_OUNT;
        default:
            throw new RuntimeException("unknown tasktype:" + taskType);
        }
    }

    private static void loadConfig() throws Exception {
        Properties prop = new Properties();
        try (FileReader fr = new FileReader("conf/compare.conf")) {
            prop.load(fr);
        }
        dbUrl = prop.getProperty("db_url");
        dbSchema = prop.getProperty("db_schema");
        dbUser = prop.getProperty("db_user");
        dbPassword = prop.getProperty("db_password");
        compareProcessCount = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);
        LoggerService.debug("auto detect cpu cores! compareProcessCount={}", compareProcessCount);
        //compareProcessCount = Integer.parseInt(prop.getProperty("compare_process_count"));
        gameInfoUrl = prop.getProperty("game_info_url");
        gameSchemaPrefix = prop.getProperty("game_schema_prefix");

        taskDBUrl = "jdbc:mysql://" + dbUrl + "/" + dbSchema + "?user=" + dbUser + "&password=" + dbPassword;
        //taskDBUrl = "jdbc:mysql://" + dbUrl + "/" + dbSchema + "?user=root&password=root";

        String alliancePvp = prop.getProperty("alliance_pvp_db_url");
        String alliancePvpSchema = prop.getProperty("alliance_pvp_schema");
        alliancePvpDBUrl = "jdbc:mysql://" + alliancePvp + "/" + alliancePvpSchema + "?user=" + dbUser + "&password=" + dbPassword;

        String crossKingdom = prop.getProperty("cross_kingdom_db_url");
        String crossKingdomSchema = prop.getProperty("cross_kingdom_schema");
        crossKingdomDBUrl = "jdbc:mysql://" + crossKingdom + "/" + crossKingdomSchema + "?user=" + dbUser + "&password=" + dbPassword;

        debugMode = "true".equalsIgnoreCase(prop.getProperty("debug_mode"));
        activityDbUrl = prop.getProperty("activity_db_url", null);
    }

    public static void main(String[] args) throws Exception {
        long startTime = Time.nowLong();
        new LoggerService();
        new LoggerClear().startClear();
        try {
            Class.forName("com.mysql.jdbc.Driver").newInstance();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
        loadConfig();

        LoggerService.info("server started, used " + (Time.nowLong() - startTime) + " ms.");

        daemonExecutor = Executors.newSingleThreadScheduledExecutor();
        producerExecutor = Executors.newScheduledThreadPool(10);
        compareExecutor = Executors.newScheduledThreadPool(compareProcessCount);
        compareProcessStdoutExecutor = Executors.newScheduledThreadPool(compareProcessCount * 2);

        daemonExecutor.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    if (StringUtils.isEmpty(activityDbUrl)) {
                        createCheckDBTaskFromQueryUrl();
                    } else {
                        createCheckDBTaskFromActivityDB();
                    }
                } catch (Exception e) {
                    LoggerService.error("crate check db task error!", e);
                }

            }
        }, 1, 300, TimeUnit.SECONDS);

        daemonExecutor.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    createCheckAlliancePvpTask();
                } catch (Exception e) {
                    LoggerService.error("crate alliance pvp task error!", e);
                }

            }
        }, 0, 60, TimeUnit.MINUTES);

        daemonExecutor.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    createCheckCrossKingdomTask(CROSS_KINGDOM_BATTLE_REPORT);
                } catch (Exception e) {
                    LoggerService.error("crate " + CROSS_KINGDOM_BATTLE_REPORT + " error!", e);
                }

                try {
                    createCheckCrossKingdomTask(VALLEY_BATTLE_REPORT);
                } catch (Exception e) {
                    LoggerService.error("crate " + VALLEY_BATTLE_REPORT + " error!", e);
                }

                try {
                    createCheckCrossKingdomTask(THREE_KINGDOM_REPORT);
                } catch (Exception e) {
                    LoggerService.error("crate " + THREE_KINGDOM_REPORT + " error!", e);
                }

            }
        }, 0, 60, TimeUnit.MINUTES);

        daemonExecutor.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    launchCompareTask();
                } catch (Exception e) {
                    LoggerService.error("launch compare task db error!", e);
                }

            }
        }, 10, 300, TimeUnit.SECONDS);
    }

    public static void launchCompareTask() throws SQLException {
        long time = System.currentTimeMillis() - 2 * 3600 * 1000; //2个小时以上还没有被执行完成的需要重复执行
        String sql = "SELECT id FROM compare_task where finish_time=0 and dispatch_time<" + time;
        List<Long> idList = new ArrayList<Long>();
        try (Connection conn = createConnection(taskDBUrl); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                long id = rs.getLong("id");
                if (!runningTaskIdSet.contains(id)) {
                    idList.add(id);
                }
            }
            if (idList.size() > 0) {
                String updateSql = "update compare_task set dispatch_time=" + System.currentTimeMillis() + " where id in ("
                        + GameUtility.convertListToString(idList) + ")";
                stmt.executeUpdate(updateSql);
            }
        }
        LoggerService.debug("launchCompareTask, running count={}, new count={}", runningTaskIdSet.size(), idList.size());
        if (idList.size() > 0) {
            for (long id: idList) {
                final long taskId = id;
                runningTaskIdSet.add(taskId);
                compareExecutor.submit(new Runnable() {
    
                    @Override
                    public void run() {
                        try {
                            launchCompareTask(taskId);
                        } catch (Exception e) {
                            LoggerService.error("exec compare task " + taskId, e);
                        } finally {
                            runningTaskIdSet.remove(taskId);
                        }
                    }
                });
            }
        }
    }

    /**
     * 读取进程的stdout消息，防止进程卡死
     * 
     * @param is
     */
    public static void readProcessStdout(long taskId, InputStream is) throws IOException {
        byte[] bytes = new byte[4096];
        int totalReadByte = 0;
        while (true) {
            int readByte = is.read(bytes);
            if (readByte == -1) {
                break;
            }
            totalReadByte += readByte;
        }
        LoggerService.debug("exec compare task {} read stdout success! total output read byte {}", taskId, totalReadByte);
    }

    public static void launchCompareTask(final long taskId) throws Exception {
        LoggerService.debug("start exec compare task {} ", taskId);
        long startTime = System.currentTimeMillis();
        ProcessBuilder builder = new ProcessBuilder("/bin/sh", "compareSingleTask.sh", new Long(taskId).toString());
        builder.redirectErrorStream(true); //把stderror合并到stdout，后续只需要读stdout就可以了
        Process process = builder.start();
        final InputStream is = process.getInputStream();
        compareProcessStdoutExecutor.execute(new Runnable() {

            @Override
            public void run() {
                try {
                    readProcessStdout(taskId, is);
                } catch (Exception e) {
                    LoggerService.error("compare process stdout error! taskId=" + taskId, e);
                }

            }
        });

        boolean finished = process.waitFor(1, TimeUnit.HOURS);
        if (!finished) {
            LoggerService.error("exec compare task {} failed!", taskId);
            is.close(); //强制关掉对应的输入InputStream，保证读stdout的线程能够正确退出
        } else {
            LoggerService.debug("exec compare task {} success! time cost {}", taskId, System.currentTimeMillis() - startTime);
        }
    }

    public static void createCheckCrossKingdomTask(String taskType) throws SQLException {
        Map<Integer, Long> serverLastBattleIdMap = getServerLastBattleIdMap(taskType);
        long compareMaxBattleId = serverLastBattleIdMap.getOrDefault(0, 0L);

        String tableName = getTableName(taskType);
        int batchCompareCount = getBatchCompareCount(taskType);

        long serverMaxId = 0;
        try (Connection conn = createConnection(crossKingdomDBUrl); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("select max(id) as serverMaxId from " + tableName);
            while (rs.next()) {
                serverMaxId = rs.getLong("serverMaxId");
                break;
            }
        }
        long startBattleId = compareMaxBattleId;
        if (serverMaxId - compareMaxBattleId > MAX_COMPARE_COUNT) { //当前服务器战斗录象数太多，最多向前回溯一定的录像数量进行检查
            long tempId = (serverMaxId - MAX_COMPARE_COUNT) / batchCompareCount * batchCompareCount;
            if (tempId > startBattleId) {
                startBattleId = tempId;
            }
        } else if (serverMaxId - compareMaxBattleId <= 0) {
            return;
        } else if (serverMaxId - compareMaxBattleId <= batchCompareCount && !debugMode) { //相当于当前服务器的战斗录像数还没有积累一次处理的量，直接返回
            return;
        }

        StringBuilder sb = new StringBuilder("INSERT INTO `compare_task` (`server_id`, `start_battle_id`, `end_battle_id`, `task_type`) VALUES ");
        while (startBattleId + batchCompareCount < serverMaxId) {
            sb.append("(").append(0).append(",").append(startBattleId).append(",").append(startBattleId + batchCompareCount).append(",'")
                    .append(taskType).append("'").append("),");
            startBattleId += batchCompareCount;
        }

        if (startBattleId < serverMaxId && debugMode) {
            sb.append("(").append(0).append(",").append(startBattleId).append(",").append(serverMaxId).append(",'").append(taskType).append("'")
                    .append("),");
        }

        String updateSql = sb.substring(0, sb.length() - 1);
        try (Connection conn = createConnection(taskDBUrl); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(updateSql);
        }
    }

    public static void createCheckAlliancePvpTask() throws SQLException {
        Map<Integer, Long> serverLastBattleIdMap = getServerLastBattleIdMap(ALLIANCE_PVP_BATTLE_REPORT);
        long compareMaxBattleId = serverLastBattleIdMap.getOrDefault(0, 0L);

        String tableName = getTableName(ALLIANCE_PVP_BATTLE_REPORT);
        int batchCompareCount = getBatchCompareCount(ALLIANCE_PVP_BATTLE_REPORT);

        long serverMaxId = 0;
        try (Connection conn = createConnection(alliancePvpDBUrl); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("select max(id) as serverMaxId from " + tableName);
            while (rs.next()) {
                serverMaxId = rs.getLong("serverMaxId");
                break;
            }
        }
        long startBattleId = compareMaxBattleId;
        if (serverMaxId - compareMaxBattleId > MAX_COMPARE_COUNT) { //当前服务器战斗录象数太多，最多向前回溯一定的录像数量进行检查
            long tempId = (serverMaxId - MAX_COMPARE_COUNT) / batchCompareCount * batchCompareCount;
            if (tempId > startBattleId) {
                startBattleId = tempId;
            }
        } else if (serverMaxId - compareMaxBattleId <= 0) {
            return;
        } else if (serverMaxId - compareMaxBattleId <= batchCompareCount && !debugMode) { //相当于当前服务器的战斗录像数还没有积累一次处理的量，直接返回
            return;
        }

        StringBuilder sb = new StringBuilder("INSERT INTO `compare_task` (`server_id`, `start_battle_id`, `end_battle_id`, `task_type`) VALUES ");
        while (startBattleId + batchCompareCount < serverMaxId) {
            sb.append("(").append(0).append(",").append(startBattleId).append(",").append(startBattleId + batchCompareCount).append(",'")
                    .append(ALLIANCE_PVP_BATTLE_REPORT).append("'").append("),");
            startBattleId += batchCompareCount;
        }

        if (startBattleId < serverMaxId && debugMode) {
            sb.append("(").append(0).append(",").append(startBattleId).append(",").append(serverMaxId).append(",'").append(ALLIANCE_PVP_BATTLE_REPORT)
                    .append("'").append("),");
        }

        String updateSql = sb.substring(0, sb.length() - 1);
        try (Connection conn = createConnection(taskDBUrl); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(updateSql);
        }
    }

    private static String getDBConfFromActivityDB() throws SQLException {
        String fullConnUrl = createConnectionUrl(activityDbUrl, dbUser, dbPassword);
        String dbConfUrl = null;
        try (Connection conn = createConnection(fullConnUrl); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT * FROM gs_db_confs order by id desc limit 1");
            while (rs.next()) {
                dbConfUrl = rs.getString("data");
                break;
            }
        }
        return new String(Base64.getDecoder().decode(dbConfUrl));
    }

    public static void createCheckDBTaskFromActivityDB() throws SQLException {
        String dbConfs = getDBConfFromActivityDB();
        List<Map> serverList = (List<Map>) ((Map) ((List) JsonUtils.fromStringToMap(dbConfs).get("result")).get(0)).get("game_servers");
        final Map<Integer, Long> serverLastNormalBattleIdMap = getServerLastBattleIdMap(GAME_NORMAL_BATTLE_REPORT);
        final Map<Integer, Long> serverLastAlliancePveBattleIdMap = getServerLastBattleIdMap(GAME_ALLIANCE_PVE_BATTLE_REPORT);
        for (Map serverInfo : serverList) {
            if ("1".equals(serverInfo.getOrDefault("open_status", "0").toString())) {
                int serverId = Integer.parseInt(serverInfo.get("server_id").toString());
                if (serverId > 0) {
                    String dbUrl = serverInfo.get("data_db_url").toString();
                    producerExecutor.submit(new Runnable() {
                        @Override
                        public void run() {
                            String readUrl = dbUrl;
                            if (dbUrl.indexOf(".cluster-ro-") == -1) {
                                readUrl = dbUrl.replace(".cluster-", ".cluster-ro-");
                            }
                            String fullConnUrl = createConnectionUrl(readUrl, dbUser, dbPassword);
                            try {
                                createSingleGameServerCheckTask(fullConnUrl, serverId, serverLastNormalBattleIdMap.getOrDefault(serverId, 0L),
                                        GAME_NORMAL_BATTLE_REPORT);
                            } catch (Exception e) {
                                LoggerService.error("createSingleServerCheckTask GAME_NORMAL_BATTLE_REPORT error! serverId=" + serverId, e);
                            }
                            try {
                                createSingleGameServerCheckTask(fullConnUrl, serverId, serverLastAlliancePveBattleIdMap.getOrDefault(serverId, 0L),
                                        GAME_ALLIANCE_PVE_BATTLE_REPORT);
                            } catch (Exception e) {
                                LoggerService.error("createSingleServerCheckTask GAME_ALLIANCE_PVE_BATTLE_REPORT error! serverId=" + serverId, e);
                            }

                        }
                    });

                }
            }
        }
    }

    public static void createCheckDBTaskFromQueryUrl() throws SQLException {
        LoggerService.debug("start checkDBTaskFromQueryUrl");
        List list = (List) JsonUtils.fromStringToMap(ServerUtility.call(gameInfoUrl)).get("result");
        LoggerService.debug("process checkDBTaskFromQueryUrl, server count={}", list.size());

        final Map<Integer, Long> serverLastNormalBattleIdMap = getServerLastBattleIdMap(GAME_NORMAL_BATTLE_REPORT);
        final Map<Integer, Long> serverLastAlliancePveBattleIdMap = getServerLastBattleIdMap(GAME_ALLIANCE_PVE_BATTLE_REPORT);
        for (Object o : list) {
            Map m = (Map) o;
            final int port = Integer.parseInt(m.get("port").toString());
            final String dbUrl = m.get("host").toString();
            List<Integer> servers = (List<Integer>) m.get("servers");
            for (int s: servers) {
                final int serverId = s;
                if (serverId == 0) {
                    continue;
                }
                producerExecutor.submit(new Runnable() {
                    @Override
                    public void run() {
                        String readUrl = dbUrl;
                        if (dbUrl.indexOf(".cluster-ro-") == -1) {
                            readUrl = dbUrl.replace(".cluster-", ".cluster-ro-");
                        }
                        String schemaName = gameSchemaPrefix + serverId;
                        String fullConnUrl = createConnectionUrl(readUrl, port, schemaName, dbUser, dbPassword);

                        try {
                            createSingleGameServerCheckTask(fullConnUrl, serverId, serverLastNormalBattleIdMap.getOrDefault(serverId, 0L),
                                    GAME_NORMAL_BATTLE_REPORT);
                        } catch (Exception e) {
                            LoggerService.error("createSingleServerCheckTask GAME_NORMAL_BATTLE_REPORT error! serverId=" + serverId, e);
                        }
                        try {
                            createSingleGameServerCheckTask(fullConnUrl, serverId, serverLastAlliancePveBattleIdMap.getOrDefault(serverId, 0L),
                                    GAME_ALLIANCE_PVE_BATTLE_REPORT);
                        } catch (Exception e) {
                            LoggerService.error("createSingleServerCheckTask GAME_ALLIANCE_PVE_BATTLE_REPORT error! serverId=" + serverId, e);
                        }

                    }
                });
            }
        }
        LoggerService.debug("finish checkDBTaskFromQueryUrl, server count={}", list.size());
    }

    public static Map<Integer, Long> getServerLastBattleIdMap(String taskType) throws SQLException {
        Map<Integer, Long> m = new TreeMap<Integer, Long>();
        try (Connection conn = createConnection(taskDBUrl); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(
                    "SELECT max(end_battle_id) as max_battle_id, server_id FROM compare_task where task_type='" + taskType + "' group by server_id");
            while (rs.next()) {
                int serverId = rs.getInt("server_id");
                long maxBattleId = rs.getLong("max_battle_id");
                m.put(serverId, maxBattleId);
            }
        }
        return m;
    }

    public static String createConnectionUrl(String dbUrl, int port, String schemaName, String user, String password) {
        return "jdbc:mysql://" + dbUrl + ":" + port + "/" + schemaName + "?user=" + user + "&password=" + password;
    }

    public static String createConnectionUrl(String connUrlWithoutUser, String user, String password) {
        StringBuilder sb = new StringBuilder(connUrlWithoutUser);
        if (connUrlWithoutUser.indexOf("?") == -1) {
            sb.append("?");
        } else {
            sb.append("&");
        }
        sb.append("user=" + user + "&password=" + password);
        return sb.toString();
    }

    public static Connection createConnection(String connUrl) throws SQLException {
        Connection conn = DriverManager.getConnection(connUrl);
        return conn;
    }

    public static void createSingleGameServerCheckTask(String fullConnUrl, int serverId, long compareMaxBattleId, String taskType) throws SQLException {

        String tableName = getTableName(taskType);
        int batchCompareCount = getBatchCompareCount(taskType);
        
        long serverMaxId = 0;
        try (Connection conn = createConnection(fullConnUrl); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("select max(id) as serverMaxId from " + tableName);
            while (rs.next()) {
                serverMaxId = rs.getLong("serverMaxId");
                break;
            }
        }
        long startBattleId = compareMaxBattleId;
        if (serverMaxId - compareMaxBattleId > MAX_COMPARE_COUNT) { //当前服务器战斗录象数太多，最多向前回溯一定的录像数量进行检查
            long tempId = (serverMaxId - MAX_COMPARE_COUNT) / batchCompareCount * batchCompareCount;
            if (tempId > startBattleId) {
                startBattleId = tempId;
            }
        } else if (serverMaxId - compareMaxBattleId <= 0) {
            return;
        } else if (serverMaxId - compareMaxBattleId <= batchCompareCount && !debugMode) { //相当于当前服务器的战斗录像数还没有积累一次处理的量，直接返回
            return;
        }
        
        StringBuilder sb = new StringBuilder("INSERT INTO `compare_task` (`server_id`, `start_battle_id`, `end_battle_id`, `task_type`) VALUES ");
        while (startBattleId + batchCompareCount < serverMaxId) {
            sb.append("(").append(serverId).append(",").append(startBattleId).append(",").append(startBattleId + batchCompareCount).append(",'")
                    .append(taskType).append("'").append("),");
            startBattleId += batchCompareCount;
        }
        if (startBattleId < serverMaxId && debugMode) {
            sb.append("(").append(serverId).append(",").append(startBattleId).append(",").append(serverMaxId).append(",'")
                    .append(taskType).append("'").append("),");
        }
        String updateSql = sb.substring(0, sb.length() - 1);
        try (Connection conn = createConnection(taskDBUrl); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(updateSql);
        }
    }

}
