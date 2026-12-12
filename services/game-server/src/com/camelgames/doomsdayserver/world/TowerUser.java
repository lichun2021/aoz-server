package com.camelgames.doomsdayserver.world;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncTowerEvent;
import com.camelgames.doomsdayserver.service.ViewService;
import com.google.common.collect.Maps;

public class TowerUser {

    private long id;
    private Map<Long, Long> troops = new ConcurrentHashMap<Long, Long>();

    public TowerUser(long id) {
        this.id = id;
    }

    public void addWatchingTroop(TroopInfo troopInfo) {
        if (troopInfo.getMarchType() == MarchType.crownMarch || troopInfo.getMarchType() == MarchType.attackAllianceNpc || troopInfo.getMarchType() == MarchType.attackWaterMonster || troopInfo
                .getMarchType() == MarchType.visitNpc || troopInfo.getMarchType() == MarchType.challengeNpc4 || troopInfo.getMarchType() == MarchType.attackNpc6 || troopInfo
                        .getMarchType() == MarchType.remKill || troopInfo.getMarchType() == MarchType.attackSummonMonster || troopInfo.getMarchType() == MarchType.attackPveChapter)
            return;
        ViewWatcher wat = ViewService.instance.createWatcherView(this.id, troopInfo);
        if (wat != null) {
            BatchSyncTowerEvent.delaySync(this.id, wat);
        }

        this.troops.put(troopInfo.getId(), troopInfo.getUserId());
    }

    public void removeWatchingTroop(long troopId) {
        BatchSyncTowerEvent.delaySync(this.id, troopId);
        this.troops.remove(troopId);
    }

    public void removeWatchingTroop(Set<Long> troopIds) {
        BatchSyncTowerEvent.delaySync(this.id, troopIds);
        for (long troopId : troopIds) {
            this.troops.remove(troopId);
        }
    }

    public void clear() {
        for (long troopId : this.troops.keySet()) {
            BatchSyncTowerEvent.delaySync(this.id, troopId);
        }
        this.troops.clear();
    }

    public Map<Long, Long> getTroops() {
        return Maps.newHashMap(this.troops);
    }

}
