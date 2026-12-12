package com.camelgames.legendwarserver.log;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.Constants;
import com.camelgames.legendwarserver.Bootstrap;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Sets;

public class LoginLogger extends Thread {

    protected JdbcTemplate logJdbcTemplate;
    String tableName;
    ConcurrentLinkedQueue<String> logQueue = new ConcurrentLinkedQueue<String>();
    public static String create_table_sql = "CREATE TABLE `%s` ( `id` bigint(20) NOT NULL AUTO_INCREMENT,  `user_id` bigint(20) DEFAULT NULL,  `create_time` bigint(20) DEFAULT NULL,  `device_id` varchar(255) DEFAULT NULL,  `device_model` varchar(255) DEFAULT NULL,  `ip` varchar(45) DEFAULT NULL,  `device_trust` varchar(255) DEFAULT NULL, `idfa` varchar(255) DEFAULT NULL, `server_id` int(10) DEFAULT NULL,  PRIMARY KEY (`id`),   KEY `user_id` (`user_id`),  KEY `device_id` (`device_id`(255)),  KEY `server_id` (`server_id`)) ENGINE=MyISAM DEFAULT CHARSET=utf8;";
    
    public static Set<String> existedTables = Sets.newHashSet();

    public LoginLogger() {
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

    public String getLogTableName() {
        return getLogTableName(Time.nowLong());
    }

    public String getLogTableName(long time) {
        return tableName + "_" + new SimpleDateFormat("yyMMdd").format(new Date(time));
    }

    void createLogTable() {
        try {
            if (!Bootstrap.isStarted()) {
                return;
            }
            if (LegendService.instance.isMinBattleServerId()) {
                long now = Time.nowLong();
                for (long time = now; time <= now + Time.Day * 3; time += Time.Day) {
                    String name = this.getLogTableName(time);
                    if (existedTables.contains(name)) {
                        continue;
                    }
                    boolean existed = (Boolean) logJdbcTemplate.query("SHOW TABLES LIKE '" + name + "'", new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            return rs.next();
                        }
                    });
                    if (existed) {
                        existedTables.add(name);
                    } else {
                        String sql = String.format(create_table_sql, name);
                        logJdbcTemplate.execute(sql);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void log(long userId, String deviceId, String deviceModel, String ip, String deviceTrust, String idfa, int serverId) {
        logQueue.add(getLogSql(userId, deviceId, deviceModel, ip, deviceTrust, idfa, serverId));
    }

    String getLogSql(long userId, String deviceId, String deviceModel, String ip, String deviceTrust, String idfa, int serverId) {
        StringBuilder sb = new StringBuilder();
        sb.append("insert into ");
        sb.append(getLogTableName());
        sb.append("(user_id, create_time, device_id, device_model, ip, device_trust, idfa, server_id) values(");
        sb.append(userId).append(",");
        sb.append(Time.nowLong()).append(",");
        if (Strings.isNullOrEmpty(deviceId)) {
            sb.append("null,");
        } else {
            sb.append("'").append(deviceId).append("',");
        }
        if (Strings.isNullOrEmpty(deviceModel)) {
            sb.append("null,");
        } else {
            sb.append("'").append(deviceModel).append("',");
        }
        if (Strings.isNullOrEmpty(ip)) {
            sb.append("null,");
        } else {
            sb.append("'").append(ip).append("',");
        }
        if (Strings.isNullOrEmpty(deviceTrust)) {
            sb.append("null,");
        } else {
            sb.append("'").append(deviceTrust).append("',");
        }
        if (Strings.isNullOrEmpty(idfa)) {
            sb.append("null,");
        } else {
            sb.append("'").append(idfa).append("',");
        }
        sb.append("'").append(serverId).append("')");
        return sb.toString();
    }

    public void run() {
        while (true) {
            try {
                createLogTable();
                while (!logQueue.isEmpty()) {
                    String sql = logQueue.poll();
                    if (sql != null) {
                        logJdbcTemplate.update(sql);
                    }
                }
                Thread.sleep(Constants.dblog_log_interval);
            } catch (Exception e) {
                LoggerService.error("add log error", e);
                logQueue.clear();
            }

        }
    }
}
