package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewFourthAnniversaryBpReward extends MessageBase implements ArrayView {
    @MessageField(name = "lv")
    public int level;
    @MessageField(name = "s")
    public int special;
    @MessageField(name = "f_r_s")
    public int freeRewardState;
    @MessageField(name = "f_r_l")
    public List<Reward> freeRewardList;
    @MessageField(name = "p_r_s")
    public int paidRewardState;
    @MessageField(name = "p_r_l")
    public List<Reward> paidRewardList;

    @Override
    public Object getUniqueKey() {
        return level;
    }

}
