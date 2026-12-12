package com.camelgames.doomsdayserver.messagepack.messages;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class TypeCount extends MessageBase{
    @MessageField(name="t")
    public Integer type;
    @MessageField(name="c")
    public Integer count;
}
