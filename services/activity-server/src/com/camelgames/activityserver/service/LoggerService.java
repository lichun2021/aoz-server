package com.camelgames.activityserver.service;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.api.RPCError;
import com.camelgames.activityserver.api.BasicContext;
import com.camelgames.activityserver.configs.Constants;
import com.camelgames.activityserver.configs.ErrorConstants;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.log.GlobalLogger;

public class LoggerService {
    private GlobalLogger rpcLog;
    private Logger errorLog = LoggerFactory.getLogger("com.camelgames.InternalLog");
    private Logger debugLog = LoggerFactory.getLogger("com.camelgames.Debug");
    private Logger rpcErrorLog = LoggerFactory.getLogger("com.camelgames.RPCError");

    static private Logger performance = LoggerFactory.getLogger("com.camelgames.framework.performance");

    JdbcTemplate jdbcTemplate;
    static LoggerService instance;
    Map<String, int[]> requestLogConfig = new HashMap<String, int[]>();

    private GlobalLogger rewardLog;
    private GlobalLogger snapShotLog;

    public LoggerService() {
        instance = this;
    }

    public GlobalLogger getRewardLog() {
        return rewardLog;
    }

    public void setRewardLog(GlobalLogger rewardLog) {
        this.rewardLog = rewardLog;
    }

    public GlobalLogger getSnapShotLog() {
        return snapShotLog;
    }

    public void setSnapShotLog(GlobalLogger snapShotLog) {
        this.snapShotLog = snapShotLog;
    }

    public static void performanceLog(String string, Object... params) {
        performance.info(string, params);
    }

    public void init() {
        new WatchLogConfigDog().start();
    }

    public void setRpcLog(GlobalLogger rpcLog) {
        this.rpcLog = rpcLog;
    }

    public static void logRequest() {
        try {
            Map data = getContextData();
            String methodName = (String) data.get("mt");
            if (instance.requestLogConfig.containsKey(methodName) || instance.requestLogConfig.isEmpty()) {
                int[] logConfs = instance.requestLogConfig.get(methodName);
                int priority = logConfs == null || logConfs.length < 2 ? 0 : logConfs[1];
                if (data != null) {
                    data.put("priority", priority);
                    instance.rpcLog.log(data);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Map getContextData() {
        return BasicContext.getRequestLog();
    }

    public static void logError(String string, Object... params) {
        Map data = getContextData();
        data.put("log_error_message", string);
        instance.errorLog.error(JsonUtils.toString(data), params);
    }

    public static void logError(String info, Exception e) {
        Map data = getContextData();
        instance.errorLog.error(JsonUtils.toString(data) + "  " + info, e);
    }

    public static void logError(RPCError error) {
        Map data = getContextData();
        String input = JsonUtils.toString(data);
        instance.rpcErrorLog.info("input (" + input + "), code (" + error.getCode() + ")");
        if (error.getCode() == ErrorConstants.error_need_login) {
            instance.rpcErrorLog.error("error need login, input (" + input + "), code (" + error.getCode() + ")", error);
        }
    }

    public static void debug(String string, Object... params) {
        instance.debugLog.debug(string, params);
    }

    public static void debug(String string) {
        instance.debugLog.debug(string, new Object[] {});
    }

    public static void trace(String string, Object... params) {
        instance.debugLog.trace(string, params);
    }

    public static boolean isTraceEnable() {
        return instance.debugLog.isTraceEnabled();
    }

    class WatchLogConfigDog extends Thread {
        @Override
        public void run() {
            while (true) {
                loadFromFile();
                try {
                    Thread.sleep(15000);
                } catch (InterruptedException e) {
                }

            }
        }

        private boolean loadFromFile() {
            File file = new File("conf" + File.separator + Constants.request_log_config_file_name);
            if (!file.exists()) {
                return false;
            }
            FileInputStream fin = null;
            try {
                Properties properties = new Properties();
                fin = new FileInputStream(file);
                properties.load(fin);
                Set<Entry<Object, Object>> set = properties.entrySet();
                for (Entry<Object, Object> entry : set) {
                    String name = entry.getKey().toString().toLowerCase().trim();
                    String[] masks = entry.getValue().toString().split(",");
                    int[] maskValue = new int[] { Integer.parseInt(masks[0]), masks.length > 1 ? Integer.parseInt(masks[1]) : 0 };
                    LoggerService.this.requestLogConfig.put(name, maskValue);
                }
                return true;
            } catch (Exception e) {
                LoggerService.logError("error :load request log config from " + file.getAbsolutePath(), e);
                return false;
            } finally {
                try {
                    if (fin != null) {
                        fin.close();
                    }
                } catch (Exception e) {
                }

            }

        }
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public static void logSnapShotData(Map data) {
        instance.snapShotLog.log(data);
    }

}
