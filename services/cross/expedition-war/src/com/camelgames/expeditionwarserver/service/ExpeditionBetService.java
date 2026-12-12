package com.camelgames.expeditionwarserver.service;

import java.util.List;

import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarBet;
import com.google.common.collect.Lists;

public class ExpeditionBetService {

    public static ExpeditionBetService instance;

    protected GameStorageManager storageManager;

    public ExpeditionBetService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createBet(ExpeditionWarBet bet) {
        this.storageManager.create(bet);
    }

    public void updateBet(ExpeditionWarBet bet) {
        this.storageManager.update(bet);
    }

    public List<ExpeditionWarBet> findBets(long userId, long warId) {
        List<ExpeditionWarBet> list = Lists.newArrayList();
        List<ExpeditionWarBet> bets = this.storageManager.query(ExpeditionWarBet.class, userId);
        for (ExpeditionWarBet bet : bets) {
            if (bet.getWarId() == warId) {
                list.add(bet);
            }
        }
        return list;
    }

}
