package com.camelgames.doomsdayserver.log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;

public class EntryObjectStatLogger extends Thread {
    protected JdbcTemplate logJdbcTemplate;
    String tableName;
    LinkedBlockingQueue<EntryObjectStatItem> logQueue = new LinkedBlockingQueue<EntryObjectStatLogger.EntryObjectStatItem>();
    long currentDate;

    public static String create_table_sql = "CREATE TABLE IF NOT EXISTS `%s` (  `id` int(11) NOT NULL AUTO_INCREMENT, `context_name` varchar(200) DEFAULT NULL,  `finish_time` bigint(20) DEFAULT NULL,   `total_count` int(11) DEFAULT NULL,  `user_count` int(11) DEFAULT NULL,  `t` bigint(20) DEFAULT NULL,  PRIMARY KEY (`id`)) ENGINE=InnoDB DEFAULT CHARSET=utf8;";

    public static String drop_table_sql = "drop table if exists `%s`;";

    public static EntryObjectStatLogger instance;

    public EntryObjectStatLogger() {
        instance = this;
    }

    public JdbcTemplate getLogJdbcTemplate() {
        return logJdbcTemplate;
    }

    public void setLogJdbcTemplate(JdbcTemplate logJdbcTemplate) {
        this.logJdbcTemplate = logJdbcTemplate;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getLogTableName(long timeNow) {
        SimpleDateFormat dataFormat = new SimpleDateFormat("yyMMdd");
        return tableName + "_" + dataFormat.format(new Date(timeNow));
    }

    void createLogTable(long timeNow) {
        try {
            String sql = String.format(create_table_sql, getLogTableName(timeNow));
            logJdbcTemplate.execute(sql);
            currentDate = System.currentTimeMillis();

            sql = String.format(drop_table_sql, getLogTableName(timeNow - 60 * Time.Day));
            logJdbcTemplate.execute(sql);

        } catch (Exception e) {
            LoggerService.error("create table {} error", getLogTableName(timeNow), e);
        }
    }

    public void log(String contextName, long finishTime, long t, int totalCount, int userCount) {
        EntryObjectStatItem item = new EntryObjectStatItem();
        item.contextName = contextName;
        item.finishTime = finishTime;
        item.t = t;
        item.totalCount = totalCount;
        item.userCount = userCount;
        this.logQueue.add(item);
    }

    @Override
    public void run() {
        while (true) {
            try {
                List<String> logStrs = new ArrayList<String>();
                long timeNow = Time.nowLong();
                if (ServerUtility.getDateDiff(currentDate, timeNow) != 0) {
                    createLogTable(timeNow);
                }
                
                while (!logQueue.isEmpty()) {
                    EntryObjectStatItem logItem = logQueue.poll();
                    if (logItem != null) {
                        logStrs.add(getInsertData(logItem));
                    }
                    if (logStrs.size() > 100) {
                        break;
                    }
                }
                if (logStrs.size() > 0) {
                    String sql = String.format(
                            "INSERT INTO %s (`context_name`, `finish_time`, `total_count`, `user_count`, `t`) VALUES %s ;",
                            getLogTableName(timeNow), StringUtils.join(logStrs, ","));
                    logJdbcTemplate.execute(sql);
                }
                if (logQueue.size() > 50000) {
                    LoggerService.error("drop cross message time logger {}", logQueue.size());
                    logQueue.clear();
                }
                Thread.sleep(Constants.dblog_log_interval);
            } catch (Throwable e) {
                LoggerService.error("add cross message time logger error", e);
                logQueue.clear();
            }
        }

    }

    private String getInsertData(EntryObjectStatItem logItem) {
        return String.format("('%s',%d,%d,%d,%d)", logItem.contextName, logItem.finishTime, logItem.totalCount, logItem.userCount, logItem.t);
    }

    public static class EntryObjectStatItem {
        private long finishTime;
        private String contextName;
        private long t;
        private int totalCount;
        private int userCount;
    }
}
