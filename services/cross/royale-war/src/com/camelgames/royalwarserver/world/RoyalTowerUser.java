package com.camelgames.royalwarserver.world;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.schedule.batch.RoyalBatchSyncTowerEvent;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.google.common.collect.Maps;

public class RoyalTowerUser {

    private long id;
    private Map<Long, Long> troops = new ConcurrentHashMap<Long, Long>();

    public RoyalTowerUser(long id) {
        this.id = id;
    }

    public void addWatchingTroop(RoyalWarTroop troopInfo) {
        if (troopInfo.getMarchType() == MarchType.attackWaterMonster || troopInfo.getMarchType() == MarchType.attackRoyalMonster)
            return;
//        RoyalCommonResponse.addUpdateView(this.id, RoyalViewService.instance.createWatcherView(this.id, troopInfo));
        ViewWatcher wat = RoyalViewService.instance.createWatcherView(this.id, troopInfo);
        if(wat != null) {
            RoyalBatchSyncTowerEvent.delaySync(this.id, wat);
        }
        this.troops.put(troopInfo.getId(), troopInfo.getUserId());
    }

    public void removeWatchingTroop(long troopId) {
//        RoyalCommonResponse.addDeleteView(this.id, ViewWatcher.class, troopId);
        RoyalBatchSyncTowerEvent.delaySync(this.id, troopId);
        this.troops.remove(troopId);
    }

    public void clear() {
        for (long troopId : this.troops.keySet()) {
            RoyalBatchSyncTowerEvent.delaySync(this.id, troopId);
//            RoyalCommonResponse.addDeleteView(this.id, ViewWatcher.class, troopId);
        }
        this.troops.clear();
    }

    public Map<Long, Long> getTroops() {
        return Maps.newHashMap(this.troops);
    }

}
