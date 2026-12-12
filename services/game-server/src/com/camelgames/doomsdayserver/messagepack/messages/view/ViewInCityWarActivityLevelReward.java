package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewInCityWarActivityLevelReward extends MessageBase {

    @MessageField(name = "level")
    public int level;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "s")
    public int state;

}
