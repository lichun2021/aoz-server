package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.UserInCityTDInfo;
import com.camelgames.doomsdayserver.service.InCityTDService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.tools.Time;

public class ArriveInCityWarEvent extends ScheduleEvent {
    long userId;

    @Override
    public void exec() {
        UserInCityTDInfo info = InCityTDService.instance.findById(userId);
        if(info == null){
            return;
        }
        if(info.getNextStartTime() > Time.nowInt()){
            int delay = info.getNextStartTime()-Time.nowInt();
            ScheduleEventManager.instance.submit(new ArriveInCityWarEvent(info.getUserId(),delay*Time.Second));
            return;
        }
        OfflineMsgService.instance.recordMessage(userId, NoticeType.InCityWar, 0);
    }

    public ArriveInCityWarEvent(long userId, long duration) {
        super(duration);
        this.userId = userId;
    }

    @Override
    public void onFailed(Throwable e) {
        
    }

    @Override
    public String getId() {
        return ArriveInCityWarEvent.class.getSimpleName() + userId;
    }
}
