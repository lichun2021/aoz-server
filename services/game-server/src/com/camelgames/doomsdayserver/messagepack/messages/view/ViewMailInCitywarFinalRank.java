package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailInCitywarFinalRank extends MessageBase {

    @MessageField(name = "s")
    public Integer score;

    @MessageField(name = "r")
    public Integer rank;
}
