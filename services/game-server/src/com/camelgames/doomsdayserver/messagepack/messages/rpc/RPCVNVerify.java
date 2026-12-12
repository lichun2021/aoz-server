package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCVNVerify {
    @MessageAction(action = RPCAction.vnVerify)
    public static class Request extends RequestMessage {
        @MessageField(name = "v")
        public boolean verify;
    }

    @MessageAction(action = RPCAction.vnVerify)
    public static class Response extends ResponseMessage {
        @MessageField(name = "vs")
        public boolean verifySuccess;
    }
}
