package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareGiveFlower;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopic;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCShareBattleChatGiveFlower {

    @MessageAction(action = RPCAction.shareBattleChatGiveFlower)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "t")
        public Integer type; // 分享频道 1.世界 2：联盟 3：送花

        @MessageField(name = "wid", client = false)
        public Long warId;

        @MessageField(name = "vu", client = false)
        public ViewUserSimple viewUser;

        @MessageField(name = "m_ok", client = false)
        public Boolean mojoOk;

        @MessageField(name = "esl", client = false)
        public List<Integer> warServerIds = Lists.newArrayList();

        @MessageField(name = "g_f_d", client = false)
        public ViewShareGiveFlower viewShareGiveFlower;
    }

    @MessageAction(action = RPCAction.shareBattleChatGiveFlower)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inr", client = false)
        public RPCShareBattleChatGiveFlower.Request innerReq;

        @MessageField(name = "t")
        public ViewTopic topic;
    }
}
