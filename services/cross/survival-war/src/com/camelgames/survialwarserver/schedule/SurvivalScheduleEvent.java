package com.camelgames.survialwarserver.schedule;

import java.util.List;
import java.util.concurrent.ScheduledFuture;

import com.camelgames.rpc.RPCError;
import com.camelgames.survialwarserver.rpc.RPCFilter;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.tools.Time;

public abstract class SurvivalScheduleEvent implements Runnable {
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

    protected SurvivalScheduleEvent(long delay) {
        startTime = Time.nowLong() + delay;
    }

    protected SurvivalScheduleEvent() {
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
            if (this instanceof SurvivalFinishBattleEvent) {
                SurvivalScheduleEventManager.instance.removeFinishBattleEvent((SurvivalFinishBattleEvent) this);
            }
            SurvivalScheduleEventManager.instance.removeFuture(this);
            boolean failed = false;
            RequestContext context = RequestContext.newInstance();
            Throwable exception = null;
            List<RPCFilter> filters = SurvivalScheduleEventManager.instance.filters;
            try {
                context.begin();
                context.setCurrentEvent(this);
                if (filters != null) {
                    for (int i = 0; i < filters.size(); i++) {
                        filters.get(i).before(context);
                    }
                }
                exec();
                if (filters != null) {
                    for (int i = filters.size() - 1; i >= 0; i--) {
                        filters.get(i).after(context);
                    }
                }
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
    }

    protected void failed(Throwable cause) {
        boolean failed = false;
        isSuccess = false;
        RequestContext context = RequestContext.newInstance();
        List<RPCFilter> filters = SurvivalScheduleEventManager.instance.filters;
        LoggerService.error("event failed {}", cause.toString());
        try {
            context.begin();
            if (filters != null) {
                for (int i = 0; i < filters.size(); i++) {
                    filters.get(i).before(context);
                }
            }

            onFailed(cause);
            if (filters != null) {
                for (int i = filters.size() - 1; i >= 0; i--) {
                    filters.get(i).after(context);
                }
            }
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
