package com.camelgames.doomsdayserver.grouppurchasing.view;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;

public class ViewGroupPurchasingPersonalRank extends MessageBase {
    
    @MessageField(name = "r")
    public List<ViewUserSimple> ranks = Lists.newArrayList();
    
    @MessageField(name = "s_r")
    public ViewUserSimple selfRank;
    
    @MessageField(name = "m_r" ,comments = "自己的排行 如果为空则是没有进入排行" )
    public Integer myRank;
    
    @MessageField(name = "rwd", comments = "")
    public List<ActivityRankReward> rewards = Lists.newArrayList(); // 排名奖励 
    
    @MessageField(name = "f_u")
    public String firstUser;
}
