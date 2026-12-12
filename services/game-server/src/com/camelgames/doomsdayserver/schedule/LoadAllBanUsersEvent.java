package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.BlackListManager;

public class LoadAllBanUsersEvent extends ScheduleEvent {

    @Override
    public void exec() {
        LoggerService.debug("load all ban user start...");
        try {
            BanService.instance.loadAllBanUser();
        } catch (Exception e) {
            LoggerService.error("load all ban user error!", e);
        }
        try {
            BanService.instance.loadAllBanSimCountry();
        } catch (Exception e) {
            LoggerService.error("load all ban sim country code error!", e);
        }

        try {
            BlackListManager.instance.loadFromDB();
        } catch (Exception e) {
            LoggerService.error("load black list error!", e);
        }
        
        try {
            AccountService.instance.loadAllGSUser();
        } catch (Exception e) {
            LoggerService.error("load gs user error!", e);
        }

        try {
            AccountService.instance.loadAllArabResUser();
        } catch (Exception e) {
            LoggerService.error("load arab res user error!", e);
        }

        try {
            AccountService.instance.loadAllNppaExcludeUser();
        } catch (Exception e) {
            LoggerService.error("load nppa exclude user error!", e);
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }
}