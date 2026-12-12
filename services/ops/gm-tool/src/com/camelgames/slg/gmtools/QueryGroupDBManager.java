package com.camelgames.slg.gmtools;

import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.slg.gmtools.bean.configs.workingservers.DbConnectConfig;
import com.mchange.v2.c3p0.ComboPooledDataSource;

public class QueryGroupDBManager {

    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    Map<String, ComboPooledDataSource> dataSources = new ConcurrentHashMap<String, ComboPooledDataSource>();
    Map<String, JdbcTemplate> jdbcTemplates = new ConcurrentHashMap<String, JdbcTemplate>();
    Map<String, Long> dataSourceLifeTime = new ConcurrentHashMap<String, Long>();
    long timeout = 3600 * 1000 * 24;
    public static QueryGroupDBManager instance;
 
    public QueryGroupDBManager() {
        instance = this;
        executor.scheduleWithFixedDelay(new Runnable() {

            @Override
            public void run() {
                try {
                    checkKeepAlive();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        }, 1000, 60000, TimeUnit.MILLISECONDS);
    }

    public void checkKeepAlive() {
        ArrayList<String> keys = new ArrayList(dataSourceLifeTime.keySet());
        for (String key : keys) {
            long life = System.currentTimeMillis() - dataSourceLifeTime.get(key);
            if (life > timeout) {
                removeDataSource(key);
            }
        }
    }

    private void removeDataSource(String key) {
        ComboPooledDataSource dataSource = dataSources.get(key);
        if (dataSource != null) {
            dataSource.close();
            dataSources.remove(key);
            jdbcTemplates.remove(key);
            dataSourceLifeTime.remove(key);
        }
    }

    public JdbcTemplate getJdbcTemplate(DbConnectConfig dbConfig) throws Exception {
        String key = dbConfig.getKey();
   
      
        JdbcTemplate jdbcTemplate = jdbcTemplates.get(key);
        if (jdbcTemplate == null) {
            createDataSource(dbConfig);
            jdbcTemplate = jdbcTemplates.get(key);
        }     
        if (jdbcTemplate != null) {
            dataSourceLifeTime.put(key, System.currentTimeMillis());
        }
        return jdbcTemplate;
    }

  

    private void createDataSource(DbConnectConfig dbConfig) throws Exception {
        ComboPooledDataSource dataSource = new ComboPooledDataSource();
        dataSource.setDriverClass("com.mysql.jdbc.Driver");
        dataSource.setJdbcUrl(dbConfig.getDbUrl());
        dataSource.setUser(dbConfig.getUser());
        dataSource.setPassword(dbConfig.getPassword());
        dataSource.setMinPoolSize(1);
        dataSource.setMaxPoolSize(20);
        dataSource.setInitialPoolSize(1);
        dataSource.setMaxIdleTime(60);
        dataSource.setCheckoutTimeout(10000);
        dataSources.put(dbConfig.getKey(), dataSource);
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplates.put(dbConfig.getKey(), jdbcTemplate);
    }


}
