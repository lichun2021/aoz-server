package com.camelgames.doomsdayserver.supercarnival.schedules;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalRobService;

public class SuperCarnivalRobScoreEvent extends ScheduleEvent {

    public SuperCarnivalRobScoreEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            SuperCarnivalRobService.instance.updateScore();
            LoggerService.debug("SuperCarnivalRobScoreEvent success");
        } catch (Throwable e) {
            LoggerService.error("SuperCarnivalRobScoreEvent error", e);
        }
    }
}
