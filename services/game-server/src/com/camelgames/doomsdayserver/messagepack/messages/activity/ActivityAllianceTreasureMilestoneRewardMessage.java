package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ActivityAllianceTreasureMilestoneRewardMessage extends MessageBase{
    @MessageField(name = "mj")
    public Long mojo;
    
    @MessageField(name="ty") // 0:免费玩家可领 1：充值玩家可领
    public Integer type;
    
    @MessageField(name = "re")
    public List<Reward> rewards; // 奖励
    
    @MessageField(name = "st")
    public Integer status; // 0 未完成   1 完成可领奖  2 领完
}
