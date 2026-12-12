package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.GMService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LoadGMDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        LoggerService.debug("load gm data start...");
        try {
            GMService.instance.load();
        } catch (Exception e) {
            LoggerService.error("load gm data error!", e);
        }

    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }
}
