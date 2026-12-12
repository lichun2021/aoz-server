package com.camelgames.doomsdayserver.merge.bean.workingservers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WorkingGroup {
    public  List<GameServer> gameServers = new ArrayList<GameServer>(); 
    public SsoServer ssoServer;
    public List<ServerBase> allianceWarServers = new ArrayList<ServerBase>();
    public List<ServerBase> championServers = new ArrayList<ServerBase>();
    public List<ServerBase> kingdomwarServers = new ArrayList<ServerBase>();
    public List<ServerBase> legendServers = new ArrayList<ServerBase>();   
    public List<ServerBase> survialwarServers = new ArrayList<ServerBase>(); 
    public  ServerBase activityServer;
    public ServerBase paymentServer;
    public ServerBase iconServer;
    public  int groupId;
    public String name;

    public List<GameServer> getGameServers() {
        return gameServers;
    }

    public void setGameServers(List<GameServer> gameServers) {
        this.gameServers = gameServers;
    }

   

    public SsoServer getSsoServer() {
        return ssoServer;
    }

    public void setSsoServer(SsoServer ssoServer) {
        this.ssoServer = ssoServer;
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

 
    public static WorkingGroup fromMap(Map data) {
    	 if(data.containsKey(WorkingGroupConfigKeyConstants.alliancewarServersV2)) {
             return fromMapV2(data);
         }else {
        WorkingGroup workingGroup = new WorkingGroup();
        int groupId = (Integer) data.get(WorkingGroupConfigKeyConstants.groupId);
        String name = (String) data.get(WorkingGroupConfigKeyConstants.name);
        workingGroup.groupId = groupId;
        workingGroup.name = name;


        List<Map> gameServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.gameServers);
        for (Map serverDataItem : gameServerData) {
            GameServer server = GameServer.fromMap(serverDataItem);          
                workingGroup.gameServers.add(server);        
        }
      

        Map ssoServerData = (Map) data.get(WorkingGroupConfigKeyConstants.ssoServer);
        SsoServer ssoServer = SsoServer.fromMap(ssoServerData);
        workingGroup.ssoServer = ssoServer;     
        
        
        Map paymentServerData = (Map) data.get(WorkingGroupConfigKeyConstants.paymentServer);
        ServerBase paymentServer = ServerBase.fromMap(paymentServerData);
        workingGroup.paymentServer = paymentServer;

        Map activityServerData = (Map) data.get(WorkingGroupConfigKeyConstants.activityServer);
        ServerBase activityServer = ServerBase.fromMap(activityServerData);
        workingGroup.activityServer = activityServer;

      

        Map iconServerData = (Map) data.get(WorkingGroupConfigKeyConstants.iconServer);
        if (iconServerData != null) {
            ServerBase iconServer = ServerBase.fromMap(iconServerData);
            workingGroup.iconServer = iconServer;
        }

        List<Map> alliancewarServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.alliancewarServers);
        if (alliancewarServerData != null) {
            for (Map serverDataItem : alliancewarServerData) {
                ServerBase server = ServerBase.fromMap(serverDataItem);
                workingGroup.allianceWarServers.add(server);
            }
        }

                List<Map> championServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.championServers);
            if (championServerData != null) {
            	for (Map serverDataItem : championServerData) {
                    ServerBase server = ServerBase.fromMap(serverDataItem);
                    workingGroup.championServers.add(server);
                }             
            }

        List<Map> kingdomwarServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.kingdomwarServers);
        if (kingdomwarServerData != null) {
            for (Map serverDataItem : kingdomwarServerData) {
                ServerBase server = ServerBase.fromMap(serverDataItem);
                workingGroup.kingdomwarServers.add(server);
            }
        }
        
                List<Map> legendwarServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.legend_war_servers);
                if (legendwarServerData != null) {
                    for (Map serverDataItem : legendwarServerData) {
                        ServerBase server = ServerBase.fromMap(serverDataItem);
                        workingGroup.legendServers.add(server);
                    }
                }
        return workingGroup;
         }
    }

    public static WorkingGroup fromMapV2(Map data) {
        WorkingGroup workingGroup = new WorkingGroup();
        int groupId = (Integer) data.get(WorkingGroupConfigKeyConstants.groupId);
        String name = (String) data.get(WorkingGroupConfigKeyConstants.name);
        workingGroup.groupId = groupId;
        workingGroup.name = name;


        List<Map> gameServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.gameServers);
        for (Map serverDataItem : gameServerData) {
            GameServer server = GameServer.fromMap(serverDataItem);          
                workingGroup.gameServers.add(server);        
        }
      

        Map ssoServerData = (Map) data.get(WorkingGroupConfigKeyConstants.ssoServer);
        SsoServer ssoServer = SsoServer.fromMap(ssoServerData);
        workingGroup.ssoServer = ssoServer;     
        
        
        Map paymentServerData = (Map) data.get(WorkingGroupConfigKeyConstants.paymentServer);
        ServerBase paymentServer = ServerBase.fromMap(paymentServerData);
        workingGroup.paymentServer = paymentServer;

        Map activityServerData = (Map) data.get(WorkingGroupConfigKeyConstants.activityServer);
        ServerBase activityServer = ServerBase.fromMap(activityServerData);
        workingGroup.activityServer = activityServer;

      

        Map iconServerData = (Map) data.get(WorkingGroupConfigKeyConstants.iconServer);
        if (iconServerData != null) {
            ServerBase iconServer = ServerBase.fromMap(iconServerData);
            workingGroup.iconServer = iconServer;
        }

        List<Map> alliancewarServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.alliancewarServersV2);
        if (alliancewarServerData != null) {
            for (Map serverDataItem : alliancewarServerData) {
                ServerBase server = ServerBase.fromMap(serverDataItem);
                workingGroup.allianceWarServers.add(server);
            }
        }

        List<Map> championServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.championServersV2);
        if (championServerData != null) {
            for (Map serverDataItem : championServerData) {
                ServerBase server = ServerBase.fromMap(serverDataItem);
                workingGroup.championServers.add(server);
            }
        }

        List<Map> kingdomwarServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.kingdomwarServersV2);
        if (kingdomwarServerData != null) {
            for (Map serverDataItem : kingdomwarServerData) {
                ServerBase server = ServerBase.fromMap(serverDataItem);
                workingGroup.kingdomwarServers.add(server);
            }
        }
        
        List<Map> legendwarServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.legend_war_serversV2);
        if (legendwarServerData != null) {
            for (Map serverDataItem : legendwarServerData) {
                ServerBase server = ServerBase.fromMap(serverDataItem);
                workingGroup.legendServers.add(server);
            }
        }
        
        List<Map> survialServerData = (List<Map>) data.get(WorkingGroupConfigKeyConstants.survialwarServersV2);
        if (survialServerData != null) {
            for (Map serverDataItem : survialServerData) {
                ServerBase server = ServerBase.fromMap(serverDataItem);
                workingGroup.survialwarServers.add(server);
            }
        }
       return workingGroup;
    }
}
