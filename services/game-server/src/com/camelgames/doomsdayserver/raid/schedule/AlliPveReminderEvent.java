package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class AlliPveReminderEvent extends ScheduleEvent {
    
    private long raidId;

    public AlliPveReminderEvent(long raidId, long startTime) {
        super(startTime - Time.nowLong() - 5 * Time.Minute);
        this.raidId = raidId;
    }

    @Override
    public void exec() {
        try {
            AllianceRaid raid = AllianceRaidService.instance.getRaidById(raidId);
            if (raid != null && raid.getStatus() != AllianceRaidStatus.finish) {
                LoggerService.debug("sync raid_id:{} start reminder", raidId);
                AllianceRaidService.instance.syncRaid(raid);
            }
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.raidId;
    }

}
