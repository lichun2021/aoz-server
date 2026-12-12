package com.camelgames.royalwarserver.world;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.service.path.Int2;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.rpc.RoyalCommonResponse;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalCityNodeService;
import com.camelgames.royalwarserver.service.RoyalOptimizeManager;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.service.RoyalWarFlagService;
import com.camelgames.royalwarserver.service.RoyalWarSyncNodeService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class WorldRoyalMapManager {
    public static WorldRoyalMapManager instance = new WorldRoyalMapManager();

    public final static int viewportWidth = 16;
    public final static int viewportHeight = 16;

    private List<Rect> blacklandRectList;

    public void init() {
        blacklandRectList = Lists.newArrayList();
        blacklandRectList.add(this.getBlacklandRect());
    }

    public int getMapWidth() {
        return ConfigManager.getInstance().getRoyalBigMapParamsConf().getWidth();
    }

    public int getMapHeight() {
        return ConfigManager.getInstance().getRoyalBigMapParamsConf().getHeight();
    }

    public int getZoneWidth() {
        return (int) Math.ceil(getMapWidth() / (double) RoyalMapZone.width);
    }

    public int getZoneHeight() {
        return (int) Math.ceil(getMapHeight() / (double) RoyalMapZone.height);
    }

    public Rect getBlacklandRect() {
        double centerX = WorldRoyalMapManager.instance.getMapWidth() / 2.0;
        double centerY = WorldRoyalMapManager.instance.getMapHeight() / 2.0;
        double blackLandSize = ConfigManager.getInstance().getRoyalBigMapParamsConf().getBlackPlaneSize() / 2.0;
        return new Rect(centerX - blackLandSize, centerY - blackLandSize, centerX + blackLandSize, centerY + blackLandSize);
    }

    public Rect getRectInt(int gid, int level, long nodeId) {
        MapBuildingConf conf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, level);
        int x = RoyalMapNode.idToX(nodeId);
        int y = RoyalMapNode.idToY(nodeId);
        return new Rect(x, y, x + conf.getWidth(), y + conf.getHeight());
    }

    public boolean checkDistance(long nodeId1, long nodeId2, int distance) {
        int x1 = RoyalMapNode.idToX(nodeId1);
        int y1 = RoyalMapNode.idToY(nodeId1);

        int x2 = RoyalMapNode.idToX(nodeId1);
        int y2 = RoyalMapNode.idToY(nodeId1);

        return Math.abs(x1 - x2) >= distance && Math.abs(y1 - y2) >= distance;
    }

    public boolean isClearRect(Rect rect, long warId, int battleField) {
        return isClearRect(rect, false, warId, battleField, null);
    }

    public boolean isClearRect(Rect rect, boolean ignoreBlock, long warId, int battleField, Long cityUserId) {
        List<RoyalMapZone> zones = new ArrayList<RoyalMapZone>();
        if (rect.left < 0 || rect.right > getMapWidth() || rect.top < 0 || rect.bottom > getMapHeight()) {
            return false;
        }
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldRoyalMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldRoyalMapManager.instance.getMapHeight() - 1);
                long id = RoyalMapNode.toId(x1, y1);
                RoyalMapZone mapZone = RoyalMapNodeManager.getInstance(warId, battleField).getMapZone(id);
                if (!zones.contains(mapZone)) {
                    zones.add(mapZone);
                }
            }
        }
        for (RoyalMapZone mapZone : zones) {
            for (long nodeId : mapZone.getNodes()) {
                RoyalMapNode node = RoyalMapNodeManager.getInstance(warId, battleField).getMapNodeRead(nodeId);
                if (!node.isBlock() && !node.isEmpty() && !node.isDeleted() && node.getRect().isIntersect(rect)) {
                    if (cityUserId != null && node.isCity() && node.getUserId() == cityUserId) {
                        // 只用于玩家迁城时的逻辑判断 0052859:高迁时，只是挪2个格子后点确定，城堡飞不了。
                        continue;
                    }

                    return false;
                }
            }
        }
        if (!ignoreBlock) {
            boolean blocked = RoyalMapNodeManager.getInstance(warId, battleField).isBlocked(rect);
            return !blocked;
        } else {
            return true;
        }
    }

    public List<Long> findWatchersWithNode(RoyalMapNode node) {
        Set<RoyalMapZone> mapZones = this.getMapZonesNearByMapNode(node.getId(), node.getWarId(), node.getBattleField());
        return findWatchersWithNode(mapZones, node);
    }

    public List<Long> findWatchersWithNode(Set<RoyalMapZone> mapZones, RoyalMapNode node) {
        List<Long> userIds = new ArrayList<Long>();

        for (RoyalMapZone zone : mapZones) {
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(watcherId);
                if (user == null || !WorldRoyalUserManager.getInstance().joinWar(watcherId)) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                int zoneIndex = RoyalMapNode.idToZoneIndex(user.getViewportNodeId());
                if (zone.getIndex() != zoneIndex) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                Rect viewportRect = getViewportRect(user.getViewportNodeId());
                if (viewportRect.isIntersect(RoyalMapNode.idToX(node.id), RoyalMapNode.idToY(node.id))) {
                    userIds.add(watcherId);
                }
            }
            for (Long watcherId : removeWatchers) {
                zone.removeWatcher(watcherId);
            }
        }
        return userIds;
    }

    Set<RoyalMapZone> getMapZonesNearByMapNode(long nodeId, long warId, int battleField) {
        Set<RoyalMapZone> sets = Sets.newHashSet();
        RoyalMapNodeManager manager = RoyalMapNodeManager.getInstance(warId, battleField);
        if (manager == null) {
            LoggerService.debug("WorldRoyalMapManager get getMapZonesNearByMapNode_log:" + warId + " is null, nodeId:" + nodeId);
        } else {
            RoyalMapZone zone = manager.getMapZone(nodeId);
            if (zone == null) {
                LoggerService.debug("WorldRoyalMapManager get getMapZonesNearByMapNode_log:" + warId + " , nodeId:" + nodeId + " zone is null");
            } else {
                sets = getMapZonesNearByMapZone(zone, warId, battleField);
            }
        }
        return sets;
    }

    Set<RoyalMapZone> getMapZonesNearByMapZone(RoyalMapZone zone, long warId, int battleField) {
        Set<RoyalMapZone> ret = new HashSet<RoyalMapZone>();
        RoyalMapZone[] zones = RoyalMapNodeManager.getInstance(warId, battleField).getZones();

        for (int i = zone.x() - 1; i < zone.x() + 2; i++) {
            for (int j = zone.y() - 1; j < zone.y() + 2; j++) {
                if (i < 0 || i >= getZoneWidth()) {
                    continue;
                }
                if (j < 0 || j >= getZoneHeight()) {
                    continue;
                }

                int index = j * WorldRoyalMapManager.instance.getZoneWidth() + i;
                ret.add(zones[index]);
            }
        }
        return ret;
    }

    public Rect getViewportRect(long viewportNodeId) {
        int centerX = RoyalMapNode.idToX(viewportNodeId);
        int centerY = RoyalMapNode.idToY(viewportNodeId);
        int left = Math.max(0, centerX - viewportWidth / 2);
        int right = Math.min(left + viewportWidth, getMapWidth());
        int top = Math.max(0, centerY - viewportHeight / 2);
        int bottom = Math.min(top + viewportHeight, getMapHeight());
        return new Rect(left, top, right, bottom);
    }

    public Set<RoyalMapZone> getMapZonesNearByLine(long from, long to, long warId, int battleField) {
        long[] nodeIds = new long[2];
        if (from > to) {
            nodeIds[0] = from;
            nodeIds[1] = to;
        } else {
            nodeIds[0] = to;
            nodeIds[1] = from;
        }

        RoyalMapZone[] zones = RoyalMapNodeManager.getInstance(warId, battleField).getZones();
        Set<RoyalMapZone> ret = new HashSet<RoyalMapZone>();

        int fromX = RoyalMapNode.idToX(nodeIds[0]);
        int fromY = RoyalMapNode.idToY(nodeIds[0]);
        int toX = RoyalMapNode.idToX(nodeIds[1]);
        int toY = RoyalMapNode.idToY(nodeIds[1]);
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
            long nodeId = RoyalMapNode.toId(x, y);
            int zoneIndex = RoyalMapNode.idToZoneIndex(nodeId);
            if (lastZoneIndex == zoneIndex) {
                continue;
            }
            lastZoneIndex = zoneIndex;
            RoyalMapZone zone = zones[zoneIndex];
            ret.add(zone);
            ret.addAll(this.getMapZonesNearByMapZone(zone, warId, battleField));
        }

        for (int yd = 0; yd != toY - fromY;) {
            int x = (int) (fromX + yd / k);
            int y = fromY + yd;
            if (fromY > toY) {
                yd--;
            } else {
                yd++;
            }
            long nodeId = RoyalMapNode.toId(x, y);
            int zoneIndex = RoyalMapNode.idToZoneIndex(nodeId);
            if (lastZoneIndex == zoneIndex) {
                continue;
            }
            lastZoneIndex = zoneIndex;
            RoyalMapZone zone = zones[zoneIndex];
            ret.add(zone);
            ret.addAll(this.getMapZonesNearByMapZone(zone, warId, battleField));
        }
        return ret;
    }
//
//    public List<Long> findWatchersWithLine(Set<RoyalMapZone> mapZones, long from, long to, long warId, int battleField) {
//        List<Long> userIds = new ArrayList<Long>();
//        Segment segmentInt = new Segment(RoyalMapNode.idToX(from), RoyalMapNode.idToY(from), RoyalMapNode.idToX(to), RoyalMapNode.idToY(to));
//
//        for (RoyalMapZone zone : mapZones) {
//            List<Long> removeWatchers = new ArrayList<Long>();
//            for (Long watcherId : zone.getWatchers()) {
//                WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(watcherId);
//                if (user == null) {
//                    continue;
//                }
//                int zoneIndex = RoyalMapNode.idToZoneIndex(user.getViewportNodeId());
//                if (zone.getIndex() != zoneIndex) {
//                    LoggerService.debug("error watcher " + watcherId + ", zone " + zoneIndex + ", viewport " + user.getViewportNodeId());
//                    removeWatchers.add(watcherId);
//                    continue;
//                }
//                Rect viewportRect = getViewportRect(user.getViewportNodeId());
//
//                if (segmentInt.isIntersect(viewportRect)) {
//                    userIds.add(user.getId());
//                }
//            }
//            for (Long watcherId : removeWatchers) {
//                zone.removeWatcher(watcherId);
//            }
//        }
//        return userIds;
//    }
    
    
    public Set<RoyalMapZone> getMapZonesNearByPath(long from, long to, List<Integer> pathNode, long warId, int battleField) {
        if (pathNode.size() == 0) {
            return getMapZonesNearByLine(from, to, warId,battleField);
        } else {
            Set<RoyalMapZone> r = new TreeSet<RoyalMapZone>(new Comparator<RoyalMapZone>() {

                @Override
                public int compare(RoyalMapZone o1, RoyalMapZone o2) {
                    if (o1.getIndex() < o2.getIndex()) {
                        return -1;
                    } else if (o1.getIndex() > o2.getIndex()) {
                        return 1;
                    }
                    return 0;
                }
            });
            r.addAll(getMapZonesNearByLine(from, pathNode.get(0),warId,battleField));
            for (int i = 0; i < pathNode.size() - 1; ++i) {
                r.addAll(getMapZonesNearByLine(pathNode.get(i), pathNode.get(i + 1),warId,battleField));
            }
            r.addAll(getMapZonesNearByLine(pathNode.get(pathNode.size() - 1), to,warId,battleField));
            r.addAll(getMapZonesNearByLine(from, to,warId,battleField));
            List<RoyalMapZone> list = getGapZones(r,warId,battleField);

            LoggerService.trace("getMapZonesNearByPath from {} to {} original zone count {} fill gap count {}", from, to, r.size(), list.size());
            r.addAll(list);
            return r;
        }
    }
    
    public List<Long> findWatchersWithPath(Set<RoyalMapZone> mapZones, long from, long to, List<Integer> pathNodes,long warId,int battleField) {
        List<Long> userIds = new ArrayList<Long>();
        List<Segment> segmentList = createSegmentList(from, to, pathNodes);

        for (RoyalMapZone zone : mapZones) {
//        	LoggerService.debug("findWatchersWithPath zone :{},watchers:{}",zone.getIndex(),zone.getWatchers());
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(watcherId);
                if (user == null || !WorldRoyalUserManager.getInstance().joinWar(watcherId)) {
                    continue;
                }
                int zoneIndex = RoyalMapNode.idToZoneIndex(user.getViewportNodeId());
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
    
    private Segment createSegment(long from, long to) {
        return new Segment(RoyalMapNode.idToX(from), RoyalMapNode.idToY(from), RoyalMapNode.idToX(to), RoyalMapNode.idToY(to));
    }
    
    /**
     * zoneList是外圈线段经过的zone的数据，还需要填充其中的空隙
     * 
     * zoneList必须要按照index进行排序
     * 
     * @param r
     */
    private List<RoyalMapZone> getGapZones(Set<RoyalMapZone> zoneList,long warId,int battleField) {
        List<RoyalMapZone> addZones = new ArrayList<RoyalMapZone>();
        RoyalMapZone preZone = null;
        RoyalMapZone [] allZones = RoyalMapNodeManager.getInstance(warId,battleField).getZones();
        for (RoyalMapZone zone : zoneList) {
            if (preZone != null && preZone.y() == zone.y() && preZone.x() + 1 < zone.x()) {
                for (int zoneX = preZone.x() + 1; zoneX < zone.x(); ++zoneX) {
                    addZones.add(allZones[RoyalMapZone.zoneXYToIndex(zoneX, zone.y())]);
                }
            }
            preZone = zone;
        }
        return addZones;
    }

    /**
     * 只用于玩家迁城时的逻辑判断 0052859: 高迁时，只是挪2个格子后点确定，城堡飞不了。
     */
    public boolean isCityRectClearForUser(long nodeId, long warId, int battleField, long userId) {
        Rect rect = WorldRoyalMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
        return WorldRoyalMapManager.instance.isClearRect(rect, false, warId, battleField, userId);
    }
    
    public void moveTo(long userId, CityMoveType moveType, Long to, int battleField) {
        this.moveTo(userId, moveType, to, battleField, false);
    }

    public void moveTo(long userId, CityMoveType moveType, long to, int battleField, boolean checkAgressTroop) {
        WorldRoyalUserManager.getInstance().refreshUser(userId);
        RoyalWarNodeCity cityNode = RoyalCityNodeService.instance.getCity(userId);
        Assertion.notNull(cityNode, RPCErrorType.ErrorDataError, "RoyalWarMoveCity cityNode null userId {} moveType {}", userId, moveType);
        WorldRoyalWar worldWar = WorldRoyalWarManager.getInstance().getWarRead(cityNode.getWarId());
        Assertion.notNull(worldWar, RPCErrorType.ErrorDataError, "worldRoyalMapManager randomMove worldRoyalWar null warId {} userId {}", cityNode.getWarId(), userId);

        // to =
        // WorldRoyalMapRegionManager.getInstance(cityNode.getWarId()).getRandomScrollCityNodeId(worldWar.getStatus());
        int oldBattleField = cityNode.getBattleField();
        long moveFrom = cityNode.getNodeId();
        if (battleField == cityNode.getBattleField()) {
            RoyalMapNodeManager.getInstance(cityNode.getWarId(), cityNode.getBattleField()).lockNodes(moveFrom, to);
        } else {
            RoyalMapNodeManager.getInstance(cityNode.getWarId(), cityNode.getBattleField()).lockNode(moveFrom);
            RoyalMapNodeManager.getInstance(cityNode.getWarId(), battleField).lockNode(to);
            cityNode.setBattleField(battleField);
        }
        if (checkAgressTroop) {
            Assertion.isFalse(RoyalCityNodeService.instance.hasAggressTroop(userId), RPCErrorType.ErrorBattleTroopLimit, "user %d has battle troop, cannot open shield", userId);
        }
        
        RoyalMapNode oldNode = RoyalMapNodeManager.getInstance(cityNode.getWarId(), oldBattleField).getMapNodeWrite(moveFrom);
        Assertion.isFalse(oldNode.inBattle, RPCErrorType.ErrorMoveCityWithBattleTroopLimit, "user %d city in battle, not allowed to recall", userId);
        Assertion.isFalse(RoyalService.instance.hasBattleTroop(userId), RPCErrorType.ErrorMoveCityWithBattleTroopLimit, "user %d has troop in battle, not allowed to recall", userId);
        Assertion.isTrue(isCityRectClearForUser(to, cityNode.getWarId(), cityNode.getBattleField(), cityNode.getUserId()), RPCErrorType.ErrorDataError, "user %d move to not clear node %d", userId, to);
        RoyalTroopService.instance.safeRemoveTroops(userId);
//        dismissEnemyRally(cityNode.getUserId(), cityNode.getWarId(), cityNode.getNodeId());
        long moveTo = to;
        cityNode.setNodeId(moveTo);
        RoyalCityNodeService.instance.updateCity(cityNode);
        
        /**
         * 线上看不见城堡无法完成迁城原因:这里的oldNode无法转成RoyalCityNode，从而报王国信号
         */
        if (oldNode.isCity()) {
            RoyalCityNode oldCity = (RoyalCityNode) oldNode;
            oldCity.delete();
            oldCity.unSync();
        }

        RoyalCityNode newCity = (RoyalCityNode) RoyalMapNodeManager.getInstance(cityNode.getWarId(), cityNode.getBattleField()).createCityNode(moveTo, cityNode.getWarId(), cityNode.getBattleField(), userId, cityNode.getCityLevel(), cityNode.getMaxHp(),
                cityNode.getCurHp(), false);
        newCity.setMaxHp(cityNode.getMaxHp());
        newCity.setCurHp(cityNode.getCurHp());
        newCity.update();

        RoyalCommonResponse.getUpdate(userId).setPosition(RoyalMapNode.idToX(moveTo), RoyalMapNode.idToY(moveTo));
        RoyalWarSyncNodeService.instance.pushSyncCityNodeMsg(userId, cityNode.getWarId(), cityNode.getBattleField(),RoyalMapNode.idToX(moveTo), RoyalMapNode.idToY(moveTo));

        Set<Long> oldNodeWatchers = Sets.newHashSet(WorldRoyalMapManager.instance.findWatchersWithNode(oldNode));
        oldNodeWatchers.remove(userId);
        for (long watcherId : oldNodeWatchers) {
            upateUserViewPort(watcherId, moveFrom, cityNode.getWarId(), cityNode.getBattleField());
        }

        Set<Long> newNodeWatchers = Sets.newHashSet(WorldRoyalMapManager.instance.findWatchersWithNode(newCity));
        newNodeWatchers.add(userId);
        for (long watcherId : newNodeWatchers) {
            upateUserViewPort(watcherId, moveTo, cityNode.getWarId(), cityNode.getBattleField());
        }

        if (oldNode.isCity()) {
            RoyalCityNode oldCity = (RoyalCityNode) oldNode;
            Set<Long> troops = oldCity.getMarchingTroops().keySet();
            for (long tid : troops) {
                RoyalMarchingTroop marchingTroop = RoyalMarchingTroopManager.getInstance(cityNode.getWarId(), cityNode.getBattleField()).getTroopRead(tid);
                Set<Long> temp = Sets.newHashSet();
                temp.addAll(oldNodeWatchers);
                temp.addAll(newNodeWatchers);
                RoyalOptimizeManager.sendSyncMapDataMarchingTroopMessage(temp, marchingTroop, true);
            }
        }

        RoyalTowerManager.instance.clear(userId);
        addMoveCityLog(userId, moveFrom, moveTo, moveType);
    }

    public void addMoveCityLog(long userId, long moveFrom, long moveTo, CityMoveType type) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(moveFrom), String.valueOf(moveTo), type.name());
            log.setLogName("move_city");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add move_city log error");
        }
    }

    private void upateUserViewPort(long watcherId, long viewportNodeId, long warId, int battleField) {
        RoyalWarNodeCity army = RoyalCityNodeService.instance.getCity(watcherId);
        if (army == null) {
            LoggerService.debug("updateUserViewPort error, watcherId :" + watcherId + " viewportNodeId:" + viewportNodeId + " warId:" + warId + " army is null");
            return;
        }
        RPCRWSyncMapData.Response msg = new RPCRWSyncMapData.Response();
        ViewMapData mapData = RoyalViewService.instance.createViewportMapData(viewportNodeId, warId,battleField);
        msg.mapData = mapData;
        WorldRoyalMapManager.instance.changeUserViewport(watcherId, viewportNodeId, warId, battleField);
        RoyalMapNodeManager man = RoyalMapNodeManager.getInstance(warId, battleField);
        if (man == null) {
            LoggerService.error("updateUserViewPort error, warId:" + warId + " man is null warId:" + warId);
        } else {
            RoyalMapNode cityNode = RoyalMapNodeManager.getInstance(warId, battleField).getMapNodeRead(army.getNodeId());
            ViewMapNode view = RoyalViewService.instance.createMapNodeView(cityNode);
            if (view != null)
                msg.mapData.getNodes().add(view);
        }
        msg.success = true;
        msg.sid = 0;

        WorldRoyalMessageManager.instance.sendToUser(watcherId, msg);
    }

    public void processLogin(long userId) {
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserWrite(userId);
        checkCityNodeExist(user);
        user.setViewportNodeId(-1);
        user.update();
        RoyalBattleService.instance.unwatchAllBattle(userId);
    }

    private void checkCityNodeExist(WorldRoyalUser user) {
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(user.getId());
        if (city == null) {
            return;
        }
        RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(user.getJoinWarId(), user.getJoinBattleField()).getMapNodeRead(user.getCityNodeId());
        if (!mapNode.isCity() || mapNode.getUserId() != user.getId()) {
            LoggerService.error("user {} war {} field {} city node {} is not exist", user.getId(), user.getJoinWarId(), user.getJoinBattleField(), user.getCityNodeId());
            RoyalMapNodeManager.getInstance(city.getWarId(), city.getBattleField()).createCityNode(city.getNodeId(), city.getWarId(),
                    city.getBattleField(), city.getUserId(), city.getCityLevel(), city.getMaxHp(), city.getCurHp(), true);
            WorldRoyalUserManager.getInstance().refreshUser(city.getUserId());
        }
    }
    
    public void clearUserViewPort(long userId, long warId) {
//        LoggerService.debug("rwUnSyncMapData clearuserviewport :" + userId + "  " + warId);
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserWrite(userId);
        RoyalWarFlagUser flagUser = RoyalWarFlagService.instance.findFlagUser(userId, warId);
        if(flagUser == null) {
        	LoggerService.error("clearUserViewPort flaguser null userId:{},warId:{}",user,warId);
        	return;
        }
        RoyalMapZone mapZone = RoyalMapNodeManager.getInstance(warId,flagUser.getBattleField()).getMapZone(user.getViewportNodeId());
        mapZone.removeWatcher(userId);
        user.setViewportNodeId(-1);
        user.update();
    }
    
    public void changeUserViewport(long userId, long nodeId, long warId, int battleField) {
        clearUserViewPort(userId, warId);
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserWrite(userId);
        user.setViewportNodeId(nodeId);
        RoyalMapZone newMapZone = RoyalMapNodeManager.getInstance(warId,battleField).getMapZone(nodeId);
        newMapZone.addWatcher(userId);
//        LoggerService.debug("changeUserViewport user:{},mapzone:{},nodeId:{}",userId,newMapZone.getIndex(),nodeId);
        user.update();
    }

    
    public List<RoyalMapNode> findValidMapNodeInViewport(long nodeId, long warId,int battleField) {
        Rect rect = getViewportRect(nodeId);
        List<RoyalMapNode> nodes = new ArrayList<RoyalMapNode>();
        HashSet<RoyalMapZone> zones = new HashSet<RoyalMapZone>();
        for (int x = (int) rect.left; x <= rect.right; x++) {
            for (int y = (int) rect.top; y <= rect.bottom; y++) {
                RoyalMapZone zone = RoyalMapNodeManager.getInstance(warId,battleField).getMapZone(RoyalMapNode.toId(x, y));
                if (zone != null) {
                    zones.add(zone);
                }
            }
        }

        for (RoyalMapZone zone : zones) {
            for (long id : zone.getNodes()) {
                RoyalMapNode node = RoyalMapNodeManager.getInstance(warId,battleField).getMapNodeRead(id);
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

    public List<RoyalMarchingTroop> findTroopInViewport(long nodeId, long warId, int battleField) {
        List<RoyalMarchingTroop> troops = new ArrayList<RoyalMarchingTroop>();
        Set<RoyalMapZone> zones = this.getMapZonesNearByMapNode(nodeId, warId,battleField);

        for (RoyalMapZone zone : zones) {
            List<Long> removeTroopIds = new ArrayList<Long>();
            for (Long troopId : zone.getTroops()) {
                RoyalMarchingTroop troop = RoyalMarchingTroopManager.getInstance(warId,battleField).get(troopId);
                if (troop == null) {
                    LoggerService.debug("error troop " + troopId + ", zone " + zone.getIndex() + ", viewport " + nodeId);
                    removeTroopIds.add(troopId);
                    continue;
                }
                if (troops.contains(troop)) {
                    continue;
                }
                Segment segmentInt = new Segment(RoyalMapNode.idToX(troop.getFrom()), RoyalMapNode.idToY(troop.getFrom()), RoyalMapNode.idToX(troop.getTo()), RoyalMapNode.idToY(troop.getTo()));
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

    public double computeDistance(List<Int2> path) {
        double r = 0;
        for (int i = 0; i < path.size() - 1; ++i) {
            Int2 from = path.get(i);
            Int2 to = path.get(i + 1);
            r += Segment.distance(from.x, from.y, to.x, to.y);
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

    public double computeBlacklandDistance(List<Int2> path, boolean viceBlackLand) {
        double r = 0;
        for (int i = 0; i < path.size() - 1; ++i) {
            Int2 from = path.get(i);
            Int2 to = path.get(i + 1);
            r += computeBlacklandDistance(new Segment(from.x, from.y, to.x, to.y), viceBlackLand);
        }
        return r;
    }
}
