package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailOpenPower extends MessageBase {

    @MessageField(name = "c")
    public Integer cate;

    @MessageField(name = "v1")
    public String v1;

}