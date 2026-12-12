package com.camelgames.legendwarserver.world;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.legendwarserver.service.LegendOptimizeManager;

public class LegendMarchingTroopManager extends WorldLegendEntityProcessor<LegendMarchingTroop> {
    ConcurrentHashMap<Long, LegendMarchingTroop> marchingTroops = new ConcurrentHashMap<Long, LegendMarchingTroop>();

    private long warId;

    public LegendMarchingTroopManager(long warId) {
        this.warId = warId;
    }

    public LegendMarchingTroop getTroop(long id, boolean readOnly) {
        LegendMarchingTroop troop = WorldLegendEntityManager.instance.getEntity(LegendMarchingTroop.class, id, this.warId);
        if (troop == null) {
            return null;
        }
        return troop.begin(readOnly);
    }

    public LegendMarchingTroop getTroopRead(long id) {
        return getTroop(id, true);
    }

    public LegendMarchingTroop getTroopWrite(long id) {
        return getTroop(id, false);
    }

    public ConcurrentHashMap<Long, LegendMarchingTroop> getTroops() {
        return marchingTroops;
    }

    @Override
    protected void add(LegendMarchingTroop troop) {
        marchingTroops.put(troop.getId(), troop);

        Set<LegendMapZone> mapZones = WorldLegendMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId());
        for (LegendMapZone zone : mapZones) {
            zone.addTroop(troop.id);
        }
        List<Long> watcherIds = WorldLegendMapManager.instance.findWatchersWithLine(mapZones, troop.getFrom(), troop.getTo(), troop.getWarId());
        LegendOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, true);
    }

    @Override
    protected void update(LegendMarchingTroop troop) {
        troop.getSource().copyFrom(troop);
        if (troop.isNeedSync()) {
            Set<LegendMapZone> mapZones = WorldLegendMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId());
            List<Long> watcherIds = WorldLegendMapManager.instance.findWatchersWithLine(mapZones, troop.getFrom(), troop.getTo(), troop.getWarId());
            LegendOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, true);
        }
    }

    @Override
    protected void delete(LegendMarchingTroop troop) {
        marchingTroops.remove(troop.getId());
        Set<LegendMapZone> mapZones = WorldLegendMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId());
        for (LegendMapZone zone : mapZones) {
            zone.removeTroop(troop.id);
        }
        List<Long> watcherIds = WorldLegendMapManager.instance.findWatchersWithLine(mapZones, troop.getFrom(), troop.getTo(), troop.getWarId());
        LegendOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, false);
    }

    @Override
    protected LegendMarchingTroop get(long id) {
        return marchingTroops.get(id);
    }

    public static LegendMarchingTroopManager getInstance(long warId) {
        return WorldLegendEntityManager.instance.getProcessor(LegendMarchingTroop.class, warId);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

}
