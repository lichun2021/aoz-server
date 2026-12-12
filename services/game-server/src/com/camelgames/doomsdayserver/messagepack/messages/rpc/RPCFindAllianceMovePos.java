package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
public class RPCFindAllianceMovePos {

    @MessageAction(action = RPCAction.findAllianceMovePos)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.findAllianceMovePos)
    public static class Response extends ResponseMessage {
        @MessageField(name = "x")
        public int x;
        @MessageField(name = "y")
        public int y;
    }

}
