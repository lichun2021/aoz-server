package com.camelgames.slg.gmtools.bean.configs.workingservers;

import org.apache.commons.lang.StringUtils;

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


    public boolean equal(DbConnectConfig compareConfig) {
        return StringUtils.equals(dbUrl, compareConfig.dbUrl) && StringUtils.equals(user, compareConfig.user) && StringUtils.equals(password, compareConfig.password);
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
