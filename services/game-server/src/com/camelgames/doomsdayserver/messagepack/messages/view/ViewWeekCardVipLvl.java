package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;

public class ViewWeekCardVipLvl extends MessageBase {

    @MessageField(name = "l")
    public Integer lvl;

    @MessageField(name = "s")
    public Integer score;

    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();

}
