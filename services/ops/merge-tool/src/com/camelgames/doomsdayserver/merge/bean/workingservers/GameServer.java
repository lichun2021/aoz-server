package com.camelgames.doomsdayserver.merge.bean.workingservers;

import java.util.Map;


public class GameServer  {
    public int gameServerId;
  
    public int rootServerId;
    public int gameServerType;
    public String tag;
    public DbConnectConfig logDbConfig;
    public String name;
    public DbConnectConfig dataDbConfig;
    public String url;
    
    public static  GameServer fromMap(Map data) {
        int id = (Integer) data.get(WorkingGroupConfigKeyConstants.serverId);
        String name = (String) data.get(WorkingGroupConfigKeyConstants.name);
        String dbUrl = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUrl);
        String dbUser = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUser);
        String dataDbPassword = (String) data.get(WorkingGroupConfigKeyConstants.dataDbPassword);
        String logDbUrl = (String) data.get(WorkingGroupConfigKeyConstants.logDbUrl);
        String logDbUser = (String) data.get(WorkingGroupConfigKeyConstants.logDbUser);
        String logDbPassword = (String) data.get(WorkingGroupConfigKeyConstants.logDbPassword);
        String url = (String) data.get(WorkingGroupConfigKeyConstants.url);
        String tag = (String) data.get("tag");
        int rootServerId = id;
        if (data.containsKey(WorkingGroupConfigKeyConstants.rootServerId)) {
            rootServerId = (Integer) data.get(WorkingGroupConfigKeyConstants.rootServerId);
        }
        GameServer server = new GameServer();
        server.gameServerId = id;
        server.rootServerId = rootServerId;
        server.logDbConfig = new DbConnectConfig(logDbUrl, logDbUser, logDbPassword);
        server.dataDbConfig = new DbConnectConfig(dbUrl, dbUser, dataDbPassword);
        server.name= name;
        server.url = url;
        return server;
    }
}
