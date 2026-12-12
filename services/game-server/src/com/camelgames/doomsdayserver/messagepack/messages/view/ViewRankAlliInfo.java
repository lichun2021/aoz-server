package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewRankAlliInfo extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "r")
    public ViewAlliance info = new ViewAlliance();
    @MessageField(name = "l_r")
    public List<ViewAlliance> ranks = Lists.newArrayList();
    @MessageField(name = "time")
    public int timestamp;
}
