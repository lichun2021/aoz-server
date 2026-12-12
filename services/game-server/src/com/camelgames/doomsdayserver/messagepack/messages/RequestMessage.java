package com.camelgames.doomsdayserver.messagepack.messages;

import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;

public class RequestMessage extends BaseRequestMessage {
    @MessageField(name = "commReq")
    public CommonRequestMessage commonRequest = new CommonRequestMessage();

    public boolean needForward() {
        return false;
    }
    
    public boolean needTcpForward() {
        return false;
    }
}
