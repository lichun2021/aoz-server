package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewShareGiveFlower extends MessageBase {

    @MessageField(name = "sc")
    public long score;

    @MessageField(name = "r")
    public int rank;

}
