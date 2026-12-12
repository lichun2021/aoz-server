package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishHistoryAct;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf.FishConf;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.google.common.collect.Maps;

import java.util.Map;

public class CatchFishHistoryService {

    public static CatchFishHistoryService instance;
    private GameStorageManager storageManager;

    public CatchFishHistoryService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserCatchFishHistoryAct userCatchFishHistoryAct) {
        storageManager.create(userCatchFishHistoryAct);
    }

    public void delete(UserCatchFishHistoryAct userCatchFishHistoryAct) {
        storageManager.delete(userCatchFishHistoryAct);
    }

    public UserCatchFishHistoryAct getUserCatchFishHistoryAct(long userId) {
        return storageManager.getCross(UserCatchFishHistoryAct.class, userId);
    }

    public UserCatchFishHistoryAct getOrCreateUserCatchFishHistoryAct(long userId) {
        UserCatchFishHistoryAct userAct = getUserCatchFishHistoryAct(userId);
        if (userAct == null) {
            userAct = new UserCatchFishHistoryAct();
            userAct.setUserId(userId);
            create(userAct);
        }
        return userAct;
    }

    public void update(UserCatchFishHistoryAct userCatchFishHistoryAct) {
        storageManager.update(userCatchFishHistoryAct);
    }

    public Map<Integer, Integer> recordHistory(long userId, Map<Integer, Integer> fishIdMap, final Map<Integer, FishConf> fishConfMap) {
        UserCatchFishHistoryAct userHistoryAct = getOrCreateUserCatchFishHistoryAct(userId);
        if (userId <= 0 || fishIdMap == null || fishIdMap.isEmpty()) {
            return userHistoryAct.getFishCollectionMap();
        }
        if (fishConfMap == null || fishConfMap.isEmpty()) {
            return userHistoryAct.getFishCollectionMap();
        }
        Map<Integer, Integer> fishGidMap = Maps.newHashMap();
        fishIdMap.forEach((id, num) -> {
            FishConf fishConf = fishConfMap.get(id);
            if (fishConf != null) {
                fishGidMap.put(fishConf.getGid(), num);
            }
        });
        userHistoryAct.addFishMap(fishGidMap);
        update(userHistoryAct);
        return userHistoryAct.getFishCollectionMap();
    }
}
