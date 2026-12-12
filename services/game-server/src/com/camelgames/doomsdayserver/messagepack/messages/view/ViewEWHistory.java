package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewEWHistory extends MessageBase {

    @MessageField(name = "si")
    public Long seasonIdx; // dt=1,2

    @MessageField(name = "li")
    public Integer loopIdx; // dt=1,2

    @MessageField(name = "wt")
    public Integer warType;// dt=1,2,3

    @MessageField(name = "s")
    public List<ViewEWServerSimple> s = Lists.newArrayList();

    @MessageField(name = "u_l")
    public List<ViewUserSimple> userList = Lists.newArrayList();

    @MessageField(name = "r")
    public Integer rank;

    @MessageField(name = "min")
    public int minSvr = -1;

    @MessageField(name = "max")
    public int maxSvr = -1;

}
