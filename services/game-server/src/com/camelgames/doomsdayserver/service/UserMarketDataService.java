package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserMarketData;

public class UserMarketDataService {

    public static UserMarketDataService instance;

    protected GameStorageManager storageManager;

    public UserMarketDataService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public static UserMarketDataService getInstance() {
        return instance;
    }

    public void processLogin(UserInfo userInfo) {
        UserMarketData data = getMarketData(userInfo.getId());
        if (data == null) {
            create(userInfo);
        }
    }

    public void create(UserInfo userInfo) {
        UserMarketData data = new UserMarketData();
        data.setUserId(userInfo.getId());
        data.setCityLevel(0);
        data.setCreateTime(userInfo.getCreateTime());
        GameStorageManager.getInstance().create(data);
    }

    void update(UserMarketData data) {
        this.storageManager.update(data);
    }

    public UserMarketData getMarketData(long userId) {
        return this.storageManager.getCross(UserMarketData.class, userId);
    }

    public void setCityLevel(long userId, int cityLevel) {
        UserMarketData data = getMarketData(userId);
        if (data != null) {
            data.setCityLevel(cityLevel);
            update(data);
        }
    }

    public void setMoveCity(long userId) {
        UserMarketData data = getMarketData(userId);
        if (data != null) {
            data.setMoveCity(true);
            update(data);
        }
    }

    public void setChangeName(long userId) {
        UserMarketData data = getMarketData(userId);
        if (data != null) {
            data.setChangeName(true);
            update(data);
        }
    }

    public void setJoinAlliance(long userId) {
        UserMarketData data = getMarketData(userId);
        if (data != null) {
            data.setJoinAlliance(true);
            update(data);
        }
    }

    public void setTutorial10(long userId) {
        UserMarketData data = getMarketData(userId);
        if (data != null) {
            data.setTutorial10(true);
            update(data);
        }
    }

}
