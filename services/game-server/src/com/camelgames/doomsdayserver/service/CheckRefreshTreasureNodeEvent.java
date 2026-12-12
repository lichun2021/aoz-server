package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.schedule.RefreshTreasureNodeEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;

public class CheckRefreshTreasureNodeEvent extends ScheduleEvent {

    public CheckRefreshTreasureNodeEvent() {
        super(0l);
    }

    @Override
    public void exec() {
        if (Bootstrap.started) {
            List<Long> nodes = TreasureService.instance.findAllNodes();
            for (long nodeId : nodes) {
                ScheduleEventManager.instance.submit(new RefreshTreasureNodeEvent(nodeId));
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
