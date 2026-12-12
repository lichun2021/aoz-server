package com.camelgames.slg.gmtools;

import java.util.Map;

import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.log.DBLogger;

public class RequestDBLogger extends DBLogger {

    public RequestDBLogger() {
        super();
        isDailyLog = false;
    }

    public final static String create_request_table_sql = "CREATE TABLE IF NOT EXISTS `%s` " + "(`id` bigint(20) unsigned NOT NULL AUTO_INCREMENT," + "  `time_stamp` bigint(20) DEFAULT '0',"
            + "  `user_name` char(50) DEFAULT '0'," + "  `method` char(50) DEFAULT NULL," + "  `ip` char(40) DEFAULT '0'," + "  `input` Text DEFAULT NULL,"+ "  `data` Text DEFAULT NULL," + "  `output` Text DEFAULT NULL,"+ "PRIMARY KEY (`id`),  "
             + "KEY `time_stamp` (`time_stamp`),  " + "KEY `user` (`user_name`),  " + "KEY `method` (`method`)) "
            + "ENGINE=MyISAM DEFAULT CHARSET=utf8;";

    @Override
    public Object[] getLogSql(Map data) {
        String input = (String) data.remove("in");
        input = Utf8Tools.getUTF8SafeString(input);
        Long timestamp = (Long) data.remove("ts");
        String userName = (String) data.remove("un");
        String method = (String) data.remove("mt");
        String ip = String.valueOf(data.remove("ip"));
        String output = String.valueOf(data.remove("ou"));
        String otherData = JsonUtils.toString(data);
        return new Object[] { timestamp, userName, method, ip, input != null && input.length() > 8000 ? input.substring(0, 8000) : input, output,otherData };
    }

    @Override
    public String[] getLogColumns() {
        return new String[] { "time_stamp", "user_name", "method", "ip", "input", "output","data" };
    }

    @Override
    public String getLogTableName() {
        return "request_log";
    }

    @Override
    public String getCreateLogTableSQL() {
        return String.format(create_request_table_sql, getLogTableName());
    }
}
