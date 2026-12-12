package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRefreshBattleChatTopic {

    @MessageAction(action = RPCAction.refreshBattleChatTopic)
    public static class Request extends RequestMessage {

        @MessageField(name = "wt")
        public Integer warType;

        @MessageField(name = "min")
        public long minCommentTime;

        @MessageField(name = "max")
        public long maxCommentTime;

        @MessageField(name = "i")
        public int idx;

    }

    @MessageAction(action = RPCAction.refreshBattleChatTopic)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public List<ViewTopic> list = Lists.newArrayList();

        @MessageField(name = "u")
        public List<Long> unreads = Lists.newArrayList();

        @MessageField(name = "al")
        public List<ViewChat> alliBattleList = Lists.newArrayList();

    }

}
