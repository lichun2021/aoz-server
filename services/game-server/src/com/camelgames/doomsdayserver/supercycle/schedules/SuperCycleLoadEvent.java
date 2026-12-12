package com.camelgames.doomsdayserver.supercycle.schedules;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;

public class SuperCycleLoadEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        SuperCycleService.instance.loadInitData();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
