package com.camelgames.crossmineserver;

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
import com.camelgames.crossmineserver.configs.MineOpenConfManager;
import com.camelgames.crossmineserver.configs.MineOutputConfManager;
import com.camelgames.crossmineserver.messagepack.message.AlliBattleMessagePackCodecFactory;
import com.camelgames.crossmineserver.rpc.RequestContext;
import com.camelgames.crossmineserver.rpc.TcpRPCHandler;
import com.camelgames.crossmineserver.schedule.CheckMineCountEvent;
import com.camelgames.crossmineserver.schedule.CrossMineScheduleEventManager;
import com.camelgames.crossmineserver.service.CrossMineBattleEngineWrapper;
import com.camelgames.crossmineserver.service.CrossMineLoggerService;
import com.camelgames.crossmineserver.service.CrossMineMessageService;
import com.camelgames.crossmineserver.service.CrossMineService;
import com.camelgames.crossmineserver.service.ServerMaintainceService;
import com.camelgames.crossmineserver.world.CrossMineNodeManager;
import com.camelgames.crossmineserver.world.WorldCrossMineEntityManager;
import com.camelgames.doomsdayserver.AbortPolicy;
import com.camelgames.doomsdayserver.TcpIoEventQueueHandler;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.log.BattleStatLogger;
import com.camelgames.doomsdayserver.lua.server.JavaBattleEngineWrapper;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.LoggerClear;
import com.camelgames.tools.Time;

public class Bootstrap {
    static int httpPort = 9643;
    static int tcpPort = 9644;
    static int requestThreadCount = 30;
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
        CrossMineLoggerService.debug("MessagePack Test TCP server started. Listening on port " + port);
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
        CrossMineLoggerService.debug("server started, used " + (Time.nowLong() - startTime) + " ms.");
        started = true;
        onStartServer();
        server.join();
    }

    private static void onStartServer() {
        if (BattleStatLogger.instance != null) {
            BattleStatLogger.instance.start();
        }
    }

    private static void initServer() {
        checkEnums();
        try {
            new LoggerService();
            RequestContext context = RequestContext.newInstance();
            context.begin();
            loadConfig();
            CrossMineService.instance.onBootstrap();
            ServerMaintainceService.instance.onBootstrap();
            WorldCrossMineEntityManager.instance.buildProcessor();
            CrossMineNodeManager.getIntance().load();
            CrossMineMessageService.instance.onBootstrap();
            CrossMineBattleEngineWrapper.getInstance().initLuaStates();
            JavaBattleEngineWrapper.init(ConfigManager.getInstance().getConf());
            CrossMineScheduleEventManager.instance.submitatFixedRate(new CheckMineCountEvent(), 10 * Time.Minute, 3 * Time.Hour);
            context.end();
            context.clear();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(0);
        }
    }

    private static void loadConfig() throws Exception {
        MineOutputConfManager.instance.loadConf("conf/uraniumMine_output.xml");
        MineOpenConfManager.instance.loadConf("conf/uraniumMine_open.xml");
        new ConfigManager().init();
        //        CrossMineGlobalConf.instance.init(Sheet.readSheet("conf/params.xml"));
    }

    private static void checkEnums() {
        IdEnum.check(RPCAction.class);
        IdEnum.check(RPCErrorType.class);
    }

    public static boolean isStarted() {
        return started;
    }
}
