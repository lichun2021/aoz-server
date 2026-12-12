package com.camelgames.slg.gmtools.thread;

import com.camelgames.api.RPCError;
import com.camelgames.slg.gmtools.RequestContext;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.storage.Context;

public abstract class TransactionScheduleEvent implements Runnable{
    protected Exception lastError;
    abstract public Object exec();
    @Override
    public void run() {

        Context context = RequestContext.newInstance();
        boolean success = true;
        try {
            context.begin();
            exec();

        } catch (RPCError e) {
            success = false;
            LoggerService.logError(e.toString(), e);
        } catch (Exception e1) {
            success = false;
            e1.printStackTrace();
            LoggerService.logError("Transaction Runnable Executor error class(" + this.getClass().getName() + ").", e1);
        } catch (Throwable e1) {
            e1.printStackTrace();
            success = false;
            LoggerService.logError("Transaction Runnable Executor error class(" + this.getClass().getName() + ").", new Exception(e1));
        } finally {
            try {
                if (!success) {
                    context.fail();
                } else {
                    context.end();

                }
            } catch (Exception e) {
                LoggerService.logError("Transaction Runnable Finished error class(" + this.getClass().getName() + ").", e);
            }

        }

    }
}
