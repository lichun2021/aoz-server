package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewUnrivaledMonthlyActivityRankReward extends MessageBase {

    @MessageField(name = "b_i")
    public int beginIndex;

    @MessageField(name = "e_i")
    public int endIndex;

    @MessageField(name = "r")
    public List<Reward> rewards;

}
