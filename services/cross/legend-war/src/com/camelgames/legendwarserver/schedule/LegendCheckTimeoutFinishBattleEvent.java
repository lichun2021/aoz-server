package com.camelgames.legendwarserver.schedule;

import java.util.List;

import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.tools.Time;

public class LegendCheckTimeoutFinishBattleEvent extends LegendScheduleEvent {

    @Override
    public void exec() {
        List<LegendFinishBattleEvent> ret = LegendScheduleEventManager.instance.getTimeoutFinishBattleEvent(5000);
        for (LegendFinishBattleEvent event : ret) {
            LoggerService.debug("untriggered battle {} {}", event.toString(), Time.nowLong() - event.getStartTime());
        }
        LoggerService.debug("CheckTimeoutFinishBattleEvent success");
    }

    public LegendCheckTimeoutFinishBattleEvent() {
        super(0);
    }
}
