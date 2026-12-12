package com.camelgames.slg.gmtools.thread;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.PaymentService;

public class AutoRefundRecord extends TransactionScheduleCallEvent {
   

    public AutoRefundRecord() {
       
    }
  
    @Override
    public Object exec() {
        
        try {
            if(Constants.isMainManager()){
                LoggerService.debug("start auto refund record......");
                PaymentService.instance.autoCheckAndRefund();
                LoggerService.debug("end auto refund record......");

            }        
            return null;
        } catch (Exception e) {
            lastError = e;
            LoggerService.logError("end auto refund record error......", e);
        }finally{
            AutoRefundRecord newRecord = new AutoRefundRecord();
            newRecord.setStartTime(System.currentTimeMillis()+10*60*1000);
            ScheduleEventManager.instance.submitOnCommit(newRecord);
            
        }
        return null;

    }

    public String getName() {
      return "AutoRefundRecord";
    }

}
