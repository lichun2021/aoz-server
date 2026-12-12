package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGMMoveNode {

    @MessageAction(action = RPCAction.gmMoveNode, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "fx")
        public int fromX;
        @MessageField(name = "fy")
        public int fromY;
        @MessageField(name = "tx")
        public int toX;
        @MessageField(name = "ty")
        public int toY;
    }

}