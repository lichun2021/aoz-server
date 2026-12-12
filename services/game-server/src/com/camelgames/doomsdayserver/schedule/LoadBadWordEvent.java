package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserTermDataManager;
import com.camelgames.doomsdayserver.world.BadWordManager;

public class LoadBadWordEvent extends ScheduleEvent {

    @Override
    public void exec() {
        LoggerService.debug("load bad word start...");
        try {
            BadWordManager.instance.loadFromBadWord();
            BadWordManager.instance.loadFromBanshu();
            BadWordManager.instance.loadFromBadWordName();
            BadWordManager.instance.loadFromBanshuVN();
            BadWordManager.instance.loadFromWhiteListWords();
            UserTermDataManager.instance.loadFromDb();
        } catch (Exception e) {
            LoggerService.error("load bad word error!", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

}
