package com.camelgames.doomsdayserver.console;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.impl.TestHandler;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MD5;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;

import java.io.ByteArrayOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SingleCompareTask {

    private static String taskDBUrl;

    private static String dbUrl;

    private static String dbSchema;

    private static String dbUser;

    private static String dbPassword;

    private static String gameInfoUrl;

    private static String gameSchemaPrefix;

    private static String alliancePvpDBUrl;

    private static String crossKingdomDBUrl;

    private static String taskType = null;

    public static String activityDbUrl = null;

    private static int slowBattleThreshold = 500;

    private static int slowBattleTestCount = 10;

    private static void loadConfig() throws Exception {
        Properties prop = new Properties();
        try (FileReader fr = new FileReader("conf/compare.conf")) {
            prop.load(fr);
        }
        dbUrl = prop.getProperty("db_url");
        dbSchema = prop.getProperty("db_schema");
        dbUser = prop.getProperty("db_user");
        dbPassword = prop.getProperty("db_password");
        gameInfoUrl = prop.getProperty("game_info_url");
        gameSchemaPrefix = prop.getProperty("game_schema_prefix");

        taskDBUrl = "jdbc:mysql://" + dbUrl + "/" + dbSchema + "?user=" + dbUser + "&password=" + dbPassword;
        String alliancePvp = prop.getProperty("alliance_pvp_db_url");
        String alliancePvpSchema = prop.getProperty("alliance_pvp_schema");
        alliancePvpDBUrl = "jdbc:mysql://" + alliancePvp + "/" + alliancePvpSchema + "?user=" + dbUser + "&password=" + dbPassword;

        String crossKingdom = prop.getProperty("cross_kingdom_db_url");
        String crossKingdomSchema = prop.getProperty("cross_kingdom_schema");
        crossKingdomDBUrl = "jdbc:mysql://" + crossKingdom + "/" + crossKingdomSchema + "?user=" + dbUser + "&password=" + dbPassword;
        activityDbUrl = prop.getProperty("activity_db_url", null);
        try {
            slowBattleThreshold = Integer.parseInt(prop.getProperty("slow_battle_threshold", "500"));
        } catch (Exception e) {
            slowBattleThreshold = 500;
        }
        try {
            slowBattleTestCount = Integer.parseInt(prop.getProperty("slow_battle_test_count", "10"));
        } catch (Exception e) {
            slowBattleTestCount = 10;
        }
    }

    private static boolean finishLoadConfig = false;
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.out.println("Usage:   java -classpath XXXX com.camelgames.doomsdayserver.console.compareSingleTask <task id>!");
            return;
        }
        loadConfig();
        long taskId = Long.parseLong(args[0]);

        new LoggerService();

        finishLoadConfig = false;
        ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
        executorService.schedule(new Runnable() {
            @Override
            public void run() {
                if (!finishLoadConfig) {//有时候启动解析xml的时候会死循环，原因未知，也许和多进程操作文件有关系，加一个超时退出机制
                    LoggerService.error("load config timeout!!!");
                    System.exit(1);
                }
            }
        }, 5, TimeUnit.MINUTES);
        try {
            long startTime = System.currentTimeMillis();
            TaskRecord taskRecord = getTaskRecord(taskId);
            if (taskRecord.finishTime > 0) { //已经被执行过了
                LoggerService.error("compareSingleTask task {} already finished!", taskId);
                return;
            } else if (taskRecord.finishTime == -1) {
                LoggerService.error("compareSingleTask task {} can not find record!", taskId);
                return;
            }
            ConfigManager manager = new ConfigManager();
            XMLConfigLoader.path = "conf/";
            manager.init();
            new BattleService();
            BattleService.instance.onBootstrap(1);
            finishLoadConfig = true;
            try {
                Class.forName("com.mysql.jdbc.Driver").newInstance();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            long finishPrepareTime = System.currentTimeMillis();
            loadTask(taskId, taskRecord);
            long finishBattleTime = System.currentTimeMillis();
            long prepareTime = finishPrepareTime - startTime;
            long battleTime = finishBattleTime - finishPrepareTime;
            if (battleTime == 0) {
                battleTime = 1;
            }
            /**
             * 这个是一个简单的统计，用来计算读配置相关的准备时间占总执行时间的比例
             * 
             * 用来评估一次运行多少场战斗更加合适，以便提高最终的CPU利用率
             */
            LoggerService.debug("finish SingleCompareTask, taskId={}, prepareTime={}, battleTime={}, prepare ratio={}", taskId, prepareTime, battleTime,
                    prepareTime * 1.0d / (prepareTime + battleTime));
        } catch (Exception e) {
            LoggerService.error("process error!", e);
        } finally {
            executorService.shutdownNow();
            Thread.sleep(100);
            System.exit(0);
        }
    }

    static class TaskRecord {
        long finishTime = -1;
        int serverId = 0;
        long startBattleId = 0;
        long endBattleId = 0;
    }

    private static TaskRecord getTaskRecord(long taskId) throws SQLException {
        TaskRecord r = new TaskRecord();
        r.finishTime = -1;
        try (Connection conn = BattleEngineCompareDaemon.createConnection(taskDBUrl); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("select * from compare_task where id=" + taskId);
            if (rs.next()) {
                r.serverId = rs.getInt("server_id");
                r.startBattleId = rs.getLong("start_battle_id");
                r.endBattleId = rs.getLong("end_battle_id");
                r.finishTime = rs.getLong("finish_time");
                taskType = rs.getString("task_type");
            }
        }
        return r;
    }

    private static void loadTask(long taskId, TaskRecord r) throws SQLException {
        switch (taskType) {
        case BattleEngineCompareDaemon.GAME_ALLIANCE_PVE_BATTLE_REPORT:
        case BattleEngineCompareDaemon.GAME_NORMAL_BATTLE_REPORT:
            if (r.serverId == 0) {
                LoggerService.error("compareSingleTask can not check serverId=0 status!task {} !", taskId);
                return;
            } else {
                doGameDBTask(taskId, r.serverId, r.startBattleId, r.endBattleId);
            }
            break;
        case BattleEngineCompareDaemon.ALLIANCE_PVP_BATTLE_REPORT:
            doAlliancePvpTask(taskId, r.startBattleId, r.endBattleId);
            break;
        case BattleEngineCompareDaemon.CROSS_KINGDOM_BATTLE_REPORT:
        case BattleEngineCompareDaemon.VALLEY_BATTLE_REPORT:
        case BattleEngineCompareDaemon.THREE_KINGDOM_REPORT:
            doCrossKingdomTask(taskId, r.startBattleId, r.endBattleId);
            break;
        default:
            LoggerService.error("unsupport task type! task {}, task_type {}!", taskId, taskType);
            return;
        }
    }

    private static void doCrossKingdomTask(long taskId, long startBattleId, long endBattleId) throws SQLException {
        long startTime = System.currentTimeMillis();
        long finishTime = 0;
        String tableName = BattleEngineCompareDaemon.getTableName(taskType);
        AtomicInteger battleCount = new AtomicInteger();
        AtomicInteger diffCount = new AtomicInteger();
        AtomicLong luaCost = new AtomicLong();
        AtomicLong javaCost = new AtomicLong();
        int serverId = 0;
        try (Connection conn = BattleEngineCompareDaemon.createConnection(crossKingdomDBUrl); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("select id, data from " + tableName + " where id>=" + startBattleId + " and id < " + endBattleId);
            while (rs.next()) {
                long id = rs.getLong("id");
                String battleBase64 = rs.getString("data");
                compareBattle(serverId, id, battleBase64, battleCount, diffCount, luaCost, javaCost);
            }
        }
        finishTime = System.currentTimeMillis();
        double avgLuaCost = 0;
        double avgJavaCost = 0;
        if (battleCount.intValue() > 0) {
            avgLuaCost = luaCost.doubleValue() / battleCount.doubleValue();
            avgJavaCost = javaCost.doubleValue() / battleCount.doubleValue();
        }
        updateTaskStatus(taskId, startTime, finishTime, battleCount.intValue(), diffCount.intValue(), avgLuaCost, avgJavaCost, "finish");
    }

    private static void doAlliancePvpTask(long taskId, long startBattleId, long endBattleId) throws SQLException {
        long startTime = System.currentTimeMillis();
        long finishTime = 0;
        String tableName = BattleEngineCompareDaemon.getTableName(taskType);
        AtomicInteger battleCount = new AtomicInteger();
        AtomicInteger diffCount = new AtomicInteger();
        AtomicLong luaCost = new AtomicLong();
        AtomicLong javaCost = new AtomicLong();
        int serverId = 0;
        try (Connection conn = BattleEngineCompareDaemon.createConnection(alliancePvpDBUrl); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("select id, data from " + tableName + " where id>=" + startBattleId + " and id < " + endBattleId);
            while (rs.next()) {
                long id = rs.getLong("id");
                String battleBase64 = rs.getString("data");
                compareBattle(serverId, id, battleBase64, battleCount, diffCount, luaCost, javaCost);
            }
        }
        finishTime = System.currentTimeMillis();
        double avgLuaCost = 0;
        double avgJavaCost = 0;
        if (battleCount.intValue() > 0) {
            avgLuaCost = luaCost.doubleValue() / battleCount.doubleValue();
            avgJavaCost = javaCost.doubleValue() / battleCount.doubleValue();
        }
        updateTaskStatus(taskId, startTime, finishTime, battleCount.intValue(), diffCount.intValue(), avgLuaCost, avgJavaCost, "finish");
    }

    private static void doGameDBTask(long taskId, int serverId, long startBattleId, long endBattleId) throws SQLException {
        long startTime = System.currentTimeMillis();
        long finishTime = 0;
        String gameDBUrl = getGameDBUrl(serverId);
        if (gameDBUrl == null) {
            LoggerService.error("compareSingleTask task {} , can not find server {} db url!", taskId, serverId);
            finishTime = System.currentTimeMillis();
            updateTaskStatus(taskId, startTime, finishTime, 0, 0, 0d, 0d, "can not find game db url!");
        } else {
            Set<String> battleMd5Set = new HashSet<>();
            AtomicInteger battleCount = new AtomicInteger();
            AtomicInteger diffCount = new AtomicInteger();
            AtomicLong luaCost = new AtomicLong();
            AtomicLong javaCost = new AtomicLong();
            String tableName = BattleEngineCompareDaemon.getTableName(taskType);
            try (Connection conn = BattleEngineCompareDaemon.createConnection(gameDBUrl); Statement stmt = conn.createStatement()) {
                ResultSet rs = stmt.executeQuery("select id, data from " + tableName + " where id>=" + startBattleId + " and id < " + endBattleId);
                while (rs.next()) {
                    long id = rs.getLong("id");
                    String battleBase64 = rs.getString("data");
                    String md5 = MD5.Encoder(battleBase64);
                    if (battleMd5Set.contains(md5)) {
                        continue;
                    }
                    battleMd5Set.add(md5);
                    compareBattle(serverId, id, battleBase64, battleCount, diffCount, luaCost, javaCost);
                }
            }
            finishTime = System.currentTimeMillis();
            double avgLuaCost = 0;
            double avgJavaCost = 0;
            if (battleCount.intValue() > 0) {
                avgLuaCost = luaCost.doubleValue() / battleCount.doubleValue();
                avgJavaCost = javaCost.doubleValue() / battleCount.doubleValue();
            }
            updateTaskStatus(taskId, startTime, finishTime, battleCount.intValue(), diffCount.intValue(), avgLuaCost, avgJavaCost, "finish");
        }
    }

    private static String getDBConfFromActivityDB() throws SQLException {
        String fullConnUrl = BattleEngineCompareDaemon.createConnectionUrl(activityDbUrl, dbUser, dbPassword);
        String dbConfUrl = null;
        try (Connection conn = BattleEngineCompareDaemon.createConnection(fullConnUrl); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT * FROM gs_db_confs order by id desc limit 1");
            while (rs.next()) {
                dbConfUrl = rs.getString("data");
                break;
            }
        }
        return new String(Base64.getDecoder().decode(dbConfUrl));
    }

    private static String getGameDBUrl(int serverId) throws SQLException {
        if (activityDbUrl == null) {
            List list = (List) JsonUtils.fromStringToMap(ServerUtility.call(gameInfoUrl)).get("result");
            for (Object o : list) {
                Map m = (Map) o;
                final int port = Integer.parseInt(m.get("port").toString());
                final String dbUrl = m.get("host").toString();
                List<Integer> servers = (List<Integer>) m.get("servers");
                if (servers.contains(serverId)) {
                    String readUrl = dbUrl;
                    if (dbUrl.indexOf(".cluster-ro-") == -1) {
                        readUrl = dbUrl.replace(".cluster-", ".cluster-ro-");
                    }
                    String schemaName = gameSchemaPrefix + serverId;
                    String connUrl = "jdbc:mysql://" + readUrl + ":" + port + "/" + schemaName + "?user=" + dbUser + "&password=" + dbPassword;
                    return connUrl;
                }
            }
        } else {
            String dbConfs = getDBConfFromActivityDB();
            List<Map> serverList = (List<Map>) ((Map) ((List) JsonUtils.fromStringToMap(dbConfs).get("result")).get(0)).get("game_servers");
            for (Map serverInfo : serverList) {
                int sId = Integer.parseInt(serverInfo.get("server_id").toString());
                if (sId == serverId) {
                    String dbUrl = serverInfo.get("data_db_url").toString();
                    String readUrl = dbUrl;
                    if (dbUrl.indexOf(".cluster-ro-") == -1) {
                        readUrl = dbUrl.replace(".cluster-", ".cluster-ro-");
                    }
                    return BattleEngineCompareDaemon.createConnectionUrl(readUrl, dbUser, dbPassword);
                }

            }
        }
        return null;
    }

    private static void compareBattle(int serverId, long battleId, String battleData, AtomicInteger battleCount, AtomicInteger diffCount, AtomicLong luaCost,
            AtomicLong javaCost) {
        try {
            RPCBattleFight.Request battleRequest = TestHandler.transferBase64BattleData(battleData);
            /**
             * 需要先计算java战斗引擎，再计算Lua战斗引擎，
             * 
             * Java战斗引擎和原始的battleRequest在同一个Java虚拟机内存，某些错误实现可能会修改battleReuqest，导致保存的战斗录像和原始数据不符合
             * 
             * 当用Lua计算已经修改过的battleRequest的时候，就能够发现两者差异并提前发出警报
             * 
             * 如果先计算Lua，后计算Java，因为架构原因，Lua在Lua虚拟机内运行，不会修改Java虚拟机内的battleRequest数据，从而无法发现这种情况
             * 
             * 一个实际的案例是战斗引擎重构，引入了相关bug，在正式上线之前一周，战斗比较系统已经提前更新，但是因为先计算Lua再计算Java，导致没有提前发现类似问题，导致出现事故
             */
            long s1 = Time.nowLong();
            RPCBattleFight.Response javaBattleResponse = null;
            try {
                javaBattleResponse = JavaBattleEngineWrapper.processFightRequest(battleRequest, false);
            } catch (Exception e) {
                LoggerService.error("process battle java engine version error!", e);
                diffCount.incrementAndGet();
                addErrorRecord(serverId, battleId, "java Version compute error!", battleData);
                return;
            }
            long s2 = Time.nowLong();
            RPCBattleFight.Response luaBattleResponse = null;
            try {
                luaBattleResponse = BattleService.instance.getEngineWrapper().processFightRequest(battleRequest, "fight", false);
            } catch (Exception e) {
                LoggerService.error("process battle error!", e);
                diffCount.incrementAndGet();
                addErrorRecord(serverId, battleId, "Lua Version compute error", battleData);
                return;
            }
            long s3 = Time.nowLong();

            String result = TestHandler.compareBattleResult(luaBattleResponse, javaBattleResponse);
            if (result != null) {
                diffCount.incrementAndGet();
                addErrorRecord(serverId, battleId, "find different!" + result, battleData, javaBattleResponse.totalTime, luaBattleResponse.totalTime,
                        javaBattleResponse.battleData.retreatUsers.size() > 0);
            } else {
                if (s2 - s1 > slowBattleThreshold) { //只有对Java/Lua结果相同的才进行速度评估
                    checkSlowRecord(serverId, battleId, battleRequest, battleData);
                }
            }
            battleCount.incrementAndGet();
            luaCost.addAndGet(s3 - s2);
            javaCost.addAndGet(s2 - s1);
        } catch (Exception e) {
            LoggerService.error("process exception!", e);
        }
    }

    private static void checkSlowRecord(int serverId, long battleId, RPCBattleFight.Request battleRequest, String battleData) throws Exception {
        int battleDuration = -1;
        List<Long> javaCost = new ArrayList<>();
        List<Long> luaCost = new ArrayList<>();
        int attackTroopCount = 0;
        int defenceTroopCount = 0;
        for (int i = 0; i < slowBattleTestCount + 2; ++i) {
            {
                long t = System.currentTimeMillis();
                BattleService.instance.getEngineWrapper().processFightRequest(battleRequest);
                luaCost.add(System.currentTimeMillis() - t);
            }
            {
                long t = System.currentTimeMillis();
                RPCBattleFight.Response javaResponse = JavaBattleEngineWrapper.processFightRequest(battleRequest);
                javaCost.add(System.currentTimeMillis() - t);
                if (battleDuration < 0) {
                    battleDuration = javaResponse.totalTime;
                    for (BattleTroopData e : javaResponse.finalBattleData.joinedTroopDataList) {
                        if (e.armySourceId.equals(battleRequest.battleData.attackArmySourceId)) {
                            attackTroopCount++;
                        } else {
                            defenceTroopCount++;
                        }
                    }
                }
            }
        }
        long javaAverageCost = computeBattleAverageCost(javaCost);
        long luaAverageCost = computeBattleAverageCost(luaCost);
        if (javaAverageCost > slowBattleThreshold) {
            addSlowRecord(serverId, battleId, luaAverageCost, javaAverageCost, battleData, getRequestSize(battleRequest), battleDuration, attackTroopCount,
                    defenceTroopCount);
        }
    }

    private static int getRequestSize(RPCBattleFight.Request battleRequest) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            MyMessagePack.getInstance().write(baos, battleRequest);
            return baos.toByteArray().length;
        }
    }

    private static long computeBattleAverageCost(List<Long> cost) {
        long sum = cost.stream().reduce(0L, Long::sum);
        long min = cost.stream().min(Comparator.comparing(Long::longValue)).get();
        long max = cost.stream().max(Comparator.comparing(Long::longValue)).get();
        return (sum - min - max) / (cost.size() - 2);
    }

    public static void addErrorRecord(int serverId, long battleId, String errorMsg, String battleData) throws SQLException {
        addErrorRecord(serverId, battleId, errorMsg, battleData, null, null, null);
    }

    private static void addErrorRecord(int serverId, long battleId, String errorMsg, String battleData, Integer javaTotalTime, Integer luaTotalTime, Boolean hasRetreat) throws SQLException {
        String updateSql =
                "insert into error_battle(task_type, server_id, battle_id, error_msg, battle_data, java_total_time, lua_total_time, has_retreat) values ('" + taskType + "'," + serverId + ","
                + battleId + ",'" + errorMsg + "','" + battleData + "'," + (javaTotalTime != null ? javaTotalTime.intValue() : 0) + "," + (luaTotalTime != null ? luaTotalTime.intValue() : 0) +
                "," + (hasRetreat == null ? -1 : (hasRetreat ? 0 : 1)) + ")";
        try (Connection conn = BattleEngineCompareDaemon.createConnection(taskDBUrl); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(updateSql);
        }
    }

    private static void addSlowRecord(int serverId, long battleId, long luaCost, long javaCost, String battleData, int replaySize, int battleDuration,
            int attackTroopCount, int defenceTroopCount) throws SQLException {
        String updateSql = "insert into slow_battle(task_type, server_id, battle_id, lua_cost_time, java_cost_time, battle_data,replay_size,battle_duration,attack_troop_count,defence_troop_count) values ('"
                + taskType + "'," + serverId + "," + battleId + "," + luaCost + "," + javaCost + ",'" + battleData + "'," + replaySize + "," + battleDuration
                + "," + attackTroopCount + "," + defenceTroopCount + ")";
        try (Connection conn = BattleEngineCompareDaemon.createConnection(taskDBUrl); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(updateSql);
        }
    }

    private static void updateTaskStatus(long taskId, long startTime, long finishTime, int battleCount, int diffCount, double avgLuaCost, double avgJavaCost,
            String result) throws SQLException {
        String updateSql = "update compare_task set battle_count=" + battleCount + ",diff_count=" + diffCount + ",start_time=" + startTime + ",finish_time="
                + finishTime + ",avg_lua_cost="
                + avgLuaCost + ",avg_java_cost=" + avgJavaCost + ",result='" + result + "' where id=" + taskId;
        try (Connection conn = BattleEngineCompareDaemon.createConnection(taskDBUrl); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(updateSql);
        }
    }

}
