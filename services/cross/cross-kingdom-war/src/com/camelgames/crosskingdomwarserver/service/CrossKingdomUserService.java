package com.camelgames.crosskingdomwarserver.service;

import java.util.List;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomAlliance;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomUser;
import com.camelgames.messages.view.ViewUserSimple;

public class CrossKingdomUserService {

    public static CrossKingdomUserService instance;

    protected GameStorageManager storageManager;

    public CrossKingdomUserService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public CrossKingdomUser findById(long userId) {
        return this.storageManager.get(CrossKingdomUser.class, userId);
    }

    public List<CrossKingdomUser> findByAllianceId(long allianceId) {
        return this.storageManager.query(CrossKingdomUser.class, allianceId);
    }

    public List<CrossKingdomUser> findAll() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().findAll(CrossKingdomUser.class);
    }

    public ViewUserSimple toViewUserSimple(long userId) {
        CrossKingdomUser user = this.findById(userId);
        if (user != null) {
            ViewUserSimple view = new ViewUserSimple();
            view.id = user.getId();
            view.name = user.getName();
            view.language = user.getLanguage().id();
            view.icon = user.getSystemIcon();
            view.customIcon = user.getCustomIcon();
            view.serverId = user.getServerId();
            view.kingdomMemberGidSimple = user.getKingdomMemberGid();
            CrossKingdomAlliance alliance = CrossKingdomAllianceService.instance.findById(user.getAllianceId());
            if (alliance != null) {
                view.allianceId = alliance.getId();
                view.allianceFullName = alliance.getName();
                view.allianceShortName = alliance.getShortName();
                view.allianceFlag = alliance.getFlag();
            }
            view.iconBox = user.getIconBox();

            return view;
        }
        return null;
    }

}
