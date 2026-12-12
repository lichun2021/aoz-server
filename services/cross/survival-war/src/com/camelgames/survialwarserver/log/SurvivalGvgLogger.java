package com.camelgames.survialwarserver.log;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.log.GvgItem;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.ServerUtility;

public class SurvivalGvgLogger extends Thread {

    protected JdbcTemplate logJdbcTemplate;
    protected long currentDate;
    protected String tableName;
    protected ConcurrentLinkedQueue<GvgItem> logQueue = new ConcurrentLinkedQueue<GvgItem>();
    public static String create_table_sql = "CREATE TABLE `%s` (" + "`id` bigint(20) NOT NULL AUTO_INCREMENT," + "`timestamp` bigint(20) DEFAULT NULL," + "`date_id` int(11) DEFAULT '0',"
            + "`war_type` int(11) DEFAULT NULL," + "`war_id` bigint(20) DEFAULT NULL," + "`user_id` bigint(20) DEFAULT NULL," + "`alli_id` bigint(20) DEFAULT NULL," + "`city_lv` int(11) DEFAULT NULL,"
            + "`pay_amount` bigint(20) DEFAULT NULL," + "`server_id` int(11) DEFAULT NULL," + "`join_positive` int(11) DEFAULT NULL," + "`start_march` int(11) DEFAULT NULL,"
            + "`attack` int(11) DEFAULT NULL," + "`defense` int(11) DEFAULT NULL," + "`score` bigint(20) DEFAULT NULL," + "`sol_gid` int(11) DEFAULT NULL," + "`sol_death` int(11) DEFAULT NULL,"
            + "`sol_wound` int(11) DEFAULT NULL," + "`sol_kill` int(11) DEFAULT NULL," + "PRIMARY KEY (`id`)," + "KEY `date_id` (`date_id`)," + "KEY `war_type` (`war_type`),"
            + "KEY `war_id` (`war_id`)," + "KEY `user_id` (`user_id`)," + "KEY `alli_id` (`alli_id`)," + "KEY `city_lv` (`city_lv`)," + "KEY `sol_gid` (`sol_gid`)"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8;";

    public SurvivalGvgLogger() {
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
        SimpleDateFormat dataFormat = new SimpleDateFormat("yyMMdd");
        return tableName + "_" + dataFormat.format(new Date());
    }

    void createLogTable() {
        try {
            boolean existed = (Boolean) logJdbcTemplate.query("SHOW TABLES LIKE '" + getLogTableName() + "'", new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    return rs.next();
                }
            });
            if (!existed) {
                String sql = String.format(create_table_sql, getLogTableName());
                logJdbcTemplate.execute(sql);
            }
            currentDate = System.currentTimeMillis();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void log(GvgItem logItem) {
        logQueue.add(logItem);
    }

    public void run() {
        while (true) {
            try {
                List<String> logStrs = new ArrayList<String>();
                while (!logQueue.isEmpty()) {
                    GvgItem logItem = logQueue.poll();
                    if (logItem != null) {
                        if (ServerUtility.getDateDiff(currentDate, System.currentTimeMillis()) != 0) {
                            createLogTable();
                        }
                        logStrs.add(logItem.getSql(getLogTableName()));
                    }
                    if (logStrs.size() > 1000) {
                        break;
                    }
                }
                if (logStrs.size() > 0) {
                    logJdbcTemplate.batchUpdate(logStrs.toArray(new String[0]));
                }
                if (logQueue.size() > 50000) {
                    LoggerService.error("drop gvg log {}", logQueue.size());
                    logQueue.clear();
                }
                Thread.sleep(Constants.dblog_log_interval);
            } catch (Throwable e) {
                LoggerService.error("add gvg log error", e);
                logQueue.clear();
            }
        }
    }

}
