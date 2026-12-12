package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserBindGiftcard;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.tools.Time;

public class UserBindGiftcardService {
    public static UserBindGiftcardService instance;
    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public UserBindGiftcardService() {
        instance = this;
    }

    public void update(UserBindGiftcard card) {
        this.storageManager.getActivityDBTool().update(card);
    }
    
    public UserBindGiftcard findById(long userId) {
        List<UserBindGiftcard> list = this.storageManager.getActivityDBTool().findBy(UserBindGiftcard.class, "user_id",
                userId);
        if (list.size() > 0) {
            return list.get(0);
        }
        return null;
    }
    
    public boolean isGiftcardUser(UserInfo userInfo) {
        UserBindGiftcard card = findById(userInfo.getId());
        if (card == null) {
            return false;
        }
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userInfo.getId());
        return card.getDeviceId().equals(ext.getCurrentDeviceId());
    }
    
    public float getGiftcardBalance(long userId) {
        UserBindGiftcard card = findById(userId);
        if (card == null) {
            return 0;
        }
        return card.getBalance();
    }
    
    public UserBindGiftcard checkWeeklyRefresh(UserBindGiftcard card) {
        if (card.getBalance() > 0 && !Time.isSameWeekUsingMonday(card.getActiveTime() * Time.Second, Time.nowLong())) {
            card.setBalance(0);
            this.storageManager.getActivityDBTool().update(card);
        }
        return card;
    }
}
