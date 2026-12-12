package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.OnlineReward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.tools.Time;

public class OnlineRewardService {

    public static OnlineRewardService instance;

    protected GameStorageManager storageManager;

    public OnlineRewardService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(OnlineReward onlineReward) {
        this.storageManager.create(onlineReward);
    }

    public void update(OnlineReward onlineReward) {
        this.storageManager.update(onlineReward);
    }

    public void delete(OnlineReward onlineReward) {
        this.storageManager.delete(onlineReward);
    }

    public OnlineReward findByUserId(long userId) {
        return this.storageManager.getCross(OnlineReward.class, userId);
    }

    public void processLogin(UserInfo user) {
        OnlineReward online = findByUserId(user.getId());

        long now = Time.nowLong();
        int signInDays = 0;

        if (online == null) {
            online = new OnlineReward();
            online.setUserId(user.getId());
            online.setSignInDays(signInDays);
            online.setSignInRewardTime(0);
            online.setLastRefreshTime(now);
            this.create(online);
        } else {
            // 签到次数最多累积7天，签到中断或连续签满7天，签到次数重新计算
            if (Time.isSameDay(now, online.getSignInRewardTime()))
                return;

            if (Time.isSameDay(now, online.getLastRefreshTime()))
                return;

            if (Time.isNextDay(now, online.getSignInRewardTime())) {
                signInDays = online.getSignInDays() % 7;
            } else {
                online.setSignInRewardTime(0);
            }
            online.setLastRefreshTime(now);
            online.setSignInDays(signInDays);
            this.update(online);
        }
    }

}
