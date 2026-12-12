package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCShareBattleChatPvp {

    @MessageAction(action = RPCAction.shareBattleChatPvp)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "mid")
        public Long mailId;

        @MessageField(name = "wid", client = false)
        public Long warId;

        @MessageField(name = "wt")
        public Integer warType;

        @MessageField(name = "vu", client = false)
        public ViewUserSimple viewUser;

        @MessageField(name = "m_ok", client = false)
        public Boolean mojoOk;

        @MessageField(name = "esl", client = false)
        public List<Integer> warServerIds = Lists.newArrayList();

        @MessageField(name = "v1", client = false)
        public String mailData;
        @MessageField(name = "v2", client = false)
        public byte[] battleData;
    }

    @MessageAction(action = RPCAction.shareBattleChatPvp)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inr", client = false)
        public RPCShareBattleChatPvp.Request innerReq;

        @MessageField(name = "t")
        public ViewTopic topic;
    }

}
