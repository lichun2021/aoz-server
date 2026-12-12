package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailJoinOrCreateAlliance extends MessageBase {

    @MessageField(name = "s_name")
    public String shortName;

    @MessageField(name = "name")
    public String name;

    @MessageField(name = "creator")
    public boolean creator;

}
