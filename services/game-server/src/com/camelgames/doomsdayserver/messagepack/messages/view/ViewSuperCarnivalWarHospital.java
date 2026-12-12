package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewSuperCarnivalWarHospital extends MessageBase {

    @MessageField(name = "wl")
    public List<Integer> woundList = Lists.newArrayList();

    @MessageField(name = "cl")
    public List<Integer> cureList = Lists.newArrayList();

    @MessageField(name = "tl", comments = "tl=0,cl是空:表示可治疗; tl=0,cl不是空,表示可收获; tl>0,cl不是空表示正在治疗中")
    public long timeLeft;

}
