package com.camelgames.doomsdayserver;

import java.io.File;
import java.io.FileFilter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BattleEngineCompareBatchHelper {

    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.out.println("Usage:   java -classpath XXXX com.camelgames.doomsdayserver.BattleEngineCompareBatchHelper <search path> <process count> !");
            return;
        }

        String basePath = args[0];
        int processCount = Integer.parseInt(args[1]);
        long[] size = new long[processCount];
        int[] fileCount = new int[processCount];
        List<File>[] queueList = new List[processCount];
        for (int i = 0; i < processCount; ++i) {
            size[i] = 0;
            queueList[i] = new ArrayList<File>();
            fileCount[i] = 0;
        }
        
        File [] pathList = new File(basePath).listFiles(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory();
            }
        });

        for (File f : pathList) {
            long s = getFilesTotalSize(f);
            int cc = getFilesCount(f);
            assignProcess(f, s, size, cc, fileCount, queueList);
        }
        printResult(size, fileCount, queueList);
    }

    public static int getFilesCount(File path) {
        File[] files = path.listFiles(new FileFilter() {

            @Override
            public boolean accept(File f) {
                return !f.isDirectory() && f.getAbsolutePath().endsWith(".request");
            }
        });
        return files.length;
    }

    public static long getFilesTotalSize(File path) {
        File[] files = path.listFiles(new FileFilter() {

            @Override
            public boolean accept(File f) {
                return !f.isDirectory() && f.getAbsolutePath().endsWith(".request");
            }
        });
        long totalSize = 0;
        for (File f : files) {
            totalSize += f.length();
        }
        return totalSize;
    }

    public static void assignProcess(File f, long fileSize, long[] sizeList, int count, int[] fileCount, List<File>[] queueList) {
        int minIndex = 0;
        for (int i = 1; i < sizeList.length; ++i) {
            if (sizeList[i] < sizeList[minIndex]) {
                minIndex = i;
            }
        }
        queueList[minIndex].add(f);
        sizeList[minIndex] += fileSize;
        fileCount[minIndex] += count;
    }

    public static void printResult(long[] sizeList, int[] fileCount, List<File>[] queueList) throws IOException {
        String javaCmd = "java -Dcom.mchange.v2.log.MLog=com.mchange.v2.log.jdk14logging.Jdk14MLog -Xms512m -Xmx1000m -XX:+HeapDumpOnOutOfMemoryError  -XX:HeapDumpPath=logs/ -XX:-OmitStackTraceInFastThrow -XX:-UseCodeCacheFlushing -XX:ReservedCodeCacheSize=512M -XX:+PrintCodeCache  -Xloggc:logs/gc-%t.log -XX:+UseGCLogFileRotation -XX:NumberOfGCLogFiles=10 -XX:GCLogFileSize=10240k -XX:+PrintGCDetails -XX:+PrintGCDateStamps -XX:+PrintGCCause  -classpath \"classes:conf:lib/wxpay-sdk-0.0.3.jar:lib/doomsday.jar:lib/doomsday-framework.jar:lib/xalan-2.6.0.jar:lib/activation-1.1.jar:lib/antlr-2.7.5H3.jar:lib/asm-1.5.3.jar:lib/c3p0-0.9.5.2.jar:lib/mchange-commons-java-0.2.11.jar:lib/cglib-2.1_2.jar:lib/commons-beanutils-1.8.0.jar:lib/commons-codec-1.5.jar:lib/commons-collections-3.2.1.jar:lib/commons-io-20030203.000550.jar:lib/commons-lang-2.5.jar:lib/commons-logging-1.1.1.jar:lib/commons-pool-20030825.183949.jar:lib/dom4j-1.6.1.jar:lib/:lib/ezmorph-1.0.6.jar:lib/freemarker-2.3.9.jar:lib/hibernate-3.1rc2.jar:lib/httpasyncclient-4.0-alpha3.jar:lib/httpclient-4.1.1.jar:lib/httpcore-4.2-alpha2.jar:lib/httpcore-nio-4.2-alpha2.jar:lib/jdom-1.2.jar:lib/jedis-2.0.0.jar:lib/jettison-1.3.jar:lib/jetty-continuation-8.0.0.v20110901.jar:lib/jetty-http-8.0.0.v20110901.jar:lib/jetty-io-8.0.0.v20110901.jar:lib/jetty-security-8.0.0.v20110901.jar:lib/jetty-server-8.0.0.v20110901.jar:lib/jetty-servlet-8.0.0.v20110901.jar:lib/jetty-util-8.0.0.v20110901.jar:lib/jetty-webapp-8.0.0.v20110901.jar:lib/jetty-xml-8.0.0.v20110901.jar:lib/fastjson-1.2.6.jar:lib/json-lib-2.4-jdk15.jar:lib/jta-1.1.jar:lib/log4j-1.2.16.jar:lib/mail-1.4.jar:lib/mongo-java-driver-2.7.3.jar:lib/mysql-connector-java-5.1.17.jar:lib/netty-3.2.0.Final.jar:lib/protobuf-java-2.4.1.jar:lib/protobuf-java-format-1.2.jar:lib/servlet-api-3.0.20100224.jar:lib/slf4j-api-1.6.2.jar:lib/slf4j-log4j12-1.6.2.jar:lib/smsapi-1.2.jar:lib/spring-2.5.6.jar:lib/spymemcached-2.7.3.jar:lib/stax-api-1.0.1.jar:lib/xmemcached-1.3.5.jar:lib/xmlpull-1.1.3.4a.jar:lib/mina-core-2.0.9.jar:lib/msgpack-0.6.6.jar:lib/javassist-3.16.1-GA.jar:lib/luajava-1.1.jar:lib/guava-18.0.jar:lib/fastjson-1.2.6.jar:lib/microsoft-translator-java-api-0.6.2.jar:lib/google-api-translate-java-0.97.jar:lib/bcprov-jdk16-1.46.jar:lib/javapns-jdk16-2.2.1.jar:lib/jaxen-1.1.1.jar:lib/jackson-annotations-2.7.0.jar:lib/jackson-core-2.7.4.jar:lib/geoip2-2.8.0-rc1.jar:lib/maxmind-db-1.2.1.jar:lib/jackson-databind-2.7.4.jar:lib/cage-1.0.jar:lib/alipay-sdk-java20170110170748.jar:lib/javapns-jdk16-2.4.0.jar:lib/JavaPNS_2.2.jar:lib/springloaded-1.2.3.jar:lib/okhttp-2.7.5.jar:lib/okio-1.6.0.jar:lib/aws-java-sdk-core-1.11.245.jar:lib/aws-java-sdk-kinesis-1.11.245.jar\"  com.camelgames.doomsdayserver.BattleEngineCompareFile";
        FileWriter controlFw = new FileWriter("compare_all.sh");
        for (int i = 0; i < sizeList.length; ++i) {
            String shName = "compareProcess" + i + ".sh";
            FileWriter fw = new FileWriter(shName);
            for (File f : queueList[i]) {
                fw.write(javaCmd + " " + f.getAbsolutePath() + " " + f.getName() + ".txt\n");
            }
            fw.close();
            controlFw.write("sh " + shName + " &\n");
            controlFw.write("sleep 1\n");
        }
        controlFw.close();
        
    }

}
