package com.camelgames.doomsdayserver.service;


import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.log.RallyLog;

public class RallyLoggerService {

    public static RallyLoggerService instance = new RallyLoggerService();

    public GameStorageManager getGameStorageManager() {
        return AccountExtService.instance.getStorageManager();
    }

    public void create(RallyLog log) {
        getGameStorageManager().create(log);
    }
}
