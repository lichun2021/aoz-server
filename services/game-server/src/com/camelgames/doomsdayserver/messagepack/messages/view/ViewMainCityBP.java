package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMainCityBP extends MessageBase {
    @MessageField(name = "l")
    public int level;
    @MessageField(name = "n_r")
    public ViewMainCityBPReward normalRewards;
    @MessageField(name = "p_r")
    public ViewMainCityBPReward paidRewards;
}
