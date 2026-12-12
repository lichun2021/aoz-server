package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCreateAllianceFlag extends MessageBase {
    @MessageField(name = "n")
    public String name;
    @MessageField(name = "x")
    public Integer x;
    @MessageField(name = "y")
    public Integer y;
}
