package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceBountyPersonalMilestone extends MessageBase {
    
    @MessageField(name = "lv", comments = "所处奖励的等级")
    public int level;
    
    @MessageField(name = "b", comments = "赏金要求")
    public int bounty;
    
    @MessageField(name = "fr", comments = "免费奖励")
    public List<Reward> freeRewards;
    
    @MessageField(name = "pr", comments = "付费奖励")
    public List<Reward> paidRewards;
    
    @MessageField(name = "fr_s", comments = "免费奖励的领取状态, 0=未满足  1=已满足未领取 2=已领取")
    public int freeRewardsStatus;
    
    @MessageField(name = "pr_s", comments = "付费奖励的领取状态, 0=未满足  1=已满足未领取 2=已领取")
    public int paidRewardsStatus;
}
