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

public class ScheduleEventTimeLogger extends Thread {
    protected JdbcTemplate logJdbcTemplate;
    String tableName;
    LinkedBlockingQueue<ScheduleEventTimeItem> logQueue = new LinkedBlockingQueue<ScheduleEventTimeLogger.ScheduleEventTimeItem>();
    long currentDate;

    public static String create_table_sql = "CREATE TABLE IF NOT EXISTS `%s` (  `id` bigint(20) NOT NULL AUTO_INCREMENT,  `class_name` varchar(1000) DEFAULT NULL,  `event_id` varchar(1000) DEFAULT NULL,  `expect_start_time` bigint(20) DEFAULT NULL,  `real_start_time` bigint(20) DEFAULT NULL,  `exec_start_time` bigint(20) DEFAULT NULL,  `exec_finish_time` bigint(20) DEFAULT NULL,  `commit_finish_time` bigint(20) DEFAULT NULL,  `exec_success` tinyint(4) DEFAULT NULL,`exec_count` int(11) DEFAULT NULL, `lock_time` int(11) DEFAULT '0', `battle_time` int(11) DEFAULT '0',PRIMARY KEY (`id`),  KEY `class_name` (`class_name`(255))) ENGINE=InnoDB DEFAULT CHARSET=utf8;";

    //临时用的sql,更新一次以后就可以去掉了
    public static String alter_table_sql = "ALTER TABLE `%s` ADD COLUMN `lock_time` INT NULL DEFAULT 0 AFTER `exec_count`,ADD COLUMN `battle_time` INT NULL DEFAULT 0 AFTER `lock_time`;";

    public static String drop_table_sql = "drop table if exists `%s`;";

    public static ScheduleEventTimeLogger instance;

    public ScheduleEventTimeLogger() {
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
            try {
                logJdbcTemplate.execute(String.format(alter_table_sql, getLogTableName(timeNow))); //切换时候用的改变表结构语句，用一次就可以干掉了
            } catch (Exception ee) {

            }
            currentDate = System.currentTimeMillis();
            sql = String.format(drop_table_sql, getLogTableName(timeNow - 30 * Time.Day));
            logJdbcTemplate.execute(sql);
        } catch (Exception e) {
            LoggerService.error("create table {} error", getLogTableName(timeNow), e);
        }
    }

    public void log(String className, String eventId, long expectStartTime, long realStartTime, long execStartTime, long execFinishTime, long commitFinishTime,
            boolean success, int execCount, long lockTime, long battleTime) {
        ScheduleEventTimeItem item = new ScheduleEventTimeItem();
        item.className = className;
        item.eventId = eventId;
        item.expectStartTime = expectStartTime;
        item.realStartTime = realStartTime;
        item.execStartTime = execStartTime;
        item.execFinishTime = execFinishTime;
        item.commitFinishTime = commitFinishTime;
        item.success = success;
        item.execCount = execCount;
        item.lockTime += lockTime;
        item.battleTime += battleTime;
        this.logQueue.add(item);
    }

    @Override
    public void run() {
        while (true) {
            try {
                if (true) {
                    List<String> logStrs = new ArrayList<String>();
                    long timeNow = Time.nowLong();
                    if (ServerUtility.getDateDiff(currentDate, timeNow) != 0) {
                        createLogTable(timeNow);
                    }
                    
                    while (!logQueue.isEmpty()) {

                        ScheduleEventTimeItem logItem = logQueue.poll();
                        if (logItem != null) {
                            logStrs.add(getInsertData(logItem));
                        }
                        if (logStrs.size() > 100) {
                            break;
                        }
                    }
                    if (logStrs.size() > 0) {
                        String sql = "INSERT INTO " + getLogTableName(timeNow)
                                + " (`class_name`, `event_id`, `expect_start_time`, `real_start_time`, `exec_start_time`, `exec_finish_time`, `commit_finish_time`, `exec_success`, `exec_count`,`lock_time`,`battle_time`) VALUES "
                                + StringUtils.join(logStrs, ",") + ";";
                        logJdbcTemplate.execute(sql);
                    }
                    if (logQueue.size() > 50000) {
                        LoggerService.error("drop schedule event time logger {}", logQueue.size());
                        logQueue.clear();
                    }
                }
                Thread.sleep(Constants.dblog_log_interval);
            } catch (Throwable e) {
                LoggerService.error("add schedule event time logger error", e);
                logQueue.clear();
            }
        }

    }

    private String getInsertData(ScheduleEventTimeItem logItem) {
        return "('" + logItem.className + "','" + (logItem.eventId == null ? "" : logItem.eventId) + "'," + logItem.expectStartTime + ","
                + logItem.realStartTime + "," + logItem.execStartTime + ","
                + logItem.execFinishTime + "," + logItem.commitFinishTime + "," + (logItem.success ? 1 : 0) + "," + logItem.execCount + "," + logItem.lockTime
                + "," + logItem.battleTime + ")";
    }

    public static class ScheduleEventTimeItem {
        private String className;
        private String eventId;
        private long expectStartTime; //event期望执行时间 
        private long realStartTime; //event实际开始时间
        private long execStartTime; //event 的exec方法开始时间(相当于完成事务初始化时间)
        private long execFinishTime; //event 的exec方法完成的时间
        private long commitFinishTime; //event 最后事务提交完成的时间
        private boolean success; //event 是否执行成功
        private int execCount; //event 对象执行的次数，这个主要用来区分定时执行的event
        private long lockTime; //锁消耗的时间
        private long battleTime; //战斗消耗的时间
    }
}
