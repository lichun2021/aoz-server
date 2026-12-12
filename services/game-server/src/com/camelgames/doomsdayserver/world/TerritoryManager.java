package com.camelgames.doomsdayserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.ArrayUtils;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.doomsdayserver.GameEnums.AllianceTaskType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceRelation;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.schedule.ChangeAllianceTerritoryEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AllianceStageTaskService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRelationService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class TerritoryManager {
    public static TerritoryManager instance;
    private ConcurrentHashMap<Long, Long> territoryAlliances = new ConcurrentHashMap<Long, Long>();
    private ConcurrentHashMap<Long, long[]> allianceTerritories = new ConcurrentHashMap<Long, long[]>();
    private ConcurrentHashMap<Long, Boolean> inactiveTerritories = new ConcurrentHashMap<Long, Boolean>();

    public TerritoryManager() {
        instance = this;
    }

    public int getTotalAllianceTerritoryCount() {
        int size = 0;
        for (long[] t : allianceTerritories.values()) {
            size += t.length;
        }
        return size;
    }

    public long[] getAllianceTerritories(long allianceId, boolean includeInactive) {
        long[] territories = allianceTerritories.get(allianceId);
        if (territories == null) {
            return new long[0];
        } else {
            if (!includeInactive) {
                long[] ret = new long[territories.length];
                int index = 0;
                for (long terr : territories) {
                    if (!inactiveTerritories.containsKey(terr)) {
                        ret[index++] = terr;
                    }
                }
                return ArrayUtils.subarray(ret, 0, index);
            } else {
                return territories;
            }
        }
    }

    public LinkedHashMap<Long, List<Long>> getAllianceBossRandomNodeId(long allianceId, List<Integer> gidList, int level) {
        long[] nodeArr = getAllianceTerritories(allianceId, false);
        List<Long> allianceEmptyNodeList = new ArrayList<Long>();
        for (Long nodeId : nodeArr) {
            int x = MapNode.idToX(nodeId);
            int y = MapNode.idToY(nodeId);
            if (WorldMapManager.instance.isClearRect(new Rect(x, y, 1, 1))) {
                allianceEmptyNodeList.add(nodeId);
            }
        }

        LinkedHashMap<Long, List<Long>> retMap = new LinkedHashMap<Long, List<Long>>();
        for (Integer gid : gidList) {
            Map<Long, List<Long>> nodeRectMap = new LinkedHashMap<Long, List<Long>>();
            List<Long> randomNodeIds = new ArrayList<Long>();

            for (long nodeId : allianceEmptyNodeList) {
                Rect rect = WorldMapManager.instance.getRectInt(gid, level, nodeId);
                List<Long> nodeList = new ArrayList<Long>();
                if (WorldMapManager.instance.getClearRectNodeIdList(rect, nodeList)) {
                    nodeRectMap.put(nodeId, nodeList);
                    randomNodeIds.add(nodeId);
                }
            }

            if (randomNodeIds.size() == 0) {
                break;
            } else {
                int randomIndex = GameUtility.randomInt(randomNodeIds.size());
                long nodeId = randomNodeIds.get(randomIndex);
                List<Long> rectNodeList = nodeRectMap.get(nodeId);
                retMap.put(nodeId, rectNodeList);

                allianceEmptyNodeList.remove(nodeId);
                allianceEmptyNodeList.removeAll(rectNodeList);
            }
        }
        return retMap;

    }

    public long getTerritoryCurrentAlliance(long nodeId) {
        if (territoryAlliances.containsKey(nodeId)) {
            return territoryAlliances.get(nodeId);
        } else {
            return AllianceInfo.NO_ALLIANCE;
        }
    }

    public Rect getTerritoryRect(int gid, long nodeId) {
        MapBuildingConf mapBuildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, 0);
        AllianceBuildingConf allianceBuildingConf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(gid);

        int x = MapNode.idToX(nodeId);
        int y = MapNode.idToY(nodeId);
        int left = Math.max(0, x - allianceBuildingConf.getTerritoryRange());
        int top = Math.max(0, y - allianceBuildingConf.getTerritoryRange());
        int right = Math.min(WorldMapManager.instance.getMapWidth(), x + mapBuildingConf.getWidth() + allianceBuildingConf.getTerritoryRange());
        int bottom = Math.min(WorldMapManager.instance.getMapHeight(), y + mapBuildingConf.getHeight() + allianceBuildingConf.getTerritoryRange());
        return new Rect(left, top, right, bottom);
    }

    public void refreshTerritory(long allianceId) {
        long[] territories = allianceTerritories.get(allianceId);
        if (territories != null) {
            for (long nodeId : territories) {
                if (territoryAlliances.containsKey(nodeId) && territoryAlliances.get(nodeId) == allianceId) {
                    territoryAlliances.remove(nodeId);
                }
                inactiveTerritories.remove(nodeId);
            }
            allianceTerritories.remove(allianceId);
        }
        territories = null;
        List<AllianceBuildingInfo> allianceBuildings = AllianceBuildingService.instance.getAllianceBuildings(allianceId);
        for (AllianceBuildingInfo buildingInfo : allianceBuildings) {
            // 联盟荣誉建筑不计算领地范围
            if (AllianceBuildingConfManager.getInstance().isHonourBuilding(buildingInfo.getGid())) {
                continue;
            }
            if (buildingInfo.isDemolished()) {
                continue;
            }
            Rect rect = getTerritoryRect(buildingInfo.getGid(), buildingInfo.getNodeId());
            for (int x = (int) rect.left; x < rect.right; x++) {
                for (int y = (int) rect.top; y < rect.bottom; y++) {

                    long nodeId = MapNode.toId(x, y);
                    if (territoryAlliances.containsKey(nodeId) && territoryAlliances.get(nodeId) != allianceId) {
                        LoggerService.error("overlap alliance territory, node {}, old alliance {} new alliance {}", nodeId, territoryAlliances.get(nodeId),
                                allianceId);
                    }
                    territoryAlliances.put(nodeId, allianceId);
                    if (!ArrayUtils.contains(territories, nodeId)) {
                        territories = ArrayUtils.add(territories, nodeId);
                    }
                }
            }
        }
        if (territories != null) {
            allianceTerritories.put(allianceId, territories);
            if (Bootstrap.isStarted()) {
                List<WorldMission> missions = WorldStageService.instance.getUnfinishTerritoryMissions();
                if (missions.size() > 0) {
                    for (WorldMission mission : missions) {
                        ScheduleEventManager.instance.submit(new ChangeAllianceTerritoryEvent(mission.getId()));
                    }
                }
            }
        }
        
        AllianceStageTaskService.instance.recordStageTask(allianceId, AllianceTaskType.superResource, 1);
    }

    public void refreshInactiveTerritory(long allianceId) {
        long[] territories = allianceTerritories.get(allianceId);
        if (territories == null) {
            return;
        }
        Map<Long, Set<Long>> nodes = new HashMap<Long, Set<Long>>();

        AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
        if (allianceCity == null || allianceCity.isDemolished()) {
            for (long nodeId : territories) {
                inactiveTerritories.put(nodeId, true);
            }
        } else {
            for (long nodeId : territories) {
                inactiveTerritories.remove(nodeId);
                int x = MapNode.idToX(nodeId);
                int y = MapNode.idToY(nodeId);
                HashSet<Long> neighborNodes = new HashSet<Long>();
                //                neighborNodes.add(MapNode.toId(Math.max(x - 1, 0), Math.max(y - 1, 0)));
                neighborNodes.add(MapNode.toId(Math.max(x - 1, 0), y));
                //              neighborNodes.add(MapNode.toId(Math.max(x - 1, 0), Math.min(y + 1, WorldMapManager.instance.getMapHeight())));
                neighborNodes.add(MapNode.toId(x, Math.max(y - 1, 0)));
                neighborNodes.add(MapNode.toId(x, Math.min(y + 1, WorldMapManager.instance.getMapHeight())));
                //                neighborNodes.add(MapNode.toId(Math.min(x + 1, WorldMapManager.instance.getMapWidth()), Math.max(y - 1, 0)));
                neighborNodes.add(MapNode.toId(Math.min(x + 1, WorldMapManager.instance.getMapWidth()), y));
                //                neighborNodes.add(MapNode.toId(Math.min(x + 1, WorldMapManager.instance.getMapWidth()), Math.min(y + 1, WorldMapManager.instance.getMapHeight())));
                Set<Long> currentSet = null;
                for (long neighbor : neighborNodes) {
                    if (nodes.containsKey(neighbor)) {
                        Set<Long> set = nodes.get(neighbor);
                        if (currentSet == set) {
                            continue;
                        }
                        if (currentSet == null) {
                            currentSet = set;
                        } else {
                            currentSet.addAll(set);
                            for (long member : currentSet) {
                                nodes.put(member, currentSet);
                            }
                        }
                        currentSet.add(nodeId);
                    }
                }
                if (currentSet == null) {
                    currentSet = new HashSet<Long>();
                    currentSet.add(nodeId);
                }
                nodes.put(nodeId, currentSet);
            }
            Set<Long> activeSet = nodes.get(allianceCity.getNodeId());
            Set<Set<Long>> sets = new HashSet<Set<Long>>(nodes.values());
            for (Set<Long> set : sets) {
                if (set != activeSet) {
                    for (long nodeId : set) {
                        inactiveTerritories.put(nodeId, true);
                    }
                }
            }
        }

        List<AllianceBuildingInfo> buildings = AllianceBuildingService.instance.getAllianceBuildings(allianceId);
        for (AllianceBuildingInfo building : buildings) {
            if (AllianceBuildingConfManager.getInstance().isHonourBuilding(building.getGid())) {
                continue;
            }
            if (!building.isDemolished()) {
                MapNode n = MapNodeManager.getInstance().getMapNodeWrite(building.getNodeId());
                if (!(n instanceof AllianceMapNode)) {
                    LoggerService.error(
                            "alliance node error, allianceInfo node not allianceBuilding! buildingId={}, buildingAlliance={}, nodeId={}, MapNodeType={}",
                            building.getId(), building.getAllianceId(), building.getNodeId(), n.getClass().toString());
                    continue;
                }
                AllianceMapNode mapNode = (AllianceMapNode) n;
                boolean isActive = !inactiveTerritories.containsKey(mapNode.getId());
                if (isActive != mapNode.isActive()) {
                    mapNode.setActive(isActive);
                    mapNode.update();
                }
            }
        }
    }

    public boolean isOverlapAnotherAlliance(long allianceId, Rect rect) {
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                long nodeId = MapNode.toId(x, y);
                long currentAllianceId = getTerritoryCurrentAlliance(nodeId);
                if (currentAllianceId != AllianceInfo.NO_ALLIANCE && currentAllianceId != allianceId) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isOverlapAnyAlliance(Rect rect) {
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                long nodeId = MapNode.toId(x, y);
                long currentAllianceId = getTerritoryCurrentAlliance(nodeId);
                if (currentAllianceId != AllianceInfo.NO_ALLIANCE) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<Long> getAllianceIdsOfMapNode(long nodeId, boolean includeInactive) {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        Rect rect = mapNode.getRect();
        List<Long> ret = new ArrayList<Long>();
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                long currentNodeId = MapNode.toId(x, y);
                if (!includeInactive && inactiveTerritories.containsKey(currentNodeId)) {
                    continue;
                }
                long allianceId = this.getTerritoryCurrentAlliance(currentNodeId);
                if (allianceId != AllianceInfo.NO_ALLIANCE && !ret.contains(allianceId)) {
                    ret.add(allianceId);
                }
            }
        }
        return ret;
    }

    public boolean isMapNodeInTerritory(long nodeId, long allianceId) {
        List<Long> allianceIds = getAllianceIdsOfMapNode(nodeId, false);
        return allianceIds.contains(allianceId);
    }

    public boolean isInFriendOrSelfTerritory(Rect rect, long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE) {
            return false;
        }
        List<AllianceRelation> relations = AllianceRelationService.instance.findByOwnerId(allianceId);
        List<Long> allianceIds = new ArrayList<Long>();
        for (AllianceRelation relation : relations) {
            if (relation.getRelation() == AllianceRelationType.family) {
                allianceIds.add(relation.getTargetAllianceId());
            }
        }
        allianceIds.add(allianceId);
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                long currentNodeId = MapNode.toId(x, y);
                if (inactiveTerritories.containsKey(currentNodeId)) {
                    return false;
                }
                long allianceId2 = this.getTerritoryCurrentAlliance(currentNodeId);
                if (!allianceIds.contains(allianceId2)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    public boolean isSubSetOfSelfTerritory(Rect rect, long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE) {
            return false;
        }
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                long currentNodeId = MapNode.toId(x, y);
                if(allianceId != this.getTerritoryCurrentAlliance(currentNodeId)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isInFriendOrSelfOrNoTerritory(Rect rect, long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE) {
            return false;
        }
        List<AllianceRelation> relations = AllianceRelationService.instance.findByOwnerId(allianceId);
        List<Long> allianceIds = new ArrayList<Long>();
        for (AllianceRelation relation : relations) {
            if (relation.getRelation() == AllianceRelationType.family) {
                allianceIds.add(relation.getTargetAllianceId());
            }
        }
        allianceIds.add(allianceId);
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                long currentNodeId = MapNode.toId(x, y);

                long allianceId2 = this.getTerritoryCurrentAlliance(currentNodeId);
                if (!allianceIds.contains(allianceId2) && allianceId2 != AllianceInfo.NO_ALLIANCE) {
                    return false;
                }
            }
        }
        return true;
    }

    public Set<Long> getAllResourceNodeInAllianceTerritory(long allianceId) {
        Set<Long> set = Sets.newHashSet();
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            long[] territories = this.getAllianceTerritories(allianceId, false);
            for (int index = 0; index < territories.length; index++) {
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(territories[index]);
                if (mapNode != null && mapNode.isResourceNode()) {
                    set.add(mapNode.getId());
                }
            }
        }
        return set;
    }
    
    public Set<Long> getAllSuperResourceNodeInAllianceTerritory(long allianceId) {
        Set<Long> set = Sets.newHashSet();
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            long[] territories = this.getAllianceTerritories(allianceId, false);
            for (int index = 0; index < territories.length; index++) {
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(territories[index]);
                if (mapNode != null && mapNode.isSuperResourceNode()) {
                    set.add(mapNode.getId());
                }
            }
        }
        return set;
    }
    
    public Set<Long> getAllBuffBuildingInAllianceTerritory(long allianceId){
    	Set<Long> buffBudNodeSet = Sets.newHashSet();
    	if(allianceId != AllianceInfo.NO_ALLIANCE){
    		long[] territories = this.getAllianceTerritories(allianceId, false);
    		for(int index = 0; index < territories.length; index++){
    			MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(territories[index]);
    			if (mapNode != null && mapNode.isBuffBuildingNode() && getAllianceIdsOfMapNode(territories[index], false).size() == 1) {
    			    buffBudNodeSet.add(mapNode.getId());
                }
    		}
    	}
    	return buffBudNodeSet;
    }
    /**
     * 取得排好序的buff建筑 按照距离联盟主殿距离算
     * @param allianceId
     * @return
     */
//    public List<Long> getSortedAllianceBuffBuildsInAllianceTerritory(final long allianceId){
//        List<Long> buffBuildingNodeList = Lists.newArrayList();
//        if(allianceId != AllianceInfo.NO_ALLIANCE){
//            long[] territories = this.getAllianceTerritories(allianceId, false);
//            for(int index = 0; index < territories.length; index++){
//                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(territories[index]);
//                if (mapNode != null && mapNode.isBuffBuildingNode() && getAllianceIdsOfMapNode(territories[index], false).size() == 1 && !buffBuildingNodeList.contains(mapNode.getId())) {
//                    buffBuildingNodeList.add(mapNode.getId());
//                }
//            }
//        }
//        Collections.sort(buffBuildingNodeList, new Comparator<Long>() {
//            @Override
//            public int compare(Long o1, Long o2) {
//                long mapAllianceCityNodeId = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity).getId();
//                double o1Distance = MapNode.distance(o1,mapAllianceCityNodeId);
//                double o2Distance = MapNode.distance(o2,mapAllianceCityNodeId);
//                
//                if ( o1Distance == o2Distance) {
//                    if (o1 == o2)
//                        return 0;
//                    return o1 > o2 ? -1 : 1;
//                }
//                return o1Distance < o2Distance ? -1 : 1;
//            }
//        });
//        return buffBuildingNodeList;
//    }
//    
    /**
     * 取得排好序的buff建筑 按照距离联盟主殿距离算
     * @param allianceId
     * @return key 为每种建筑的gid
     */
    public Map<Integer,List<Long>> getSortedAllianceBuffBuildMapInAllianceTerritory(final long allianceId){
        
        Map<Integer,List<Long>> buffBuildingMap = Maps.newHashMap();
        List<Long> buffBuildingNodeList;
        if(allianceId != AllianceInfo.NO_ALLIANCE){
            long[] territories = this.getAllianceTerritories(allianceId, false);
            for(int index = 0; index < territories.length; index++){
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(territories[index]);
                if (mapNode != null && mapNode.isBuffBuildingNode() && getAllianceIdsOfMapNode(territories[index], false).size() == 1) {
                    buffBuildingNodeList = buffBuildingMap.get(mapNode.getGid());
                    if(buffBuildingNodeList == null){
                        buffBuildingNodeList = Lists.newArrayList();
                        buffBuildingMap.put(mapNode.getGid(), buffBuildingNodeList);
                    }
                    if(!buffBuildingNodeList.contains(mapNode.getId())){
                        buffBuildingNodeList.add(mapNode.getId());
                    }
                }
            }
        }
        for(List<Long> list : buffBuildingMap.values()){
            Collections.sort(list, new Comparator<Long>() {
                @Override
                public int compare(Long o1, Long o2) {
                    long mapAllianceCityNodeId = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity) == null ?
                            0 :  AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity).getNodeId();
                    double o1Distance = MapNode.distance(o1,mapAllianceCityNodeId);
                    double o2Distance = MapNode.distance(o2,mapAllianceCityNodeId);
                    
                    if ( o1Distance == o2Distance) {
                        return Long.compare(o1, o2);
                    }
                    return o1Distance < o2Distance ? -1 : 1;
                }
            });
        }
        
        return buffBuildingMap;
    }

    public List<AllianceMapNode> getAllAllianceFlagRead(long allianceId) {
        Set<Long> set = Sets.newHashSet();
        List<AllianceMapNode> retList = new ArrayList<AllianceMapNode>();
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            long[] territories = this.getAllianceTerritories(allianceId, true);
            for (int index = 0; index < territories.length; index++) {
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(territories[index]);
                if (mapNode != null && !set.contains(mapNode.getId()) && mapNode.getType() == GlobalType.mapAllianceFlag) {
                    set.add(mapNode.getId());
                    retList.add((AllianceMapNode) mapNode);
                }
            }
        }
        return retList;
    }

    public Set<Long> getAllEmptyNodeInAllianceTerritory(long allianceId) {
        Set<Long> set = Sets.newHashSet();
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            long[] territories = this.getAllianceTerritories(allianceId, false);
            for (int index = 0; index < territories.length; index++) {
                long nodeId = territories[index];
                Rect rect = WorldMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
                if (WorldMapManager.instance.isClearRect(rect) && !WorldMapManager.instance.isRectIntersectBlackLand(rect)) {
                    set.add(nodeId);
                }
            }
        }
        return set;
    }

}
