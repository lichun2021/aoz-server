package com.camelgames.doomsdayserver.payment.service;

import com.camelgames.doomsdayserver.payment.bean.SystemConf;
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

    JdbcDBTool dbTool;
    private ConcurrentHashMap<String, SystemConf> cacheMap = new ConcurrentHashMap<String, SystemConf>();

    public void init() {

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

    public boolean isOpenGooglePayConsume() {
        return getInt("google_pay_consume_v2") > 0;
    }

}
