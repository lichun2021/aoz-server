package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRefreshTopicFollowCommentList {

    @MessageAction(action = RPCAction.refreshTopicFollowCommentList)
    public static class Request extends RequestMessage {

        @MessageField(name = "topicId")
        public Long topicId;

        @MessageField(name = "commentIds")
        public List<Long> commentIds = Lists.newArrayList();

        @Override
        public boolean isLog() {
            return true;
        }
    }

    @MessageAction(action = RPCAction.refreshTopicFollowCommentList)
    public static class Response extends ResponseMessage {
        @MessageField(name = "comments")
        public List<ViewTopicComment> comments = Lists.newArrayList();
    }

}
