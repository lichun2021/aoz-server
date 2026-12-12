package com.camelgames.doomsdayserver.survivalwar;

import com.camelgames.doomsdayserver.GameStorageManager;

public class SurvivalService {

    public static SurvivalService instance = new SurvivalService();

    protected GameStorageManager storageManager;

    public SurvivalService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }


}
