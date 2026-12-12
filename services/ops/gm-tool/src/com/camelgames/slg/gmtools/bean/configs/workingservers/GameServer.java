package com.camelgames.slg.gmtools.bean.configs.workingservers;

import java.util.Map;

import com.camelgames.tools.ServerUtility;

public class GameServer extends ServerBase {
    protected int gameServerId;
    protected int zoneId;
    protected int rootServerId;
    protected int timeZoneId;
    protected int gameServerType;
    protected String tag;
    protected DbConnectConfig logDbConfig;

//    public GameServer(int gameServerId, int zoneId, String name, String dataDbUrl, String dataDbUser, String dataDbPassword, String logDbUrl, String logDbUser, String logDbPassword, String url) {
//        super(ServerType.gameServer, name, dataDbUrl, dataDbUser, dataDbPassword, url);
//        this.gameServerId = gameServerId;
//        this.zoneId = zoneId;
//        this.rootServerId = gameServerId;
//        this.logDbConfig = new DbConnectConfig(logDbUrl, logDbUser, logDbPassword);
//    }

    public GameServer(int gameServerId, int zoneId, String name, String dataDbUrl, String dataDbUser, String dataDbPassword, String logDbUrl, String logDbUser, String logDbPassword, String url,
            int rootServerId,int gameServerType) {
        super(ServerType.gameServer, name, dataDbUrl, dataDbUser, dataDbPassword, url);
        this.gameServerId = gameServerId;
        this.zoneId = zoneId;
        this.rootServerId = rootServerId;
        this.logDbConfig = new DbConnectConfig(logDbUrl, logDbUser, logDbPassword);
        this.timeZoneId = -1;
        this.gameServerType = gameServerType;
    }
    
    public GameServer(int gameServerId, int zoneId, String name, String dataDbUrl, String dataDbUser, String dataDbPassword, String logDbUrl, String logDbUser, String logDbPassword, String url,
            int rootServerId,int timeZoneId,int gameServerType) {
        super(ServerType.gameServer, name, dataDbUrl, dataDbUser, dataDbPassword, url);
        this.gameServerId = gameServerId;
        this.zoneId = zoneId;
        this.rootServerId = rootServerId;
        this.logDbConfig = new DbConnectConfig(logDbUrl, logDbUser, logDbPassword);
        this.timeZoneId = timeZoneId;
        this.gameServerType = gameServerType;

    }

    public boolean equal(GameServer compareGameServer) {
        return super.equal(compareGameServer) && (gameServerId == compareGameServer.getGameServerId()) && (zoneId == compareGameServer.getZoneId())
                && (logDbConfig.equal(compareGameServer.getLogDbConfig()));
    }

    public int getGameServerId() {
        return gameServerId;
    }

    public void setGameServerId(int gameServerId) {
        this.gameServerId = gameServerId;
    }

    public int getZoneId() {
        return zoneId;
    }

    public DbConnectConfig getLogDbConfig() {
        return logDbConfig;
    }

    public void setLogDbConfig(DbConnectConfig logDbConfig) {
        this.logDbConfig = logDbConfig;
    }

    public int getRootServerId() {
        if (this.rootServerId == 0 || this.rootServerId == this.gameServerId) {
            return this.gameServerId;
        } else {
            return rootServerId;
        }
    }

    public void setRootServerId(int rootServerId) {
        this.rootServerId = rootServerId;
    }

    public boolean isRootServer() {
        return this.gameServerId == this.getRootServerId();
    }

    public int getGameServerType() {
        return gameServerType;
    }

    public void setGameServerType(int gameServerType) {
        this.gameServerType = gameServerType;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }


    public static GameServer fromMap(Map data) {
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
        int zoneId = (Integer) data.get(WorkingGroupConfigKeyConstants.zoneId);
        int timeZoneId = ServerUtility.getInt(data,WorkingGroupConfigKeyConstants.timeZoneId,-1);
        int rootServerId = id;
        if (data.containsKey(WorkingGroupConfigKeyConstants.rootServerId)) {
            rootServerId = (Integer) data.get(WorkingGroupConfigKeyConstants.rootServerId);
        }
        int gameServerType = data.get("type")!= null?(Integer)data.get("type"):0;
        GameServer ret = new GameServer(id, zoneId, name, dbUrl, dbUser, dataDbPassword, logDbUrl, logDbUser, logDbPassword, url, rootServerId, timeZoneId,gameServerType);
        ret.setTag(tag);
        ret.setName(name);
        ret.setGameServerType(gameServerType);
        return ret;
    }

    @Override
    public String toString() {
        return "GameServer [gameServerId=" + gameServerId + ", zoneId=" + zoneId + ", rootServerId=" + rootServerId + ", timeZoneId=" + timeZoneId + ", gameServerType=" + gameServerType + ", tag="
                + tag + ", logDbConfig=" + logDbConfig + "]";
    }
    
}
