package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.UpdateVersionActivityService;

public class CheckUpdateVersionActivityEvent extends ScheduleEvent {

    private long aid;
    
    public CheckUpdateVersionActivityEvent(long aid) {
        super(0);
        this.aid = aid;
    }

    @Override
    public void exec() {
        UpdateVersionActivityService.instance.sendUpdateVersionRewards(aid);
    }

}
