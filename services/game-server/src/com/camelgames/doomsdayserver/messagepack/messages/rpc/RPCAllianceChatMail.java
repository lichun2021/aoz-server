package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceChatMail {

    @MessageAction(action = RPCAction.allianceChatMail)
    public static class Request extends RequestMessage {
        @MessageField(name = "cnt")
        public String content;

        @MessageField(name = "tid")
        public Long topicId;

        @MessageField(name = "at_uid")
        public Long atUserId;
    }

    @MessageAction(action = RPCAction.allianceChatMail)
    public static class Response extends ResponseMessage {
        @MessageField(name = "tid")
        public Long topicId;
    }

}
