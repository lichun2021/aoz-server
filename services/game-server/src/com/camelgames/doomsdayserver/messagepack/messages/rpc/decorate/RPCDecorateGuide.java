package com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDecorateGuide {
    @MessageAction(action = RPCAction.decorateGuide)
    public static class Request extends RequestMessage {
        @MessageField(name = "s")
        public int step;
    }
}
