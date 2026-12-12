package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryBpAct;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryBpConf;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryBpActivityManager;
import com.camelgames.tools.Time;

import java.util.List;

public class FifthAnniversaryBpActivityService {

    public static FifthAnniversaryBpActivityService instance;
    public static FifthAnniversaryBpActivityService getInstance() { return instance; }
    private GameStorageManager storageManager;

    public FifthAnniversaryBpActivityService() { instance = this; }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void processLogin(UserInfo user) {
        FifthAnniversaryBpConf conf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserFifthAnniversaryBpAct userActivity = getUserFifthAnniversaryBpAct(user.getId(), conf);
            refreshBpActivity(userActivity, conf);
        }
    }

    private UserFifthAnniversaryBpAct refreshBpActivity(UserFifthAnniversaryBpAct act, FifthAnniversaryBpConf conf) {
        long now = Time.nowLong();
        if (!Time.isSameDay(act.getLastLoginTime(), now) && act.getCurrentDay() < conf.getMaxRewardDay()) {
            act.setCurrentDay(act.getCurrentDay() + 1);
            act.setLastLoginTime(now);
            act.getBpState().put(act.getCurrentDay(), GameEnums.ActivityTaskStatus.finished.id());
            if (act.isUnlockPayment()) {
                act.getPaymentBpState().put(act.getCurrentDay(), GameEnums.ActivityTaskStatus.finished.id());
            }
        }
        updateUserFifthAnniversaryBpAct(act);
        return act;
    }

    private UserFifthAnniversaryBpAct queryUserFifthAnniversaryBpAct(long userId, long activityId) {
        List<UserFifthAnniversaryBpAct> userFifthAnniversaryBpActList = this.storageManager.query(UserFifthAnniversaryBpAct.class, userId);
        for (UserFifthAnniversaryBpAct userFifthAnniversaryBpAct : userFifthAnniversaryBpActList) {
            if (userFifthAnniversaryBpAct.getActivityId() == activityId) {
                return userFifthAnniversaryBpAct;
            }
        }
        return null;
    }
    public void createUserFifthAnniversaryBpAct(UserFifthAnniversaryBpAct userFifthAnniversaryBpAct) {
        this.storageManager.create(userFifthAnniversaryBpAct);
    }

    public void updateUserFifthAnniversaryBpAct(UserFifthAnniversaryBpAct userFifthAnniversaryBpAct) {
        this.storageManager.update(userFifthAnniversaryBpAct);
    }

    public UserFifthAnniversaryBpAct getUserFifthAnniversaryBpAct(long userId, FifthAnniversaryBpConf conf) {
        UserFifthAnniversaryBpAct userFifthAnniversaryBpAct = queryUserFifthAnniversaryBpAct(userId, conf.id());
        if (userFifthAnniversaryBpAct == null) {
            userFifthAnniversaryBpAct = new UserFifthAnniversaryBpAct();
            userFifthAnniversaryBpAct.setUserId(userId);
            userFifthAnniversaryBpAct.setUnlockPayment(false);
            userFifthAnniversaryBpAct.setRefund(false);
            userFifthAnniversaryBpAct.setActivityId(conf.id());
            userFifthAnniversaryBpAct.setCurrentDay(1);
            userFifthAnniversaryBpAct.setLastLoginTime(Time.nowLong());
            userFifthAnniversaryBpAct.getBpState().put(1, GameEnums.ActivityTaskStatus.finished.id());
            createUserFifthAnniversaryBpAct(userFifthAnniversaryBpAct);
        }
        return refreshBpActivity(userFifthAnniversaryBpAct, conf);
    }

    public void processPayment(long userId) {
        FifthAnniversaryBpConf conf = FifthAnniversaryBpActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserFifthAnniversaryBpAct userFifthAnniversaryBpAct = getUserFifthAnniversaryBpAct(userId, conf);
            userFifthAnniversaryBpAct.unlockPayment();
            updateUserFifthAnniversaryBpAct(userFifthAnniversaryBpAct);
        }
    }

}
