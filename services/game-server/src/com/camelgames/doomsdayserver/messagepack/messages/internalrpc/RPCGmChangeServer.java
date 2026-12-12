package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmChangeServer {

    @MessageAction(action = RPCAction.gmChangeServer, internal = true)
    public static class Request extends RequestMessage {

        @MessageField(name = "user", required = true)
        public Long userId;
        @MessageField(name = "server", required = true)
        public Integer server;
    }

}
