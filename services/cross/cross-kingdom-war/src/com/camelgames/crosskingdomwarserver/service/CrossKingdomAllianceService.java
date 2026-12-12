package com.camelgames.crosskingdomwarserver.service;

import java.util.List;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;

public class CrossKingdomAllianceService {

    public static CrossKingdomAllianceService instance;

    protected GameStorageManager storageManager;

    public CrossKingdomAllianceService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public CrossKingdomAlliance findById(long allianceId) {
        return this.storageManager.get(CrossKingdomAlliance.class, allianceId);
    }

    public List<CrossKingdomAlliance> findAll() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().findAll(CrossKingdomAlliance.class);
    }

    public ViewAlliance toViewAlliance(long allianceId) {
        CrossKingdomAlliance alliance = findById(allianceId);
        if (alliance != null) {
            ViewAlliance view = new ViewAlliance();
            view.id = alliance.getId();
            view.serverId = alliance.getServerId();
            view.name = alliance.getName();
            view.shortName = alliance.getShortName();
            view.flag = alliance.getAllianceCustomFlagStr();
            view.power = alliance.getPower();
            view.rank = alliance.getPowerRank() + 1;
            view.memberCount = alliance.getMemberCount();
            view.betTotalMojo = 0;
            view.betMojo = 0;
            return view;
        }
        return null;
    }

    public long getAlliPower(long allianceId) {
        CrossKingdomAlliance alli = this.findById(allianceId);
        return alli == null ? 0l : alli.getPower();
    }

}