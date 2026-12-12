package com.camelgames.doomsdayserver.messagepack.messages;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class CommonRequestMessage extends MessageBase {
    @MessageField(name = "token")
    public String token;
    @MessageField(name = "sid")
    public int sid;
    @MessageField(name = "cv")
    public Integer confVersion;
}
