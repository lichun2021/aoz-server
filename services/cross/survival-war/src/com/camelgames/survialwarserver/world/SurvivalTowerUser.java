package com.camelgames.survialwarserver.world;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.schedule.batch.SurvivalBatchSyncTowerEvent;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.google.common.collect.Maps;

public class SurvivalTowerUser {

    private long id;
    private Map<Long, Long> troops = new ConcurrentHashMap<Long, Long>();

    public SurvivalTowerUser(long id) {
        this.id = id;
    }

    public void addWatchingTroop(SurvivalWarTroop troopInfo) {
        if (troopInfo.getMarchType() == MarchType.attackWaterMonster)
            return;
        ViewWatcher wat = SurvivalViewService.instance.createWatcherView(this.id, troopInfo);
        if(wat != null) {
            SurvivalBatchSyncTowerEvent.delaySync(this.id, wat);
        }
        this.troops.put(troopInfo.getId(), troopInfo.getUserId());
    }

    public void removeWatchingTroop(long troopId) {
        SurvivalBatchSyncTowerEvent.delaySync(this.id, troopId);
        this.troops.remove(troopId);
    }

    public void clear() {
        for (long troopId : this.troops.keySet()) {
            SurvivalBatchSyncTowerEvent.delaySync(this.id, troopId);
        }
        this.troops.clear();
    }

    public Map<Long, Long> getTroops() {
        return Maps.newHashMap(this.troops);
    }

}
