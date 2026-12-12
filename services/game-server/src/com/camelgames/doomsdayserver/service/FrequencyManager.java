package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 操作频繁检查
 */
public class FrequencyManager {

    private static ConcurrentHashMap<String, Long> lastTimeMap = new ConcurrentHashMap<String, Long>();
    private static ConcurrentHashMap<String, Long> lastTerritoryTimeMap = new ConcurrentHashMap<>();

    public static synchronized void checkFreq(String op, long userId) {
        checkFreq(op, userId, false);
    }

    public static synchronized void checkFreq(String op, long userId, boolean checkTerritory) {
        if (checkTerritory) {
            if (lastTerritoryTimeMap.containsKey(op)) {
                Assertion.isTrue(Time.nowLong() - lastTerritoryTimeMap.get(op) >= Time.Second, RPCErrorType.ErrorFrequentOperation, "user %d op %s too frequency", userId, op);
            }
            lastTerritoryTimeMap.put(op, Time.nowLong());
        } else {
            if (lastTimeMap.containsKey(op)) {
                Assertion.isTrue(Time.nowLong() - lastTimeMap.get(op) >= Time.Second * 3, RPCErrorType.ErrorFrequentOperation, "user %d op %s too frequency", userId, op);
            }
            lastTimeMap.put(op, Time.nowLong());
        }
    }

    public static synchronized void checkFreq(long nodeId, int gid, long userId) {
        boolean checkTerritory = MapNode.isAllianceNode(gid) && ValveManager.instance.isCheckAllianceTerritory();
        Rect rect = WorldMapManager.instance.getRectInt(gid, 0, nodeId);
        if (checkTerritory) {
            rect = TerritoryManager.instance.getTerritoryRect(gid, nodeId);
        }
        Assertion.isFalse(rect.left < 0 || rect.right > WorldMapManager.instance.getMapWidth() || rect.top < 0 || rect.bottom > WorldMapManager.instance.getMapHeight(), RPCErrorType.ErrorDataError,
                "user {} create node {} gid {} invalid", userId, nodeId, gid);
        Set<Long> nodeIds = Sets.newHashSet();
        for (int x = (int) rect.left; x < rect.right; x++) {
            for (int y = (int) rect.top; y < rect.bottom; y++) {
                int x1 = Math.min(x, WorldMapManager.instance.getMapWidth() - 1);
                int y1 = Math.min(y, WorldMapManager.instance.getMapHeight() - 1);
                nodeIds.add(MapNode.toId(x1, y1));
            }
        }
        for (long id : nodeIds) {
            checkFreq("MoveCity" + id, userId, checkTerritory);
        }
    }
}
