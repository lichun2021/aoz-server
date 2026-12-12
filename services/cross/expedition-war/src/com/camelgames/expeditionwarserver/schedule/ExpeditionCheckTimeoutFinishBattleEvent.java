package com.camelgames.expeditionwarserver.schedule;

import java.util.List;

import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.tools.Time;

public class ExpeditionCheckTimeoutFinishBattleEvent extends ExpeditionScheduleEvent {

    @Override
    public void exec() {
        List<ExpeditionFinishBattleEvent> ret = ExpeditionScheduleEventManager.instance.getTimeoutFinishBattleEvent(5000);
        for (ExpeditionFinishBattleEvent event : ret) {
            LoggerService.debug("untriggered battle {} {}", event.toString(), Time.nowLong() - event.getStartTime());
        }
        LoggerService.debug("CheckTimeoutFinishBattleEvent success");
    }

    public ExpeditionCheckTimeoutFinishBattleEvent() {
        super(0);
    }
}
