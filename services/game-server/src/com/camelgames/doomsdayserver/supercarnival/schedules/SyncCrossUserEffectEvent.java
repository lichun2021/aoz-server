package com.camelgames.doomsdayserver.supercarnival.schedules;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.CrossUserEffectService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SyncCrossUserEffectEvent extends ScheduleEvent {

    public SyncCrossUserEffectEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            CrossUserEffectService.instance.loadEffect();
        } catch (Exception e) {
            LoggerService.error("SyncBuffBuildingEvent failed.", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
