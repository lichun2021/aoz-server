package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class ClearUnusedCrossGSServerConnectorEvent extends ScheduleEvent {
    @Override
    public void exec() {
        try {
            GSService.instance.releaseUnusedCrossServerConnector();
        } catch (Throwable e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }
}
