package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewWish extends MessageBase {

    @MessageField(name = "l")
    public Integer level;

    @MessageField(name = "c")
    public Integer cost;

    @MessageField(name = "i")
    public Integer min;

    @MessageField(name = "a")
    public Integer max;

    @MessageField(name = "t")
    public Integer total;
}