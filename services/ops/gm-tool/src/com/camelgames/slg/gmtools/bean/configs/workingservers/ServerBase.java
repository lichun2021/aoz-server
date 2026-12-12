package com.camelgames.slg.gmtools.bean.configs.workingservers;

import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.tools.ServerUtility;
public class ServerBase {
   
    protected ServerType serverType;
    protected String name;
    protected DbConnectConfig dataDbConfig;
    protected String url;

    public ServerBase(ServerType serverType, String name, String dataDbUrl, String dataDbUser, String dataDbPassword, String url) {
        this.serverType = serverType;
        this.name = name;
        this.dataDbConfig = new DbConnectConfig(dataDbUrl, dataDbUser, dataDbPassword);
        this.url = url;
    }

    public boolean equal(ServerBase compareServerBase) {
        return StringUtils.equals(serverType.getType(), compareServerBase.getServerType().getType()) && dataDbConfig.equal(compareServerBase.getDataDbConfig())
                && StringUtils.equals(name, compareServerBase.getName()) && StringUtils.equals(url, compareServerBase.getUrl());
    }

    public ServerType getServerType() {
        return serverType;
    }

    public void setServerType(ServerType serverType) {
        this.serverType = serverType;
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
    
   
}
