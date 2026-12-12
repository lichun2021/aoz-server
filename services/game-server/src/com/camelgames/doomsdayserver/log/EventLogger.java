package com.camelgames.doomsdayserver.log;

import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.ServerUtility;

public class EventLogger extends Thread {

    protected JdbcTemplate logJdbcTemplate;
    long currentDate;
    String tableName;
    ConcurrentLinkedQueue<LogItem> logQueue = new ConcurrentLinkedQueue<LogItem>();
    public static String create_table_sql = "CREATE TABLE IF NOT EXISTS `%s` (" + "  `id` bigint(20) NOT NULL ," + "  `user_id` bigint(20) DEFAULT NULL," +
            "  `timestamp` bigint(20) DEFAULT NULL,"
            + "  `time` int(11) DEFAULT NULL," + "  `name` varchar(100) DEFAULT NULL," + "  `value1` varchar(500) DEFAULT NULL," + "  `value2` varchar(500) DEFAULT NULL,"
            + "  `value3` varchar(500) DEFAULT NULL," + "  `value4` varchar(500) DEFAULT NULL," + "  `value5` varchar(500) DEFAULT NULL," + "  `value6` varchar(500) DEFAULT NULL,"
            + "  `value7` varchar(500) DEFAULT NULL," + "  `value8` varchar(500) DEFAULT NULL," + "  `value9` varchar(500) DEFAULT NULL," + "  `value10` varchar(500) DEFAULT NULL,"
            + "  PRIMARY KEY (`id`)," + "  KEY `user_id` (`user_id`)," + "  KEY `timestamp` (`timestamp`)" + ") ENGINE=Innodb DEFAULT CHARSET=utf8mb4;";
    RewardLogger rewardLogger;
    long currentId;

    public EventLogger() {
        start();
    }

    public JdbcTemplate getLogJdbcTemplate() {
        return logJdbcTemplate;
    }

    public void setLogJdbcTemplate(JdbcTemplate logJdbcTemplate) {
        this.logJdbcTemplate = logJdbcTemplate;
    }

    public RewardLogger getRewardLogger() {
        return rewardLogger;
    }

    public void setRewardLogger(RewardLogger rewardLogger) {
        this.rewardLogger = rewardLogger;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getLogTableName() {
        LocalDate nowDay = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyMMdd");
        return tableName + "_" + nowDay.format(formatter);
    }

    public String getNextDayLogTableName() {
        LocalDate nowDay = LocalDate.now();
        LocalDate nextDay = nowDay.plusDays(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyMMdd");
        return tableName + "_" + nextDay.format(formatter);
    }

    void createLogTable(String tableName, boolean isRefreshCurrentDate) {
        try {
            String sql = String.format(create_table_sql, tableName);
            logJdbcTemplate.execute(sql);
            if(isRefreshCurrentDate) {
                currentDate = System.currentTimeMillis();
                currentId = logJdbcTemplate.queryForLong("select max(id) from " + tableName);
            }
        } catch (Exception e) {
            LoggerService.error("create table {} error", tableName, e);
        }
    }

    public void log(LogItem logItem) {
        logQueue.add(logItem);
    }

    String getLogSql(LogItem item) {
        item.id = ++currentId;

        StringBuilder sb = new StringBuilder();
        sb.append("insert into ");
        sb.append(getLogTableName());
        sb.append("(id, user_id, timestamp, time, name");
        if (item.params != null) {
            sb.append(",");
            int len = Math.min(10, item.params.size());
            for (int i = 1; i <= len; i++) {
                sb.append("value" + i);
                if (i < len) {
                    sb.append(",");
                }
            }
        }
        sb.append(") value(" + item.id + "," + item.userId + "," + item.timestamp + "," + item.time + ",'" + item.name + "'");

        if (item.params != null && !item.params.isEmpty()) {
            int i = 0;
            for (Object value : item.params.values()) {
                if (i == 10) {
                    break;
                }
                if (value == null) {
                    sb.append("," + StringUtils.substring(String.valueOf(value), 0, 100));
                } else {
                    if (value instanceof String) {
                        try {
                            value = URLEncoder.encode((String) value, "utf8");
                        } catch (Exception e) {
                        }
                    }
                    sb.append(",'" + toSqlValidString(String.valueOf(value)) + "'");
                }
                i++;
            }
        }
        sb.append(")");
        return sb.toString();
    }

    private static String toSqlValidString(String s) {
        s = StringUtils.substring(s.replace("'", " ").replace("(", " ").replace(")", " "),0,500);
        while (s.length() > 0 && s.charAt(s.length() - 1) == '\\') {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    @Override
    public void run() {
        while (true) {
            try {
                List<String> logStrs = new ArrayList<String>();
                while (!logQueue.isEmpty()) {
                    LogItem logItem = logQueue.poll();
                    if (logItem != null) {
                        if (ServerUtility.getDateDiff(currentDate, System.currentTimeMillis()) != 0) {
                            createLogTable(getLogTableName(),true);
                            createLogTable(getNextDayLogTableName(), false);
                        }
                        String sql = getLogSql(logItem);
                        if(!"lwEnterWildMap".equals(logItem.name) && !"ewEnterWildMap".equals(logItem.name)) {
                        	logStrs.add(sql);
                        }

                        if (logItem.rewards != null && logItem.rewards.size() > 0) {
                            rewardLogger.log(logItem);
                        }
                        if (logStrs.size() > 500) {
                            break;
                        }
                    }
                }
                if (logStrs.size() > 0) {
                    LoggerService.debug("Event " + tableName + " Logger Batch " + logStrs.size());
                    logJdbcTemplate.batchUpdate(logStrs.toArray(new String[0]));
                }
                if (logQueue.size() > 50000) {
                    LoggerService.error("drop request log {}", logQueue.size());
                    logQueue.clear();
                }
                Thread.sleep(Constants.dblog_log_interval);
            } catch (Throwable e) {
                LoggerService.error("add event log error", e);
                logQueue.clear();
            }

        }
    }
}
