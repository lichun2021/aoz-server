package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewEWJoinServerHistory extends MessageBase {

    @MessageField(name = "si")
    public Long seasonIdx; // dt=1,2

    @MessageField(name = "li")
    public Integer loopIdx; // dt=1,2

    @MessageField(name = "wt")
    public Integer warType;// dt=1,2,3

    @MessageField(name = "s")
    public ViewEWServerSimple ewServerSimple;

}
