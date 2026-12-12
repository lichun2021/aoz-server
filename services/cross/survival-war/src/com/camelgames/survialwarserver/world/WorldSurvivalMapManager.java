package com.camelgames.survialwarserver.world;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarZoneConfig;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleService;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class WorldSurvivalMapManager {
    public static WorldSurvivalMapManager instance = new WorldSurvivalMapManager();

    /**
     * 地格内径
     */
    public static double InnerToOutter = 0.866;

    public static double[] coordinateToCenter(int x, int y, int z) {
        return new double[] { InnerToOutter * (z - y), x * 3 / 2d };
    }

    public static double[] nodeToCenter(long nodeId) {
        SurvivalWarNodeConfig conf = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(nodeId);
        return coordinateToCenter(conf.getX(), conf.getY(), conf.getZ());
    }

    public static double[] zoneToCenter(int zoneId) {
        SurvivalWarZoneConfig zoneConfig = ConfigManager.getInstance().getSurvivalWarZoneConfigIdMap().get(zoneId);
        return coordinateToCenter(zoneConfig.getCenter()[0], zoneConfig.getCenter()[1], zoneConfig.getCenter()[2]);
    }

    private static String arrayToString(double[] node) {
        return "[" + node[0] + "," + node[1] + "]";
    }

    public static void main(String[] args) {
        double[] node1 = coordinateToCenter(0,0,0);
        double[] node2 = coordinateToCenter(5,-3,-2);
        double[] center = coordinateToCenter(3, -1,-2);
        System.out.println("node1 : " + arrayToString(node1) + " node2 : " + arrayToString(node2) + " center : " + arrayToString(center));
        boolean flag = isSegmentIntersectCircle(node1, node2, center, InnerToOutter * 3);
        System.out.println(flag);
    }

    /**
     * 获取周围的点
     * @param node
     * @return
     */
    public List<SurvivalMapNode> getAdjacentNode(SurvivalMapNode node) {
        List<SurvivalMapNode> ret = new ArrayList<>();
        List<Integer[]> coordinate = new ArrayList<>();
        coordinate.add(new Integer[] {1, -1, 0});
        coordinate.add(new Integer[] {-1, 1, 0});
        coordinate.add(new Integer[] {0, -1, 1});
        coordinate.add(new Integer[] {0, 1, -1});
        coordinate.add(new Integer[] {1, 0, -1});
        coordinate.add(new Integer[] {-1, 0, 1});
        for (Integer[] c : coordinate) {
            String key = (node.x + c[0]) + "," + (node.y + c[1]) + "," + (node.z + c[2]);
            SurvivalWarNodeConfig config = ConfigManager.getInstance().getSurvivalWarNodeConfigCoordinateMap().getOrDefault(key, null);
            if (config != null) {
                SurvivalMapNode n = SurvivalMapNodeManager.getInstance(node.getWarId()).getMapNodeRead(config.getId());
                ret.add(n);
            }
        }
        return ret;
    }

    /**
     * 是否可以占领
     * @param node
     * @param allianceId
     * @return
     */
    public boolean canOccupy(SurvivalMapNode node, long allianceId) {
        if (allianceId == node.getAllianceId()) {
            return true;
        }
        List<SurvivalMapNode> nodes = getAdjacentNode(node);
        for (SurvivalMapNode n : nodes) {
            if (n.getAllianceId() == allianceId) {
                return true;
            }
        }
        return false;
    }

    /**
     * 计算线段与圆相交
     * 假设每个zone为半径InnerToOutter * (2到3)的圆，初版本先用2倍内径，行军路线经过zone则为判断线段与圆相交的过程
     * @param node1
     * @param node2
     * @param center
     * @param r
     * @return
     */
    public static boolean isSegmentIntersectCircle(double[] node1, double[] node2, double[] center, double r) {
        double d1 = Math.sqrt(Math.pow(node1[0] - center[0], 2) + Math.pow(node1[1] - center[1], 2));
        double d2 = Math.sqrt(Math.pow(node2[0] - center[0], 2) + Math.pow(node2[1] - center[1], 2));

        if (d1 <= r || d2 <= r) {
            return true;
        }

        // 计算线段的方向向量D和长度L
        double dx = node2[0] - node1[0];
        double dy = node2[1] - node1[1];
        double L = Math.sqrt(dx * dx + dy * dy);

        // 计算从P1到圆心的向量V
        double vx = center[0] - node1[0];
        double vy = center[1] - node1[1];

        // 计算投影长度t模式化(0~1)
        double t = (vx * dx + vy * dy) / L / L;

        // 检查t是否在[0, 1]范围内
        if (t >= 0 && t <= 1) {
            // 计算投影向量P
            double px = node1[0] + t * dx;
            double py = node1[1] + t * dy;

            // 计算投影点到圆心的距离d
            double distX = center[0] - px;
            double distY = center[1] - py;
            double d = Math.sqrt(distX * distX + distY * distY);

            // 如果d <= r，则线段与圆相交
            return d <= r;
        }

        return false;
    }


    public List<SurvivalMarchingTroop> findTroopInViewport(long nodeId, long warId) {
        List<SurvivalMarchingTroop> troops = new ArrayList<SurvivalMarchingTroop>();
        Set<SurvivalMapZone> zones = this.getMapZonesNearByMapNode(nodeId, warId);

        for (SurvivalMapZone zone : zones) {
            List<Long> removeTroopIds = new ArrayList<Long>();
            for (Long troopId : zone.getTroops()) {
                SurvivalMarchingTroop troop = SurvivalMarchingTroopManager.getInstance(warId).getTroopRead(troopId);
                if (troop == null) {
                    LoggerService.debug("error troop " + troopId + ", zone " + zone.getIndex() + ", viewport " + nodeId);
                    removeTroopIds.add(troopId);
                    continue;
                }
                if (troops.contains(troop)) {
                    continue;
                }
                troops.add(troop);
            }
            for (long troopId : removeTroopIds) {
                zone.removeTroop(troopId);
            }
        }
        return troops;
    }

    public Set<SurvivalMapZone> getMapZonesNearByLine(long from, long to, long warId) {
        double[] node1 = WorldSurvivalMapManager.nodeToCenter(from);
        double[] node2 = WorldSurvivalMapManager.nodeToCenter(to);

        Map<Integer, SurvivalMapZone> zones = SurvivalMapNodeManager.getInstance(warId).getZoneIdMap();
        Set<SurvivalMapZone> ret = new HashSet<SurvivalMapZone>();
        for (SurvivalMapZone zone : zones.values()) {
            double[] center = WorldSurvivalMapManager.zoneToCenter(zone.getIndex());
            if (WorldSurvivalMapManager.isSegmentIntersectCircle(node1, node2, center, InnerToOutter * 2)) {
                ret.add(zone);
                ret.addAll(getMapZonesNearByMapZone(zone, warId));
            }
        }
        return ret;
    }

    Set<SurvivalMapZone> getMapZonesNearByMapNode(long nodeId, long warId) {
        Set<SurvivalMapZone> sets = Sets.newHashSet();
        SurvivalMapNodeManager manager = SurvivalMapNodeManager.getInstance(warId);
        if (manager == null) {
            LoggerService.debug("get getMapZonesNearByMapNode_log:" + warId + " is null, nodeId:" + nodeId);
        } else {
            List<SurvivalMapZone> zones = manager.getMapZone(nodeId);
            if (zones == null) {
                LoggerService.debug("get getMapZonesNearByMapNode_log:" + warId + " , nodeId:" + nodeId + " zone is null");
            } else {
                sets = getMapZonesNearByMapZone(zones, warId);
            }
        }
        return sets;
    }

    Set<SurvivalMapZone> getMapZonesNearByMapZone(List<SurvivalMapZone> zones, long warId) {
        Set<SurvivalMapZone> ret = new HashSet<SurvivalMapZone>();
        for (SurvivalMapZone zone : zones) {
            ret.add(zone);
            ret.addAll(getMapZonesNearByMapZone(zone, warId));
        }
        return ret;
    }


    Set<SurvivalMapZone> getMapZonesNearByMapZone(SurvivalMapZone zone, long warId) {
        Set<SurvivalMapZone> ret = new HashSet<SurvivalMapZone>();
        Map<Integer, SurvivalMapZone> zoneMap = SurvivalMapNodeManager.getInstance(warId).getZoneIdMap();
        for (SurvivalMapZone z : zoneMap.values()) {
            if (zone.getIndex() == z.getIndex()) {
                continue;
            }
            if (SurvivalMapZone.isAdjacent(zone, z)) {
                ret.add(z);
            }
        }
        return ret;
    }

    public List<SurvivalMapNode> findValidMapNodeInViewport(long nodeId, long warId) {
        List<SurvivalMapNode> nodes = new ArrayList<SurvivalMapNode>();
        SurvivalMapNodeManager man = SurvivalMapNodeManager.getInstance(warId);
        if (man == null) {
            LoggerService.error("man is null, {}", warId);
        }
        List<SurvivalMapZone> viewZones = man.getMapZone(nodeId);
        Set<SurvivalMapZone> zones = getMapZonesNearByMapZone(viewZones, warId);

        for (SurvivalMapZone zone : zones) {
            for (long id : zone.getNodes()) {
                SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeRead(id);
                nodes.add(node);
            }
        }
        return nodes;
    }

    public void changeUserViewport(long userId, long nodeId, long warId) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserWrite(userId);
        List<SurvivalMapZone> oldMapZone = SurvivalMapNodeManager.getInstance(warId).getMapZone(user.getViewportNodeId());
        for (SurvivalMapZone zone : oldMapZone) {
            zone.removeWatcher(userId);
        }
        user.setViewportNodeId(nodeId);
        List<SurvivalMapZone> newMapZone = SurvivalMapNodeManager.getInstance(warId).getMapZone(nodeId);
        for (SurvivalMapZone zone : newMapZone) {
            zone.addWatcher(userId);
        }
        user.update();
    }

    public void clearUserViewPort(long userId, long warId) {
        LoggerService.debug("lwUnSyncMapData clearuserviewport :" + userId + "  " + warId);
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserWrite(userId);
        List<SurvivalMapZone> zones = SurvivalMapNodeManager.getInstance(warId).getMapZone(user.getViewportNodeId());
        for (SurvivalMapZone zone : zones) {
            zone.removeWatcher(userId);
        }
        user.setViewportNodeId(-1);
        user.update();
    }

    public List<Long> findWatchersWithLine(Set<SurvivalMapZone> mapZones, long from, long to, long warId) {
        List<Long> userIds = new ArrayList<Long>();

        for (SurvivalMapZone zone : mapZones) {
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(watcherId);
                if (user == null) {
                    continue;
                }
                SurvivalWarNodeConfig nodeConfig = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(user.getViewportNodeId());
                if (nodeConfig == null) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                if (!nodeConfig.getZoneIds().contains(zone.getIndex())) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                List<SurvivalMapZone> zones = SurvivalMapNodeManager.getInstance(warId).getMapZone(user.getViewportNodeId());
                for (SurvivalMapZone z : zones) {
                    if (z.getIndex() == zone.getIndex() || SurvivalMapZone.isAdjacent(z, zone)) {
                        userIds.add(watcherId);
                    }
                }
            }
            for (Long watcherId : removeWatchers) {
                zone.removeWatcher(watcherId);
            }
        }
        return userIds;
    }

    public List<Long> findWatchersWithNode(SurvivalMapNode node) {
        Set<SurvivalMapZone> mapZones = this.getMapZonesNearByMapNode(node.getId(), node.getWarId());
        return findWatchersWithNode(mapZones, node);
    }

    public List<Long> findWatchersWithNode(Set<SurvivalMapZone> mapZones, SurvivalMapNode node) {
        List<Long> userIds = new ArrayList<Long>();

        for (SurvivalMapZone zone : mapZones) {
            List<Long> removeWatchers = new ArrayList<Long>();
            for (Long watcherId : zone.getWatchers()) {
                WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(watcherId);
                if (user == null) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                SurvivalWarNodeConfig nodeConfig = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(user.getViewportNodeId());
                if (nodeConfig == null) {
                    removeWatchers.add(watcherId);
                    continue;
                }
                List<SurvivalMapZone> zones = SurvivalMapNodeManager.getInstance(node.getWarId()).getMapZone(user.getViewportNodeId());
                for (SurvivalMapZone z : zones) {
                    if (z.getIndex() == zone.getIndex() || SurvivalMapZone.isAdjacent(z, zone)) {
                        userIds.add(watcherId);
                    }
                }
            }
            for (Long watcherId : removeWatchers) {
                zone.removeWatcher(watcherId);
            }
        }
        return userIds;
    }
    
    public void processLogin(long userId) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserWrite(userId);
        user.setViewportNodeId(-1);
        user.update();
        SurvivalBattleService.instance.unwatchAllBattle(userId);
    }
}
