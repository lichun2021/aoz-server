package com.camelgames.survialwarserver.schedule;

import java.util.List;

import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.tools.Time;

public class SurvivalCheckTimeoutFinishBattleEvent extends SurvivalScheduleEvent {

    @Override
    public void exec() {
        List<SurvivalFinishBattleEvent> ret = SurvivalScheduleEventManager.instance.getTimeoutFinishBattleEvent(5000);
        for (SurvivalFinishBattleEvent event : ret) {
            LoggerService.debug("untriggered battle {} {}", event.toString(), Time.nowLong() - event.getStartTime());
        }
        LoggerService.debug("CheckTimeoutFinishBattleEvent success");
    }

    public SurvivalCheckTimeoutFinishBattleEvent() {
        super(0);
    }
}
