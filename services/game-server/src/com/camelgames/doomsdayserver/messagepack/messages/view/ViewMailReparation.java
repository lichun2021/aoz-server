package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailReparation extends MessageBase {

    @MessageField(name = "a_name")
    public String attackerName;

}
