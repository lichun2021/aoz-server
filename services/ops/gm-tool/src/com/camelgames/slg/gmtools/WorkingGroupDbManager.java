package com.camelgames.slg.gmtools;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.camelgames.slg.gmtools.bean.configs.workingservers.DbConnectConfig;
import com.camelgames.tools.LoggerService;
import com.mchange.v2.c3p0.ComboPooledDataSource;

public class WorkingGroupDbManager {
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    Map<String, ComboPooledDataSource> dataSources = new ConcurrentHashMap<String, ComboPooledDataSource>();
    Map<String, JdbcTemplate> jdbcTemplates = new ConcurrentHashMap<String, JdbcTemplate>();
    Map<String, Long> dataSourceLifeTime = new ConcurrentHashMap<String, Long>();
    long timeout = 3600 * 1000 * 24;
    public static WorkingGroupDbManager instance;
    ThreadLocal<List<String>> jdbcTemplateKeysLocal = new ThreadLocal<List<String>>();

    public WorkingGroupDbManager() {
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
        List<String> keyList = jdbcTemplateKeysLocal.get();
        if (keyList == null) {
            keyList = new ArrayList<String>();
            jdbcTemplateKeysLocal.set(keyList);
        }
        boolean newConn = false;
        if (!keyList.contains(key)) {
            keyList.add(key);
            newConn = true;
        }
        JdbcTemplate jdbcTemplate = jdbcTemplates.get(key);
        if (jdbcTemplate == null) {
            createDataSource(dbConfig);
            jdbcTemplate = jdbcTemplates.get(key);
        }
        if (newConn) {
            startDBToolConnection(jdbcTemplate);
        }
        if (jdbcTemplate != null) {
            dataSourceLifeTime.put(key, System.currentTimeMillis());
        }
        return jdbcTemplate;
    }

    public void clearJdbcTemplateLocal() {
        jdbcTemplateKeysLocal.set(null);
    }

    public void commitLocalConnections() {
        List<String> list = jdbcTemplateKeysLocal.get();
        if (list != null) {
            for (String key : list) {
                commitDBToolConnection(jdbcTemplates.get(key));
            }
        }
    }

    public void rollbackDBToolConnection(JdbcTemplate jdbcTemplate) {
        ConnectionHolder connectionHolder = (ConnectionHolder) TransactionSynchronizationManager.getResource(jdbcTemplate.getDataSource());
        if (connectionHolder != null) {
            try {
                connectionHolder.getConnection().rollback();
            } catch (Exception e1) {
                LoggerService.error("rollback failed after commit failed", e1);
                throw new RuntimeException(e1);
            } finally {
                try {
                    connectionHolder.getConnection().close();
                    connectionHolder.released();
                } catch (Exception e) {
                    LoggerService.error("close conn failed", e);
                }
                TransactionSynchronizationManager.unbindResource(jdbcTemplate.getDataSource());
            }
        }
    }

    public void rollbackLocalConnections() {
        List<String> list = jdbcTemplateKeysLocal.get();
        if (list != null) {
            for (String key : list) {
                rollbackDBToolConnection(jdbcTemplates.get(key));
            }
        }
    }

    public void startDBToolConnection(JdbcTemplate jdbcTemplate) {
        try {
            Connection conn = jdbcTemplate.getDataSource().getConnection();
            if (conn.getAutoCommit()) {
                conn.setAutoCommit(false);
            }
            if (conn.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED) {
                conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            }
            ConnectionHolder connectionHolder = new ConnectionHolder(conn);
            if (TransactionSynchronizationManager.hasResource(jdbcTemplate.getDataSource())) {
                TransactionSynchronizationManager.unbindResource(jdbcTemplate.getDataSource());
            }

            TransactionSynchronizationManager.bindResource(jdbcTemplate.getDataSource(), connectionHolder);
        } catch (Exception e) {
            LoggerService.error("begin transaction failed:", e);
            throw new RuntimeException(e);
        }
    }

    public void commitDBToolConnection(JdbcTemplate jdbcTemplate) {
        long time = System.currentTimeMillis();
        ConnectionHolder connectionHolder = (ConnectionHolder) TransactionSynchronizationManager.getResource(jdbcTemplate.getDataSource());
        try {
            connectionHolder.getConnection().commit();
        } catch (Exception e1) {
            LoggerService.error("commit failed", e1);
            throw new RuntimeException(e1);
        } finally {
            try {
                connectionHolder.getConnection().close();
                connectionHolder.released();
            } catch (Exception e) {
                LoggerService.error("close conn failed", e);
            }
            TransactionSynchronizationManager.unbindResource(jdbcTemplate.getDataSource());
        }
        LoggerService.performanceLog("commit conn time {}", System.currentTimeMillis() - time);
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
        dataSource.setTestConnectionOnCheckout(false);
        dataSource.setTestConnectionOnCheckin(true);
        dataSource.setPreferredTestQuery("select 1");
        dataSource.setIdleConnectionTestPeriod(3600);
        dataSources.put(dbConfig.getKey(), dataSource);
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        jdbcTemplates.put(dbConfig.getKey(), jdbcTemplate);
    }

}
