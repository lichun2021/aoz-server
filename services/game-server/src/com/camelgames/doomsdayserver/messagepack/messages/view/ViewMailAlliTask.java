package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAlliTask extends MessageBase {

    @MessageField(name = "t_i")
    public Integer taskIndex;

    @MessageField(name = "t_n")
    public Integer targetNum;

}