package com.camelgames.expeditionwarserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarSuit;
import com.camelgames.expeditionwarserver.GameStorageManager;

public class ExpeditionSuitService {

    public static ExpeditionSuitService instance = new ExpeditionSuitService();

    public GameStorageManager getStorageManager() {
        return ExpeditionService.instance.getStorageManager();
    }

    public void createSuit(ExpeditionWarSuit suit) {
        getStorageManager().create(suit);
    }

    public void updateSuit(ExpeditionWarSuit suit) {
        getStorageManager().update(suit);
    }

    public List<ExpeditionWarSuit> findSuit(long seasonIdx) {
        return getStorageManager().query(ExpeditionWarSuit.class, seasonIdx);
    }

}
