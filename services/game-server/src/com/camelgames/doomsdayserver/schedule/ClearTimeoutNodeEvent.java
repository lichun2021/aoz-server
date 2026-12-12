package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;

public class ClearTimeoutNodeEvent extends ScheduleEvent {
    long userId;
    long troopId;

    @Override
    public void exec() {
        try {
            WorldMapRegionManager.instance.clearTimeoutNode();
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public void onFailed(Throwable e) {

    }
}
