package com.camelgames.robot.player;

import com.camelgames.GameEnum;
import com.camelgames.doomsdayserver.messagepack.messages.CommonResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCreate;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDelete;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUpdate;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.robot.util.LogTool;
import com.camelgames.robot.util.PlayerStrategy;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class PlayerInfo implements UserData {

    public static enum SCENE implements GameEnum {
        LOCAL(0),
        STWAR(1),
        ;

        private int id;
        SCENE(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    private PlayerActor actor;
    private PlayerStrategy strategy;
    private PlayerTcp tcp;
//    private final PlayerAlliWar alliWar;
    private ViewUser all;
    private Map<Long, ViewBuilding> buildingMap = Maps.newHashMap();
    private Map<Long, ViewTroop> troopMap = Maps.newHashMap();
    private Map<Long, ActivityExhibitionItem> actMap = Maps.newHashMap();

    public PlayerInfo(PlayerActor actor, PlayerStrategy strategy) {
        this.actor = actor;
        this.strategy = strategy;
        this.tcp = new PlayerTcp(this);
    }

    public PlayerStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(PlayerStrategy strategy) {
        this.strategy = strategy;
    }

    public PlayerTcp getTcp() {
        return tcp;
    }

    public PlayerActor getActor() {
        return actor;
    }

    public void log(String format, Object... objs) {
        LogTool.log(this.actor.getContext(), format, objs);
    }

    public long getId() {
        return strategy.playerId;
    }

    public int getServerId() {
        return all.realServerId;
    }

    public void updateCommonResponse(CommonResponseMessage commonResponse, boolean login) {
        if (login) {
            this.all = commonResponse.all;

            this.buildingMap.clear();
            this.troopMap.clear();
            this.actMap.clear();

            this.syncBuildings(all.buildings);
            this.syncTroops(all.troops);
            this.syncAct(all.actExItems);
//            this.alliWar.updateWar(all.crossWars, login);
        } else {
            ViewCreate create = commonResponse.create;
            if (create != null) {
                this.syncBuildings(create.buildings);
                this.syncTroops(create.troops);
                this.syncAct(create.actExItems);
//                this.alliWar.updateWar(create.crossWars, login);
            }

            ViewUpdate update = commonResponse.update;
            if (update != null) {
                this.syncBuildings(update.buildings);
                this.syncTroops(update.troops);
                this.syncAct(update.actExItems);
//                this.alliWar.updateWar(update.crossWars, login);

                this.all.mojo = update.mojo != null ? update.mojo : this.all.mojo;

                this.all.x = update.x != null ? update.x : this.all.x;
                this.all.y = update.y != null ? update.y : this.all.y;

                this.all.realServerId = update.realServerId != null ? update.realServerId : this.all.realServerId;
                this.all.realX = update.realX != null ? update.realX : this.all.realX;
                this.all.realY = update.realY != null ? update.realY : this.all.realY;

                this.all.inAlliBattle = update.inAlliBattle != null ? update.inAlliBattle : this.all.inAlliBattle;

                if (update.userInfo != null) {
                    this.all.userInfo.serverId = update.userInfo.serverId != null ? update.userInfo.serverId : this.all.userInfo.serverId;

                    this.all.userInfo.level = update.userInfo.level != null ? update.userInfo.level : this.all.userInfo.level;
                    this.all.userInfo.name = update.userInfo.name != null ? update.userInfo.name : this.all.userInfo.name;
                    this.all.userInfo.allianceId = update.userInfo.allianceId != null ? update.userInfo.allianceId : this.all.userInfo.allianceId;
                    this.all.userInfo.allianceRank = update.userInfo.allianceRank != null ? update.userInfo.allianceRank : this.all.userInfo.allianceRank;
                    this.all.userInfo.allianceFullName = update.userInfo.allianceFullName != null ? update.userInfo.allianceFullName : this.all.userInfo.allianceFullName;
                    this.all.userInfo.allianceShortName = update.userInfo.allianceShortName != null ? update.userInfo.allianceShortName : this.all.userInfo.allianceShortName;

                    this.all.userInfo.joinLegendWar = update.userInfo.joinLegendWar != null ? update.userInfo.joinLegendWar : this.all.userInfo.joinLegendWar;
                    this.all.userInfo.joinExpeditionWar = update.userInfo.joinExpeditionWar != null ? update.userInfo.joinExpeditionWar : this.all.userInfo.joinExpeditionWar;
                    this.all.userInfo.joinRoyalWar = update.userInfo.joinRoyalWar != null ? update.userInfo.joinRoyalWar : this.all.userInfo.joinRoyalWar;
                    this.all.userInfo.flyToSTWarServer = update.userInfo.flyToSTWarServer != null ? update.userInfo.flyToSTWarServer : this.all.userInfo.flyToSTWarServer;
                }
            }

            ViewDelete delete = commonResponse.delete;
            if (delete != null) {
                if (delete.buildings != null) {
                    delete.buildings.forEach(l -> this.buildingMap.remove(l));
                }

                if (delete.troops != null) {
                    delete.troops.forEach(l -> this.troopMap.remove(l));
                }

                if (delete.actExhibition != null) {
                    delete.actExhibition.forEach(l -> this.actMap.remove(l));
                }
//                this.alliWar.deleteWar(delete.crossWars);
            }
        }
    }

    private void syncBuildings(List<ViewBuilding> list) {
        if (list == null) {
            return;
        }
        list.forEach(l -> this.buildingMap.put(l.id, l));
    }

    private void syncTroops(List<ViewTroop> list) {
        if (list == null) {
            return;
        }
        list.forEach(l -> {
            // 这里把timeleft改为剩余的时间戳
            l.timeleft = Time.nowInt() + l.timeleft;
            this.troopMap.put(l.id, l);
        });
    }

    private void syncAct(List<ActivityExhibitionItem> list) {
        if (list == null) {
            return;
        }
        list.forEach(l -> this.actMap.put(l.id, l));
    }

    public int getMojo() {
        return this.all.mojo;
    }
}
