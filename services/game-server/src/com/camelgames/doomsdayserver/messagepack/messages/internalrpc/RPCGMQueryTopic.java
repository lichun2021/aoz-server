package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGMQueryTopic {

    @MessageAction(action = RPCAction.gmQueryTopic, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "user_id")
        public Long userId;
        @MessageField(name = "start_id")
        public Long startId;
    }

    @MessageAction(action = RPCAction.gmQueryTopic, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "topics")
        public String topics;
    }

}
