package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailHighEnergeOreMineOpen extends MessageBase {
    @MessageField(name = "lv")
    public int level;
}
