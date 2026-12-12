package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCommentTopic {

    @MessageAction(action = RPCAction.commentTopic)
    public static class Request extends RequestMessage {
        @MessageField(name = "tid")
        public long topicId;
        @MessageField(name = "c")
        public String comment;
        @MessageField(name = "at_uid")
        public Long atUserId;
    }

    @MessageAction(action = RPCAction.commentTopic)
    public static class Response extends ResponseMessage {
        @MessageField(name = "c")
        public ViewTopicComment comment;
    }

}
