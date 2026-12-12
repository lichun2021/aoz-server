package com.camelgames.doomsdayserver.log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;

public class CrossMessageTimeLogger extends Thread {
    protected JdbcTemplate logJdbcTemplate;
    String tableName = null;
    LinkedBlockingQueue<CrossMessageTimeItem> logQueue = new LinkedBlockingQueue<CrossMessageTimeLogger.CrossMessageTimeItem>();
    long currentDate;

    public static String create_table_sql = "CREATE TABLE IF NOT EXISTS `%s` (  `id` bigint(20) NOT NULL AUTO_INCREMENT,  `user_id` bigint(20) DEFAULT NULL, " +
            " `action_name` varchar(100) DEFAULT NULL,  `action_id` int(11) DEFAULT NULL,  `message_size` int(11) DEFAULT NULL,    `message_time` bigint(20) DEFAULT NULL,  `total_delay` int(11) DEFAULT NULL,  `local_delay` int(11) DEFAULT NULL, `log_data` longtext,   PRIMARY KEY (`id`),  KEY `user` (`user_id`)) ENGINE=InnoDB DEFAULT CHARSET=utf8;";

    public static CrossMessageTimeLogger instance;

    public CrossMessageTimeLogger() {
        instance = this;
        start();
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
        } catch (Exception e) {
            LoggerService.error("create table {} error", getLogTableName(timeNow), e);
        }
    }

    public void log(long userId, int actionId, int messageSize, long messageTime, int totalDelay, int localDelay, String logData) {
        CrossMessageTimeItem item = new CrossMessageTimeItem();
        item.userId = userId;
        item.actionId = actionId;
        item.messageSize = messageSize;
        item.messageTime = messageTime;
        item.totalDelay = totalDelay;
        item.localDelay = localDelay;
        item.logData = logData.replaceAll("'", "''"); //这个主要是防止拼insert导致的语法错误
        this.logQueue.add(item);
    }

    @Override
    public void run() {
        while (true) {
            try {
                if (!Bootstrap.isStarted() || this.tableName == null) {
                    Thread.sleep(5000);
                    continue;
                }
                List<String> logStrs = new ArrayList<String>();
                long timeNow = Time.nowLong();
                if (ServerUtility.getDateDiff(currentDate, timeNow) != 0) {
                    createLogTable(timeNow);
                }
                
                while (!logQueue.isEmpty()) {
                    
                    CrossMessageTimeItem logItem = logQueue.poll();
                    if (logItem != null) {
                        logStrs.add(getInsertData(logItem));
                    }
                    if (logStrs.size() > 100) {
                        break;
                    }
                }
                if (logStrs.size() > 0) {
                    String sql = "INSERT INTO " + getLogTableName(timeNow)
                            + " (`user_id`, `action_name`, `action_id`, `message_size`, `message_time`, `total_delay`, `local_delay`, `log_data`) VALUES "
                            + StringUtils.join(logStrs, ",") + ";";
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

    private String getInsertData(CrossMessageTimeItem logItem) {
        RPCAction action = RPCAction.tryGet(logItem.actionId);
        String actionName = action != null ? action.toString() : "";
        return "(" + logItem.userId + "," + "'" + actionName + "'," + logItem.actionId + "," + logItem.messageSize + "," + logItem.messageTime + ","
                + logItem.totalDelay + "," + logItem.localDelay + ",'" + logItem.logData + "')";
    }

    public static class CrossMessageTimeItem {
        private long userId;
        private int actionId;
        private int messageSize;
        private long messageTime;
        private int totalDelay;
        private int localDelay;
        private String logData = "";
    }
}
