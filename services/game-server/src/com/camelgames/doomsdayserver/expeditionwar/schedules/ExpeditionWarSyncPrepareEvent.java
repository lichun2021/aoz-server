package com.camelgames.doomsdayserver.expeditionwar.schedules;

import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDataManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class ExpeditionWarSyncPrepareEvent extends ScheduleEvent {

    public ExpeditionWarSyncPrepareEvent() {
        super(0);
    }

    @Override
    public void exec() {
        LoggerService.debug("start sync expedition prepare.");
        try {
            ExpeditionWarDataManager.instance.trySyncExpeditionPrepare();
        } catch (Exception e) {
            LoggerService.error("sync expedition prepare error!", e);
        } finally {
            LoggerService.debug("end sync expedition prepare");
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }
}
