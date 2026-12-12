package com.camelgames.doomsdayserver.nppa.schedule;

import com.camelgames.doomsdayserver.nppa.NppaDataManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;

public class LoadNppaDataEvent extends ScheduleEvent {

    public LoadNppaDataEvent() {
        super(0);
    }

    @Override
    public void exec() {
        NppaDataManager.instance.loadData();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
