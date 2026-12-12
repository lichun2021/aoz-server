package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TickerNoticeService;

public class SendTickerNoticeStartEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            LoggerService.debug("sand ticker thread start----------");
            TickerNoticeService.instance.checkAndSentNotice();
        } catch (Exception e) {
            LoggerService.error("sand ticker thread error.", e);
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}