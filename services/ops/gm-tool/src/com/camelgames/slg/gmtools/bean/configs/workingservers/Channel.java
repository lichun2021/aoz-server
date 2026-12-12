package com.camelgames.slg.gmtools.bean.configs.workingservers;

import java.util.Map;

public class Channel {
    String channelName;
    String channelDisplayName;
    
    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }

    public String getChannelDisplayName() {
        return channelDisplayName;
    }

    public void setChannelDisplayName(String channelDisplayName) {
        this.channelDisplayName = channelDisplayName;
    }

    public static Channel fromMap(Map data) {
        Channel channel = new Channel();
        channel.channelName = (String) (data.get(WorkingGroupConfigKeyConstants.channelName));        
        channel.channelDisplayName = (String) (data.get(WorkingGroupConfigKeyConstants.channelDisplayName));
        return channel;
    }
}
