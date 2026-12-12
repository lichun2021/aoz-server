package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.SystemConfigService;

public class RefreshSystemConfEvent extends ScheduleEvent {
    public RefreshSystemConfEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        SystemConfigService.instance.reloadConfig();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
