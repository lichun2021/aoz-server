package com.camelgames.legendwarserver.schedule;

import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.service.LegendRallyService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;

public class LegendStartRallyMarchEvent extends LegendScheduleEvent {
    long troopId;
    long userId;
    long fromNodeId;
    long warId;

    @Override
    public void exec() {
        LegendMapNodeManager.getInstance(warId).lockNode(fromNodeId);
        LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
        if (troopInfo != null) {
            LegendRallyService.instance.startRallyMarch(troopInfo);
        }
    }

    public LegendStartRallyMarchEvent(long userId, long troopId, long fromNodeId, int rallyTime, long warId) {
        super(rallyTime);
        this.userId = userId;
        this.troopId = troopId;
        this.fromNodeId = fromNodeId;
        this.warId = warId;
    }

    @Override
    public void onFailed(Throwable e) {
        LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
        LegendTroopService.instance.safeRemove(troopInfo);
    }
}
