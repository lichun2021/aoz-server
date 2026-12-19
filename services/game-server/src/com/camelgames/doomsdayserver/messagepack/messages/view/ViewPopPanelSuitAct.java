package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewPopPanelSuitAct extends MessageBase {
    @MessageField(name = "pop_p_s_view")
    public List<ViewPopPanelSuit> viewPopPanelSuits;
    @MessageField(name = "s_gid")
    public int suitGid;

    @MessageField(name = "s_rwd")
    public List<Reward> suitRewards;

    @MessageField(name = "s_rwd_got")
    public Boolean suitRewardGot;
    
    public boolean isComplete;
}
