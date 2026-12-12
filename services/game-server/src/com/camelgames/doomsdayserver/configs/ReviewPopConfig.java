package com.camelgames.doomsdayserver.configs;

public class ReviewPopConfig {

    private String channel;
    private String url;
    public void init(Row row) {
        channel = row.getCellByName("channel").getString();
        url = row.getCellByName("url").getString();
    }
  
    public String getChannel() {
        return channel;
    }
    
    public void setChannel(String channel) {
        this.channel = channel;
    }
    
    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

}
