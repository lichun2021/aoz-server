package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewLottery10Pool extends MessageBase {

    @MessageField(name = "pid")
    public Integer poolId;

    @MessageField(name = "rwd")
    public List<Reward> rewards = Lists.newArrayList();
    
    @MessageField(name = "w")
    public List<Integer> weights;
}
