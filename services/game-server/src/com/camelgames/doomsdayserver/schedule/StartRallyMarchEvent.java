package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.world.MapNodeManager;

public class StartRallyMarchEvent extends ScheduleEvent {
    long troopId;
    long userId;
    long fromNodeId;

    @Override
    public void exec() {
        MapNodeManager.getInstance().lockNode(fromNodeId);
        TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, troopId);
        if (troopInfo != null) {
            AllianceRallyService.instance.startRallyMarch(troopInfo);
        }
    }

    public StartRallyMarchEvent(long userId, long troopId, long fromNodeId, int rallyTime) {
        super(rallyTime);
        this.userId = userId;
        this.troopId = troopId;
        this.fromNodeId = fromNodeId;
    }

    @Override
    public void onFailed(Throwable e) {
        LoggerService.error("start rally march faild! user={}, troop={}, fromnode={}", userId, troopId, fromNodeId);
        TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, troopId);
        TroopService.instance.safeRemove(troopInfo);
    }
}
