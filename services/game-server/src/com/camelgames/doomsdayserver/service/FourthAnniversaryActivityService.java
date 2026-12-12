package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserFourthAnniversaryAct;
import com.camelgames.tools.Time;

import java.util.List;

public class FourthAnniversaryActivityService {

    public static FourthAnniversaryActivityService instance;
    private GameStorageManager storageManager;

    public FourthAnniversaryActivityService() {
        instance = this;
    }

    public void processLogin(UserInfo user) {

    }

    public void onBootstrap() {

    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserFourthAnniversaryAct userFourthAnniversaryAct) {
        this.storageManager.create(userFourthAnniversaryAct);
    }

    public void delete(UserFourthAnniversaryAct userFourthAnniversaryAct) {
        this.storageManager.delete(userFourthAnniversaryAct);
    }

    public UserFourthAnniversaryAct getUserForthAnniversaryAct(long userId, long aid) {
        List<UserFourthAnniversaryAct> objectList = this.storageManager.query(UserFourthAnniversaryAct.class, userId);
        for (UserFourthAnniversaryAct userAct : objectList) {
            if (userAct.getActivityId() == aid) {
                return userAct;
            }
        }
        return null;
    }

    public UserFourthAnniversaryAct getOrCreateUserForthAnniversaryAct(long userId, long aid) {
        UserFourthAnniversaryAct userAct = getUserForthAnniversaryAct(userId, aid);
        if (userAct == null) {
            userAct = new UserFourthAnniversaryAct();
            userAct.setUserId(userId);
            userAct.setActivityId(aid);
            userAct.setEnterTime(Time.nowLong());
            create(userAct);
        }
        return userAct;
    }

    public void update(UserFourthAnniversaryAct userFourthAnniversaryAct) {
        this.storageManager.update(userFourthAnniversaryAct);
    }

}
