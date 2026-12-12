package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewLuckyDrawReward extends MessageBase {
    @MessageField(name = "t")
    public Integer type;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "l")
    public List<Integer> limits;
}
