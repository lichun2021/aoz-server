package com.camelgames.valleywarserver.service;

import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAlliInfo;

public class ValleyAlliManager {

    public static ValleyAlliManager instance = new ValleyAlliManager();

    public void create(ValleyAlliInfo alli) {
        ValleyWarService.instance.getStorageManager().create(alli);
    }

    public void update(ValleyAlliInfo alli) {
        ValleyWarService.instance.getStorageManager().update(alli);
    }

    public ValleyAlliInfo findAlli(long alliId) {
        return ValleyWarService.instance.getStorageManager().get(ValleyAlliInfo.class, alliId);
    }

}
