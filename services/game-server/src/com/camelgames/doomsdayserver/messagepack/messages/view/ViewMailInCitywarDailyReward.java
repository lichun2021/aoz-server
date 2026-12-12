package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailInCitywarDailyReward extends MessageBase {

    @MessageField(name = "s")
    public Integer score;

}
