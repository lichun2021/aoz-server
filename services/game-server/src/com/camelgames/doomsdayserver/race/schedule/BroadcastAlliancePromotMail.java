package com.camelgames.doomsdayserver.race.schedule;

import com.camelgames.doomsdayserver.GameEnums.AlliRaceWarStatus;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.tools.Time;

public class BroadcastAlliancePromotMail extends ScheduleEvent {

    private long warId;
    private AlliRaceWarStatus status;

    public BroadcastAlliancePromotMail(long warId, AlliRaceWarStatus status) {
        super(Time.Second * 30);
        this.warId = warId;
        this.status = status;
    }

    @Override
    public void exec() {

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId + "_" + status.id();
    }

}
