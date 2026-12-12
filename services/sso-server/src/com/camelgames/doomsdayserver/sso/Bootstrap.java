package com.camelgames.doomsdayserver.sso;

import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.doomsdayserver.sso.service.SystemConfigService;
import com.camelgames.tools.LoggerClear;
import org.apache.log4j.PropertyConfigurator;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.nio.SelectChannelConnector;
import org.eclipse.jetty.util.thread.ExecutorThreadPool;
import org.eclipse.jetty.webapp.WebAppContext;
import org.springframework.web.context.WebApplicationContext;

import java.io.File;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor.AbortPolicy;
import java.util.concurrent.TimeUnit;

public class Bootstrap {
    static int httpPort = 9621;
    /**
     * 下面这两个参数控制Jetty的线程池大小，需要特别注意的是对于当前版本的Jetty，有可能会出现卡死的情况
     * 
     * 具体的原因是Jetty会在线程池里面运行一些特殊的任务(Accept/Select),这些任务的数量和CPU有关系
     * 
     * 当机器CPU比较多但是线程池线程数比较小的时候，会导致没有多余线程去处理http请求的数据，造成卡死
     * 
     */
    static int coreRequestThreadCount = 20;
    static int maxRequestThreadCount = 20;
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

        Object contextObject = webapp.getServletContext().getAttribute(WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE);
        if (contextObject != null && (contextObject instanceof java.lang.Exception || contextObject instanceof java.lang.Error)) {
            LoggerService.error("server started failed! find some exception!" + contextObject.toString());
            System.exit(1);
        }

        SystemConfigService.instance.onBootstrap();

        LoggerService.debug("server started, used " + (Time.nowLong() - startTime) + " ms.");
        started = true;
        server.join();
    }

    public static boolean isStarted() {
        return started;
    }

    public static int getMaxRequestThreadCount() {
        return maxRequestThreadCount;
    }
}
