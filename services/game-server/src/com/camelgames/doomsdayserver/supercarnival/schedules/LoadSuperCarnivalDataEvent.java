package com.camelgames.doomsdayserver.supercarnival.schedules;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;

public class LoadSuperCarnivalDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        SuperCarnivalService.instance.loadInitData();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
