package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewActivityMonsterLevelReward extends MessageBase {
    @MessageField(name = "p")
    public Integer proportion;
    
    @MessageField(name = "rs")
    public List<Reward> rewards;

}
