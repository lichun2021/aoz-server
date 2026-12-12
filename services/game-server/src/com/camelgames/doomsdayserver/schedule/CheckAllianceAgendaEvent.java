package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.AllianceAgendaService;

public class CheckAllianceAgendaEvent extends ScheduleEvent {
    public CheckAllianceAgendaEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            AllianceAgendaService.instance.checkStatus();
        }
    }
}
