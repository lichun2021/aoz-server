package com.camelgames.doomsdayserver.sso.bean;

import com.camelgames.bean.ChannelSet;
import org.apache.commons.lang.StringUtils;

import java.util.HashSet;
import java.util.Set;

public class ChannelGroupConfig {

    private int id;
    private int group; // 0国际服,1国服,2泰奇，...其他
    private ChannelSet channelSet;
    private Set<String> countrySet;
    private boolean matchAllCountry;

    public ChannelGroupConfig(int id, int group, String channelSetStr, String countrySetStr) {
        this.id = id;
        this.group = group;
        channelSet = new ChannelSet(channelSetStr);
        countrySet = new HashSet<>();
        if (StringUtils.equals("*", countrySetStr)) {
            matchAllCountry = true;
        } else {
            matchAllCountry = false;
            if (!StringUtils.isEmpty(countrySetStr)) {
                for (String countryCode : StringUtils.split(countrySetStr, ",")) {
                    countrySet.add(countryCode);
                }
            }
        }
    }

    public boolean isInGroup(String channel, String countryCode) {
        if (channelSet.isMatch(channel)) {
            return matchAllCountry || countrySet.contains(countryCode);
        } else {
            return false;
        }
    }

    public boolean isInGroup(String channel) {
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

    public void setId(int id) {
        this.id = id;
    }

    public int getGroup() {
        return group;
    }

    public void setGroup(int group) {
        this.group = group;
    }

    public void setChannelSet(ChannelSet channelSet) {
        this.channelSet = channelSet;
    }

}
