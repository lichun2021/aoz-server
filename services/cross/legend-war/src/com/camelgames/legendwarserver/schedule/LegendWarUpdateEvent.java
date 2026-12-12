package com.camelgames.legendwarserver.schedule;

import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.world.WorldLegendMapRegionManager;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class LegendWarUpdateEvent extends LegendScheduleEvent {

    private long warId;

    public LegendWarUpdateEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        try {
            LegendWar war = LegendService.instance.findLegendWar(warId);
            if (war == null) {
                LoggerService.debug("legend_war " + warId + " is null");
                return;
            } else {
                LegendWarStatus cur = war.getStatus();
                if (cur == LegendWarStatus.Cancel)
                    return;

                long now = Time.nowLong();
                if (now < war.getFight1() * Time.Second) {
                    cur = LegendWarStatus.Wait1;
                } else if (now < war.getFight1End() * Time.Second) {
                    cur = LegendWarStatus.Fight1;
                } else if (now < war.getFight2() * Time.Second) {
                    cur = LegendWarStatus.Wait2;
                } else if (now < war.getFight2End() * Time.Second) {
                    cur = LegendWarStatus.Fight2;
                } else if (now < war.getFight3() * Time.Second) {
                    cur = LegendWarStatus.Wait3;
                } else if (now < war.getFight3End() * Time.Second) {
                    cur = LegendWarStatus.Fight3;
                } else if (now < war.getFight4() * Time.Second) {
                    cur = LegendWarStatus.Wait4;
                } else if (now < war.getFight4End() * Time.Second) {
                    cur = LegendWarStatus.Fight4;
                } else if (now < war.getEndTime() * Time.Second) {
                    cur = LegendWarStatus.WaitFinish;
                } else if (war.getEndTime() * Time.Second <= now) {
                    cur = LegendWarStatus.Finish;
                }
                if (war.getStatus() != cur) {
                    LoggerService.debug("legend_war " + warId + " update status event, old:" + war.getStatus().name() + " new:" + cur.name());
                    war.setStatus(cur);
                    LegendService.instance.updateLegendWar(war);
                    if (cur.inFight()) {
                        WorldLegendMapRegionManager.getInstance(warId).refreshRandomNode();
                    }
                }
            }
        } catch (Throwable e) {
            LoggerService.error("update legend_war " + warId + " error", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
