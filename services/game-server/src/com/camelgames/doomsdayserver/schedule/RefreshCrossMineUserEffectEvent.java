package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.crossmine.CrossMineDataManager;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RefreshCrossMineUserEffectEvent extends ScheduleEvent {
    private long userId;
    public RefreshCrossMineUserEffectEvent(long userId) {
        super(0);
        this.userId = userId;
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        int crossServerId = CrossMineDataManager.instance.getMineServerId();
        if (crossServerId == 0) {
            LoggerService.debug("RefreshCrossMineUserBaseEvent can not find cross server!");
            return;
        }
        
        CrossMineLocalService.instance.updateCrossMineUserEffect(userId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId;
    }

}
