package com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDecoratePatchCompose {
    @MessageAction(action = RPCAction.decoratePatchCompose)
    public static class Request extends RequestMessage {
        @MessageField(name = "g")
        public int gid;
    }

    @MessageAction(action = RPCAction.decoratePatchCompose)
    public static class Response extends ResponseMessage {
        @MessageField(name = "i")
        public ViewDecorateItem item;
    }
}
