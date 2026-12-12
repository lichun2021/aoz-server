package com.camelgames.survialwarserver.world;

import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalOptimizeManager;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SurvivalMarchingTroopManager extends WorldSurvivalEntityProcessor<SurvivalMarchingTroop> {
    ConcurrentHashMap<Long, SurvivalMarchingTroop> marchingTroops = new ConcurrentHashMap<Long, SurvivalMarchingTroop>();

    private long warId;

    public SurvivalMarchingTroopManager(long warId) {
        this.warId = warId;
    }

    public SurvivalMarchingTroop getTroop(long id, boolean readOnly) {
        SurvivalMarchingTroop troop = WorldSurvivalEntityManager.instance.getEntity(SurvivalMarchingTroop.class, id, this.warId);
        if (troop == null) {
            return null;
        }
        return troop.begin(readOnly);
    }

    public SurvivalMarchingTroop getTroopRead(long id) {
        return getTroop(id, true);
    }

    public SurvivalMarchingTroop getTroopWrite(long id) {
        return getTroop(id, false);
    }

    public ConcurrentHashMap<Long, SurvivalMarchingTroop> getTroops() {
        return marchingTroops;
    }

    @Override
    protected void add(SurvivalMarchingTroop troop) {
        marchingTroops.put(troop.getId(), troop);

        Set<SurvivalMapZone> mapZones = WorldSurvivalMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId());
        for (SurvivalMapZone zone : mapZones) {
            zone.addTroop(troop.id);
        }
        List<Long> watcherIds = WorldSurvivalMapManager.instance.findWatchersWithLine(mapZones, troop.getFrom(), troop.getTo(), troop.getWarId());
        LoggerService.trace("SurvivalMarchingTroop manager add mapZone {} watcherID {}", mapZones.toString(), watcherIds);
        SurvivalOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, true);
    }

    @Override
    protected void update(SurvivalMarchingTroop troop) {
        troop.getSource().copyFrom(troop);
        if (troop.isNeedSync()) {
            Set<SurvivalMapZone> mapZones = WorldSurvivalMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId());
            List<Long> watcherIds = WorldSurvivalMapManager.instance.findWatchersWithLine(mapZones, troop.getFrom(), troop.getTo(), troop.getWarId());
            LoggerService.trace("SurvivalMarchingTroop manager update mapZone {} watcherID {}", mapZones.toString(), watcherIds);
            SurvivalOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, true);
        }
    }

    @Override
    protected void delete(SurvivalMarchingTroop troop) {
        marchingTroops.remove(troop.getId());
        Set<SurvivalMapZone> mapZones = WorldSurvivalMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId());
        for (SurvivalMapZone zone : mapZones) {
            zone.removeTroop(troop.id);
        }
        List<Long> watcherIds = WorldSurvivalMapManager.instance.findWatchersWithLine(mapZones, troop.getFrom(), troop.getTo(), troop.getWarId());
        SurvivalOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, false);
    }

    @Override
    protected SurvivalMarchingTroop get(long id) {
        return marchingTroops.get(id);
    }

    public static SurvivalMarchingTroopManager getInstance(long warId) {
        return WorldSurvivalEntityManager.instance.getProcessor(SurvivalMarchingTroop.class, warId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

}
