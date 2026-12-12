package com.camelgames.crosskingdomwarserver.schedule;

import com.camelgames.crosskingdomwarserver.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LoadActivityEvent extends ScheduleEvent{
    public LoadActivityEvent() {
        super();
    }

    @Override
    public void exec() {
        try {
            ActivityConfManager.instance.loadAllActivity();
        } catch (Throwable e) {
            LoggerService.error("load all activity error!", e);
        }
    }
}
