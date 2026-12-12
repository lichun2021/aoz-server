package com.camelgames.valleywarserver.service;

import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyUserInfo;

public class ValleyUserManager {

    public static ValleyUserManager instance = new ValleyUserManager();

    public void create(ValleyUserInfo user) {
        ValleyWarService.instance.getStorageManager().create(user);
    }

    public void update(ValleyUserInfo user) {
        ValleyWarService.instance.getStorageManager().update(user);
    }

    public ValleyUserInfo findUser(long userId) {
        return ValleyWarService.instance.getStorageManager().get(ValleyUserInfo.class, userId);
    }

}
 