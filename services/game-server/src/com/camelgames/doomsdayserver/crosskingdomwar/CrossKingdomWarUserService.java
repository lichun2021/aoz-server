package com.camelgames.doomsdayserver.crosskingdomwar;

import com.camelgames.doomsdayserver.GameStorageManager;

public class CrossKingdomWarUserService {

    public static CrossKingdomWarUserService instance;

    protected GameStorageManager storageManager;

    public CrossKingdomWarUserService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

}
