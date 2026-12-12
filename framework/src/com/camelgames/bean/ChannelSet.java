package com.camelgames.bean;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang.StringUtils;

public class ChannelSet {

    private String channelSetStr;
    private Set<String> channels;
    private List<String> channelGroups;
    
    public ChannelSet(String inputStr) {
        if (inputStr != null) {
            if (inputStr.startsWith(",")) {
                inputStr = inputStr.substring(1);
            }
            if (inputStr.endsWith(",")) {
                inputStr = inputStr.substring(0, inputStr.length() - 1);
            }
        }
        
        channelSetStr = inputStr;
        channels = new HashSet<String>();
        channelGroups = new ArrayList<String>();
        if (StringUtils.isEmpty(channelSetStr)) {
            channelSetStr = "";
        } else {
            String[] parts = channelSetStr.split(",");
            for (String s : parts) {
                if (s.endsWith("%")) {
                    channelGroups.add(s.substring(0, s.length() - 1));
                } else {
                    channels.add(s);
                }
            }
        }
    }
    
    public boolean isEmpty() {
        return StringUtils.isEmpty(channelSetStr);
    }
    
    public boolean isMatch(String channel) {
        if (isEmpty()) {
            return true;
        }
        if (channels.contains(channel)) {
            return true;
        }
        for (String channelPrefix : channelGroups) {
            if (channel.startsWith(channelPrefix)) {
                return true;
            }
        }
        return false;
    }
    
    public static int compare(ChannelSet o1, ChannelSet o2) {
        if (o1.isEmpty() && !o2.isEmpty()) {
            return 1;
        } else if (!o1.isEmpty() && o2.isEmpty()) {
            return -1;
        } else if (o1.isEmpty() && o2.isEmpty()) {
            return 0;
        }
        
        if (o1.channelGroups.size() > 0 && o2.channelGroups.size() == 0) {
            return 1;
        } else if (o1.channelGroups.size() == 0 && o2.channelGroups.size() > 0) {
            return -1;
        }
        return o1.channelSetStr.compareTo(o2.channelSetStr);            
    }

}
