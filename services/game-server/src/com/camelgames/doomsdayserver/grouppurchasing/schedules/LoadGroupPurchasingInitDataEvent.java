package com.camelgames.doomsdayserver.grouppurchasing.schedules;

import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;

public class LoadGroupPurchasingInitDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        GroupPurchasingDataManager.instance.loadInitData();
    }
    
    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
