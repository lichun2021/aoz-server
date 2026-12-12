package com.camelgames.alliancebattleserver.schedule;

import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.ServerService;

public class ReloadGameServerUrlEvent extends ScheduleEvent {

    public ReloadGameServerUrlEvent(long delay) {
        super(delay);
    }

    @Override
    public void exec() {
        try {
            LoggerService.debug("check  ReloadGameServerUrlEvent");
            ServerService.instance.checkServer();
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error" + e.getMessage());
        } finally {
            ScheduleEventManager.instance.submit(new ReloadGameServerUrlEvent(30 * 1000L));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

}
