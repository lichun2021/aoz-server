package com.camelgames.doomsdayserver.catchfish;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;

public class LoadCatchFishInitDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        CatchFishDataManager.instance.loadInitData();
    }
    
    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
