package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewLabaUserData extends MessageBase {
    @MessageField(name = "vrwd")
    public List<Reward> viewRewards;
    @MessageField(name = "lc")
    public int leftCount;
    @MessageField(name = "tm")
    public int totalMojo;
    @MessageField(name = "mr")
    public Reward maxReward;
    @MessageField(name = "mrc")
    public int maxRewardCount;
    @MessageField(name = "his")
    public List<ViewLabaTopUser> history;
    @MessageField(name = "vrwdgs", client = false)
    public List<Integer> viewRewardsGS = Lists.newArrayList();
    @MessageField(name = "mrgsgid", client = false)
    public int maxRewardGSGid;
    @MessageField(name = "mrgslvl", client = false)
    public int maxRewardGSLvl;
    @MessageField(name = "mrgscnt", client = false)
    public int maxRewardGSCnt;
}
