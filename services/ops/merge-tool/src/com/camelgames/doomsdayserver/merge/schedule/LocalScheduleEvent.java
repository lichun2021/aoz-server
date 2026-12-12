package com.camelgames.doomsdayserver.merge.schedule;

import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCError;

public abstract class LocalScheduleEvent extends ScheduleEvent {
   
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
            RequestContext context = RequestContext.newInstance();
            Throwable exception = null;
            try {
                context.begin();             
          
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

    abstract public void exec();
}
