package com.camelgames.doomsdayserver.supercarnival.schedules;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalOfficerManager;

public class LoadSuperCarnivalOfficerEvent extends ScheduleEvent {

    public LoadSuperCarnivalOfficerEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            SuperCarnivalOfficerManager.instance.loadOtherSvrMembers();
        } catch (Throwable e) {
            LoggerService.error("LoadCarnivalWarOfficerEvent error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
