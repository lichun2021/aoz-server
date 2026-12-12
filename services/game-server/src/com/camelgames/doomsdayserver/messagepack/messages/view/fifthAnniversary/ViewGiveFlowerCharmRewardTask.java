package com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewGiveFlowerCharmRewardTask extends MessageBase {

    @MessageField(name = "l")
    public int level;

    @MessageField(name = "c_n")
    public int charmNum;

    @MessageField(name = "l_r")
    public List<Reward> levelRewards;

    @MessageField(name = "s")
    public int status;

    @MessageField(name = "i_n")
    public boolean isNew;
}
