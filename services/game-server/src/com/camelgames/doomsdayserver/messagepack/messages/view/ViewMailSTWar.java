package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailSTWar extends MessageBase {

    @MessageField(name = "t")
    public Integer type;

    @MessageField(name = "v1")
    public Integer value1;

    @MessageField(name = "sstr")
    public String serverStr;

}
