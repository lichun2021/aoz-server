package com.camelgames.doomsdayserver.idcard.service;

import com.camelgames.doomsdayserver.idcard.bean.SystemConf;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SystemConfigService {

    public static SystemConfigService instance;
    public static String shield_tiem_key = "shield_tiem";
    public static String shield_last_update_time_key = "shield_last_update_time";
    JdbcDBTool dbTool;

    public void init() {

    }

    private ConcurrentHashMap<String, SystemConf> cacheMap = new ConcurrentHashMap<String, SystemConf>();

    public void onBootstrap() {
        this.reloadConfig();
        Executors.newSingleThreadScheduledExecutor().scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    LoggerService.debug("payment system config reload start");
                    reloadConfig();
                    LoggerService.debug("payment system config reload finished");
                } catch (Throwable e) {
                    LoggerService.error("payment system config reload error", new RuntimeException(e));
                }
            }
        }, 2 * Time.Minute, 2 * Time.Minute, TimeUnit.MILLISECONDS);
    }

    public void reloadConfig() {
        List<SystemConf> configs = (List<SystemConf>) dbTool.getJdbcTemplate().query("select * from system_config", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<SystemConf> res = new ArrayList<>();
                while (rs.next()) {
                    SystemConf result = new SystemConf();
                    result.setName(rs.getString("name"));
                    result.setValue(rs.getString("value"));
                    res.add(result);
                }
                return res;
            }
        });
        ConcurrentHashMap<String, SystemConf> m = new ConcurrentHashMap<String, SystemConf>();
        for (SystemConf conf: configs) {
            if (StringUtils.isEmpty(conf.getName())) {
                LoggerService.error("find system_config with no name!", new RuntimeException());
            } else if (m.containsKey(conf.getName())) {
                LoggerService.error("find duplicate system_config name!name=" + conf.getName(), new RuntimeException());
            } else {
                m.put(conf.getName(), conf);
            }
        }
        LoggerService.debug("reload system config success!");
        this.cacheMap = m;
    }

    public SystemConfigService() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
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

    public int getInt(String key) {
        SystemConf conf = this.getSystemConfigWithCache(key);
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

    public SystemConf getSystemConfigWithCache(String name) {
        return this.cacheMap.get(name);
    }

    public String getString(String key) {
        SystemConf conf = this.getSystemConfigWithCache(key);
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
    
    /**
     * 0:不使用京东万象和阿里云,默认通过
     * 
     * 1:只用京东万象
     * 
     * 2:只用阿里云
     * 
     * 3:先京东万象,后阿里云
     * 
     * 4:先阿里云,后京东万象
     */
    public int getIdcardCheck() {
        return getInt("idcard_check");
    }

    /**
     *
     * @return
     */
    public int getIdNumberCheckInterval() {
        int interval = getInt("id_num_interval");
        return  interval > 0 ? interval : 30;
    }

    /**
     * 身份信息第三方库查询结果缓存时间
     * @return
     */
    public int getCheckCacheTime() {
        int interval = getInt("cache_time");
        return interval > 0 ? interval : 30 * 60;
    }

    public boolean isOpenCacheCheck() {
        return getInt("cache_check") == 1;
    }

}
