package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceDailyBigBoss extends MessageBase {

    @MessageField(name = "r")
    public Integer rank;

}
