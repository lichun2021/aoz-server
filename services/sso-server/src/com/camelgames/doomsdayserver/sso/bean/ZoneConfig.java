package com.camelgames.doomsdayserver.sso.bean;

import org.apache.commons.lang.StringUtils;

import com.camelgames.bean.ChannelSet;
import com.camelgames.tools.ServerUtility;

public class ZoneConfig {
    private int id;
    private String baseVersion;
    private String name;
    private ChannelSet channelSet;
    public ZoneConfig(int id, String baseVersion, String name, String channelSetStr) {
        this.id = id;
        this.baseVersion = baseVersion;
        this.name = name;
        channelSet = new ChannelSet(channelSetStr);      
    }


    public boolean isInZone(String channel, String version) {
        if (!StringUtils.isEmpty(baseVersion) && ServerUtility.compare(version, baseVersion) < 0) {
            return false;
        }
        return channelSet.isMatch(channel);
    }
    
    public ChannelSet getChannelSet() {
        return channelSet;
    }

    public boolean isChannelEmpty() {
        return channelSet.isEmpty();
    }
    
    public int getId() {
        return id;
    }

    public String getBaseVersion() {
        return baseVersion;
    }

    public String getName() {
        return name;
    }

    public void setId(int id) {
        this.id = id;
    }


    public void setBaseVersion(String baseVersion) {
        this.baseVersion = baseVersion;
    }


    public void setName(String name) {
        this.name = name;
    }


    public void setChannelSet(ChannelSet channelSet) {
        this.channelSet = channelSet;
    }
   
}
