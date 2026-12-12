package com.camelgames.legendwarserver.schedule;

import com.camelgames.legendwarserver.Bootstrap;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.world.WorldLegendMapRegionManager;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;

public class LegendRefreshAllRamdonNodeEvent extends LegendScheduleEvent {

    private final long warId;

    public LegendRefreshAllRamdonNodeEvent(long warId) {
        this.warId = warId;
    }

    @Override
    public void exec() {
        try {
            if (!Bootstrap.isStarted())
                return;
            LegendWar war = LegendService.instance.findLegendWar(warId);
            if (war != null && war.inBattleServer() && war.inFight()) {
                WorldLegendMapRegionManager.getInstance(warId).refreshRandomNode();
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public void onFailed(Throwable e) {

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
