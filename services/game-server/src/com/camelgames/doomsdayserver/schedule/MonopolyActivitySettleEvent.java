package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.activity.common.MonopolyActInfo;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MonopolyService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.MonopolyManager;
import com.camelgames.tools.Time;

public class MonopolyActivitySettleEvent extends ScheduleEvent {

    private long activityId;

    public MonopolyActivitySettleEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @Override
    public void exec() {
        MonopolyConf conf = MonopolyManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.error("Monopoly activity conf is null, id={}", activityId);
            return;
        }
        MonopolyActInfo info = MonopolyService.instance.getOrCreateMonopolyActInfo(activityId);
        if (info.getSettleTime() == 0) {
            LoggerService.debug("MonopolyActivitySettleEvent start...");
            MonopolyService.instance.settleActivity(activityId);
            info.setSettleTime(Time.nowInt());
            ActivityService.instance.update(info);
            LoggerService.debug("MonopolyActivitySettleEvent end...");
        }
    }
}
