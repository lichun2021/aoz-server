package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.AllianceRelationManager;

public class ClearAllianceRejectRelationEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            AllianceRelationManager.instance.clearRejectMap();
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

}
