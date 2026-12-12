package com.camelgames.royalwarserver.world;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalOptimizeManager;

public class RoyalMarchingTroopManager extends WorldRoyalEntityProcessor<RoyalMarchingTroop> {
    ConcurrentHashMap<Long, RoyalMarchingTroop> marchingTroops = new ConcurrentHashMap<Long, RoyalMarchingTroop>();

    private long warId;
    private int battleField;

    public RoyalMarchingTroopManager(long warId, int battleField) {
        this.warId = warId;
        this.battleField = battleField;
    }

    public RoyalMarchingTroop getTroop(long id, boolean readOnly) {
        RoyalMarchingTroop troop = WorldRoyalEntityManager.instance.getEntity(RoyalMarchingTroop.class, id, this.warId, this.battleField);
        if (troop == null) {
            return null;
        }
        return troop.begin(readOnly);
    }

    public RoyalMarchingTroop getTroopRead(long id) {
        return getTroop(id, true);
    }

    public RoyalMarchingTroop getTroopWrite(long id) {
        return getTroop(id, false);
    }

    public ConcurrentHashMap<Long, RoyalMarchingTroop> getTroops() {
        return marchingTroops;
    }

    @Override
    protected void add(RoyalMarchingTroop troop) {
        marchingTroops.put(troop.getId(), troop);

        Set<RoyalMapZone> mapZones = WorldRoyalMapManager.instance.getMapZonesNearByPath(troop.getFrom(), troop.getTo(), troop.getPathNodes(),troop.getWarId(), troop.getBattleField());
        for (RoyalMapZone zone : mapZones) {
            zone.addTroop(troop.id);
        }
        List<Long> watcherIds = WorldRoyalMapManager.instance.findWatchersWithPath(mapZones, troop.getFrom(), troop.getTo(), troop.getPathNodes(), troop.getWarId(), troop.getBattleField());
        LoggerService.debug("RoyalMarchingTroopManager add troop:{},userId:{},watcherIds:{}",troop.getId(),troop.getUserId(),watcherIds);
        RoyalOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, true);
    }

    @Override
    protected void update(RoyalMarchingTroop troop) {
        troop.getSource().copyFrom(troop);
        if (troop.isNeedSync()) {
            Set<RoyalMapZone> mapZones = WorldRoyalMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId(), troop.getBattleField());
            List<Long> watcherIds = WorldRoyalMapManager.instance.findWatchersWithPath(mapZones, troop.getFrom(), troop.getTo(), troop.getPathNodes(), troop.getWarId(), troop.getBattleField());
            RoyalOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, true);
        }
    }

    @Override
    protected void delete(RoyalMarchingTroop troop) {
        marchingTroops.remove(troop.getId());
        Set<RoyalMapZone> mapZones = WorldRoyalMapManager.instance.getMapZonesNearByLine(troop.getFrom(), troop.getTo(), troop.getWarId(), troop.getBattleField());
        for (RoyalMapZone zone : mapZones) {
            zone.removeTroop(troop.id);
        }
        List<Long> watcherIds = WorldRoyalMapManager.instance.findWatchersWithPath(mapZones, troop.getFrom(), troop.getTo(), troop.getPathNodes(), troop.getWarId(), troop.getBattleField());
        RoyalOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, false);
    }

    @Override
    protected RoyalMarchingTroop get(long id) {
        return marchingTroops.get(id);
    }

    public static RoyalMarchingTroopManager getInstance(long warId, int battleField) {
        return WorldRoyalEntityManager.instance.getProcessor(RoyalMarchingTroop.class, warId, battleField);
    }

    @Override
    protected long getWarId() {
        return this.warId;
    }

    @Override
    protected int getBattleField() {
        return this.battleField;
    }
}
