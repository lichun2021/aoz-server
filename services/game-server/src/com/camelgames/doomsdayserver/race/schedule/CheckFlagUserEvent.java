package com.camelgames.doomsdayserver.race.schedule;

import java.util.Map;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.race.AlliVsFlagService;
import com.camelgames.doomsdayserver.race.bean.AlliVsTroop;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;

public class CheckFlagUserEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            Map<Long, AlliVsTroop> troopMap = AlliVsDataManager.instance.getTroopMap();
            for (AlliVsTroop troop : troopMap.values()) {
                if (troop.getServerId() == ConstantConfig.server_id) {
                    AlliVsFlagService.instance.tryCreateFlagUser(troop.getWarId(), troop.getUserId(), troop.getAllianceId());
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
