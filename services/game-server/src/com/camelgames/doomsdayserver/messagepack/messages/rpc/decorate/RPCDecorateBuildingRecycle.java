package com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDecorateBuildingRecycle {
    @MessageAction(action = RPCAction.decorateBuildingRecycle)
    public static class Request extends RequestMessage {
        @MessageField(name = "ids")
        public List<Long> ids;
    }
}
