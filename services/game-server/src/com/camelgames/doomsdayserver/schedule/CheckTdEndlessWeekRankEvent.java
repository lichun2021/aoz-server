package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.service.TowerDefenceService;

//联盟boss活动事件处理

/**
 * 周检查无尽塔防事件
 */
public class CheckTdEndlessWeekRankEvent extends ScheduleEvent {

    public CheckTdEndlessWeekRankEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            TowerDefenceService.instance.checkWeekRank();
        }
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }

}
