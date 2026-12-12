package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.tools.Time;

public class AllianceBountyActivityMatchServerEvent extends ScheduleEvent {
    long activityId;
    
    public AllianceBountyActivityMatchServerEvent(long activityId, long delay) {
        super(delay);
        LoggerService.debug("AllianceBountyActivityMatchServerEvent activity {} delay {}", activityId, delay);
        this.activityId = activityId;
    }

    @Override
    public void exec() {
        AllianceBountyActivityManager.instance.matchServer(activityId);
        if (!AllianceBountyActivityManager.instance.isStartActivity(activityId)) {
            ScheduleEventManager.instance.submit(new AllianceBountyActivityMatchServerEvent(activityId, Time.Minute));
        }
    }

}
