package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserMergeChangeName;

public class UserMergeChangeNameService {
    public static UserMergeChangeNameService instance;
    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public UserMergeChangeNameService() {
        instance = this;
    }

    public void processLogin(UserInfo user) {
        UserMergeChangeName entry = findById(user.getId());
        if (entry != null) {
            LoggerService.debug("UserMergeChangeNameService processLogin send mail userId {} oldName [{}] newName [{}]",
                    user.getId(), entry.getOldName(), entry.getNewName());
            Mails.sendSystemChangeNameMail(user.getId(), entry.getOldName(), entry.getNewName());
            this.storageManager.delete(entry);
        }
    }

    public UserMergeChangeName findById(long userId) {
        return this.storageManager.getCross(UserMergeChangeName.class, userId);
    }
}
