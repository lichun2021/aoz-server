package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;

public class ThreeKingdomRetreatItemEvent extends ScheduleEvent {

    public ThreeKingdomRetreatItemEvent() {
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if (act == null) {
            return;
        }
        ThreeKingdomService.instance.tkWarRetreatItem();

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
