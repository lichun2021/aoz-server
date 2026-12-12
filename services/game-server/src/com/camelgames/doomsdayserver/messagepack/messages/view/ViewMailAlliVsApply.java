package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAlliVsApply extends MessageBase {

    @MessageField(name = "n")
    public Integer warIndex;

}
