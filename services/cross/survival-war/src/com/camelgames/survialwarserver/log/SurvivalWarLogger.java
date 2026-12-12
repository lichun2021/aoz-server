package com.camelgames.survialwarserver.log;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.Constants;
import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Sets;

public class SurvivalWarLogger extends Thread {

    private Set<String> existsTables = Sets.newHashSet();
    protected JdbcTemplate logJdbcTemplate;
    String tableName;
    ConcurrentLinkedQueue<String> logQueue = new ConcurrentLinkedQueue<String>();
    public static String create_table_sql = "CREATE TABLE `%s` (" + "`id` bigint(20) NOT NULL AUTO_INCREMENT," + "`user_id` bigint(20) DEFAULT NULL," + "`war_id` bigint(20) DEFAULT NULL,"
            + "`alliance_id` bigint(20) DEFAULT NULL," + "`name` varchar(100) DEFAULT NULL," + "`timestamp` bigint(20) DEFAULT NULL," + "`gid` int(11) DEFAULT '0'," + "`level` int(11) DEFAULT '0',"
            + "`count` int(11) DEFAULT '0'," + "`node_id` bigint(20) DEFAULT '0'," + "`value1` varchar(1000) DEFAULT NULL," + "`value2` varchar(1000) DEFAULT NULL,"
            + "`value3` varchar(1000) DEFAULT NULL," + "`value4` varchar(1000) DEFAULT NULL," + "PRIMARY KEY (`id`)," + "KEY `user_id` (`user_id`)," + "KEY `name` (`name`),"
            + "KEY `war_id` (`war_id`)," + "KEY `node_id` (`node_id`)," + "KEY `alliance_id` (`alliance_id`)," + "KEY `gid` (`gid`)" + ") ENGINE=InnoDB DEFAULT CHARSET=utf8;";

    public SurvivalWarLogger() {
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

    public String getLogTableName(long time) {
        SimpleDateFormat dataFormat = new SimpleDateFormat("yyMMdd");
        return tableName + "_" + dataFormat.format(new Date(time));
    }

    void createLogTable() {
        try {
            if (!Bootstrap.isStarted()) {
                return;
            }
            if (existsTables.size() > 1000) {
                existsTables.clear();
            }
            long now = Time.nowLong();
            for (long time = now; time <= now + Time.Day * 3; time += Time.Day) {
                String name = this.getLogTableName(time);
                if (existsTables.contains(name)) {
                    continue;
                }
                boolean existed = (Boolean) logJdbcTemplate.query("SHOW TABLES LIKE '" + name + "'", new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        return rs.next();
                    }
                });
                if (!existed) {
                    String sql = String.format(create_table_sql, name);
                    logJdbcTemplate.execute(sql);
                } else {
                    existsTables.add(name);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void log(String name, long warId, long userId, long allianceId, int gid, int level, int count, long nodeId, String v1, String v2, String v3, String v4) {
        logQueue.add(getLogSql(name, warId, userId, allianceId, gid, level, count, nodeId, v1, v2, v3, v4));
    }

    String getLogSql(String name, long warId, long userId, long allianceId, int gid, int level, int count, long nodeId, String v1, String v2, String v3, String v4) {
        long now = Time.nowLong();
        StringBuilder sb = new StringBuilder();
        sb.append("insert into ");
        sb.append(getLogTableName(now));
        sb.append("(user_id,war_id,alliance_id,name,timestamp,gid,level,count,node_id,value1,value2,value3,value4) values (");
        sb.append(userId).append(",");
        sb.append(warId).append(",");
        sb.append(allianceId).append(",");
        sb.append("'").append(name).append("',");
        sb.append(now).append(",");
        sb.append(gid).append(",");
        sb.append(level).append(",");
        sb.append(count).append(",");
        sb.append(nodeId).append(",");
        if (Strings.isNullOrEmpty(v1)) {
            sb.append("null,");
        } else {
            sb.append("'").append(v1).append("',");
        }
        if (Strings.isNullOrEmpty(v2)) {
            sb.append("null,");
        } else {
            sb.append("'").append(v2).append("',");
        }
        if (Strings.isNullOrEmpty(v3)) {
            sb.append("null,");
        } else {
            sb.append("'").append(v3).append("',");
        }
        if (Strings.isNullOrEmpty(v4)) {
            sb.append("null");
        } else {
            sb.append("'").append(v4).append("'");
        }
        sb.append(")");
        return sb.toString();
    }

    public void run() {
        while (true) {
            try {
                createLogTable();

                List<String> logStrs = new ArrayList<String>();
                while (!logQueue.isEmpty()) {
                    String logItem = logQueue.poll();
                    if (logItem != null) {
                        logStrs.add(logItem);
                    }
                    if (logStrs.size() > 500) {
                        break;
                    }
                }
                if (logStrs.size() > 0) {
                    logJdbcTemplate.batchUpdate(logStrs.toArray(new String[0]));
                }
                if (logQueue.size() > 50000) {
                    LoggerService.error("drop user_info_snap log {}", logQueue.size());
                    logQueue.clear();
                }
                Thread.sleep(Constants.dblog_log_interval);
            } catch (Throwable e) {
                LoggerService.error("add user_info_snap log error", e);
                logQueue.clear();
            }

        }
    }
}
