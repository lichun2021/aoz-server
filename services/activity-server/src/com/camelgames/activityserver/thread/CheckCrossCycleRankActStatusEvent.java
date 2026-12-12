package com.camelgames.activityserver.thread;

import com.camelgames.activityserver.service.CrossCycleGroupActivityService;
import com.camelgames.tools.LoggerService;

public class CheckCrossCycleRankActStatusEvent extends TransactionScheduleEvent{

    @Override
    public Object exec() {
        LoggerService.debug("CheckCrossCycleRankActStatusEvent start");

        try{
           CrossCycleGroupActivityService.instance.loadCrossCycleActivity();
        }catch(Exception e){
            LoggerService.error("CheckCrossCycleRankActStatusEvent load all cross group activity error.", e);
        }
        
      try{
          CrossCycleGroupActivityService.instance.CheckAllActivity();
        }catch(Exception e){
            LoggerService.error("CheckCrossCycleRankActStatusEvent check cross group activity error.", e);
        }
      LoggerService.debug("CheckCrossCycleRankActStatusEvent finished");

        return null;
    }

}
