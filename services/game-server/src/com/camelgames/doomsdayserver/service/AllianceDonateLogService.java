package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceDonateLog;
import com.camelgames.doomsdayserver.bean.AllianceInfo;

public class AllianceDonateLogService {

    public static AllianceDonateLogService instance;

    protected GameStorageManager storageManager;

    public AllianceDonateLogService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AllianceDonateLog allianceDonateLog) {
        this.storageManager.create(allianceDonateLog);
    }

    public void donate(long allianceId, long userId, int score) {
        AllianceDonateLog log = new AllianceDonateLog();
        log.setAllianceId(allianceId);
        log.setUserId(userId);
        log.setScore(score);

        this.create(log);
    }

}
