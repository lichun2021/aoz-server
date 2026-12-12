package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.user.UserAnniversaryActivity;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;

public class AnniversaryService {
    
    public static AnniversaryService instance;
    private GameStorageManager storageManager;
    
    public AnniversaryService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public boolean update(EntryObject entry) {
        return storageManager.update(entry);
    }

    public boolean create(EntryObject entry) {
        return storageManager.create(entry);
    }
    
    public UserAnniversaryActivity findOrCreateUserAnniversaryActivity(long userId, long activityId) {
        List<UserAnniversaryActivity> entries = storageManager.query(UserAnniversaryActivity.class, userId);
        for (UserAnniversaryActivity entry : entries) {
            if (entry.getActivityId() == activityId) {
                if (!Time.isSameDay(entry.getLastPopTime(), Time.nowLong())) {
                    entry.setPopCount(0);
                    update(entry);
                }
                return entry;
            }
        }
        UserAnniversaryActivity entry = new UserAnniversaryActivity();
        entry.setUserId(userId);
        entry.setActivityId(activityId);
        entry.setEnterTime(Time.nowLong());
        entry.setEnterCityLevel(CityService.instance.getCityLevel(userId));
        entry.setLastPopTime(0);
        create(entry);
        return entry;
    }
}
