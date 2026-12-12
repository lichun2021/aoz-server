package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWish;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryWish {

    @MessageAction(action = RPCAction.queryWish)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryWish)
    public static class Response extends ResponseMessage {
        @MessageField(name = "w")
        public ViewWish wish;
    }

}
