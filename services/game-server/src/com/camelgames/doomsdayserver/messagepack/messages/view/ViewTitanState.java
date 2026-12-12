package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewTitanState extends MessageBase {

    @MessageField(name = "ty")
    public int type;

    @MessageField(name = "gid")
    public int gid;

    @MessageField(name = "idle")
    public boolean idle;
}
