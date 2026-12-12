package com.camelgames.doomsdayserver.royalwar.schedules;

import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;

public class CheckRoyalDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        RoyalWarService.instance.loadInitData(false);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
