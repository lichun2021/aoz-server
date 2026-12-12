package com.camelgames.doomsdayserver.merge.bean.workingservers;

import java.util.Map;

public class ServerBase {   
   
    protected String name;
    protected DbConnectConfig dataDbConfig;
    protected String url;

    public ServerBase( String name, String dataDbUrl, String dataDbUser, String dataDbPassword, String url) {
      
        this.name = name;
        this.dataDbConfig = new DbConnectConfig(dataDbUrl, dataDbUser, dataDbPassword);
        this.url = url;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public DbConnectConfig getDataDbConfig() {
        return dataDbConfig;
    }

    public void setDataDbConfig(DbConnectConfig dataDbConfig) {
        this.dataDbConfig = dataDbConfig;
    }
    
    public static ServerBase fromMap(Map data) {   
        String name = (String) data.get(WorkingGroupConfigKeyConstants.name);
        String dbUrl = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUrl);
        String dbUser = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUser);
        String dataDbPassword = (String) data.get(WorkingGroupConfigKeyConstants.dataDbPassword);       
        String url = (String) data.get(WorkingGroupConfigKeyConstants.url);
     
        ServerBase ret = new ServerBase(name, dbUrl, dbUser, dataDbPassword, url);
        return ret;
    }
}
