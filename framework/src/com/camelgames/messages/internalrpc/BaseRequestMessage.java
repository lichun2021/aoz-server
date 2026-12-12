package com.camelgames.messages.internalrpc;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class BaseRequestMessage extends MessageBase {
    @MessageField(name = "action")
    public int getAction() {
        return super.getAction();
    }

    public boolean isLog() {
        return true;
    }
}
