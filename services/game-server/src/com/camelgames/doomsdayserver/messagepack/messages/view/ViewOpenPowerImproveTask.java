package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewOpenPowerImproveTask extends MessageBase {
    
    @MessageField(name = "s")
    public long score;
    
    @MessageField(name = "t")
    public long target;
    
    @MessageField(name = "st")
    public int state;
    
    @MessageField(name = "r")
    public List<Reward> rewards;
}
