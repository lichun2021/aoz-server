package com.camelgames.legendwarserver.world;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.rpc.LegendCommonResponse;
import com.camelgames.legendwarserver.schedule.batch.LegendBatchSyncTowerEvent;
import com.camelgames.legendwarserver.service.LegendViewService;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.google.common.collect.Maps;

public class LegendTowerUser {

    private long id;
    private Map<Long, Long> troops = new ConcurrentHashMap<Long, Long>();

    public LegendTowerUser(long id) {
        this.id = id;
    }

    public void addWatchingTroop(LegendWarTroop troopInfo) {
        if (troopInfo.getMarchType() == MarchType.attackWaterMonster || troopInfo.getMarchType() == MarchType.attackLegendMonster)
            return;
//        LegendCommonResponse.addUpdateView(this.id, LegendViewService.instance.createWatcherView(this.id, troopInfo));
        ViewWatcher wat = LegendViewService.instance.createWatcherView(this.id, troopInfo);
        if(wat != null) {
            LegendBatchSyncTowerEvent.delaySync(this.id, wat);
        }
        this.troops.put(troopInfo.getId(), troopInfo.getUserId());
    }

    public void removeWatchingTroop(long troopId) {
//        LegendCommonResponse.addDeleteView(this.id, ViewWatcher.class, troopId);
        LegendBatchSyncTowerEvent.delaySync(this.id, troopId);
        this.troops.remove(troopId);
    }

    public void clear() {
        for (long troopId : this.troops.keySet()) {
            LegendBatchSyncTowerEvent.delaySync(this.id, troopId);
//            LegendCommonResponse.addDeleteView(this.id, ViewWatcher.class, troopId);
        }
        this.troops.clear();
    }

    public Map<Long, Long> getTroops() {
        return Maps.newHashMap(this.troops);
    }

}
