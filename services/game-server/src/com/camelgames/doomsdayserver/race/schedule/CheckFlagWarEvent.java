package com.camelgames.doomsdayserver.race.schedule;

import java.util.Map;

import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.race.AlliVsFlagService;
import com.camelgames.doomsdayserver.race.AlliVsMailManager;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagWar;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CheckFlagWarEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            Map<Long, AlliVs> wars = AlliVsDataManager.instance.getAllivsMap();
            for (AlliVs war : wars.values()) {
                AlliVsFlagWar flag = AlliVsFlagService.instance.tryCreateFlagWar(war.getId());
                if (flag != null) {
                    AlliVsMailManager.checkAndSendCancelMail(war.getId());
                }
            }

        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }
}
