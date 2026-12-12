package com.camelgames.doomsdayserver.spacewar.schedules;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarOfficerManager;

public class LoadSpaceWarOfficerEvent extends ScheduleEvent {

    public LoadSpaceWarOfficerEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            SpaceWarOfficerManager.instance.loadOtherSvrMembers();
        } catch (Throwable e) {
            LoggerService.error("LoadSpaceWarOfficerEvent error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
