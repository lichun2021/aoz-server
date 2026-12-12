package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCommitClientError {

    @MessageAction(action = RPCAction.commitClientError)
    public static class Request extends RequestMessage {
        @MessageField(name = "es")
        public String errStr;
      
    }

    @MessageAction(action = RPCAction.commitClientError)
    public static class Response extends ResponseMessage {
    }
}
