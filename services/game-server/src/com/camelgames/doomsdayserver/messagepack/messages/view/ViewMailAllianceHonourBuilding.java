package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceHonourBuilding extends MessageBase {
    @MessageField(name = "g")
    public Integer gid;
    @MessageField(name = "d")
    public Integer duration;
    @MessageField(name = "text_type")
    public Integer textType;
}
