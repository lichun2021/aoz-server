package com.camelgames.doomsdayserver.idcard;

import com.camelgames.doomsdayserver.idcard.rpc.RequestContext;
import com.camelgames.doomsdayserver.idcard.service.IdCardService;
import com.camelgames.doomsdayserver.idcard.service.LoggerService;
import com.camelgames.doomsdayserver.idcard.service.SystemConfigService;
import com.camelgames.tools.LoggerClear;
import org.apache.log4j.PropertyConfigurator;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.nio.SelectChannelConnector;
import org.eclipse.jetty.util.thread.ExecutorThreadPool;
import org.eclipse.jetty.webapp.WebAppContext;

import java.io.File;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor.AbortPolicy;
import java.util.concurrent.TimeUnit;

public class Bootstrap {
    static int httpPort = 9621;
    static int coreRequestThreadCount = 10;
    static int maxRequestThreadCount = 10;
    static int scheduleThreadCount = 10;
    static ThreadPoolExecutor requestThreadPoolExecuter;
    static long startTime = System.currentTimeMillis();
    public static boolean started = false;

    public static void main(String[] argv) throws Exception {
        System.setProperty("jvm_start_time", String.valueOf(System.currentTimeMillis()));
        File logFile = new File("conf/log4j.properties");
        PropertyConfigurator.configureAndWatch(logFile.getAbsolutePath(), 1000 * 60);
        new LoggerClear().startClear();

        if (argv.length > 0) {
            httpPort = Integer.parseInt(argv[0]);
        }

        if (argv.length > 1) {
            coreRequestThreadCount = Integer.parseInt(argv[1]);
            maxRequestThreadCount = coreRequestThreadCount;
        }

        requestThreadPoolExecuter = new ThreadPoolExecutor(coreRequestThreadCount, maxRequestThreadCount, 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(), new AbortPolicy());

        startWebServer(httpPort);
    }

    public static ThreadPoolExecutor getThreadPool() {
        return requestThreadPoolExecuter;
    }

    private static void startWebServer(int port) throws Exception {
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
        RequestContext context = RequestContext.newInstance();
        context.begin();
        context.end();
        context.clear();
        SystemConfigService.instance.onBootstrap();
        LoggerService.debug("server started, used " + (Time.nowLong() - startTime) + " ms.");
        started = true;
        server.join();
    }

    private static void initServer() {
        IdCardService.instance.start();
    }
    
    public static boolean isStarted() {
        return started;
    }

    public static int getMaxRequestThreadCount() {
        return maxRequestThreadCount;
    }

    public static int getScheduleThreadCount() {
        return scheduleThreadCount;
    }
}
