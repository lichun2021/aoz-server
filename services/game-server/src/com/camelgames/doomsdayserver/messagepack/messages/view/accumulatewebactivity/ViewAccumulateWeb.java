package com.camelgames.doomsdayserver.messagepack.messages.view.accumulatewebactivity;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewAccumulateWeb extends MessageBase {
    @MessageField(name = "ord")
    public int order;
    @MessageField(name = "mo")
    public int mojo;
    @MessageField(name = "b_r")
    public List<Reward> bonusReward;
    @MessageField(name = "ch")
    public String channel;
}
