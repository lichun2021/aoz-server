package com.camelgames.doomsdayserver.merge.tools;


public class DBSource {
    private String sourceName;
    private String jdbcUrl;
    private String userName;
    private String password;
    private String redisUrl;
    private String dbName;

    public DBSource(String sourceName, String dbName, String jdbcUrl, String userName, String password) {
        this.sourceName = sourceName;
        this.jdbcUrl = jdbcUrl;
        this.userName = userName;
        this.password = password;
        this.dbName = dbName;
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

    public String getDbName() {
        return dbName;
    }

    public void setDbName(String dbName) {
        this.dbName = dbName;
    }

}
