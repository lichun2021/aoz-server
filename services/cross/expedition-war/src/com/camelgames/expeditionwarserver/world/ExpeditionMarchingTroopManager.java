package com.camelgames.expeditionwarserver.world;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.expeditionwarserver.service.ExpeditionOptimizeManager;

public class ExpeditionMarchingTroopManager extends WorldExpeditionEntityProcessor<ExpeditionMarchingTroop> {
    ConcurrentHashMap<Long, ExpeditionMarchingTroop> marchingTroops = new ConcurrentHashMap<Long, ExpeditionMarchingTroop>();

    private long warId;

    public ExpeditionMarchingTroopManager(long warId) {
        this.warId = warId;
    }

    public ExpeditionMarchingTroop getTroop(long id, boolean readOnly) {
        ExpeditionMarchingTroop troop = WorldExpeditionEntityManager.instance.getEntity(ExpeditionMarchingTroop.class, id, this.warId);
        if (troop == null) {
            return null;
        }
        return troop.begin(readOnly);
    }

    public ExpeditionMarchingTroop getTroopRead(long id) {
        return getTroop(id, true);
    }

    public ExpeditionMarchingTroop getTroopWrite(long id) {
        return getTroop(id, false);
    }

    public ConcurrentHashMap<Long, ExpeditionMarchingTroop> getTroops() {
        return marchingTroops;
    }

    @Override
    protected void add(ExpeditionMarchingTroop troop) {
        marchingTroops.put(troop.getId(), troop);

        Set<ExpeditionMapZone> mapZones = WorldExpeditionMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId());
        for (ExpeditionMapZone zone : mapZones) {
            zone.addTroop(troop.id);
        }
        List<Long> watcherIds = WorldExpeditionMapManager.instance.findWatchersWithLine(mapZones, troop.getFrom(), troop.getTo(), troop.getWarId());
        ExpeditionOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, true);
    }

    @Override
    protected void update(ExpeditionMarchingTroop troop) {
        troop.getSource().copyFrom(troop);
        if (troop.isNeedSync()) {
            Set<ExpeditionMapZone> mapZones = WorldExpeditionMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId());
            List<Long> watcherIds = WorldExpeditionMapManager.instance.findWatchersWithLine(mapZones, troop.getFrom(), troop.getTo(), troop.getWarId());
            ExpeditionOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, true);
        }
    }

    @Override
    protected void delete(ExpeditionMarchingTroop troop) {
        marchingTroops.remove(troop.getId());
        Set<ExpeditionMapZone> mapZones = WorldExpeditionMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId());
        for (ExpeditionMapZone zone : mapZones) {
            zone.removeTroop(troop.id);
        }
        List<Long> watcherIds = WorldExpeditionMapManager.instance.findWatchersWithLine(mapZones, troop.getFrom(), troop.getTo(), troop.getWarId());
        ExpeditionOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, false);
    }

    @Override
    protected ExpeditionMarchingTroop get(long id) {
        return marchingTroops.get(id);
    }

    public static ExpeditionMarchingTroopManager getInstance(long warId) {
        return WorldExpeditionEntityManager.instance.getProcessor(ExpeditionMarchingTroop.class, warId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

}
