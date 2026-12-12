package com.camelgames.doomsdayserver.survivalwar.schedules;

import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarRankManager;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.tools.Time;

public class SurvivalWarUpdateRankEvent extends ScheduleEvent {

    @Override
    public void exec() {
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            return;
        }
        long begin = Time.nowLong();
        SurvivalWarRankManager.instance.refreshRank(survivalAct.getActId());
        LoggerService.debug("SurvivalWarUpdateRankEvent activity id {} refresh rank cost time:{}ms", survivalAct.getActId(), (Time.nowLong() - begin));
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
