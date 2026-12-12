package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUserBindChannelMail extends MessageBase {
    @MessageField(name = "name")
    public String name;
}
