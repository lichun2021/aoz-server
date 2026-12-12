package com.camelgames.doomsdayserver.world;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class InvalidCityNodeManager {

    public final static InvalidCityNodeManager instance = new InvalidCityNodeManager();

    /**
     * key: userId
     * 
     * value: lastSyncTime
     */
    private Map<Long, Integer> userMap = new ConcurrentHashMap<Long, Integer>();
    
    private static final int TIMEOUT_SECOND = 2 * 3600;

    public static enum Status {
        Valid, Pending, Invalid
    }

    public Status getStatus(int cityLevel, long allianceId, int lastSyncTime) {
        if (allianceId > 0) {
            return Status.Valid;
        }
        if (cityLevel >= 2) {
            return Status.Valid;
        }
        return Time.nowInt() - lastSyncTime < TIMEOUT_SECOND ? Status.Pending : Status.Invalid;
    }

    public void updateUserInfo(long userId, int cityLevel, long allianceId, int lastSyncTime) {
        Status status = this.getStatus(cityLevel, allianceId, lastSyncTime);
        switch (status) {
        case Valid:
            userMap.remove(userId);
            break;
        case Pending:
        case Invalid:
            userMap.put(userId, lastSyncTime);
            break;
        }
    }

    /**
     * 检查需要移除的城市id操作
     */
    public synchronized void clearInvalidCity() {
        Set<Long> clearUserSets = new HashSet<Long>(); //需要从map中删除的用户id,这些用户id的城市节点要么已经被删除，要么
        Map<Long, Integer> updateMap = new HashMap<Long, Integer>();
        int removeNodeCount = 0;
        int timeNow = Time.nowInt();
        for (Entry<Long, Integer> entry: userMap.entrySet()) {
            long userId = entry.getKey();
            int lastSyncTime = entry.getValue();
            if (timeNow - lastSyncTime >= TIMEOUT_SECOND) {
                if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                    clearUserSets.add(userId);
                } else {
                    WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                    if (user == null) {
                        clearUserSets.add(userId);
                    } else {
                        if (!MapNodeManager.getInstance().isCityNode(userId, user.getCityNodeId())) {
                            clearUserSets.add(userId); //说明已经被清除过了，可以直接处理掉
                        } else {
                            Status status = this.getStatus(user.getCityLevel(), user.getAllianceId(), user.getLastSyncTime());
                            switch (status) {
                            case Valid:
                                clearUserSets.add(userId);
                                break;
                            case Pending:
                                updateMap.put(userId, user.getLastSyncTime());
                                break;
                            case Invalid:
                                MapNode node = MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
                                if (node.isCity() && node.getUserId() == userId) {
                                    node.delete();
                                    LoggerService.debug("clear inactive user " + userId + " node " + user.getCityNodeId());
                                    removeNodeCount++;
                                }
                                break;
                            }
                        }
                    }
                }
            }
            if (removeNodeCount >= 1000) {
                break;
            }
        }

        for (long userId : clearUserSets) {
            userMap.remove(userId);
        }

        for (Entry<Long, Integer> entry : updateMap.entrySet()) {
            userMap.put(entry.getKey(), entry.getValue());
        }

        LoggerService.debug("InvalidCityNodeManager, clear {} user ids, update {} user ids, remain {} user ids, remove {} cityNode ", clearUserSets.size(),
                updateMap.size(), userMap.size(), removeNodeCount);

    }

}
