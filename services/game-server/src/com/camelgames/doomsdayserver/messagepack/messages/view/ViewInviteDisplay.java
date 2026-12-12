package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewInviteDisplay extends MessageBase{
    @MessageField(name = "dis_text")
    public String displayText;

}
