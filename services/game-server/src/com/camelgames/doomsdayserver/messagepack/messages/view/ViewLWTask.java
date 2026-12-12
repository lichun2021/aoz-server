package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;

public class ViewLWTask extends MessageBase {

    @MessageField(name = "s")
    public Integer status; // 0:未完成 1:可以领取 2:已经领取

    @MessageField(name = "c")
    public Long current;

    @MessageField(name = "m")
    public Long max;

    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();

    @MessageField(name = "i")
    public Integer index;

    @MessageField(name = "to")
    public Integer total;
    
    @MessageField(name = "r1")
    public List<Integer> rewards1 = Lists.newArrayList();


}
