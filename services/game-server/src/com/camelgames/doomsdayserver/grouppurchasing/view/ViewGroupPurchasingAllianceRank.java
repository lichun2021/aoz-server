package com.camelgames.doomsdayserver.grouppurchasing.view;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewGroupPurchasingAllianceRank extends MessageBase {
    @MessageField(name = "r")
    public List<ViewAlliance> ranks = Lists.newArrayList();
    
    @MessageField(name = "s_r")
    public ViewAlliance selfRank;
    
    @MessageField(name = "m_r")
    public Integer myRank;
    
    @MessageField(name = "rwd", comments = "")
    public List<ActivityRankReward> rewards = Lists.newArrayList(); // 排名奖励
    
    @MessageField(name = "f_a")
    public String firstAlliance;
}
