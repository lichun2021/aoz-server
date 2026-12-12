package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemMailManager;

public class SyncSystemMailEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            LoggerService.debug("start SyncSystemMailEvent.");
            SystemMailManager.instance.syncGlobalSystemMail();
            SystemMailManager.instance.syncSystemMail();
            LoggerService.debug("finished SyncSystemMailEvent.");
        } catch (Exception e) {
            LoggerService.error("sync system mail event error.", e);
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}
