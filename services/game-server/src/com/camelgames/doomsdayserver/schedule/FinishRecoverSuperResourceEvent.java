package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.FarmService;

public class FinishRecoverSuperResourceEvent extends ScheduleEvent {
    long nodeId;

    @Override
    public void exec() {
        FarmService.instance.recoverSuperResourceNode(nodeId);
    }

    public FinishRecoverSuperResourceEvent(long nodeId, long delay) {
        super(delay);
        this.nodeId = nodeId;
    }

    @Override
    public void onFailed(Throwable e) {

    }
}
