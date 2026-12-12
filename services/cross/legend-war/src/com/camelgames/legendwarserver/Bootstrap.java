package com.camelgames.legendwarserver;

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
import com.camelgames.doomsdayserver.AbortPolicy;
import com.camelgames.doomsdayserver.TcpIoEventQueueHandler;
import com.camelgames.doomsdayserver.log.ScheduleEventTimeLogger;
import com.camelgames.legendwarserver.log.LegendEntryObjectStatLogger;
import com.camelgames.legendwarserver.messagepack.message.AlliBattleMessagePackCodecFactory;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.rpc.TcpRPCHandler;
import com.camelgames.legendwarserver.schedule.LegendCheckTimeoutFinishBattleEvent;
import com.camelgames.legendwarserver.schedule.LegendClearBattleReportEvent;
import com.camelgames.legendwarserver.schedule.LegendClearWinLoopEvent;
import com.camelgames.legendwarserver.schedule.LegendScheduleEventManager;
import com.camelgames.legendwarserver.schedule.LegendWarLoadEvent;
import com.camelgames.legendwarserver.schedule.LoadLegendWarActivityEvent;
import com.camelgames.legendwarserver.schedule.PrintOnlineServerIdEvent;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncAddMarchingTroopEvent;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncAlliBattleEvent;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncMapDataNodeEvent;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncMapDataTroopEvent;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncSpeedUpAllianceBattleTroopEvent;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncTowerEvent;
import com.camelgames.legendwarserver.service.LegendSystemConfigService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.legendwarserver.world.WorldLegendEntity;
import com.camelgames.legendwarserver.world.WorldLegendEntityManager;
import com.camelgames.legendwarserver.world.WorldLegendLoader;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.LoggerClear;
import com.camelgames.tools.Time;

public class Bootstrap {
    static int httpPort = 9921;
    static int tcpPort = 9922;
    static int requestThreadCount = 10;
    static int scheduleThreadCount = 10;
    static int translateThreadCount = 5;
    static long startTime = System.currentTimeMillis();
    public static boolean started = false;
    static ExecutorFilter exectorFilter;
    static String webPath = "./web";

    public static void main(String[] argv) throws Exception {
        System.setProperty("jvm_start_time", String.valueOf(System.currentTimeMillis()));
        File logFile = new File("conf/log4j.properties");
        PropertyConfigurator.configureAndWatch(logFile.getAbsolutePath(), 1000 * 60);
        new LoggerClear().startClear();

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

        if (argv.length > 4) {
            translateThreadCount = Integer.parseInt(argv[4]);
        }

        if (argv.length > 5) {
            webPath = argv[5];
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
        exectorFilter = new ExecutorFilter(requestThreadCount / 2, requestThreadCount, 30, TimeUnit.SECONDS, new TcpIoEventQueueHandler());
        chain.addLast("threadPool", exectorFilter);
        chain.addLast("codec", new ProtocolCodecFilter(new AlliBattleMessagePackCodecFactory()));

        acceptor.getSessionConfig().setTcpNoDelay(true);
        acceptor.setReuseAddress(true);
        acceptor.setHandler(new TcpRPCHandler());
        acceptor.bind(new InetSocketAddress(port));
        LoggerService.debug("MessagePack Test TCP server started. Listening on port " + port);
    }

    private static void startWebServer(int port) throws Exception {
        ThreadPoolExecutor requestThreadPoolExecuter = new ThreadPoolExecutor(requestThreadCount / 2, requestThreadCount, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(),
                new AbortPolicy());
        Server server = new Server();
        SelectChannelConnector connector = new SelectChannelConnector();
        connector.setPort(port);
        connector.setSoLingerTime(0);
        server.setThreadPool(new ExecutorThreadPool(requestThreadPoolExecuter));
        server.setConnectors(new Connector[] { connector });
        WebAppContext webapp = new WebAppContext();
        webapp.setContextPath("/");
        webapp.setWar(webPath);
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
        if (LegendEntryObjectStatLogger.instance != null) {
            LegendEntryObjectStatLogger.instance.start();
        }
    }

    private static void initServer() {
        checkEnums();
        try {
            RequestContext context = RequestContext.newInstance();
            context.begin();
            LegendBattleService.instance.onBootstrap();
//            RealmChatService.instance.onBootstrap();
            WorldLegendEntityManager.instance.buildProcessor(WorldLegendEntity.NoWar);
            WorldLegendLoader.getInstance().load();

            LegendScheduleEventManager.instance.submitWithFixedDelay(new LoadLegendWarActivityEvent(), 0, Time.Second * 5);
            LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendClearBattleReportEvent(), Time.Hour, Time.Hour);
            LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendClearWinLoopEvent(), Time.Hour, Time.Hour);

            LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendCheckTimeoutFinishBattleEvent(), 1 * Time.Minute, 1 * Time.Minute);
            LegendScheduleEventManager.instance.submitWithFixedDelay(new PrintOnlineServerIdEvent(), 0, Time.Second * 10);
            LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendWarLoadEvent(), Time.Minute * 5, Time.Second * 30);

            LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendBatchSyncAddMarchingTroopEvent(), 0, Time.Second);
            LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendBatchSyncAlliBattleEvent(), 0, Time.Second);
            LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendBatchSyncMapDataNodeEvent(), 0, Time.Second);
            LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendBatchSyncMapDataTroopEvent(), 0, Time.Second);
            LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendBatchSyncSpeedUpAllianceBattleTroopEvent(), 0, Time.Second);
            LegendScheduleEventManager.instance.submitWithFixedDelay(new LegendBatchSyncTowerEvent(), 0, Time.Second);
            LegendSystemConfigService.instance.onBootstrap();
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
