package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailRallyFailed extends MessageBase {
    @MessageField(name = "gid")
    public int gid;

}
