package com.camelgames.doomsdayserver.merge.bean.workingservers;


public class DbConnectConfig {
    String dbUrl;
    String user;
    String password;

    public DbConnectConfig(String dbUrl, String user, String password) {
        this.dbUrl = dbUrl;
        this.user = user;
        this.password = password;
    }

    public String getDbUrl() {
        return dbUrl;
    }


    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public String getKey() {
        return dbUrl + user + password;
    }
}
