package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ActivityRankReward extends MessageBase {
    @MessageField(name = "s_ind")
    public long startIndex; // 排名

    @MessageField(name = "e_ind")
    public long endIndex; // 排名

    @MessageField(name = "rwd")
    public List<Reward> rewards = Lists.newArrayList(); // 奖励
    
    @MessageField(name = "orwd")
    public List<Reward> otherRewards = Lists.newArrayList(); // 其他奖励
    
    @MessageField(name = "hbr")
    public Integer honourBuildingReward;
    
    @MessageField(name = "a_p")
    public Integer alliancePopularity;//联盟声望
}
