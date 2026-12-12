package com.camelgames.doomsdayserver.buildActivity.schedules;

import com.camelgames.doomsdayserver.buildActivity.BuildActivityDataManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;

public class LoadBuildActivityInitDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        BuildActivityDataManager.instance.loadInitData();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
