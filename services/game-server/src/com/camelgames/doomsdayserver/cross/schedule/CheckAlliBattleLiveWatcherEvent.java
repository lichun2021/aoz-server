package com.camelgames.doomsdayserver.cross.schedule;

import com.camelgames.doomsdayserver.cross.AlliBattleWatcherManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;

public class CheckAlliBattleLiveWatcherEvent extends ScheduleEvent {

    @Override
    public void exec() {
        AlliBattleWatcherManager.checkWatchers();
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

}
