package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.HotSaleManager;

public class RefreshHotSaleEvent extends ScheduleEvent {
    long activityId;

    public RefreshHotSaleEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
        LoggerService.debug("create refreshHotSaleEvent! id={}, delay={}", activityId, delay);
    }

    @Override
    public String getId() {
        return String.format("%s%d", this.getClass().getName(), activityId);
    }

    @Override
    public void exec() {
        LoggerService.debug("exec refreshHotSaleEvent! id={}", activityId);
        HotSaleManager.instance.forceUpdate();
    }
}
