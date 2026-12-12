package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCrossKingdomWarReward extends MessageBase {

    @MessageField(name = "a")
    public Boolean attack;

    @MessageField(name = "w")
    public Boolean win;

    @MessageField(name = "s1")
    public String str1;

    @MessageField(name = "s2")
    public String str2;

    @MessageField(name = "x")
    public Integer xp;

}
