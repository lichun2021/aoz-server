package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCEmailUnbindReceiveVerify {
    @MessageAction(action = RPCAction.receiveEmailUnbindVerify, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long uid;

    }

    @MessageAction(action = RPCAction.receiveEmailUnbindVerify, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "status")
        public Boolean status;       
    }
}
