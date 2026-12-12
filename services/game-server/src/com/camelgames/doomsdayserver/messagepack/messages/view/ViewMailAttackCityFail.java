package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMailAttackCityFail extends MessageBase {

    @MessageField(name = "target")
    public ViewUserSimple target;

    @MessageField(name = "r")
    public Integer reason;

}
