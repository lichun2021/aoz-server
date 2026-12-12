package com.camelgames.legendwarserver.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.rpc.LegendCommonResponse;
import com.camelgames.legendwarserver.rpc.RequestContext;
import com.camelgames.legendwarserver.service.LegendCityNodeService;
import com.camelgames.legendwarserver.service.LegendOptimizeManager;
import com.camelgames.legendwarserver.service.LegendRallyService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendSystemConfigService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.service.LegendViewService;
import com.camelgames.legendwarserver.service.LegendWarSyncNodeService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Sets;

public class WorldLegendMapManager {

    public static WorldLegendMapManager instance = new WorldLegendMapManager();
    public final static int viewportWidth = 16;
    public final static int viewportHeight = 16;

    public void removeTroopWorldEntity(LegendMarchingTroop troop) {
        troop.delete();
    }

    public Set<LegendMapZone> getMapZonesNearByLine(long from, long to, long warId) {
        long[] nodeIds = new long[2];
        if (from > to) {
            nodeIds[0] = from;
            nodeIds[1] = to;
        } else {
            nodeIds[0] = to;
            nodeIds[1] = from;
        }

        LegendMapZone[] zones = LegendMapNodeManager.getInstance(warId).getZones();
        Set<LegendMapZone> ret = new HashSet<LegendMapZone>();

        int fromX = LegendMapNode.idToX(nodeIds[0]);
        int fromY = LegendMapNode.idToY(nodeIds[0]);
        int toX = LegendMapNode.idToX(nodeIds[1]);
        int toY = LegendMapNode.idToY(nodeIds[1]);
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
            long nodeId = LegendMapNode.toId(x, y);
            int zoneIndex = LegendMapNode.idToZoneIndex(nodeId);
            if (lastZoneIndex == zoneIndex) {
                continue;
            }
            lastZoneIndex = zoneIndex;
            LegendMapZone zone = zones[zoneIndex];
            ret.add(zone);
            ret.addAll(this.getMapZonesNearByMapZone(zone, warId));
        }

        for (int yd = 0; yd != toY - fromY;) {
            int x = (int) (fromX + yd / k);
            int y = fromY + yd;
            if (fromY > toY) {
                yd--;
            } else {
                yd++;
            }
            long nodeId = LegendMapNode.toId(x, y);
            int zoneIndex = LegendMapNode.idToZoneIndex(nodeId);
            if (lastZoneIndex == zoneIndex) {
                continue;
            }
            lastZoneIndex = zoneIndex;
            LegendMapZone zone = zones[zoneIndex];
            ret.add(zone);
            ret.addAll(this.getMapZonesNearByMapZone(zone, warId));
        }
        return ret;
    }

    Set<LegendMapZone> getMapZonesNearByMapZone(LegendMapZone zone, long warId) {
        Set<LegendMapZone> ret = new HashSet<LegendMapZone>();
        LegendMapZone[] zones = LegendMapNodeManager.getInstance(warId).getZones();

        for (int i = zone.x() - 1; i < zone.x() + 2; i++) {
            for (int j = zone.y() - 1; j < zone.y() + 2; j++) {
                if (i < 0 || i >= getZoneWidth()) {
                    continue;
                }
                if (j < 0 || j >= getZoneHeight()) {
                    continue;
                }

                int index = j * WorldLegendMapManager.instance.getZoneWidth() + i;
                ret.add(zones[index]);
            }
        }
        return ret;
    }

    Set<LegendMapZone> getMapZonesNearByMapNode(long nodeId, long warId) {
        Set<LegendMapZone> sets = Sets.newHashSet();
        LegendMapNodeManager manager = LegendMapNodeManager.getInstance(warId);
        if (manager == null) {
            LoggerService.debug("get getMapZonesNearByMapNode_log:" + warId + " is null, nodeId:" + nodeId);
        } else {
            LegendMapZone zone = manager.getMapZone(nodeId);
            if (zone == null) {
                LoggerService.debug("get getMapZonesNearByMapNode_log:" + warId + " , nodeId:" + nodeId + " zone is null");
            } else {
                sets = getMapZonesNearByMapZone(zone, warId);
            }
        }
        return sets;
    }

    public List<Long> findWatchersWithLine(Set<LegendMapZone> mapZones, long from, long to, long warId) {
        List<Long> userIds = new ArrayList<Long>();
        Segment segmentInt = new Segment(LegendMapNode.idToX(from), LegendMapNode.idToY(from), LegendMapNode.idToX(to), LegendMapNode.idToY(to));

        for (LegendMapZone zone : mapZones) {
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(watcherId);
                if (user == null) {
                    continue;
                }
                int zoneIndex = LegendMapNode.idToZoneIndex(user.getViewportNodeId());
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

    public List<Long> findWatchersWithNode(LegendMapNode node) {
        Set<LegendMapZone> mapZones = this.getMapZonesNearByMapNode(node.getId(), node.getWarId());
        return findWatchersWithNode(mapZones, node);
    }

    public List<Long> findWatchersWithNode(Set<LegendMapZone> mapZones, LegendMapNode node) {
        List<Long> userIds = new ArrayList<Long>();

        for (LegendMapZone zone : mapZones) {
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(watcherId);
                if (user == null) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                int zoneIndex = LegendMapNode.idToZoneIndex(user.getViewportNodeId());
                if (zone.getIndex() != zoneIndex) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                Rect viewportRect = getViewportRect(user.getViewportNodeId());
                if (viewportRect.isIntersect(LegendMapNode.idToX(node.id), LegendMapNode.idToY(node.id))) {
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
        int centerX = LegendMapNode.idToX(viewportNodeId);
        int centerY = LegendMapNode.idToY(viewportNodeId);
        int left = Math.max(0, centerX - viewportWidth / 2);
        int right = Math.min(left + viewportWidth, getMapWidth());
        int top = Math.max(0, centerY - viewportHeight / 2);
        int bottom = Math.min(top + viewportHeight, getMapHeight());
        return new Rect(left, top, right, bottom);
    }

    public List<LegendMapNode> findValidMapNodeInViewport(long nodeId, long warId) {
        Rect rect = getViewportRect(nodeId);
        List<LegendMapNode> nodes = new ArrayList<LegendMapNode>();
        HashSet<LegendMapZone> zones = new HashSet<LegendMapZone>();
        for (int x = (int) rect.left; x <= rect.right; x++) {
            for (int y = (int) rect.top; y <= rect.bottom; y++) {
                LegendMapZone zone = LegendMapNodeManager.getInstance(warId).getMapZone(LegendMapNode.toId(x, y));
                if (zone != null) {
                    zones.add(zone);
                }
            }
        }

        for (LegendMapZone zone : zones) {
            for (long id : zone.getNodes()) {
                LegendMapNode node = LegendMapNodeManager.getInstance(warId).getMapNodeRead(id);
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

    public List<LegendMarchingTroop> findTroopInViewport(long nodeId, long warId) {
        List<LegendMarchingTroop> troops = new ArrayList<LegendMarchingTroop>();
        Set<LegendMapZone> zones = this.getMapZonesNearByMapNode(nodeId, warId);

        for (LegendMapZone zone : zones) {
            List<Long> removeTroopIds = new ArrayList<Long>();
            for (Long troopId : zone.getTroops()) {
                LegendMarchingTroop troop = LegendMarchingTroopManager.getInstance(warId).get(troopId);
                if (troop == null) {
                    LoggerService.debug("error troop " + troopId + ", zone " + zone.getIndex() + ", viewport " + nodeId);
                    removeTroopIds.add(troopId);
                    continue;
                }
                if (troops.contains(troop)) {
                    continue;
                }
                Segment segmentInt = new Segment(LegendMapNode.idToX(troop.getFrom()), LegendMapNode.idToY(troop.getFrom()), LegendMapNode.idToX(troop.getTo()), LegendMapNode.idToY(troop.getTo()));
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

    public void changeUserViewport(long userId, long nodeId, long warId) {
        clearUserViewPort(userId, warId);
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserWrite(userId);
        user.setViewportNodeId(nodeId);
        LegendMapZone newMapZone = LegendMapNodeManager.getInstance(warId).getMapZone(nodeId);
        newMapZone.addWatcher(userId);
        user.update();
    }

    public void clearUserViewPort(long userId, long warId) {
        LoggerService.debug("lwUnSyncMapData clearuserviewport :" + userId + "  " + warId);
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserWrite(userId);
        LegendMapZone mapZone = LegendMapNodeManager.getInstance(warId).getMapZone(user.getViewportNodeId());
        mapZone.removeWatcher(userId);
        user.setViewportNodeId(-1);
        user.update();
    }

    public void moveTo(long userId, CityMoveType moveType, Long to) {
        this.moveTo(userId, moveType, to, false);
    }

    public void moveTo(long userId, CityMoveType moveType, Long to, boolean checkAgressTroop) {
        WorldLegendUserManager.getInstance().refreshUser(userId);
        LegendWarNodeCity army = LegendCityNodeService.instance.getCity(userId);
        if(army == null) {
        	LoggerService.error("LegendWarNodeCity is null userId :{}",userId);
        }
        if (moveType == CityMoveType.RandomMove) {
            to = WorldLegendMapRegionManager.getInstance(army.getWarId()).getRandomScrollCityNodeId();
        }
        if (to != null) {
            Assertion.isFalse(to == LegendCityNodeService.instance.getCityNode(userId), RPCErrorType.ErrorDataError, "move city , pos not changed");
        }
        long moveFrom = army.getNodeId();
        if (to == null) {
            if (moveType == CityMoveType.BurnToMove) {
                to = WorldLegendMapRegionManager.getInstance(army.getWarId()).getAttackToMoveCityNodeId();
            } else {
                to = WorldLegendMapRegionManager.getInstance(army.getWarId()).getRandomScrollCityNodeId();
            }
        }
        LegendMapNodeManager.getInstance(army.getWarId()).lockNodes(moveFrom, to);
        if (checkAgressTroop) {
            Assertion.isFalse(LegendCityNodeService.instance.hasAggressTroop(userId), RPCErrorType.ErrorBattleTroopLimit, "user %d has battle troop, cannot open shield", userId);
        }
        Assertion.isFalse(LegendService.instance.hasBattleTroop(userId), RPCErrorType.ErrorMoveCityWithBattleTroopLimit, "user %d has troop in battle, not allowed to recall", userId);
        Assertion.isTrue(isCityRectClearForUser(to, army.getWarId(), army.getUserId()), RPCErrorType.ErrorDataError, "user %d move to not clear node %d", userId, to);
        LegendTroopService.instance.safeRemoveTroops(userId);
        dismissEnemyRally(army.getUserId(), army.getWarId(), army.getNodeId());
        long moveTo = to;
        army.setNodeId(moveTo);
        LegendCityNodeService.instance.updateCity(army);
        LegendMapNode oldNode = LegendMapNodeManager.getInstance(army.getWarId()).getMapNodeWrite(moveFrom);
        LoggerService.debug("moveTo nodeType:{},class:{},uid:{},from:{},to:{}", oldNode.getType(), oldNode.getClass().toString(), userId, moveFrom, moveTo);
        LegendCityNode oldCity = (LegendCityNode) oldNode;
        oldCity.delete();
        oldCity.unSync();
        LegendCityNode newCity = (LegendCityNode) LegendMapNodeManager.getInstance(army.getWarId()).createCityNode(moveTo, army.getWarId(), userId, oldCity.getLevel(), army.getMaxHp(), army
                .getCurHp(), oldCity.getFog(), oldCity.getShield(), false);
        newCity.setMaxHp(army.getMaxHp());
        newCity.setCurHp(army.getCurHp());
        newCity.update();

        LegendCommonResponse.getUpdate(userId).setPosition(LegendMapNode.idToX(moveTo), LegendMapNode.idToY(moveTo));
        LegendWarSyncNodeService.instance.pushSyncCityNodeMsg(userId, army.getWarId(), LegendMapNode.idToX(moveTo), LegendMapNode.idToY(moveTo));

        Set<Long> oldNodeWatchers = Sets.newHashSet(WorldLegendMapManager.instance.findWatchersWithNode(oldCity));
        oldNodeWatchers.remove(userId);
        for (long watcherId : oldNodeWatchers) {
            upateUserViewPort(watcherId, moveFrom, army.getWarId());
        }

        Set<Long> newNodeWatchers = Sets.newHashSet(WorldLegendMapManager.instance.findWatchersWithNode(newCity));
        newNodeWatchers.add(userId);
        for (long watcherId : newNodeWatchers) {
            upateUserViewPort(watcherId, moveTo, army.getWarId());
        }

        Set<Long> troops = oldCity.getMarchingTroops().keySet();
        for (long tid : troops) {
            LegendMarchingTroop marchingTroop = LegendMarchingTroopManager.getInstance(army.getWarId()).getTroopRead(tid);
            Set<Long> temp = Sets.newHashSet();
            temp.addAll(oldNodeWatchers);
            temp.addAll(newNodeWatchers);
            LegendOptimizeManager.sendSyncMapDataMarchingTroopMessage(temp, marchingTroop, true);
        }

        LegendTowerManager.instance.clear(userId);
        addMoveCityLog(userId, moveFrom, moveTo, moveType);
    }

    private void upateUserViewPort(long watcherId, long viewportNodeId, long warId) {
        LegendWarNodeCity army = LegendCityNodeService.instance.getCity(watcherId);
        if (army == null) {
            LoggerService.debug("updateUserViewPort error, watcherId :" + watcherId + " viewportNodeId:" + viewportNodeId + " warId:" + warId + " army is null");
            return;
        }
        RPCLWSyncMapData.Response msg = new RPCLWSyncMapData.Response();
        ViewMapData mapData = LegendViewService.instance.createViewportMapData(viewportNodeId, warId);
        msg.mapData = mapData;
        if (LegendSystemConfigService.instance.isMoveCityViewPort()) {
            WorldLegendMapManager.instance.changeUserViewport(watcherId, viewportNodeId, warId);
        }
        LegendMapNodeManager man = LegendMapNodeManager.getInstance(warId);
        if (man == null) {
            LoggerService.error("updateUserViewPort error, warId:" + warId + " man is null warId:" + warId);
        } else {
            LegendMapNode cityNode = LegendMapNodeManager.getInstance(warId).getMapNodeRead(army.getNodeId());
            ViewMapNode view = LegendViewService.instance.createMapNodeView(cityNode);
            if (view != null)
                msg.mapData.getNodes().add(view);
        }
        msg.success = true;
        msg.sid = 0;

        WorldLegendMessageManager.instance.sendToUser(watcherId, msg);
    }

    public boolean getClearRectNodeIdList(Rect rect, List<Long> nodeList, long warId) {
        List<LegendMapZone> zones = new ArrayList<LegendMapZone>();
        if (rect.left < 0 || rect.right > getMapWidth() || rect.top < 0 || rect.bottom > getMapHeight()) {
            return false;
        }
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldLegendMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldLegendMapManager.instance.getMapHeight() - 1);
                long id = LegendMapNode.toId(x1, y1);
                nodeList.add(id);
                LegendMapZone mapZone = LegendMapNodeManager.getInstance(warId).getMapZone(id);
                if (!zones.contains(mapZone)) {
                    zones.add(mapZone);
                }
            }
        }
        for (LegendMapZone mapZone : zones) {
            for (long nodeId : mapZone.getNodes()) {
                LegendMapNode node = LegendMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
                if (!node.isBlock() && !node.isEmpty() && !node.isDeleted() && node.getRect().isIntersect(rect)) {
                    LoggerService.trace("mapnode area {} is not clear, node id {}, type {} ", rect.toString(), node.getId(), node.getType().toString());
                    return false;
                }
            }
        }

        boolean blocked = LegendMapNodeManager.getInstance(warId).isBlocked(rect);
        return !blocked;
    }

    public boolean isClearRect(Rect rect, long warId) {
        return isClearRect(rect, false, warId, null);
    }

    public boolean isClearRect(Rect rect, boolean ignoreBlock, long warId, Long cityUserId) {
        List<LegendMapZone> zones = new ArrayList<LegendMapZone>();
        if (rect.left < 0 || rect.right > getMapWidth() || rect.top < 0 || rect.bottom > getMapHeight()) {
            return false;
        }
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldLegendMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldLegendMapManager.instance.getMapHeight() - 1);
                long id = LegendMapNode.toId(x1, y1);
                LegendMapZone mapZone = LegendMapNodeManager.getInstance(warId).getMapZone(id);
                if (!zones.contains(mapZone)) {
                    zones.add(mapZone);
                    ;
                }
            }
        }
        for (LegendMapZone mapZone : zones) {
            for (long nodeId : mapZone.getNodes()) {
                LegendMapNode node = LegendMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
                if (!node.isBlock() && !node.isEmpty() && !node.isDeleted() && node.getRect().isIntersect(rect)) {
                    if (cityUserId != null && node.isCity() && node.getUserId() == cityUserId) {
                        // 只用于玩家迁城时的逻辑判断 0052859:高迁时，只是挪2个格子后点确定，城堡飞不了。
                        continue;
                    }
                    LoggerService.trace("mapnode area {} is not clear, node id {}, type {} ", rect.toString(), node.getId(), node.getType().toString());
                    return false;
                }
            }
        }
        if (!ignoreBlock) {
            boolean blocked = LegendMapNodeManager.getInstance(warId).isBlocked(rect);
            return !blocked;
        } else {
            return true;
        }
    }

    public boolean isEnemyMapNode(long userId, long nodeId, long warId) {
        LegendUserInfo userInfo = LegendService.instance.findLegendUser(userId);
        LegendMapNode node = LegendMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        if (userInfo.hasAlliance()) {
            return node.getUserId() != -1 && node.getUserId() != userId;
        } else {
            return node.getUserId() != -1 && node.getUserId() != userId;
        }
    }

    public Rect getRectInt(int gid, int level, long nodeId) {
        MapBuildingConf conf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, level);
        int x = LegendMapNode.idToX(nodeId);
        int y = LegendMapNode.idToY(nodeId);
        return new Rect(x, y, x + conf.getWidth(), y + conf.getHeight());
    }

    public int getMapWidth() {
        return ConfigManager.getInstance().getLegendBigMapParamsConf().getWidth();
    }

    public int getMapHeight() {
        return ConfigManager.getInstance().getLegendBigMapParamsConf().getHeight();
    }

    public int getZoneWidth() {
        return (int) Math.ceil(getMapWidth() / (double) LegendMapZone.width);
    }

    public int getZoneHeight() {
        return (int) Math.ceil(getMapHeight() / (double) LegendMapZone.height);
    }

    public void processLogin(long userId) {
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserWrite(userId);
        user.setViewportNodeId(-1);
        user.update();
        LegendBattleService.instance.unwatchAllBattle(userId);
    }

    public Rect getBlacklandRect() {
        double centerX = WorldLegendMapManager.instance.getMapWidth() / 2.0;
        double centerY = WorldLegendMapManager.instance.getMapHeight() / 2.0;
        double blackLandSize = ConfigManager.getInstance().getLegendBigMapParamsConf().getBlackPlaneSize() / 2.0;
        return new Rect(centerX - blackLandSize, centerY - blackLandSize, centerX + blackLandSize, centerY + blackLandSize);
    }

    public Rect getKingdomLandRect() {
        double centerX = WorldLegendMapManager.instance.getMapWidth() / 2.0;
        double centerY = WorldLegendMapManager.instance.getMapHeight() / 2.0;
        double kingdomLandSize = ConfigManager.getInstance().getLegendBigMapParamsConf().getKingdomSize() / 2.0;
        return new Rect(centerX - kingdomLandSize, centerY - kingdomLandSize, centerX + kingdomLandSize, centerY + kingdomLandSize);
    }

    public boolean isCityRectClear(long nodeId, long warId) {
        Rect rect = WorldLegendMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
        return WorldLegendMapManager.instance.isClearRect(rect, warId);
    }

    /**
     * 只用于玩家迁城时的逻辑判断 0052859: 高迁时，只是挪2个格子后点确定，城堡飞不了。
     */
    public boolean isCityRectClearForUser(long nodeId, long warId, long userId) {
        Rect rect = WorldLegendMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
        return WorldLegendMapManager.instance.isClearRect(rect, false, warId, userId);
    }

    public boolean isCityRectInBlacklanRect(long nodeId) {
        Rect rect = WorldLegendMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
        return rect.isIntersect(this.getBlacklandRect());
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

    public void dismissEnemyRally(long userId, long warId, long nodeId) {
        Map<Long, Long> rallyTroops = LegendMapNodeTroopManager.getRallyingTroops(nodeId, warId);
        for (Entry<Long, Long> ent : rallyTroops.entrySet()) {
            long troopId = ent.getKey();
            LegendWarTroop troopInfo = LegendTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null && troopInfo.getRallyNodeId() == nodeId && troopInfo.getMarchType() == MarchType.rally && troopInfo.getStatus() != TroopStatus.marching) {
                LegendRallyService.instance.dismissRally(troopInfo.getUserId(), troopInfo.getId());
            }
        }
    }

}
