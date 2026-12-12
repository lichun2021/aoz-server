package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentPackActivity;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWebPaymentPack;
import com.google.common.collect.Lists;

import java.util.List;

public class WebPaymentPackActivityService {

    public static WebPaymentPackActivityService instance;
    private GameStorageManager storageManager;

    public WebPaymentPackActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public UserWebPaymentPackActivity getUserWebPaymentPackActivity(long userId, long activityId) {
        List<UserWebPaymentPackActivity> activities = getStorageManager().query(UserWebPaymentPackActivity.class, userId);
        for (UserWebPaymentPackActivity activity : activities) {
            if (activity.getActivityId() == activityId) {
                return activity;
            }
        }
        return null;
    }

    public UserWebPaymentPackActivity createUserWebPaymentPackActivity(long userId, long activityId) {
        UserWebPaymentPackActivity userActivity = new UserWebPaymentPackActivity();
        userActivity.setUserId(userId);
        userActivity.setActivityId(activityId);
        getStorageManager().create(userActivity);
        return userActivity;
    }

    public void updateUserWebPaymentPackActivity(UserWebPaymentPackActivity activity) {
        getStorageManager().update(activity);
    }

    public List<ViewWebPaymentPack> getUserViewWebPaymentPack(long userId, long activityId) {
        List<ViewWebPaymentPack> viewPack = Lists.newArrayList();
        UserWebPaymentPackActivity userActivity = getUserWebPaymentPackActivity(userId, activityId);
        if (userActivity != null) {
            userActivity.getBuyCount().forEach((k, v) -> {
                ViewWebPaymentPack view = new ViewWebPaymentPack();
                view.gid = k;
                view.buyCount = v;
                viewPack.add(view);
            });
        }
        return viewPack;
    }

}
