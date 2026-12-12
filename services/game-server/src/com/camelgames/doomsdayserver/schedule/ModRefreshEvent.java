package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.mod.ModMailCheckManager;
import com.camelgames.doomsdayserver.service.mod.ModUserCheckManager;

public class ModRefreshEvent extends ScheduleEvent {

    @Override
    public void exec() {
        LoggerService.debug("ModRefreshEvent ------------");
        try {
            ModMailCheckManager.instance.checkNewerMail();
            ModUserCheckManager.instance.refreshModUser();
        } catch (Exception e) {
            LoggerService.error("modrefreshEvent error", e);
        }
    }

}
