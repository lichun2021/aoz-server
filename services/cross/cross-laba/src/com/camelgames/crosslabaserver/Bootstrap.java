package com.camelgames.crosslabaserver;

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
import com.camelgames.crosslabaserver.messagepack.message.AlliBattleMessagePackCodecFactory;
import com.camelgames.crosslabaserver.rpc.RequestContext;
import com.camelgames.crosslabaserver.rpc.TcpRPCHandler;
import com.camelgames.crosslabaserver.schedule.CrossLabaScheduleEventManager;
import com.camelgames.crosslabaserver.schedule.LoadCrossLabaActivityEvent;
import com.camelgames.crosslabaserver.schedule.PrintOnlineServerIdEvent;
import com.camelgames.crosslabaserver.service.LoggerService;
import com.camelgames.crosslabaserver.world.WorldLabaEntity;
import com.camelgames.crosslabaserver.world.WorldLabaEntityManager;
import com.camelgames.doomsdayserver.AbortPolicy;
import com.camelgames.doomsdayserver.TcpIoEventQueueHandler;
import com.camelgames.doomsdayserver.configs.XMLConfigLoader;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.LoggerClear;
import com.camelgames.tools.Time;

public class Bootstrap {
    static int httpPort = 9623;
    static int tcpPort = 9624;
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
        server.join();
    }

    private static void initServer() {
        checkEnums();
        try {
            RequestContext context = RequestContext.newInstance();
            context.begin();
            XMLConfigLoader.loadGlobal();
            WorldLabaEntityManager.instance.buildProcessor(WorldLabaEntity.NoWar);
            CrossLabaScheduleEventManager.instance.submitWithFixedDelay(new PrintOnlineServerIdEvent(), 0, Time.Second * 10);
            CrossLabaScheduleEventManager.instance.submitWithFixedDelay(new LoadCrossLabaActivityEvent(), 0, Time.Second * 30);
            //CrossLabaScheduleEventManager.instance.submitWithFixedDelay(new SynServerIdFromSsoEvent(), 0, Time.Minute * 10);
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
