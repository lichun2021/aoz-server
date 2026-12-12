package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRefreshBattleChatComment {

    @MessageAction(action = RPCAction.refreshBattleChatComment)
    public static class Request extends RequestMessage {
        @MessageField(name = "wt")
        public Integer warType;

        @MessageField(name = "tid")
        public long topicId;

        @MessageField(name = "m")
        public long maxCommentTime;
    }

    @MessageAction(action = RPCAction.refreshBattleChatComment)
    public static class Response extends ResponseMessage {
        @MessageField(name = "cs")
        public List<ViewTopicComment> comments = Lists.newArrayList();
    }

}
