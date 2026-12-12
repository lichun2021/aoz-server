package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;

public class ViceCityWarUpdateEvent extends ScheduleEvent {

    public ViceCityWarUpdateEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            ViceCityWarService.instance.update();
            LoggerService.debug("ViceCityWarUpdateEvent success");
        } catch (Throwable e) {
            LoggerService.error("ViceCityWarUpdateEvent error", e);
        }
    }
}
