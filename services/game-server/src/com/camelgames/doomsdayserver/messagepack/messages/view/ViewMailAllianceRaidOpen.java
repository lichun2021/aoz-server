package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceRaidOpen extends MessageBase {

    @MessageField(name = "g")
    public Integer group;

    @MessageField(name = "o")
    public String openUser;

}
