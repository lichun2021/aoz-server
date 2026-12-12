package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmBindInvite {
    @MessageAction(action = RPCAction.gmBindInvite, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "invitor")
        public long invotor;

        @MessageField(name = "target_usre")
        public long userId;
    }
}