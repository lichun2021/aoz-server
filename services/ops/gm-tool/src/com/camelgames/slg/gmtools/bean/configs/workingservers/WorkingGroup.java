package com.camelgames.slg.gmtools.bean.configs.workingservers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.tools.JsonUtils;

public class WorkingGroup {
    List<GameServer> gameServers = new ArrayList<GameServer>();
    List<AllianceWarServer> allianceWarServers = new ArrayList<AllianceWarServer>();
    List<PublicServerBase> championServers = new ArrayList<PublicServerBase>();
    List<PublicServerBase> kingdomwarServers = new ArrayList<PublicServerBase>();
    List<PublicServerBase> legendServers = new ArrayList<PublicServerBase>();
    List<Zone> zones = new ArrayList<Zone>();
    List<TimeZoneGroup> timeZones = new ArrayList<TimeZoneGroup>();
    ActivityServer activityServer;
    PaymentServer paymentServer;
    SsoServer ssoServer;
    IconServer iconServer;
    List<Channel> channels = new ArrayList<Channel>();
    int groupId;
    String name;

    Map data;

    public List<GameServer> getGameServers() {
        return gameServers;
    }

    public void setGameServers(List<GameServer> gameServers) {
        this.gameServers = gameServers;
    }

    public List<Zone> getZones() {
        return zones;
    }

    public void setZones(List<Zone> zones) {
        this.zones = zones;
    }

    public ActivityServer getActivityServer() {
        return activityServer;
    }

    public void setActivityServer(ActivityServer activityServer) {
        this.activityServer = activityServer;
    }

    public PaymentServer getPaymentServer() {
        return paymentServer;
    }

    public void setPaymentServer(PaymentServer paymentServer) {
        this.paymentServer = paymentServer;
    }

    public SsoServer getSsoServer() {
        return ssoServer;
    }

    public void setSsoServer(SsoServer ssoServer) {
        this.ssoServer = ssoServer;
    }

    public IconServer getIconServer() {
        return iconServer;
    }

    public void setIconServer(IconServer iconServer) {
        this.iconServer = iconServer;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map getData() {
        return data;
    }

    public void setData(Map data) {
        this.data = data;
    }

    public List<Channel> getChannels() {
        return channels;
    }

    public void setChannels(List<Channel> channels) {
        this.channels = channels;
    }

    public List<AllianceWarServer> getAllianceWarServers() {
        return allianceWarServers;
    }

    public void setAllianceWarServers(List<AllianceWarServer> allianceWarServers) {
        this.allianceWarServers = allianceWarServers;
    }

    public List<PublicServerBase> getChampionServers() {
        return championServers;
    }

    public void setChampionServers(List<PublicServerBase> championServers) {
        this.championServers = championServers;
    }

    public List<PublicServerBase> getLegendServers() {
        return legendServers;
    }

    public void setLegendServers(List<PublicServerBase> legendServers) {
        this.legendServers = legendServers;
    }

    public Map getSimpleView() {
        Map simpleData = JsonUtils.fromStringToMap(JsonUtils.toString(data));
        List<Map> gameServerData = (List<Map>) simpleData.get(WorkingGroupConfigKeyConstants.gameServers);
        for (int i = 0; i < gameServerData.size(); i++) {
            Map gameServerDataItem = gameServerData.get(i);
            int gameServerType = gameServerDataItem.get("type") != null ? (Integer) gameServerDataItem.get("type") : 0;
            if (!Constants.isShowServer(gameServerType)) {
                gameServerData.remove(i);
                i--;
            }
        }
        for (Map gameServerDataItem : gameServerData) {
            gameServerDataItem.remove(WorkingGroupConfigKeyConstants.dataDbUser);
            gameServerDataItem.remove(WorkingGroupConfigKeyConstants.dataDbUrl);
            gameServerDataItem.remove(WorkingGroupConfigKeyConstants.dataDbPassword);
            gameServerDataItem.remove(WorkingGroupConfigKeyConstants.logDbUrl);
            gameServerDataItem.remove(WorkingGroupConfigKeyConstants.logDbUser);
            gameServerDataItem.remove(WorkingGroupConfigKeyConstants.logDbPassword);
        }
        Map paymentServerData = (Map) simpleData.get(WorkingGroupConfigKeyConstants.paymentServer);
        paymentServerData.remove(WorkingGroupConfigKeyConstants.dataDbUser);
        paymentServerData.remove(WorkingGroupConfigKeyConstants.dataDbUrl);
        paymentServerData.remove(WorkingGroupConfigKeyConstants.dataDbPassword);

        Map activityServerData = (Map) simpleData.get(WorkingGroupConfigKeyConstants.activityServer);
        activityServerData.remove(WorkingGroupConfigKeyConstants.dataDbUser);
        activityServerData.remove(WorkingGroupConfigKeyConstants.dataDbUrl);
        activityServerData.remove(WorkingGroupConfigKeyConstants.dataDbPassword);

        Map ssoServerData = (Map) simpleData.get(WorkingGroupConfigKeyConstants.ssoServer);
        ssoServerData.remove(WorkingGroupConfigKeyConstants.dataDbUser);
        ssoServerData.remove(WorkingGroupConfigKeyConstants.dataDbUrl);
        ssoServerData.remove(WorkingGroupConfigKeyConstants.dataDbPassword);

        Map iconServerData = (Map) simpleData.get(WorkingGroupConfigKeyConstants.iconServer);
        if (iconServerData != null) {
            iconServerData.remove(WorkingGroupConfigKeyConstants.dataDbUser);
            iconServerData.remove(WorkingGroupConfigKeyConstants.dataDbUrl);
            iconServerData.remove(WorkingGroupConfigKeyConstants.dataDbPassword);
        }

        List<Map> alliancewarServerData = (List<Map>) simpleData.get(WorkingGroupConfigKeyConstants.alliancewarServers);
        if (alliancewarServerData != null) {
            for (Map alliancewarDataItem : alliancewarServerData) {
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbUser);
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbUrl);
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbPassword);
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.logDbUrl);
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.logDbUser);
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.logDbPassword);
            }
        }

        List<Map> championServerData = (List<Map>) simpleData.get(WorkingGroupConfigKeyConstants.championServers);
        if (championServerData != null) {
            for (Map alliancewarDataItem : championServerData) {
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbUser);
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbUrl);
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbPassword);
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.logDbUrl);
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.logDbUser);
                alliancewarDataItem.remove(WorkingGroupConfigKeyConstants.logDbPassword);
            }
        }

        List<Map> kingdomwarServerData = (List<Map>) simpleData.get(WorkingGroupConfigKeyConstants.kingdomwarServers);
        if (kingdomwarServerData != null) {
            for (Map kingdomwarDataItem : kingdomwarServerData) {
                kingdomwarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbUser);
                kingdomwarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbUrl);
                kingdomwarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbPassword);
                kingdomwarDataItem.remove(WorkingGroupConfigKeyConstants.logDbUrl);
                kingdomwarDataItem.remove(WorkingGroupConfigKeyConstants.logDbUser);
                kingdomwarDataItem.remove(WorkingGroupConfigKeyConstants.logDbPassword);
            }
        }
        
        List<Map> legendwarServerData = (List<Map>) simpleData.get(WorkingGroupConfigKeyConstants.legend_war_servers);
        if (legendwarServerData != null) {
            for (Map legendwarDataItem : legendwarServerData) {
                legendwarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbUser);
                legendwarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbUrl);
                legendwarDataItem.remove(WorkingGroupConfigKeyConstants.dataDbPassword);
                legendwarDataItem.remove(WorkingGroupConfigKeyConstants.logDbUrl);
                legendwarDataItem.remove(WorkingGroupConfigKeyConstants.logDbUser);
                legendwarDataItem.remove(WorkingGroupConfigKeyConstants.logDbPassword);
            }
        }
        return simpleData;
    }

    public static WorkingGroup fromMap(Map data) {
        WorkingGroup workingGroup = new WorkingGroup();
        int groupId = (Integer) data.get(WorkingGroupConfigKeyConstants.groupId);
        String name = (String) data.get(WorkingGroupConfigKeyConstants.name);
        workingGroup.groupId = groupId;
        workingGroup.name = name;

        List<Map> zoneData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.zones);
        for (Map zoneDataItem : zoneData) {
            Zone zone = Zone.fromMap(zoneDataItem);
            workingGroup.zones.add(zone);
        }

        List<Map> gameServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.gameServers);
        for (Map serverDataItem : gameServerData) {
            GameServer server = GameServer.fromMap(serverDataItem);
            if (Constants.isShowServer(server.getGameServerType())) {
                workingGroup.gameServers.add(server);
            }
        }
        List<Map> channelData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.channels);
        for (Map channelDataItem : channelData) {
            Channel channel = Channel.fromMap(channelDataItem);
            workingGroup.channels.add(channel);
        }

        Map paymentServerData = (Map) data.get(WorkingGroupConfigKeyConstants.paymentServer);
        PaymentServer paymentServer = PaymentServer.fromMap(paymentServerData);
        workingGroup.paymentServer = paymentServer;

        Map activityServerData = (Map) data.get(WorkingGroupConfigKeyConstants.activityServer);
        ActivityServer activityServer = ActivityServer.fromMap(activityServerData);
        workingGroup.activityServer = activityServer;

        Map ssoServerData = (Map) data.get(WorkingGroupConfigKeyConstants.ssoServer);
        SsoServer ssoServer = SsoServer.fromMap(ssoServerData);
        workingGroup.ssoServer = ssoServer;
        workingGroup.data = data;

        Map iconServerData = (Map) data.get(WorkingGroupConfigKeyConstants.iconServer);
        if (iconServerData != null) {
            IconServer iconServer = IconServer.fromMap(iconServerData);
            workingGroup.iconServer = iconServer;
        }

        List<Map> alliancewarServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.alliancewarServers);
        if (alliancewarServerData != null) {
            for (Map serverDataItem : alliancewarServerData) {
                AllianceWarServer server = AllianceWarServer.fromMap(serverDataItem);
                workingGroup.allianceWarServers.add(server);
            }
        }

        List<Map> championServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.championServers);
        if (championServerData != null) {
            for (Map serverDataItem : championServerData) {
                PublicServerBase server = PublicServerBase.fromMap(serverDataItem);
                workingGroup.championServers.add(server);
            }
        }

        List<Map> kingdomwarServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.kingdomwarServers);
        if (kingdomwarServerData != null) {
            for (Map serverDataItem : kingdomwarServerData) {
                PublicServerBase server = PublicServerBase.fromMap(serverDataItem);
                workingGroup.kingdomwarServers.add(server);
            }
        }
        
        List<Map> legendwarServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.legend_war_servers);
        if (legendwarServerData != null) {
            for (Map serverDataItem : legendwarServerData) {
                PublicServerBase server = PublicServerBase.fromMap(serverDataItem);
                workingGroup.legendServers.add(server);
            }
        }
        if (data.containsKey(WorkingGroupConfigKeyConstants.timeZone)) {
            List<Map> timeZoneData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.timeZone);
            for (Map zoneDataItem : timeZoneData) {
                TimeZoneGroup timeZone = TimeZoneGroup.fromMap(zoneDataItem);
                workingGroup.timeZones.add(timeZone);
            }
        }

        return workingGroup;
    }

    public List<PublicServerBase> getKingdomwarServers() {
        return kingdomwarServers;
    }

    public void setKingdomwarServers(List<PublicServerBase> kingdomwarServers) {
        this.kingdomwarServers = kingdomwarServers;
    }

}
