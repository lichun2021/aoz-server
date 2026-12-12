package com.camelgames.alliancebattleserver.schedule;

import java.util.List;

import com.camelgames.alliancebattleserver.rpc.RPCFilter;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.rpc.RPCError;

public abstract class ScheduleEventWithContext extends ScheduleEvent {
    protected RequestContext context;
    protected RequestContext failedContext;
    
    protected ScheduleEventWithContext(long delay) {
        super(delay);
    }

    @Override
    public void run() {
        if (cancelled) {
            return;
        }
        boolean failed = false;
        context = RequestContext.newInstance();
        Throwable exception = null;
        List<RPCFilter> filters = ScheduleEventManager.instance.filters;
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
                ScheduleEventManager.instance.removeFuture(getId());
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
                    LoggerService.error(e2.getMessage(), e2);
                }
            }
        }
    }

    private void failed(Throwable cause) {
        boolean failed = false;
        isSuccess = false;
        failedContext = RequestContext.newInstance();
        List<RPCFilter> filters = ScheduleEventManager.instance.filters;
        LoggerService.error("event failed", cause);
        try {
            failedContext.begin();
            if (filters != null) {
                for (int i = 0; i < filters.size(); i++) {
                    filters.get(i).before(failedContext);
                }
            }

            onFailed(cause);
            if (filters != null) {
                for (int i = filters.size() - 1; i >= 0; i--) {
                    filters.get(i).after(failedContext);
                }
            }
        } catch (Throwable e) {
            failed = true;
            LoggerService.error(e.getMessage(), e);
            e.printStackTrace();
        } finally {
            try {
                if (failed) {
                    failedContext.fail();
                } else {
                    failedContext.end();
                    failedContext.sendAllMessages();
                    failedContext.syncViewData();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
                LoggerService.error(e2.getMessage(), e2);
            } finally {
                failedContext.clear();
            }
        }
    }
    
    

}
