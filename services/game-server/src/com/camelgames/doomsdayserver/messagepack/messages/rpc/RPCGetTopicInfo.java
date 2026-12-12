package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetTopicInfo {

    @MessageAction(action = RPCAction.getTopicInfo)
    public static class Request extends RequestMessage {
        @MessageField(name = "tid")
        public long topicId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getTopicInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "cs")
        public List<ViewTopicComment> comments = Lists.newArrayList();
        @MessageField(name = "t")
        public ViewTopic topic;
    }

}
