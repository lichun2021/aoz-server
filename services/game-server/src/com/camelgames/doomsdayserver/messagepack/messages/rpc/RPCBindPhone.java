package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBindPhone {
    @MessageAction(action = RPCAction.bindPhone)
    public static class Request extends RequestMessage {
        @MessageField(name = "ph")
        public String phone;
    }

    @MessageAction(action = RPCAction.bindPhone)
    public static class Response extends ResponseMessage {
        @MessageField(name = "res")
        public int resCode;
    }

}
