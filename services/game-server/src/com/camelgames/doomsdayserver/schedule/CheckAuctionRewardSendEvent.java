package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.ActivityAuctionService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

//检查拍卖行奖励是否发放

public class CheckAuctionRewardSendEvent extends ScheduleEvent {
    
    int type;//1为check保护 2 为到时间定时
    long activityId;//活动id

    public CheckAuctionRewardSendEvent(int type,int delay,long activityId) {
        super(delay*Time.Second);
        LoggerService.debug("CheckAuctionRewardSendEvent DelayTime {} type {}",delay*Time.Second,type);
        this.type = type;
        this.activityId = activityId;
    }
    @Override
    public void exec() {
       if(this.type == 1){
           ActivityAuctionService.instance.checkRewardSend();
       }else if(this.type == 2){
           ActivityAuctionService.instance.finish(activityId);
       }
    }

    @Override
    public String getId() {
        return getId(type);
    }
    
    public String getId(int type){
        return String.format("%s", this.getClass().getName()+"_"+String.valueOf(type));
    }

}
