package com.camelgames.expeditionwarserver.world;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.rpc.ExpeditionCommonResponse;
import com.camelgames.expeditionwarserver.schedule.batch.ExpeditionBatchSyncTowerEvent;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.google.common.collect.Maps;

public class ExpeditionTowerUser {

    private long id;
    private Map<Long, Long> troops = new ConcurrentHashMap<Long, Long>();

    public ExpeditionTowerUser(long id) {
        this.id = id;
    }

    public void addWatchingTroop(ExpeditionWarTroop troopInfo) {
        // ExpeditionCommonResponse.addUpdateView(this.id, ExpeditionViewService.instance.createWatcherView(this.id, troopInfo));
        ViewWatcher wat = ExpeditionViewService.instance.createWatcherView(this.id, troopInfo);
        if (wat != null) {
            ExpeditionBatchSyncTowerEvent.delaySync(this.id, wat);
        }
        this.troops.put(troopInfo.getId(), troopInfo.getUserId());
    }

    public void removeWatchingTroop(long troopId) {
        // ExpeditionCommonResponse.addDeleteView(this.id, ViewWatcher.class, troopId);
        ExpeditionBatchSyncTowerEvent.delaySync(this.id, troopId);
        this.troops.remove(troopId);
    }

    public void clear() {
        for (long troopId : this.troops.keySet()) {
            // ExpeditionCommonResponse.addDeleteView(this.id, ViewWatcher.class, troopId);
            ExpeditionBatchSyncTowerEvent.delaySync(this.id, troopId);
        }
        this.troops.clear();
    }

    public Map<Long, Long> getTroops() {
        return Maps.newHashMap(this.troops);
    }

}
