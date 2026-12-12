package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmUnactiveUserQuitAlliance {

    @MessageAction(action = RPCAction.gmUnactiveUserQuitAlliance, internal = true)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.crossLabaTicker, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "msg")
        public String msg;
    }
}
