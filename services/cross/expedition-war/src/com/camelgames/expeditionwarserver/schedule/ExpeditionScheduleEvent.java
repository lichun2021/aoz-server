package com.camelgames.expeditionwarserver.schedule;

import java.util.List;
import java.util.concurrent.ScheduledFuture;

import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.rpc.RPCFilter;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.service.ExpeditionSystemConfigService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.Time;

public abstract class ExpeditionScheduleEvent implements Runnable {
    long startTime = Time.nowLong();
    boolean cancelled = false;
    long eventUserId;
    int execCount;
    String logName = null;
    boolean isSuccess = true;
    ScheduledFuture future;

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    protected ExpeditionScheduleEvent(long delay) {
        startTime = Time.nowLong() + delay;
    }

    protected ExpeditionScheduleEvent() {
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
            if (this instanceof ExpeditionFinishBattleEvent) {
                ExpeditionScheduleEventManager.instance.removeFinishBattleEvent((ExpeditionFinishBattleEvent) this, true);
            }
            ExpeditionScheduleEventManager.instance.removeFuture(this);
            boolean failed = false;
            RequestContext context = RequestContext.newInstance();
            Throwable exception = null;
            List<RPCFilter> filters = ExpeditionScheduleEventManager.instance.filters;
            

            long realStartTime = System.currentTimeMillis();
            long execStartTime = 0;
            long execFinishTime = 0;
            long commitFinishTime = 0;
            
            try {
            	this.execCount++;
                context.begin();
                context.setCurrentEvent(this);
                execStartTime = System.currentTimeMillis();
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
                execFinishTime = System.currentTimeMillis();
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
                    commitFinishTime = System.currentTimeMillis();
                    if (Bootstrap.isStarted() && ExpeditionSystemConfigService.instance.isLogScheduleEventTime()) {
                        LoggerService.logScheduleEventTime(this.getClass().getName(), getId(), this.startTime, realStartTime, execStartTime, execFinishTime,
                                commitFinishTime, !failed, execCount, context.getLockTime(), context.getBattleTime());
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
        List<RPCFilter> filters = ExpeditionScheduleEventManager.instance.filters;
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
