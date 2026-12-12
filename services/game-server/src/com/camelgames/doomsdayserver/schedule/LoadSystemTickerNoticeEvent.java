package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TickerNoticeService;

public class LoadSystemTickerNoticeEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            TickerNoticeService.instance.loadAndAddSystemNotification();
        } catch (Exception e) {
            LoggerService.error("load system ticker thread error.", e);
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}