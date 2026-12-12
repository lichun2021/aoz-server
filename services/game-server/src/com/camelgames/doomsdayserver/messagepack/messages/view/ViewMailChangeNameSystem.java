package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailChangeNameSystem extends MessageBase {

    @MessageField(name = "on")
    public String oldName;

    @MessageField(name = "nn")
    public String newName;
}
