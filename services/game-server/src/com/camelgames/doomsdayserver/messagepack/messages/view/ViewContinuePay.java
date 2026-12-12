package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewContinuePay extends MessageBase {

    @MessageField(name = "d")
    public int day;

    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();

    @MessageField(name = "c")
    public int cur;

    @MessageField(name = "m")
    public int max;

    @MessageField(name = "s")
    public int status; // 0:置灰 1:未完成 2:已经完成 3:已经领取
    
    @MessageField(name = "eff")
    public int effect;

}
