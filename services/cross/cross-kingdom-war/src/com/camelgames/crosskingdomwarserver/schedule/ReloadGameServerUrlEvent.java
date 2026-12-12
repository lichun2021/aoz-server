package com.camelgames.crosskingdomwarserver.schedule;

import com.camelgames.crosskingdomwarserver.service.LoggerService;

public class ReloadGameServerUrlEvent extends ScheduleEvent {

    public ReloadGameServerUrlEvent(long delay) {
        super(delay);
    }

    @Override
    public void exec() {
        try {
            // ServerService.instance.checkServer();
        } catch (Exception e) {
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
