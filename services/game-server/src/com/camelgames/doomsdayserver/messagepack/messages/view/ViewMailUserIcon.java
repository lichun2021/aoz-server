package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailUserIcon extends MessageBase {

    @MessageField(name = "s")
    public Integer status;

}
