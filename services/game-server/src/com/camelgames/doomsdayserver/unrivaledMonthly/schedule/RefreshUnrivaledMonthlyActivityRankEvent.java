package com.camelgames.doomsdayserver.unrivaledMonthly.schedule;

import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.unrivaledMonthly.UnrivaledMonthlyDBToolManager;

public class RefreshUnrivaledMonthlyActivityRankEvent extends ScheduleEvent {

    public RefreshUnrivaledMonthlyActivityRankEvent() {
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

    @Override
    public void exec() {
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf != null) {
            UnrivaledMonthlyDBToolManager.instance.refreshRankMap(conf.getBase().getId(), conf.getGroupId(), conf.getRankMinScore());
        }
    }
}
