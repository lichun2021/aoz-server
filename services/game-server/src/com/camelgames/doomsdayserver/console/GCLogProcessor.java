package com.camelgames.doomsdayserver.console;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

public class GCLogProcessor {

    private static String basePath; //日志的基础路径
    private static String serverPathPrefix; //服务器目录名的前缀, serverPathPrefix + serverId
    private static String gcFilePrefix; //gc日期的前缀
    private static String summaryPath; //存放summary的csv文件目录
    private static String jarFile; //执行gc分析的jar包文件

    private static void parseOptions(String[] args) {
        Options options = new Options();
        options.addOption("help", "print this message");

        options.addOption(Option.builder("basePath").hasArg().required().argName("path").desc("base path for gc log file").build());
        options.addOption(Option.builder("summaryPath").hasArg().required().argName("path").desc("summary output file path").build());
        options.addOption(Option.builder("s_prefix").hasArg().required().argName("prefix").desc("server path prefix").build());
        options.addOption(Option.builder("g_prefix").hasArg().required().argName("prefix").desc("gc file date prefix").build());
        options.addOption(Option.builder("jarFile").hasArg().required().argName("file").desc("gc viewer jar file").build());

        CommandLineParser parser = new DefaultParser();
        HelpFormatter formatter = new HelpFormatter();
        try {
            CommandLine cmd = parser.parse(options, args);
            if (cmd.hasOption("help")) {
                formatter.printHelp("GCLogProcessor", options);
                System.exit(0);
            } else {
                basePath = cmd.getOptionValue("basePath");
                summaryPath = cmd.getOptionValue("summaryPath");
                serverPathPrefix = cmd.getOptionValue("s_prefix");
                gcFilePrefix = cmd.getOptionValue("g_prefix");
                jarFile = cmd.getOptionValue("jarFile");
            }
        } catch (ParseException e) {
            System.out.println(e.getMessage());
            formatter.printHelp("GCLogProcessor", options);
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        parseOptions(args);
        Date startTime = new Date();
        try {
            List<ServerGCRecord> records = new ArrayList<GCLogProcessor.ServerGCRecord>();
            File gcLogBasePath = new File(basePath);
            for (File serverPath : gcLogBasePath.listFiles()) {
                if (serverPath.isDirectory()) {
                    String serverPathName = serverPath.getName();
                    if (serverPathName.startsWith(serverPathPrefix)) {
                        try {
                            int serverId = Integer.parseInt(serverPathName.substring(serverPathPrefix.length()));
                            ServerGCRecord record = searchGCFileRecord(serverId, serverPath);
                            if (record != null && record.getGcLogFiles().size() > 0) {
                                records.add(record);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }

            if (records.size() == 0) {
                System.out.println("can not find gc files!");
                System.exit(0);
            }
            ExecutorService service = Executors.newFixedThreadPool(4);

            File summaryPathFile = new File(summaryPath, gcFilePrefix);
            summaryPathFile.mkdirs();
            for (ServerGCRecord r : records) {
                service.execute(new ServerGCExecTask(jarFile, r, summaryPathFile));
            }

            service.shutdown();

            service.awaitTermination(30, TimeUnit.MINUTES);
            if (!service.isShutdown()) {
                System.out.println("exec not finished! something wrong!");
                System.exit(1);
            } else {
                createFinalSummary(summaryPathFile);
                Date finishTime = new Date();
                System.out.println("start at " + startTime);
                System.out.println("finish at " + finishTime);
                System.out.println("time cost " + (finishTime.getTime() - startTime.getTime()) + " ms.");
                System.exit(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void createFinalSummary(File summaryPathFile) throws IOException {
        TreeMap<Integer, SummaryRecord> summaryMap = new TreeMap<>();
        for (File f : summaryPathFile.listFiles()) {
            String fileName = f.getName();
            if (fileName.startsWith("summary_") && fileName.endsWith(".csv")) {
                int serverId = 0;
                try {
                    serverId = Integer.parseInt(fileName.substring("summary_".length(), fileName.length() - ".csv".length()));
                } catch (Exception e) {
                    continue;
                }
                SummaryRecord r = new SummaryRecord(serverId);
                r.load(f);
                if (!r.isEmpty()) {
                    summaryMap.put(r.getServerId(), r);
                }
            }
        }

        File finalSummary = new File(summaryPathFile, gcFilePrefix + "combine_summary.csv");
        try (FileWriter fw = new FileWriter(finalSummary)) {
            fw.write(SummaryRecord.toCSVHeadLine() + "\n");
            for (SummaryRecord r : summaryMap.values()) {
                fw.write(r.toCSVDataLine() + "\n");
            }
        }
    }

    private static ServerGCRecord searchGCFileRecord(int serverId, File serverPath) {
        /*
         * key是包含时间的完整前缀，例如  gc-2021-08-19_03-04-51.log.0， 对应的前缀是gc-2021-08-19_03-04-51
         * 
         * 某个更新日可能包含多次重启，需要选一个时间最后的
         */
        TreeMap<String, ServerGCRecord> map = new TreeMap<>(new Comparator<String>() {
            public int compare(String s1, String s2) {
                return -s1.compareTo(s2);
            }
        });

        for (File gcFile : serverPath.listFiles()) {
            if (gcFile.isFile()) {
                String gcFileName = gcFile.getName();
                if (gcFileName.startsWith(gcFilePrefix)) {
                    Pattern pattern = Pattern.compile("[0-9]{2}-[0-9]{2}-[0-9]{2}");
                    Matcher matcher = pattern.matcher(gcFileName.substring(gcFilePrefix.length()));
                    if (matcher.find()) {
                        String gcFileFullPrefix = gcFilePrefix + matcher.group();
                        map.computeIfAbsent(gcFileFullPrefix, k -> new ServerGCRecord(serverId, k)).addGCLogFile(gcFile.getAbsolutePath());
                    }
                }
            }
        }
        if (map.size() > 0) {
            return map.values().iterator().next();
        } else {
            return null;
        }
    }

    public static class SummaryRecord {
        private static List<String> displayColumns = Arrays.asList("throughput", "avgPause", "minPause", "maxPause", "totalHeapAllocMax", "totalTime",
                "pauseCount", "gcPauseCount", "avgGCPause", "gcPause", "fullGcPauseCount", "avgFullGCPause", "fullGCPause");
        private Map<String, String> resultMap = new HashMap<String, String>();
        private int serverId;

        public SummaryRecord(int serverId) {
            this.serverId = serverId;
        }

        public int getServerId() {
            return serverId;
        }

        public boolean isEmpty() {
            return resultMap.isEmpty();
        }

        public static String toCSVHeadLine() {
            StringBuilder sb = new StringBuilder();
            sb.append("server");
            for (String column : displayColumns) {
                sb.append(",").append(column);
            }
            return sb.toString();
        }

        public String toCSVDataLine() {
            StringBuilder sb = new StringBuilder();
            sb.append(serverId);
            for (String column : displayColumns) {
                String value = resultMap.getOrDefault(column, " ");
                sb.append(",").append(value);
            }
            return sb.toString();
        }

        public void load(File f) throws IOException {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "utf-8"))) {
                for (String line = br.readLine(); line != null; line = br.readLine()) {
                    String[] parts = line.split(";");
                    if (parts.length == 3) {
                        String key = parts[0];
                        String value = parts[1];
                        if (displayColumns.contains(key)) {
                            value = value.replace(",", "");
                        }
                        resultMap.put(key, value);
                    }
                }
            }
        }

    }

    private static class ServerGCExecTask implements Runnable {
        private String jarFile;
        private ServerGCRecord r;
        private File outputPath;

        public ServerGCExecTask(String jarFile, ServerGCRecord r, File outputPath) {
            this.jarFile = jarFile;
            this.r = r;
            this.outputPath = outputPath;
        }
        @Override
        public void run() {
            try {
                System.out.println(String.format("start exec server %d", r.getServerId()));
                String cmdLine = String.format("java -jar %s %s %s", jarFile, r.getLogFileNames(), new File(outputPath, "summary_" + r.getServerId() + ".csv"));
                System.out.println(cmdLine);
                Process process = Runtime.getRuntime().exec(cmdLine);
                boolean finished = process.waitFor(5, TimeUnit.MINUTES);
                if (finished) {
                    System.out.println(String.format("finish server %d gc log", r.getServerId()));
                } else {
                    System.out.println(String.format("process server %d gc log, time out!", r.getServerId()));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static class ServerGCRecord {
        int serverId; //服务器id
        String gcFileFullPrefix; //完整的gc日志前缀，包括日期和时间
        TreeSet<String> gcLogFiles = new TreeSet<>(); //本次所有gc日志文件的列表

        public int getServerId() {
            return serverId;
        }

        public TreeSet<String> getGcLogFiles() {
            return gcLogFiles;
        }

        public ServerGCRecord(int serverId, String gcFileFullPrefix) {
            this.serverId = serverId;
            this.gcFileFullPrefix = gcFileFullPrefix;
        }

        @Override
        public String toString() {
            return serverId + "  " + gcFileFullPrefix + "  " + gcLogFiles;
        }

        public String getLogFileNames() {
            StringBuilder sb = new StringBuilder();
            boolean first = true;
            for (String f : gcLogFiles) {
                if (!first) {
                    sb.append(";");
                } else {
                    first = false;
                }
                sb.append(f);
            }
            return sb.toString();
        }

        public void addGCLogFile(String fileName) {
            /**
             * 现在的gc设置是文件满足一定的大小以后会生成新文件,例如
             * 
             * gc-2021-08-19_03-04-51.log.0
             * 
             * gc-2021-08-19_03-04-51.log.1.current
             * 
             * 当进行多次同步的时候，可能把.current文件和满足一定大小以后完整的文件同时同步，所以需要有算法删除重复的
             * 
             */
            if (fileName.endsWith(".current")) {
                String finishFileName = fileName.substring(0, fileName.length() - ".current".length());
                if (!gcLogFiles.contains(finishFileName)) {
                    gcLogFiles.add(fileName);
                }
            } else {
                String currentFileName = fileName + ".current";
                gcLogFiles.remove(currentFileName);
                gcLogFiles.add(fileName);
            }
        }
    }

}
