package com.camelgames.doomsdayserver.crosskingdomwar.schedule;

import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarFightService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CrossKingdomWarUpdateEvent extends ScheduleEvent {

    public CrossKingdomWarUpdateEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            CrossKingdomWarFightService.instance.update();
            LoggerService.debug("CrossKingdomWarUpdateEvent success");
        } catch (Throwable e) {
            LoggerService.error("CrossKingdomWarUpdateEvent error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}