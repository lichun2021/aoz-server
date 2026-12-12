package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewLabaPlayDada extends MessageBase {
    @MessageField(name = "rwd")
    public Reward reward;
    @MessageField(name = "c")
    public int count;
    @MessageField(name = "rid")
    public int rewardId;    
}