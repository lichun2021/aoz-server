package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ActivityAccumulatePaymentRuleMessage extends MessageBase {
    @MessageField(name = "mj")
    public int mojo;
    @MessageField(name = "rwd")
    public List<Reward> rewards = Lists.newArrayList(); // 奖励
    @MessageField(name = "com")
    public boolean complete;
    @MessageField(name = "sta")
    public Integer status; // 0 未完成   1 完成可领奖  2 领完
}
