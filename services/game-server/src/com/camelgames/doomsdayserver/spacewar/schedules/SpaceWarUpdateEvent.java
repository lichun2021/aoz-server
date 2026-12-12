package com.camelgames.doomsdayserver.spacewar.schedules;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFightService;

public class SpaceWarUpdateEvent extends ScheduleEvent {

    public SpaceWarUpdateEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            SpaceWarDataManager.instance.loadCycleGroup();
            SpaceWarDataManager.instance.loadWar();
            SpaceWarFightService.instance.update();
        } catch (Throwable e) {
            LoggerService.error("SpaceWarUpdateEvent error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
