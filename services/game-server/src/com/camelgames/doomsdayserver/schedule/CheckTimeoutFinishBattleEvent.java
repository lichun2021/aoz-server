package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class CheckTimeoutFinishBattleEvent extends ScheduleEvent {

    @Override
    public void exec() {
        List<FinishBattleEvent> ret = ScheduleEventManager.instance.getTimeoutFinishBattleEvent(5000);
        for (FinishBattleEvent event : ret) {
            LoggerService.debug("untriggered battle {} {}", event.toString(), Time.nowLong() - event.getStartTime());
        }
        LoggerService.debug("CheckTimeoutFinishBattleEvent success");
    }

    public CheckTimeoutFinishBattleEvent() {
        super(0);
    }
}
