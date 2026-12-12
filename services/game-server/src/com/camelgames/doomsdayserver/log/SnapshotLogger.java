package com.camelgames.doomsdayserver.log;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.bean.UserData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserDataService;
import com.camelgames.tools.ServerUtility;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class SnapshotLogger extends Thread {

    protected JdbcTemplate logJdbcTemplate;
    long currentDate;
    String tableName;
    private static long logInterval = 6 * 3600 * 1000;
    private Map<Long, Long> logDataTime = new ConcurrentHashMap<Long, Long>();// 直接使用语言能够查到的Maping
    ConcurrentLinkedQueue<LogItem> logQueue = new ConcurrentLinkedQueue<LogItem>();
    public static String create_table_sql = "CREATE TABLE IF NOT EXISTS `%s` (" + "  `id` bigint(20) NOT NULL AUTO_INCREMENT," + "  `user_id` bigint(20) " +
            "DEFAULT NULL," + "  `timestamp` bigint(20) DEFAULT NULL,"
            + "  `data` LONGTEXT DEFAULT NULL," + "  PRIMARY KEY (`id`)," + "  KEY `user_id` (`user_id`)," + "  KEY `timestamp` (`timestamp`)" + ") ENGINE=MyISAM DEFAULT CHARSET=utf8;";

    public SnapshotLogger() {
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

    public String getNextDayTableName(){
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
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void log(Long userId) {
        try {
            UserData userData = UserDataService.instance.exportData(userId);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(byteArrayOutputStream);
            out.writeObject(userData);
            out.close();
            BASE64Encoder encoder = new BASE64Encoder();
            String dataStr = encoder.encode(byteArrayOutputStream.toByteArray());
            if (dataStr != null) {
                LogItem item = new LogItem();
                item.userId = userId;
                item.params = new HashMap();
                item.params.put("data", dataStr);
                logQueue.add(item);
                logDataTime.put(userId, System.currentTimeMillis());
            }
        } catch (Exception e) {
            LoggerService.error("log snapshot getuserData error,userid=" + userId, e);
        }
    }

    String getLogSql(LogItem item) {
        try {

            StringBuilder sb = new StringBuilder();
            sb.append("insert into ");
            sb.append(getLogTableName());
            sb.append("(user_id, timestamp, data) values(");
            sb.append(item.userId).append(",");
            sb.append(System.currentTimeMillis()).append(",");
            sb.append("'").append(item.params.get("data")).append("')");

            return sb.toString();

        } catch (Exception e) {
            LoggerService.error("log snapshot getuserData error,userid=" + item.id, e);
        }
        return null;
    }

    public void run() {
        while (true) {
            try {
                while (!logQueue.isEmpty()) {
                    LogItem item = logQueue.poll();
                    if (item != null) {
                        if (ServerUtility.getDateDiff(currentDate, System.currentTimeMillis()) != 0) {
                            createLogTable(getLogTableName(), true);
                            createLogTable(getNextDayTableName(), false);
                        }
                        String sqls = getLogSql(item);
                        if (sqls != null) {
                            logJdbcTemplate.update(sqls);
                        }
                    }
                }
                Thread.sleep(Constants.dblog_log_interval);
            } catch (Exception e) {
                LoggerService.error("add log error", e);
                logQueue.clear();
            }

        }
    }

    public UserData getUserSnapshot(final Long userId, Date date) {
        try {
            SimpleDateFormat dataFormat = new SimpleDateFormat("MMdd");
            String ctableName = tableName + "_" + dataFormat.format(date);
            String data = (String) logJdbcTemplate.query("select * from " + ctableName + " where user_id=? and timestamp<=?  order by timestamp desc limit 1", new Object[] { userId, date.getTime() },
                    new ResultSetExtractor() {

                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            if (rs.next()) {
                                try {
                                    String data = rs.getString("data");
                                    return data;
                                } catch (Exception e) {
                                    LoggerService.error("db get snapshot data failed, usreId=" + userId, e);
                                }
                            }
                            return null;
                        }
                    });
            if (data != null) {
                BASE64Decoder decoder = new BASE64Decoder();
                byte[] userDataBytes = decoder.decodeBuffer(data);
                ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(userDataBytes);
                ObjectInputStream out = new ObjectInputStream(byteArrayInputStream);
                UserData userData = (UserData) out.readObject();
                return userData;
            }
        } catch (Exception e) {
            LoggerService.error("get user snashot error, userId =" + userId + " date = " + date, e);
        }
        return null;
    }

    private long getCurrentDayLastLogTime(long userId) {
        if (ServerUtility.getDateDiff(currentDate, System.currentTimeMillis()) != 0) {
            createLogTable(getLogTableName(), true);
            createLogTable(getNextDayTableName(), false);
            return 0;
        }
        long logTime = (Long) logJdbcTemplate.query("select max(timestamp) as timestamp from " + getLogTableName() + " where user_id=? ", new Object[] { userId }, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getLong("timestamp");
                }
                return 0;
            }
        });
        return logTime;
    }

    public boolean isCanLog(long userId) {
        if (logDataTime.containsKey(userId)) {
            return System.currentTimeMillis() - logDataTime.get(userId) >= logInterval;
        } else {
            long logTime = getCurrentDayLastLogTime(userId);
            logDataTime.put(userId, logTime);
            return System.currentTimeMillis() - logTime >= logInterval;
        }

    }

    public List<LogItem> getUserSnapshots(final Long userId, Date date) {
        SimpleDateFormat dataFormat = new SimpleDateFormat("MMdd");
        String ctableName = tableName + "_" + dataFormat.format(date);
        @SuppressWarnings("unchecked")
        List<LogItem> data = (List<LogItem>) logJdbcTemplate.query("select * from " + ctableName + " where user_id=? and timestamp<=? ", new Object[] { userId, date.getTime() },
                new ResultSetExtractor() {

                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<LogItem> rList = new ArrayList<LogItem>();
                        while (rs.next()) {
                            LogItem itme = new LogItem();
                            itme.userId = rs.getLong("user_id");
                            itme.timestamp = rs.getLong("timestamp");
                            itme.name = rs.getString("data");
                            rList.add(itme);
                        }
                        return rList;
                    }
                });

        return data;
    }
}
