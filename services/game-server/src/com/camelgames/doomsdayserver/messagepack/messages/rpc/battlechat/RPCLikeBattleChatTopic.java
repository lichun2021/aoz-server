package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCLikeBattleChatTopic {

    @MessageAction(action = RPCAction.likeBattleChatTopic)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "wid", client = false)
        public Long warId;

        @MessageField(name = "wt")
        public Integer warType;

        @MessageField(name = "tid")
        public Long topicId;

        @MessageField(name = "vu", client = false)
        public ViewUserSimple viewUser;

    }

    @MessageAction(action = RPCAction.likeBattleChatTopic)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inr", client = false)
        public RPCLikeBattleChatTopic.Request innerReq;

        @MessageField(name = "t")
        public ViewTopic topic;
    }

}
