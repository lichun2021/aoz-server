package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SystemPushNotificationService;

public class PushCallbackNotificationEvent   extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            LoggerService.debug("check send call back notification start----------");
            SystemPushNotificationService.instance.checkAndSendCallBackNotification();
        } catch (Exception e) {
            LoggerService.error("check send call back notification thread error.", e);
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}