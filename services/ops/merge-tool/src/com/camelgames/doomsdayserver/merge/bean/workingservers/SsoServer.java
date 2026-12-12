package com.camelgames.doomsdayserver.merge.bean.workingservers;

import java.util.Map;

public class SsoServer  {
   
    public String name;
    public DbConnectConfig dataDbConfig;
    public String url;

    public SsoServer(String name, String dataDbUrl, String dataDbUser, String dataDbPassword, String url) {
        this.name = name;
        this.dataDbConfig = new DbConnectConfig(dataDbUrl,dataDbUrl,dataDbPassword);
        this.url = url;
    }

    public static SsoServer fromMap(Map data) {
        String name = (String) data.get(WorkingGroupConfigKeyConstants.name);
        String dbUrl = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUrl);
        String dbUser = (String) data.get(WorkingGroupConfigKeyConstants.dataDbUser);
        String dataDbPassword = (String) data.get(WorkingGroupConfigKeyConstants.dataDbPassword);
        String url = (String) data.get(WorkingGroupConfigKeyConstants.url);
        SsoServer ret = new SsoServer(name, dbUrl, dbUser, dataDbPassword, url);
        return ret;
    }
}
