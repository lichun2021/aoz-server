package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailOpenServer extends MessageBase {

    @MessageField(name = "a")
    public Boolean allFinished;

    @MessageField(name = "g")
    public Integer group;

    @MessageField(name = "s")
    public Integer star;

    @MessageField(name = "t")
    public Integer target;

    @MessageField(name = "p")
    public Integer progress;

}