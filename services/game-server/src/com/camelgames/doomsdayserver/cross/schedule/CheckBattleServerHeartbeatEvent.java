package com.camelgames.doomsdayserver.cross.schedule;

import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CheckBattleServerHeartbeatEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            LoggerService.debug("CheckBattleServerHeartbeatEvent");
            CrossServerProxy.instance.sendHeartbeatRequest();
        } catch (Throwable e) {
            LoggerService.error("check CheckBattleServerHeartbeatEvent error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

}
