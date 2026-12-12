package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;

public class KingdomWarUpdateEvent extends ScheduleEvent {

    public KingdomWarUpdateEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            KingdomWarService.instance.update();
            LoggerService.debug("KingdomWarUpdateEvent success");
        } catch (Throwable e) {
            LoggerService.error("KingdomWarUpdateEvent error", e);
        }
    }
}
