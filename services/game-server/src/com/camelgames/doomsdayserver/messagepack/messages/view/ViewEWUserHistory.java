package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewEWUserHistory extends MessageBase {

    @MessageField(name = "si")
    public Long seasonIdx;

    @MessageField(name = "u_l")
    public List<ViewUserSimple> userList = Lists.newArrayList();

    @MessageField(name = "r")
    public Integer rank;

    @MessageField(name = "min")
    public int minSvr;
    @MessageField(name = "max")
    public int maxSvr;
    
}
