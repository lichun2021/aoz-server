package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;

public class RefreshAllRamdonNodeEvent extends ScheduleEvent {

    public RefreshAllRamdonNodeEvent(long delay) {
        super(delay);
    }

    public RefreshAllRamdonNodeEvent() {
        super(0);
    }

    @Override
    public void exec() {
        try {
            WorldMapRegionManager.instance.refreshRandomNode();
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public void onFailed(Throwable e) {

    }
}
