package com.camelgames.slg.gmtools.bean.configs.workingservers;

import java.util.Map;

public class AllianceWarServer extends ServerBase {
    protected int id;
  
    protected DbConnectConfig logDbConfig;

    public AllianceWarServer(int id, String name, String dataDbUrl, String dataDbUser, String dataDbPassword, String logDbUrl, String logDbUser, String logDbPassword, String url) {
        super(ServerType.allianceWarServer, name, dataDbUrl, dataDbUser, dataDbPassword, url);
        this.id = id;
        this.logDbConfig = new DbConnectConfig(logDbUrl, logDbUser, logDbPassword);
    }
    
 
    public boolean equal(AllianceWarServer compareGameServer) {
        return super.equal(compareGameServer) && (id == compareGameServer.getId()) 
                && (logDbConfig.equal(compareGameServer.getLogDbConfig()));
    }

 

    public int getId() {
        return id;
    }


    public void setId(int id) {
        this.id = id;
    }


    public DbConnectConfig getLogDbConfig() {
        return logDbConfig;
    }

    public void setLogDbConfig(DbConnectConfig logDbConfig) {
        this.logDbConfig = logDbConfig;
    }

 
    public static AllianceWarServer fromMap(Map data) {
        int id = (Integer) data.get(WorkingGroupConfigKeyConstants.id);
        String name = (String) data.get(WorkingGroupConfigKeyConstants.name);
        String dbUrl = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUrl);
        String dbUser = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUser);
        String dataDbPassword = (String) data.get(WorkingGroupConfigKeyConstants.dataDbPassword);
        String logDbUrl = (String) data.get(WorkingGroupConfigKeyConstants.logDbUrl);
        String logDbUser = (String) data.get(WorkingGroupConfigKeyConstants.logDbUser);
        String logDbPassword = (String) data.get(WorkingGroupConfigKeyConstants.logDbPassword);
        String url = (String) data.get(WorkingGroupConfigKeyConstants.url);
     
        AllianceWarServer ret = new AllianceWarServer(id, name, dbUrl, dbUser, dataDbPassword, logDbUrl, logDbUser, logDbPassword, url);
        return ret;
    }
}