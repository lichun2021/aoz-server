package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;

public class CreateFirstViceCityWarEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            ViceCityWar war = ViceCityWarService.instance.getWar();
            WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
            if (war == null && worldStage.getStageLevel() >= 2) {
                ViceCityWarService.instance.createFirstViceCityWar();
            }
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
