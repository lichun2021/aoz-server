package com.camelgames.activityserver;

import java.io.File;

import org.apache.log4j.PropertyConfigurator;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.nio.SelectChannelConnector;
import org.eclipse.jetty.util.thread.ExecutorThreadPool;
import org.eclipse.jetty.webapp.WebAppContext;

public class Bootstrap {
    int port = 8080;
    int threadNum = 50;

    public static void main(String[] argv) throws Exception {
        Bootstrap server = new Bootstrap();
        if (argv.length > 0) {
            server.port = Integer.parseInt(argv[0]);
        }
        if (argv.length > 1) {
            server.threadNum = Integer.parseInt(argv[1]);
        }
        File logFile = new File("conf/log4j.properties");
        PropertyConfigurator.configureAndWatch(logFile.getAbsolutePath(), 1000 * 60);
        server.startWebServer();
    }

    private void startWebServer() throws Exception {
        Server server = new Server();
        SelectChannelConnector connector = new SelectChannelConnector();
        connector.setPort(port);
        connector.setSoLingerTime(0);
        server.setThreadPool(new ExecutorThreadPool(threadNum, threadNum, Long.MAX_VALUE));
        server.setConnectors(new Connector[] { connector });
        WebAppContext webapp = new WebAppContext();
        webapp.setContextPath("/");
        webapp.setWar("./web");
        webapp.setClassLoader(Thread.currentThread().getContextClassLoader());
        server.setHandler(webapp);
        server.start();
        server.join();
    }
}
