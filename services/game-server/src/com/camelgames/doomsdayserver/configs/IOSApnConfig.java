package com.camelgames.doomsdayserver.configs;

public class IOSApnConfig {

    private String channel;
    private String key;
    private String password;
    private boolean iosProduction;
    public void init(Row row) {
        channel = row.getCellByName("channel").getString();
        key = row.getCellByName("key_file").getString();
        password = row.getCellByName("password").getString();
        iosProduction= Boolean.valueOf(row.getCellByName("ios_production").getString());
    }
  
    public String getChannel() {
        return channel;
    }
    
    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isIosProduction() {
        return iosProduction;
    }

    public void setIosProduction(boolean iosProduction) {
        this.iosProduction = iosProduction;
    }

}
