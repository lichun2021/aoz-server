package com.camelgames.royalwarserver.schedule;

import java.util.List;

import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.tools.Time;

public class RoyalCheckTimeoutFinishBattleEvent extends RoyalScheduleEvent {

    @Override
    public void exec() {
        List<RoyalFinishBattleEvent> ret = RoyalScheduleEventManager.instance.getTimeoutFinishBattleEvent(5000);
        for (RoyalFinishBattleEvent event : ret) {
            LoggerService.debug("untriggered battle {} {}", event.toString(), Time.nowLong() - event.getStartTime());
        }
        LoggerService.debug("CheckTimeoutFinishBattleEvent success");
    }

    public RoyalCheckTimeoutFinishBattleEvent() {
        super(0);
    }
}
