package com.camelgames.doomsdayserver.cross.schedule;

import com.camelgames.doomsdayserver.cross.AlliBattleLiveManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AlliBattleLiveService;

public class LoadAlliBattleLiveEvent extends ScheduleEvent {

    @Override
    public void exec() {
        AlliBattleLiveManager.instance.loadWar();
        AlliBattleLiveService.instance.checkAppointment();
        AlliBattleLiveService.instance.deleteAppointment();
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

}
