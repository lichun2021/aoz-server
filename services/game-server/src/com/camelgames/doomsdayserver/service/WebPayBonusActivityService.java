package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPayBonusLog;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.tools.Time;

public class WebPayBonusActivityService {
    public static WebPayBonusActivityService instance;
    private GameStorageManager storageManager;

    public WebPayBonusActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public UserWebPayBonusLog getOrCreateLog(long userId, long activityId) {
        UserWebPayBonusLog log = ActivityService.instance.getUserActivityByActivityId(UserWebPayBonusLog.class, userId, activityId);
        if (log == null) {
            log = new UserWebPayBonusLog();
            log.setActivityId(activityId);
            log.setUserId(userId);
            log.setEnterTime(Time.nowLong());
            ActivityService.instance.create(log);
        }
        return log;
    }

}
