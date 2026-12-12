package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRemoveBadWords {
    @MessageAction(action = RPCAction.removeBadWords)
    public static class Request extends RequestMessage {
        @MessageField(name = "str")
        public String str;

    }
    
    @MessageAction(action = RPCAction.removeBadWords)
    public static class Response extends ResponseMessage {
    }
}
