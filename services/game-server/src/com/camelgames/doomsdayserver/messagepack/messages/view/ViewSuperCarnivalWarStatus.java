package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSuperCarnivalWarStatus extends MessageBase {

    @MessageField(name = "wid")
    public Long warId;

    @MessageField(name = "s")
    public Integer status;

    @MessageField(name = "tl")
    public Integer timeLeft;

}
