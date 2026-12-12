package com.camelgames.doomsdayserver.antibot.messagepack.messages;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class CommonRequestMessage extends MessageBase {
    @MessageField(name = "token")
    public String token;
    @MessageField(name = "sid")
    public int sid;
    @MessageField(name = "cv")
    public int confVersion;
}
