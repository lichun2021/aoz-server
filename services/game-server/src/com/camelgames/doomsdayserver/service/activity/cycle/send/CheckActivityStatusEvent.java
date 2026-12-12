package com.camelgames.doomsdayserver.service.activity.cycle.send;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.tools.Time;

public class CheckActivityStatusEvent extends ScheduleEvent {
    private ActivityManager manager;

    public CheckActivityStatusEvent(ActivityManager manager) {
        this.manager = manager;
    }

    @Override
    public void exec() {
    	long startTime = Time.nowLong();
        LoggerService.debug("CheckActivityStatusEvent :type ={} start...", (manager == null ? null : manager.getType()));
        try {
            manager.checkStatus();
        } catch (Throwable e) {
            LoggerService.error("CheckActivityStatusEvent error manager:" + (manager == null ? null : manager.getType()), e);

        }
        LoggerService.debug("CheckActivityStatusEvent type ={} finished...", (manager == null ? null : manager.getType()));
        long endTime = Time.nowLong();
        if (endTime - startTime > Time.Minute) {
            // LoadActivityEvent 1分钟执行一次,如果checkStatus时间大于1分钟就需要优化
            LoggerService.debug("CheckActivityStatusEvent type ={} gt1...", (manager == null ? null : manager.getType()));
        }
    }

    @Override
    public String getId() {
        return String.format("%s_%s", this.getClass().getName(), manager.getType().name());
    }

}