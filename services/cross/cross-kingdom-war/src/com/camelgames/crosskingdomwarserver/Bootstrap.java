package com.camelgames.crosskingdomwarserver;

import com.camelgames.crosskingdomwarserver.activity.ActivityConfManager;
import com.camelgames.crosskingdomwarserver.activity.CatchFishActivityCrossManager;
import com.camelgames.crosskingdomwarserver.alliancebounty.AllianceBountyMatchService;
import com.camelgames.crosskingdomwarserver.giveflower.GiveFlowerActivityService;
import com.camelgames.crosskingdomwarserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.crosskingdomwarserver.messagepack.messages.AlliBattleMessagePackCodecFactory;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.rpc.TcpRPCHandler;
import com.camelgames.crosskingdomwarserver.schedule.LoadActivityEvent;
import com.camelgames.crosskingdomwarserver.schedule.PrintOnlineServerIdEvent;
import com.camelgames.crosskingdomwarserver.schedule.ReloadGameServerUrlEvent;
import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomWarService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.crosskingdomwarserver.spacewar.schedule.SpaceWarMatchEvent;
import com.camelgames.crosskingdomwarserver.supercarnival.SuperCarnivalIndependentMatchService;
import com.camelgames.crosskingdomwarserver.supercycle.SuperCycleWarService;
import com.camelgames.crosskingdomwarserver.world.WorldEntityManager;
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
    static int httpPort = 10021;
    static int tcpPort = 10022;
    static int requestThreadCount = 10;
    static int scheduleThreadCount = 10;
    static int translateThreadCount = 5;
    static long startTime = System.currentTimeMillis();
    private static boolean started = false;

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
        webapp.setWar("./web");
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
        try {
            RequestContext context = RequestContext.newInstance();
            context.begin();

            WorldEntityManager.instance.onBootstrap();

            CrossKingdomWarService.instance.onBootstrap();
            //            CombineRealmService.instance.onBootstrap();
            SuperCycleWarService.instance.onBootstrap();
            SuperCarnivalIndependentMatchService.instance.onBootstrap();
            AllianceBountyMatchService.instnace.onBootstrap();
            GroupPurchasingService.instance.onBootstrap();
            ActivityConfManager.instance.onBootstrap();

            CatchFishActivityCrossManager.instance.onBootstrap();
            GiveFlowerActivityService.instance.onBootstrap();
            ScheduleEventManager.instance.submitWithFixedDelay(new LoadActivityEvent(), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submit(new ReloadGameServerUrlEvent(Time.Minute * 1));
            ScheduleEventManager.instance.submit(new PrintOnlineServerIdEvent());
            ScheduleEventManager.instance.submit(new SpaceWarMatchEvent());

            context.end();
            context.clear();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(0);
        }
    }

    public static boolean isStarted() {
        return started;
    }

}
