package com.camelgames.slg.gmtools.bean.configs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Server extends Resource {
    public Server() {
        this.type = Resource.SERVER_RESOURCE;
    }

    public Server(String name, String httpUrl, String dbUrl, String dbUser, String dbPassword, String logDbUrl, String logDbUser, String logDbPassword, String redisUrl, int serverId) {
        this.name = name;
        this.type = Resource.SERVER_RESOURCE;
        this.getData().put("http_url", httpUrl);
        this.getData().put("db_url", dbUrl);
        this.getData().put("db_user", dbUser);
        this.getData().put("db_password", dbPassword);
        this.getData().put("log_db_url", logDbUrl);
        this.getData().put("log_db_user", logDbUser);
        this.getData().put("log_db_password", logDbPassword);
        this.getData().put("redis_url", redisUrl);
        this.getData().put("server_id", serverId);
    }

    public static List<Map> toJsonList(List<Server> serverList) {
        List<Map> ret = new ArrayList<Map>();
        for (Server server : serverList) {
            Map map = new HashMap();
            map.putAll(server.getData());
            map.put("id", server.id);
            map.put("name", server.name);
            ret.add(map);
        }
        return ret;
    }
    
    public static List<Map> simpleViewToJson(List<Server> serverList) {
        List<Map> ret = new ArrayList<Map>();
        for (Server server : serverList) {
            Map map = new HashMap();
            map.put("server_id", server.getServerId());
            map.put("id", server.id);
            map.put("name", server.name);
            ret.add(map);
        }
        return ret;
    }

    public void setHttpUrl(String httpUrl) {
        data.put("http_url", httpUrl);
    }

    public String getHttpUrl() {
        return (String) data.get("http_url");
    }

    public void setDBUrl(String dbUrl) {
        data.put("db_url", dbUrl);
    }

    public String getDBUrl() {
        return (String) data.get("db_url");
    }

    public void setDBUser(String dbUser) {
        data.put("db_user", dbUser);
    }

    public String getDBUser() {
        return (String) data.get("db_user");
    }

    public void setDBPassword(String dbPassword) {
        data.put("db_password", dbPassword);
    }

    public String getDBPassword() {
        return (String) data.get("db_password");
    }

    public void setLogDBUrl(String logDbUrl) {
        data.put("log_db_url", logDbUrl);
    }

    public String getLogDBUrl() {
        return (String) getData().get("log_db_url");
    }

    public void setLogDBUser(String logDbUser) {
        data.put("log_db_user", logDbUser);
    }

    public String getLogDBUser() {
        return (String) getData().get("log_db_user");
    }

    public void setLogDBPassword(String logDbPassword) {
        data.put("log_db_password", logDbPassword);
    }

    public String getLogDBPassword() {
        return (String) getData().get("log_db_password");
    }

    public void setRedisUrl(String redisUrl) {
        data.put("redis_url", redisUrl);
    }

    public String getRedisUrl() {
        return (String) getData().get("redis_url");
    }

    public void setServerId(int serverId) {
        data.put("server_id", serverId);
    }

    public int getServerId() {
        return (Integer) getData().get("server_id");
    }
}
