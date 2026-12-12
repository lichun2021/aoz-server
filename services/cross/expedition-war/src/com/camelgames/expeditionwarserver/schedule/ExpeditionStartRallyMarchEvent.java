package com.camelgames.expeditionwarserver.schedule;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.service.ExpeditionRallyService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;

public class ExpeditionStartRallyMarchEvent extends ExpeditionScheduleEvent {
    long troopId;
    long userId;
    long fromNodeId;
    long warId;

    @Override
    public void exec() {
        ExpeditionMapNodeManager.getInstance(warId).lockNode(fromNodeId);
        ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
        if (troopInfo != null) {
            ExpeditionRallyService.instance.startRallyMarch(troopInfo);
        }
    }

    public ExpeditionStartRallyMarchEvent(long userId, long troopId, long fromNodeId, int rallyTime, long warId) {
        super(rallyTime);
        this.userId = userId;
        this.troopId = troopId;
        this.fromNodeId = fromNodeId;
        this.warId = warId;
    }

    @Override
    public void onFailed(Throwable e) {
        ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
        ExpeditionTroopService.instance.safeRemove(troopInfo);
    }
}
