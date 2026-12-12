package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomBuffService;

public class LoadKingdomBuffEvent extends ScheduleEvent {

    public LoadKingdomBuffEvent() {
        super(0);
    }
    
    @Override
    public void exec() {
        try {
            KingdomBuffService.instance.loadKingdomBuffs();
        } catch (Throwable e) {
            LoggerService.error("loadKingdomBuffEvent error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
