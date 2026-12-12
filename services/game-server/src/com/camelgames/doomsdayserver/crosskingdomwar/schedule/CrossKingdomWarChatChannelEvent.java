package com.camelgames.doomsdayserver.crosskingdomwar.schedule;

import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarChatManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CrossKingdomWarChatChannelEvent extends ScheduleEvent {

    public CrossKingdomWarChatChannelEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            CrossKingdomWarChatManager.instance.check();
        } catch (Throwable e) {
            LoggerService.error("CloseCKChannelEvent error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}