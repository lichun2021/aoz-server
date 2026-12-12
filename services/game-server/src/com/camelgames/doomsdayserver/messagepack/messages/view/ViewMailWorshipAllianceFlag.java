package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailWorshipAllianceFlag extends MessageBase {

    @MessageField(name = "t")
    public Integer times;

    @MessageField(name = "i")
    public Integer ind;

    @MessageField(name = "s")
    public Integer score;

}
