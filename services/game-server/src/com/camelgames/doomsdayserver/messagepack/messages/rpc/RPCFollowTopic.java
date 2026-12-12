package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFollowTopic {

    @MessageAction(action = RPCAction.followTopic)
    public static class Request extends RequestMessage {

        @MessageField(name = "tid")
        public long topicId;

        @Override
        public boolean isLog() {
            return true;
        }
    }

    @MessageAction(action = RPCAction.followTopic)
    public static class Response extends ResponseMessage {
        @MessageField(name = "topic")
        public ViewTopic topic;
    }

}
