package com.camelgames.doomsdayserver.world;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums.AutomaticKillMonsterEnum;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.bean.AllianceBossGlobalState;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonster;
import com.camelgames.doomsdayserver.bean.NpcNodeInfo;
import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.FarmPointConf.FarmPointLevelConf;
import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDismissEnemyRally;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishRecoverSuperResourceEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AutomaticKMService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CheaterService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.GoldFarmerService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UraniumMonsterService;
import com.camelgames.doomsdayserver.service.UserDataService;
import com.camelgames.doomsdayserver.service.UserMarketDataService;
import com.camelgames.doomsdayserver.service.UserProtectService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossWarManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.service.path.Int2;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFlagService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicInteger;

public class WorldMapManager {

    public static WorldMapManager instance;
    public final static int viewportWidth = 16;
    public final static int viewportHeight = 16;
    
    public Map<Integer, WorldMapRegion> specialBlackLandMap = new HashMap<Integer, WorldMapRegion>();

    private List<Rect> blacklandRectList;

    public WorldMapManager() {
        instance = this;
    }

    public void init() {
        blacklandRectList = Lists.newArrayList();
        blacklandRectList.add(this.getBlacklandRect());
        int mapCenterX = WorldMapManager.instance.getMapWidth() / 2;
        int mapCenterY = WorldMapManager.instance.getMapHeight() / 2;

        for (WorldMapRegion worldMapRegion : specialBlackLandMap.values()) {
            int centerX = MapNode.idToX(worldMapRegion.centerPos);
            int centerY = MapNode.idToY(worldMapRegion.centerPos);
            if (centerX == mapCenterX && centerY == mapCenterY) {
                continue;
            }
            blacklandRectList.add(this.getBlackLandRect(worldMapRegion));
        }
    }

    public List<Rect> getBlacklandRectList() {
        return blacklandRectList;
    }

    public void removeTroopWorldEntity(MarchingTroop troop) {
        troop.delete();
    }

    public Set<MapZone> getMapZonesNearByPath(long from, long to, List<Integer> pathNode) {
        if (pathNode.size() == 0) {
            return getMapZonesNearByLine(from, to);
        } else {
            Set<MapZone> r = new TreeSet<MapZone>(new Comparator<MapZone>() {

                @Override
                public int compare(MapZone o1, MapZone o2) {
                    if (o1.getIndex() < o2.getIndex()) {
                        return -1;
                    } else if (o1.getIndex() > o2.getIndex()) {
                        return 1;
                    }
                    return 0;
                }
            });
            r.addAll(getMapZonesNearByLine(from, pathNode.get(0)));
            for (int i = 0; i < pathNode.size() - 1; ++i) {
                r.addAll(getMapZonesNearByLine(pathNode.get(i), pathNode.get(i + 1)));
            }
            r.addAll(getMapZonesNearByLine(pathNode.get(pathNode.size() - 1), to));
            r.addAll(getMapZonesNearByLine(from, to));
            List<MapZone> list = getGapZones(r);

            LoggerService.trace("getMapZonesNearByPath from {} to {} original zone count {} fill gap count {}", from, to, r.size(), list.size());
            r.addAll(list);
            return r;
        }
    }

    /**
     * zoneList是外圈线段经过的zone的数据，还需要填充其中的空隙
     * 
     * zoneList必须要按照index进行排序
     * 
     * @param
     */
    private List<MapZone> getGapZones(Set<MapZone> zoneList) {
        List<MapZone> addZones = new ArrayList<MapZone>();
        MapZone preZone = null;
        MapZone [] allZones = MapNodeManager.getInstance().getZones();
        for (MapZone zone : zoneList) {
            if (preZone != null && preZone.y() == zone.y() && preZone.x() + 1 < zone.x()) {
                for (int zoneX = preZone.x() + 1; zoneX < zone.x(); ++zoneX) {
                    addZones.add(allZones[MapZone.zoneXYToIndex(zoneX, zone.y())]);
                }
            }
            preZone = zone;
        }
        return addZones;
    }

    /**
     * 优化的算法，从实际效果上看意义不大，最后没有使用
     * 
     * @param from
     * @param to
     * @return
     */
    public Set<MapZone> getMapZonesNearByLine2(long from, long to) {
        MapZone[] zones = MapNodeManager.getInstance().getZones();
        Set<MapZone> ret = new HashSet<MapZone>();

        int fromX = MapNode.idToX(from);
        int fromY = MapNode.idToY(from);
        int toX = MapNode.idToX(to);
        int toY = MapNode.idToY(to);

        int zoneFromX = fromX / MapZone.width;
        int zoneFromY = fromY / MapZone.height;
        int zonetoX = toX / MapZone.width;
        int zonetoY = toY / MapZone.height;

        Set<Integer> zoneIndexSet = new HashSet<Integer>();
        zoneIndexSet.add(MapZone.zoneXYToIndex(zoneFromX, zoneFromY));
        zoneIndexSet.add(MapZone.zoneXYToIndex(zonetoX, zonetoY));

        ret.addAll(getMapZonesNearByMapZone(zones[MapZone.zoneXYToIndex(zoneFromX, zoneFromY)]));
        ret.addAll(getMapZonesNearByMapZone(zones[MapZone.zoneXYToIndex(zonetoX, zonetoY)]));
        if (Math.abs(zoneFromX - zonetoX) >= 1) {
            int zoneDx = zonetoX > zoneFromX ? 1 : -1;
            int dx = zoneDx * MapZone.width;
            float k = ((float) (toY - fromY)) / (toX - fromX);
            for (int zoneX = zoneFromX, x = zoneX * MapZone.width;; zoneX += zoneDx, x += dx) {
                for (int x1 = x -1; x1 <= x + 1; ++x1) {
                    if (((x1 > toX || x1 < fromX) && toX > fromX) || ((x1 < toX || x1 > fromX) && toX < fromX)) {
                        continue;
                    }
                    int y = (int) (fromY + (x1 - fromX) * k + 0.001);
                    zoneIndexSet.add(MapZone.xyToIndex(x1, y));                    
                }

                if (zoneX == zonetoX) {
                    break;
                }
            }
        }

        if (Math.abs(zoneFromY - zonetoY) >= 1) {
            int zoneDy = zonetoY > zoneFromY ? 1 : -1;
            int dy = zoneDy * MapZone.height;
            float k = ((float) (toX - fromX)) / (toY - fromY);
            for (int zoneY = zoneFromY, y = zoneY * MapZone.height;; zoneY += zoneDy, y += dy) {
                for (int y1 = y - 1; y1 <= y + 1; ++y1) {
                    if (((y1 > toY || y1 < fromY) && toY > fromY) || ((y1 < toY || y1 > fromY) && toY < fromY)) {
                        continue;
                    }
                    int x = (int) (fromX + (y1 - fromY) * k + 0.001);
                    zoneIndexSet.add(MapZone.xyToIndex(x, y1));
                }
                if (zoneY == zonetoY) {
                    break;
                }
            }
        }
        for (Integer zoneIndex : zoneIndexSet) {
            MapZone zone = zones[zoneIndex];
            ret.addAll(this.getMapZonesNearByMapZone(zone));
        }
        return ret;
    }

    public Set<MapZone> getMapZonesNearByLine(long from, long to) {
        long[] nodeIds = new long[2];
        if (from > to) {
            nodeIds[0] = from;
            nodeIds[1] = to;
        } else {
            nodeIds[0] = to;
            nodeIds[1] = from;
        }

        MapZone[] zones = MapNodeManager.getInstance().getZones();
        Set<MapZone> ret = new HashSet<MapZone>();

        int fromX = MapNode.idToX(nodeIds[0]);
        int fromY = MapNode.idToY(nodeIds[0]);
        int toX = MapNode.idToX(nodeIds[1]);
        int toY = MapNode.idToY(nodeIds[1]);
        float k = ((float) (toY - fromY)) / (toX - fromX);
        int lastZoneIndex = -1;
        for (int xd = 0; xd != toX - fromX;) {
            int x = fromX + xd;
            int y = (int) (fromY + xd * k);
            if (fromX > toX) {
                xd--;
            } else {
                xd++;
            }
            long nodeId = MapNode.toId(x, y);
            int zoneIndex = MapNode.idToZoneIndex(nodeId);
            if (lastZoneIndex == zoneIndex) {
                continue;
            }
            lastZoneIndex = zoneIndex;
            MapZone zone = zones[zoneIndex];
            ret.add(zone);
            ret.addAll(this.getMapZonesNearByMapZone(zone));
        }

        for (int yd = 0; yd != toY - fromY;) {
            int x = (int) (fromX + yd / k);
            int y = fromY + yd;
            if (fromY > toY) {
                yd--;
            } else {
                yd++;
            }
            long nodeId = MapNode.toId(x, y);
            int zoneIndex = MapNode.idToZoneIndex(nodeId);
            if (lastZoneIndex == zoneIndex) {
                continue;
            }
            lastZoneIndex = zoneIndex;
            MapZone zone = zones[zoneIndex];
            ret.add(zone);
            ret.addAll(this.getMapZonesNearByMapZone(zone));
        }
        ret.addAll(this.getMapZonesNearByMapZone(zones[MapZone.xyToIndex(toX, toY)]));
        return ret;
    }

    /**
     * 返回结果是zone以及zone周围8个方向的邻接zone
     * 
     * @param zone
     * @return
     */
    Set<MapZone> getMapZonesNearByMapZone(MapZone zone) {
        return getMapZonesNearByMapZone(zone, 1);
    }

    Set<MapZone> getMapZonesNearByMapZone(MapZone zone, int range) {
        Set<MapZone> ret = new HashSet<MapZone>();
        MapZone[] zones = MapNodeManager.getInstance().getZones();

        for (int i = zone.x() - range; i < zone.x() + range + 1; i++) {
            for (int j = zone.y() - range; j < zone.y() + range + 1; j++) {
                if (i < 0 || i >= getZoneWidth()) {
                    continue;
                }
                if (j < 0 || j >= getZoneHeight()) {
                    continue;
                }

                int index = j * WorldMapManager.instance.getZoneWidth() + i;
                ret.add(zones[index]);
            }
        }
        return ret;
    }

    public Set<MapZone> getMapZonesNearByMapNode(long nodeId, int range) {
        MapZone zone = MapNodeManager.getInstance().getMapZone(nodeId);
        return getMapZonesNearByMapZone(zone, range);
    }

    Set<MapZone> getMapZonesNearByMapNode(long nodeId) {
        return getMapZonesNearByMapNode(nodeId, 1);
    }

    private Segment createSegment(long from, long to) {
        return new Segment(MapNode.idToX(from), MapNode.idToY(from), MapNode.idToX(to), MapNode.idToY(to));
    }
    private List<Segment> createSegmentList(long from, long to, List<Integer> pathNodes) {
        List<Segment> r = new ArrayList<Segment>();
        if (pathNodes == null || pathNodes.size() == 0) {
            r.add(createSegment(from, to));
        } else {
            r.add(createSegment(from, pathNodes.get(0)));
            for (int i = 0; i < pathNodes.size() - 1; ++i) {
                r.add(createSegment(pathNodes.get(i), pathNodes.get(i + 1)));
            }
            r.add(createSegment(pathNodes.get(pathNodes.size() - 1), to));
        }
        return r;
    }

    public List<Long> findWatchersWithPath(Set<MapZone> mapZones, long from, long to, List<Integer> pathNodes) {
        List<Long> userIds = new ArrayList<Long>();
        List<Segment> segmentList = createSegmentList(from, to, pathNodes);

        for (MapZone zone : mapZones) {
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                if (!WorldUserManager.getInstance().isOnline(watcherId)) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                WorldUser user = WorldUserManager.getInstance().getUserRead(watcherId);
                if (user == null) {
                    continue;
                }
                int zoneIndex = MapNode.idToZoneIndex(user.getViewportNodeId());
                if (zone.getIndex() != zoneIndex) {
                    LoggerService.debug("error watcher " + watcherId + ", zone " + zoneIndex + ", viewport " + user.getViewportNodeId());
                    removeWatchers.add(watcherId);
                    continue;
                }
                Rect viewportRect = getViewportRect(user.getViewportNodeId());

                if (isIntersect(segmentList, viewportRect)) {
                    userIds.add(user.getId());
                }
            }
            for (Long watcherId : removeWatchers) {
                zone.removeWatcher(watcherId);
            }
        }
        return userIds;
    }

    private boolean isIntersect(List<Segment> segmentList, Rect viewportRect) {
        for (Segment seg : segmentList) {
            if (seg.isIntersect(viewportRect)) {
                return true;
            }
        }
        return false;
    }

    public List<Long> findWatchersWithLine(Set<MapZone> mapZones, long from, long to) {
        List<Long> userIds = new ArrayList<Long>();
        Segment segmentInt = new Segment(MapNode.idToX(from), MapNode.idToY(from), MapNode.idToX(to), MapNode.idToY(to));

        for (MapZone zone : mapZones) {
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                if (!WorldUserManager.getInstance().isOnline(watcherId)) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                WorldUser user = WorldUserManager.getInstance().getUserRead(watcherId);
                if (user == null) {
                    continue;
                }
                int zoneIndex = MapNode.idToZoneIndex(user.getViewportNodeId());
                if (zone.getIndex() != zoneIndex) {
                    LoggerService.debug("error watcher " + watcherId + ", zone " + zoneIndex + ", viewport " + user.getViewportNodeId());
                    removeWatchers.add(watcherId);
                    continue;
                }
                Rect viewportRect = getViewportRect(user.getViewportNodeId());

                if (segmentInt.isIntersect(viewportRect)) {
                    userIds.add(user.getId());
                }
            }
            for (Long watcherId : removeWatchers) {
                zone.removeWatcher(watcherId);
            }
        }
        return userIds;
    }

    public List<Long> findWatchersWithNode(MapNode node) {
        Set<MapZone> mapZones = this.getMapZonesNearByMapNode(node.getId());
        return findWatchersWithNode(mapZones, node);
    }

    public List<Long> findWatchersWithNode(Set<MapZone> mapZones, MapNode node) {
        List<Long> userIds = new ArrayList<Long>();

        for (MapZone zone : mapZones) {
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                if (!WorldUserManager.getInstance().isOnline(watcherId)) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                WorldUser user = WorldUserManager.getInstance().getUserRead(watcherId);
                if (user == null) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                int zoneIndex = MapNode.idToZoneIndex(user.getViewportNodeId());
                if (zone.getIndex() != zoneIndex) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                Rect viewportRect = getViewportRect(user.getViewportNodeId());
                if (viewportRect.isIntersect(MapNode.idToX(node.id), MapNode.idToY(node.id))) {
                    userIds.add(watcherId);
                }
            }
            for (Long watcherId : removeWatchers) {
                zone.removeWatcher(watcherId);
            }
        }
        return userIds;
    }

    public Rect getViewportRect(long viewportNodeId) {
        return getViewportRect(viewportNodeId, 1);
    }

    public Rect getViewportRect(long viewportNodeId, int range) {
        int centerX = MapNode.idToX(viewportNodeId);
        int centerY = MapNode.idToY(viewportNodeId);
        int left = Math.max(0, centerX - viewportWidth * range / 2);
        int right = Math.min(left + viewportWidth * range, getMapWidth());
        int top = Math.max(0, centerY - viewportHeight * range / 2);
        int bottom = Math.min(top + viewportHeight * range, getMapHeight());
        return new Rect(left, top, right, bottom);
    }

    public List<MapNode> findValidMapNodeInZones(Set<MapZone> zones, Rect rect) {
        List<MapNode> nodes = new ArrayList<MapNode>();
        for (MapZone zone : zones) {
            for (long id : zone.getNodes()) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(id);
                if (node.isEmpty()) {
                    LoggerService.debug("node is empty, id {}", id);
                }
                if (!node.isBlock() && !node.isEmpty() && !nodes.contains(node) && node.getViewRect().isIntersect(rect)) {
                    nodes.add(node);
                }
            }
        }
        return nodes;
    }

    public List<MapNode> findValidMapNodeInViewport(long nodeId) {
        Rect rect = getViewportRect(nodeId);
        HashSet<MapZone> zones = new HashSet<MapZone>();
        for (int x = (int) rect.left; x <= rect.right; x++) {
            for (int y = (int) rect.top; y <= rect.bottom; y++) {
                MapZone zone = MapNodeManager.getInstance().getMapZone(MapNode.toId(x, y));
                if (zone != null) {
                    zones.add(zone);
                }
            }
        }
        return findValidMapNodeInZones(zones, rect);
    }

    public List<MarchingTroop> findTroopInViewport(long nodeId) {
        List<MarchingTroop> troops = new ArrayList<MarchingTroop>();
        Set<MapZone> zones = this.getMapZonesNearByMapNode(nodeId);

        for (MapZone zone : zones) {
            List<Long> removeTroopIds = new ArrayList<Long>();
            for (Long troopId : zone.getTroops()) {
                MarchingTroop troop = MarchingTroopManager.getInstance().get(troopId);
                if (troop == null) {
                    LoggerService.debug("error troop " + troopId + ", zone " + zone.getIndex() + ", viewport " + nodeId);
                    removeTroopIds.add(troopId);
                    continue;
                }
                if (troops.contains(troop)) {
                    continue;
                }
                Segment segmentInt = new Segment(MapNode.idToX(troop.getFrom()), MapNode.idToY(troop.getFrom()), MapNode.idToX(troop.getTo()), MapNode.idToY(troop.getTo()));
                Rect viewportRect = getViewportRect(nodeId);
                if (segmentInt.isIntersect(viewportRect)) {
                    troops.add(troop);
                }
            }
            for (long troopId : removeTroopIds) {
                zone.removeTroop(troopId);
            }
        }
        return troops;
    }

    public List<PortalLine> findPortalLineInViewport(long nodeId) {
        List<PortalLine> lines = new ArrayList<PortalLine>();
        Set<MapZone> zones = this.getMapZonesNearByMapNode(nodeId);

        for (MapZone zone : zones) {
            List<Long> removePortalLineIds = new ArrayList<Long>();
            for (Long protalLineId : zone.getPortalLines()) {
                PortalLine line = AlliancePortalManager.instance.get(protalLineId);
                if (line == null) {
                    LoggerService.debug("error line " + protalLineId + ", zone " + zone.getIndex() + ", viewport " + nodeId);
                    removePortalLineIds.add(protalLineId);
                    continue;
                }
                if (lines.contains(line)) {
                    continue;
                }
                Segment segmentInt = new Segment(MapNode.idToX(line.getFrom()), MapNode.idToY(line.getFrom()), MapNode.idToX(line.getTo()), MapNode.idToY(line.getTo()));
                Rect viewportRect = getViewportRect(nodeId);
                if (segmentInt.isIntersect(viewportRect)) {
                    lines.add(line);
                }
            }
            for (long protalLineId : removePortalLineIds) {
                zone.removePortalLine(protalLineId);
            }
        }
        return lines;
    }

    //
    // public List<MapNode> getMapNodeInViewport(long nodeId, long oldNodeId) {
    // List<MapNode> nodes = new ArrayList<MapNode>();
    // List<MapZone> zones = this.getMapZonesNearByMapNode(nodeId);
    // if (oldNodeId != -1) {
    // List<MapZone> oldZones = this.getMapZonesNearByMapNode(oldNodeId);
    // for (MapZone zone : oldZones) {
    // zones.remove(zone);
    // }
    // }
    // for (MapZone zone : zones) {
    // for (Long mapNodeId : zone.getNodes()) {
    // MapNode node = WorldEntityManager.instance.getMapNodeRead(mapNodeId);
    // nodes.add(node);
    // }
    // }
    // return nodes;
    // }

    public void changeUserViewport(long userId, long nodeId) {
        clearUserViewPort(userId);
        WorldUser user = WorldUserManager.getInstance().getUserWrite(userId);
        user.setViewportNodeId(nodeId);
        MapZone newMapZone = MapNodeManager.getInstance().getMapZone(nodeId);
        newMapZone.addWatcher(userId);
        user.update();
    }

    public void clearUserViewPort(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserWrite(userId);
        MapZone mapZone = MapNodeManager.getInstance().getMapZone(user.getViewportNodeId());
        mapZone.removeWatcher(userId);
        user.setViewportNodeId(-1);
        user.update();
    }

    public void testMoveTo(UserInfo user, CityMoveType moveType, Long to) {
        long moveFrom = user.getCityNodeId();
        if (to == null) {
            if (moveType == CityMoveType.BurnToMove) {
                to = WorldMapRegionManager.instance.getAttackToMoveCityNodeId();
            } else {
                to = WorldMapRegionManager.instance.getRandomScrollCityNodeId();
            }
        }
        MapNodeManager.getInstance().lockNode(to);
        long moveTo = to;
        user.setCityNodeId(moveTo);
        AccountService.instance.update(user);
        MapNode oldNode = MapNodeManager.getInstance().getMapNodeWrite(moveFrom);
        LoggerService.debug("moveTo nodeType:{},class:{},uid:{},from:{}", oldNode.getType(), oldNode.getClass().toString(), user.getId(), moveFrom);
        CityNode oldCity = (CityNode) oldNode;
        oldCity.delete();
        oldCity.unSync();
        CityNode newCity = (CityNode) MapNodeManager.getInstance().testCreateCityNode(moveTo, user.getId(), oldCity.getLevel(), oldCity.hasFog(), oldCity.hasProtect(), false);
        newCity.setBurning(oldCity.isBurning());
        newCity.update();

        CommonResponse.getUpdate(user.getId()).setPosition(MapNode.idToX(moveTo), MapNode.idToY(moveTo));

        Set<Long> oldNodeWatchers = Sets.newHashSet(WorldMapManager.instance.findWatchersWithNode(oldCity));
        oldNodeWatchers.remove(user.getId());
        upateUserViewPort(oldNodeWatchers, moveFrom);

        Set<Long> newNodeWatchers = Sets.newHashSet(WorldMapManager.instance.findWatchersWithNode(newCity));
        newNodeWatchers.add(user.getId());
        upateUserViewPort(newNodeWatchers, moveTo);

        Set<Long> troops = oldCity.getMarchingTroops().keySet();
        for (long tid : troops) {
            MarchingTroop marchingTroop = MarchingTroopManager.getInstance().getTroopRead(tid);
            Set<Long> temp = Sets.newHashSet();
            temp.addAll(oldNodeWatchers);
            temp.addAll(newNodeWatchers);
            CrossOptimizeManager.sendSyncMapDataMarchingTroopMessage(temp, marchingTroop, true);
        }

        if (moveType == CityMoveType.BurnToMove) {
            Mails.sendCityMoveMail(user, moveFrom, moveTo, null);
            UserProtectService.instance.recordBurnToMove(user.getId());
        }

        TowerManager.instance.clear(user.getId());
        CheaterService.instance.addTeleportLog(user.getId());
    }

    public void moveTo(UserInfo user, CityMoveType moveType, Long to) {
        long moveFrom = user.getCityNodeId();
        if (to == null) {
            if (moveType == CityMoveType.BurnToMove) {
                to = WorldMapRegionManager.instance.getAttackToMoveCityNodeId();
            } else {
                to = WorldMapRegionManager.instance.getRandomScrollCityNodeId();
            }
        } else {
            Assertion.isTrue(WorldMapRegionManager.instance.isNodeRegionOpen(to), RPCErrorType.ErrorRegionNotOpen, "region not open!user=%d, to=%d",
                    user.getId(), to);

        }
        MapNodeManager.getInstance().lockNodes(moveFrom, to);
        dismissEnemyRally(user);
        long moveTo = to;
        user.setCityNodeId(moveTo);
        AccountService.instance.update(user);
        if (!user.isLocalUser()) {
            SpaceWarFlagService.instance.moveInOtherSvr(user, moveTo);
        }
        MapNode oldNode = MapNodeManager.getInstance().getMapNodeWrite(moveFrom);
        LoggerService.debug("moveTo nodeType:{},class:{},uid:{},from:{},to:{}", oldNode.getType(), oldNode.getClass().toString(), user.getId(), moveFrom, moveTo);
        CityNode oldCity = (CityNode) oldNode;
        oldCity.delete();
        oldCity.unSync();
        CityNode newCity = (CityNode) MapNodeManager.getInstance().createCityNode(moveTo, user.getId(), oldCity.getLevel(), oldCity.hasFog(), oldCity.hasProtect(), false);
        newCity.setBurning(oldCity.isBurning());
        newCity.update();
        
        GoldFarmerService.instance.logMoveCity(user, moveType, moveFrom, moveTo);
        
        CommonResponse.getUpdate(user.getId()).setPosition(MapNode.idToX(moveTo), MapNode.idToY(moveTo));
        CommonResponse.getUpdate(user.getId()).realServerId = user.getFromServerId();
        CommonResponse.getUpdate(user.getId()).realX = user.getRealX();
        CommonResponse.getUpdate(user.getId()).realY = user.getRealY();

        Set<Long> oldNodeWatchers = Sets.newHashSet(WorldMapManager.instance.findWatchersWithNode(oldCity));
        oldNodeWatchers.remove(user.getId());
        upateUserViewPort(oldNodeWatchers, moveFrom);

        Set<Long> newNodeWatchers = Sets.newHashSet(WorldMapManager.instance.findWatchersWithNode(newCity));
        newNodeWatchers.add(user.getId());
        upateUserViewPort(newNodeWatchers, moveTo);

        Set<Long> troops = oldCity.getMarchingTroops().keySet();
        for (long tid : troops) {
            MarchingTroop marchingTroop = MarchingTroopManager.getInstance().getTroopRead(tid);
            Set<Long> temp = Sets.newHashSet();
            temp.addAll(oldNodeWatchers);
            temp.addAll(newNodeWatchers);
            CrossOptimizeManager.sendSyncMapDataMarchingTroopMessage(temp, marchingTroop, true);
        }

        if (moveType == CityMoveType.BurnToMove) {
            Mails.sendCityMoveMail(user, moveFrom, moveTo, null);
            UserProtectService.instance.recordBurnToMove(user.getId());
        }

        TowerManager.instance.clear(user.getId());
        CheaterService.instance.addTeleportLog(user.getId());
        addMoveCityLog(user.getId(), moveFrom, moveTo, moveType);
        if (user.hasAlliance()) {
            AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), GlobalType.mapAllianceCity);
            if (allianceCity != null && !allianceCity.isDemolished()) {
                AllianceMember chief = AllianceService.instance.getAllianceChief(user.getAllianceId());
                if (chief != null && chief.getUserId() == user.getId()) {
                    AllianceService.instance.refreshAllianceMoveCityCenterInfo(user.getAllianceId());
                }
            }
        }
        
        AutomaticKillMonster akm = AutomaticKMService.instance.getAutomaticKillMonster(user.getId());
        if (akm != null && akm.getAutoState()==1) {
            AutomaticKMService.instance.fillAutomaticKillMonsterLog(user.getId(), AutomaticKillMonsterEnum.moveCity1.id());
            akm.setAutoState(0);
            AutomaticKMService.instance.update(akm);
            CommonResponse.getUpdate(user.getId()).stopAutomaticKillMonster = true;
        }
    }

    public void dismissEnemyRally(UserInfo user) {
        Map<Long, Long> rallyTroops = MapNodeTroopManager.getDefendingTroopManager().getRallyingTroops(user.getCityNodeId());
        for (Entry<Long, Long> ent : rallyTroops.entrySet()) {
            long troopId = ent.getKey();
            long userId = ent.getValue();
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(userId, troopId);
            if (troopInfo != null && troopInfo.getRallyNodeId() == user.getCityNodeId() && troopInfo.getMarchType() == MarchType.rally
                    && troopInfo.getStatus() != TroopStatus.marching) {
                UserInfo troopUser = AccountService.instance.getUserInfo(troopInfo.getUserId());
                AllianceRallyService.instance.dismissRally(troopUser, troopInfo.getId());
                if (troopUser.getFromServerId() == ConstantConfig.server_id) {
                    ChatService.instance.addDismissEnemyRallyMessage(troopUser.getAllianceId(), user.getName(), MapNode.idToX(user.getCityNodeId()),
                            MapNode.idToY(user.getCityNodeId()));
                } else {
                    RPCDismissEnemyRally.Request request = new RPCDismissEnemyRally.Request();
                    request.fromServerId = ConstantConfig.server_id;
                    request.toServerId = troopUser.getFromServerId();
                    request.allianceId = troopUser.getAllianceId();
                    request.dismissName = user.getName();
                    request.dismissX = MapNode.idToX(user.getCityNodeId());
                    request.dismissY = MapNode.idToY(user.getCityNodeId());
                    GSService.instance.sendCrossRequest(request);
                }
            }
        }
    }

    private void upateUserViewPort(Collection<Long> watcherIds, long viewportNodeId) {
        CrossOptimizeManager.sendSyncMapDataUpdateUsersViewPort(watcherIds, viewportNodeId);
    }

    public boolean getClearRectNodeIdList(Rect rect, List<Long> nodeList) {
        List<MapZone> zones = new ArrayList<MapZone>();
        if (rect.left < 0 || rect.right > getMapWidth() || rect.top < 0 || rect.bottom > getMapHeight()) {
            return false;
        }
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldMapManager.instance.getMapHeight() - 1);
                long id = MapNode.toId(x1, y1);
                nodeList.add(id);
                MapZone mapZone = MapNodeManager.getInstance().getMapZone(id);
                if (!zones.contains(mapZone)) {
                    zones.add(mapZone);
                }
            }
        }
        for (MapZone mapZone : zones) {
            for (long nodeId : mapZone.getNodes()) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                if (!node.isBlock() && !node.isEmpty() && !node.isDeleted() && node.getRect().isIntersect(rect)) {
                    LoggerService.trace("mapnode area {} is not clear, node id {}, type {} ", rect.toString(), node.getId(), node.getType().toString());
                    return false;
                }
            }
        }

        boolean blocked = MapNodeManager.getInstance().isBlocked(rect);
        return !blocked;
    }

    public boolean isClearRect(Rect rect) {
        return isClearRect(rect, false);
    }

    public List<MapNode> getRectOverlapNodes(Rect rect) {
        List<MapNode> result = new ArrayList<>();
        List<MapZone> zones = new ArrayList<MapZone>();
        if (rect.left < 0 || rect.right > getMapWidth() || rect.top < 0 || rect.bottom > getMapHeight()) {
            return result;
        }
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldMapManager.instance.getMapHeight() - 1);
                long id = MapNode.toId(x1, y1);
                MapZone mapZone = MapNodeManager.getInstance().getMapZone(id);
                if (!zones.contains(mapZone)) {
                    zones.add(mapZone);
                }
            }
        }
        for (MapZone mapZone : zones) {
            for (long nodeId : mapZone.getNodes()) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                if (!node.isBlock() && !node.isEmpty() && !node.isDeleted() && node.getRect().isIntersect(rect)) {
                    result.add(node);
                }
            }
        }
        return result;
    }

    public boolean isClearRect(Rect rect, boolean ignoreBlock) {
        List<MapZone> zones = new ArrayList<MapZone>();
        if (rect.left < 0 || rect.right > getMapWidth() || rect.top < 0 || rect.bottom > getMapHeight()) {
            return false;
        }
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldMapManager.instance.getMapHeight() - 1);
                long id = MapNode.toId(x1, y1);
                MapZone mapZone = MapNodeManager.getInstance().getMapZone(id);
                if (!zones.contains(mapZone)) {
                    zones.add(mapZone);
                    ;
                }
            }
        }
        for (MapZone mapZone : zones) {
            for (long nodeId : mapZone.getNodes()) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                if (!node.isBlock() && !node.isEmpty() && !node.isDeleted() && node.getRect().isIntersect(rect)) {
                    LoggerService.trace("mapnode area {} is not clear, node id {}, type {} ", rect.toString(), node.getId(), node.getType().toString());
                    return false;
                }
            }
        }
        if (!ignoreBlock) {
            boolean blocked = MapNodeManager.getInstance().isBlocked(rect);
            return !blocked;
        } else {
            return true;
        }
    }

    public boolean isValidPos(int x, int y) {
        return x >= 0 && x < this.getMapWidth() && y >= 0 && y < this.getMapHeight();
    }

    @SuppressWarnings("rawtypes")
    public void clearTimeoutNpcNodes() {
        long resourceTime = Time.nowLong() - GlobalConf.instance.getMonsterNodeLifeTime() * Time.Second;
        long globalId = AllianceBossWarManager.instance.getCurrentStateId();
        AllianceBossGlobalState global = null;
        if (globalId > 0) {
            global = AllianceBossService.instance.getAllianceBossGlobalStateById(globalId);
        }
        Set<Long> allianceBossQuarterSet = new HashSet<Long>();
        if (global != null && global.isViewTime()) {
            allianceBossQuarterSet = AllianceBossService.instance.getAllianceBossQuarterSet(-1);
        }
        List<Map> resultMap = GameStorageManager.getInstance().getDbTool().getList("select id, node_id from npc_node where create_time < ? and gid = ? limit 2000",
                new Object[] { resourceTime, GlobalType.mapNpc1.getId() });
        for (Map dataItem : resultMap) {
            long id = (Long) dataItem.get("id");
            long nodeId = ((Number) dataItem.get("node_id")).longValue();
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            boolean empty = mapNode.getDefendTroops().isEmpty() && mapNode.getMarchingTroops().isEmpty() && mapNode.getRallyingTroops().isEmpty() && mapNode.getWaitingAttackTroops().isEmpty();
            if (mapNode.isNpc4()) {
                if (global != null && global.isViewTime()) {
                    empty = empty && allianceBossQuarterSet.contains(nodeId);
                }
            }
            if (empty) {
                mapNode = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
                if (mapNode.isNpc()) {
                    mapNode.delete();
                }
                NpcNodeInfo npcInfo = new NpcNodeInfo();
                npcInfo.setEntryObjectId(id);
                NpcService.instance.delete(npcInfo);
            }
        }
    }

    @SuppressWarnings("rawtypes")
    public void clearTimeoutNormalResourceNodes() {
        long resourceTime = Time.nowLong() - GlobalConf.instance.getResourceNodeLifeTime() * Time.Second;
        List<Map> resultMap = GameStorageManager.getInstance().getDbTool().getList(
                "select id, node_id from resource_node where create_time < ? and gid in(?,?,?,?,?) limit 2000",
                new Object[] { resourceTime, GlobalType.mapFoodMine.getId(), GlobalType.mapOilMine.getId(), GlobalType.mapIronMine.getId(), GlobalType.mapRareEarthMine.getId(),
                        GlobalType.mapMojoMine.getId() });
        for (Map dataItem : resultMap) {
            long id = (Long) dataItem.get("id");
            long nodeId = ((Number) dataItem.get("node_id")).longValue();
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            boolean empty = mapNode.getDefendTroops().isEmpty() && mapNode.getMarchingTroops().isEmpty() && mapNode.getRallyingTroops().isEmpty() && mapNode.getWaitingAttackTroops().isEmpty();
            if (empty) {
                mapNode = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
                if (mapNode.isResourceNode()) {
                    mapNode.delete();
                }
                ResourceNodeInfo nodeInfo = new ResourceNodeInfo();
                nodeInfo.setEntryObjectId(id);
                FarmService.instance.delete(nodeInfo);
            }
        }
    }

    public boolean isEnemyMapNode(long userId, long nodeId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        if (userInfo.hasAlliance()) {
            if (node.isAllianceNode()) {
                long allianceId = ((AllianceMapNode) node).getAllianceId();
                return userInfo.getAllianceId() != allianceId;
            } else {
                return node.getUserId() != -1 && node.getUserId() != userId;
            }
        } else {
            return node.getUserId() != -1 && node.getUserId() != userId;
        }
    }

    public Rect getRectInt(int gid, int level, long nodeId) {
        MapBuildingConf conf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, level);
        if (conf == null) {
            LoggerService.error("can not find map building conf! gid={}, level={}", gid, level);
        }
        int x = MapNode.idToX(nodeId);
        int y = MapNode.idToY(nodeId);
        return new Rect(x, y, x + conf.getWidth(), y + conf.getHeight());
    }

    public int getMapWidth() {
        return ConfigManager.getInstance().getBigMapParamsConf().getWidth();
    }

    public int getMapHeight() {
        return ConfigManager.getInstance().getBigMapParamsConf().getHeight();
    }

    public int getZoneWidth() {
        return (int) Math.ceil(getMapWidth() / (double) MapZone.width);
    }

    public int getZoneHeight() {
        return (int) Math.ceil(getMapHeight() / (double) MapZone.height);
    }

    /**
     * 按照搜索要求寻找活动怪物节点
     * 
     * @param sourceNodeId：
     *            玩家当前节点坐标
     * @param type
     * @param minLevel
     * @param maxLevel
     * @return
     */
    public MapNode findActivityMonsterNodes(long sourceNodeId, GlobalType type, int minLevel, int maxLevel) {
        MapZone sourceZone = MapNodeManager.getInstance().getMapZone(sourceNodeId);
        MapZone[] zones = MapNodeManager.getInstance().getZones();
        boolean highHpMonster = Math.random() < 0.3;

        int maxZoneWidth = WorldMapManager.instance.getZoneWidth();
        int maxZoneHeight = WorldMapManager.instance.getZoneHeight();

        //key: distance, values: lowHpMonsterList
        Map<Integer, List<MapNode>> lowHpMonsterMap = new HashMap<>();
        MapNode sourceNode = MapNodeManager.getInstance().get(sourceNodeId);
        boolean sourceInBlack = this.isNodeInBlackLand(sourceNodeId);
        for (int distance = 0; distance <= 10; distance++) {
            Set<Integer> zoneIndexs = findZoneIndex(sourceZone.x(), sourceZone.y(), maxZoneWidth, maxZoneHeight, distance);
            List<MapNode> nodes = Lists.newArrayList();
            for (int zoneIndex : zoneIndexs) {
                nodes.addAll(findActivityMonsterNodes(sourceNode, sourceInBlack, zones[zoneIndex], type, minLevel, maxLevel));
            }
            
            if (nodes.size() > 0) {
                if (highHpMonster) {
                    List<MapNode> highHpMonsterNodes = Lists.newArrayList();
                    List<MapNode> lowHpMonsterNodes = Lists.newArrayList();
                    divideActivityMonsterNodesByHp(nodes, highHpMonsterNodes, lowHpMonsterNodes, 0.9);
                    if (highHpMonsterNodes.size() > 0) {
                        LoggerService.debug(
                                "findActivityMonsterNode source ({}, {}), type={}, minLevel={}, maxLevel={} random from highHpMonsterNode. distance={}, size={}",
                                sourceNode.x(), sourceNode.y(), type.id(), minLevel, maxLevel, distance, highHpMonsterNodes.size());
                        return highHpMonsterNodes.get((int) (Math.random() * highHpMonsterNodes.size()));
                    } else {
                        lowHpMonsterMap.put(distance, lowHpMonsterNodes);
                    }
                } else {
                    LoggerService.debug(
                            "findActivityMonsterNode source ({}, {}), type={}, minLevel={}, maxLevel={} random from allMonsterNode. distance={}, size={}",
                            sourceNode.x(), sourceNode.y(), type.id(), minLevel, maxLevel, distance, nodes.size());
                    return nodes.get((int) (Math.random() * nodes.size()));
                }
            }
        }

        if (lowHpMonsterMap.size() > 0) {
            for (int distance = 0; distance <= 10; distance++) {
                if (lowHpMonsterMap.containsKey(distance)) {
                    List<MapNode> nodes = lowHpMonsterMap.get(distance);
                    LoggerService.debug(
                            "findActivityMonsterNode source ({}, {}), type={}, minLevel={}, maxLevel={} random from fallback lowHpMonsterNodes. distance={}, size={}",
                            sourceNode.x(), sourceNode.y(), type.id(), minLevel, maxLevel, distance, nodes.size());
                    return nodes.get((int) (Math.random() * nodes.size()));
                }
            }
            return null;
        } else {
            LoggerService.debug(
                    "findActivityMonsterNode source ({}, {}), type={}, minLevel={}, maxLevel={} can not find node!", sourceNode.x(), sourceNode.y(), type.id(),
                    minLevel, maxLevel);
            return null;
        }
    }

    public MapNode findActivityMonsterFullHpNodes(long sourceNodeId, GlobalType type, int minLevel, int maxLevel) {
        MapZone sourceZone = MapNodeManager.getInstance().getMapZone(sourceNodeId);
        MapZone[] zones = MapNodeManager.getInstance().getZones();

        int maxZoneWidth = WorldMapManager.instance.getZoneWidth();
        int maxZoneHeight = WorldMapManager.instance.getZoneHeight();

        MapNode sourceNode = MapNodeManager.getInstance().get(sourceNodeId);
        boolean sourceInBlack = this.isNodeInBlackLand(sourceNodeId);
        for (int distance = 0; distance <= 10; distance++) {
            Set<Integer> zoneIndexs = findZoneIndex(sourceZone.x(), sourceZone.y(), maxZoneWidth, maxZoneHeight, distance);
            List<MapNode> nodes = Lists.newArrayList();
            for (int zoneIndex : zoneIndexs) {
                nodes.addAll(findActivityMonsterNodes(sourceNode, sourceInBlack, zones[zoneIndex], type, minLevel, maxLevel));
            }
            if (nodes.size() > 0) {
                List<MapNode> fullHpNodes = Lists.newArrayList();
                for (MapNode n : nodes) {
                    if (n instanceof ActivityNPCNode) {
                        if (((ActivityNPCNode) n).getHp() >= 1.0f) {
                            fullHpNodes.add(n);
                        }
                    }
                }
                if (fullHpNodes.size() > 0) {
                    LoggerService.debug(
                            "findActivityMonsterFullHpNodes source ({}, {}), type={}, minLevel={}, maxLevel={} random from fullHpNodes. distance={}, size={}",
                            sourceNode.x(), sourceNode.y(), type.id(), minLevel, maxLevel, distance, fullHpNodes.size());
                    return fullHpNodes.get((int) (Math.random() * fullHpNodes.size()));
                }
            }
        }

        LoggerService.debug("findActivityMonsterFullHpNodes source ({}, {}), type={}, minLevel={}, maxLevel={} can not find node!", sourceNode.x(),
                sourceNode.y(), type.id(), minLevel, maxLevel);
        return null;
    }

    private void divideActivityMonsterNodesByHp(List<MapNode> nodes, List<MapNode> highHpMonsterNodes, List<MapNode> lowHpMonsterNodes, double hp) {
        for (MapNode n : nodes) {
            if (n instanceof ActivityNPCNode) {
                if (((ActivityNPCNode) n).getHp() > hp) {
                    highHpMonsterNodes.add(n);
                } else {
                    lowHpMonsterNodes.add(n);
                }
            } else {
                LoggerService.error("node error! node ({}, {}), gid={}, nodeType={}, not activityNpcNode??", n.x(), n.y(), n.getGid(), n.getClass().getName());
            }
        }

    }

    private List<MapNode> findActivityMonsterNodes(MapNode sourceNode, boolean sourceInBlack, MapZone mapZone, GlobalType type, int minLevel, int maxLevel) {
        boolean viceBlackLand = ViceCityWarService.instance.isBlackLand();
        List<MapNode> mapNodes = Lists.newArrayList();
        for (long nodeId : mapZone.getNodes()) {
            MapNode node = MapNodeManager.getInstance().get(nodeId);
            if (node == null) {
                LoggerService.debug("find a nodeId in zone but not exist");
            } else if (node.getType() == type && node.getLevel() <= maxLevel && node.getLevel() >= minLevel) {
                if (!WorldMapRegionManager.instance.isNodeRegionOpen(nodeId)) {
                    continue;
                }

                if(!node.getMarchingTroops().isEmpty() || node.inBattle){

                    continue;
                }

                /**
                 * 检查过黑土的条件，如果玩家城堡在黑土，可以忽略
                 * 如果玩家城堡不在黑土，那么需要避免出现跨黑土的寻怪操作
                 * 这个算法没有太考虑绕路可能，那个太复杂了
                 */
                boolean blackDistanceCheck = sourceInBlack;
                if (!blackDistanceCheck) {
                    Segment segment = MapNode.getSegment(sourceNode, node);
                    double blacklandDistance = this.computeBlacklandDistance(segment, viceBlackLand);
                    blackDistanceCheck = blacklandDistance == 0;
                }
                if (blackDistanceCheck) {
                    mapNodes.add(node);
                }
            }
        }
        return mapNodes;

    }

    /**
     * 寻找到以(sourceZoneX, sourceZoneY)为中心，距离是distance的所有zone列表
     * 
     * @param sourceZoneX
     * @param sourceZoneY
     * @param maxZoneWidth
     * @param maxZoneHeight
     * @param distance
     * @return
     */
    private Set<Integer> findZoneIndex(int sourceZoneX, int sourceZoneY, int maxZoneWidth, int maxZoneHeight, int distance) {
        Set<Integer> zoneIndexes = new HashSet<>();
        int top = sourceZoneY - distance;
        int bottom = sourceZoneY + distance;
        int left = sourceZoneX - distance;
        int right = sourceZoneX + distance;

        int maxX = maxZoneWidth - 1;
        int maxY = maxZoneHeight - 1;
        
        for (int i = Math.max(0, left); i <= Math.min(right, maxX); i++) {
            if (top >= 0) {
                zoneIndexes.add(top * maxZoneWidth + i);
            }
            if (bottom <= maxY) {
                zoneIndexes.add(bottom * maxZoneWidth + i);
            }
        }
        for (int i = Math.max(0, top + 1); i <= Math.min(bottom - 1, maxY); i++) {
            if (left >= 0) {
                zoneIndexes.add(i * maxZoneWidth + left);
            }
            if (right <= maxX) {
                zoneIndexes.add(i * maxZoneWidth + right);
            }
        }

        return zoneIndexes;
    }

    public MapNode findNearestNodeWithLog(long userId, long sourceNodeId, GlobalType type, int minLevel, int maxLevel, int step) {
        AtomicInteger visitNodeCount = new AtomicInteger();
        MapNode node = findNearestNode(sourceNodeId,type, minLevel, maxLevel, step, visitNodeCount);
        LoggerService.debug("findNearestNodeWithLog result! user={}, minLevel={}, maxLevel={}, visitNodeCount={}, node={}",
                userId, minLevel, maxLevel, visitNodeCount.intValue(), sourceNodeId);
        return node;
    }

    public MapNode findNearestNode(long sourceNodeId, GlobalType type, int minLevel, int maxLevel, int step) {
        return findNearestNode(sourceNodeId,type, minLevel, maxLevel, step, new AtomicInteger(0));
    }

    public MapNode findNearestNode(long sourceNodeId, GlobalType type, int minLevel, int maxLevel, int step, AtomicInteger visitNodeCount) {
        MapZone sourceZone = MapNodeManager.getInstance().getMapZone(sourceNodeId);
        MapZone[] zones = MapNodeManager.getInstance().getZones();

        int offset = 0;
        int x = sourceZone.x();
        int y = sourceZone.y();
        int maxZoneWidth = WorldMapManager.instance.getZoneWidth();
        int maxZoneHeight = WorldMapManager.instance.getZoneHeight();
        int maxX = getZoneWidth() - 1;
        int maxY = getZoneHeight() - 1;

        MapNode sourceNode = MapNodeManager.getInstance().get(sourceNodeId);
        boolean sourceInBlack = this.isNodeInBlackLand(sourceNodeId);
        while (x + offset < maxZoneWidth || x - offset >= 0 || y + offset < maxZoneHeight || y - offset >= 0) {
            Set<Integer> zoneIndexes = new HashSet<Integer>();
            List<MapNode> mapNodes = new ArrayList<MapNode>();
            for (int offset2 = Math.max(0, offset - step + 1); offset2 <= offset; offset2++) {
                int top = y - offset2;
                int bottom = y + offset2;
                int left = x - offset2;
                int right = x + offset2;
                for (int i = Math.max(0, left); i <= Math.min(right, maxX); i++) {
                    if (top >= 0) {
                        zoneIndexes.add(top * maxZoneWidth + i);
                    }
                    if (bottom <= maxY) {
                        zoneIndexes.add(bottom * maxZoneWidth + i);
                    }
                }
                for (int i = Math.max(0, top + 1); i <= Math.min(bottom - 1, maxY); i++) {
                    if (left >= 0) {
                        zoneIndexes.add(i * maxZoneWidth + left);
                    }
                    if (right <= maxX) {
                        zoneIndexes.add(i * maxZoneWidth + right);
                    }
                }
            }

            boolean viceBlackLand = ViceCityWarService.instance.isBlackLand();
            for (int index : zoneIndexes) {
                MapZone zone = zones[index];
                for (long nodeId : zone.nodes) {
                    MapNode node = MapNodeManager.getInstance().get(nodeId);
                    visitNodeCount.incrementAndGet();
                    if (node == null) {
                        LoggerService.debug("find a nodeId in zone but not exist");
                    } else if (node.getGid() == type.id() && node.getLevel() <= maxLevel && node.getLevel() >= minLevel && node.getDefendTroops().isEmpty()
                            && node.getMarchingTroops().isEmpty()) {
                        if (!WorldMapRegionManager.instance.isNodeRegionOpen(nodeId)) {
                            continue;
                        }
                        Segment segment = MapNode.getSegment(sourceNode, node);
                        double blacklandDistance = this.computeBlacklandDistance(segment, viceBlackLand);

                        if (blacklandDistance == 0 || this.isNodeInBlackLand(nodeId) || sourceInBlack) {
                            if (node.isResourceNode() && !node.isSuperResourceNode()) {
                                ResourceNodeInfo resourceInfo = FarmService.instance.getResourceNodeInfoByNodeId(node.getId());
                                if (resourceInfo == null) {
                                    continue;
                                }
                                int left = resourceInfo.getLeftResource();
                                FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(node.getGid(), node.getLevel());
                                if ((left * 100 / conf.getStock()) < 70) {
                                    continue;
                                }
                            }
                            if (checkMapNpcArtifact1MapNodeStausCanNotChoose(sourceNodeId, node)) {
                                continue;
                            }
                            mapNodes.add(node);
                        }
                    }
                }
            }
            if (mapNodes.size() > 0) {
                return mapNodes.get((int) (Math.random() * mapNodes.size()));
            } else {
                offset += step;
            }
        }

        return null;
    }

    /**
     * 检查丧尸暴动怪物搜索时检查当前玩家没有集结的怪物&不在战争状态&没有别人在行军中
     *
     * @param sourceMapNodeId
     * @param node
     * @return
     */
    private boolean checkMapNpcArtifact1MapNodeStausCanNotChoose(long sourceMapNodeId, MapNode node) {
        try {
            if (node.getType() == GlobalType.mapNpcArtifact1) {
                if (node.inBattle) {
                    LoggerService.debug("Node is in battle, skip node, id ={}, x={}, y={}", node.id, node.x(), node.y());
                    return true;
                }

                if (node.getMarchingTroops() != null && node.getMarchingTroops().size() > 0) {
                    LoggerService.debug("Node is in have MarchingTroops, skip node, id ={}, x={}, y={}", node.id, node.x(), node.y());
                    return true;
                }

                long userId = 0L;
                MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(sourceMapNodeId);
                if (cityNode instanceof CityNode) {
                    CityNode userCityNode = (CityNode) cityNode;
                    userId = userCityNode.userId;
                } else {
                    return false;
                }

                List<TroopInfo> troops = TroopService.instance.getTroopInfoList(userId);
                for (TroopInfo troop : troops) {
                    if (troop.getMarchType() == MarchType.rally && troop.getToNodeId() == node.getId()) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("Search mapNode error happened, sourceMapNodeId={}, check node:{}", sourceMapNodeId, node.getId(), e);
        }
        return false;
    }

    public void processLogin(UserInfo userInfo) {
        WorldUser user = WorldUserManager.getInstance().getUserWrite(userInfo.getId());
        user.setViewportNodeId(-1);
        user.update();
        BattleService.instance.unwatchAllBattle(user.getId());
    }

    public Rect getBlacklandRect() {
        double centerX = WorldMapManager.instance.getMapWidth() / 2.0;
        double centerY = WorldMapManager.instance.getMapHeight() / 2.0;
        double blackLandSize = ConfigManager.getInstance().getBigMapParamsConf().getBlackPlaneSize() / 2.0;
        return new Rect(centerX - blackLandSize, centerY - blackLandSize, centerX + blackLandSize, centerY + blackLandSize);
    }
    
    public boolean isNodeInBlackLand(long nodeId){
        int x = MapNode.idToX(nodeId);
        int y = MapNode.idToY(nodeId);
        for (Rect blackRect: this.blacklandRectList) {
            if (blackRect.isIntersect(x, y)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isRectIntersectBlackLand(Rect rect){
        for (Rect blackRect : this.blacklandRectList) {
            if (rect.isIntersect(blackRect)) {
                return true;
            }
        }
        return false;
    }
    
    public Rect getBlackLandRect(WorldMapRegion worldMapRegion){
    	 double centerX = MapNode.idToX(worldMapRegion.centerPos);
         double centerY = MapNode.idToY(worldMapRegion.centerPos);
         return new Rect(centerX - worldMapRegion.maxRange, centerY - worldMapRegion.maxRange, centerX + worldMapRegion.maxRange, centerY + worldMapRegion.maxRange);
    }

    public Rect getKingdomLandRect() {
        double centerX = WorldMapManager.instance.getMapWidth() / 2.0;
        double centerY = WorldMapManager.instance.getMapHeight() / 2.0;
        double kingdomLandSize = ConfigManager.getInstance().getBigMapParamsConf().getKingdomSize() / 2.0;
        return new Rect(centerX - kingdomLandSize, centerY - kingdomLandSize, centerX + kingdomLandSize, centerY + kingdomLandSize);
    }

    public void checkMoveCityCondition(UserInfo user, long moveTo) {
        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(user.getId()), RPCErrorType.ErrorMoveCityWithBattleTroopLimit, "user %d has troop in battle, not allowed to recall", user
                .getId());
        Assertion.isFalse(moveTo == user.getCityNodeId(), RPCErrorType.ErrorDataError, "move city , pos not changed");

        MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        if (WorldMapManager.instance.isRectIntersectBlackLand(cityNode.getRect(moveTo)) && CityService.instance.getCityLevel(user.getId()) < GlobalConf.instance.getBlacklandLimitLevel()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "can not move to blackland if city level less 10");
        }
        
        Assertion.isFalse(cityNode.getRect(moveTo).isIntersect(WorldMapManager.instance.getKingdomLandRect()), RPCErrorType.ErrorDataError, "can not move city to empire area");

        Rect rect = getRectDebug(moveTo);
        if (isClearRectDebug(rect, false)) {
            MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(moveTo);
            if (!toNode.isEmpty()) {
                long userId = 0;
                if (toNode instanceof CityNode) {
                    userId = ((CityNode) toNode).getUserId();
                }
                LoggerService.debug("move city mapnode area {} is not clear, node id {} not empty, current type {} user {}", rect.toString(), moveTo,
                        toNode.getType().toString(), userId);
            } else {
                LoggerService.debug("move city mapnode area {} is clear and node id {} is empty", rect.toString(), moveTo);
            }
        }
    }
    
    public Rect getRectDebug(long id) {
        int x = MapNode.idToX(id);
        int y = MapNode.idToY(id);
        return new Rect(x, y, x + getWidthDebug(), y + getHeightDebug());
    }
    
    public int getWidthDebug() {
        if (getMapCityConfDebug() == null) {
            return 0;
        } else {
            return getMapCityConfDebug().getWidth();
        }
    }

    private MapBuildingConf getMapCityConfDebug() {
    	MapBuildingConf mapBuildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(GlobalType.mapCity.getId(), 0);
        return mapBuildingConf;
    }

    public int getHeightDebug() {
        if (getMapCityConfDebug() == null) {
            return 0;
        } else {
            return getMapCityConfDebug().getHeight();
        }
    }

    
    public boolean isClearRectDebug(Rect rect, boolean ignoreBlock) {
        List<MapZone> zones = new ArrayList<MapZone>();
        if (rect.left < 0 || rect.right > getMapWidth() || rect.top < 0 || rect.bottom > getMapHeight()) {
            return false;
        }
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldMapManager.instance.getMapHeight() - 1);
                long id = MapNode.toId(x1, y1);
                MapZone mapZone = MapNodeManager.getInstance().getMapZone(id);
                if (!zones.contains(mapZone)) {
                    zones.add(mapZone);
                }
            }
        }
        for (MapZone mapZone : zones) {
            for (long nodeId : mapZone.getNodes()) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                if (!node.isBlock() && !node.isEmpty() && !node.isDeleted() && node.getRect().isIntersect(rect)) {
                    long userId = 0;
                    if (node instanceof CityNode) {
                        userId = ((CityNode) node).getUserId();
                    }
                    LoggerService.debug("move city mapnode area {} is not clear, node id {}, type {} , userId {}", rect.toString(), node.getId(),
                            node.getType().toString(), userId);
                    return false;
                }
            }
        }
        if (!ignoreBlock) {
            boolean blocked = isBlockedDebug(rect);
            return !blocked;
        } else {
            return true;
        }
    }
    
    public boolean isBlockedDebug(Rect rect) {
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldMapManager.instance.getMapHeight() - 1);
                if (MapNodeManager.getInstance().isBlocked(MapNode.toId(x1, y1))) {
                	LoggerService.debug("move city mapnode area {} is blocked, node id {} ", MapNode.toId(x1, y1));
                    return true;
                }
            }
        }
        return false;
    }

    private void checkAllianceMoveCondition(UserInfo user, long moveTo) {
        int[] pos = AllianceService.instance.getMoveCityAllianceCenter(user.getAllianceId());
        int targetX = -1;
        int targetY = -1;
        int range = 0;
        if (pos[0] >= 0) {
            targetX = pos[0];
            targetY = pos[1];
            range = GlobalConf.instance.getAlliFlyCityCenterDistance();
        } else if (pos[2] >= 0) {
            targetX = pos[2];
            targetY = pos[3];
            range = GlobalConf.instance.getAlliFlyCityOwnerDistance();
        }

        Assertion.isTrue(range > 0, RPCErrorType.ErrorAllianceMove, "user %d alliance %d can not find center pos!", user.getId(), user.getAllianceId());
        int sourceX = MapNode.idToX(moveTo);
        int sourceY = MapNode.idToY(moveTo);
        int left = targetX - range;
        int right = targetX + 1 + range;
        int top = targetY + 1 + range;
        int bottom = targetY - range;
        Assertion.isTrue(sourceX >= left && sourceX + 1 <= right && sourceY >= bottom && sourceY + 1 <= top, RPCErrorType.ErrorAllianceMove,
                "user %d alliance %d source (%d,%d) target (%d, %d) range %d", user.getId(), user.getAllianceId(), sourceX, sourceY, targetX, targetY, range);
        Assertion.isTrue(TroopService.instance.getTroopInfoList(user.getId()).size() == 0, RPCErrorType.ErrorBattleTroopLimit, "user %d has troop out!",
                user.getId());
    }

    public void allianceMoveCity(long userId, long moveTo) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorAllianceMove, "user %d has no alliance!", userId);
        checkMoveCityCondition(user, moveTo);
        checkAllianceMoveCondition(user, moveTo);

        WorldMapManager.instance.moveTo(user, CityMoveType.AllianceMove, moveTo);
        UserMarketDataService.getInstance().setMoveCity(userId);
    }

    public long findAllianceMovePos(UserInfo user) {
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorAllianceMove, "user %d has no alliance!", user.getId());
        int[] pos = AllianceService.instance.getMoveCityAllianceCenter(user.getAllianceId());
        int centerX = -1;
        int centerY = -1;
        int range = 0;
        if (pos[0] >= 0) {
            centerX = pos[0];
            centerY = pos[1];
            range = GlobalConf.instance.getAlliFlyCityCenterDistance();
        } else if (pos[2] >= 0) {
            centerX = pos[2];
            centerY = pos[3];
            range = GlobalConf.instance.getAlliFlyCityOwnerDistance();
        }

        Assertion.isTrue(range > 0, RPCErrorType.ErrorAllianceMove, "user %d alliance %d can not find center pos!", user.getId(), user.getAllianceId());
        long posId = findAllianceMovePos(centerX, centerY, range);
        Assertion.isTrue(posId > 0, RPCErrorType.ErrorAllianceMove, "user %d alliance %d center (%d,%d) can not find alliance move pos!", user.getId(),
                user.getAllianceId(), centerX, centerY);
        return posId;
    }

    private static Random random = new Random();
    private long findAllianceMovePos(int centerX, int centerY, int range) {
        boolean[][] block = fillBlockMap(centerX, centerY, range);

        List<Long> posIdList = new ArrayList<Long>();
        for (int r = 2; r <= range; r++) {
            //按照离中心远近来选择可以跳的点
            for (int x = range - r; x <= range + r; ++x) {
                int y = range - r;
                if (isClear(block, x, y)) {
                    int x1 = x + centerX - range;
                    int y1 = y + centerY - range;
                    posIdList.add(MapNode.toId(x1, y1));
                }
                
                y = range + r;
                if (isClear(block, x, y)) {
                    int x1 = x + centerX - range;
                    int y1 = y + centerY - range;
                    posIdList.add(MapNode.toId(x1, y1));
                }
            }
            
            for (int y = range - r + 1; y <= range + r - 1; ++y) {
                int x = range - r;
                if (isClear(block, x, y)) {
                    int x1 = x + centerX - range;
                    int y1 = y + centerY - range;
                    posIdList.add(MapNode.toId(x1, y1));
                }

                x = range + r;
                if (isClear(block, x, y)) {
                    int x1 = x + centerX - range;
                    int y1 = y + centerY - range;
                    posIdList.add(MapNode.toId(x1, y1));
                }
            }
            if (posIdList.size() > 0) {
                return posIdList.get(random.nextInt(posIdList.size()));
            }
        }
        return -1;
    }

    private boolean isClear(boolean[][] block, int x, int y) {
        for (int x1 = x; x1 <= x + 1; x1++) {
            for (int y1 = y; y1 <= y + 1; y1++) {
                if (x1 < block.length && y1 < block[x1].length) {
                    if (block[x1][y1]) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * 生成一个是否有障碍的数组
     * 
     * @param centerX
     * @param centerY
     * @param range
     * @return
     */
    private boolean[][] fillBlockMap(int centerX, int centerY, int range) {
        boolean[][] block = new boolean[2 * range + 2][2 * range + 2];
        List<MapZone> zones = new ArrayList<MapZone>();
        for (int x = 0; x < block.length; ++x) {
            for (int y = 0; y < block[x].length; ++y) {
                int x1 = x + centerX - range;
                int y1 = y + centerY - range;

                if (x1 >= 0 && x1 < this.getMapWidth() && y1 >=0 && y1 < this.getMapHeight()) {
                    long id = MapNode.toId(x1, y1);
                    block[x][y] = MapNodeManager.getInstance().isBlocked(id);
                    MapZone mapZone = MapNodeManager.getInstance().getMapZone(id);
                    if (!zones.contains(mapZone)) {
                        zones.add(mapZone);
                    }
                } else {
                    block[x][y] = true;
                }
            }
        }
        
        for (MapZone mapZone : zones) {
            for (long nodeId : mapZone.getNodes()) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
                if (!node.isBlock() && !node.isEmpty() && !node.isDeleted()) {
                    Rect r = node.getRect();
                    for (int x1 = (int) r.left; x1 < (int) r.right; x1++) {
                        for (int y1 = (int) r.top; y1 < (int) r.bottom; y1++) {
                            int x = x1 - centerX + range;
                            int y = y1 - centerY + range;
                            if (x >= 0 && y >= 0 && x < block.length && y < block[x].length) {
                                block[x][y] = true;
                            }
                        }
                    }
                }
            }
        }
        return block;
    }

    public void advanceMoveCity(long userId, int serverId, long moveTo) {
        if (serverId == ConstantConfig.server_id) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            checkMoveCityCondition(user, moveTo);
            TroopService.instance.safeRemoveTroops(user.getId());
            WorldMapManager.instance.moveTo(user, CityMoveType.AdvanceMove, moveTo);
            CrossKingdomWarService.instance.checkMoveInDefBlackLandCondition(user, moveTo);
            UserMarketDataService.getInstance().setMoveCity(userId);
        } else {
            UserDataService.instance.transferToServer(userId, serverId, moveTo);
        }
    }

    public void refreshSuperResourceNode() {
        long resourceTime = Time.nowLong() - 12 * 3600 * Time.Second;
        List<Map> resultMap = GameStorageManager.getInstance().getDbTool().getList(
                "select id, node_id from resource_node where create_time < ? and gid in(?,?,?,?,?) limit 2000",
                new Object[] { resourceTime, GlobalType.mapAdvanceFoodMine.getId(), GlobalType.mapAdvanceOilMine.getId(), GlobalType.mapAdvanceIronMine.getId(),
                        GlobalType.mapAdvanceRareEarthMine.getId(), GlobalType.mapAdvanceMojoMine.getId() });
        for (Map dataItem : resultMap) {
            long nodeId = ((Number) dataItem.get("node_id")).longValue();
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            boolean empty = mapNode.getDefendTroops().isEmpty() && mapNode.getMarchingTroops().isEmpty() && mapNode.getRallyingTroops().isEmpty() && mapNode.getWaitingAttackTroops().isEmpty();
            if (empty) {
                mapNode = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
                if (mapNode.isResourceNode()) {
                    ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(nodeId);
                    int leftResource = nodeInfo.getLeftResource();
                    FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(nodeInfo.getNodeGid(), nodeInfo.getResourceLevel());
                    float rate = leftResource * 1f / conf.getStock();
                    ResourceNode node = (ResourceNode) mapNode;
                    if (node.isRecovering()) {
                        if (Time.nowInt() - nodeInfo.getRecoverTime() > 5 * 60) {
                            ScheduleEventManager.instance.submit(new FinishRecoverSuperResourceEvent(node.getId(), 30 * Time.Second));
                            LoggerService.error("find timout superResourceNode! id={}, expectTime={} ", node.getId(), nodeInfo.getRecoverTime());
                        }
                        continue;
                    }
                    node.startRecovering();
                    FarmService.instance.recoverSuperResourceNode(nodeId);
                    nodeInfo.setLeftResource((int) (nodeInfo.getLeftResource() * rate));
                    FarmService.instance.update(nodeInfo);
                    if (nodeInfo.getLeftResource() == 0 && !nodeInfo.isRecovering()) {
                        FarmService.instance.startRecover(nodeInfo);
                    }
                }
            }
        }
    }

    public long findNerestNpc4(long allianceId) {
        final long sourceId = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity).getNodeId();
        MapZone sourceZone = MapNodeManager.getInstance().getMapZone(sourceId);
        MapZone[] zones = MapNodeManager.getInstance().getZones();

        GlobalType type = GlobalType.mapNpc4;
        int minLevel = 0;
        int maxLevel = 10;
        int offset = 3;
        int x = sourceZone.x();
        int y = sourceZone.y();
        int maxZoneWidth = WorldMapManager.instance.getZoneWidth();
        int maxZoneHeight = WorldMapManager.instance.getZoneHeight();
        int maxX = getZoneWidth() - 1;
        int maxY = getZoneHeight() - 1;
        int step = 1;
        Set<Long> bossQuarterSet = AllianceBossService.instance.getAllianceBossQuarterSet(allianceId);
        List<MapNode> mapNodes = new ArrayList<MapNode>();
        while (x + offset < maxZoneWidth || x - offset >= 0 || y + offset < maxZoneHeight || y - offset >= 0) {
            List<Integer> zoneIndexes = new ArrayList<Integer>();
            int top = y - offset;
            int bottom = y + offset;
            int left = x - offset;
            int right = x + offset;
            for (int i = Math.max(0, left); i <= Math.min(right, maxX); i++) {
                if (top >= 0) {
                    zoneIndexes.add(top * maxZoneWidth + i);
                }
                if (bottom <= maxY) {
                    zoneIndexes.add(bottom * maxZoneWidth + i);
                }
            }
            for (int i = Math.max(0, top + 1); i <= Math.min(bottom - 1, maxY); i++) {
                if (left >= 0) {
                    zoneIndexes.add(i * maxZoneWidth + left);
                }
                if (right <= maxX) {
                    zoneIndexes.add(i * maxZoneWidth + right);
                }
            }
            for (int index : zoneIndexes) {
                MapZone zone = zones[index];
                for (long nodeId : zone.nodes) {
                    MapNode node = MapNodeManager.getInstance().get(nodeId);
                    if (node == null) {
                        LoggerService.debug("find a nodeId in zone but not exist");
                    } else if (node.getType() == type && node.getLevel() <= maxLevel && node.getLevel() >= minLevel && node.getDefendTroops().isEmpty() && node.getMarchingTroops().isEmpty()) {
                        if (!bossQuarterSet.contains(nodeId)) {
                            mapNodes.add(node);
                        }
                    }
                }
            }
            if (mapNodes.size() > 0) {
                break;
            } else {
                offset += step;
            }
        }

        if (mapNodes.size() > 0) {
            Collections.sort(mapNodes, new Comparator<MapNode>() {
                @Override
                public int compare(MapNode o1, MapNode o2) {

                    double dis1 = MapNode.distance(sourceId, o1.getId());
                    double dis2 = MapNode.distance(sourceId, o2.getId());
                    double doubleDiff = dis1 - dis2;
                    int diff = doubleDiff > 0 ? 1 : doubleDiff < 0 ? -1 : 0;
                    if (diff == 0) {
                        long longDiff = o1.getId() - o2.getId();
                        diff = longDiff > 0 ? 1 : longDiff < 0 ? -1 : 0;
                    }
                    return diff;
                }
            });

            return mapNodes.get(0).getId();
        } else {
            return -1;
        }
    }

    public boolean isCityRectClear(long nodeId) {
        Rect rect = WorldMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
        return WorldMapManager.instance.isClearRect(rect);
    }

    public boolean isCityRectInBlacklanRect(long nodeId) {
        Rect rect = WorldMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
        return isRectIntersectBlackLand(rect);
//        return rect.isIntersect(this.getBlacklandRect());
    }

    public void addMoveCityLog(long userId, long moveFrom, long moveTo, CityMoveType type) {
        addMoveCityLog(userId, moveFrom, moveTo, type, "");
    }

    public void addMoveCityLog(long userId, long moveFrom, long moveTo, CityMoveType type, String extraInfo) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(moveFrom), String.valueOf(moveTo), type.name(), extraInfo);
            log.setLogName("move_city");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add move_city log error");
        }
    }

    public double computeBlacklandDistance(List<Int2> path, boolean viceBlackLand) {
        double r = 0;
        for (int i = 0; i < path.size() - 1; ++i) {
            Int2 from = path.get(i);
            Int2 to = path.get(i + 1);
            r += computeBlacklandDistance(new Segment(from.x, from.y, to.x, to.y), viceBlackLand);
        }
        return r;
    }

    public double computeBlacklandDistance(Segment segment, boolean blackLand) {
        double r = 0;
        for (int i = 0; i < blacklandRectList.size(); ++i) {
            if (!blackLand && i > 0) {
                break;
            }
            Rect rect = blacklandRectList.get(i);
            r += segment.getIntersectDistance(rect);
        }
        return r;
    }

    public double computeDistance(List<Int2> path) {
        double r = 0;
        for (int i = 0; i < path.size() - 1; ++i) {
            Int2 from = path.get(i);
            Int2 to = path.get(i + 1);
            r += Segment.distance(from.x, from.y, to.x, to.y);
        }
        return r;
    }
    
    private int calcSimpleMarchTime(MapNode fromNode, MapNode targetNode) {
        float marchSpeed = GlobalConf.instance.getSpyMarchSpeed();

        double distance = MapNode.distance(fromNode, targetNode);
        Segment segment = MapNode.getSegment(fromNode, targetNode);

        double blacklandDistance = segment.getIntersectDistance(WorldMapManager.instance.getBlacklandRect());
        int marchTime = (int) ((10 + Math.ceil((distance - blacklandDistance) / marchSpeed + blacklandDistance / (GlobalConf.instance.getBlacklandSpeedRate() * marchSpeed))) * Time.Second);
        return marchTime;
    }
    
    public long findNpc1GT25(UserInfo user, int minLevel, int maxLevel, Set<Long> marchNodes, AtomicInteger visitNodeCount) {
        long nodeId = -1;
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        final Map<Long, Integer> levelMap = Maps.newHashMap();
        for (WorldMapRegion region : WorldMapRegionManager.instance.getRegions()) {
            if (region == null) {
                continue;
            }
            for (Long nid : region.getMonsterNodeIds()) {
                if (nid == null || marchNodes.contains(nid))
                    continue;
                MapNode node = MapNodeManager.getInstance().get(nid);
                if (node == null) {
                    continue;
                }
                visitNodeCount.incrementAndGet();
                if (node.isNpc1() && node.getLevel() >= minLevel && node.getLevel() <= maxLevel) {
                    int marchTime = calcSimpleMarchTime(fromNode, node);
                    levelMap.put(node.getId(), marchTime);
                }
            }
        }
        List<Long> list = Lists.newArrayList(levelMap.keySet());
        Collections.sort(list, new Comparator<Long>() {
            @Override
            public int compare(Long nodeId1, Long nodeId2) {
                int t1 = levelMap.get(nodeId1);
                int t2 = levelMap.get(nodeId2);
                if (t1 == t2) {
                    return Long.compare(nodeId1, nodeId2);
                }
                return Integer.compare(t1, t2);
            }
        });

        RandomElementFactory<Long> fac = new RandomElementFactory<Long>();
        int idx = 1;
        for (long t : list) {
            if (idx >= 10) {
                break;
            }
            fac.add(t, 1000);
            idx++;
        }
        if (!fac.isEmpty()) {
            nodeId = fac.get();
        }
        return nodeId;
    }

    public long findAutomaticKillMonsterNpc1(UserInfo user, int minLevel, int maxLevel, int searchWidth, int levelSearchCount, float marchSpeed,
            long maxMarchTime) {
        MapZone sourceZone = MapNodeManager.getInstance().getMapZone(user.getCityNodeId());
        int maxOffset = searchWidth / 2 / MapZone.width + 1; //计算从玩家所在的zone向外面扩展的zone的大小，这里面有一个假设是width=height, 地图是一个正方形
        MapNode sourceNode = MapNodeManager.getInstance().get(user.getCityNodeId());
        int maxSearchCount = GlobalConf.instance.getAutoPveMaxSearchCount(); //尝试搜索的总节点数目
        AtomicInteger realSearchCount = new AtomicInteger();
        AtomicInteger visitNodeCount = new AtomicInteger();
        for (int level = maxLevel; level >= minLevel; level--) {
            realSearchCount.set(0);
            int levelSearchMaxCount = Math.min(levelSearchCount, maxSearchCount);
            MapNode node = findAutomaticKillMonsterNpc1(sourceNode, sourceZone.x(), sourceZone.y(), level, maxOffset, marchSpeed, maxMarchTime,
                    levelSearchMaxCount, realSearchCount, visitNodeCount);
            if (node != null) {
                LoggerService.debug("findAutomaticKillMonsterNpc1 result, find target node! user={}, x={}, y={}, minLevel={}, maxLevel={}, searchWidth={}, visitNodeCount={}",
                        user.getId(), sourceNode.x(), sourceNode.y(), minLevel, maxLevel, searchWidth, visitNodeCount.intValue());
                return node.getId();
            }
            maxSearchCount -= realSearchCount.intValue();
            if (maxSearchCount <= 0) {
                LoggerService.debug("findAutomaticKillMonsterNpc1 reach total maxSearchCount! user={}, x={}, y={}, minLevel={}, maxLevel={}, searchWidth={}",
                        user.getId(), sourceNode.x(), sourceNode.y(), minLevel, maxLevel, searchWidth);
                break;
            } else if (realSearchCount.intValue() == levelSearchMaxCount) {
                LoggerService.debug("findAutomaticKillMonsterNpc1 reach level maxSearchCount! user={}, x={}, y={}, level={}, searchWidth={}", user.getId(),
                        sourceNode.x(), sourceNode.y(), level, searchWidth);
            }
        }
        LoggerService.debug("findAutomaticKillMonsterNpc1 result, find no target node! user={}, x={}, y={}, minLevel={}, maxLevel={}, searchWidth={}, visitNodeCount={}",
                user.getId(), sourceNode.x(), sourceNode.y(), minLevel, maxLevel, searchWidth, visitNodeCount.intValue());
        return -1;
    }

    /**
     * 和findNearestNode类似，从玩家所在的zone开始，一圈一圈向外扩展搜索范围
     * 
     * step=1，表示每次扩展一群
     * 
     * @param sourceNode
     * @param sourceZoneX
     * @param sourceZoneY
     * @param level
     * @param maxOffset
     * @param marchSpeed
     * @param maxMarchTime
     * @param levelSearchMaxCount
     * @param realSearchCount
     * @param visitNodeCount 返回检查的节点数目，用于效率方面的评估
     * @return
     */
    private MapNode findAutomaticKillMonsterNpc1(MapNode sourceNode, int sourceZoneX, int sourceZoneY, int level, int maxOffset, float marchSpeed,
            long maxMarchTime, int levelSearchMaxCount, AtomicInteger realSearchCount, AtomicInteger visitNodeCount) {
        realSearchCount.set(0);
        MapZone[] zones = MapNodeManager.getInstance().getZones();
        int x = sourceZoneX;
        int y = sourceZoneY;
        int maxZoneWidth = WorldMapManager.instance.getZoneWidth();
        int maxZoneHeight = WorldMapManager.instance.getZoneHeight();
        int maxX = getZoneWidth() - 1;
        int maxY = getZoneHeight() - 1;

        int step = 1;
        int offset = 0;
        while (x + offset < maxZoneWidth || x - offset >= 0 || y + offset < maxZoneHeight || y - offset >= 0) {
            Set<Integer> zoneIndexes = new HashSet<Integer>();
            for (int offset2 = Math.max(0, offset - step + 1); offset2 <= offset; offset2++) {
                int top = y - offset2;
                int bottom = y + offset2;
                int left = x - offset2;
                int right = x + offset2;
                for (int i = Math.max(0, left); i <= Math.min(right, maxX); i++) {
                    if (top >= 0) {
                        zoneIndexes.add(top * maxZoneWidth + i);
                    }
                    if (bottom <= maxY) {
                        zoneIndexes.add(bottom * maxZoneWidth + i);
                    }
                }
                for (int i = Math.max(0, top + 1); i <= Math.min(bottom - 1, maxY); i++) {
                    if (left >= 0) {
                        zoneIndexes.add(i * maxZoneWidth + left);
                    }
                    if (right <= maxX) {
                        zoneIndexes.add(i * maxZoneWidth + right);
                    }
                }
            }

            for (int index : zoneIndexes) {
                MapZone zone = zones[index];
                for (long nodeId : zone.nodes) {
                    MapNode node = MapNodeManager.getInstance().get(nodeId);
                    visitNodeCount.incrementAndGet();
                    if (node == null) {
                        LoggerService.debug("find a nodeId in zone but not exist");
                    } else if (node.getGid() == GlobalType.mapNpc1.id() && node.getLevel() == level && !node.isInBattle()
                            && node.getDefendTroops().isEmpty()
                            && node.getMarchingTroops().isEmpty()) {
                        if (!WorldMapRegionManager.instance.isNodeRegionOpen(nodeId)) {
                            continue;
                        }
                        if (checkMarchTime(sourceNode, node, marchSpeed, maxMarchTime)) {
                            return node;
                        } else {
                            realSearchCount.incrementAndGet();
                            if (realSearchCount.intValue() >= levelSearchMaxCount) {
                                return null;
                            }
                        }
                    }
                }
            }
            offset += step;
            if (offset > maxOffset) {
                break;
            }
        }

        return null;
    }

    private boolean checkMarchTime(MapNode sourceNode, MapNode targetNode, float marchSpeed, long maxMarchTime) {
        int dx = Math.abs(sourceNode.x() - targetNode.x());
        int dy = Math.abs(sourceNode.y() - targetNode.y());
        double minDistance = (dx <= dy) ? dx + (dy - dx) * Math.sqrt(2) : dy + (dx - dy) * Math.sqrt(2); //按照现在的格点算法计算的距离最小值
        int minMarchTime = (int) (TroopService.instance.computeMarchTime(marchSpeed, minDistance, 0) / GlobalConf.instance.getPveMarchtimeRate());
        if (minMarchTime > maxMarchTime) {
            return false;
        }

        Int2 from = new Int2(-1, -1);
        Int2 target = new Int2(-1, -1);
        List<Int2> path = new ArrayList<Int2>();
        double[] distance = new double[2];
        boolean viceBlackLand = ViceCityWarService.instance.isBlackLand();
        TroopService.instance.computePath(sourceNode, targetNode, false, Lists.newArrayList(), from, target, path, distance, viceBlackLand);
        if (path.size() < 2) { //没有找到路径
            return false;
        }
        double totalDistance = distance[0];
        double blacklandDistance = distance[1];
        int marchTime = (int) (TroopService.instance.computeMarchTime(marchSpeed, totalDistance, blacklandDistance)
                / GlobalConf.instance.getPveMarchtimeRate());
        /*        if (marchTime > maxMarchTime) {
            LoggerService.error("check march time from ({},{}) to ({},{}) marchTime {}, maxmarchtime {}", sourceNode.x(), sourceNode.y(), targetNode.x(),
                    targetNode.y(), marchTime, maxMarchTime);
        }
        */
        return marchTime < maxMarchTime;
    }
    
    public MapNode findUraniumMonsterNode(UserInfo user) {
    	List<Long> nodes = UraniumMonsterService.instance.monsterNodeIds;
    	if(nodes.size() == 0)
    		return null;
    	MapNode targetNode = null;
    	long cityNodeId = user.getCityNodeId();
    	double distance = Integer.MAX_VALUE;
    	for(Long nodeId : nodes) {
    		double dis = MapNode.distance(cityNodeId, nodeId);
    		if(dis < distance) {
    			distance = dis;
    			targetNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
    		}
    	}
    	return targetNode;
    }
    
    
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    
    /**
     * a 激战争夺殿 
     * @param sourceNodeId
     * @return
     */
    public MapNode findNearestEmptyNode(long sourceNodeId) {
    	LoggerService.debug("findNearestEmptyNode sourceNodeId:{}",sourceNodeId);
        int x = MapNode.idToX(sourceNodeId);
        int y = MapNode.idToY(sourceNodeId);
        
        boolean[][] visited = new boolean[WorldMapManager.instance.getMapWidth()][WorldMapManager.instance.getMapHeight()];
        
        Queue<int[]> queue = new LinkedList<>();
        queue.offer(new int[]{x, y});
        visited[x][y] = true;
        
        while (!queue.isEmpty()) {
            int[] point = queue.poll();

            MapNode node = MapNodeManager.getInstance().getMapNodeRead(MapNode.toId(point[0],  point[1]));
            if(node == null) {
            	LoggerService.debug("findNearestEmptyNode find node null sourceNodeId :{}, node :{}",sourceNodeId,MapNode.toId(point[0], point[1]));
            }else {
				if(node.isEmpty()) {
					Rect rect = WorldMapManager.instance.getRectInt(GlobalType.mapAllianceCarnivalCity.id(), 0, node.getId());
					if(WorldMapManager.instance.isClearRect(rect) && !WorldMapManager.instance.isRectIntersectBlackLand(rect)) {
						LoggerService.debug("findNearestEmptyNode find node success sourceNodeId :{}, node :{}",sourceNodeId,node.getId());
						queue.clear();
                		return node;
                	}else {
                		LoggerService.debug("findNearestEmptyNode mapNodeRect not clear node: {} ",node.getId());
                	}
				}
			}

            for (int[] dir : DIRECTIONS) {
                int nextX = point[0] + dir[0];
                int nextY = point[1] + dir[1];

                if (nextX <= 1 || nextX >= WorldMapManager.instance.getMapHeight()-1 || nextY <=1  || nextY >=  WorldMapManager.instance.getMapWidth()-1 || visited[nextX][nextY]) {
                    continue;
                }

                queue.offer(new int[]{nextX, nextY});
                visited[nextX][nextY] = true;
            }
        }

        return null;
    }
}
