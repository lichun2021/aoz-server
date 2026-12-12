package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewFighterState extends MessageBase {

    @MessageField(name = "id")
    public long id;

    @MessageField(name = "gid")
    public int gid;

    @MessageField(name = "idle")
    public boolean idle;

}
