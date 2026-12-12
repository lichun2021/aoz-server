package com.camelgames.doomsdayserver.threekingdom.schedules;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;

public class LoadThreeKingdomInitDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        ThreeKingdomDataManager.instance.loadInitData();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
