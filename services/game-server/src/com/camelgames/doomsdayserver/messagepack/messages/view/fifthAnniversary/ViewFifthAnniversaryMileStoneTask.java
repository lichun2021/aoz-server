package com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewFifthAnniversaryMileStoneTask extends MessageBase {

    @MessageField(name = "l")
    public int level;

    @MessageField(name = "l_r")
    public List<Reward> levelRewards;

    @MessageField(name = "s")
    public int status;

    @MessageField(name = "i_n")
    public boolean isNew;

    @MessageField(name = "s_r")
    public List<Reward> shineRewards;

}
