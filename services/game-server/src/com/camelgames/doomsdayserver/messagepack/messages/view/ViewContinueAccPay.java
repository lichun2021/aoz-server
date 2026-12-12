package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewContinueAccPay extends MessageBase {

    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();

    @MessageField(name = "m")
    public int max;

    @MessageField(name = "s")
    public int status; // 0:未完成 1:已经完成 并领取  2 ：已经完成未领取
    
    @MessageField(name = "eff")
    public int effect;

}
