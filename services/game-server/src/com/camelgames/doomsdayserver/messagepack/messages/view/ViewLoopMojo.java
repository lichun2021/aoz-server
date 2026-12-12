package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewLoopMojo extends MessageBase {

    @MessageField(name = "l")
    public Integer level;

    @MessageField(name = "c")
    public Integer condition;

    @MessageField(name = "t")
    public Integer takeTimes;

    @MessageField(name = "m")
    public Integer maxTimes;

    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();

}