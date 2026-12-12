package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailWelcome extends MessageBase {

    @MessageField(name = "tid")
    public Integer textId;

}
