package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossWarManager;

//联盟boss活动事件处理

public class AllianceBossStateEvent extends ScheduleEvent {

    public AllianceBossStateEvent() {
        super(0);
    }

    @Override
    public void exec() {
        LoggerService.debug("check AllianceBossStateEvent start...");
        try {
            AllianceBossWarManager.instance.check();
            LoggerService.debug("check AllianceBossStateEvent end...");
        } catch (Exception e) {
            LoggerService.error("check AllianceBossStateEvent error!", e);
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}
