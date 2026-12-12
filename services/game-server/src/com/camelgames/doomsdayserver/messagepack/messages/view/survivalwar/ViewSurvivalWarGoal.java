package com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewSurvivalWarGoal extends MessageBase {
    @MessageField(name = "s")
    public Integer status; // 0:未完成 1:可以领取 2:已经领取
    @MessageField(name = "c")
    public Long cur;
    @MessageField(name = "m")
    public Long max;
    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();
    @MessageField(name = "i")
    public Integer index;
}
