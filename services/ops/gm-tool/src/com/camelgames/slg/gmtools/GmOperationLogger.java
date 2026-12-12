package com.camelgames.slg.gmtools;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.api.RPCToken;
import com.camelgames.tools.JsonUtils;

public class GmOperationLogger {
    public static class GmLogConfig {
        public String method;
        public String color;
        public String desc;
        public boolean needOutput;
    }

    public static GmOperationLogger instance;

    RequestDBLogger requestDbLog;
    List<String> requestBlackList = new ArrayList<String>();
    Map<String, GmLogConfig> configs = new HashMap<String, GmLogConfig>();
    JdbcTemplate jdbcTemplate;
    ScheduledExecutorService s = Executors.newSingleThreadScheduledExecutor();

    public GmOperationLogger() {
        instance = this;
        s.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                configs = (Map<String, GmLogConfig>) jdbcTemplate.query("select * from gm_log_config", new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        Map<String, GmLogConfig> newConfigs = new HashMap<String, GmLogConfig>();
                        while (rs.next()) {
                            GmLogConfig item = new GmLogConfig();
                            item.method = rs.getString("method");
                            item.desc = rs.getString("desc");
                            item.color = rs.getString("color");
                            item.needOutput = rs.getInt("need_output") == 1;
                            newConfigs.put(item.method, item);
                        }
                        return newConfigs;
                    }
                });
            }

        }, 1, 15, TimeUnit.SECONDS);
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public RequestDBLogger getRequestDbLog() {
        return requestDbLog;
    }

    public void setRequestDbLog(RequestDBLogger requestDbLog) {
        this.requestDbLog = requestDbLog;
    }

    public List<String> getRequestBlackList() {
        return requestBlackList;
    }

    public void setRequestBlackList(List<String> requestBlackList) {
        this.requestBlackList = requestBlackList;
    }

    public void log(RequestContext context, String outputString) {
        if (context != null) {
            context.getRequestParameters().put("password", "");//gmtool操作log保存时，不保存密码信息
            context.getRequestParameters().put("old_password", "");
            RPCToken token = context.getToken();
            if (token != null) {
                Map data = new HashMap();
                String method = context.getRpcMethod().getName();
                data.put("ts", System.currentTimeMillis());
                data.put("un", token.getProperty("user_name"));
                data.put("mt", context.getRpcMethod().getName());
                data.put("ip", context.getIp());
                String inputStr = JsonUtils.toString(context.getRequestParameters());
                data.put("in", inputStr);
                GmLogConfig config = configs.get(method);
                if (config != null && config.needOutput) {
                    data.put("ou", outputString);
                }
                data.putAll(context.getLogData());
                requestDbLog.log(data);
            }
        }
    }

    public List<Map> getGmLogList(long startTime, long endTime, int maxCount,String user,String ope) {
        String sql ="select * from request_log where time_stamp>? and time_stamp<? ";
        if(!StringUtils.isEmpty(user)){
            sql =sql + " and user_name like '%"+user+"%' ";
        }
        if(!StringUtils.isEmpty(ope)){
            sql =sql + " and method like '%"+ope+"%' ";
        }
        sql =sql+ " limit ?";
        List<Map> list = (List<Map>) jdbcTemplate.query(sql, new Object[] { startTime, endTime, maxCount },
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        List<Map> list = new ArrayList<Map>();
                        while (rs.next()) {
                            long timeStamp = rs.getLong("time_stamp");
                            SimpleDateFormat format = new SimpleDateFormat("yyyy.MM.dd HH:mm:ss");
                            String timeStr = format.format(new Date(timeStamp));
                            String userName = rs.getString("user_name");
                            String method = rs.getString("method");
                            String ip = rs.getString("ip");
                            String input = rs.getString("input");
                            String output = rs.getString("output");
                            Map data = new HashMap();
                            GmLogConfig config = configs.get(method);
                            data.put("time", timeStr);
                            if (config == null) {
                                data.put("method", method);
                                data.put("color", 0xffffff);
                            } else {
                                data.put("method", configs.get(method).desc);
                                data.put("color", configs.get(method).color);
                            }
                            data.put("output", output);
                            data.put("user", userName);
                            data.put("ip", ip);
                            data.put("input", input);
                            data.put("data", rs.getString("data"));
                            list.add(data);
                        }
                        return list;
                    }

                });
        return list;
    }
}
