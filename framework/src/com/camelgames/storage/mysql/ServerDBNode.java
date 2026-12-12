package com.camelgames.storage.mysql;

import org.apache.commons.lang.StringUtils;

public class ServerDBNode {
    int serverId;
    String jdbcUrl;
    String user;
    String password;

    public int getServerId() {
        return serverId;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setJdbcUrl(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean equalConfig(ServerDBNode dbNode) {
        return StringUtils.equals(dbNode.user, user) && StringUtils.equals(dbNode.password, password) && StringUtils.equals(dbNode.jdbcUrl, jdbcUrl);
    }

}
