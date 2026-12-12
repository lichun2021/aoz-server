package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailCrossKingdomWarRemind extends MessageBase {
    @MessageField(name = "att")
    public boolean attack;

    @MessageField(name = "sstr")
    public String serverStr;

    @MessageField(name = "astr")
    public String joinAlliStr;

}
