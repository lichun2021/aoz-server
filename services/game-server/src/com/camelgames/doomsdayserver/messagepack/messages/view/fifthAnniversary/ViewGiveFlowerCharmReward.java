package com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewGiveFlowerCharmReward extends MessageBase {

    @MessageField(name = "c_s")
    public int currentScore;

    @MessageField(name = "v_t")
    public List<ViewGiveFlowerCharmRewardTask> viewTasks;

}
