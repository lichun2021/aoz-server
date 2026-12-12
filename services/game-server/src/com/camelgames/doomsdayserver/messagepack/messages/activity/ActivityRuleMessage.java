package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ActivityRuleMessage extends MessageBase {
    @MessageField(name = "tg")
    public int target; // 目标任务值
    
    @MessageField(name = "rwd")
    public List<Reward> rewards = Lists.newArrayList(); // 奖励
}
