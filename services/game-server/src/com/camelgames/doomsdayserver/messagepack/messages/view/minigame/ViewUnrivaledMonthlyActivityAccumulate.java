package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewUnrivaledMonthlyActivityAccumulate extends MessageBase {

    @MessageField(name = "c")
    public int count;

    @MessageField(name = "r")
    public List<Reward> rewards;

    @MessageField(name = "s")
    public int status;
}
