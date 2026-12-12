package com.camelgames.alliancebattleserver.schedule;

import java.util.List;

import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.world.WorldWatchingBattleManager;

public class WatchingBattleBroadRecordChecker extends ScheduleEvent {
    @Override
    public void exec() {
        List<Long> allWatchingWars = WorldWatchingBattleManager.instance.getAllWatchingBattle();
        for (Long warId : allWatchingWars) {
            RequestContext.addOuterEvent(new WatchingBattleBroadcastEvent(warId));
        }

    }

}
