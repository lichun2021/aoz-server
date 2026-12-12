package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;

public class ValleyWarRetreatItemEvent extends ScheduleEvent {

    public ValleyWarRetreatItemEvent() {
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ValleyWarService.instance.valleyWarRetreatItem();

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
