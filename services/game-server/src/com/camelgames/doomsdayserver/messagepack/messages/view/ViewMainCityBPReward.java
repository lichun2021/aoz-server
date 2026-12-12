package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewMainCityBPReward extends MessageBase {
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "s", comments = "0未达成1可领取2已领取")
    public int status;
    @MessageField(name = "sp")
    public boolean special;
}
