package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewRankUserInfo extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "r")
    public ViewUserSimple info = new ViewUserSimple();
    @MessageField(name = "l_r")
    public List<ViewUserSimple> ranks = Lists.newArrayList();
    @MessageField(name = "time")
    public int timestamp;
}
