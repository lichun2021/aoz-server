package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.AllianceAgendaService;

public class CheckOfflineAllianceAgendaEvent extends ScheduleEvent {
    private long id, allianceId;

    public CheckOfflineAllianceAgendaEvent(long allianceId, long id, long delay) {
        super(delay);
        this.id = id;
        this.allianceId = allianceId;
    }

    @Override
    public void exec() {
        AllianceAgendaService.instance.checkOffline(allianceId, id);
    }

    @Override
    public String getId() {
        return this.getClass().getName() + "_" + id;
    }

}
