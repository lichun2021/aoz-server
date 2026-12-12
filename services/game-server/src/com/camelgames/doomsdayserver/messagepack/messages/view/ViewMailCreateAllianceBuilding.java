package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCreateAllianceBuilding extends MessageBase {
    @MessageField(name = "g")
    public Integer gid;
    @MessageField(name = "l")
    public Integer level;
    @MessageField(name = "x")
    public Integer x;
    @MessageField(name = "y")
    public Integer y;
}
