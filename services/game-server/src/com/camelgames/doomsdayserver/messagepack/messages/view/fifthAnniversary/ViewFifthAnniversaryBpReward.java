package com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewFifthAnniversaryBpReward extends MessageBase {

    @MessageField(name = "d")
    public int day;

    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();

    @MessageField(name = "r_s")
    public int rewardState;

    @MessageField(name = "p_r")
    public List<Reward> paymentRewards = Lists.newArrayList();

    @MessageField(name = "p_r_s")
    public int paymentRewardState;

}
