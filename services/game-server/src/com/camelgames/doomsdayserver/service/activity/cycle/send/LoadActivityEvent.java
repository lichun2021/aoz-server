package com.camelgames.doomsdayserver.service.activity.cycle.send;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;

public class LoadActivityEvent extends ScheduleEvent {
    public LoadActivityEvent() {
        super();
    }

    @Override
    public void exec() {
        LoggerService.debug("load activity start...");
        try {
            ActivityConfManager.instance.loadAllActivity();
        } catch (Throwable e) {
            LoggerService.error("load all activity error!", e);
        }
        for (ActivityManager m : ActivityConfManager.instance.managerList) {
            ScheduleEventManager.instance.submit(new CheckActivityStatusEvent(m));
        }

    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}
