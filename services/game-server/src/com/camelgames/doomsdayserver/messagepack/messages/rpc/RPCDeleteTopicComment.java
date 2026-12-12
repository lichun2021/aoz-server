package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDeleteTopicComment {

    @MessageAction(action = RPCAction.deleteTopicComment)
    public static class Request extends RequestMessage {
        @MessageField(name = "tid")
        public long topicId;
        @MessageField(name = "cid")
        public long commentId;
    }

}
