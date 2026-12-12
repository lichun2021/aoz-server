package com.camelgames.survialwarserver.world;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarZoneConfig;
import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeBase;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.SurvivalOptimizeManager;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.service.SurvivalWarMapService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class SurvivalMapNodeManager extends WorldSurvivalEntityProcessor<SurvivalMapNode> {
    private ConcurrentHashMap<Long, SurvivalMapNode> mapNodes = new ConcurrentHashMap<Long, SurvivalMapNode>();
    private ConcurrentHashMap<Long, ReentrantLock> mapNodeLocks = new ConcurrentHashMap<Long, ReentrantLock>();

    private long warId;
    Map<String, SurvivalMapZone> zoneCoordinateMap = new HashMap<>();
    Map<Integer, SurvivalMapZone> zoneIdMap = new HashMap<>();

    public SurvivalMapNodeManager(long warId) {
        this.warId = warId;
    }

    public void load() {
        buildZones();
    }

    private void buildZones() {
        for (Entry<Integer, SurvivalWarZoneConfig> entry : ConfigManager.getInstance().getSurvivalWarZoneConfigIdMap().entrySet()) {
            int index = entry.getKey();
            SurvivalWarZoneConfig conf = entry.getValue();
            SurvivalMapZone zone = new SurvivalMapZone(index);
            zoneCoordinateMap.put(conf.getCoordinate(), zone);
            zoneIdMap.put(index, zone);
        }
    }

    public List<SurvivalMapZone> getMapZone(long nodeId) {
        List<SurvivalMapZone> zones = new ArrayList<>();
        SurvivalWarNodeConfig nodeConfig = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(nodeId);
        if (nodeConfig == null) {
            return zones;
        }
        for (int index : nodeConfig.getZoneIds()) {
            SurvivalMapZone zone = zoneIdMap.get(index);
            if (zone != null) {
                zones.add(zone);
            }
        }
        return zones;
    }


    SurvivalMapNode getMapNode(long id, boolean readOnly) {
        SurvivalMapNode mapNode = WorldSurvivalEntityManager.instance.getEntity(SurvivalMapNode.class, id, this.warId);
        if (mapNode == null) {
            mapNode = new SurvivalMapNode(id, warId);
            mapNode.create();
            fillData(mapNode);
            if (!readOnly) {
                mapNode.lock();
            }
            return mapNode;
        } else {
            return mapNode.begin(readOnly);
        }
    }

    public void fillData(SurvivalMapNode node) {
        SurvivalWarNodeBase nodeBase = SurvivalWarMapService.instance.findNode(node.getWarId(), (int) node.getId());
        if (nodeBase != null) {
            node.setAllianceId(nodeBase.getAllianceId());
        }
    }

    public SurvivalMapNode getMapNodeRead(long id) {
        return getMapNode(id, true);
    }

    public SurvivalMapNode getMapNodeWrite(long id) {
        return getMapNode(id, false);
    }

    public void lockNode(long nodeId) {
        getMapNodeWrite(nodeId);
    }

    public void lockNodes(Long... nodeIds) {
        Arrays.sort(nodeIds);
        for (long id : nodeIds) {
            lockNode(id);
        }
    }

    ReentrantLock getMapNodeLock(long nodeId) {
        return mapNodeLocks.compute(nodeId, (k, v) -> {
            if (v == null) {
                v = new ReentrantLock(true);
            }
            return v;
        });
    }

    public boolean isLocked(long nodeId) {
        ReentrantLock lock = mapNodeLocks.get(nodeId);
        return lock != null && !lock.isLocked();
    }

    public SurvivalMapNode createNode(long nodeId, long warId, long allianceId) {
        SurvivalMapNode mapNode = new SurvivalMapNode(nodeId, warId);
        mapNode.setAllianceId(allianceId);
        mapNode.create();
        return mapNode;
    }


    @Override
    protected SurvivalMapNode get(long id) {
        return mapNodes.get(id);
    }

    @Override
    protected void add(SurvivalMapNode node) {
        SurvivalWarNodeConfig conf = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(node.getId());
        if (conf == null) {
            return;
        }
        addMapZoneNode(node);
        node.onAdd();
        mapNodes.put(node.getId(), node);
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            sendMapNodeMessage(node);
        }
    }

    @Override
    protected void update(SurvivalMapNode node) {
        SurvivalWarNodeConfig conf = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(node.getId());
        if (conf == null) {
            return;
        }
        node.getSource().copyFrom(node);
        removeMapZoneNode(node);
        addMapZoneNode(node);
        node.onUpdate();
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            sendMapNodeMessage(node);
        }
    }

    public void sendMapNodeMessage(SurvivalMapNode node) {
        List<Long> watcherIds = WorldSurvivalMapManager.instance.findWatchersWithNode(node);
        SurvivalOptimizeManager.sendSyncMapDataMapNodeMessage(watcherIds, node, true);
    }

    @Override
    protected void delete(SurvivalMapNode node) {
        SurvivalWarNodeConfig conf = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(node.getId());
        if (conf == null) {
            return;
        }
        removeMapZoneNode(node);
        node.onDelete();
        mapNodes.remove(node.getId());
        if (Bootstrap.isStarted() && node.isNeedSync()) {
            List<Long> watcherIds = WorldSurvivalMapManager.instance.findWatchersWithNode(node);
            SurvivalOptimizeManager.sendSyncMapDataMapNodeMessage(watcherIds, node, false);
        }
    }

    @Override
    protected long getWarId() {
        return warId;
    }

    public ConcurrentHashMap<Long, SurvivalMapNode> getMapNodes() {
        return mapNodes;
    }

    public Map<String, SurvivalMapZone> getZoneCoordinateMap() {
        return zoneCoordinateMap;
    }

    public Map<Integer, SurvivalMapZone> getZoneIdMap() {
        return zoneIdMap;
    }

    private void addMapZoneNode(SurvivalMapNode node) {
        SurvivalWarNodeConfig conf = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(node.getId());
        for (int index : conf.getZoneIds()) {
            SurvivalMapZone zone = zoneIdMap.get(index);
            zone.addNode(node.getId());
        }
    }

    public void removeMapZoneNode(SurvivalMapNode node) {
        SurvivalWarNodeConfig conf = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(node.getId());
        for (int index : conf.getZoneIds()) {
            SurvivalMapZone zone = zoneIdMap.get(index);
            zone.removeNode(node.getId());
        }
    }

    /**
     * FinishBattleEvent execute时锁点
     * @param nodeId
     */
    public void lockAllRelatedNodes(long nodeId) {
        List<Long> nodeIds = SurvivalTroopService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate()
                .queryForList("select user_id from " + SurvivalWarTroop.EntryName + " where war_id=" + this.warId + " and to_node=" + nodeId
                        + " and march_status=" + TroopStatus.battle.id(), Long.class);
        nodeIds.add(nodeId);
        lockNodes(nodeIds.toArray(new Long[0]));
    }

    public static SurvivalMapNodeManager getInstance(long warId) {
        return WorldSurvivalEntityManager.instance.getProcessor(SurvivalMapNode.class, warId);
    }

    public void updateTroopCount(SurvivalMapNode node) {
        Map<Long, Long> troopMap = node.getMarchingTroops();
        Map<Long, Integer> oldCountMap = node.getTroopCountMap();
        Map<Long, Integer> newCountMap = null;
        if (troopMap.size() > 0) {
            newCountMap = new HashMap<Long, Integer>();
            long now = System.currentTimeMillis();
            for (Entry<Long, Long> entry : troopMap.entrySet()) {
                long userId = entry.getValue();
                SurvivalMarchingTroop marchingTroop = SurvivalMarchingTroopManager.getInstance(node.getWarId()).getTroopRead(entry.getKey());
                if (marchingTroop == null || marchingTroop.getMarchType() == MarchType.spy || marchingTroop.getMarchType() == MarchType.transport) {
                    continue;
                }
                //当addValue=0的时候表示 marchingTroop正处于战斗状态
                int addValue = marchingTroop.getEndMarchTime() < now ? 0 : 1;
                long id;
                if (userId == UserInfo.NPC_USER) {
                    id = userId;
                } else {
                    WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
                    id = user.hasAlliance() ? user.getAllianceId() : -userId;
                }
                Integer countValue = newCountMap.get(id);
                if (countValue != null) {
                    newCountMap.put(id, countValue.intValue() + addValue);
                } else {
                    newCountMap.put(id, new Integer(addValue));
                }
            }
        }
        if (!isSame(oldCountMap, newCountMap)) {
            node.setTroopCountMap(newCountMap);
            node.needSync();
            node.update();
        }
    }

    private boolean isSame(Map<Long, Integer> oldCountMap, Map<Long, Integer> newCountMap) {
        if (oldCountMap == null && newCountMap == null) {
            return true;
        } else if (oldCountMap == null || newCountMap == null) {
            return false;
        } else if (oldCountMap.size() != newCountMap.size()) {
            return false;
        } else {
            for (Entry<Long, Integer> oldEntry : oldCountMap.entrySet()) {
                Long id = oldEntry.getKey();
                Integer oldValue = oldEntry.getValue();
                Integer newValue = newCountMap.get(id);
                if (!oldValue.equals(newValue)) {
                    return false;
                }
            }
            return true;
        }
    }

}
