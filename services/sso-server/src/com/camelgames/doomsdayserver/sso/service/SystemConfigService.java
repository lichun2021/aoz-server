package com.camelgames.doomsdayserver.sso.service;

import com.camelgames.doomsdayserver.sso.bean.SystemConf;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ServerUtility;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class SystemConfigService {
    public static SystemConfigService instance;
    private static String mantain_time_key = "mantain_time";
    JdbcDBTool dbTool;
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    public final static long lookupPeriod = 60 * 1000;

    private ConcurrentHashMap<String, SystemConf> cacheMap = new ConcurrentHashMap<String, SystemConf>();

    public SystemConfigService() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public void onBootstrap() {
        this.reloadConfig();
        executor.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                reloadConfig();
            }
        }, lookupPeriod, lookupPeriod, TimeUnit.MILLISECONDS);
    }

    public void reloadConfig() {
        ConcurrentHashMap<String, SystemConf> m = new ConcurrentHashMap<String, SystemConf>();
        dbTool.getJdbcTemplate().query("select * from system_config", new Object[]{}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    SystemConf result = new SystemConf();
                    result.setName(rs.getString("name"));
                    result.setValue(rs.getString("value"));
                    if (StringUtils.isEmpty(result.getName())) {
                        LoggerService.error("find system_config with no name!", new RuntimeException());
                    } else if (m.containsKey(result.getName())) {
                        LoggerService.error("find duplicate system_config name!name=" + result.getName(), new RuntimeException());
                    } else {
                        m.put(result.getName(), result);
                    }
                }
                return null;
            }
        });
        LoggerService.debug("reload system config success!");
        this.cacheMap = m;
    }

    public SystemConf getSystemConfigWithCache(String name) {
        return this.cacheMap.get(name);
    }

    public SystemConf getSystemConfig(String name) {
        SystemConf result = (SystemConf) dbTool.getJdbcTemplate().query("select * from system_config where name=?", new Object[] { name }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                SystemConf result = null;
                while (rs.next()) {
                    result = new SystemConf();
                    result.setName(rs.getString("name"));
                    result.setValue(rs.getString("value"));
                }
                return result;
            }
        });
        return result;
    }

    public int getMaintainTime() {
        return getInt(mantain_time_key);
    }

    public int getTaiqiMaintainTime() {
        return getInt("taiqi_mantain_time");
    }

    public int getMaintenanceShieldTime() {
        return getInt("shield_duration");
    }

    public int getMaintenanceShieldUpdateTime() {
        return getInt("shield_update_time");
    }

    public int getIpTotalUserLimit() {
        int limit = getInt("ip_total_limit");
        if (limit == 0) {
            return 50;
        } else {
            return limit;
        }
    }

    public boolean isCheckBundleDownload(int bundleType) {
        return getInt("check_bundle_download_" + bundleType) > 0;
    }

    public int getIpDayUserLimit() {
        int limit = getInt("ip_day_limit");
        if (limit == 0) {
            return 10;
        } else {
            return limit;
        }
    }

    public String getProxyCountry() {
        String value = getString("proxy_country");
        if (StringUtils.isEmpty(value)) {
            return "CN";
        } else {
            return value;
        }
    }

    public String getIpAccountLimit() {
        String value = getString("ip_account_limit");
        if (StringUtils.isEmpty(value)) {
            return "106.37.184.46";
        } else {
            return value;
        }
    }

    public int getInt(String key) {
        SystemConf conf = this.getSystemConfig(key);
        try {
            if (conf == null) {
                return 0;
            } else {
                return Integer.parseInt(conf.getValue());
            }
        } catch (Exception e) {
            LoggerService.error("get {} conf error value={}", key, conf.getValue());
            return 0;
        }
    }

    public String getString(String key) {
        SystemConf conf = this.getSystemConfig(key);
        try {
            if (conf == null) {
                return null;
            } else {
                return conf.getValue();
            }
        } catch (Exception e) {
            LoggerService.error("get {} conf error value={}", key, conf.getValue());
            return null;
        }
    }
    public boolean isOpenIdCardCheck() {
        return getInt("idcard_check") == 1;
    }
    
    public int getBundleSize(int serverId) {
        SystemConf conf = this.getSystemConfig(serverId != 0 ? "bundle_size" : "audit_bundle_size");
        return conf == null ? 0 : Integer.parseInt(conf.getValue());
    }

    public boolean getUserNewVerRes(int serverId) {
        SystemConf conf = this.getSystemConfig("user_new_ver_res");
        try {
            return conf == null ? true : Boolean.parseBoolean(conf.getValue());
        } catch (Exception e) {
            return true;
        }
    }

    public boolean getUserOpenLog(int serverId, long userId) {
        SystemConf conf = this.getSystemConfig("open_log_server");
        try {
            if (conf != null && serverId == Integer.parseInt(conf.getValue())) {
                return true;
            }
        } catch (Exception e) {
        }
        conf = this.getSystemConfig("open_log_users");
        try {
            if (conf == null || StringUtils.isEmpty(conf.getValue())) {
                return false;
            }
            return ServerUtility.splitAsLongList(conf.getValue(), ",").contains(userId);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isSkad() {
        String str = SystemConfigService.instance.getString("skad");
        if (!StringUtils.isEmpty(str)) {
            return Integer.parseInt(str) == 1;
        }
        return false; //aoz这边默认默认情况下用false
    }

    public boolean isAtt() {
        String str = SystemConfigService.instance.getString("att");
        if (!StringUtils.isEmpty(str)) {
            return Integer.parseInt(str) == 1;
        }
        return false; //aoz这边默认默认情况下用false
    }

    public boolean isOpenNosmobe() {
        SystemConf conf = this.getSystemConfigWithCache("open_nosmobe");
        return conf != null && Integer.parseInt(conf.getValue()) == 0; // 默认打开 客户端的逻辑是false是打开
    }

    public boolean isCleanLuaTable() {
        SystemConf conf = this.getSystemConfigWithCache("clean_lua_table");
        return conf != null && Integer.parseInt(conf.getValue()) == 1; // 默认关闭
    }

    public boolean isCleanLuaTableServer(int server) {
        SystemConf conf = this.getSystemConfigWithCache("clean_lua_table_server");
        if (conf != null) {
            String value = conf.getValue();
            if (StringUtils.isNotEmpty(value)) {
                for (String s : value.split(",")) {
                    if (Integer.valueOf(s) == server) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public String getBindPhoneUrl() {
        return getString("bind_phone_url");
    }

    public boolean isEncGetServerList(Long userId, int serverId) {
        boolean isEnc = false;
        if (userId != null) {
            isEnc = SystemConfigService.instance.isEncUser(userId);
        }
        if (userId == null || !isEnc) {
            isEnc = SystemConfigService.instance.isEncAll();
        }
        if (!isEnc) {
            isEnc = SystemConfigService.instance.isEncServer(serverId);
        }
        return isEnc;
    }

    private boolean isEncUser(long userId) {
        SystemConf conf = this.getSystemConfigWithCache("is_enc_user_1000");
        if (conf != null && StringUtils.isNotBlank(conf.getValue())) {
            Set<Long> userIds = Arrays.stream(conf.getValue().split(",")).map(Long::parseLong).collect(Collectors.toSet());
            return userIds.contains(userId);
        }
        return false;
    }

    private boolean isEncAll() {
        SystemConf conf = this.getSystemConfigWithCache("is_enc_all_1000");
        return conf != null && Integer.parseInt(conf.getValue()) == 1;
    }

    private boolean isEncServer(int serverId) {
        SystemConf conf = this.getSystemConfigWithCache("is_enc_server_1000");
        if (conf != null && StringUtils.isNotBlank(conf.getValue())) {
            Set<Integer> serverIds = Arrays.stream(conf.getValue().split(",")).map(Integer::parseInt).collect(Collectors.toSet());
            return serverIds.contains(serverId);
        }
        return false;
    }

    public boolean isAdvanceDMA() {
        SystemConf conf = this.getSystemConfigWithCache("advance_dma");
        return conf != null && Integer.parseInt(conf.getValue()) == 1; // 默认关闭
    }
    
}
