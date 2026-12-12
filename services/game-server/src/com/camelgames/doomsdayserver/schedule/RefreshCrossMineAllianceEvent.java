package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.crossmine.CrossMineDataManager;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RefreshCrossMineAllianceEvent extends ScheduleEvent {
    private long allianceId;

    public RefreshCrossMineAllianceEvent(long allianceId) {
        super(0);
        this.allianceId = allianceId;
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        int crossServerId = CrossMineDataManager.instance.getMineServerId();
        if (crossServerId == 0) {
            LoggerService.debug("RefreshCrossMineAllianceEvent can not find cross server!");
            return;
        }
        
        CrossMineLocalService.instance.updateCrossMineAlliance(allianceId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + allianceId;
    }

}
