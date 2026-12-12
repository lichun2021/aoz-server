package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.raid.AllianceRaidArmyService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class FinishAllianceRaidHealEvent extends ScheduleEvent {

    private long raidId;
    private long userId;

    public FinishAllianceRaidHealEvent(long raidId, long userId, long finishTime) {
        super(finishTime - Time.nowLong());
        this.raidId = raidId;
        this.userId = userId;
    }

    @Override
    public void exec() {
        try {
            AllianceRaidArmyService.instance.finishTreatment(this.raidId, this.userId);
        } catch (Exception e) {
            LoggerService.debug(this.getId() + "  error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return getEventId(this.raidId, this.userId);
    }

    public static String getEventId(long raidId, long userId) {
        return FinishAllianceRaidHealEvent.class.getSimpleName() + "_raid_" + raidId + "_" + userId;
    }

}
