package com.camelgames.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBundleConfig extends MessageBase {
    @MessageField(name = "id")
    public int id;
    @MessageField(name = "cv")
    public String baseVersion;
    @MessageField(name = "bu")
    public String bundleUrl;
    @MessageField(name = "chs")
    public String channelSetStr;
    @MessageField(name = "bv")
    public int bundleVersion;
    @MessageField(name = "ad")
    public boolean audit;
    @MessageField(name = "sids")
    public List<Integer> serverIds;
    @MessageField(name = "cous")
    public List<String> countries;
    @MessageField(name = "group")
    public int bundleGroup;
}
