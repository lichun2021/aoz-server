package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAllianceChangeName extends MessageBase {

    @MessageField(name = "cn")
    public String cheifName;

    @MessageField(name = "sn")
    public String shortName;

    @MessageField(name = "fn")
    public String fullName;

}
