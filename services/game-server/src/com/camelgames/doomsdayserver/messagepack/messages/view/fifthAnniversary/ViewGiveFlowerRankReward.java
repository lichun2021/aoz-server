package com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewGiveFlowerRankReward extends MessageBase {

    @MessageField(name = "s_i")
    public int startIndex;

    @MessageField(name = "e_i")
    public int endIndex;

    @MessageField(name = "r_l")
    public List<Reward> rewardList;
}
