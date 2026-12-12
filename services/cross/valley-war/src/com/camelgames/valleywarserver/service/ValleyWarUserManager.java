package com.camelgames.valleywarserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUser;


public class ValleyWarUserManager {

    public static ValleyWarUserManager instance = new ValleyWarUserManager();

    public void create(ValleyWarUser warUser) {
        ValleyWarService.instance.getStorageManager().create(warUser);
    }

    public void update(ValleyWarUser warUser) {
        ValleyWarService.instance.getStorageManager().update(warUser);
    }

    public ValleyWarUser findUser(long userId, long warId) {
        List<ValleyWarUser> list = ValleyWarService.instance.getStorageManager().query(ValleyWarUser.class, userId);
        for (ValleyWarUser l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        return null;
    }

}
