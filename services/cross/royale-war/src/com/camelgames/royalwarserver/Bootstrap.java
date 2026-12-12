package com.camelgames.royalwarserver;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.AbortPolicy;
import com.camelgames.doomsdayserver.TcpIoEventQueueHandler;
import com.camelgames.royalwarserver.messagepack.message.AlliBattleMessagePackCodecFactory;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.rpc.TcpRPCHandler;
import com.camelgames.royalwarserver.schedule.LoadRoyalWarActivityEvent;
import com.camelgames.royalwarserver.schedule.RoyalCheckTimeoutFinishBattleEvent;
import com.camelgames.royalwarserver.schedule.RoyalClearBattleReportEvent;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEventManager;
import com.camelgames.royalwarserver.schedule.RoyalWarLoadEvent;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncAddMarchingTroopEvent;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncAlliBattleEvent;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncMapDataNodeEvent;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncMapDataTroopEvent;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncSpeedUpAllianceBattleTroopEvent;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncTowerEvent;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalSystemConfigService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.camelgames.royalwarserver.world.WorldRoyalEntity;
import com.camelgames.royalwarserver.world.WorldRoyalEntityManager;
import com.camelgames.royalwarserver.world.WorldRoyalLoader;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.LoggerClear;
import com.camelgames.tools.Time;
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

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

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
        LoggerService.error("server started, used " + (Time.nowLong() - startTime) + " ms.");
        started = true;
        server.join();
    }

    private static void initServer() {
        checkEnums();
        try {
            RequestContext context = RequestContext.newInstance();
            context.begin();
            RoyalSystemConfigService.instance.onBootstrap();
            RoyalBattleService.instance.onBootstrap();
            WorldRoyalEntityManager.instance.buildProcessor(WorldRoyalEntity.NoWar);
            WorldRoyalLoader.getInstance().load();

            RoyalScheduleEventManager.instance.submitWithFixedDelay(new LoadRoyalWarActivityEvent(), 0, Time.Minute);
            RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalClearBattleReportEvent(), Time.Hour, Time.Minute * 5);

            RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalCheckTimeoutFinishBattleEvent(), 1 * Time.Minute, 1 * Time.Minute);
//            RoyalScheduleEventManager.instance.submitWithFixedDelay(new PrintOnlineServerIdEvent(), 0, Time.Second * 10);
            RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalWarLoadEvent(), Time.Minute * 5, Time.Second * 30);

            RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalBatchSyncAddMarchingTroopEvent(), 0, Time.Second);
            RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalBatchSyncAlliBattleEvent(), 0, Time.Second);
            RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalBatchSyncMapDataNodeEvent(), 0, Time.Second);
            RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalBatchSyncMapDataTroopEvent(), 0, Time.Second);
            RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalBatchSyncSpeedUpAllianceBattleTroopEvent(), 0, Time.Second);
            RoyalScheduleEventManager.instance.submitWithFixedDelay(new RoyalBatchSyncTowerEvent(), 0, Time.Second);
//            RoyalScheduleEventManager.instance.submitWithFixedDelay(new ClearRoyalWarFlagTaskEvent(), 0, Time.Minute);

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
