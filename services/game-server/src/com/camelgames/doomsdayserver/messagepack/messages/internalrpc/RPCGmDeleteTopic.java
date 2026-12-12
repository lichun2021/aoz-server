package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmDeleteTopic {

    @MessageAction(action = RPCAction.gmDeleteTopic, internal = true)
    public static class Request extends RequestMessage {

        @MessageField(name = "tid")
        public Long topicId;// 话题ID

    }

    @MessageAction(action = RPCAction.gmDeleteTopic, internal = true)
    public static class Response extends ResponseMessage {

        @MessageField(name = "result")
        public String result;

    }

}
