package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.tools.Time;

public class RefreshFarmEvent extends ScheduleEvent {
    long nodeId;

    @Override
    public void exec() {
        ResourceNodeInfo resourceInfo = FarmService.instance.getResourceNodeInfoByNodeId(nodeId);
        if (resourceInfo != null) {
            FarmService.instance.refresh(nodeId);
        }
    }

    public RefreshFarmEvent(long nodeId, long refreshTime) {
        super(refreshTime - Time.nowLong());
        this.nodeId = nodeId;
    }

    @Override
    public void onFailed(Throwable e) {
        FarmService.instance.onRefreshFarmFailed(nodeId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + nodeId;
    }
}
