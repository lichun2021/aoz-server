package com.camelgames.doomsdayserver.grouppurchasing.view;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewGroupPurchasingServerRank extends MessageBase {
    @MessageField(name = "r")
    public List<ViewGroupPurchasingServerScoreInfo> ranks = Lists.newArrayList();
    @MessageField(name = "s_r")
    public ViewGroupPurchasingServerScoreInfo selfRank;
    @MessageField(name = "m_r")
    public Integer myRank;
    @MessageField(name = "rwd", comments = "")
    public List<ActivityRankReward> rewards = Lists.newArrayList(); // 排名奖励
    @MessageField(name = "f_s")
    public Integer firstServer;
}
