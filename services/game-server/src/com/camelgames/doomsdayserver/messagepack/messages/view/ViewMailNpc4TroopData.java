package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailNpc4TroopData extends MessageBase {

    @MessageField(name = "p")
    public Integer powerLose;

    @MessageField(name = "t")
    public Integer totalSolider;

    @MessageField(name = "w")
    public Integer woundedSolider;

    @MessageField(name = "s")
    public Integer survivedSolider;

}
