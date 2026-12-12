package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAlliVsBet extends MessageBase {

    @MessageField(name = "b")
    public Integer betType;

    @MessageField(name = "w")
    public Boolean win;

    @MessageField(name = "s")
    public String support;

    @MessageField(name = "o")
    public String oppose;

}
