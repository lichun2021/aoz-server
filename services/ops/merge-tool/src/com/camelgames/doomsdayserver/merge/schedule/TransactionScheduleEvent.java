package com.camelgames.doomsdayserver.merge.schedule;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.rpc.RPCError;
import com.camelgames.storage.mysql.JdbcDBTool;

public abstract class TransactionScheduleEvent implements Runnable {
    protected List<JdbcDBTool> jdbcList = new ArrayList<JdbcDBTool>();
    protected Exception lastError;
    boolean cancelled = false;

    abstract public void exec();

    protected void registJdbcTool(JdbcDBTool jdbcTool) {
        if (jdbcTool != null) {
            jdbcList.add(jdbcTool);
        }
    }

    @Override
    public void run() {
        if (cancelled) {
            return;
        }
        boolean success = true;
        try {
            transactionBegin();
            exec();

        } catch (RPCError e) {
            success = false;
            LoggerService.error(e.toString(), e);
        } catch (Exception e1) {
            success = false;
            e1.printStackTrace();
            LoggerService.error("Transaction Runnable Executor error class(" + this.getClass().getName() + ").", e1);
        } catch (Throwable e1) {
            e1.printStackTrace();
            success = false;
            LoggerService.error("Transaction Runnable Executor error class(" + this.getClass().getName() + ").", new Exception(e1));
        } finally {
            try {
                if (!success) {
                    transactionFail();
                } else {
                    transactionCommit();

                }
            } catch (Exception e) {
                LoggerService.error("Transaction Runnable Finished error class(" + this.getClass().getName() + ").", e);
            }

        }

    }

    private void transactionBegin() {
        if (this.jdbcList != null) {
            for (JdbcDBTool tool : jdbcList) {
                tool.beginTransaction();
            }
        }

    }

    private void transactionFail() {
        if (this.jdbcList != null) {
            for (JdbcDBTool tool : jdbcList) {
                tool.rollbackTransaction();
            }
        }

    }

    private void transactionCommit() {
        if (this.jdbcList != null) {
            for (JdbcDBTool tool : jdbcList) {
                tool.commitTransaction();
            }
        }

    }
}
