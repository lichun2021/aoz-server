package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;

public class AlliancePortalManager extends WorldEntityProcessor<PortalLine> {
    public static AlliancePortalManager instance;
    ConcurrentHashMap<Long, PortalLine> portalLines = new ConcurrentHashMap<Long, PortalLine>();

    public AlliancePortalManager() {
        instance = this;
    }

    PortalLine getPortal(long id, boolean readOnly) {
        PortalLine line = WorldEntityManager.instance.getEntity(PortalLine.class, id);
        if (line == null) {
            return null;
        }
        return line.begin(readOnly);
    }

    public PortalLine getPortalRead(long id) {
        return getPortal(id, true);
    }

    public PortalLine getPortalWrite(long id) {
        return getPortal(id, false);
    }

    public ConcurrentHashMap<Long, PortalLine> getTroops() {
        return portalLines;
    }

    @Override
    protected void add(PortalLine portalLine) {
        portalLines.put(portalLine.getId(), portalLine);

        Set<MapZone> mapZones = WorldMapManager.instance.getMapZonesNearByLine(portalLine.getFrom(), portalLine.getTo());
        for (MapZone zone : mapZones) {
            zone.addPortalLine(portalLine.id);
        }
        List<Long> watcherIds = WorldMapManager.instance.findWatchersWithLine(mapZones, portalLine.getFrom(), portalLine.getTo());
        CrossOptimizeManager.sendSyncMapDataPortalLineMesage(watcherIds, portalLine, true);
    }

    @Override
    protected void update(PortalLine portalLine) {
        portalLine.getSource().copyFrom(portalLine);
        if (portalLine.isNeedSync()) {
            Set<MapZone> mapZones = WorldMapManager.instance.getMapZonesNearByLine(portalLine.getFrom(), portalLine.getTo());
            List<Long> watcherIds = WorldMapManager.instance.findWatchersWithLine(mapZones, portalLine.getFrom(), portalLine.getTo());
            CrossOptimizeManager.sendSyncMapDataPortalLineMesage(watcherIds, portalLine, true);
        }
    }

    @Override
    protected void delete(PortalLine portalLine) {
        portalLines.remove(portalLine.getId());
        Set<MapZone> mapZones = WorldMapManager.instance.getMapZonesNearByLine(portalLine.getFrom(), portalLine.getTo());
        for (MapZone zone : mapZones) {
            zone.removePortalLine(portalLine.getId());
        }
        List<Long> watcherIds = WorldMapManager.instance.findWatchersWithLine(mapZones, portalLine.getFrom(), portalLine.getTo());
        CrossOptimizeManager.sendSyncMapDataPortalLineMesage(watcherIds, portalLine, false);
    }

    @Override
    protected PortalLine get(long id) {
        return portalLines.get(id);
    }

    public void createPortalLine(long allianceId, long nodeId, long nodeId2) {
        PortalLine portalLine = new PortalLine(allianceId, nodeId, nodeId2);
        portalLine.create();
    }

    public void transportToGate(long allianceId) {
        AllianceBuildingInfo portalGate = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAlliancePortalGate);
        AllianceBuildingInfo portalTower = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAlliancePortalTower);
        List<TroopInfo> troops = new ArrayList<TroopInfo>(TroopService.instance.getDefendTroopList(portalTower.getNodeId()));
        for (TroopInfo troopInfo : troops) {
            TroopService.instance.removeDefencingTroopInNode(troopInfo);
            TroopService.instance.startMarch(troopInfo, portalTower.getNodeId(), portalGate.getNodeId(), MarchType.reinforce, null, MarchTimeType.Now, false);
        }
    }

    public void destoryPortalLine(long allianceId) {
        PortalLine portalLine = this.getPortalWrite(allianceId);
        if (portalLine != null) {
            portalLine.delete();
        }
    }

    public void enterPortalTower(TroopInfo troopInfo, AllianceMapNode mapNode) {
        AllianceBuildingInfo portalGate = AllianceBuildingService.instance.getAllianceBuilding(mapNode.getAllianceId(), GlobalType.mapAlliancePortalGate);
        TroopService.instance.enterReinforceNode(troopInfo);
        if (portalGate != null && !portalGate.isDemolished() && !portalGate.isConstructing()) {
            transportToGate(mapNode.getAllianceId());
        }
    }

    public static AlliancePortalManager getInstance() {
        return WorldEntityManager.instance.getProcessor(PortalLine.class);
    }
}
