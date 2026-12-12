package com.camelgames.doomsdayserver.valleywar.schedules;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;

public class LoadValleyWarInitDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        ValleyWarDataManager.instance.loadInitData();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
