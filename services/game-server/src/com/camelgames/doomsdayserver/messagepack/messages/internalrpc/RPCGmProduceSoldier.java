package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmProduceSoldier {

    @MessageAction(action = RPCAction.gmProduceSoldier, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "name")
        public String name;

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "count")
        public Integer count;
    }

}
