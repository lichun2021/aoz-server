package com.camelgames.doomsdayserver.merge.schedule;

import java.util.concurrent.Callable;
import java.util.concurrent.ScheduledFuture;

import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.Time;

public abstract class LocalScheduleCallEvent implements Callable<Object> {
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

    protected LocalScheduleCallEvent(long delay) {
        startTime = Time.nowLong() + delay;
    }

    protected LocalScheduleCallEvent() {
        this(0);
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public Object call() {
        try {

            if (cancelled) {
                return null;
            }

            boolean failed = false;
            RequestContext context = RequestContext.newInstance();
            Throwable exception = null;
            try {
                context.begin();

                return exec();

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
                        try {
                            context.fail();
                        } finally {
                            context.clear();
                        }
                        failed(exception);
                    } else {
                        try {
                            context.end();
                            context.sendAllMessages();
                            context.syncViewData();
                            LoggerService.logEvent();
                        } finally {
                            context.clear();
                        }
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
        return null;
    }

    protected void failed(Throwable cause) {
        boolean failed = false;
        isSuccess = false;
        RequestContext context = RequestContext.newInstance();
        LoggerService.error("event failed {}", cause.toString());
        try {
            context.begin();

            onFailed(cause);

        } catch (Throwable e) {
            failed = true;
            LoggerService.error(e.getMessage(), e);
            e.printStackTrace();
        } finally {
            try {
                if (failed) {
                    context.fail();
                } else {
                    context.end();
                    context.sendAllMessages();
                    context.syncViewData();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
                LoggerService.error(e2.getMessage(), e2);
            } finally {
                context.clear();
            }
        }
    }

    abstract public Object exec();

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