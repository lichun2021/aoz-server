package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.alliance.AllianceTechService;

public class AllianceDonateProcessEvent extends ScheduleEvent {
    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            AllianceTechService.instance.doDonateProcess();
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
