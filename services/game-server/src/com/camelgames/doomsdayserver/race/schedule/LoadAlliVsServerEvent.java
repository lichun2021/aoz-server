package com.camelgames.doomsdayserver.race.schedule;

import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.race.AlliVsTickerService;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarTickerService;

public class LoadAlliVsServerEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            AlliVsDataManager.instance.loadServer();
            AlliVsDataManager.instance.loadAlliVsMap();
            AlliVsDataManager.instance.loadAlliVsBetLimit();
            AlliVsTickerService.instance.checkWar();
            KingdomWarTickerService.instance.checkWar();
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

}
