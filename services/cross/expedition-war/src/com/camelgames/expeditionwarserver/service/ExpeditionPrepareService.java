package com.camelgames.expeditionwarserver.service;

import com.camelgames.expeditionwarserver.GameStorageManager;

public class ExpeditionPrepareService {
    public static ExpeditionPrepareService instance;

    public GameStorageManager storageManager;

    public ExpeditionPrepareService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

}
