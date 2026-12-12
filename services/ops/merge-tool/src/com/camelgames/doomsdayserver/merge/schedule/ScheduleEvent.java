package com.camelgames.doomsdayserver.merge.schedule;

import java.util.concurrent.ScheduledFuture;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.Time;

public abstract class ScheduleEvent implements Runnable {
    long startTime = Time.nowLong();
    boolean cancelled = false;
    long eventUserId;
    String logName = null;
    boolean isSuccess = true;
    ScheduledFuture future;

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    protected ScheduleEvent(long delay) {
        startTime = Time.nowLong() + delay;
    }

    protected ScheduleEvent() {
        this(0);
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public void run() {
        try {

            if (cancelled) {
                return;
            }
            if(ScheduleEventManager.instance!=null){
            ScheduleEventManager.instance.removeFuture(this);
            }
            boolean failed = false;
            Throwable exception = null;
            try {

                exec();

            } catch (Throwable e) {
                exception = e;
                failed = true;
                if (exception instanceof RPCError) {
                    LoggerService.error((RPCError) exception);
                } else {
                    LoggerService.error(exception.getMessage(), exception);
                }
            } finally {
                try {

                    if (failed) {
                        isSuccess = false;
                        LoggerService.error("event failed {}", exception == null ? null : exception.toString());
                        onFailed(exception);
                    }
                } catch (Throwable e2) {
                    if (e2 instanceof RPCError) {
                        LoggerService.error((RPCError) e2);
                    } else {
                        LoggerService.error(this.getClass().getName() + " " + e2.getMessage(), e2);
                    }
                }
            }
        } catch (Throwable e) {
            LoggerService.error("schedule event fatal error, " + this.getClass().getName() + " " + e.getMessage(), e);
        }
    }

    abstract public void exec();

    public String getId() {
        return null;
    }

    public void onFailed(Throwable e) {
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public boolean isLog() {
        return false;
    }

    public String getLogName() {
        return logName;
    }

    public void setLogName(String logName) {
        this.logName = logName;
    }

    public ScheduledFuture getFuture() {
        return future;
    }

    public void setFuture(ScheduledFuture future) {
        this.future = future;
    }

}
