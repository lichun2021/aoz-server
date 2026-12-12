package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.ReportManager;

public class ReloadReportBanEvent extends ScheduleEvent {
    @Override
    public void exec() {
        try {
            ReportManager.instance.loadFromDb();
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }
}
