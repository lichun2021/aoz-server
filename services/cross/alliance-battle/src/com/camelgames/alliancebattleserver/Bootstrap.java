package com.camelgames.alliancebattleserver;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.apache.log4j.PropertyConfigurator;
import org.apache.mina.core.filterchain.DefaultIoFilterChainBuilder;
import org.apache.mina.filter.codec.ProtocolCodecFilter;
import org.apache.mina.filter.executor.ExecutorFilter;
import org.apache.mina.filter.logging.MdcInjectionFilter;
import org.apache.mina.transport.socket.nio.NioSocketAcceptor;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.nio.SelectChannelConnector;
import org.eclipse.jetty.util.thread.ExecutorThreadPool;
import org.eclipse.jetty.webapp.WebAppContext;

import com.camelgames.IdEnum;
import com.camelgames.alliancebattleserver.messagepack.messages.AlliBattleMessagePackCodecFactory;
import com.camelgames.alliancebattleserver.rank.CrossRankManager;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.rpc.TcpRPCHandler;
import com.camelgames.alliancebattleserver.schedule.AlliBattleSnapCheckEvent;
import com.camelgames.alliancebattleserver.schedule.AllianceWarDeleteReplayRecordEvent;
import com.camelgames.alliancebattleserver.schedule.AllianceWarStartCheckEvent;
import com.camelgames.alliancebattleserver.schedule.ClearAlliBattleCostItemSuccessEvent;
import com.camelgames.alliancebattleserver.schedule.LoadAllianceWarLiveEvent;
import com.camelgames.alliancebattleserver.schedule.LoadScoreRankEvent;
import com.camelgames.alliancebattleserver.schedule.ReloadGameServerUrlEvent;
import com.camelgames.alliancebattleserver.schedule.ScheduleEventManager;
import com.camelgames.alliancebattleserver.schedule.StartCheckAllianceBattleJoinUserEvent;
import com.camelgames.alliancebattleserver.schedule.WatchingBattleBroadRecordChecker;
import com.camelgames.alliancebattleserver.schedule.batch.BatchSyncAddMarchEvent;
import com.camelgames.alliancebattleserver.schedule.batch.RemoveAndAddTroopDataDelaySyncEvent;
import com.camelgames.alliancebattleserver.service.AllianceWarBattleService;
import com.camelgames.alliancebattleserver.service.AllianceWarSystemConfigService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.ServerService;
import com.camelgames.alliancebattleserver.world.AllianceWarWorldLoader;
import com.camelgames.alliancebattleserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.AbortPolicy;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.log.ScheduleEventTimeLogger;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.LoggerClear;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class Bootstrap {
    static int httpPort = 9883;
    static int tcpPort = 9884;
    static int requestThreadCount = 10;
    static int scheduleThreadCount = 10;
    static int translateThreadCount = 5;
    static long startTime = System.currentTimeMillis();
    public static boolean started = false;

    public static void main(String[] argv) throws Exception {
        System.setProperty("jvm_start_time", String.valueOf(System.currentTimeMillis()));
        File logFile = new File("conf/log4j.properties");
        PropertyConfigurator.configureAndWatch(logFile.getAbsolutePath(), 1000 * 60);

        new LoggerClear().startClear();
        new LogFileClearChecker().startClear(Lists.newArrayList("battle_request"), Lists.newArrayList(".request"));

        if (argv.length > 0) {
            httpPort = Integer.parseInt(argv[0]);
        }

        if (argv.length > 1) {
            tcpPort = Integer.parseInt(argv[1]);
        }

        if (argv.length > 2) {
            requestThreadCount = Integer.parseInt(argv[2]);
        }

        if (argv.length > 3) {
            scheduleThreadCount = Integer.parseInt(argv[3]);
        }

        startTcpServer(tcpPort);
        startWebServer(httpPort);
    }

    public static int getRequestThreadCount() {
        return requestThreadCount;
    }

    public static int getScheduleThreadCount() {
        return scheduleThreadCount;
    }

    public static int getTranslateThreadCount() {
        return translateThreadCount;
    }

    private static void startTcpServer(int port) throws IOException {
        NioSocketAcceptor acceptor = new NioSocketAcceptor();
        DefaultIoFilterChainBuilder chain = acceptor.getFilterChain();
        chain.addLast("mdc", new MdcInjectionFilter());
        chain.addLast("threadPool", new ExecutorFilter(requestThreadCount / 2, requestThreadCount));
        chain.addLast("codec", new ProtocolCodecFilter(new AlliBattleMessagePackCodecFactory()));

        acceptor.getSessionConfig().setTcpNoDelay(true);
        acceptor.setReuseAddress(true);
        acceptor.setHandler(new TcpRPCHandler());
        acceptor.bind(new InetSocketAddress(port));
        LoggerService.debug("MessagePack Test TCP server started. Listening on port " + port);
    }

    private static void startWebServer(int port) throws Exception {
        ThreadPoolExecutor requestThreadPoolExecuter = new ThreadPoolExecutor(requestThreadCount / 2, requestThreadCount, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(), new AbortPolicy());
        Server server = new Server();
        SelectChannelConnector connector = new SelectChannelConnector();
        connector.setPort(port);
        connector.setSoLingerTime(0);
        server.setThreadPool(new ExecutorThreadPool(requestThreadPoolExecuter));
        server.setConnectors(new Connector[] { connector });
        WebAppContext webapp = new WebAppContext();
        webapp.setContextPath("/");
        webapp.setWar("./web");
        webapp.setInitParameter("org.eclipse.jetty.servlet.Default.dirAllowed", "false");
        webapp.setClassLoader(Thread.currentThread().getContextClassLoader());
        server.setHandler(webapp);
        server.start();
        initServer();
        LoggerService.debug("server started, used " + (Time.nowLong() - startTime) + " ms.");
        started = true;
        onStartServer();
        server.join();
    }

    private static void onStartServer() {
        if (ScheduleEventTimeLogger.instance != null) {
            ScheduleEventTimeLogger.instance.start();
        }
    }

    private static void initServer() {
        checkEnums();
        try {
            RequestContext context = RequestContext.newInstance();
            context.begin();
            ServerService.instance.checkServer();

            WorldEntityManager.instance.onBootstrap();
            AllianceWarBattleService.instance.onBootstrap();
            AllianceWarWorldLoader.instance.load();
            CrossRankManager.instance.load();
            AllianceWarSystemConfigService.instance.onBootstrap();
            

            ScheduleEventManager.instance.submit(new ReloadGameServerUrlEvent(Time.Minute * 1));
            ScheduleEventManager.instance.submit(new AllianceWarStartCheckEvent(Time.Minute * 1));
            ScheduleEventManager.instance.submit(new LoadScoreRankEvent(Time.Minute * 1));
            ScheduleEventManager.instance.submit(new ClearAlliBattleCostItemSuccessEvent());
            ScheduleEventManager.instance.submit(new StartCheckAllianceBattleJoinUserEvent());
            ScheduleEventManager.instance.submitatFixedRate(new AlliBattleSnapCheckEvent(), GlobalConf.instance.getAlliBattleLiveDelay() / 5, GlobalConf.instance.getAlliBattleLiveDelay());
            ScheduleEventManager.instance.submitatFixedRate(new WatchingBattleBroadRecordChecker(), Time.Second * 30, Time.Second * 30);
            ScheduleEventManager.instance.submitatFixedRate(new AllianceWarDeleteReplayRecordEvent(), Time.Minute * 10, Time.Minute * 10);
            ScheduleEventManager.instance.submitatFixedRate(new RemoveAndAddTroopDataDelaySyncEvent(), 0, Time.Second);

            ScheduleEventManager.instance.submitatFixedRate(new BatchSyncAddMarchEvent(), Time.Second, Time.Second);
            ScheduleEventManager.instance.submit(new LoadAllianceWarLiveEvent());
            context.end();
            context.clear();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(0);
        }
    }

    private static void checkEnums() {
        IdEnum.check(RPCAction.class);
        IdEnum.check(RPCErrorType.class);
    }

    public static boolean isStarted() {
        return started;
    }
}
