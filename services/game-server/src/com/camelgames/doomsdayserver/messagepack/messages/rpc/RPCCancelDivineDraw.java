package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCancelDivineDraw {

    @MessageAction(action = RPCAction.cancelDivineDraw)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.cancelDivineDraw)
    public static class Response extends ResponseMessage {
        @MessageField(name = "draw_type")
        public Integer drawType;
    }

}
