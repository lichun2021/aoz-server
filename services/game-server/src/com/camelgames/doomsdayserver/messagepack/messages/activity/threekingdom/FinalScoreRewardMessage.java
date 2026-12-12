package com.camelgames.doomsdayserver.messagepack.messages.activity.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class FinalScoreRewardMessage extends MessageBase {
    @MessageField(name = "s", comments = "分值")
    public Integer score;

    @MessageField(name = "rwds", comments = "成员奖励")
    public List<Reward> rewards = Lists.newArrayList(); // 奖励
    
    @MessageField(name = "m_rwd", comments = "R4/5奖励")
    public List<Reward> masterRewards = Lists.newArrayList(); // 其他奖励
    
    @MessageField(name = "hbg", comments = "联盟建筑奖励Gid")
    public Integer honourBuildingGid;
}
