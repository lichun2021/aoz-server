package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewIDCardBindNotify  extends MessageBase {
    @MessageField(name = "h")
    public Integer hour;

    @MessageField(name = "r")
    public float rate;  
}

