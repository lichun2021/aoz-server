package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailBindEmail extends MessageBase {
    @MessageField(name = "v1")
    public String v1;
    @MessageField(name = "v2")
    public String v2;
    @MessageField(name = "v3")
    public String v3;
}
