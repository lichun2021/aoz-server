package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCCreateBattleChatComment {

    @MessageAction(action = RPCAction.createBattleChatComment)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "wid", client = false)
        public Long warId;
        @MessageField(name = "wt")
        public Integer warType;
        @MessageField(name = "tid")
        public long topicId;
        @MessageField(name = "c")
        public String comment;
        @MessageField(name = "at_uid")
        public String atUser;
        @MessageField(name = "gif")
        public Integer gif;
        @MessageField(name = "vu", client = false)
        public ViewUserSimple viewUser;
        @MessageField(name = "m_ok", client = false)
        public Boolean mojoOk;
        @MessageField(name = "esl", client = false)
        public List<Integer> warServerIds = Lists.newArrayList();
        @MessageField(name = "emoji")
        public Integer emoji;
        @MessageField(name = "lan")
        public Integer language;
    }

    @MessageAction(action = RPCAction.createBattleChatComment)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inr", client = false)
        public RPCCreateBattleChatComment.Request innerReq;

        @MessageField(name = "t")
        public ViewTopic topic;

        @MessageField(name = "c")
        public ViewTopicComment comment;

    }

}
