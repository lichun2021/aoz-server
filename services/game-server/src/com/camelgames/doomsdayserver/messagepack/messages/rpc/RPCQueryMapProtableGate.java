package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryMapProtableGate {

    @MessageAction(action = RPCAction.queryMapProtableGate)
    public static class Request extends RequestMessage {

        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;

    }

    @MessageAction(action = RPCAction.queryMapProtableGate)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s")
        public Integer status;
    }

}
