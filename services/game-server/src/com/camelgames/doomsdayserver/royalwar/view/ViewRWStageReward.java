package com.camelgames.doomsdayserver.royalwar.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewRWStageReward extends MessageBase {
    @MessageField(name = "s")
    public int stage;
    @MessageField(name = "r")
    public List<Reward> rewards;

}
