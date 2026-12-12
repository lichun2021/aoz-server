package com.camelgames.doomsdayserver.log;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.tools.ServerUtility;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class RewardLogger extends Thread {

    protected JdbcTemplate logJdbcTemplate;
    long currentDate;
    String tableName;
    ConcurrentLinkedQueue<LogItem> logQueue = new ConcurrentLinkedQueue<LogItem>();
    public static String create_table_sql = "CREATE TABLE IF NOT EXISTS `%s` (" + "`id` bigint(20) NOT NULL AUTO_INCREMENT," + "`log_id` bigint(20) DEFAULT " +
            "NULL," + "`name` varchar(100) DEFAULT NULL,"
            + "`user_id` bigint(20) DEFAULT NULL," + "`timestamp` bigint(20) DEFAULT NULL," + "`gid` int(11) DEFAULT '0'," + "`level` int(11) DEFAULT '0'," + "`count` int(11) DEFAULT '0',"
            + "`request_type` tinyint(1) NOT NULL DEFAULT '0',"
            + "`value1` varchar(1000) DEFAULT NULL," + "`value2` varchar(1000) DEFAULT NULL," + "`value3` varchar(1000) DEFAULT NULL,"
            + "`value4` varchar(1000) DEFAULT NULL," + "PRIMARY KEY (`id`),"
            + "KEY `user_id` (`user_id`)," + "KEY `log_id` (`log_id`)," + "KEY `name` (`name`)," + "KEY `gid` (`gid`)," + "KEY `request_type` (`request_type`)"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8;";

    public RewardLogger() {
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

    public String getLogTableName(long currentTime) {
        SimpleDateFormat dataFormat = new SimpleDateFormat("yyMMdd");
        return tableName + "_" + dataFormat.format(new Date(currentTime));
    }

    public String getNextDayLogTableName(long currentTime) {
        return getLogTableName(currentTime + TimeUnit.DAYS.toMillis(1));
    }

    @Deprecated
    public String getLogTableTestName(long currentTime) {
        return getLogTableName(currentTime) + "_test";
    }

    @Deprecated
    public String getNextDayLogTableTestName(long currentTime) {
        return getNextDayLogTableName(currentTime) + "_test";
    }


    void createLogTable(String tableName, boolean isRefreshCurrentDate) {
        try {
            String sql = String.format(create_table_sql, tableName);
            logJdbcTemplate.execute(sql);

            if(isRefreshCurrentDate) {
                currentDate = System.currentTimeMillis();
            }
        } catch (Exception e) {
            LoggerService.error("create table {} happened error", tableName, e);
        }
    }

    void checkNewColumns(String tableName) {
        String sql = String.format("show columns from %s like 'request_type';", tableName);
        LoggerService.debug("checkNewColumns sql :" + sql);
        boolean hasColumns = (Boolean) logJdbcTemplate.query(sql, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                return rs.next();
            }
        });
        LoggerService.debug("checkNewColumns hasColumns : " + hasColumns);
        if (!hasColumns) {
            sql = String.format("ALTER TABLE %s " +
                    "ADD COLUMN `request_type` TINYINT(1) NULL DEFAULT 0 AFTER `count`, " +
                    "ADD INDEX `request_type` (`request_type` ASC);", tableName);
            LoggerService.debug("checkNewColumns alter table : " + sql);
            logJdbcTemplate.execute(sql);
        }
    }

    public void log(LogItem logItem) {
        logQueue.add(logItem);
    }

    String[] getLogSql(LogItem item, String tableName) {
        List<String> sqls = new ArrayList<String>();
        if (item.rewards != null) {
            for (Entry<Long, List<RewardLog>> entry : item.rewards.entrySet()) {
                List<RewardLog> rewards = entry.getValue();

                for (RewardLog rewardLog : rewards) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("insert into ");
                    sb.append(tableName);
                    sb.append(" (log_id, name, user_id, timestamp, gid, level, count, request_type");
                    boolean hasParams = (item.rewardExts != null && item.rewardExts.size() > 0) || rewardLog.params.length > 0;
                    if (hasParams) {
                        sb.append(",");
                        int len = rewardLog.params.length;
                        if (item.rewardExts != null && item.rewardExts.size() > 0) {
                            len += item.rewardExts.size();
                        }
                        len = Math.min(4, len);
                        for (int i = 1; i <= len; i++) {
                            sb.append("value" + i);
                            if (i < len) {
                                sb.append(",");
                            }
                        }
                    }
                    sb.append(") value(" + item.id + ",'" + (rewardLog.logName == null ? item.name : rewardLog.logName) + "'," + rewardLog.userId + "," + item.timestamp + ","
                            + rewardLog.reward.getId() + "," + rewardLog.reward.getLevel() + "," + rewardLog.reward.getCount() + "," + rewardLog.requestType);

                    if (hasParams) {
                        List<String> params = new ArrayList<String>(Arrays.asList(rewardLog.params));
                        if (item.rewardExts != null) {
                            params.addAll(item.rewardExts.values());
                        }
                        int i = 0;
                        for (Object value : params) {
                            if (i == 4) {
                                break;
                            }
                            if (value == null) {
                                sb.append("," + StringUtils.substring(String.valueOf(value), 0, 100));
                            } else {
                                sb.append(",'" + StringUtils.substring(String.valueOf(value), 0, 100) + "'");
                            }
                            i++;
                        }
                    }
                    sb.append(")");
                    sqls.add(sb.toString());
                }

            }
        }
        return sqls.toArray(new String[0]);

    }

    private List<String> getLogValues(LogItem item) {
        List<String> sqlValues = new ArrayList<String>();
        if (item.rewards != null) {
            for (Entry<Long, List<RewardLog>> entry : item.rewards.entrySet()) {
                List<RewardLog> rewards = entry.getValue();
                for (RewardLog rewardLog : rewards) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(" (" + item.id + ",'" + (rewardLog.logName == null ? item.name : rewardLog.logName) + "'," + rewardLog.userId + "," + item.timestamp + ","
                            + rewardLog.reward.getId() + "," + rewardLog.reward.getLevel() + "," + rewardLog.reward.getCount() + "," + rewardLog.requestType);

                    List<String> params = new ArrayList<>();
                    if (rewardLog.params != null && rewardLog.params.length > 0) {
                        params.addAll(Arrays.asList(rewardLog.params));
                    }
                    if (item.rewardExts != null) {
                        params.addAll(item.rewardExts.values());
                    }
                    while (params.size() < 4) {
                        params.add(null);
                    }

                    int i = 0;
                    for (String value: params) {
                        if (i == 4) {
                            break;
                        }
                        if (value == null) {
                            sb.append("," + StringUtils.substring(String.valueOf(value), 0, 100));
                        } else {
                            sb.append(",'" + StringUtils.substring(String.valueOf(value), 0, 100) + "'");
                        }
                        i++;
                    }
                    sb.append(")");
                    sqlValues.add(sb.toString());
                }
            }
        }
        return sqlValues;
    }

    private String[] createCombineSql(List<String> logValues, String tableName) {
        List<String> combineSqlList = new ArrayList<>();
        int batchSize = 20;
        for (int startIndex = 0; startIndex < logValues.size(); startIndex += batchSize) {
            int endIndex = Math.min(logValues.size(), startIndex + batchSize);
            StringBuilder sb = new StringBuilder();
            sb.append("insert into ");
            sb.append(tableName);
            sb.append(" (log_id, name, user_id, timestamp, gid, level, count, request_type, value1, value2, value3, value4) values ");
            sb.append(logValues.subList(startIndex, endIndex).stream().collect(Collectors.joining(",")));
            sb.append(";");
            combineSqlList.add(sb.toString());
        }
        return combineSqlList.toArray(new String[0]);
    }

    public void run() {
        while (true) {
            try {
                if (!Bootstrap.isStarted()) {
                    Thread.sleep(1000);
                    continue;
                }
                List<String> logStrs = new ArrayList<String>();
                List<String> logValues = new ArrayList<>(); //给合并sql使用的字段
                boolean combineMode = SystemConfigService.instance.isRewardLogCombineMode(); //需要在一次处理的时候确定是否使用combine模式，避免处理中切换带来的数据混乱和丢失
                long currentTime = System.currentTimeMillis();
                String tableName = getLogTableName(currentTime);
                while (!logQueue.isEmpty()) {
                    LogItem logItem = logQueue.poll();
                    if (logItem != null) {
                        if (ServerUtility.getDateDiff(currentDate, currentTime) != 0) {
                            createLogTable(getLogTableName(currentTime), true);
                            createLogTable(getNextDayLogTableName(currentTime),false);
                            checkNewColumns(getLogTableName(currentTime));
                        }
                        if (combineMode) {
                            logValues.addAll(getLogValues(logItem));
                        } else {
                            String[] sqls = getLogSql(logItem, tableName);
                            for (String str : sqls) {
                                logStrs.add(str);
                            }
                        }
                    }
                    if (logStrs.size() > 500) {
                        break;
                    }
                }
                if (combineMode) {
                    if (logValues.size() > 0) {
                        logJdbcTemplate.batchUpdate(createCombineSql(logValues, tableName));
                    }
                } else {
                    if (logStrs.size() > 0) {
                        LoggerService.debug("Reward Logger Batch " + logStrs.size());
                        logJdbcTemplate.batchUpdate(logStrs.toArray(new String[0]));
                    }
                }
                if (logQueue.size() > 50000) {
                    LoggerService.error("drop reward log {}", logQueue.size());
                    logQueue.clear();
                }
                Thread.sleep(Constants.dblog_log_interval);
            } catch (Throwable e) {
                LoggerService.error("add reward log error", e);
                logQueue.clear();
            }

        }
    }
}
