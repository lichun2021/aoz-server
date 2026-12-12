package com.camelgames.doomsdayserver.royalwar.schedules;

import com.camelgames.doomsdayserver.royalwar.RoyalWarDataManager;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.tools.Time;

public class RoyalWarRankRefreshEvent extends ScheduleEvent {
    private long lastRefreshTime;

    @Override
    public void exec() {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if (war == null || Time.nowInt() > war.getEndviewTime()) {
            return;
        }
        if (lastRefreshTime == 0 || Time.nowLong() >= lastRefreshTime + Time.Minute * 1) {
            RoyalWarDataManager.instance.refreshRank(war.getId());
            lastRefreshTime = Time.nowLong();
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }
}
