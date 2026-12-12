package com.camelgames.expeditionwarserver.world;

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
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.rpc.ExpeditionCommonResponse;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.service.ExpeditionCityNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionOptimizeManager;
import com.camelgames.expeditionwarserver.service.ExpeditionRallyService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionSystemConfigService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.expeditionwarserver.service.ExpeditionWarSyncNodeService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Sets;

public class WorldExpeditionMapManager {

    public static WorldExpeditionMapManager instance = new WorldExpeditionMapManager();
    public final static int viewportWidth = 16;
    public final static int viewportHeight = 16;

    public void removeTroopWorldEntity(ExpeditionMarchingTroop troop) {
        troop.delete();
    }

    public Set<ExpeditionMapZone> getMapZonesNearByLine(long from, long to, long warId) {
        long[] nodeIds = new long[2];
        if (from > to) {
            nodeIds[0] = from;
            nodeIds[1] = to;
        } else {
            nodeIds[0] = to;
            nodeIds[1] = from;
        }

        ExpeditionMapZone[] zones = ExpeditionMapNodeManager.getInstance(warId).getZones();
        Set<ExpeditionMapZone> ret = new HashSet<ExpeditionMapZone>();

        int fromX = ExpeditionMapNode.idToX(nodeIds[0]);
        int fromY = ExpeditionMapNode.idToY(nodeIds[0]);
        int toX = ExpeditionMapNode.idToX(nodeIds[1]);
        int toY = ExpeditionMapNode.idToY(nodeIds[1]);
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
            long nodeId = ExpeditionMapNode.toId(x, y);
            int zoneIndex = ExpeditionMapNode.idToZoneIndex(nodeId);
            if (lastZoneIndex == zoneIndex) {
                continue;
            }
            lastZoneIndex = zoneIndex;
            ExpeditionMapZone zone = zones[zoneIndex];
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
            long nodeId = ExpeditionMapNode.toId(x, y);
            int zoneIndex = ExpeditionMapNode.idToZoneIndex(nodeId);
            if (lastZoneIndex == zoneIndex) {
                continue;
            }
            lastZoneIndex = zoneIndex;
            ExpeditionMapZone zone = zones[zoneIndex];
            ret.add(zone);
            ret.addAll(this.getMapZonesNearByMapZone(zone, warId));
        }
        return ret;
    }

    Set<ExpeditionMapZone> getMapZonesNearByMapZone(ExpeditionMapZone zone, long warId) {
        Set<ExpeditionMapZone> ret = new HashSet<ExpeditionMapZone>();
        ExpeditionMapZone[] zones = ExpeditionMapNodeManager.getInstance(warId).getZones();

        for (int i = zone.x() - 1; i < zone.x() + 2; i++) {
            for (int j = zone.y() - 1; j < zone.y() + 2; j++) {
                if (i < 0 || i >= getZoneWidth()) {
                    continue;
                }
                if (j < 0 || j >= getZoneHeight()) {
                    continue;
                }

                int index = j * WorldExpeditionMapManager.instance.getZoneWidth() + i;
                ret.add(zones[index]);
            }
        }
        return ret;
    }

    Set<ExpeditionMapZone> getMapZonesNearByMapNode(long nodeId, long warId) {
        Set<ExpeditionMapZone> sets = Sets.newHashSet();
        ExpeditionMapNodeManager manager = ExpeditionMapNodeManager.getInstance(warId);
        if (manager == null) {
            LoggerService.debug("get getMapZonesNearByMapNode_log:" + warId + " is null, nodeId:" + nodeId);
        } else {
            ExpeditionMapZone zone = manager.getMapZone(nodeId);
            if (zone == null) {
                LoggerService.debug("get getMapZonesNearByMapNode_log:" + warId + " , nodeId:" + nodeId + " zone is null");
            } else {
                sets = getMapZonesNearByMapZone(zone, warId);
            }
        }
        return sets;
    }

    public List<Long> findWatchersWithLine(Set<ExpeditionMapZone> mapZones, long from, long to, long warId) {
        List<Long> userIds = new ArrayList<Long>();
        Segment segmentInt = new Segment(ExpeditionMapNode.idToX(from), ExpeditionMapNode.idToY(from), ExpeditionMapNode.idToX(to), ExpeditionMapNode.idToY(to));

        for (ExpeditionMapZone zone : mapZones) {
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(watcherId);
                if (user == null) {
                    continue;
                }
                int zoneIndex = ExpeditionMapNode.idToZoneIndex(user.getViewportNodeId());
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

    public List<Long> findWatchersWithNode(ExpeditionMapNode node) {
        Set<ExpeditionMapZone> mapZones = this.getMapZonesNearByMapNode(node.getId(), node.getWarId());
        return findWatchersWithNode(mapZones, node);
    }

    public List<Long> findWatchersWithNode(Set<ExpeditionMapZone> mapZones, ExpeditionMapNode node) {
        List<Long> userIds = new ArrayList<Long>();

        for (ExpeditionMapZone zone : mapZones) {
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(watcherId);
                if (user == null) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                int zoneIndex = ExpeditionMapNode.idToZoneIndex(user.getViewportNodeId());
                if (zone.getIndex() != zoneIndex) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                Rect viewportRect = getViewportRect(user.getViewportNodeId());
                if (viewportRect.isIntersect(ExpeditionMapNode.idToX(node.id), ExpeditionMapNode.idToY(node.id))) {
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
        int centerX = ExpeditionMapNode.idToX(viewportNodeId);
        int centerY = ExpeditionMapNode.idToY(viewportNodeId);
        int left = Math.max(0, centerX - viewportWidth / 2);
        int right = Math.min(left + viewportWidth, getMapWidth());
        int top = Math.max(0, centerY - viewportHeight / 2);
        int bottom = Math.min(top + viewportHeight, getMapHeight());
        return new Rect(left, top, right, bottom);
    }

    public List<ExpeditionMapNode> findValidMapNodeInViewport(long nodeId, long warId) {
        Rect rect = getViewportRect(nodeId);
        List<ExpeditionMapNode> nodes = new ArrayList<ExpeditionMapNode>();
        HashSet<ExpeditionMapZone> zones = new HashSet<ExpeditionMapZone>();
        for (int x = (int) rect.left; x <= rect.right; x++) {
            for (int y = (int) rect.top; y <= rect.bottom; y++) {
                ExpeditionMapZone zone = ExpeditionMapNodeManager.getInstance(warId).getMapZone(ExpeditionMapNode.toId(x, y));
                if (zone != null) {
                    zones.add(zone);
                }
            }
        }

        for (ExpeditionMapZone zone : zones) {
            for (long id : zone.getNodes()) {
                ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(id);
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

    public List<ExpeditionMarchingTroop> findTroopInViewport(long nodeId, long warId) {
        List<ExpeditionMarchingTroop> troops = new ArrayList<ExpeditionMarchingTroop>();
        Set<ExpeditionMapZone> zones = this.getMapZonesNearByMapNode(nodeId, warId);

        for (ExpeditionMapZone zone : zones) {
            List<Long> removeTroopIds = new ArrayList<Long>();
            for (Long troopId : zone.getTroops()) {
                ExpeditionMarchingTroop troop = ExpeditionMarchingTroopManager.getInstance(warId).get(troopId);
                if (troop == null) {
                    LoggerService.debug("error troop " + troopId + ", zone " + zone.getIndex() + ", viewport " + nodeId);
                    removeTroopIds.add(troopId);
                    continue;
                }
                if (troops.contains(troop)) {
                    continue;
                }
                Segment segmentInt = new Segment(ExpeditionMapNode.idToX(troop.getFrom()), ExpeditionMapNode.idToY(troop.getFrom()), ExpeditionMapNode.idToX(troop.getTo()), ExpeditionMapNode.idToY(
                        troop.getTo()));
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
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserWrite(userId);
        user.setViewportNodeId(nodeId);
        ExpeditionMapZone newMapZone = ExpeditionMapNodeManager.getInstance(warId).getMapZone(nodeId);
        newMapZone.addWatcher(userId);
        user.update();
    }

    public void clearUserViewPort(long userId, long warId) {
        LoggerService.debug("ewUnSyncMapData clearuserviewport :" + userId + "  " + warId);
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserWrite(userId);
        ExpeditionMapZone mapZone = ExpeditionMapNodeManager.getInstance(warId).getMapZone(user.getViewportNodeId());
        mapZone.removeWatcher(userId);
        user.setViewportNodeId(-1);
        user.update();
    }

    public void moveTo(long userId, CityMoveType moveType, Long to) {
        WorldExpeditionUserManager.getInstance().refreshUser(userId);
        ExpeditionWarNodeCity army = ExpeditionCityNodeService.instance.getCity(userId);
        if (moveType == CityMoveType.RandomMove) {
            to = WorldExpeditionMapRegionManager.getInstance(army.getWarId()).getRandomScrollCityNodeId();
        }
        if (to != null) {
            Assertion.isFalse(to == ExpeditionCityNodeService.instance.getCityNode(userId), RPCErrorType.ErrorDataError, "move city , pos not changed");
        }
        long moveFrom = army.getNodeId();
        if (to == null) {
            if (moveType == CityMoveType.BurnToMove) {
                to = WorldExpeditionMapRegionManager.getInstance(army.getWarId()).getAttackToMoveCityNodeId();
            } else {
                to = WorldExpeditionMapRegionManager.getInstance(army.getWarId()).getRandomScrollCityNodeId();
            }
        }
        ExpeditionMapNodeManager.getInstance(army.getWarId()).lockNodes(moveFrom, to);
        Assertion.isFalse(ExpeditionService.instance.hasBattleTroop(userId), RPCErrorType.ErrorMoveCityWithBattleTroopLimit, "user %d has troop in battle, not allowed to recall", userId);
        Assertion.isTrue(isCityRectClearUser(to, army.getWarId(), army.getUserId()), RPCErrorType.ErrorDataError, "user %d move to not clear node %d", userId, to);
        ExpeditionTroopService.instance.safeRemoveTroops(userId);
        dismissEnemyRally(army.getUserId(), army.getWarId(), army.getNodeId());
        long moveTo = to;
        army.setNodeId(moveTo);
        ExpeditionCityNodeService.instance.updateCity(army);
        ExpeditionMapNode oldNode = ExpeditionMapNodeManager.getInstance(army.getWarId()).getMapNodeWrite(moveFrom);
        LoggerService.debug("moveTo nodeType:{},class:{},uid:{},from:{},to:{}", oldNode.getType(), oldNode.getClass().toString(), userId, moveFrom, moveTo);
        ExpeditionCityNode oldCity = (ExpeditionCityNode) oldNode;
        oldCity.delete();
        oldCity.unSync();
        ExpeditionCityNode newCity = (ExpeditionCityNode) ExpeditionMapNodeManager.getInstance(army.getWarId()).createCityNode(moveTo, army.getWarId(), userId, oldCity.getLevel(), army.getMaxHp(),
                army.getCurHp(), oldCity.getFog(), oldCity.getShield(), false);
        newCity.setMaxHp(army.getMaxHp());
        newCity.setCurHp(army.getCurHp());
        newCity.update();

        ExpeditionCommonResponse.getUpdate(userId).setPosition(ExpeditionMapNode.idToX(moveTo), ExpeditionMapNode.idToY(moveTo));
        ExpeditionWarSyncNodeService.instance.pushSyncCityNodeMsg(userId, army.getWarId(), ExpeditionMapNode.idToX(moveTo), ExpeditionMapNode.idToY(moveTo));

        Set<Long> oldNodeWatchers = Sets.newHashSet(WorldExpeditionMapManager.instance.findWatchersWithNode(oldCity));
        oldNodeWatchers.remove(userId);
        for (long watcherId : oldNodeWatchers) {
            upateUserViewPort(watcherId, moveFrom, army.getWarId());
        }

        Set<Long> newNodeWatchers = Sets.newHashSet(WorldExpeditionMapManager.instance.findWatchersWithNode(newCity));
        newNodeWatchers.add(userId);
        for (long watcherId : newNodeWatchers) {
            upateUserViewPort(watcherId, moveTo, army.getWarId());
        }

        Set<Long> troops = oldCity.getMarchingTroops().keySet();
        for (long tid : troops) {
            ExpeditionMarchingTroop marchingTroop = ExpeditionMarchingTroopManager.getInstance(army.getWarId()).getTroopRead(tid);
            Set<Long> temp = Sets.newHashSet();
            temp.addAll(oldNodeWatchers);
            temp.addAll(newNodeWatchers);
            ExpeditionOptimizeManager.sendSyncMapDataMarchingTroopMessage(temp, marchingTroop, true);
        }

        ExpeditionTowerManager.instance.clear(userId);
        addMoveCityLog(userId, moveFrom, moveTo, moveType);
    }

    private void upateUserViewPort(long watcherId, long viewportNodeId, long warId) {
        ExpeditionWarNodeCity army = ExpeditionCityNodeService.instance.getCity(watcherId);
        if (army == null) {
            return;
        }
        RPCEWSyncMapData.Response msg = new RPCEWSyncMapData.Response();
        ViewMapData mapData = ExpeditionViewService.instance.createViewportMapData(viewportNodeId, warId);
        msg.mapData = mapData;
        if (ExpeditionSystemConfigService.instance.isMoveCityViewPort()) {
            WorldExpeditionMapManager.instance.changeUserViewport(watcherId, viewportNodeId, warId);
        }
        ExpeditionMapNode cityNode = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(army.getNodeId());
        ViewMapNode view = ExpeditionViewService.instance.createMapNodeView(cityNode);
        if (view != null)
            msg.mapData.getNodes().add(view);
        msg.success = true;
        msg.sid = 0;

        WorldExpeditionMessageManager.instance.sendToUser(watcherId, msg);
    }

    public boolean getClearRectNodeIdList(Rect rect, List<Long> nodeList, long warId) {
        List<ExpeditionMapZone> zones = new ArrayList<ExpeditionMapZone>();
        if (rect.left < 0 || rect.right > getMapWidth() || rect.top < 0 || rect.bottom > getMapHeight()) {
            return false;
        }
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldExpeditionMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldExpeditionMapManager.instance.getMapHeight() - 1);
                long id = ExpeditionMapNode.toId(x1, y1);
                nodeList.add(id);
                ExpeditionMapZone mapZone = ExpeditionMapNodeManager.getInstance(warId).getMapZone(id);
                if (!zones.contains(mapZone)) {
                    zones.add(mapZone);
                }
            }
        }
        for (ExpeditionMapZone mapZone : zones) {
            for (long nodeId : mapZone.getNodes()) {
                ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
                if (!node.isBlock() && !node.isEmpty() && !node.isDeleted() && node.getRect().isIntersect(rect)) {
                    LoggerService.trace("mapnode area {} is not clear, node id {}, type {} ", rect.toString(), node.getId(), node.getType().toString());
                    return false;
                }
            }
        }

        boolean blocked = ExpeditionMapNodeManager.getInstance(warId).isBlocked(rect);
        return !blocked;
    }

    public boolean isClearRect(Rect rect, long warId) {
        return isClearRect(rect, false, warId, null);
    }

    public boolean isClearRect(Rect rect, boolean ignoreBlock, long warId, Long cityUserId) {
        List<ExpeditionMapZone> zones = new ArrayList<ExpeditionMapZone>();
        if (rect.left < 0 || rect.right > getMapWidth() || rect.top < 0 || rect.bottom > getMapHeight()) {
        	LoggerService.debug("isClearRect outside ");
            return false;
        }
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldExpeditionMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldExpeditionMapManager.instance.getMapHeight() - 1);
                long id = ExpeditionMapNode.toId(x1, y1);
                ExpeditionMapZone mapZone = ExpeditionMapNodeManager.getInstance(warId).getMapZone(id);
                if (!zones.contains(mapZone)) {
                    zones.add(mapZone);
                    ;
                }
            }
        }
        for (ExpeditionMapZone mapZone : zones) {
            for (long nodeId : mapZone.getNodes()) {
                ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
                if (!node.isBlock() && !node.isEmpty() && !node.isDeleted() && node.getRect().isIntersect(rect)) {
                    if (cityUserId != null && node.isCity() && node.getUserId() == cityUserId) {
                        // 只用于玩家迁城时的逻辑判断 0052859:高迁时，只是挪2个格子后点确定，城堡飞不了。
                        continue;
                    }
                    if(node.getType() == GlobalType.mapCity) {
                    	ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(node.getUserId());
                    	if(city == null) {
                    		LoggerService.debug("mapnode area {} is not clear,nodeCity is null, node userid {}, type {},cityUserId:{} ", rect.toString(), node.getUserId(), node.getType().toString(),cityUserId);
                    	}else {
                    		LoggerService.debug("mapnode area {} is not clear, node userid {},nodeCity nodeId:{}, type {},cityUserId:{} ", rect.toString(), node.getUserId(),city.getNodeId(), node.getType().toString(),cityUserId);
						}
                    	
                    	
                    }
                    
                    return false;
                }
            }
        }
        if (!ignoreBlock) {
            boolean blocked = ExpeditionMapNodeManager.getInstance(warId).isBlocked(rect);
            if(blocked) {
            	LoggerService.debug("isClearRect not clear ");
            }
            return !blocked;
        } else {
            return true;
        }
    }

    public boolean isEnemyMapNode(long userId, long nodeId, long warId) {
        ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(userId);
        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(warId).getMapNodeRead(nodeId);
        if (userInfo.hasAlliance()) {
            return node.getUserId() != -1 && node.getUserId() != userId;
        } else {
            return node.getUserId() != -1 && node.getUserId() != userId;
        }
    }

    public Rect getRectInt(int gid, int level, long nodeId) {
        MapBuildingConf conf = MapBuildingConfManager.getInstance().getMapBuildingConf(gid, level);
        int x = ExpeditionMapNode.idToX(nodeId);
        int y = ExpeditionMapNode.idToY(nodeId);
        return new Rect(x, y, x + conf.getWidth(), y + conf.getHeight());
    }

    public int getMapWidth() {
        return ConfigManager.getInstance().getExpeditionBigMapParamsConf().getWidth();
    }

    public int getMapHeight() {
        return ConfigManager.getInstance().getExpeditionBigMapParamsConf().getHeight();
    }

    public int getZoneWidth() {
        return (int) Math.ceil(getMapWidth() / (double) ExpeditionMapZone.width);
    }

    public int getZoneHeight() {
        return (int) Math.ceil(getMapHeight() / (double) ExpeditionMapZone.height);
    }

    public void processLogin(long userId) {
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserWrite(userId);
        user.setViewportNodeId(-1);
        user.update();
        ExpeditionBattleService.instance.unwatchAllBattle(userId);
    }

    public Rect getBlacklandRect() {
        double centerX = WorldExpeditionMapManager.instance.getMapWidth() / 2.0;
        double centerY = WorldExpeditionMapManager.instance.getMapHeight() / 2.0;
        double blackLandSize = ConfigManager.getInstance().getExpeditionBigMapParamsConf().getBlackPlaneSize() / 2.0;
        return new Rect(centerX - blackLandSize, centerY - blackLandSize, centerX + blackLandSize, centerY + blackLandSize);
    }

    public Rect getKingdomLandRect() {
        double centerX = WorldExpeditionMapManager.instance.getMapWidth() / 2.0;
        double centerY = WorldExpeditionMapManager.instance.getMapHeight() / 2.0;
        double kingdomLandSize = ConfigManager.getInstance().getExpeditionBigMapParamsConf().getKingdomSize() / 2.0;
        return new Rect(centerX - kingdomLandSize, centerY - kingdomLandSize, centerX + kingdomLandSize, centerY + kingdomLandSize);
    }

    public boolean isCityRectClear(long nodeId, long warId) {
        Rect rect = WorldExpeditionMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
        return WorldExpeditionMapManager.instance.isClearRect(rect, warId);
    }

    /**
     * 只用于玩家迁城时的逻辑判断 0052859: 高迁时，只是挪2个格子后点确定，城堡飞不了。
     */
    public boolean isCityRectClearUser(long nodeId, long warId, long userId) {
        Rect rect = WorldExpeditionMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
        return WorldExpeditionMapManager.instance.isClearRect(rect, false, warId, userId);
    }

    public boolean isCityRectInBlacklanRect(long nodeId) {
        Rect rect = WorldExpeditionMapManager.instance.getRectInt(GlobalType.mapCity.id(), 0, nodeId);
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
        Map<Long, Long> rallyTroops = ExpeditionMapNodeTroopManager.getRallyingTroops(nodeId, warId);
        for (Entry<Long, Long> ent : rallyTroops.entrySet()) {
            long troopId = ent.getKey();
            ExpeditionWarTroop troopInfo = ExpeditionTroopService.instance.getTroopInfo(troopId);
            if (troopInfo != null && troopInfo.getRallyNodeId() == nodeId && troopInfo.getMarchType() == MarchType.rally && troopInfo.getStatus() != TroopStatus.marching) {
                ExpeditionRallyService.instance.dismissRally(troopInfo.getUserId(), troopInfo.getId());
            }
        }
    }

}
