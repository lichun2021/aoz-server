package com.camelgames.slg.gmtools.thread;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.tools.LoggerService;

public abstract class GMToolTransactionRunnable implements Runnable {
    private boolean finished = false;
    boolean success = false;
    JdbcTemplate jdbcTemplate;
    protected  Connection conn = null;
    protected Statement stmt = null;

    public GMToolTransactionRunnable(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run() {
        running();
        finished = true;
    }

    protected void running() {
        // Connection conn = null;
        // Statement stmt = null;
        long startTime = 0;
        startTime = System.currentTimeMillis();
        try {
            conn = jdbcTemplate.getDataSource().getConnection();
            conn.setAutoCommit(false);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        LoggerService.debug("arenaRankDebug  getConnection use time " + (System.currentTimeMillis() - startTime));

        startTime = System.currentTimeMillis();

        synchronized (new Object()) {
            try {
                stmt = conn.createStatement();
                success = exec();
                conn.commit();
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    conn.rollback();
                } catch (SQLException e1) {
                    // TODO Auto-generated catch block
                    e1.printStackTrace();
                }
                throw new RuntimeException(e);
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }

        }

    }

    public boolean isFinished() {
        return finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public boolean isSuccess() {
        return this.success;
    }

    protected abstract boolean exec() throws SQLException;

    protected abstract String getName();

}
