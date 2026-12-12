package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewCollectHeroActionReward extends MessageBase {
    @MessageField(name = "c")
    public int count;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "s")
    public int state;
}
