package com.camelgames.activityserver.storage;

import java.sql.Connection;

import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.camelgames.activityserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;


public class MysqlTransactionObject {

    ConnectionHolder connectionHolder;
    JdbcDBTool jdbcTool;

    public JdbcDBTool getJdbcTool() {
        return jdbcTool;
    }

    public void setJdbcTool(JdbcDBTool jdbcTool) {
        this.jdbcTool = jdbcTool;
    }

    public boolean isTranscation() {
        return this.connectionHolder != null;
    }

    public boolean isStart() {
        return this.jdbcTool != null;
    }

    public void clear() {
        if (connectionHolder != null) {
            connectionHolder = null;
        }

    }

    public ConnectionHolder getConnectionHolder() {
        return connectionHolder;
    }

    public void setConnectionHolder(ConnectionHolder connectionHolder) {
        this.connectionHolder = connectionHolder;
    }

    public void beginTransaction(JdbcDBTool jdbcTool) {
        this.jdbcTool = jdbcTool;
        try {
            Connection conn = this.jdbcTool.getJdbcTemplate().getDataSource().getConnection();
            if (conn.getAutoCommit()) {
                conn.setAutoCommit(false);
            }
            if (conn.getTransactionIsolation() != Connection.TRANSACTION_READ_COMMITTED) {
                conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            }

            this.connectionHolder = new ConnectionHolder(conn);
            if (TransactionSynchronizationManager.hasResource(jdbcTool.getJdbcTemplate().getDataSource())) {
                TransactionSynchronizationManager.unbindResource(jdbcTool.getJdbcTemplate().getDataSource());
            }
            TransactionSynchronizationManager.bindResource(jdbcTool.getJdbcTemplate().getDataSource(), this.connectionHolder);
        } catch (Exception e) {
            LoggerService.logError("begin transaction failed", e);
            throw new RuntimeException(e);
        }

    }

    public void commitTransaction() throws Exception {
        Connection conn = this.getConnectionHolder().getConnection();
        try {

            if (conn != null) {
                conn.commit();
            }
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
                if (this.getConnectionHolder() != null) {
                    this.getConnectionHolder().released();
                }
                TransactionSynchronizationManager.unbindResource(jdbcTool.getJdbcTemplate().getDataSource());
            } catch (Exception e) {
                LoggerService.logError("close conn failed", e);
            }

        }

    }

    public void rollTransaction() {
        Connection conn = null;
        try {
            conn = this.getConnectionHolder().getConnection();
            if (conn != null) {
                conn.rollback();
            }
        } catch (Exception e1) {
            LoggerService.logError("rollback failed after commit failed", e1);
            throw new RuntimeException(e1);
        } finally {

            try {
                if (conn != null) {
                    conn.close();
                }
                if (this.getConnectionHolder() != null) {
                    this.getConnectionHolder().released();
                }
                TransactionSynchronizationManager.unbindResource(this.jdbcTool.getJdbcTemplate().getDataSource());
            } catch (Exception e) {
                LoggerService.logError("close conn failed", e);
            }
        }
    }

}
