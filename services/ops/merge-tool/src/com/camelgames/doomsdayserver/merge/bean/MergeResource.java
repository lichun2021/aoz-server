package com.camelgames.doomsdayserver.merge.bean;

import com.camelgames.doomsdayserver.merge.service.DBManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.storage.mysql.ServerDBNode;

public class MergeResource {
    private String sourceName;
    private String jdbcUrl;
    private String userName;
    private String password;
    private String redisUrl;
    private int serverId;

    public MergeResource(int serverId, String sourceName, String jdbcUrl, String userName, String password) {
        this.serverId = serverId;
        this.sourceName = sourceName;
        this.jdbcUrl = jdbcUrl;
        this.userName = userName;
        this.password = password;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public void setJdbcUrl(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRedisUrl() {
        return redisUrl;
    }

    public void setRedisUrl(String redisUrl) {
        this.redisUrl = redisUrl;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }
    
    public ServerDBNode getServerDBNode(){
        ServerDBNode dbNode = new ServerDBNode();
        dbNode.setServerId(serverId);
        dbNode.setJdbcUrl(this.jdbcUrl);
        dbNode.setUser(userName);
        dbNode.setPassword(password);
        return dbNode;        
    }
    
    public String getDBName(){
        return jdbcUrl.substring(jdbcUrl.lastIndexOf("/") + 1, jdbcUrl.indexOf("?"));
    }
    public  String getHostPort() {
        return jdbcUrl.substring(jdbcUrl.lastIndexOf("mysql://") + 8, jdbcUrl.lastIndexOf("/"));
    }

    public  String getDbPort() {
        return jdbcUrl.substring(jdbcUrl.lastIndexOf(":") + 1, jdbcUrl.lastIndexOf("/"));
    }

    public  String getDbHost() {
        return jdbcUrl.substring(jdbcUrl.lastIndexOf("mysql://") + 8, jdbcUrl.lastIndexOf(":"));
    }

    
    public  JdbcDBTool getJdbcTool() {
        JdbcDBTool dbtool = DBManager.instance.getServerJdbcDBTool(this.getServerId());
        if (dbtool == null) {
            DBManager.instance.addServerDBNode(this.getServerDBNode());
            dbtool = DBManager.instance.getServerJdbcDBTool(this.getServerId());
        }
        return dbtool;
    }
}
