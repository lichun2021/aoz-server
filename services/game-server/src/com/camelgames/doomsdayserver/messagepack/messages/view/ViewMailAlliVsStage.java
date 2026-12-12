package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailAlliVsStage extends MessageBase {

    @MessageField(name = "n")
    public Integer warIndex;

    @MessageField(name = "p")
    public boolean promoted;

    @MessageField(name = "s")
    public int stage;// 32,16,8,4,2,1

    @MessageField(name = "l")
    public String lostStr;

    @MessageField(name = "w")
    public String winStr;

}
