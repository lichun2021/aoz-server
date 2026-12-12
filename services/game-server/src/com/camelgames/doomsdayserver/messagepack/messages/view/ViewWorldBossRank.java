package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewWorldBossRank extends MessageBase {
    @MessageField(name = "a_n")
    public int activityNum; //活动轮数

    @MessageField(name = "r")
    public List<ViewUserSimple> ranks = Lists.newArrayList();

    @MessageField(name = "d")
    public List<Long> damages = Lists.newArrayList();

}
