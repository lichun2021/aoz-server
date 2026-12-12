package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemPushNotificationService;

public class PushCustomSystemNotificationEvent  extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            LoggerService.debug("check send sys custom notification start----------");
            SystemPushNotificationService.instance.checkAndSendCustomNotification();
        } catch (Exception e) {
            LoggerService.error("check send sys custom notification thread error.", e);
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}