package com.camelgames.doomsdayserver.giveflower.schedule;

import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerDBToolManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;

public class RefreshCrossDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getCurrentViewActConf();
        if (conf != null) {
            if (conf.getBase().isValid()) {
                GiveFlowerDBToolManager.instance.refreshGiveFlowerActivityView(conf.id(), conf.getGroupId());
            }
        } else {
            GiveFlowerDBToolManager.instance.cleanData();
        }
    }
}
