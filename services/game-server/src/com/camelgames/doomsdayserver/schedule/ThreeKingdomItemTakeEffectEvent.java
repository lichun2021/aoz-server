package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;

public class ThreeKingdomItemTakeEffectEvent extends ScheduleEvent {

    public ThreeKingdomItemTakeEffectEvent() {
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
        ThreeKingdomService.instance.threeKingdomItemTakeEffect();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
