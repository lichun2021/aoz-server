package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PushNotificationService;

public class LoadIosPushManagerEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            PushNotificationService.instance.loadManager();
        } catch (Exception e) {
            LoggerService.error("check and send ios offline notification error.", e);
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}