package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewFishLevelReward extends MessageBase {

    @MessageField(name = "l")
    public int level;
    @MessageField(name = "e")
    public Integer exp;
    @MessageField(name = "s", comments = "0或null:未领奖,1:可领奖,2:已领奖")
    public int state;
    @MessageField(name = "r_l")
    public List<Reward> rewardList;
    @MessageField(name = "i_n")
    public Boolean isNew;

}
