package com.camelgames.doomsdayserver.world;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums.MarchType;

public class MarchingTroopManager extends WorldEntityProcessor<MarchingTroop> {
    ConcurrentHashMap<Long, MarchingTroop> marchingTroops = new ConcurrentHashMap<Long, MarchingTroop>();

    MarchingTroop getTroop(long id, boolean readOnly) {
        MarchingTroop troop = WorldEntityManager.instance.getEntity(MarchingTroop.class, id);
        if (troop == null) {
            return null;
        }
        return troop.begin(readOnly);
    }

    public MarchingTroop getTroopRead(long id) {
        return getTroop(id, true);
    }

    public MarchingTroop getTroopWrite(long id) {
        return getTroop(id, false);
    }

    public ConcurrentHashMap<Long, MarchingTroop> getTroops() {
        return marchingTroops;
    }

    @Override
    protected void add(MarchingTroop troop) {
        marchingTroops.put(troop.getId(), troop);

        Set<MapZone> mapZones = WorldMapManager.instance.getMapZonesNearByPath(troop.getFrom(), troop.getTo(), troop.getPathNodes());
        for (MapZone zone : mapZones) {
            zone.addTroop(troop.id);
        }
        List<Long> watcherIds = WorldMapManager.instance.findWatchersWithPath(mapZones, troop.getFrom(), troop.getTo(), troop.getPathNodes());
        CrossOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, true);
    }

    @Override
    protected void update(MarchingTroop troop) {
        troop.getSource().copyFrom(troop);
        if (troop.isNeedSync()) {
            Set<MapZone> mapZones = WorldMapManager.instance.getMapZonesNearByPath(troop.getFrom(), troop.getTo(), troop.getPathNodes());
            List<Long> watcherIds = WorldMapManager.instance.findWatchersWithPath(mapZones, troop.getFrom(), troop.getTo(), troop.getPathNodes());
            CrossOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, true);
        }
    }

    @Override
    protected void delete(MarchingTroop troop) {
        marchingTroops.remove(troop.getId());
        Set<MapZone> mapZones = WorldMapManager.instance.getMapZonesNearByPath(troop.getFrom(), troop.getTo(), troop.getPathNodes());
        for (MapZone zone : mapZones) {
            zone.removeTroop(troop.id);
        }
        List<Long> watcherIds = WorldMapManager.instance.findWatchersWithPath(mapZones, troop.getFrom(), troop.getTo(), troop.getPathNodes());
        CrossOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, false);        
    }

    @Override
    protected MarchingTroop get(long id) {
        return marchingTroops.get(id);
    }

    public static MarchingTroopManager getInstance() {
        return WorldEntityManager.instance.getProcessor(MarchingTroop.class);
    }

    /**
     * 直接返回 正在行军部队的MarchType,
     * 
     * 因为部队的marchType不会改变
     * 
     * 这个实现不需要执行worldEntity正常操作的数据拷贝
     * 
     * @param troopId
     * 
     * @return
     */
    public MarchType getMarchTroopType(long troopId) {
        MarchingTroop t = this.marchingTroops.get(troopId);
        return t != null ? t.getMarchType() : null;
    }

}
