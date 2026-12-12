package com.camelgames.doomsdayserver.raid.schedule;

import com.camelgames.doomsdayserver.raid.MilitaryManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CheckMilitaryOpenServerIdEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            MilitaryManager.loadFromActivityDB();
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
