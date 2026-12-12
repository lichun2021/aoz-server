package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewEWHornor extends MessageBase {

    @MessageField(name = "id")
    public int id;
    @MessageField(name = "min")
    public int minSvr;
    @MessageField(name = "max")
    public int maxSvr;
    @MessageField(name = "sn")
    public String starName;
    @MessageField(name = "ts")
    public ViewServerMapData topServer;
    @MessageField(name = "tw")
    public ViewUserSimple topWinner;
    @MessageField(name = "si")
    public Long seasonIdx; // dt=1,2
}
