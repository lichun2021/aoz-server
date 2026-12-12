package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RandomTaskService;

public class CheckRandomTaskCycleEvent  extends ScheduleEvent {
    public CheckRandomTaskCycleEvent() {
        super();
    }

    @Override
    public void exec() {
        LoggerService.debug("check random cycle start...");
        try {
            RandomTaskService.instance.checkResetRandomCycle();
        } catch (Throwable e) {
            LoggerService.error("check random cycle error!", e);
        }      
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}
